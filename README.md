# CURIS 7000EI HMI – Kotlin/Android

A full Kotlin + Jetpack Compose migration of the CURIS 7000EI HMI application, replacing the original .NET MAUI (C#/XAML) codebase and removing all Syncfusion dependencies.

## Stack

| Layer | Technology |
|-------|-----------|
| Language | Kotlin 2.0 |
| UI | Jetpack Compose + Material3 |
| Architecture | MVVM with StateFlow |
| DI | Hilt |
| Database | Room (SQLite) |
| Preferences | SharedPreferences via `AppPreferences` |
| Networking | Retrofit + OkHttp |
| Device protocol | Modbus TCP (custom `ModbusClient`) |
| PDF generation | iText7 (replaces Syncfusion.Pdf) |
| PDF viewing | Android `PdfRenderer` API |
| Error tracking | Sentry Android SDK |

## Replaced Syncfusion Components

| Syncfusion | Compose replacement |
|-----------|---------------------|
| `SfDataGrid` | `LazyColumn` with column headers |
| `SfDataForm` | Compose `OutlinedTextField` form |
| `SfListView` | `LazyColumn` |
| `SfTreeView` | Expandable `LazyColumn` |
| `SfPdfViewer` | Android `PdfRenderer` |
| `Syncfusion.Pdf` | iText7 |
| `SfLinearProgressBar` | `LinearProgressIndicator` (Material3) |
| `SfGauges` | `LinearProgressIndicator` / Compose Canvas |
| `SfComboBox` | `ExposedDropdownMenuBox` (Material3) |
| `SfButton` | `Button` / `OutlinedButton` (Material3) |
| Toolkit `DateTimePicker` | Material3 `DatePickerDialog` / `TimePickerDialog` |

## Project Structure

```
app/src/main/kotlin/com/curissystem/curishmi/
├── CurisHMIApp.kt          Application class (Hilt + Sentry init)
├── MainActivity.kt
├── di/                     Hilt DI modules
├── data/
│   ├── local/              Room database, entities, DAOs
│   ├── preferences/        AppPreferences (SharedPreferences wrapper)
│   └── repository/         Repository layer
├── model/                  Domain models (Chamber, UserEntry, EnclosureModels…)
├── network/                Retrofit services (DeviceApiService, AuditLogService)
├── modbus/                 ModbusClient (TCP Modbus port of EasyModbus)
├── control/                DeconDeviceControl (device polling + command queue)
├── services/               TimezonePreferenceService, PinSettingsService…
├── ui/
│   ├── theme/              Material3 color/type/theme
│   ├── navigation/         NavGraph (Compose Navigation)
│   ├── screen/             Full screens (Landing, Decon, JobReport, …)
│   ├── dialog/             Modal dialogs replacing MAUI popups
│   ├── viewmodel/          ViewModels (StateFlow-based)
│   └── common/             Shared composables
└── util/
    └── PdfReportGenerator.kt   iText7 PDF generation
```

## Building

Requires **JDK 17+** (Android Gradle Plugin 8.7 needs Java 11+). Use Android Studio’s bundled JBR or [Eclipse Temurin JDK 17](https://adoptium.net/).

**Option 1 – Android Studio**  
Open the project and use **Run** (or Build → Build Bundle(s) / APK(s) → Build APK(s)).

**Option 2 – Command line**

1. Set `JAVA_HOME` to your JDK 17+ root (e.g. Android Studio: `C:\Program Files\Android\Android Studio\jbr`).
2. Build and install on a connected device or emulator:

   ```powershell
   .\build-and-install.ps1
   ```
   or:
   ```bash
   ./gradlew installDebug
   ```

3. Start an emulator (Android Studio → Device Manager) or connect a device with USB debugging. Ensure it appears in `adb devices`.

Debug APK output: `app/build/outputs/apk/debug/`.

## Device Connection

The HMI connects to CURIS 7000EI devices on port **8091** (REST API) and port **502** (Modbus TCP).
Device IP is stored in the SQLite database as part of `ConfigData.jsonDevices`.

## Differences from MAUI version

- **Android only** (no Windows target)
- No Syncfusion license required
- No `IntegrationDummy` or `Publish` projects — all DB tooling via Room migrations
- `IntegrationConfig.Shared` types re-implemented in `model/` package
