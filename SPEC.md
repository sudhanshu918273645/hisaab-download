# SPEC — Hisaab (Digital Khata for Small Shops)

**Status:** DRAFT — awaiting approval
**Version:** 1.0 (V1 scope)
**Date:** 2026-11-28
**Owner:** ACER
**App name:** `Hisaab` (placeholder, changeable)

> **IP note:** This spec is built only from *generic khata-app concepts* (ledger, party,
> balance, reminder). No name, logo, icon, string, color, layout or code from any
> existing app is copied. All copy, palette, components and illustrations are original.

---

## 1. Objective

Build an **offline-first Android app** that lets a small shop owner (kirana, medical,
salon, mobile shop, cloth shop) track who owes them money and whom they owe — in under
3 taps per entry, in Hindi or English, without internet.

**Primary user:** 25–50 year old shop owner. Low tech comfort. Uses one hand while
standing at the counter. Reads Hindi more comfortably than English.

**Success looks like:**
- A new user finishes onboarding and records their first entry in **< 90 seconds**.
- Adding a credit/payment entry takes **≤ 3 taps** (after typing the amount).
- 1000 customers + 20,000 entries: list scroll stays smooth (no dropped frames).
- App is fully usable in **airplane mode**, forever.
- Monthly statement PDF can be generated and shared on WhatsApp in **< 5 seconds**.

**Non-goals for V1:** cloud sync, multi-device, staff accounts, GST invoicing,
inventory, loans, subscription. (Server sync must remain *possible* via Repository
interfaces, but no networking code ships in V1.)

---

## 2. Assumptions I'm making (correct me now)

1. **Single shop per install.** No multi-shop switcher in V1 (`shop` table has 1 row).
2. **Single user (the owner).** No login, no account, no OTP. PIN/fingerprint is the
   only gate.
3. **Money stored as `Long` paise.** All display goes through one formatter
   (Indian grouping: `₹1,25,000`).
4. **Balance sign convention:** `net = Σ GAVE − Σ GOT` from the shop's point of view.
   - `net > 0` → shop will **receive** → "Lena hai"
   - `net < 0` → shop will **pay** → "Dena hai"
5. **Colour semantics** (this one needs your yes/no — see Open Question Q1):
   green = "Lena hai" (money coming in), red = "Dena hai" (money going out).
6. **Photos** are copied into app-private storage; we store a *relative filename*,
   never an absolute `content://` URI (those expire).
7. **Backups** are JSON files written through the Storage Access Framework — so we
   request **zero storage permissions**.
8. **Reminders** fire through WorkManager (inexact, ±15 min is acceptable) — no
   `SCHEDULE_EXACT_ALARM` permission.
9. **Voice parsing is rule-based** (regex + Hindi number words), not an ML model. It is
   a pure Kotlin function, so it is fully unit-testable without a microphone.
10. **Desktop/C++ version is out of scope** for this spec. Android only, as instructed.

---

## 3. Capability map

The V1 request bundles eleven independently testable capabilities. Build order below is
also the review order.

| Module id | Responsibility | Depends on |
|---|---|---|
| `core-data` | Room DB, entities, DAOs, repositories, money + date utils | — |
| `core-ui` | Design system: theme, colors, type, shared components | — |
| `onboarding` | Language, shop profile, PIN + biometric setup | `core-data`, `core-ui` |
| `parties` | Customers/Suppliers CRUD, contact import, search/sort | `core-data`, `core-ui` |
| `ledger` | Party ledger screen, add/edit entry, running balance, undo | `core-data`, `core-ui`, `parties` |
| `dashboard` | Home totals, net position, party list with balances | `core-data`, `core-ui`, `ledger` |
| `reminders` | Templates, WhatsApp/SMS share, due-date notifications | `core-data`, `core-ui`, `ledger` |
| `reports` | Statement PDF, full-khata PDF/CSV, date range, share | `core-data`, `ledger` |
| `backup` | JSON export/import, daily auto-backup | `core-data` |
| `voice` | SpeechRecognizer → parse → confirm screen | `core-data`, `ledger` |
| `settings` | Language, theme, PIN, templates, backup, about | all |

**Build order:** `core-data` → `core-ui` → `onboarding` → `parties` → `ledger` →
`dashboard` → `reminders` → `reports` → `backup` → `voice` → `settings` + polish.

