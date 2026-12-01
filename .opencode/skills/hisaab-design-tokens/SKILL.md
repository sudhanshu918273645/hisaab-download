---
name: hisaab-design-tokens
description: Use when writing or changing Hisaab colours, fonts, type scale, shapes, spacing or motion tokens. Contains the exact palette, font files, type styles, radius ladder and spring specs.
---

# Hisaab design tokens
Source: docs/HISAAB_UI_MASTER_SKILL.md sections 4 to 7.

## 4. Colour system

### 4.1 Direction

Deep peacock-teal ink as the brand, a cool paper-white as the page, marigold as the warm spark, and two clear money colours. Marigold comes from the garlands and turmeric of Indian shop culture. It is bright enough to be the single warm accent against teal. Do not introduce any other accent.

### 4.2 Core palette (light theme)

| Token | Hex | Role |
|---|---|---|
| `ink900` | `#0B1F2A` | Primary text, hero card base |
| `ink700` | `#1F3B48` | Headings on tinted surfaces |
| `ink500` | `#4A6070` | Secondary text |
| `ink400` | `#6F8391` | Hints, placeholders (large text only) |
| `paper` | `#F4F7F6` | Page background |
| `surface` | `#FFFFFF` | Cards, sheets |
| `surfaceSunken` | `#E9EEEC` | Input backgrounds, ruled areas |
| `outline` | `#D5DDDA` | Dividers, hairlines |
| `outlineStrong` | `#9BA9A4` | Input borders |
| `peacock` | `#0B6E6E` | Primary brand, primary buttons |
| `peacockDeep` | `#08454A` | Hero gradient end, pressed state |
| `peacockSoft` | `#D2EEEA` | Primary container, selected chips |
| `marigold` | `#F2A20C` | Accent: mic, hero CTA highlight |
| `marigoldSoft` | `#FFEFC7` | Accent container, "due today" |
| `lena` | `#0E8A5F` | Money to receive, "paisa mila" |
| `lenaSoft` | `#D8F3E7` | Lena container |
| `dena` | `#C93A3A` | Money to pay, "udhaar diya" |
| `denaSoft` | `#FBE1DF` | Dena container |
| `overdue` | `#B45309` | Overdue reminders |
| `marginRed` | `#E0524D` | Thin vertical margin line on ledger paper (decorative only, 1.5dp) |

Contrast targets, to be verified by a contrast checker and listed in `DESIGN_SYSTEM.md`: body text at least 4.5:1, large text and icons at least 3:1, and amounts at least 4.5:1 even though they are large. If a pair fails, darken the foreground, never lighten the background.

### 4.3 Dark theme

Dark mode is not an inversion. It lowers the paper, keeps the ink feeling and lifts colours so they stay readable.

| Token | Hex |
|---|---|
| `paper` (background) | `#0A1418` |
| `surface` | `#101D23` |
| `surfaceHigh` | `#172830` |
| `surfaceSunken` | `#0D181D` |
| `outline` | `#26373F` |
| `outlineStrong` | `#4C626B` |
| `textPrimary` | `#E6EEEC` |
| `textSecondary` | `#9DB0AB` |
| `peacock` | `#5CCFC4` |
| `peacockContainer` | `#0F4A48` |
| `marigold` | `#FFC24D` |
| `marigoldSoft` | `#3A2A05` |
| `lena` | `#43D19E` |
| `lenaSoft` | `#0F3B2C` |
| `dena` | `#FF8A80` |
| `denaSoft` | `#4A1D1D` |
| `marginRed` | `#8A3A38` |

Rules: no pure black (`#000000`), no pure white (`#FFFFFF`) text in dark mode. Elevation in dark mode is shown by a lighter surface (`surface` then `surfaceHigh`), not by shadows.

### 4.4 Gradients

Only two gradients exist in the whole app.

