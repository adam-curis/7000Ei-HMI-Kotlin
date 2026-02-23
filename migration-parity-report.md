# MAUI -> Kotlin Feature Parity Audit

## Scope

- Source: `C:/Users/AH/CURSOR REPOS/7000Ei-HMI/7000Ei-HMI`
- Target: `C:/Users/AH/CURSOR REPOS/7000Ei-HMI-Kotlin/app/src/main`
- Dimensions audited: features/workflows, layout, graphics/icons, theme/colors/typography, live behavior.

## 1) Parity Matrix (Screens, Content Views, Dialogs)

| MAUI | Kotlin | Status | Evidence |
|---|---|---|---|
| `Views/LandingView.xaml` | `ui/screen/LandingScreen.kt` | Partial | MAUI uses top status + bottom icon tabs (`settings.png/home.png/file.png`); Kotlin uses left `NavigationRail` text menu. |
| `Views/ContentViews/DeconContentView.xaml` | `ui/screen/DeconScreen.kt` | Partial | Core actions exist, but MAUI includes device image/icon buttons and richer running/idle split with dual progress/time fields. |
| `Views/ContentViews/JobReportContentView.xaml` | `ui/screen/JobReportScreen.kt` | Partial | Kotlin has list + detail dialog; MAUI has report ID format, signature/view icon columns, and paging controls. |
| `Views/ContentViews/SettingsContentView.xaml` | `ui/screen/SettingsScreen.kt` | Partial | Core config toggles exist; parity of full update/admin flows remains incomplete vs MAUI popup-driven flow. |
| `Views/ContentViews/UserAdministrationContentView.xaml` | `ui/screen/UserAdministrationScreen.kt` | Matched (core) | CRUD and add/edit/delete dialogs present in Kotlin. |
| `Views/ContentViews/AuditLogContentView.xaml` | `ui/screen/AuditLogScreen.kt` | Matched (core) | Table/list with timezone toggle and refresh implemented. |
| `Views/ContentViews/SystemContentView.xaml` | `ui/screen/SystemScreen.kt` | Partial | Split layout exists; MAUI menu/content composition differs and includes guarded secret access pattern from landing/date flow. |
| `Views/ContentViews/DisplayFormatsContentView.xaml` | `ui/screen/DisplayFormatsScreen.kt` | Matched (core) | Time display preference screen exists. |
| `Views/ContentViews/SecretContentView.xaml` | `ui/screen/SecretScreen.kt` | Partial | 4-column concept present, but MAUI includes more edit/delete actions with image buttons. |
| `Views/Popups/StartPopup.xaml` | `ui/dialog/StartDialog.kt` | Partial | Start dialog exists; MAUI includes more run metadata and confirmation text behavior. |
| `Views/Popups/StatusPopup.xaml` | `ui/dialog/StatusDialog.kt` | Partial | Message/bool sections exist; MAUI includes gauge list presentation and different visual state markers. |
| `Views/Popups/UtilitiesPopup.xaml` | `ui/dialog/UtilitiesDialog.kt` | Partial | Dialog exists, but not currently wired from screens and lacks update workflow parity (check/update/function update). |
| `Views/Popups/SignaturePopup.xaml` | `ui/dialog/SignatureDialog.kt` | Missing integration | Dialog exists but not referenced by active screens/viewmodels. |
| `Views/Popups/InstructionPopup.xaml` | `ui/dialog/InstructionDialog.kt` | Missing integration | Dialog exists but not referenced by active screens/viewmodels. |
| `Views/Popups/PinPopup.xaml` | `ui/dialog/PinDialog.kt` | Partial | PIN dialog exists; MAUI uses it in more guarded entry points (secret, sign, utilities, error ack). |
| `Views/Popups/JobDetailPopup.xaml` | `ui/dialog/JobDetailDialog.kt` | Partial | PDF view exists; MAUI has tighter integration with signed-report workflow and popups. |
| `Views/Popups/UserPopup.xaml` | `ui/dialog/UserDialog.kt` | Matched (core) | Add/edit user form and validation exist. |
| `Views/Popups/QuestionPopup.xaml` | `ui/dialog/QuestionDialog.kt` | Matched (core) | Confirmation dialog exists and is used. |
| `Views/Popups/InfoPopup.xaml` | `ui/dialog/InfoDialog.kt` | Missing integration | Dialog component exists but is not wired in core screen flows. |
| `Views/Popups/LoadingPopup.xaml` | `ui/dialog/LoadingDialog.kt` | Partial | Kotlin mostly uses `LoadingOverlay`; dialog exists but parity path differs. |

## 2) Layout, Graphics, Icons, Theme, Typography Audit

