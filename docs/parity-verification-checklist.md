# MAUI→Kotlin Parity Verification Checklist

Run this checklist before release. Compare against MAUI `main` on the same or equivalent device profile.

## Shell & Landing
- [ ] Top bar: time (left), error strip (center, blinks when error), date (right)
- [ ] Time/date respect Display Format (Local vs UTC)
- [ ] Tap date → PIN (or bypass) → Secret screen
- [ ] Bottom bar: 3 icon tabs (Settings, Home, Job Reports), ~100dp height
- [ ] Content area shows Decon / Job Reports / System (sub-menu) / Secret per selection
- [ ] Loading overlay: white card, blue indicator, "Initializing…"
- [ ] Init failure: Info dialog "Initialization Error" + error strip
- [ ] No devices after init: Info dialog "Unable to load decontamination interface…"

## System Sub-tree
- [ ] System screen: left menu (User Administration, Audit Log, Display Format, Update)
- [ ] Right content swaps: User Admin, Audit Log, Display Formats, Settings (Update)
- [ ] Secret: PIN gate (or bypass), then debug/settings view

## Decon
- [ ] Device list/cards with enclosure, recipe, status, Start / Abort / Status / Utilities
- [ ] StartDialog: enclosure + recipe, estimated duration/liquid/revision, Start Instructions (if any), Begin Cycle when ready
- [ ] StatusDialog: 800dp width, blue border, "System Status", gauges (value 00.00 + name), messages (red/green), bool ellipses (blue/white)
- [ ] Instruction dialog before start when pre-instructions exist

## Job Reports
- [ ] Table: ID, Enclosure, Recipe, Result, Start/Stop time (timezone-aware), Sign, View
- [ ] Pagination: First, Prev, Next, Last
- [ ] Sign → PIN → sign API; View → PDF

## Dialogs
- [ ] QuestionDialog: 647×400, No (outline #1C4CA1), Yes (#1C4CA1 fill)
- [ ] PinDialog, InfoDialog, SignatureDialog, UserDialog, JobDetailDialog, LoadingDialog, UtilitiesDialog present and wired

## Design Tokens
- [ ] Primary buttons / CTA: #1C4CA1
- [ ] Body text: #595959
- [ ] Loading/activity: #0A6CBF
- [ ] Abort/error: #EA3323
- [ ] Grid header bg: #dcdde1 where applicable
- [ ] Typography: 40sp titles, 25sp subtitle, 23sp header, 20sp body, 17sp buttons

## Workflows
- [ ] Startup: 3 retries, 2s delay; success → ready + model/serial; failure → init error dialog + strip
- [ ] Secret: date tap → PIN (or bypass) → Secret
- [ ] Decon start: select enc/recipe → Start → (Instructions if any) → Begin → run
- [ ] Settings: Check Updates / Update App / Local Update (or documented Android alternative) flow
- [ ] Job report sign and view PDF

## Blocker / High
- [ ] No crash on init failure or empty devices
- [ ] All routes reachable from bottom nav + System sub-menu
- [ ] PIN gates (Secret, Utilities, Sign, Update) respect Bypass PINs setting
- [ ] Timezone preference applied to clock and report columns

Score: _____ / total items. Target: 95%+ for visual parity; 100% route/dialog existence and critical workflows.
