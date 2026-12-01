---
name: hisaab-components
description: Use when building or editing any shared Compose component in Hisaab: buttons, hero card, party row, entry bubble, gave/got bar, numpad sheet, avatar, chips, sheets, empty states, ruled paper. Contains exact specs and code.
---

# Hisaab components
Source: docs/HISAAB_UI_MASTER_SKILL.md sections 8 and 9.

## 8. Iconography, illustration, paper texture

### 8.1 Icons

- One icon family only: rounded, 2dp stroke, 24dp grid, filled variants for selected nav items. Use `material-icons-extended` Rounded set, or a custom vector set drawn to the same grid. Do not mix outline and sharp icons.
- Icon plus label always, except the back arrow, search and close. Bottom nav items have labels at 12.5sp.
- Entry arrows: GOT is an arrow pointing **down-left** into a tray (money coming in), GAVE is an arrow pointing **up-right** (money going out). Keep these two arrows consistent in rows, buttons, chips, filter pills and the confirm screen.
- Icon tint is always a design token, never a literal colour in a composable.

### 8.2 Illustrations (empty states and onboarding only)

Original vector drawables, flat with two-tone fills in palette colours, no outlines, no faces with detailed features (to avoid uncanny results). Needed list:

1. `empty_customers`: an open ruled notebook with a pen and a small marigold bookmark.
2. `empty_ledger`: a single blank ruled line with a pen resting on it.
3. `empty_reminders`: a quiet bell with a tick.
4. `empty_search`: a magnifier over a ruled page.
5. `lock_hero`: a shield-and-key mark in peacock.
6. `backup_hero`: a notebook with an arrow into a small cloud-less box (offline).

Keep each under 6 KB as an `ImageVector`/VectorDrawable. Do not use raster images in the UI.

### 8.3 Ruled paper (the identity texture)

A very faint horizontal-line pattern with a thin red margin line is used on three surfaces only: the hero card (white lines at 6% alpha), the ledger screen background (ink lines at 4% alpha), and the numpad sheet header. It is drawn, not an image, so it costs almost nothing.

```kotlin
fun Modifier.ruledPaper(
    lineColor: Color,
    marginColor: Color? = null,
    lineSpacing: Dp = 28.dp,
    marginX: Dp = 44.dp,
): Modifier = drawBehind {
    val step = lineSpacing.toPx()
    var y = step
    while (y < size.height) {
        drawLine(lineColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        y += step
    }
    if (marginColor != null) {
        drawLine(marginColor, Offset(marginX.toPx(), 0f), Offset(marginX.toPx(), size.height), strokeWidth = 1.5.dp.toPx())
    }
}
```

Constraints: on the ledger screen the margin line sits to the left of the entries so the date column and the direction arrow live inside the margin, like a real bahi. Respect right-to-left locales by flipping `marginX` (not needed for Hindi or English, but do not hard-code in a way that blocks it). Disable the pattern when `rememberReduceMotion()` is true? No: the pattern is static, so keep it. Disable it only in the high-contrast accessibility setting.

---

## 9. Components

Build each component once in `core/ui/component/`, with a `@Preview` in light, dark and Hindi, and use it everywhere. No screen may draw its own version of any of these.

### 9.1 `MoneyFormat` (single source of truth)

All money goes through one function. Paise in, string out, Indian grouping.

```kotlin
object MoneyFormat {
    /** 125000_00L -> "₹1,25,000". Fraction shown only if paise != 0: "₹1,250.50". */
    fun rupees(paise: Long, withSign: Boolean = false): String {
        val abs = kotlin.math.abs(paise)
        val whole = abs / 100
        val frac = (abs % 100).toInt()
        val grouped = groupIndian(whole)
        val body = if (frac == 0) grouped else "$grouped.${frac.toString().padStart(2, '0')}"
        val sign = when {
            !withSign -> ""
            paise > 0 -> "+"
            paise < 0 -> "\u2212"   // true minus sign
            else -> ""
        }
        return "$sign₹$body"
    }

    private fun groupIndian(n: Long): String {
        val s = n.toString()
        if (s.length <= 3) return s
        val last3 = s.takeLast(3)
        var rest = s.dropLast(3)
        val parts = ArrayDeque<String>()
        while (rest.length > 2) { parts.addFirst(rest.takeLast(2)); rest = rest.dropLast(2) }
        if (rest.isNotEmpty()) parts.addFirst(rest)
        return parts.joinToString(",") + "," + last3
    }
}
```