1. **Hero gradient** (home balance card, ledger header): linear, top-left to bottom-right.
   - Light theme: `#0B3B45` to `#0B6E6E`.
   - Dark theme: `#0F3A3E` to `#0A2428`.
   - On top of it, a 6% white ruled-line pattern (see 8.3) and a very soft radial highlight in the top-right corner (`marigold` at 10% alpha, radius 160dp). No other effects.
2. **Splash and intro end frame**: a flat `peacockDeep` with a soft centre bloom. No other gradient is allowed anywhere. Do not put gradients on buttons, chips or list rows.

### 4.5 The money colour decision

> **DECISION D1: what colour is each money state?**
>
> Money colour rule that must live in one file, `MoneyTone.kt`:
>
> - **Entry rows (what just happened):** "Paisa mila" (GOT) is green with an up-arrow in. "Udhaar diya" (GAVE) is red with an arrow out. This follows how the shopkeeper feels about cash in the drawer.
> - **Balance on a person (what is pending):** "Lena hai" (net is positive, the shop will receive) is green. "Dena hai" (net is negative, the shop will pay) is red.
> - **Settled:** neutral grey with a tick.
>
> Why this default: it matches how most shopkeepers talk. Risk: a green "paisa mila" lowers the green "lena hai", so the same colour can mean "money came in" and "money still to come". If the owner's first five shopkeeper tests show confusion, flip to Option B in one line: balances use `peacock` for both lena and dena, and the word and arrow carry the meaning.
>
> Every instance must include a word or arrow in addition to colour, so the app never relies on colour alone.

```kotlin
// core/ui/theme/MoneyTone.kt
enum class MoneyTone { Lena, Dena, Settled }

enum class EntryKind { GAVE, GOT }

/** Entry-row tone. DECISION D1. Change here only. */
fun EntryKind.rowTone(): MoneyTone = when (this) {
    EntryKind.GOT  -> MoneyTone.Lena   // paisa mila: green, arrow in
    EntryKind.GAVE -> MoneyTone.Dena   // udhaar diya: red, arrow out
}

/** Balance tone for a person. net = sum(GAVE) - sum(GOT), in paise. */
fun balanceTone(netPaise: Long): MoneyTone = when {
    netPaise > 0L -> MoneyTone.Lena
    netPaise < 0L -> MoneyTone.Dena
    else -> MoneyTone.Settled
}
```

### 4.6 Compose colour scheme code

