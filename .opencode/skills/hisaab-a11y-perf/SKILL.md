---
name: hisaab-a11y-perf
description: Use when reviewing Hisaab accessibility, haptics, dark mode or performance: font scale 200 percent, TalkBack semantics, contrast, haptics map, 60 fps rules, dark theme specifics.
---

# Hisaab accessibility, haptics, performance, dark mode
Source: docs/HISAAB_UI_MASTER_SKILL.md sections 13 to 16.

## 13. Haptics and sound

- Numpad key: `TextHandleMove` (very light).
- Primary button tap, successful save: `Confirm` on API 30+, `LongPress` fallback.
- Wrong PIN, validation failure: `Reject` on API 30+, double short vibration fallback.
- Switch toggles: `ToggleOn` and `ToggleOff` on API 34+, fallback `ContextClick`.
- Long-press menu opening: `LongPress`.
- Sound: none by default. If added later, it is opt-in, a single soft paper-tick on save, off by default.
- Haptics must be skipped when the system touch-feedback setting is off. Use Compose's `LocalHapticFeedback`, which already respects it.

---

## 14. Accessibility

1. Every icon-only control has a `contentDescription` from string resources.
2. Touch targets are 48x48dp or larger with at least 8dp between neighbours.
3. Supports system font scale to 200%: test Dashboard, Ledger and the numpad at 130%, 150% and 200%. Hero amount uses auto-size down to its minimum, then the card grows in height. Rows may wrap the secondary line but never the amount. Numpad keys keep their 64dp height but allow up to 80dp when scaled.
4. TalkBack: every list row and card is one semantics node with a spoken full sentence (money spoken in words by `MoneyFormat.spoken`). Reading order follows visual order. Custom actions on rows ("Reminder bhejo", "Delete").
5. Contrast verified for every token pair in both themes. High-contrast mode (3 levels in Material 3) is not required in V1, but all colours must pass AA.
6. Colour is never the only signal: arrows, signs and words accompany lena and dena.
7. Reduced motion respected (7.3). No flashing content. No auto-playing video after the first launch.
8. Focus order and visible focus rings for keyboard and switch access.
9. Time limits: undo is 5 seconds, so a "Wapas laao" action is also available from the ledger's overflow menu for the last deleted entry until the screen is left.
10. Hindi readability: avoid fonts below 14sp for body, use the extra line height from 5.4.

---

## 15. Performance rules for a smooth feel

- 60 fps on a 3 GB RAM mid-range phone, 1000 parties and 20,000 entries.
- Lists use `LazyColumn` with stable `key`, `contentType`, and `Paging 3` where the SPEC says so.
- No per-row `Modifier.shadow` in lists. Rows are flat, only cards and the hero have shadows.
- `drawBehind` ruled paper is cached with `drawWithCache` when the size is stable (do not redraw the lines every frame during scroll). Measure that it costs under 0.5 ms per frame.
- Animations run on `graphicsLayer` properties (scale, alpha, translation) wherever possible, so they do not trigger recomposition or relayout.
- Avoid `animateContentSize` on list items that are scrolling.
- Mark UI state classes `@Immutable` or `@Stable` and keep lambdas stable (`remember`) to avoid cascading recomposition. Check with the Compose compiler reports.
- Images (bill photos) decoded downsampled with `ImageDecoder`, never at full size.
- Baseline Profile: generate one for cold start through Dashboard and ledger scroll. The cold-start target of 1.5 s from the SPEC stays.
- Turn on R8 and resource shrinking in release builds, and verify the APK stays under 25 MB including fonts and the intro video.

---

## 16. Dark mode specifics

- The app respects the system theme, with an override in Settings.
- Hero card in dark mode: the gradient is darker, with a 1dp inner border at 12% white so the card separates from the page.
- Ruled paper lines: 5% white in dark mode (they are invisible at less).
- `lenaSoft` and `denaSoft` containers are dark tints, and bubble text uses `textPrimary`, with the arrow and amount in the lifted `lena` or `dena`.
- Photos and illustrations: reduce illustration saturation by 10% in dark mode by providing dark variants of the six vector drawables.
- Status bar and navigation bar icons switch light or dark through `enableEdgeToEdge`'s `SystemBarStyle`.
- The intro video is the same in both themes.

---
