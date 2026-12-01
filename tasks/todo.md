# Hisaab — Task list

Status: `[ ]` todo · `[~]` in progress · `[x]` done (built + verified)

> **UI direction changed on 29 Nov 2026.** `docs/HISAAB_UI_MASTER_SKILL.md` (v2) is now the UI truth.
> Steps 2–5 screens are rebuilt inside the new system. Data layer, security and navigation stay as they are.
> Owner decisions locked: D1 default colour rule · Mukta + Manrope bundled · material-icons-extended ·
> new peacock/marigold/ink palette · rebuild Steps 2–5 screens, but keep Step 6 logic and tests green first.

## Step 0 — Toolchain
- [x] JDK 21 (`D:\tools\rea\jdk\jdk-21.0.13.1+2`)
- [x] Android SDK (`D:\Android\Sdk`): platform-tools 37.0.3, platforms;android-35, build-tools;35.0.0
- [x] Gradle 8.13 (`D:\tools\gradle\gradle-8.13`)
- [x] `local.properties` → `sdk.dir=D:\Android\Sdk`

## Step 1 — Spec (approved)
- [x] `SPEC.md` — capability map, F1–F11, 16 screens, nav graph, data model, boundaries
- [x] `docs/HISAAB_UI_MASTER_SKILL.md` — UI master brief v2 (wins over DESIGN_SYSTEM.md)

## Agent team (new)
- [x] 7 skills: `hisaab-design-tokens`, `-components`, `-screens`, `-copy-hindi`, `-a11y-perf`, `-code-rules`, `-device-verify`
- [x] 11 subagents in `.opencode/agents/` (5 core + 6 per-screen owners)
- [x] `AGENTS.md` at repo root with the team map and ownership rules
- [ ] Restart OpenCode so the custom agents appear in the subagent catalog

## UI Slice 1 — Tokens
- [x] Mukta (4 weights) + Manrope (3 weights) downloaded, subset, bundled in `res/font/` (~1.07 MB)
- [x] `material-icons-extended` dependency added
- [x] Color / Type / Shape / Spacing / Motion / MoneyTone / Theme rewritten
- [x] DESIGN_SYSTEM.md rewritten + contrast table (4 token values darkened to reach AA)
- [x] Build + tests green: **113 tests, 0 failures** (no test edited or removed)
- [x] Spec review + a11y audit of Slice 1 done
- [x] Review fixes in my scope: launcher icon peacock, `FullShape`, `ListRowMinHeight` 72dp,
      Option-B comment, `LocalHisaabMotion` in `pressScale`, docs/contrast table corrected
- [~] Review fixes in builder scope sent to Slice 2 agent (EntryRow glyph contrast, wrap, preview clipping)

## UI Slice 2 — Core components
- [x] `MoneyFormat` (spoken + sign), `AmountText`, `FitAmountText` (SubcomposeLayout fallback, Compose 1.7)
- [x] Primary / Accent / Tonal / Ghost / Danger / Gave / Got buttons, 0.97 press, haptics
- [x] `PartyAvatar`, filter chip, filled text field (+91), status tag, `EmptyState`, skeletons, `ruledPaper`
- [x] `@PreviewHisaab` on every public component; 5 new string keys in both locales
- [x] Build + tests green: **113 tests, 0 failures**

## UI Slice 3 — Hero, rows, bubbles
- [x] `BalanceHeroCard`, `PartyRow`, `EntryBubble`, `GaveGotBar`, `InkRevealText`, `animatedPaise`
- [x] D1 colour reversal applied to `EntryRowVisual` (GOT green, GAVE red) + SPEC Q1 updated
- [x] Fake-data preview section in `DesignSystemScreen` (sections 9.5–9.8)
- [x] Build + tests green: **113 tests, 0 failures**; 7 new string keys in both locales
- [x] Device verify: installed on Redmi Note 8, light + dark screenshots checked.
      Temporary `AppRoot` preview route added (removed in Slice 5). Hindi + 1.5 font
      blocked: MIUI denies `adb shell input` and `WRITE_SETTINGS` to shell.

## UI Slice 4 — Numpad
- [x] `NumpadSheet`: words line, quick amounts, date chip with future blocked, 64dp keys, haptics
- [x] `InkRevealText` + `animatedPaise` already landed in Slice 3
- [x] Reduced-motion path for every animation
- [x] Build + tests green: **113 tests, 0 failures**; 7 numpad string keys in both locales