### Layout parity

- **Landing shell differs materially**: MAUI has header + content + bottom icon tabs; Kotlin has left rail + content.
- **Decon card visual density is lower in Kotlin**: MAUI includes `skei` image, utility/status icon buttons, dual progress/time blocks, large-font status presentation.
- **Job reports data grid behavior reduced**: MAUI `SfDataGrid` + paging controls vs Kotlin `LazyColumn` without explicit first/prev/next/last controls.

### Graphics and icon parity

- MAUI icon set is extensive in `Resources/Images` (`settings`, `home`, `file`, `lock_*`, `visibility_*`, paging icons, branding logos, etc.).
- Kotlin `res` currently contains mostly launcher assets and standard Material icons in UI code.
- Result: **brand/icon parity is not complete** (custom icon language and recognizability changed).

### Colors and theme

- MAUI commonly uses `#1C4CA1`, `#0A6CBF`, `#595959`, `#EA3323` in screens/popups.
- Kotlin uses Material3 scheme (`CurisPrimary #0D47A1`, etc.) and does not fully mirror the MAUI palette mappings.
- Result: **near but not exact** visual color parity.

### Typography

- MAUI uses `OpenSansRegular` and `OpenSans-Semibold` with large display sizes (up to ~40 in popups/screens).
- Kotlin uses Material typography scale with default/system fonts and generally smaller visual hierarchy.
- Result: **typography parity not met**.

## 3) Workflow and Runtime Behavior Audit

### What is already at/near parity

- Modbus polling loop cadence is aligned (500ms in Kotlin control layer).
- Core decon actions exist (`start`, `abort`, `reset`, `clear abort`).
- Settings includes bypass PIN and configuration toggles.
- Job report fetch + PDF generation/view exists.

### Behavior gaps (observed)

1. **Utilities workflow is not wired into decon cards in Kotlin**
   - `UtilitiesDialog.kt` exists, but no active reference from `DeconScreen.kt`.
2. **Signature workflow not wired to job reports**
   - `SignatureDialog.kt` exists, but no usage in `JobReportScreen.kt`/`JobReportViewModel.kt`.
3. **Instruction workflow not wired to decon start/run**
   - `InstructionDialog.kt` exists, but no active references in screen/viewmodel flow.
4. **Secret access guard differs**
   - MAUI uses hidden date tap + PIN gate for secret path; Kotlin exposes secret via system menu.
5. **Error acknowledgement workflows reduced**
   - MAUI includes popup/acknowledge pathways tied to runtime conditions; Kotlin is simpler banner/state handling.
6. **Job report paging/sign/view behavior reduced**
   - MAUI includes explicit pagination and sign/view icon semantics; Kotlin uses row click and simplified table.

## 4) Ranked Gap Backlog (Highest -> Lowest Impact)

### P0 (user/safety/operational critical)

1. **Reinstate signature-required report flow in Kotlin**
   - Implement sign action in `JobReportScreen.kt` + `JobReportViewModel.kt`.
   - Wire `SignatureDialog.kt` + PIN validation + API update.
   - **Acceptance**: Unsigned jobs show sign affordance; signing updates backend and UI state.

2. **Wire and complete Utilities flow**
   - Add utilities entry action on decon card and show `UtilitiesDialog.kt`.
   - Port update operations (`check for updates`, `update device`, `function update`).
   - **Acceptance**: All MAUI utilities actions available with equivalent permission/PIN behavior.

3. **Restore instruction gating in cycle start**
   - Show `InstructionDialog.kt` at correct start points before run continuation.
   - **Acceptance**: Required instruction sets are displayed and acknowledged before cycle start.

### P1 (high UX parity and operational confidence)

4. **Landing/navigation fidelity decision + implementation**
   - Either mirror MAUI header/bottom icon nav exactly or approve intentional redesign and document it.
   - **Acceptance**: Approved navigation model with stable access to all MAUI routes (including guarded secret behavior).

5. **Status and gauge parity**
   - Replace gauge placeholders with closer equivalent display and state coloring semantics.
   - **Acceptance**: Status dialog communicates gauges/messages/bools with equivalent readability and meaning.

6. **Job reports table parity**
   - Add report ID format, sign/view columns, and pagination controls if parity-required.
   - **Acceptance**: Operators can navigate/report/sign/view with no capability regression.

### P2 (visual/brand consistency)

7. **Icon/branding migration**
   - Import and use mapped drawable assets from MAUI image set (where still relevant).
   - **Acceptance**: Main nav/actions use product-specific icons, not generic substitutes.