---

## 4. Feature specification (V1)

### F1 — Onboarding
Three steps, skippable-back, one primary action per screen.

1. **Language** — Hindi / English (radio cards, live preview of one sample sentence).
2. **Shop profile** — Shop name (required), owner name (required), phone (required,
   10 digits, validated; used only for PDF header + reminder signature).
3. **Lock** — 4-digit PIN (enter twice). Optional "fingerprint bhi chalu karo" toggle
   shown only if `BiometricManager.canAuthenticate() == SUCCESS`.

**Acceptance:** killing the app mid-onboarding resumes at the unfinished step. After
step 3, app opens directly on Home and never shows onboarding again.

### F2 — App lock
- On cold start and on return after >30 s in background → PIN screen.
- 5 wrong attempts → 30 s lockout (in-memory only).
- Biometric prompt appears automatically if enabled; PIN is always the fallback.
- PIN is stored as `PBKDF2(pin, randomSalt, 120k iterations, SHA-256)` — never plaintext.

**Acceptance:** PIN change requires old PIN. Forgetting PIN = no data recovery (stated
clearly in Settings → About).

### F3 — Customers & Suppliers
- Two tabs: **Customers** / **Suppliers**. Same data table, filtered by `type`.
- List row: avatar initials, name, phone, balance chip (coloured + signed).
- Add / edit / delete (soft delete + 5 s undo snackbar).
- **Import from contacts**: requests `READ_CONTACTS` only when the button is tapped,
  with a one-line reason. Multi-select list → bulk create as Customers.
- Search: name or phone, debounced 250 ms, matches anywhere in the string.
- Sort: *Sabse zyada baaki* (default) / *Latest* / *Naam (A–Z)*.
- Duplicate phone warning when adding (non-blocking).

**Acceptance:** 1000 parties load without a visible jank; search returns in <100 ms.