Short form for chips and tight spaces (`₹1.2L`, `₹45K`) is **not** used for balances, only for chart axes in reports. Balances always show the full number.

### 9.2 `AmountText`

Renders a money value in a tone, with a sign or arrow, in the Manrope numeric styles.

```kotlin
@Composable
fun AmountText(
    paise: Long,
    tone: MoneyTone,
    style: TextStyle = LocalHisaabText.current.amountRow,
    showSign: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val color = when (tone) {
        MoneyTone.Lena -> c.lena
        MoneyTone.Dena -> c.dena
        MoneyTone.Settled -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Text(
        text = MoneyFormat.rupees(paise, withSign = showSign),
        style = style, color = color, maxLines = 1, softWrap = false,
        modifier = modifier.semantics { contentDescription = MoneyFormat.spoken(paise) },
    )
}
```

`MoneyFormat.spoken` returns a TalkBack-friendly string in the current language: "ek hazaar do sau pachaas rupaye" for Hindi, "1,250 rupees" for English.

### 9.3 `HisaabScaffold` (already exists, keep)

Keep the `safeDrawing` insets rule. Add three slots: `topBar`, `content`, `bottomBar`, plus an optional `floating` slot for the voice button. Background is `MaterialTheme.colorScheme.background`. Status bar icons switch between dark and light with the theme through `enableEdgeToEdge`.

### 9.4 Buttons

| Variant | Look | Use |
|---|---|---|
| `PrimaryButton` | Peacock fill, white label, 56dp, radius 16dp, label 16sp SemiBold | One per screen |
| `AccentButton` | Marigold fill, dark ink label | Only the home Voice action |
| `TonalButton` | `peacockSoft` fill, peacock label | Secondary |
| `GhostButton` | No fill, peacock label, 48dp | Skip, cancel |
| `DangerButton` | Dena fill, white label | Confirm delete only |
| `GaveButton` / `GotButton` | Large 64dp split buttons for the ledger, see 9.8 | Ledger bottom |

All have: press scale 0.97, 12% overlay ripple, loading state (the label crossfades to a 20dp progress ring, width does not change), disabled state (38% alpha), and `semantics { role = Role.Button }`.

```kotlin
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    leading: (@Composable () -> Unit)? = null,
) {
    val interaction = remember { MutableInteractionSource() }
    val haptic = LocalHapticFeedback.current
    Surface(
        onClick = {
            if (!loading) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); onClick() }
        },
        enabled = enabled && !loading,
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth().heightIn(min = 56.dp).pressScale(interaction),
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 20.dp)) {
            Crossfade(targetState = loading, animationSpec = tween(HisaabMotion.fadeMs), label = "btn") { l ->
                if (l) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalContentColor.current)
                else Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    leading?.invoke()
                    Text(text, style = MaterialTheme.typography.labelLarge.copy(fontSize = 16.sp, fontWeight = FontWeight.SemiBold))
                }
            }
        }
    }
}
```

### 9.5 `BalanceHeroCard` (home and ledger header)

The most important component. Spec:

- Shape: `hero` (28dp), hero gradient, ruled-paper overlay at 6% white, soft marigold glow top-right at 10%, `floating` elevation in light mode.
- Content, top to bottom: a small label "Aapko lena hai" (Hindi: "आपको लेना है") in `onHeroMuted` 14sp; the amount in `heroAmount` (white, auto-sized, counting animation); below it two inline stats separated by a 1dp divider: "Dena hai ₹4,500" and "Net ₹1,20,500", each with a tiny arrow icon.
- Right side, vertically centred with the amount: nothing. The card is calm. The marigold mic lives **outside** the card (see 9.10).
- Height: wraps content, min 168dp. Padding 20dp.
- Tap target: the card is tappable only on the ledger header (opens party details). On the home screen the card is not a button.
- Accessibility: one merged semantics node: "Aapko lena hai, ek lakh pachchees hazaar rupaye. Dena hai, chaar hazaar paanch sau rupaye."