8. **Theme and typography alignment**
   - Align Compose palette and typography scale with MAUI visual baseline (or document approved deltas).
   - **Acceptance**: Side-by-side visual review passes for color hierarchy and text emphasis.

## 5) Suggested Implementation Order

1. Signature integration
2. Utilities integration and update flows
3. Instruction gating integration
4. Job reports controls/parity
5. Status/gauge visual parity
6. Navigation/layout fidelity
7. Icon/branding assets
8. Theme/typography fine-tuning

## 6) Residual Risks

- Without real device test loops, some runtime parity gaps may remain hidden (especially utilities and completion/signature edge cases).
- Visual parity cannot be fully certified without side-by-side screenshot pass on target hardware resolution/orientation.

## 7) Implementation Status (Current)

### Resolved

- Signature workflow is now integrated into job reports (`sign` action + PIN verification + API call + UI state update).
- Utilities dialog is now reachable from decon cards and can trigger utility commands.
- Instruction dialog is now integrated into start-cycle flow as a pre-start gate.
- Status dialog now renders gauges in addition to messages and boolean flags.
- Job reports now include sign/view affordances and client-side paging controls.
- Secret route now uses admin PIN guard when bypass PINs are disabled.
- Theme palette and typography have been moved closer to MAUI visual intent.

### Partially Resolved (by design or pending device-side verification)

- Utilities device update/function update behavior is wired with command dispatch, but exact register/coil mapping parity must be verified against live device behavior.
- Icon migration uses modernized Compose iconography for functional parity; full one-to-one MAUI asset mapping remains optional under modernized UI target.

### Waived Under Chosen Migration Target

- Pixel-identical navigation/layout parity (MAUI shell vs modernized Compose structure) is intentionally not required under functional-modernized parity mode.

## 8) Strict MAUI Parity Verification (Backend/Domain Flows)

### Contract Extraction Completed

- Settings/config update contract extracted from `SettingsContentViewModel.cs` and mapped to Kotlin:
  - `POST /Login` -> auth bearer
  - `GET /Chambers/Guid/{guid}` -> fallback `POST /Chambers`
  - `GET /ChamberConfigs/GetLatest?guid=...` -> hash-validate + decode + apply
- Utilities contract extracted from `UtilitiesPopupViewModel.cs` and mapped to Kotlin:
  - same login + chamber config fetch path for function/update retrieval
  - same manual GUID precedence over active runtime GUID
- Job reports/signature contract extracted from `JobReportContentViewModel.cs` and mapped to Kotlin:
  - `GET /jobreports?start=...&count=...`
  - `GET /jobssummary`
  - `GET /jobdetail?id=...`
  - `PUT /signjob?id=...`

### Kotlin Strict Realignment Implemented

- Added integration-config API client and model contracts:
  - `network/IntegrationConfigApiService.kt`
  - `model/IntegrationConfigModels.kt`
- Settings flow (`SettingsViewModel.kt`) now follows MAUI server sequence and branch order:
  - GUID resolution (manual GUID branch first)
  - login + bearer
  - chamber lookup/create
  - latest config fetch + SHA256 validation + decode + apply
- Global data semantics (`GlobalData.kt`) updated to persist per-GUID config state and apply attribute payloads:
  - `updateConfiguration(...)`, `updateLocalConfig()`, attribute mapping
  - `Proceadures` type-4 function mapping into device configs
- Utilities flow (`DeconViewModel.kt`, `UtilitiesDialog.kt`, `DeconScreen.kt`) now supports MAUI-equivalent server-backed function/update actions:
  - `Update Functions` fetch from config server
  - `Check For Updates` using latest chamber config revision/hash
  - `Update Device` sends update packet to device `PUT /config`
- Job report flow (`JobReportViewModel.kt`, `JobReportScreen.kt`, `DeviceApiService.kt`) moved to MAUI-equivalent endpoint and paging semantics:
  - server paging by `start/count` + summary-driven navigation
  - sign refresh behavior via server re-fetch
  - detail fetch through `jobdetail`
- Data layer semantics (`ConfigDao.kt`, `ConfigRepository.kt`) align to per-GUID lookup/observe/update behavior.

### Unavoidable / Remaining Deltas (Documented)

- MAUI utility GUID fallback reads device registers directly before server fetch; Kotlin currently uses manual GUID or loaded global GUID (no explicit Modbus register GUID read fallback in utilities).
- MAUI USB/local-source config import path is not fully implemented in Kotlin settings flow (server parity path implemented; local-source toggle currently reports unsupported on Android build).
- MAUI popup/messenger signaling model (`WeakReferenceMessenger` loading/finished tokens) remains platform-specific and is represented by Compose state updates instead.
