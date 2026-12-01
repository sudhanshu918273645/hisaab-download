---
name: hisaab-screens
description: Use when building or editing a Hisaab screen layout: splash, intro, get started, onboarding, lock, dashboard, parties, party form, ledger, entry flow, reminders, reports, backup, voice confirm, settings. Contains wireframes, states and layout rules.
---

# Hisaab screens
Source: docs/HISAAB_UI_MASTER_SKILL.md sections 10 and 11.

## 10. Screens: layout and behaviour

Each screen lists its job, a wireframe, states, and what is special. Widths below assume a 360 to 412dp phone. All screens use `HisaabScaffold`.

### 10.1 Splash (every launch)

Job: bridge to the app in under one second. Flat `peacockDeep` background, the Hisaab mark (a small ruled-page glyph with a marigold tick) fading in over 300 ms and scaling 0.92 to 1.0 with `spatial`. No text, no spinner. Use the Android 12+ splash API (`androidx.core:core-splashscreen`) with the same background colour so there is no flash. Exit: cross-fade into the next screen.

### 10.2 Cinematic intro (first launch only)

Job: the emotional hook. Full-screen vertical video `res/raw/intro.mp4` (20 to 24 seconds, 720x1280, H.264, under 8 MB), centred-cropped.

```
+----------------------------+
|                    [Skip]  |   Skip: top-right, 48dp target, 14sp label,
|                            |   white at 90% on a 30% black pill, always visible
|        (video fills)       |
|                            |
|  Copy-pen chhodo.          |   Tagline overlay: bottom-left, 28sp Mukta
|  Bas bolo, hisaab ho gaya. |   SemiBold, white, soft 40% black gradient
|                            |   behind it. Fades in at 2.0 s.
|  o o o                     |   no progress bar needed
+----------------------------+
```

- Autoplay muted, with a small speaker toggle (default off). No auto-advance until the video ends, then a 600 ms fade into Get Started.
- Pause when the app is backgrounded. Release the player in `onDispose`.
- Reduced motion: show the last frame of the video as a still with the tagline, and a "Aage badho" button.
- Placeholder until the real video arrives: a Compose animation of numbers lifting off a ruled page and settling into clean rupee amounts, built from the same `InkRevealText` and `ruledPaper` pieces so it already looks like the app.
- Never shown a second time. "Intro dobara dekho" lives in Settings > About.

### 10.3 Get Started

Job: one decision. Background is the hero gradient full-screen with the ruled paper at 6% and the marigold glow. Layout:

```
+----------------------------+
|                            |
|        [mark]              |
|   Hisaab                   |   titleLarge, white
|   Udhaar ka hisaab,        |   body, white 80%
|   bolke likho.             |
|                            |
|                            |
|  [   Shuru karo   ]        |   PrimaryButton inverted: white fill,
|                            |   peacockDeep label (the only inverted button)
|  Backup se wapas laao      |   GhostButton, white label
+----------------------------+
```

### 10.4 Onboarding (three steps)

A shared frame: back arrow top-left (hidden on step 1), progress dots at top centre (active dot is a 24x8dp pill, inactive 8dp circles, width animates with `spatial`), a title and a one-line helper, content, and the `PrimaryButton` pinned to the bottom above the IME using `imePadding()`. Steps slide 32dp and fade with 260 ms.

**Step 1: Bhasha.** Two large selectable cards (Hindi, English), each 88dp high, with the language name in its own script ("हिन्दी", "English") and a one-line sample ("Aaj ka hisaab" / "Today's ledger"). Selecting changes the whole UI immediately with a cross-fade, and the state survives the activity recreation (stored before restart). Button: "Aage badho".

**Step 2: Dukaan.** Three fields: Dukaan ka naam, Aapka naam, Mobile number (10 digit). Inline validation as soon as the field loses focus. A small lock-icon line: "Ye sirf aapke phone me rehta hai." Button disabled until valid.

**Step 3: Lock.** Four PIN dots at the top (filled when entered, shake 8dp with `spatial` and a haptic on mismatch), the custom numpad below (same keys as 9.9 but 60dp), then a switch row "Fingerprint se bhi kholo" only if the device supports it. Warning line in `overdue` colour with an alert icon: "PIN bhool gaye to data wapas nahi aayega." Button: "Shuru karo". Entering the second PIN auto-submits when 4 digits match.