```kotlin
// core/ui/theme/Color.kt
import androidx.compose.ui.graphics.Color

object HisaabPalette {
    // light
    val Ink900 = Color(0xFF0B1F2A)
    val Ink700 = Color(0xFF1F3B48)
    val Ink500 = Color(0xFF4A6070)
    val Ink400 = Color(0xFF6F8391)
    val Paper = Color(0xFFF4F7F6)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceSunken = Color(0xFFE9EEEC)
    val Outline = Color(0xFFD5DDDA)
    val OutlineStrong = Color(0xFF9BA9A4)
    val Peacock = Color(0xFF0B6E6E)
    val PeacockDeep = Color(0xFF08454A)
    val PeacockSoft = Color(0xFFD2EEEA)
    val Marigold = Color(0xFFF2A20C)
    val MarigoldSoft = Color(0xFFFFEFC7)
    val Lena = Color(0xFF0E8A5F)
    val LenaSoft = Color(0xFFD8F3E7)
    val Dena = Color(0xFFC93A3A)
    val DenaSoft = Color(0xFFFBE1DF)
    val Overdue = Color(0xFFB45309)
    val MarginRed = Color(0xFFE0524D)

    // dark
    val DPaper = Color(0xFF0A1418)
    val DSurface = Color(0xFF101D23)
    val DSurfaceHigh = Color(0xFF172830)
    val DSurfaceSunken = Color(0xFF0D181D)
    val DOutline = Color(0xFF26373F)
    val DOutlineStrong = Color(0xFF4C626B)
    val DTextPrimary = Color(0xFFE6EEEC)
    val DTextSecondary = Color(0xFF9DB0AB)
    val DPeacock = Color(0xFF5CCFC4)
    val DPeacockContainer = Color(0xFF0F4A48)
    val DMarigold = Color(0xFFFFC24D)
    val DMarigoldSoft = Color(0xFF3A2A05)
    val DLena = Color(0xFF43D19E)
    val DLenaSoft = Color(0xFF0F3B2C)
    val DDena = Color(0xFFFF8A80)
    val DDenaSoft = Color(0xFF4A1D1D)
    val DMarginRed = Color(0xFF8A3A38)
}

/** App-specific colours that Material's ColorScheme has no slot for. */
@Immutable
data class HisaabColors(
    val lena: Color, val lenaSoft: Color,
    val dena: Color, val denaSoft: Color,
    val marigold: Color, val marigoldSoft: Color,
    val overdue: Color,
    val surfaceSunken: Color, val surfaceHigh: Color,
    val outlineStrong: Color, val marginRed: Color,
    val heroStart: Color, val heroEnd: Color,
    val onHero: Color, val onHeroMuted: Color,
)

val LightHisaabColors = HisaabColors(
    lena = HisaabPalette.Lena, lenaSoft = HisaabPalette.LenaSoft,
    dena = HisaabPalette.Dena, denaSoft = HisaabPalette.DenaSoft,
    marigold = HisaabPalette.Marigold, marigoldSoft = HisaabPalette.MarigoldSoft,
    overdue = HisaabPalette.Overdue,
    surfaceSunken = HisaabPalette.SurfaceSunken, surfaceHigh = HisaabPalette.Surface,
    outlineStrong = HisaabPalette.OutlineStrong, marginRed = HisaabPalette.MarginRed,
    heroStart = Color(0xFF0B3B45), heroEnd = Color(0xFF0B6E6E),
    onHero = Color(0xFFF2FBFA), onHeroMuted = Color(0xB3F2FBFA),
)

val DarkHisaabColors = HisaabColors(
    lena = HisaabPalette.DLena, lenaSoft = HisaabPalette.DLenaSoft,
    dena = HisaabPalette.DDena, denaSoft = HisaabPalette.DDenaSoft,
    marigold = HisaabPalette.DMarigold, marigoldSoft = HisaabPalette.DMarigoldSoft,
    overdue = Color(0xFFFFB366),
    surfaceSunken = HisaabPalette.DSurfaceSunken, surfaceHigh = HisaabPalette.DSurfaceHigh,
    outlineStrong = HisaabPalette.DOutlineStrong, marginRed = HisaabPalette.DMarginRed,
    heroStart = Color(0xFF0F3A3E), heroEnd = Color(0xFF0A2428),
    onHero = Color(0xFFE6EEEC), onHeroMuted = Color(0xB3E6EEEC),
)

val LocalHisaabColors = staticCompositionLocalOf { LightHisaabColors }
```

