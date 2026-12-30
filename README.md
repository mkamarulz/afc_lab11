# PY Operations

**PY Operations** is a native Android teaching demo (Kotlin, Jetpack Compose, Material 3, Room) illustrating a fare collection operations dashboard for the MRT Putrajaya Line.

> **Disclaimer:** All ridership volumes, journeys, revenues, and gate faults in this app are **simulated** using a fixed-seed generator. Fares are **demo fare, not official**. No official transit logos or trademarks are used.

## Features (7 Screens / Capabilities)

1. **Overview** — Total journeys, exit-attributed revenue (RM), gate faults, busiest station, peak window summary, line-order mini heatstrip, and quick links to Raw Records and Operating Notes.
2. **Stations** — Entries, exits, exit revenue, and faults for all **36 operating stations**, searchable by code or name and sortable (Line order, Entries, Exits, Revenue, Faults; ascending or descending).
3. **Charts** —
   - Scrollable bar chart across all 36 stations in line order (`PY01` → `PY41`) with metric switching (`Entries+Exits`, `Entries`, `Exits`, `Revenue`, `Faults`) and tap-to-inspect readouts.
   - Daily trend bar chart (`Mon` – `Sun`).
   - Hourly trend bar chart (`06:00` – `23:00`) highlighting weekday morning (`07–09`) and evening (`17–19`) peak windows.
4. **Faults** — Gate fault log showing station code/name, gate ID (`AG-01`..`AG-08`), fault type, severity (`High`, `Medium`, `Low`), and timestamp with severity filter chips.
5. **Global Date & Station Filters** — Persistent filter bar updating every metric, table, chart, fault log, and audit summary across the app.
6. **Records (Raw 1-Day Audit)** — Complete journey rows for one selected day (ID, origin → destination, entry → exit times, stops travelled, fare in RM and integer sen) with a hand-check subtotal banner matching Overview KPIs.
7. **Notes** — Two operating recommendations grounded in the active simulated dataset, plus a summary of the demo methodology.

## Station Data

Defined in `app/src/main/assets/stations.json` in exact line order (36 operating stations from `PY01 Kwasa Damansara` to `PY41 Putrajaya Sentral`).

The code gaps are **intentional** and omitted: `PY02`, `PY25`, `PY26`, `PY30`, and `PY35`.

## Demo Fare Formula & Revenue Attribution

- **Base fare:** RM1.20 (`120` sen)
- **Per station travelled:** RM0.15 (`15` sen), counted strictly by **list position** (`|destIndex - originIndex|`) so adjacent stations across omitted codes count as 1 stop (e.g., `PY01` → `PY03` = 1 stop = `135` sen / RM1.35; `PY24` → `PY27` = 1 stop = `135` sen / RM1.35).
- **Cap:** RM6.00 (`600` sen).
- **Arithmetic:** Integer sen everywhere (`Long` for sums) to eliminate floating-point rounding drift.
- **Revenue attribution:** Revenue is counted **strictly at the exit station**.
- **Label:** *Demo fare, not official.*

## Deterministic Mock Data Generator

- Implemented in `MockOperationsGenerator.kt` using `kotlin.random.Random(seed)` with fixed seed **`20260616L`**.
- Generates **7 days** (`2026-12-21` Mon – `2026-12-27` Sun) covering all 36 stations as both origin and destination.
- Weekday hours weight morning (`07:00–09:59`) and evening (`17:00–19:59`) peaks; weekend days use a flatter midday curve.
- Stored locally in **Room** (`stations`, `journeys`, `faults` tables) with idempotent first-launch seeding via `OperationsRepository`.

## Hand-Checking Totals

1. Open **Records** from the bottom navigation bar.
2. Select a day (e.g., `Mon 21`) and optionally pick a station in the global filter bar.
3. Verify each row's fare with `min(600, 120 + 15 × stops)` sen.
4. Confirm the sum of the rows matches the banner totals, and when filtered to a single day in the global date chip, matches **Overview**, **Stations**, and **Charts** exactly.

## Running Unit Tests

```bash
./gradlew :app:testDebugUnitTest
```

Included test suites:
- `StationDataTest` — 36 stations, exact order, unique codes, omitted code gaps absent, duplicate rejection.
- `FareAndGeneratorTest` — integer-sen fare math across gaps and cap, fixed-seed determinism, full 36-station coverage, weekday AM/PM peak verification.
- `OperationsAggregationTest` — totals, date filter, station filter, exit-station revenue attribution, raw day reconciliation, chart sum equality.
- `RoomOperationsRobolectricTest` — Room in-memory persistence, `AssetManager` loading of `stations.json`, and filtered aggregation reconciliation.

## Release APK & Build Toolchain

- **Gradle wrapper:** Updated to **Gradle 9.9.4** (`gradle/wrapper/gradle-wrapper.properties`).
- **Prebuilt APK:** `release/PY-Operations-v1.0-debug.apk` (with checksum in `release/SHA256SUMS.txt`).

## GitHub Actions CI/CD (Android CLI)

Workflows in `.github/workflows/` use the **official Android CLI** (`android sdk install`, replacing deprecated `sdkmanager`) and the latest GitHub Action major versions (`actions/checkout@v7`, `actions/setup-java@v6`, `gradle/actions/setup-gradle@v6`, `actions/upload-artifact@v7`, `softprops/action-gh-release@v3`):

- **`.github/workflows/ci.yml` (`Android CI`)** — Runs on pushes/PRs to `main`/`master` and manual dispatch. Installs JDK 21 + Android CLI + SDK 37, validates the Gradle wrapper, executes `:app:testDebugUnitTest`, builds `:app:assembleDebug`, and uploads the APK (unzipped) and test reports.
- **`.github/workflows/cd.yml` (`Android CD Release`)** — Runs on version tags (`v*`) or manual dispatch. Runs unit tests, builds a signed release APK/AAB if `KEYSTORE_BASE64`, `STORE_PASSWORD`, and `KEY_PASSWORD` secrets are set (otherwise builds a debug-signed demo APK), generates `SHA256SUMS.txt`, and publishes a GitHub Release with release notes.