```kotlin
@Composable
fun BalanceHeroCard(
    receivablePaise: Long,
    payablePaise: Long,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val shape = MaterialTheme.shapes.extraLarge
    val shown = animatedPaise(receivablePaise)
    Box(
        modifier
            .fillMaxWidth()
            .shadow(16.dp, shape, ambientColor = Color(0x330B1F2A), spotColor = Color(0x330B1F2A))
            .clip(shape)
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)))
            .ruledPaper(lineColor = Color.White.copy(alpha = 0.06f), lineSpacing = 28.dp)
            .drawBehind {
                drawCircle(
                    brush = Brush.radialGradient(
                        listOf(c.marigold.copy(alpha = 0.10f), Color.Transparent),
                        center = Offset(size.width, 0f), radius = 160.dp.toPx(),
                    ),
                    radius = 160.dp.toPx(), center = Offset(size.width, 0f),
                )
            }
            .padding(20.dp)
            .semantics(mergeDescendants = true) {},
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(stringResource(R.string.hero_receive_label), color = c.onHeroMuted, style = MaterialTheme.typography.labelLarge)
            FitAmountText(MoneyFormat.rupees(shown), LocalHisaabText.current.heroAmount, c.onHero)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
                HeroStat(stringResource(R.string.hero_pay_label), payablePaise, MoneyTone.Dena)
                Box(Modifier.width(1.dp).height(28.dp).background(c.onHeroMuted.copy(alpha = 0.3f)))
                HeroStat(stringResource(R.string.hero_net_label), receivablePaise - payablePaise, MoneyTone.Settled)
            }
        }
    }
}
```

On the hero card the lena/dena green and red are too dark on teal. `HeroStat` therefore draws the amount in `onHero` and shows tone with a 8dp coloured dot (`lena` / `dena` lighter variants `#5BE0AE` / `#FF9C94`) plus the label. Colour is never the only signal.

### 9.6 `PartyRow`

Height about 76dp. Layout: avatar (44dp) at left; a column with name (`bodyLarge`, Medium, 1 line) and a secondary line ("Aakhri: 12 Nov" or "3 din se baaki", `caption`, `onSurfaceVariant`); at right a column with the amount (`amountRow`, tone colour) and under it a small word ("lena hai" or "dena hai", `caption`, tone colour). Settled shows "Hisaab saaf" with a tick, in grey.

- Row sits directly on the page with a 1dp `outline` hairline inset by 76dp (starts after the avatar). No card per row, because 200 cards look heavy and slow.
- Pressed state: background `surfaceSunken` with `field` radius, 12dp horizontal inset.
- Long-press: haptic plus the quick actions sheet (Remind, Call, Edit).
- Swipe: swipe left reveals a "Remind" action (marigold-soft background, bell icon). Optional in V1, only if it does not cost frames.
- TalkBack: single node "Sharma ji, lena hai, paanch sau rupaye, teen din se baaki".
- Aging chip: if the oldest unpaid entry is older than 30 days show a small `overdue`-coloured clock icon with "30+ din". Do not show for settled parties.

### 9.7 `EntryBubble` (the ledger line)

Entries in a party ledger are chat-like bubbles because they read fastest.

- GOT ("Paisa mila"): bubble aligned to the **left**, `lenaSoft` fill, down-left arrow, amount in `lena`.
- GAVE ("Udhaar diya"): bubble aligned to the **right**, `denaSoft` fill, up-right arrow, amount in `dena`.
- Bubble max width 78% of the screen, radius 20dp, with the corner nearest the screen edge reduced to 6dp (a tail effect, no triangles).
- Inside the bubble: amount (`amountRow`, 18sp) on the first line with the arrow; note (`body`, max 2 lines) on the second line; time (`caption`) and a tiny photo icon if a bill is attached on the third line.
- Under the bubble, outside it, right-aligned in the same alignment: running balance as "Baaki ₹1,800" in `amountSmall`, `onSurfaceVariant`.
- Date headers: a centred pill ("Aaj", "Kal", "12 Nov 2026") in `surfaceSunken`, sticky.
- Tap: opens the entry sheet. Long-press: select for delete.
- New entry plays the likhai write-in (7.6) once.

