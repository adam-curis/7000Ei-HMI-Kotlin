# MAUI → Kotlin Strict Parity Matrix

Source of truth: MAUI `main` (7000Ei-HMI). Target: Kotlin app (7000Ei-HMI-Kotlin).  
Definition of done: pixel-close visual parity and behavioral parity for all critical flows.

---

## 1. Design Tokens (Must-Match)

### 1.1 Colors
| Token | MAUI value | Kotlin target | Usage |
|-------|------------|---------------|--------|
| Primary | #512BD4 | Same | Shell, switches, default accent |
| Secondary | #DFD8F7 | Same | Primary container |
| Tertiary | #2B0B98 | Same | On-primary-container |
| **Button/CTA** | **#1C4CA1** | **#1C4CA1** | All primary buttons, borders, links (Start, Update, Status, etc.) |
| **Body text** | **#595959** | **#595959** | Labels, body, grid text |
| **Loading/activity** | **#0A6CBF** | **#0A6CBF** | ActivityIndicator, loading text |
| **Abort/error** | **#EA3323** | **#EA3323** | Abort button, error states |
| **Grid header bg** | **#dcdde1** | **#dcdde1** | DataGrid header background |
| **Error banner blink** | Red / Transparent | Same | Landing error strip |
| BoolDisplay true | Blue | Same | Status popup ellipse (true) |
| BoolDisplay false | White | Same | Status popup ellipse (false) |
| MessageDisplay state | Red / Green | Same | Status message color by state |
| White / Black | White, Black | Same | Surfaces, text |
| Gray scale | #E1E1E1 … #141414 | As in Colors.xaml | Disabled, borders, secondary text |

### 1.2 Typography
| Role | MAUI | Kotlin (sp) | Notes |
|------|------|-------------|--------|
| Page/section title | 40px Bold | 40sp Bold | Start popup title, Status "System Status" |
| Dialog title | 40px Bold | 40sp Bold | Question popup |
| Subtitle / recipe name | 25px Bold | 25sp Bold | Enclosure/recipe, body emphasis |
| Body large | 17px | 17sp | Buttons, body, labels |
| Body / list | 20px | 20sp | Grid cells, status list, settings labels |
| Header (grid/section) | 23px Bold | 23sp Bold | Grid header, section headers |
| Small / hint | 14–18px | 14–18sp | Hints, secondary |
| Landing time/date | 30px Semibold | 30sp SemiBold | Top bar |
| Error message (strip) | 23px Bold | 23sp Bold | Landing error |
| Font family | OpenSansRegular, OpenSans-Semibold | Match or bundle equivalent | App-wide |

### 1.3 Spacing & Sizing
| Element | MAUI | Kotlin |
|---------|------|--------|
| Button min height | 44 | 44.dp |
| Button corner radius | 5–8 | 5–8.dp |
| Landing bottom nav height | 100 | ~100.dp (icon buttons) |
| Landing top row | 1* (flex) | Proportional: time | error | date |
| Content area | 10* (flex) | Majority of height |
| Loading overlay border radius | 20 | 20.dp |
| Loading overlay padding | 30 | 30.dp |
| Settings padding | 50,50,0,0 | 50.dp start/top |
| Vertical spacing (stack) | 10–20 | 10–20.dp |
| Grid row height (reports) | 70–75 | 70–75.dp |
| Grid header height | 75 | 75.dp |

### 1.4 Icons & Assets (from MAUI Resources/Images)
- settings.png — Settings tab
- home.png — Decon/Home tab
- file.png — Job Reports tab
- close.png — Close in popups (60px height in MAUI)
- utility.png — Device utilities
- gauge.png — System status (text + icon button)
- skei.png — Device image in Decon (300px height)
- edit.png, delete.png — User admin grid (40×40)
- addperson.png — Add user
- lock / visibility (Sign, View in job reports)

---

## 2. Shell & Landing (Route: Landing)

| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Layout | Top bar (time, error, date) + center content + bottom icon bar (3 tabs) | Same: top row with time left, error center (blinking when error), date right; content fills middle; bottom bar with 3 icon buttons |
| Nav pattern | Bottom: Settings, Home, Job Reports (ImageButtons, 100px) | Bottom icon bar, 3 items, equivalent size; no left rail as primary nav |
| Secret entry | Tap on date → PIN (or bypass) → Secret | Date tap opens PIN then Secret; same gate |
| Time format | Respects TimezonePreferenceService (Local/UTC) | Same; time/date reflect preference |
| Error state | Error strip center, blinking bg Red/Transparent, message text white bold | Same; blink ~1s; strip full width center |
| Loading | Overlay: white rounded card, ActivityIndicator #0A6CBF 80×80, "Initializing…" #0A6CBF 20sp Semibold | Same copy and colors |
| Content swap | Single content area; nav command swaps view (Decon, JobReport, Settings, UserAdmin, AuditLog, System) | Same routes; System → sub-menu (Display Formats, Secret) |

---

## 3. Screens (Content Views) Parity

### 3.1 Decon (Home)
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| List | SfListView of devices | LazyColumn/cards per device |
| Per device | Device image (skei.png 300), name (40px bold #595959), serial (17px), status (25px), Utilities button (utility.png), Status button (gauge.png + "System Status" 25px #1C4CA1), enclosure/recipe ComboBox, Start Cycle button (#1C4CA1 25px) | Same info and actions; same colors and approximate sizes |
| Running | Phase name 40px, recipe 25px, phase/total progress bars, Abort button (#EA3323) | Same layout and colors |
| Padding/margin | 10, Border 10 | ~10.dp |

### 3.2 System (Sub-shell)
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Layout | Grid *,2.4*: left menu (SfListView CurisMenuItem), right content | Left menu ~1 part, right content ~2.4 parts; same items |
| Menu | User Administration, Audit Log, Display Format, Update (Settings) | Same 4 entries; selection shows corresponding content |
| Content | Swap: UserAdministration, AuditLog, DisplayFormats, Settings | Same |

### 3.3 Settings (Update)
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Layout | VerticalStackLayout Padding 50,50,0,0 Spacing 20 | 50.dp start/top, 20.dp spacing |
| Rows | App SN, Version, Last Updated, Current Config, Server Version (label + value, 20px #595959, value Bold) | Same rows and style |
| Actions | Check For Updates, Update App (when CanUpdate), Local Update (when ShowLocalUpdate); buttons #1C4CA1 White Bold 17px CornerRadius 5 | Same visibility rules and button style |
| Local/USB | ShowLocalUpdate when UseLocalConfigSource; Local Update runs file picker + config apply | Parity: either implement local file picker + decode or document approved Android alternative with same outcome |

### 3.4 Job Reports
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Grid | SfDataGrid, RowHeight 70, header #dcdde1 #595959 23px Bold, cells 20px #404040 | Table with same column set and row/header heights and colors |
| Columns | ID, Enclosure, Recipe, Result, Start Time, Stop Time, Sign (lock), View (eye) | Same; time columns respect UTC/Local |
| Pagination | First, Prev, Next, Last | Same |
| Loading | ActivityIndicator #404040 center | Same |

### 3.5 User Administration
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Grid | Height 500, Row 70, header #dcdde1 #595959 23px Bold; FullName 300, Admin, Phone 200, Edit (edit.png 40×40), Delete (delete.png 40×40) | Same columns and actions; edit/delete icons |
| Add | ImageButton addperson.png 40×40, Add User | Same; "Add User" button or icon |

### 3.6 Audit Log
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Grid | SerialNumber 125, Entry 400, Timestamp 200 (timezone-aware) | Same columns; timestamp converter for Local/UTC |
| Style | Header #dcdde1, text #595959 / #212121 | Same |

### 3.7 Display Formats
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Layout | Padding 50,50,50,0 Spacing 20 | Same |
| Timezone | Label "Timestamp Display" 24px Bold; UTC [Switch] Local 18px; hint below | Same; UseLocalTime binding |
| Language | Label "Language" 24px Bold; Picker Width 230; Apply button #1C4CA1 17px | Same; Apply applies language |

### 3.8 Secret
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Top section | "Update Source", "Use USB config source" Switch; "Utilities Update Source", "Use USB function source", "Use manual GUID" Switch; Manual GUID Entry + Apply; "Bypass PINs" Switch | Same toggles and manual GUID flow; layout ColumnDefinitions="*,*,*" top row |
| (Optional) | Devices / Enclosures / Instruction sets (if uncommented in MAUI) | If present in MAUI build, match in Kotlin |

---

## 4. Dialogs (Popups) Parity

### 4.1 StartPopup → StartDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 1050×650, White, Padding 10 | Approximate: large dialog; 1050×650 or scale to % screen |
| Title | "Start Decon Cycle" 40px #595959 center | Same |
| Close | ImageButton close.png 60 height, top-right | Same |
| Left column | Enclosure label 17px + value 25px Bold; Recipe label 17px + value 25px Bold (#595959) | Same |
| Right column | Estimated duration, Estimated curoxide use (mL), Recipe revision (17px label + Bold value) | Same |
| Buttons | Start Instructions 275px width #1C4CA1 White Bold 17px CornerRadius 5 (when ShowInstructionsButton); Confirmation label when Ready; Begin Cycle 275px same style, enabled when Ready | Same visibility and enable logic; same sizes/colors |

### 4.2 StatusPopup → StatusDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 800 width, dynamic height, White, Stroke 3 #1C4CA1, Padding 10 | Same; border 3.dp #1C4CA1 |
| Title | "System Status" 35px #595959 center; Close top-right 60 | Same |
| Gauges | List: Value 20px Bold #595959, Name 20px #595959 (format 00.00) | Same; no placeholder bars—value + name |
| MessageDisplays | Name 20px #595959, Message 20px Red/Green by State | Same |
| BoolDisplays | Name 20px #595959; Ellipse 35×35 Stroke #595959, Fill Blue/White by State | Same; ellipse or equivalent indicator |

### 4.3 SignaturePopup → SignatureDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 850×600, White, rounded 10, Padding 20, Stroke #1DACDD 1 | Same approximate size and border |
| Content | Job name, result text, warning if UserEarlyAbort; User ComboBox; Password Entry; Cancel (if FromReports), Continue | Same fields and logic |

### 4.4 UtilitiesPopup → UtilitiesDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 1250×650 | Approximate or scaled |
| Content | System function ComboBox, Description, Start/Stop, System Status, Device revision, Update Device, Update System Functions | Same actions and layout |

### 4.5 QuestionPopup → QuestionDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 647.2×400, White, CornerRadius 10, Stroke #1DACDD 1, Padding 15 | Same |
| Title | 40px Bold #595959 | Same |
| Question | 25px #595959 | Same |
| No | White bg, Stroke #1C4CA1 3, Text #1C4CA1 30px, Height 75 | Same |
| Yes | #1C4CA1 bg, White text 30px, Height 75 | Same |

### 4.6 LoadingPopup → LoadingDialog/Overlay
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 150×150, White, CornerRadius 10, Padding 15 | Same |
| Content | ActivityIndicator Black Scale 3 | Same (dark indicator) |

### 4.7 InfoPopup → InfoDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Usage | Init error, system messages, "Acknowledge" for errors | Same; Title + Info text + Proceed/Acknowledge |

### 4.8 PinPopup → PinDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Usage | PIN entry; Secret=true for secret access; Message; MustBeAdmin for admin ops | Same prompts and validation |

### 4.9 JobDetailPopup → JobDetailDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Layout | PDF viewer; Close, Save Report; loading while generating | Same; PDF display + actions |

### 4.10 InstructionPopup → InstructionDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 970×600 | Approximate |
| Content | Language toggle (ViewIn), instruction list with checkboxes, Select All, Continue | Same |

### 4.11 UserPopup → UserDialog
| Criterion | MAUI | Kotlin acceptance |
|-----------|------|--------------------|
| Size | 410×500, rounded, Azure-like bg in MAUI | Same fields: FullName, Admin, Phone, PIN; Cancel (e.g. LightPink), Save (e.g. LightGreen) or match MAUI |

---

## 5. Workflow Acceptance Criteria

### 5.1 Startup
- Init: 3 attempts, 2s delay between; on success set SystemReady, model/serial from chamber config; on failure show Info popup with init error (no silent fail).
- NotifyIfNoDevices: if no devices, show Info "Unable to load decontamination interface…".
- Loading overlay shown during init; dismissed when done.

### 5.2 Error acknowledgment
- ReceiveError: persist error, audit log; if not ReadOnlyMode then show PIN popup (or Info with Acknowledge if BypassPins); on acknowledge call UpdateError(true), audit who acknowledged.

### 5.3 Secret access
- Navigate "secret": if BypassPins show Secret; else PinPopup (Secret=true); on valid PIN show Secret.

### 5.4 Decon flow
- Select enclosure/recipe → Start → StartPopup with metadata; Instructions button if enabled → Instruction popup → PIN if required → Begin Cycle; running state with phase/progress/Abort; completion → Signature popup then post-instructions if any.

### 5.5 Settings/Update
- Check Updates: when !UseLocalSource, hit GetLatest?guid=; compare versions; set CanUpdate when server > current.
- Update App: admin PIN (or bypass) → apply server config (login, chamber, config decode, hash verify, UpdateConfiguration).
- Local Update: when UseLocalSource, file picker for chamber config + item attributes; decode, hash verify, apply, same outcome as server path where applicable.

### 5.6 Job reports
- Load from device jobssummary; pagination; timezone-aware Start/Stop columns; Sign → PIN → signjob API; View → job detail PDF.

### 5.7 User administration
- Load users from device/API; grid with Edit/Delete; Add User; UserPopup save/delete; confirm delete with Question dialog.

---

## 6. Route & Entry-Point Parity

| Route | MAUI entry | Kotlin acceptance |
|-------|------------|--------------------|
| Home (Decon) | Bottom "Home" | Same |
| Job Reports | Bottom "Job Reports" | Same |
| System | Bottom "Settings" tab → SystemContentView | Single "Settings" tab that shows System (sub-menu: User Admin, Audit Log, Display Formats, Update) or direct Update screen per MAUI menu structure |
| User Admin | System → User Administration | Same |
| Audit Log | System → Audit Log | Same |
| Display Formats | System → Display Format | Same |
| Update | System → Update (Settings content) | Same |
| Secret | Date tap → PIN → Secret | Same |

Note: MAUI bottom bar has only 3 buttons (Settings=system, Home, Job Reports). System content then shows sub-menu. Kotlin must match this: bottom 3 tabs, with "Settings" opening the system sub-shell (User Admin, Audit Log, Display Format, Update), not a separate 5-tab bar.

---

## 7. Checklist Summary

- [ ] Design tokens: colors #1C4CA1, #595959, #0A6CBF, #EA3323, #dcdde1; type scale; spacing.
- [ ] Shell: top bar + center content + bottom 3 icon tabs; no left rail as main nav.
- [ ] Loading overlay: white card, #0A6CBF indicator and text.
- [ ] Error strip: center, blink, Red/Transparent.
- [ ] Secret: date tap → PIN → Secret.
- [ ] All screens: Decon, System, Settings, Job Reports, User Admin, Audit Log, Display Formats, Secret—layout and copy match.
- [ ] All dialogs: Start, Status, Signature, Utilities, Question, Loading, Info, Pin, JobDetail, Instruction, User—size, content, and actions match.
- [ ] Workflows: startup (3 retries, Info on fail), error ack (PIN/audit), decon (start → instructions → PIN → run → sign), settings (check/update/local), job report sign/view, user CRUD.
- [ ] Icons/assets: settings, home, file, close, utility, gauge, skei, edit, delete, addperson, lock, visibility (or equivalents).