### 10.5 Lock screen

```
+----------------------------+
|                            |
|        [lock_hero]         |
|   Hisaab                   |
|                            |
|        o  o  o  o          |   PIN dots
|                            |
|   1     2     3            |
|   4     5     6            |   numpad (no suggestion chips)
|   7     8     9            |
|  [fp]    0     <-          |   fingerprint key bottom-left if enabled
|                            |
|   PIN bhool gaye?          |   opens the information sheet only
+----------------------------+
```

States: wrong PIN (dots shake, haptic, message "Galat PIN. 3 mauke bache."), lockout (numpad dims to 38%, countdown "28 sec baad try karo" as a ring), biometric auto-prompt on resume with the numpad always visible as fallback. Lock content must also hide in the recent apps thumbnail (`FLAG_SECURE` on lock and while amounts are visible if the owner turns on "Screen chhupao" in Settings, default off).

### 10.6 Dashboard (Home)

Job: today's scoreboard and the fastest way to the next entry.

```
+----------------------------+
| Namaste, Ramesh ji   [gear]|  titleLarge + greeting; shop name as caption
| Sharma Kirana Store        |
|                            |
| +------------------------+ |
| | Aapko lena hai         | |  BalanceHeroCard (9.5)
| | ₹1,25,000              | |
| | o Dena ₹4,500 | Net .. | |
| +------------------------+ |
|                            |
| Aaj: 6 entry   ₹8,400 diye |  one quiet line, tappable (opens today's entries)
|                            |
| [Sabse zyada baaki v] [..] |  sort/filter chips
| ( Search customer        ) |
| (SK) Sharma ji   ₹1,800    |
|      3 din se    lena hai  |
| (RV) Verma ji    ₹200      |
| ...                        |
|                            |
|       (  mic  )            |  marigold voice button (9.10)
| Home Parties Remind Reports|
+----------------------------+
```

- The hero card collapses on scroll: the amount shrinks into the top bar as "₹1,25,000 lena hai" (a pinned collapsing header with `spatialSlow`).
- Quick actions: instead of a row of icon tiles (a generic pattern), the home has exactly two entry points: the marigold mic and a "+ Naya customer" text button at the end of the sort row. Everything else lives in the tabs.
- Empty (no customers): hero card shows ₹0 with the label "Abhi koi udhaar nahi", the list is replaced by `empty_customers` with the action "Pehla customer jodo".
- The greeting uses the owner's first name with "ji". Time-of-day greetings are not needed.

### 10.7 Parties

Two tabs under the title: Customers and Suppliers (a segmented control, 44dp, `surfaceSunken` track with a sliding `surface` pill). Same list component as the dashboard list, plus a floating "+ Naya" extended button (56dp, peacock, bottom-right, above the nav). Contacts import is the second action in the add sheet ("Contacts se jodo"), requesting `READ_CONTACTS` only then with a one-line reason shown first. Duplicate phone shows a warning line, not a block.

### 10.8 PartyForm

A sheet or full screen with a 72dp avatar preview that updates as the name is typed, name, mobile (optional), note (optional), type toggle (Customer or Supplier), and "Save karo". Delete is a text button at the bottom (`dena` label) that opens the confirmation dialog.

### 10.9 PartyLedger (the most important screen after the numpad)

```
+----------------------------+
| <  Sharma ji     [call][wa]|  top bar
|                            |
| +------------------------+ |
| | Aapko lena hai         | |  compact hero card (gradient, 132dp)
| | ₹1,800                 | |  displayAmount; "Hisaab saaf" if 0
| | [Reminder bhejo]       | |  tonal chip button inside the card
| +------------------------+ |
|                            |
|  | [  Aaj  ]               |  ruled paper background + red margin line
|  | (down-left) ₹200  Mila |  GOT bubble, left
|  |           Baaki ₹1,800  |
|  |        Udhaar ₹500 (up)|  GAVE bubble, right
|  |        Baaki ₹2,000     |
|  | [ 12 Nov ]              |
|  ...                       |
| [ Paisa mila ][ Udhaar diya]|  GaveGotBar (9.8)
+----------------------------+
```

