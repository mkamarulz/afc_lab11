package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.ReportProblem
import androidx.compose.material.icons.outlined.Train
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Train
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.OperationsUiState
import com.example.ui.OperationsViewModel
import com.example.ui.PrimaryTab
import com.example.ui.components.GlobalFilterStrip
import com.example.ui.screens.ChartsScreen
import com.example.ui.screens.FaultsScreen
import com.example.ui.screens.NotesScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.RawRecordsScreen
import com.example.ui.screens.StationsScreen
import com.example.ui.theme.PyOperationsTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PyOperationsTheme {
                PyOperationsApp()
            }
        }
    }
}

private data class NavDestination(
    val tab: PrimaryTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(PrimaryTab.OVERVIEW, Icons.Rounded.Dashboard, Icons.Outlined.Dashboard),
    NavDestination(PrimaryTab.STATIONS, Icons.Rounded.Train, Icons.Outlined.Train),
    NavDestination(PrimaryTab.CHARTS, Icons.Rounded.BarChart, Icons.Outlined.BarChart),
    NavDestination(PrimaryTab.FAULTS, Icons.Rounded.ReportProblem, Icons.Outlined.ReportProblem),
    NavDestination(PrimaryTab.RECORDS, Icons.Rounded.ReceiptLong, Icons.Outlined.ReceiptLong)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PyOperationsApp(
    viewModel: OperationsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 840.dp
        val readyState = uiState as? OperationsUiState.Ready
        val showNotes = readyState?.showNotesScreen == true

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = if (showNotes) "Operating Notes" else stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "MRT Putrajaya Line · Teaching Demo",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        if (showNotes) {
                            IconButton(
                                onClick = { viewModel.closeNotes() },
                                modifier = Modifier.testTag("notes_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = stringResource(R.string.cd_back)
                                )
                            }
                        }
                    },
                    actions = {
                        if (!showNotes && readyState != null) {
                            IconButton(
                                onClick = { viewModel.openNotes() },
                                modifier = Modifier.testTag("open_notes_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Lightbulb,
                                    contentDescription = stringResource(R.string.cd_notes),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            bottomBar = {
                if (!useRail && !showNotes && readyState != null) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = readyState.activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label) },
                                modifier = Modifier.testTag("nav_tab_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useRail && readyState != null) {
                    NavigationRail(
                        modifier = Modifier.fillMaxHeight(),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val selected = !showNotes && readyState.activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label) }
                            )
                        }
                        NavigationRailItem(
                            selected = showNotes,
                            onClick = { viewModel.openNotes() },
                            icon = {
                                Icon(
                                    imageVector = if (showNotes) Icons.Rounded.Lightbulb else Icons.Outlined.Lightbulb,
                                    contentDescription = "Notes"
                                )
                            },
                            label = { Text("Notes") }
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (val state = uiState) {
                        is OperationsUiState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                CircularProgressIndicator()
                                Text(
                                    text = "Seeding simulated PY Line dataset in Room…",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(top = 12.dp)
                                )
                            }
                        }

                        is OperationsUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "Unable to load demo data",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.padding(top = 6.dp)
                                )
                            }
                        }

                        is OperationsUiState.Ready -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .widthIn(max = if (useRail) 960.dp else 720.dp)
                            ) {
                                // Persistent global Date & Station filter bar updates every figure
                                GlobalFilterStrip(
                                    filter = state.filter,
                                    stations = state.snapshot.stations,
                                    onSelectDate = viewModel::selectDateFilter,
                                    onSelectStation = viewModel::selectStationFilter,
                                    onClearAll = viewModel::clearFilters
                                )

                                if (state.showNotesScreen) {
                                    NotesScreen(
                                        state = state,
                                        onBack = viewModel::closeNotes,
                                        modifier = Modifier.weight(1f)
                                    )
                                } else {
                                    when (state.activeTab) {
                                        PrimaryTab.OVERVIEW -> OverviewScreen(
                                            state = state,
                                            onNavigateTab = viewModel::selectTab,
                                            onOpenNotes = viewModel::openNotes,
                                            onSelectStation = viewModel::selectStationFilter,
                                            modifier = Modifier.weight(1f)
                                        )

                                        PrimaryTab.STATIONS -> StationsScreen(
                                            state = state,
                                            onSearchChange = viewModel::updateStationSearch,
                                            onSelectSortField = viewModel::selectSortField,
                                            onToggleSortDirection = viewModel::toggleSortDirection,
                                            onStationSelected = viewModel::selectStationFilter,
                                            modifier = Modifier.weight(1f)
                                        )

                                        PrimaryTab.CHARTS -> ChartsScreen(
                                            state = state,
                                            onSelectMetric = viewModel::selectChartMetric,
                                            onSelectStationBar = viewModel::selectChartStation,
                                            onSelectDayBar = viewModel::selectDateFilter,
                                            modifier = Modifier.weight(1f)
                                        )

                                        PrimaryTab.FAULTS -> FaultsScreen(
                                            state = state,
                                            onSelectSeverity = viewModel::selectFaultSeverity,
                                            onSelectStation = viewModel::selectStationFilter,
                                            modifier = Modifier.weight(1f)
                                        )

                                        PrimaryTab.RECORDS -> RawRecordsScreen(
                                            state = state,
                                            onSelectAuditDate = viewModel::selectRawAuditDate,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