```kotlin
// core/ui/theme/Theme.kt
private val LightScheme = lightColorScheme(
    primary = HisaabPalette.Peacock, onPrimary = Color.White,
    primaryContainer = HisaabPalette.PeacockSoft, onPrimaryContainer = HisaabPalette.Ink900,
    secondary = HisaabPalette.Ink700, onSecondary = Color.White,
    tertiary = HisaabPalette.Marigold, onTertiary = Color(0xFF2B1B00),
    background = HisaabPalette.Paper, onBackground = HisaabPalette.Ink900,
    surface = HisaabPalette.Surface, onSurface = HisaabPalette.Ink900,
    surfaceVariant = HisaabPalette.SurfaceSunken, onSurfaceVariant = HisaabPalette.Ink500,
    outline = HisaabPalette.OutlineStrong, outlineVariant = HisaabPalette.Outline,
    error = HisaabPalette.Dena, onError = Color.White,
)

private val DarkScheme = darkColorScheme(
    primary = HisaabPalette.DPeacock, onPrimary = Color(0xFF00201F),
    primaryContainer = HisaabPalette.DPeacockContainer, onPrimaryContainer = HisaabPalette.DTextPrimary,
    secondary = HisaabPalette.DTextSecondary, onSecondary = HisaabPalette.DPaper,
    tertiary = HisaabPalette.DMarigold, onTertiary = Color(0xFF2B1B00),
    background = HisaabPalette.DPaper, onBackground = HisaabPalette.DTextPrimary,
    surface = HisaabPalette.DSurface, onSurface = HisaabPalette.DTextPrimary,
    surfaceVariant = HisaabPalette.DSurfaceSunken, onSurfaceVariant = HisaabPalette.DTextSecondary,
    outline = HisaabPalette.DOutlineStrong, outlineVariant = HisaabPalette.DOutline,
    error = HisaabPalette.DDena, onError = Color(0xFF3A0A0A),
)

@Composable
fun HisaabTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val scheme = if (darkTheme) DarkScheme else LightScheme
    val extra = if (darkTheme) DarkHisaabColors else LightHisaabColors
    CompositionLocalProvider(
        LocalHisaabColors provides extra,
        LocalHisaabMotion provides HisaabMotion,
        LocalHisaabSpacing provides HisaabSpacing,
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = HisaabTypography,
            shapes = HisaabShapes,
            content = content,
        )
    }
}

object Hisaab {
    val colors: HisaabColors
        @Composable get() = LocalHisaabColors.current
}
```

Dynamic colour (Material You wallpaper colours) is **off**. Brand colours must stay constant so that "green means lena" never changes with a wallpaper.

### 4.7 Colour usage rules (checklist for every screen)

1. At most one `marigold` element on screen. If two things need attention, one of them is wrong.
2. `peacock` for primary buttons, selected states and links. Never for money.
3. `lena` and `dena` only for money, arrows beside money, and the words "lena hai" and "dena hai". Never for general success or error banners (use `peacock` for success, `dena` only for destructive actions and real errors).
4. Text on `lenaSoft` or `denaSoft` uses the dark ink of the same hue family (`#05301F`, `#4A0E0E`) in light mode.
5. Hairlines are `outline` at 1dp. Do not draw borders around cards in light mode: use a surface step and a soft shadow instead. In dark mode, use a 1dp `outline` border at 60% alpha, because shadows disappear.
6. Disabled controls use 38% alpha on content and 12% alpha on container.
7. Never place small `ink400` text on a `paper` background for anything the user must read. It is for decorative hints only.

---

## 5. Typography

### 5.1 Font choice and why

Two families, clearly different in job, both bundled offline (the app has no internet permission, so no downloadable fonts).

1. **Mukta** (SIL Open Font License) for all interface text. It was drawn to carry Latin and Devanagari in one harmonised family, so Hindi and English on the same line share x-height, weight and rhythm. It has seven weights. This is the main reason it replaces a generic default: shopkeepers will see Hindi labels and English names side by side all day.
2. **Manrope** (SIL Open Font License) for amounts and large display numbers. It has solid, open numerals, tabular figures (`tnum`) so amounts line up in a column, and enough weight range (up to ExtraBold) to make the balance feel firm. Manrope is used for digits and the rupee sign only, never for Hindi words.

Files to bundle in `res/font/` (lowercase, underscores): `mukta_regular.ttf`, `mukta_medium.ttf`, `mukta_semibold.ttf`, `mukta_bold.ttf`, `manrope_semibold.ttf`, `manrope_bold.ttf`, `manrope_extrabold.ttf`. If a variable font is easier to obtain, use it, but keep total font weight under 600 KB. Check that the rupee sign `₹` renders in both families on a real device. If Manrope's glyph is missing or odd on any weight, fall back to Mukta for the sign only.