### F4 — Khata entries
Entry types, stored as `GAVE` / `GOT` (from the shop's point of view):

| Type | Customer label | Supplier label |
|---|---|---|
| `GAVE` | "Udhaar diya" | "Paise diye" |
| `GOT` | "Paisa mila" | "Maal liya" |

Fields: amount (custom numpad, required, > 0), type, note (optional, 120 chars),
date (default today, date picker, future dates blocked), optional photo (camera or
gallery, compressed to ≤ 1080 px / ≤ 300 KB, stored app-private).

- Edit and delete any entry; delete is soft (`isDeleted = 1`) with 5 s undo.
- Haptic tick on each numpad key.

**Acceptance:** from Home, tapping a party → tapping a type → entering amount and
saving = **3 taps**. Amount entered as `1250` displays and stores as `125000` paise.

### F5 — Party ledger
- Header card: name, phone, big net balance with "Lena hai" / "Dena hai" label, and a
  "Settled" state when net = 0.
- Two sticky action buttons at the bottom (thumb zone): **Udhaar diya** / **Paisa mila**
  (labels flip for Suppliers).
- Entry list grouped by date, newest first, with **running balance** shown per row.
- Entry row shows: type icon, note, time, amount (signed), running balance.
- Tap entry → detail sheet with photo preview, edit, delete.
- Call / WhatsApp shortcuts in the header.

**Acceptance:** running balance of the last row always equals the header net balance.

### F6 — Home dashboard
- Net position card: **Total lena hai** (sum of positive party nets) and
  **Total dena hai** (sum of absolute negative party nets), plus **Net**.
- Quick actions row: **Naya customer**, **Voice entry**.
- "Aaj ka kaam" strip: entries added today (count + amount).
- Party list (customers by default) with search + sort, each row showing its balance.
- Tap row → ledger. Long-press → quick reminder.

**Acceptance:** dashboard totals recompute correctly after any add/edit/delete
(verified by a unit test on the repository query).

### F7 — Reminders
- **Share message**: one tap on a party (from ledger or long-press) opens a bottom sheet
  with a pre-filled, polite, editable message in the selected language, then
  **WhatsApp** or **SMS** intent. Message auto-includes name, amount, shop name.
- **Template editor** in Settings: placeholders `{name}`, `{amount}`, `{shop}`.
  Default Hindi + English templates ship with the app.
- **Due date**: set on a party → WorkManager schedules a one-off notification at 10:00
  local on the due date. Tapping the notification opens that party's ledger.
- Reminders tab lists: overdue, due today, upcoming, and done.

**Acceptance:** notification survives app kill and device reboot (`BOOT_COMPLETED`
re-schedules pending reminders). Permission `POST_NOTIFICATIONS` is requested at the
moment the first reminder is created, not at launch.

### F8 — Reports
- **Party statement PDF**: header (shop name, owner, phone, date range), table of
  entries with running balance, closing balance, footer with generated-on date.
- **Full khata PDF**: one section per party with its closing balance, plus a summary
  page (total receivable / payable / net).
- **CSV export** of all entries for the date range.
- Date range picker with presets: *Is mahine*, *Pichhle mahine*, *Is saal*, *Custom*.
- Share sheet → WhatsApp / Drive / any app via `FileProvider`.

**Acceptance:** 500-entry statement renders in < 5 s on a mid-range device and shares
without external storage permission.

### F9 — Backup & restore
- **Export**: JSON file (`hisaab-backup-YYYY-MM-DD-HHmm.json`) via SAF
  `ACTION_CREATE_DOCUMENT`. Contains schema version, shop, parties, entries, reminders,
  templates, settings.
- **Import**: SAF `ACTION_OPEN_DOCUMENT` → validate schema version → choose
  *Merge* or *Replace* → confirm dialog with counts.
- **Encryption**: AES-256-GCM with a key derived from the user's PIN (PBKDF2). If the
  user forgets the PIN, the backup is unrecoverable — stated in the UI.
- **Auto daily backup**: WorkManager at ~02:00 writes to app-private
  `backups/` folder, keeps the last 7 files.

**Acceptance:** round-trip export → wipe → import reproduces identical balances.

### F10 — Voice entry (differentiator)
1. Mic FAB → `RECORD_AUDIO` requested on first use with a reason line.
2. `SpeechRecognizer`, `hi-IN` primary, `en-IN` fallback. Live partial results shown.
3. Parser (`VoiceEntryParser`, pure function) extracts:
   - **Amount**: digits (`500`, `1.5k`, `2 hazaar`) or Hindi words
     (`paanch sau`, `do hazaar paanch sau`).
   - **Type**: `udhaar|udhar|diya|de diya` → `GAVE`; `mila|liya|jama|wapas` → `GOT`.
   - **Party name**: leftover tokens after removing amount/type/stopwords
     (`ke`, `ko`, `se`, `ji`, `ne`).
4. **Confirm screen** shows three editable chips — *Kaun*, *Kitna*, *Kya* — plus the raw
   transcript. Nothing is saved until the user taps **Sahi hai, save karo**.
5. If the name matches no party → offer *"Naya customer banao"* inline.
6. If the amount is missing → highlight that chip and open the numpad.

**Acceptance:** `"Sharma ji ke 500 udhaar"` → name `Sharma ji`, amount `₹500`,
type `GAVE`. Covered by at least 20 unit tests (Hindi, Hinglish, English, edge cases).

### F11 — Settings
Language, theme (System/Light/Dark), PIN change, biometric toggle, reminder template
editor, backup/restore, auto-backup toggle, app version + About (with the
"forgot PIN = data lost" warning).

---

## 5. Screen list (16 screens + 2 sheets)

| # | Screen | Purpose | Entry point | Primary action |
|---|---|---|---|---|
| S1 | `LanguagePicker` | Pick Hindi/English | First launch | "Aage badho" |
| S2 | `ShopProfile` | Shop + owner + phone | Onboarding step 2 | "Aage badho" |
| S3 | `PinSetup` | Create PIN, opt-in biometric | Onboarding step 3 | "Shuru karo" |
| S4 | `Lock` | Unlock with PIN/biometric | Cold start, resume | "Khuló" (auto) |
| S5 | `Dashboard` | Totals + party list | App home (tab 1) | "Naya customer" |
| S6 | `Parties` | Customers/Suppliers tabs, search, sort | Tab 2 | "Naya" |
| S7 | `PartyForm` | Add/edit party | FAB, ledger menu | "Save karo" |
| S8 | `PartyLedger` | Running balance + entries | Row tap | "Udhaar diya" |
| S9 | `EntryForm` | Amount, type, note, date, photo | Ledger buttons | "Save karo" |
| S10 | `EntryDetail` | View/edit/delete one entry | Ledger row tap | "Edit" |
| S11 | `Reminders` | Overdue / today / upcoming / done | Tab 3 | "Bhejo" |
| S12 | `Reports` | Statement + khata export, date range | Tab 4 | "PDF banao" |
| S13 | `BackupRestore` | Export/import JSON, auto-backup toggle | Settings | "Export karo" |
| S14 | `VoiceConfirm` | Confirm parsed voice entry | Mic FAB | "Sahi hai, save karo" |
| S15 | `Settings` | Language, theme, PIN, templates, about | Dashboard top-right | — |
| S16 | `About` | Version, licence, data warning | Settings | — |
| B1 | `ReminderSheet` | Pick channel + edit message | Long-press / ledger | "WhatsApp" |
| B2 | `TemplateEditor` | Edit reminder template | Settings | "Save" |

**Bottom navigation (4 tabs):** `Dashboard` · `Parties` · `Reminders` · `Reports`.
Settings sits behind a gear icon on Dashboard (keeps the bar at 4 items, thumb-friendly).

---

## 6. Navigation graph

```
app
├── onboarding_graph                      (start only if shop not created)
│   ├── language
│   ├── shop_profile
│   └── pin_setup
│
├── lock                                  (start if PIN set && session locked)
│
└── main_graph                            (Scaffold + bottom bar)
    ├── dashboard                         ← tab 1
    ├── parties?tab={customers|suppliers} ← tab 2
    ├── reminders                         ← tab 3
    ├── reports                           ← tab 4
    │
    ├── party/{partyId}                   (bottom bar hidden)
    │   └── entry/{entryId}               (detail sheet)
    ├── party_form?partyId={partyId}
    ├── entry_form?partyId={partyId}&type={GAVE|GOT}
    ├── voice_confirm?draftId={draftId}
    ├── settings
    │   ├── template_editor
    │   ├── backup_restore
    │   └── about
    └── reminder_sheet/{partyId}           (modal bottom sheet)
```

**Navigation rules**
- Bottom bar visible on the 4 tab destinations only; hidden on every detail/edit screen.
- Onboarding and Lock are **separate root graphs** — you can never "back" into them.
- Every detail screen has a back arrow top-left *and* system-back support.
- Deep links: `hisaab://party/{id}` (used by reminder notifications only).
- Predictive back gesture supported (Android 14+).

**3-tap entry path (F4 acceptance):**
`Dashboard` → tap party row (tap 1) → tap "Udhaar diya" (tap 2) → numpad amount + "Save
karo" (tap 3).

---

## 7. Data model (Room)

Money: `Long`, **paise**. Dates: `Long` epoch-day for `entryDate`, epoch-millis for
audit timestamps. IDs: `String` (UUID) so future sync never has ID collisions.

```kotlin
@Entity(tableName = "shop")
data class ShopEntity(
    @PrimaryKey val id: Int = 1,          // single row
    val name: String,
    val ownerName: String,
    val phone: String,
    val createdAt: Long,
)

enum class PartyType { CUSTOMER, SUPPLIER }

@Entity(
    tableName = "party",
    indices = [Index("type"), Index("name"), Index("phone")]
)
data class PartyEntity(
    @PrimaryKey val id: String,
    val name: String,
    val phone: String?,
    val type: PartyType,
    val note: String?,
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: Int = 0,               // 0=local, reserved for future sync
)

enum class EntryType { GAVE, GOT }

@Entity(
    tableName = "entry",
    indices = [Index("partyId", "entryDate"), Index("isDeleted")]
)
data class EntryEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val amountPaise: Long,                // always > 0
    val type: EntryType,
    val note: String?,
    val entryDate: Long,                  // epoch-day
    val photoFile: String?,               // relative filename, never a URI
    val isDeleted: Boolean = false,
    val createdAt: Long,
    val updatedAt: Long,
    val syncState: Int = 0,
)

@Entity(tableName = "reminder", indices = [Index("partyId"), Index("dueDate")])
data class ReminderEntity(
    @PrimaryKey val id: String,
    val partyId: String,
    val dueDate: Long,                    // epoch-day
    val message: String?,
    val status: ReminderStatus,           // PENDING | DONE | SNOOZED
    val createdAt: Long,
)

@Entity(tableName = "reminder_template")
data class ReminderTemplateEntity(
    @PrimaryKey val id: String,
    val lang: String,                     // "hi" | "en"
    val body: String,                     // {name} {amount} {shop}
)

@Entity(tableName = "app_settings")
data class SettingEntity(
    @PrimaryKey val key: String,
    val value: String,
)
```

**Balance query (single source of truth, used by ledger + dashboard):**

```sql
SELECT partyId,
       SUM(CASE WHEN type = 'GAVE' THEN amountPaise ELSE -amountPaise END) AS net
FROM entry
WHERE isDeleted = 0
GROUP BY partyId
```

**DB:** `hisaab.db`, version 1, `exportSchema = true`, schema JSON committed to
`app/schemas/` so future migrations are reviewable.

**Security:** SQLCipher (`net.zetetic:sqlcipher-android`) with a 32-byte random
passphrase generated on first run and wrapped by an **Android Keystore** AES key. Never
stored in plain preferences. *(Decision to confirm — see Q3.)*

**Migration policy:** destructive migrations are **forbidden** once real user data
exists. Every schema change ships a `Migration` object + a migration test.

---

## 8. Design system (outline — full detail in Step 2)

**Palette (original, Material 3 tokens)**

| Token | Light | Dark | Use |
|---|---|---|---|
| `primary` | `#0F766E` deep teal | `#5EEAD4` | Buttons, active nav |
| `onPrimary` | `#FFFFFF` | `#00312C` | |
| `secondary` | `#4338CA` indigo | `#A5B4FC` | Accents, links |
| `surface` | `#FCFCFB` | `#101413` | Background |
| `surfaceContainer` | `#FFFFFF` | `#1A1F1E` | Cards |
| `creditGreen` | `#15803D` | `#4ADE80` | "Lena hai", GOT rows |
| `debitRed` | `#B91C1C` | `#FCA5A5` | "Dena hai", GAVE rows |
| `outline` | `#D6D3D1` | `#3F4947` | Dividers |

No pure black, no pure white surfaces in dark mode; contrast verified ≥ 4.5:1 for body
text and ≥ 3:1 for large text/icons (WCAG AA).

**Typography**
- Latin + numerals: **Inter** (tabular figures enabled so amounts align in columns).
- Devanagari: **Noto Sans Devanagari**.
- Scale: `displayAmount` 40sp/600 (balance), `title` 20sp/600, `body` 15sp/400,
  `label` 13sp/500, `amountRow` 16sp/600 tabular.
- All text sizes in `sp`; layout never uses fixed `dp` widths for text.

**Core components (built once, reused)**
`AmountText` (Indian grouping + colour by sign) · `BalanceChip` · `PartyAvatar`
(initials, deterministic colour from name hash) · `PrimaryButton` (56dp) ·
`EntryRow` · `EmptyState` (original vector illustration + one line + one action) ·
`NumpadSheet` (custom amount pad with haptics) · `SkeletonList` · `UndoSnackbar` ·
`SectionHeader` · `DateRangeField`.

**Motion:** 200–250 ms `FastOutSlowIn` for screen transitions, 150 ms for chips and
snackbars. No decorative looping animation (battery + distraction).

**Accessibility**
- Every icon-only control has `contentDescription`.
- Touch targets ≥ 48×48 dp; 8 dp minimum gap between adjacent targets.
- Respects system font scale up to 200% without clipping (verified on Dashboard,
  Ledger, EntryForm).
- Semantic merge on list rows so TalkBack reads "Sharma ji, lena hai, 500 rupaye" as one
  node.

---

## 9. Non-functional requirements

| Area | Requirement |
|---|---|
| Offline | 100% of V1 features work with no network. No `INTERNET` permission needed. |
| Startup | Cold start to Dashboard < 1.5 s on a mid-range device with 20k entries. |
| List perf | Dashboard/Parties use Paging 3; no main-thread DB access (StrictMode clean). |
| Memory | Bitmaps decoded with `ImageDecoder` + downsampling; no full-size bill photos in memory. |
| Permissions | `READ_CONTACTS`, `RECORD_AUDIO`, `POST_NOTIFICATIONS` only. Requested just-in-time with a reason. `USE_BIOMETRIC` for fingerprint. |
| Privacy | No analytics, no crash SDK, no network calls, no ads in V1. |
| Localisation | All user-visible strings in `values/strings.xml` + `values-hi/strings.xml`. Zero hardcoded strings. |
| Min SDK | 24 (Android 7.0). Target/compile SDK 35. |
| Locale numbers | `NumberFormat.getInstance(Locale("en","IN"))` with grouping size 3,2,2. |

---

## 10. Testing strategy

| Level | Tool | What |
|---|---|---|
| Unit (pure) | JUnit 5 + Truth | `MoneyFormatter`, `VoiceEntryParser`, balance math, date-range presets |
| Unit (DB) | Room in-memory + Robolectric | DAO queries incl. the balance SQL, soft-delete/undo, merge-vs-replace import |
| Repository | JUnit + fake DAO | Dashboard totals, ledger running balance |
| UI | Compose UI test | 3-tap entry flow, undo snackbar, PIN lockout, empty states |
| Manual | Device/emulator | Dark mode, 200% font scale, TalkBack pass, airplane mode |

**Coverage gate:** `core-data` domain logic ≥ 85% line coverage. UI tests cover the
4 critical flows (onboarding → first entry, entry add/edit/undo, reminder share,
backup round-trip). No test may be skipped or deleted to make a build green.

---

## 11. Boundaries

**Always**
- Run `./gradlew :app:testDebugUnitTest` and `:app:assembleDebug` before saying a step
  is done.
- Keep all user-visible text in string resources (both `values` and `values-hi`).
- Money in `Long` paise. No `Double`, no `Float`, anywhere near currency.
- New Room schema change → add a `Migration` + migration test + bump `version`.
- Update this SPEC first if a decision changes, then code.

**Ask first**
- Adding any Gradle dependency beyond the approved list in §12.
- Changing the colour palette or typography.
- Adding a new screen or a 5th bottom-nav tab.
- Anything that adds a new permission.
- Enabling SQLCipher (see Q3).

**Never**
- Copy assets, strings, icons, colours or code from the reference app.
- Store money in `Double`/`Float`.
- Request `INTERNET`, `READ_SMS`, `WRITE_EXTERNAL_STORAGE`, or `SCHEDULE_EXACT_ALARM`.
- Commit secrets, keystores or `local.properties`.
- Delete or `@Ignore` a failing test to get a green build.
- Ship a destructive Room migration.

---

## 12. Approved dependency list (V1)

`androidx.compose:compose-bom` · `material3` · `navigation-compose` · `activity-compose` ·
`lifecycle-viewmodel-compose` · `hilt-android` + `hilt-compiler` + `hilt-navigation-compose` ·
`room-runtime` + `room-ktx` + `room-compiler` (KSP) · `paging-runtime` + `paging-compose` ·
`work-runtime-ktx` + `hilt-work` · `androidx.biometric` · `androidx.security:security-crypto` ·
`kotlinx-serialization-json` · `kotlinx-coroutines-android` · `androidx-core-splashscreen` ·
PDF via `android.graphics.pdf.PdfDocument` (built into the platform — no library).

Test: `junit5` (or JUnit4 + Truth if JUnit5 plugin friction), `truth`, `robolectric`,
`room-testing`, `compose-ui-test-junit4`, `hilt-android-testing`, `turbine`.

**Not allowed in V1:** Retrofit/OkHttp, Firebase, any analytics, any ad SDK, any image
loading library beyond Coil if we decide we need it (ask first).

---

## 13. Commands (planned)

```bash
# Build debug APK
./gradlew :app:assembleDebug

# Unit tests
./gradlew :app:testDebugUnitTest

# Instrumented / Compose UI tests (needs emulator or device)
./gradlew :app:connectedDebugAndroidTest

# Lint
./gradlew :app:lintDebug

# Install on connected device
./gradlew :app:installDebug
```

---

## 14. Project structure (planned)

```
Hisaab/
├── SPEC.md                     # this file
├── settings.gradle.kts
├── build.gradle.kts
├── gradle/libs.versions.toml   # version catalog
└── app/
    ├── schemas/                # exported Room schemas (committed)
    └── src/
        ├── main/java/com/hisaab/app/
        │   ├── HisaabApp.kt            # @HiltAndroidApp
        │   ├── MainActivity.kt
        │   ├── core/
        │   │   ├── data/               # db, entity, dao, converter, repository impl
        │   │   ├── domain/             # models, repository interfaces, use cases
        │   │   ├── ui/                 # theme, components, formatters
        │   │   └── util/               # money, date, haptics, result wrappers
        │   ├── feature/
        │   │   ├── onboarding/ parties/ ledger/ dashboard/
        │   │   ├── reminders/ reports/ backup/ voice/ settings/
        │   └── navigation/             # NavGraph, Routes, BottomBar
        ├── main/res/                   # values, values-hi, drawable (vectors)
        └── test/java/com/hisaab/app/   # unit tests
```

V1 is a **single Gradle module** with package-by-feature. Splitting into `:core:data`,
`:core:ui`, `:feature:*` is a V2 refactor — noted here so it isn't a surprise later.

---

## 15. Code style (one real sample)

```kotlin
// core/domain/usecase/GetPartyBalance.kt
class GetPartyBalance @Inject constructor(
    private val entryRepository: EntryRepository,
) {
    /** Positive = shop will receive ("Lena hai"). Negative = shop will pay. */
    operator fun invoke(partyId: String): Flow<Long> =
        entryRepository.observeNetForParty(partyId)
}
```

Conventions: 4-space indent · `val` over `var` · no `!!` · one class per file · use
cases are single-purpose `operator fun invoke` · Composables are `PascalCase` and take
`modifier: Modifier = Modifier` as the first optional parameter · ViewModels expose a
single `StateFlow<UiState>` (immutable data class) + `Channel`/`SharedFlow` for one-off
events.

---

## 16. Out of scope (V1) — explicitly deferred

Cloud sync, login/OTP, multi-shop, staff roles, inventory, GST invoicing, loans,
subscriptions, coin/rewards, SMS auto-read from bank messages, WhatsApp Business API
automation, iOS, desktop (C++), tablet-specific layouts, widgets, wear OS.

---

## 17. Open questions — please answer before I start coding

| # | Question | My default if you say nothing |
|---|---|---|
| **Q1** | Colour meaning: should **green = "Lena hai"** (money coming to you) and **red = "Dena hai"**? Your prompt said "red = udhaar/baaki", which could mean the opposite. | **REVERSED by owner approval (Slice 3): GOT "Paisa mila" = green/lena, arrow ↙ into the tray; GAVE "Udhaar diya" = red/dena, arrow ↗ out. Person balance stays net > 0 green "Lena hai", net < 0 red "Dena hai", 0 grey "Hisaab saaf".** Authority: `docs/HISAAB_UI_MASTER_SKILL.md §4.5` (DECISION D1). The badge glyph, the amount and the sign all use one ink source (`lena` for GOT, `dena` for GAVE); guarded by `EntryRowVisualTest` in both themes. |
| **Q2** | Supplier entries: are my labels right — `GAVE` = "Paise diye", `GOT` = "Maal liya"? | Yes, use those. |
| **Q3** | Enable **SQLCipher** (encrypted DB, ~4 MB bigger APK, extra setup) or keep plain Room in V1 and encrypt only backups? | Enable SQLCipher. |
| **Q4** | Voice: if the parser can't find an amount, should it **open the numpad** (my plan) or just show an error? | Open numpad. |
| **Q5** | Daily auto-backup to app-private storage — keep 7 days rolling, or also let the user pick a folder via SAF once? | 7 days rolling in app-private only. |
| **Q6** | Do you want a **Hindi-only** default UI (English optional) or **English default** with Hindi switchable? | Hindi default for `hi` locale devices, English otherwise. |
| **Q7** | Package/app id: `com.hisaab.app` ok, or your own domain? | `com.hisaab.app`. |

---

## 18. What "Step 1 done" means

- [x] Capability map with module ids + build order
- [x] Feature spec for all 11 modules with acceptance criteria
- [x] Screen list (16 screens + 2 sheets) with entry points and primary actions
- [x] Navigation graph with routes, bottom-bar rules, deep links, 3-tap path
- [x] Room data model with money-as-paise and a single balance query
- [x] Design system outline (palette, type, components, a11y)
- [x] Non-functional requirements, testing strategy, boundaries, dependency list
- [ ] **Your approval** ← waiting here
- [ ] Step 2: full design system + theme files