```kotlin
@Composable
fun EntryBubble(
    entry: EntryUi,
    playWriteIn: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = Hisaab.colors
    val tone = entry.kind.rowTone()
    val container = if (tone == MoneyTone.Lena) c.lenaSoft else c.denaSoft
    val accent = if (tone == MoneyTone.Lena) c.lena else c.dena
    val isGot = entry.kind == EntryKind.GOT
    val big = 20.dp; val small = 6.dp
    val shape = RoundedCornerShape(
        topStart = big, topEnd = big,
        bottomStart = if (isGot) small else big,
        bottomEnd = if (isGot) big else small,
    )
    Column(
        modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 4.dp),
        horizontalAlignment = if (isGot) Alignment.Start else Alignment.End,
    ) {
        Surface(
            onClick = onClick, shape = shape, color = container,
            modifier = Modifier.widthIn(max = 300.dp),
        ) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(
                        if (isGot) Icons.Rounded.SouthWest else Icons.Rounded.NorthEast,
                        contentDescription = null, tint = accent, modifier = Modifier.size(20.dp),
                    )
                    InkRevealText(
                        text = MoneyFormat.rupees(entry.amountPaise),
                        style = LocalHisaabText.current.amountRow.copy(fontSize = 20.sp),
                        color = accent, play = playWriteIn,
                    )
                }
                if (!entry.note.isNullOrBlank()) Text(entry.note, style = MaterialTheme.typography.bodyMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(entry.timeLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Text(
            stringResource(R.string.running_balance, MoneyFormat.rupees(kotlin.math.abs(entry.runningPaise))),
            style = LocalHisaabText.current.amountSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp),
        )
    }
}
```

### 9.8 Ledger action bar: `GaveGotBar`

Sticky at the bottom of the ledger screen, inside the thumb zone, above the navigation inset.

- A 80dp tall translucent surface (`surface` at 94% alpha with a top hairline) holding two buttons of equal width with 12dp gap.
- Left button "Paisa mila" (Hindi "पैसा मिला"): `lena` fill, white label, down-left arrow. Right button "Udhaar diya" ("उधार दिया"): `dena` fill, white label, up-right arrow. Both 56dp high, radius 16dp.
- Order is fixed in both languages so muscle memory forms: mila on the left, diya on the right, matching the bubble sides.
- Press: scale 0.97 and a medium haptic.
- On suppliers the labels flip to "Maal liya" and "Paise diye" with the same positions and arrows (see SPEC F4 table).

### 9.9 `NumpadSheet` (custom amount entry)

The screen the user touches most. It must be flawless.

Layout, top to bottom, in a bottom sheet that covers about 78% of the screen:

1. Header row: person avatar plus name on the left, kind chip on the right ("Udhaar diya" in `dena` or "Paisa mila" in `lena`, tap to switch). The header has the ruled-paper texture at 4%.
2. Amount display: `numpadAmount` (48sp) with the rupee sign, right aligned, with a blinking caret **only while the field is empty** (static after the first digit). Below it a live words line in Hindi or English ("paanch sau pachaas rupaye", `caption`). The words line prevents wrong-digit mistakes and is a trust feature.
3. A single line for the note with placeholder "Note likho (zaroori nahi)" and a small camera icon for a bill photo and a calendar chip showing the date ("Aaj").
4. The numpad: 4 rows by 3 columns: `1 2 3`, `4 5 6`, `7 8 9`, `00 0 ⌫`. Keys are 64dp tall, `surfaceSunken` fill, radius 16dp, label `numpadAmount`-like at 26sp Manrope SemiBold. Backspace is a icon key, long-press clears.
5. A full-width `PrimaryButton` "Save karo" with the kind colour (not peacock), disabled until amount > 0.

Behaviour: digits append to a paise-safe integer (cap at 10 digits). There is no decimal key in V1 because shopkeepers rarely need paise: add a small "." key later as a setting. Each key tap triggers `HapticFeedbackType.TextHandleMove` (light). Amount `0` is rejected. The save button shows loading for the database write, then the sheet collapses and the likhai motion plays on the ledger.

Quick amounts: a row of three suggestion chips above the numpad, derived from the person's last three amounts ("₹500", "₹200", "₹1,000"). Tap fills the field. This is the fastest way to a 2-tap entry and is allowed to be dropped if it hurts clarity.

### 9.10 The Voice button

- A marigold circular `AccentButton` (64dp) with a mic icon, fixed at the bottom centre of the **home** screen, overlapping the bottom navigation bar with a 6dp gap ring in `paper` colour to cut it out.
- Idle: static. Pressed: it scales to 1.1 (spring) and the sheet opens.
- Recording state (in the sheet): the mic button becomes a ring that pulses gently (1.2 s period, only while recording), live transcript appears word by word above it. Haptic on start and stop.
- If speech recognition is unavailable on the device, the button is hidden, not disabled, and the quick action "Naya entry" replaces it.