### 5.2 Type scale (all sizes in `sp`)

| Style | Family | Size / line | Weight | Letter spacing | Use |
|---|---|---|---|---|---|
| `heroAmount` | Manrope | 44 / 52 | ExtraBold | -0.5 | Home hero total |
| `displayAmount` | Manrope | 36 / 44 | Bold | -0.3 | Ledger header balance |
| `numpadAmount` | Manrope | 48 / 56 | Bold | -0.5 | Amount being typed |
| `amountRow` | Manrope | 18 / 24 | SemiBold | 0 | Amount in list rows |
| `amountSmall` | Manrope | 13 / 18 | SemiBold | 0 | Running balance |
| `titleLarge` | Mukta | 26 / 34 | SemiBold | 0 | Screen titles |
| `titleMedium` | Mukta | 20 / 28 | SemiBold | 0 | Section titles, sheet titles |
| `bodyLarge` | Mukta | 17 / 26 | Regular | 0 | Primary body, party names |
| `body` | Mukta | 15 / 22 | Regular | 0 | Secondary body |
| `label` | Mukta | 14 / 20 | Medium | 0.1 | Buttons, chips, tabs |
| `caption` | Mukta | 12.5 / 18 | Regular | 0.1 | Timestamps, helper text |

Hindi lines use +2 to +4 sp extra line height because matras above and below the line collide at tight leading. Implement this by setting `lineHeight` on the Hindi-locale typography (see 5.4), not by hacking each Text.

Rules:

- Minimum size anywhere is 12sp, and nothing the user must act on is below 14sp.
- Sentence case everywhere. No ALL-CAPS labels, no tracked-out small-caps eyebrows. Hindi has no case anyway, and uppercase English next to Hindi looks uneven.
- Never accent a single word in a heading by colouring or italicising it.
- Use `maxLines` plus ellipsis for names (1 line in lists), but **never** ellipsise or wrap an amount. If an amount does not fit, shrink with `autoSize` (see 5.5) down to a minimum of 20sp, then horizontally scroll as the last resort.
- Do not use italics at all for Hindi. Do not use underline except for links.

### 5.3 Font family code

```kotlin
// core/ui/theme/Type.kt
val Mukta = FontFamily(
    Font(R.font.mukta_regular, FontWeight.Normal),
    Font(R.font.mukta_medium, FontWeight.Medium),
    Font(R.font.mukta_semibold, FontWeight.SemiBold),
    Font(R.font.mukta_bold, FontWeight.Bold),
)

val Manrope = FontFamily(
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold),
)

/** Tabular figures so digits line up in columns and do not jitter while counting. */
private const val TNUM = "tnum"

@Immutable
data class HisaabTextStyles(
    val heroAmount: TextStyle,
    val displayAmount: TextStyle,
    val numpadAmount: TextStyle,
    val amountRow: TextStyle,
    val amountSmall: TextStyle,
)

fun hisaabTextStyles() = HisaabTextStyles(
    heroAmount = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
        fontSize = 44.sp, lineHeight = 52.sp, letterSpacing = (-0.5).sp,
        fontFeatureSettings = TNUM,
    ),
    displayAmount = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = (-0.3).sp,
        fontFeatureSettings = TNUM,
    ),
    numpadAmount = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.Bold,
        fontSize = 48.sp, lineHeight = 56.sp, letterSpacing = (-0.5).sp,
        fontFeatureSettings = TNUM,
    ),
    amountRow = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 24.sp, fontFeatureSettings = TNUM,
    ),
    amountSmall = TextStyle(
        fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp, lineHeight = 18.sp, fontFeatureSettings = TNUM,
    ),
)

val LocalHisaabText = staticCompositionLocalOf { hisaabTextStyles() }
```

### 5.4 Material typography with Hindi line height

