package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.DashboardFilter
import com.example.data.FaultEntity
import com.example.data.JourneyEntity
import com.example.data.MockOperationsGenerator
import com.example.data.OperationsAggregator
import com.example.data.OperationsRepository
import com.example.data.OperationsSnapshot
import com.example.data.RawDayAuditSummary
import com.example.data.StationEntity
import com.example.data.StationMetrics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PrimaryTab(val label: String) {
    OVERVIEW("Overview"),
    STATIONS("Stations"),
    CHARTS("Charts"),
    FAULTS("Faults"),
    RECORDS("Records")
}

enum class StationSortField(val label: String) {
    LINE_ORDER("Line"),
    ENTRIES("Entries"),
    EXITS("Exits"),
    REVENUE("Revenue"),
    FAULTS("Faults")
}

enum class ChartMetric(val label: String) {
    THROUGHPUT("Entries+Exits"),
    ENTRIES("Entries"),
    EXITS("Exits"),
    REVENUE("Revenue"),
    FAULTS("Faults")
}

sealed interface OperationsUiState {
    data object Loading : OperationsUiState
    data class Error(val message: String) : OperationsUiState
    data class Ready(
        val filter: DashboardFilter,
        val snapshot: OperationsSnapshot,
        val displayedStations: List<StationMetrics>,
        val stationSearchQuery: String,
        val sortField: StationSortField,
        val sortAscending: Boolean,
        val faultSeverityFilter: String?,
        val displayedFaults: List<FaultEntity>,
        val rawAuditDate: String,
        val rawDayAudit: RawDayAuditSummary,
        val selectedChartMetric: ChartMetric,
        val selectedChartStationCode: String?,
        val activeTab: PrimaryTab,
        val showNotesScreen: Boolean
    ) : OperationsUiState
}

private data class LocalControls(
    val filter: DashboardFilter = DashboardFilter(),
    val stationSearchQuery: String = "",
    val sortField: StationSortField = StationSortField.LINE_ORDER,
    val sortAscending: Boolean = true,
    val faultSeverityFilter: String? = null,
    val rawAuditDate: String = MockOperationsGenerator.SERVICE_DAYS.first().date,
    val selectedChartMetric: ChartMetric = ChartMetric.THROUGHPUT,
    val selectedChartStationCode: String? = null,
    val activeTab: PrimaryTab = PrimaryTab.OVERVIEW,
    val showNotesScreen: Boolean = false
)

class OperationsViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = OperationsRepository(
        database = AppDatabase.getInstance(application),
        context = application
    )

    private val controls = MutableStateFlow(LocalControls())
    private val initError = MutableStateFlow<String?>(null)
    private val isSeeded = MutableStateFlow(false)

    init {
        viewModelScope.launch {
            try {
                repository.ensureSeeded()
                isSeeded.value = true
            } catch (t: Throwable) {
                initError.value = t.message ?: "Failed to initialize demo database"
            }
        }
    }

    val uiState: StateFlow<OperationsUiState> = combine(
        repository.stations,
        repository.journeys,
        repository.faults,
        controls,
        initError,
        isSeeded
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val stations = values[0] as List<StationEntity>
        @Suppress("UNCHECKED_CAST")
        val journeys = values[1] as List<JourneyEntity>
        @Suppress("UNCHECKED_CAST")
        val faults = values[2] as List<FaultEntity>
        val ctrl = values[3] as LocalControls
        val error = values[4] as String?
        val seeded = values[5] as Boolean

        if (error != null) {
            OperationsUiState.Error(error)
        } else if (!seeded && stations.isEmpty()) {
            OperationsUiState.Loading
        } else if (stations.isEmpty()) {
            OperationsUiState.Loading
        } else {
            val snapshot = OperationsAggregator.aggregate(
                stations = stations,
                journeys = journeys,
                faults = faults,
                filter = ctrl.filter
            )

            val query = ctrl.stationSearchQuery.trim().lowercase()
            val searchedStations = if (query.isEmpty()) {
                snapshot.filteredStationMetrics
            } else {
                snapshot.filteredStationMetrics.filter { m ->
                    m.station.code.lowercase().contains(query) ||
                        m.station.name.lowercase().contains(query)
                }
            }

            val comparator = when (ctrl.sortField) {
                StationSortField.LINE_ORDER -> compareBy<StationMetrics> { it.station.listOrder }
                StationSortField.ENTRIES -> compareBy<StationMetrics> { it.entries }
                    .thenBy { it.station.listOrder }
                StationSortField.EXITS -> compareBy<StationMetrics> { it.exits }
                    .thenBy { it.station.listOrder }
                StationSortField.REVENUE -> compareBy<StationMetrics> { it.revenueSen }
                    .thenBy { it.station.listOrder }
                StationSortField.FAULTS -> compareBy<StationMetrics> { it.faults }
                    .thenBy { it.station.listOrder }
            }
            val displayedStations = if (ctrl.sortAscending) {
                searchedStations.sortedWith(comparator)
            } else {
                searchedStations.sortedWith(comparator.reversed())
            }

            val displayedFaults = if (ctrl.faultSeverityFilter == null) {
                snapshot.filteredFaults
            } else {
                snapshot.filteredFaults.filter { it.severity == ctrl.faultSeverityFilter }
            }

            val effectiveRawDate = ctrl.filter.selectedDate ?: ctrl.rawAuditDate
            val rawDayAudit = OperationsAggregator.buildRawDayAudit(
                journeys = journeys,
                date = effectiveRawDate,
                stationCode = ctrl.filter.selectedStationCode
            )

            OperationsUiState.Ready(
                filter = ctrl.filter,
                snapshot = snapshot,
                displayedStations = displayedStations,
                stationSearchQuery = ctrl.stationSearchQuery,
                sortField = ctrl.sortField,
                sortAscending = ctrl.sortAscending,
                faultSeverityFilter = ctrl.faultSeverityFilter,
                displayedFaults = displayedFaults,
                rawAuditDate = effectiveRawDate,
                rawDayAudit = rawDayAudit,
                selectedChartMetric = ctrl.selectedChartMetric,
                selectedChartStationCode = ctrl.filter.selectedStationCode ?: ctrl.selectedChartStationCode,
                activeTab = ctrl.activeTab,
                showNotesScreen = ctrl.showNotesScreen
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OperationsUiState.Loading
    )

    fun selectTab(tab: PrimaryTab) {
        controls.value = controls.value.copy(activeTab = tab, showNotesScreen = false)
    }

    fun openNotes() {
        controls.value = controls.value.copy(showNotesScreen = true)
    }

    fun closeNotes() {
        controls.value = controls.value.copy(showNotesScreen = false)
    }

    fun selectDateFilter(date: String?) {
        val current = controls.value
        controls.value = current.copy(
            filter = current.filter.copy(selectedDate = date),
            rawAuditDate = date ?: current.rawAuditDate
        )
    }

    fun selectStationFilter(stationCode: String?) {
        val current = controls.value
        controls.value = current.copy(
            filter = current.filter.copy(selectedStationCode = stationCode),
            selectedChartStationCode = stationCode
        )
    }

    fun clearFilters() {
        controls.value = controls.value.copy(
            filter = DashboardFilter(),
            selectedChartStationCode = null
        )
    }

    fun updateStationSearch(query: String) {
        controls.value = controls.value.copy(stationSearchQuery = query)
    }

    fun selectSortField(field: StationSortField) {
        val current = controls.value
        val ascending = if (current.sortField == field) {
            !current.sortAscending
        } else {
            field == StationSortField.LINE_ORDER
        }
        controls.value = current.copy(sortField = field, sortAscending = ascending)
    }

    fun toggleSortDirection() {
        val current = controls.value
        controls.value = current.copy(sortAscending = !current.sortAscending)
    }

    fun selectFaultSeverity(severity: String?) {
        controls.value = controls.value.copy(faultSeverityFilter = severity)
    }

    fun selectRawAuditDate(date: String) {
        val current = controls.value
        controls.value = current.copy(
            rawAuditDate = date,
            filter = if (current.filter.selectedDate != null) {
                current.filter.copy(selectedDate = date)
            } else {
                current.filter
            }
        )
    }

    fun selectChartMetric(metric: ChartMetric) {
        controls.value = controls.value.copy(selectedChartMetric = metric)
    }

    fun selectChartStation(stationCode: String?) {
        controls.value = controls.value.copy(selectedChartStationCode = stationCode)
    }
}
