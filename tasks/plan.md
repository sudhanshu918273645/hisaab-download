# Hisaab — Implementation Plan

Source of truth: `SPEC.md` (approved) + `DESIGN_SYSTEM.md` (approved).
Build order follows the capability map in `SPEC.md` §3.

## Phases

| Phase | Module | Output | Verify |
|---|---|---|---|
| P0 | toolchain | Android SDK, JDK, Gradle wrapper | `./gradlew --version` |
| P1 | project shell | Gradle files, manifest, Hilt app, empty Compose activity | `:app:assembleDebug` |
| P2 | `core-data` | Room entities/DAOs/repos, MoneyFormat, balance query | unit + Room tests |
| P3 | `core-ui` | theme + components (**done in Step 2**) | compiles, previews render |
| P4 | `onboarding` | 3 steps, PIN hashing, biometric gate | UI test |
| P5 | `parties` | list, form, contacts import, search/sort | UI test |
| P6 | `ledger` | ledger screen, entry form, undo, photos | UI test + balance test |
| P7 | `dashboard` | totals, paged party list, quick actions | repo test |
| P8 | `reminders` | templates, WhatsApp/SMS intents, WorkManager | manual + unit |
| P9 | `reports` | statement PDF, khata PDF, CSV, share | manual |
| P10 | `backup` | encrypted JSON export/import, daily auto-backup | round-trip test |
| P11 | `voice` | parser (pure fn) + confirm screen | 20+ unit tests |
| P12 | `settings` | language, theme, PIN, templates, about | manual |
| P13 | polish | Inter font bundling, empty-state art pass, perf pass | benchmark |

## Risks

| Risk | Mitigation |
|---|---|
| No Android SDK on this machine | install cmdline-tools + platform 35 + build-tools 35 on `D:` (ask first) |
| SQLCipher + Room + Hilt wiring order | wire SQLCipher in P2 before any DAO test, so tests use the same factory |
| Compose + minSdk 24 edge cases | avoid variable fonts and API-26-only APIs; test on API 24 emulator once |
| Voice parsing accuracy in Hinglish | pure-function parser with a large unit-test corpus; never block saving on parse failure |
| PDF generation on large ledgers | generate on `Dispatchers.Default`, write via `PdfDocument` page-by-page |

## Verification gates

A phase is "done" only when:
1. `./gradlew :app:assembleDebug` succeeds, and
2. `./gradlew :app:testDebugUnitTest` passes with no skipped tests, and
3. the acceptance criteria of the matching `SPEC.md` feature section is met.