```kotlin
fun hisaabTypography(hindi: Boolean): Typography {
    val extra = if (hindi) 3.sp else 0.sp
    fun s(size: Float, line: Float, w: FontWeight, ls: Float = 0f) = TextStyle(
        fontFamily = Mukta, fontWeight = w,
        fontSize = size.sp, lineHeight = (line.sp + extra), letterSpacing = ls.sp,
    )
    return Typography(
        titleLarge = s(26f, 34f, FontWeight.SemiBold),
        titleMedium = s(20f, 28f, FontWeight.SemiBold),
        bodyLarge = s(17f, 26f, FontWeight.Normal),
        bodyMedium = s(15f, 22f, FontWeight.Normal),
        labelLarge = s(14f, 20f, FontWeight.Medium, 0.1f),
        labelMedium = s(13f, 18f, FontWeight.Medium, 0.1f),
        bodySmall = s(12.5f, 18f, FontWeight.Normal, 0.1f),
    )
}
```

Read the current locale in `HisaabTheme` (`LocalConfiguration.current.locales[0].language == "hi"`) and pass `hindi` in. Remember `HisaabTheme` must `remember(hindi)` the typography.

### 5.5 Auto-sizing amounts

Compose 1.8 added `autoSize` for text. Use it for hero and header amounts so large figures like `₹12,45,000` never clip on a small phone or at 200% font scale.

```kotlin
@Composable
fun FitAmountText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    minSize: TextUnit = 20.sp,
) {
    BasicText(
        text = text,
        style = style.copy(color = color),
        maxLines = 1,
        softWrap = false,
        autoSize = TextAutoSize.StepBased(minFontSize = minSize, maxFontSize = style.fontSize),
        modifier = modifier,
    )
}
```

If the compiled Compose version does not expose `autoSize`, implement a `Layout`-based fallback that measures and scales down in 2sp steps, or use `Modifier.drawWithContent` with `scale` computed from `measure`. Do not bump the Compose BOM without asking first.

---

## 6. Spacing, shape, elevation

### 6.1 Spacing scale (4dp base)

`2, 4, 8, 12, 16, 20, 24, 32, 40, 56, 72`. Name them `xxs, xs, s, m, l, xl, xxl, x3, x4, x5, x6`.

- Screen horizontal padding: `20dp` on phones (16dp below 360dp width).
- Gap between cards: `12dp`. Gap between sections: `24dp`.
- List row vertical padding: `14dp` (row height about 72dp with two text lines).
- Minimum touch target: `48x48dp`. Primary buttons: `56dp` high. Numpad keys: `64dp` high.
- Bottom action area padding: `16dp` plus navigation bar inset.

```kotlin
@Immutable
data class Spacing(
    val xxs: Dp = 2.dp, val xs: Dp = 4.dp, val s: Dp = 8.dp, val m: Dp = 12.dp,
    val l: Dp = 16.dp, val xl: Dp = 20.dp, val xxl: Dp = 24.dp, val x3: Dp = 32.dp,
    val x4: Dp = 40.dp, val x5: Dp = 56.dp, val x6: Dp = 72.dp,
    val screenH: Dp = 20.dp, val touch: Dp = 48.dp, val button: Dp = 56.dp,
)
val HisaabSpacing = Spacing()
val LocalHisaabSpacing = staticCompositionLocalOf { HisaabSpacing }
```

### 6.2 Shape scale: radius follows hierarchy

The earlier version used one radius for everything, which is a main cause of the flat look. Use a ladder:

| Token | Radius | Used on |
|---|---|---|
| `chip` | 10dp | Chips, small tags |
| `field` | 14dp | Text fields, list row pressed state |
| `button` | 16dp | Buttons |
| `card` | 20dp | Cards, ledger bubbles (see 9.7 for bubble tails) |
| `sheet` | 28dp (top corners) | Bottom sheets, dialogs |
| `hero` | 28dp | Hero balance card |
| `full` | 50% | Avatars, FAB, numpad confirm key |