Behaviour:
- The list opens scrolled to the **newest** entry at the bottom (chat style) and keeps the position on new entries.
- Running balance after each bubble must match the header at the last bubble (existing SPEC acceptance).
- Header actions: call, WhatsApp, and an overflow menu (Statement PDF, Set due date, Edit person, Delete).
- Empty ledger: `empty_ledger`, "Pehli entry likho", pointing to the bar at the bottom with a one-time bounce of the bar (a single 8dp nudge, played once ever).
- The header card shows a small amber chip "Due: 5 Dec" when a due date is set.

### 10.10 EntryForm / Numpad flow

Opened by the two ledger buttons, which pre-select the kind. The numpad sheet from 9.9. Photo attach opens the system picker or camera without extra permission screens (use `ActivityResultContracts.TakePicture` into app-private storage, compress to 1080px and 300 KB). Keep the entire flow within the three-tap rule: person row (1), kind button (2), type amount and Save (3).

### 10.11 EntryDetail sheet

Bottom sheet showing the bubble large, note, date, time, bill photo (tap to zoom), running balance at that point, and two actions: Edit (tonal) and Delete (ghost `dena`). Delete triggers the undo snackbar. History of edits is not shown in V1.

### 10.12 Reminders tab

Segmented filter: Overdue, Aaj, Aane wale, Ho gaye. Each row is a `PartyRow` with a due date line and a trailing **"Bhejo"** tonal button (WhatsApp icon) that opens the reminder sheet. The overdue group uses `overdue` colour on the date. A totals line on top: "Is hafte ₹14,200 aane wale hain". Empty: `empty_reminders` with "Due date lagao, hum yaad dilayenge."

### 10.13 Reminder sheet

Pre-filled message in an editable box, language switch chip, two big buttons "WhatsApp" (brand-neutral, peacock tonal, not WhatsApp green, so the app does not borrow another brand's colour) and "SMS". A live preview of the final text with the amount filled. After sending, the sheet closes and a snackbar says "Reminder bhej diya".

### 10.14 Reports tab

Date range chips (Is mahine, Pichhle mahine, Is saal, Custom). Two summary tiles (Total diya, Total mila) with tone, a **single** bar chart drawn with `Canvas` showing the last 6 months of net (no chart library), and the actions: "Statement PDF banao", "Poora khata (CSV)". PDF generation shows a determinate progress bar and finishes with a share sheet.

### 10.15 Backup and restore

A calm screen. A large `backup_hero`, last backup time in plain words ("Aakhri backup: 2 din pehle"), a status tag in `overdue` colour if older than 7 days, a primary button "Backup lo" and a ghost "Backup se wapas laao". After export, a sheet offers "Google Drive me save karo" and "WhatsApp pe bhejo" through the system share sheet. The encryption note: "Ye backup aapke PIN se locked hai."

### 10.16 VoiceConfirm

Three editable chips in a card: Kaun (person), Kitna (amount), Kya (Udhaar diya or Paisa mila), with the raw transcript beneath in `caption`. A missing field gets a marigold outline and the numpad opens automatically for the amount. Buttons: primary "Sahi hai, save karo" and ghost "Dobara bolo". Nothing is saved before confirmation. A new-person suggestion appears inline: "Naya customer banao: Sharma ji".

### 10.17 Settings

Grouped lists with 56dp rows, icon at left, value at right: Bhasha, Theme (System, Light, Dark), PIN badlo, Fingerprint, Screen chhupao, Reminder message, Backup, Intro dobara dekho, About. Group titles in `label` style (sentence case). About carries the PIN warning, app version and licences. No ratings prompts, no promo rows.

---

## 11. Layout rules that make screens feel designed

1. **Alignment:** left-aligned text everywhere. Amounts right-aligned in lists. Centre alignment only for splash, empty states, lock and onboarding titles.
2. **One focal point:** each screen has one dominant element (hero card, bubble list, numpad). Everything else is 60% of its visual weight or less.
3. **Hierarchy by size and weight, not by colour.** Colour for meaning only.
4. **Breathing room:** at least 24dp between unrelated groups, 12dp between related items.
5. **Consistent insets:** all screens inherit `HisaabScaffold` paddings. No screen computes status bar padding itself.
6. **Responsive widths:** below 360dp reduce horizontal padding to 16dp and hero amount min size to 20sp. For tablets and landscape, cap content width at 560dp and centre it.
7. **Keyboard:** screens with text input use `imePadding()` and scroll the focused field into view. The primary button stays visible above the keyboard.
8. **Pull to refresh is not used**, the data is local.

---
