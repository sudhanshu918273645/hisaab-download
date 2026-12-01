---
name: hisaab-device-verify
description: Use when finishing a Hisaab slice: build, run unit tests, install on the phone, screenshot in light, dark, Hindi and large font, and report pass or fail.
---

# Hisaab device verification
Source: docs/HISAAB_UI_MASTER_SKILL.md section 20 and 22.4.

## 20. Implementation order and acceptance checklist

Work in these slices, and after each slice build, run unit tests, install on the phone and send screenshots (light, dark, Hindi, 130% font).

1. **Tokens:** `Color.kt`, `Type.kt` (fonts bundled), `Shape`, `Spacing`, `Motion`, `MoneyTone`, `HisaabTheme`. Delete the old palette. Acceptance: design preview screen shows the new palette, type scale and amounts, in light and dark.
2. **Core components:** `MoneyFormat`, `AmountText`, `FitAmountText`, buttons, `pressScale`, `PartyAvatar`, chips, text fields. Acceptance: previews in 4 modes, press scale visible on device.
3. **Hero and rows:** `BalanceHeroCard`, `PartyRow`, `EntryBubble`, `GaveGotBar`, `ruledPaper`. Acceptance: a fake-data screen that matches Sections 9.5 to 9.8 closely.
4. **Numpad and likhai motion:** `NumpadSheet`, `InkRevealText`, `animatedPaise`. Acceptance: type 1250 and see "₹1,250" and "ek hazaar do sau pachaas rupaye", save and see the write-in, the count-up, and the haptic.
5. **Screens:** Dashboard, Parties, PartyForm, PartyLedger, EntryDetail, with real Room data. Acceptance: the owner's test (add a customer, give 500, receive 200, see 300 lena hai, kill app, PIN, data is there).
6. **Rebuild existing screens in the new system:** Splash, Intro placeholder, Get Started, Onboarding 1 to 3, Lock.
7. **Remaining screens:** Reminders, Reports, Backup, Voice confirm, Settings, as the SPEC steps arrive.
8. **Polish pass:** shared-element transitions, predictive back, skeleton and empty states, Baseline Profile, accessibility audit (TalkBack, 200% font), contrast table.

### Definition of done for every screen

- [ ] Uses only theme tokens and `stringResource` (both locales).
- [ ] Looks right in light, dark, Hindi, 130% and 200% font.
- [ ] No clipped or wrapped amount.
- [ ] One primary action, thumb-reachable.
- [ ] Press feedback and haptics present.
- [ ] Motion honours reduced motion.
- [ ] TalkBack reads each row as one sentence.
- [ ] Touch targets 48dp or more.
- [ ] 60 fps scroll on the real phone, no jank in the profiler.
- [ ] Screenshots attached.

### Questions the agent must ask the owner before starting (max five, in one message)

1. D1 colour rule: keep the default (mila green, diya red, balance lena green, dena red) or switch to Option B (neutral balances)?
2. Approve bundling Mukta and Manrope fonts (OFL), about 500 KB.
3. Approve `material-icons-extended` or prefer custom vector icons?
4. Approve the new colour palette (peacock, marigold, ink) replacing the earlier teal and indigo?
5. Approve rebuilding Steps 2 to 5 screens in the new system before continuing Step 6?

### 22.4 The loop for every slice (main agent = orchestrator)

The main agent stays light: it plans, delegates, and decides. For each slice in Section 20:

1. **Plan (main agent):** list the files for the slice and the acceptance line. Ask the owner only the five questions in Section 20 once, at the very start.
2. **Strings first (`copywriter-hi`):** add every string the slice needs in both languages.
3. **Build (`ui-builder`):** one slice at a time, with the skills it needs. Parallel subagents are fine only when they touch different files (for example one component and one unrelated screen). Never let two subagents edit the same file.
4. **Review (`ui-reviewer` and `a11y-auditor`, in parallel):** both are read-only. Send their findings back to `ui-builder` to fix. Repeat until the list is empty or only has items the owner accepted.
5. **Verify (`device-verifier`):** build, tests, install, four screenshots.
6. **Report (main agent):** a short summary to the owner with the screenshots and any open decisions. Do not paste code into the report.

If a skill or subagent is missing or cannot be loaded, say so in one line and continue by reading the relevant section of this file directly. Do not silently skip the review or the device check.

Token discipline: give each subagent only the files and the skill names it needs, not the whole conversation. Summaries from subagents should stay under 25 lines.