```kotlin
val HisaabShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)
```

### 6.3 Elevation

- Light theme: two levels only. `raised` (cards): shadow 0 1dp 2dp ink 6% plus 0 6dp 16dp ink 6%. `floating` (FAB, hero card, sheets): 0 2dp 4dp ink 8% plus 0 12dp 28dp ink 12%. Compose's `Modifier.shadow` produces hard shadows on old devices, so use `shadow(elevation, shape, ambientColor, spotColor)` with soft ink-tinted colours (`Color(0x330B1F2A)`), not pure black.
- Dark theme: no shadows. Use `surface` then `surfaceHigh`, and a 1dp `outline` border at 60% alpha on cards.
- Press state raises nothing. It scales (see 7.4).

---

## 7. Motion system

### 7.1 Philosophy

Material's current direction replaces fixed durations and easing curves with spring physics, so motion feels responsive and can be interrupted. Hisaab adopts the idea on the stable Compose artifact by defining its own spring specs. All movement uses springs. Fades and colour changes use short tweens. Nothing loops by itself.

### 7.2 Motion tokens

```kotlin
// core/ui/motion/Motion.kt
object HisaabMotion {
    // Things that move or resize (position, scale, size)
    val spatialFast  = spring<Float>(dampingRatio = 0.8f, stiffness = 900f)
    val spatial      = spring<Float>(dampingRatio = 0.8f, stiffness = 380f)
    val spatialSlow  = spring<Float>(dampingRatio = 0.85f, stiffness = 200f)
    // Things that change colour or opacity (no overshoot)
    val effectsFast  = spring<Float>(dampingRatio = 1f, stiffness = 1600f)
    val effects      = spring<Float>(dampingRatio = 1f, stiffness = 800f)

    // Fixed-duration, only where a spring is wrong (progress, counters)
    const val countUpMs = 400
    const val inkWriteMs = 520
    const val screenMs = 260
    const val fadeMs = 150
    const val snackbarMs = 150

    val standardEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)   // emphasised decelerate
}
val LocalHisaabMotion = staticCompositionLocalOf { HisaabMotion }
```

### 7.3 The reduced-motion rule

Read the user's animation scale: `Settings.Global.ANIMATOR_DURATION_SCALE == 0f` means motion is off. In that case every spring becomes `snap()`, the counter jumps to its final value, the ink write-in is replaced by a 100 ms fade, and the intro shows a static frame. Expose it once:

```kotlin
@Composable
fun rememberReduceMotion(): Boolean {
    val ctx = LocalContext.current
    return remember {
        Settings.Global.getFloat(ctx.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
}
```

Every animated component takes its specs through a helper that honours this flag.

### 7.4 Press feedback (every tappable thing)

Scale to 0.97 with `spatialFast` on press, back to 1 on release. Add a subtle haptic only for primary actions (see Section 13). Never use the default grey ripple on coloured cards: use a 12% white or ink ripple clipped to the shape.

```kotlin
fun Modifier.pressScale(interaction: MutableInteractionSource, pressed: Float = 0.97f): Modifier = composed {
    val isPressed by interaction.collectIsPressedAsState()
    val reduce = rememberReduceMotion()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) pressed else 1f,
        animationSpec = if (reduce) snap() else HisaabMotion.spatialFast,
        label = "pressScale",
    )
    graphicsLayer { scaleX = scale; scaleY = scale }
}
```

### 7.5 Screen transitions

- Navigating deeper (list to ledger): shared-element for the party avatar and name (using `SharedTransitionLayout` and `sharedBounds`), plus the new screen sliding up 24dp while fading in, over `screenMs` (260 ms) with `standardEasing`. The outgoing screen fades to 0.9 alpha and does not slide.
- Going back: reverse. Support predictive back (Android 14+), with `enableOnBackInvokedCallback="true"` in the manifest.
- Tab change in the bottom nav: cross-fade 150 ms, no slide (tabs are siblings, not a hierarchy).
- Bottom sheets: spring in from the bottom using `spatial`, scrim fades to 40% black in 150 ms.
- Onboarding steps: horizontal slide of 32dp plus fade, 260 ms, direction by forward or back.