### 9.11 Bottom navigation

Four tabs: Home, Parties, Reminders, Reports. 72dp tall including labels. The selected tab shows a filled icon inside a 56x32dp `peacockSoft` pill that animates width with `spatial`, and a `peacock` label. Unselected: outline icon and `onSurfaceVariant` label. Hidden on all detail screens with a 200 ms slide-down.

### 9.12 Top bars

Large title screens (Home, Parties, Reminders, Reports) use a 64dp bar with a `titleLarge` title left-aligned and trailing icon actions (search, settings). It collapses on scroll to a 56dp bar with a hairline appearing. Detail screens (ledger, forms) use a 56dp bar with a back arrow, the title in `titleMedium`, and trailing actions. Do not centre-align titles.

### 9.13 Text fields

Filled style, `surfaceSunken` background, 14dp radius, no underline indicator. Label sits above the field (not floating inside it) in `label` style, so Hindi labels never collide with matras. Focused: 2dp `peacock` border. Error: 2dp `dena` border plus a message line with an alert icon. Helper text uses `caption`. Minimum height 56dp. Phone fields use the numeric keyboard with a `+91` prefix chip that is not editable. Name fields use `KeyboardCapitalization.Words` and `ImeAction.Next`.

### 9.14 `PartyAvatar`

44dp circle (36dp in dense lists, 72dp on the party form). Initials in `bodyLarge` SemiBold. Fill is chosen deterministically from a palette of six soft pairs generated from the name's hash, all of which pass 4.5:1 for initials: (`peacockSoft`, `ink700`), (`marigoldSoft`, `#5A3A00`), (`#E4E2FB`, `#2E2A6B`), (`#FDE4EE`, `#6B1F3F`), (`#E1F0FB`, `#14416B`), (`#E9F5D9`, `#2F4F10`). Do not use the lena or dena hues for avatars. Initials logic keeps Devanagari clusters intact (grapheme-aware, never `substring`), which is already tested.

### 9.15 Chips and tags

Filter chips (sort and filter row): 36dp tall, radius 10dp, selected = `peacockSoft` fill with a tick and `peacock` label; unselected = 1dp `outline` border. Status tag ("Aaj", "Overdue", "Settled"): 24dp tall, radius 8dp, tinted container and matching dark text.

### 9.16 Sheets and dialogs

Bottom sheets: 28dp top radius, a 36x4dp drag handle in `outlineStrong`, scrim 40%. Dialogs: only for destructive confirmations and the PIN-forgotten warning, radius 28dp, with the destructive verb as the button ("Delete karo", not "OK"). Prefer sheets for everything else.

### 9.17 Snackbar with undo

Appears 16dp above the bottom nav or action bar. Ink-dark background (`ink900` in light, `surfaceHigh` in dark), radius 14dp, text "Entry delete ho gayi", action "Wapas laao" in marigold with a circular countdown stroke around the action over 5 seconds. Swiping it away dismisses without undo. Reduced motion: the countdown becomes a plain 5-second timeout without the stroke animation.

### 9.18 `EmptyState`

An illustration (Section 8.2), one line of text in `titleMedium`, one line of supporting text in `body`, and one `PrimaryButton`. Centre aligned in the available height, never at the very top. Copy is in Section 12. An empty state must always offer the action that fills it.

### 9.19 Skeletons

Rows mirror the real layout (circle plus two lines plus amount block) so nothing jumps when data arrives. Use `surfaceSunken` blocks and the single shimmer sweep from 7.8.

### 9.20 Date field and picker

A chip showing "Aaj" / "Kal" / "12 Nov". Tapping opens the Material date picker in a bottom sheet with future dates disabled. Offer "Aaj" and "Kal" quick chips before the picker, since 95% of entries are for today or yesterday.

### 9.21 Search

On the Parties and Home lists, a 48dp search field is part of the list header and slides under the top bar when scrolling (not a separate screen). Typing filters with 250 ms debounce, highlights the matching substring in `peacock` on the name, and shows a result count line "12 mile". Clear icon appears when text is present. Empty result uses `empty_search`.

### 9.22 Avatars with status (optional later)

Not in V1. Do not add online dots, badges or streaks.

---
