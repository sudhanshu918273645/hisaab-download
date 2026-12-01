# Hisaab: rules for all agents

- Android, Kotlin, Jetpack Compose, Material 3. Offline-first, no internet permission. `SPEC.md` is the product truth.
- **UI truth is `docs/HISAAB_UI_MASTER_SKILL.md`** and the `hisaab-*` skills built from it. It wins over `DESIGN_SYSTEM.md`.
- Money is `Long` paise through `MoneyFormat`. Never `Double` or `Float`. Never ellipsise, wrap or truncate an amount.
- No hard-coded colours, sizes or strings. Both `values/strings.xml` and `values-hi/strings.xml` for every string.
- No new dependency or permission without asking the owner first.
- Use the orchestrator loop: `copywriter-hi` → `ui-builder` / screen owner → `ui-reviewer` + `a11y-auditor` → `device-verifier`.
- One agent owns one folder. Never let two subagents edit the same file. `core/ui/` is owned by `ui-builder` only.
- A slice is done only with build green, tests green, and light / dark / Hindi / large-font screenshots.
- Never delete or ignore a failing test to get green.

## Team map

| Agent | Owns | Writes code |
|---|---|---|
| `copywriter-hi` | `values/strings.xml`, `values-hi/strings.xml` | yes (strings only) |
| `ui-builder` | `core/ui/**`, shared tokens and components | yes |
| `ui-home` | `feature/home/**` | yes |
| `ui-parties` | `feature/parties/**` | yes |
| `ui-ledger` | `feature/ledger/**` | yes |
| `ui-entry` | `feature/entry/**` | yes |
| `ui-onboarding` | `feature/onboarding/**` | yes |
| `ui-profile` | `feature/profile/**` | yes |
| `ui-reviewer` | — | read-only |
| `a11y-auditor` | — | read-only |
| `device-verifier` | — | no app code; build, install, screenshot |

## Build

```
$env:JAVA_HOME="D:\tools\rea\jdk\jdk-21.0.13.1+2"
$env:ANDROID_HOME="D:\Android\Sdk"
cd C:\Users\ACER\Projects\Hisaab
.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest --console=plain
```

Device: Redmi Note 8 (`ginkgo`), API 30, serial `1529e5ea`. Install to **user 0** only.
MIUI blocks `adb shell input`, so taps cannot be automated; screenshots work.