### 7.6 The signature: "likhai" (write-in) motion

This is the one memorable element. When an entry is saved:

1. The numpad sheet collapses (spring, 250 ms).
2. A new ledger row is inserted with the amount hidden. The row height grows from 0 with `spatial` (list uses `animateItem()`).
3. The amount is revealed left to right by an animated clip, as if written with a pen, over 520 ms, with a thin 2dp ink-coloured "pen tip" line travelling at the clip edge, fading at the end.
4. At the end of the reveal, the person's header balance counts to its new value over 400 ms, and the arrow icon in the row gets a single 1.0 to 1.15 to 1.0 pop.
5. A soft haptic `CONFIRM` (API 30+) or a short `KEYBOARD_TAP` fallback fires at step 3's end.

```kotlin
@Composable
fun InkRevealText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    play: Boolean,
    onFinished: () -> Unit = {},
) {
    val reduce = rememberReduceMotion()
    val progress = remember { Animatable(if (play && !reduce) 0f else 1f) }
    LaunchedEffect(play) {
        if (play) {
            if (reduce) progress.snapTo(1f)
            else progress.animateTo(1f, tween(HisaabMotion.inkWriteMs, easing = HisaabMotion.standardEasing))
            onFinished()
        }
    }
    val penColor = color
    Text(
        text = text, style = style, color = color,
        modifier = modifier.drawWithContent {
            val p = progress.value
            clipRect(right = size.width * p) { this@drawWithContent.drawContent() }
            if (p < 1f) {
                val x = size.width * p
                drawLine(
                    color = penColor.copy(alpha = 1f - p),
                    start = Offset(x, 0f), end = Offset(x, size.height),
                    strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round,
                )
            }
        },
    )
}
```

Only new entries play this animation, exactly once, tracked by an "already played" id set in the ViewModel. Scrolling an old list must never replay it.

### 7.7 Counting balance

When a balance changes, animate from the old to the new value over 400 ms with `FastOutSlowIn`, formatting every frame through the single `MoneyFormat` function so grouping stays Indian during the count. Do not animate on first composition of a screen: show the real value immediately, only animate on changes after the screen is visible.

```kotlin
@Composable
fun animatedPaise(target: Long): Long {
    val reduce = rememberReduceMotion()
    var previous by remember { mutableLongStateOf(target) }
    val anim = remember { Animatable(target.toFloat()) }
    LaunchedEffect(target) {
        if (reduce || previous == target) { anim.snapTo(target.toFloat()) }
        else { anim.animateTo(target.toFloat(), tween(HisaabMotion.countUpMs, easing = FastOutSlowInEasing)) }
        previous = target
    }
    return anim.value.roundToLong()
}
```

### 7.8 List motion

- `LazyColumn` items use `Modifier.animateItem()` so inserts, deletes and reorders glide (sorting changes feel physical).
- Delete: row slides out to the end and collapses, an undo snackbar rises for 5 seconds with a visible countdown ring on the "Undo" button. If the user taps Undo the row returns in the same place.
- Skeleton loading: grey blocks with one shimmer sweep (a single left-to-right pass of 900 ms, repeated at most twice) only when loading takes longer than 250 ms. Under 250 ms show nothing, to avoid flash.

### 7.9 Motion budget

- Maximum two things animating at the same time on screen except during the likhai moment.
- 60 fps on a mid-range phone is a hard requirement. If a frame cost shows up in the profiler, remove the effect, do not lower the quality of the rest.
- No `infiniteRepeatable` anywhere except the mic recording pulse (only while recording, 1.2 s period) and the one-time intro shimmer which is not infinite.

---
