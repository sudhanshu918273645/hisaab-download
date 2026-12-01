---
name: hisaab-code-rules
description: Use for any Kotlin or Compose code in Hisaab. Coding rules, package layout, previews, test tags, and the anti-pattern list that must never be broken.
---

# Hisaab code rules
Source: docs/HISAAB_UI_MASTER_SKILL.md sections 17 and 18.

## 17. Compose coding rules

1. Package by feature, UI in `feature/<name>/ui`, shared components in `core/ui/component`. One composable per file when it exceeds 80 lines.
2. Stateless composables take state and lambdas. ViewModels expose one `StateFlow<UiState>` and a `Channel` for one-off events (navigation, snackbars, haptics). Use `collectAsStateWithLifecycle`.
3. Every public composable takes `modifier: Modifier = Modifier` as the first optional parameter.
4. No hard-coded colours, sizes or strings in screens. Use `Hisaab.colors`, `MaterialTheme`, `LocalHisaabSpacing`, and `stringResource`.
5. Every component has `@Preview` for light, dark (`uiMode = UI_MODE_NIGHT_YES`), Hindi (`locale = "hi"`), and `fontScale = 1.5f`. Group them with a `@PreviewHisaab` annotation.
6. Use `rememberSaveable` for form fields that must survive recreation (language change, rotation).
7. Use `WindowInsets` only through `HisaabScaffold`.
8. Test tags on interactive elements (`Modifier.testTag("party_row_$id")`) so Compose UI tests can drive the 3-tap flow.
9. Screenshot tests (Paparazzi or Roborazzi) are optional but recommended: ask first before adding the library.
10. No `!!`, no `GlobalScope`, no blocking calls on the main thread (SPEC rule stays).

```kotlin
@Retention(AnnotationRetention.BINARY)
@Target(AnnotationTarget.ANNOTATION_CLASS, AnnotationTarget.FUNCTION)
@Preview(name = "Light", showBackground = true)
@Preview(name = "Dark", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Hindi", showBackground = true, locale = "hi")
@Preview(name = "Large font", showBackground = true, fontScale = 1.5f)
annotation class PreviewHisaab
```

---

## 18. Anti-patterns: do not do these

1. Do not use gradients on buttons, chips, list rows or text.
2. Do not use the same radius for everything. Follow the ladder in 6.2.
3. Do not use more than one marigold element per screen.
4. Do not use green or red for non-money things (success banners, error toasts, tags).
5. Do not use ALL-CAPS labels, spaced-out eyebrows or "WORD — fragment" labels.
6. Do not put a card around every list row.
7. Do not add shadows in dark mode.
8. Do not add looping decorative animation, confetti, coins, streaks, badges or gamification.
9. Do not use dynamic colour. Do not use the default Material purple anywhere (check `Color.kt` for leftovers and the launcher icon).
10. Do not show raw error codes or English stack-style messages to the user.
11. Do not open a keyboard for amounts. Use the numpad.
12. Do not use a hamburger menu or a fifth bottom tab.
13. Do not truncate amounts with ellipsis.
14. Do not hide the Skip button on the intro.
15. Do not mix icon styles.
16. Do not rely on colour alone.
17. Do not copy any other app's layout, text or assets.