## UI Slice 5 — Screens on real Room data ← 3 agents parallel
- [x] Navigation shell added (`navigation-compose`): 4-tab back stack + contract stubs
- [x] Temporary design-preview route removed from `AppRoot`
- [x] 5a Dashboard — hero totals, search/sort, customer list, marigold voice button;
      113 tests green; `dashboard_greeting` + `cd_settings` in both locales
- [x] 5b Parties + PartyForm — segmented tabs, debounce, duplicate warning, 5 s undo;
      113 tests green; 7 new strings in both locales (Hinglish + Hindi)
- [x] 5c PartyLedger + EntryDetail + EntryScreen — ruled paper, bubbles, running balance, sticky bar
      113 tests green; 5 new strings in both locales
- [x] Visual fixes after phone check: hero labels now use `hero_*` keys; mic no longer overlaps
      the "+ Naya grahak" CTA (96dp bottom clearance)
- [x] Device check: Dashboard and Parties both render with 4-tab nav, light mode verified.
      Dark/Hindi/1.5 font pending — owner took the phone away; do not ask for preview until
      Step 6 is fully finished.
- [x] Temporary `previewAppDirectly` bypass removed from `AppRoot` — real onboarding + lock restored
- [x] Final clean build: `assembleDebug` + `testDebugUnitTest` SUCCESS, **113 tests, 0 failures**
- [x] Step 6 logic verified in code: `EntryViewModel` saves Long paise with the nav kind;
      `LedgerViewModel` runs `BalanceCalculator.runningBalance`; net = ΣGAVE − ΣGOT,
      so ₹500 GAVE + ₹200 GOT → +₹300 "Lena hai"; Room/SQLCipher persists across kills
- [ ] Pending when the owner returns with the phone: reinstall the final APK, complete the
      3-step onboarding + PIN, run the taps acceptance, and capture dark / Hindi / 1.5 font screenshots

## UI Slice 6 — Rebuild Steps 2–5 screens
- [x] Agent A: Splash, Intro placeholder, Get Started, Onboarding 1–3
- [x] Agent B: Lock screen + PIN pad (behaviour/lockout logic untouched)
- [x] 12 new string keys in both locales (apostrophe escape fixed)
- [x] Final build: `assembleDebug` + `testDebugUnitTest` SUCCESS, **118 tests, 0 failures**
- [x] No temporary bypass remains in `AppRoot`
- [ ] Device checks deferred (owner moved to Stitch UI): dark/English/1.5 font + data acceptance

## Stitch UI adoption (new, owner asked to start now)
- [x] Decisions recorded in `docs/STITCH_UI_DECISION.md`
- [x] Foundation agent: palette, shapes, English default, no ruled paper/likhai, new shield+₹ logo;
      118 tests green, measured contrast fixes documented in DESIGN_SYSTEM.md
- [x] DesignSystemScreen radius labels corrected to Stitch ladder (12/14/16, pill chips)
- [x] 4 screen agents: Dashboard, Parties+PartyForm, Ledger+Entry, Lock+PinPad
- [x] Final build + 118 tests, device install + screenshots; search crash fixed (frame-gated focus),
      search moved outside the list, results-only search, back/tab reset, English strings, 6-dot PIN

## UI Slice 7 — Polish
- [ ] Shared-element transitions, predictive back, baseline profile, TalkBack pass, 200% font pass

## Step 6 logic (kept green while UI changes)
- [x] Pre-fix: lockout persisted in encrypted settings + elapsedRealtime (6 tests)
- [x] 6a logic: `PartySorter` + `DuplicatePhoneDetector` (9 tests)
- [x] 6a UI: rebuilt by `ui-parties` inside the new design system
- [x] 6b EntryForm logic, 6c PartyLedger logic, 6d Dashboard logic — real Room data,
      Long paise, net = ΣGAVE − ΣGOT, 118 tests green
- [x] Owner confirmed Step 6 complete (29 Nov 2026)
- [ ] Contacts import (deferred)

## Remaining product steps
- [ ] Step 7 Ledger extras · Step 8 Dashboard paging · Step 9 Reminders · Step 10 Reports
- [ ] Step 11 Backup · Step 12 Voice entry · Step 13 Settings + polish
