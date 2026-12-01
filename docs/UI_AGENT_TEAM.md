# Hisaab UI agent team

The UI is built like a small studio: one owner per screen, plus copy, review, accessibility and device QA.
This keeps each agent's context small and stops two agents from editing the same file.

## Roster

| Agent | Job | Can edit |
|---|---|---|
| `copywriter-hi` | All Hindi + English UI strings | `values/strings.xml`, `values-hi/strings.xml` |
| `ui-builder` | Tokens and shared components in `core/ui/**` | `core/ui/**` |
| `ui-home` | Dashboard / Home screen | `feature/home/**` |
| `ui-parties` | Parties list + PartyForm | `feature/parties/**` |
| `ui-ledger` | PartyLedger + EntryDetail | `feature/ledger/**` |
| `ui-entry` | Numpad sheet + entry flow + likhai motion | `feature/entry/**` |
| `ui-onboarding` | Splash, Intro, Get Started, Onboarding, Lock | `feature/onboarding/**` |
| `ui-profile` | Settings / profile area | `feature/profile/**` |
| `ui-reviewer` | Read-only spec review | nothing |
| `a11y-auditor` | Read-only accessibility + performance | nothing |
| `device-verifier` | Build, tests, install, screenshots | nothing (no app code) |

## The loop for every slice

1. **Orchestrator** (main agent) lists the files and the acceptance line.
2. **`copywriter-hi`** adds every string the slice needs, both languages.
3. **Owner agent** builds the slice. Shared component changes go through `ui-builder` only.
4. **`ui-reviewer` + `a11y-auditor`** run in parallel, read-only. Findings go back to the owner.
5. **`device-verifier`** builds, runs tests, installs on the phone, captures light / dark / Hindi / 1.5 font.
6. **Orchestrator** reports to the owner: what changed, screenshots, open decisions. No code dumps.

## Rules that keep it from drifting

- A screen owner never builds a private copy of a shared component. If something is missing, it reports and stops.
- A reviewer never edits. A builder never reviews its own slice.
- Nothing is "done" without a build, green tests and four screenshots.
- Every string exists in both locales. Hindi uses the shopkeeper's everyday words.
- Money is `Long` paise through `MoneyFormat`. Never `Double`. Never truncate an amount.

## Adding a new screen later

1. Create `.opencode/agents/ui-<name>.md` from an existing screen agent.
2. Set the `edit` permission resource to the new feature folder.
3. Add the screen's section reference from `docs/HISAAB_UI_MASTER_SKILL.md`.
4. Add the row to `AGENTS.md` and to this table.

## Note on discovery

Project agents live in `.opencode/agents/` and are discovered at startup. If a freshly created agent
is not in the catalog yet, restart OpenCode. Until then the built-in `design-engineer` can do the same
work with the same brief.
