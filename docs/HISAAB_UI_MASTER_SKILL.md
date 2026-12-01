# HISAAB UI/UX MASTER SKILL

**Version 2.0 | Android (Kotlin + Jetpack Compose + Material 3) | Offline-first digital khata for small shops**

This file is a complete design and implementation brief. It replaces the visual direction used in Steps 2 to 5. Logic, data layer, security and navigation from `SPEC.md` stay exactly as they are. Only the look, feel, motion, copy and component code change.

---

## 0. How the agent must use this file

0.1. Read the whole file once before touching code. Then work section by section in the order given in Section 20.

0.2. This file wins over `DESIGN_SYSTEM.md` wherever they disagree. After you adopt it, rewrite `DESIGN_SYSTEM.md` so it points here and holds only the token names and the rules that were actually implemented.

0.3. Everything the shopkeeper sees comes from string resources, in both `values/strings.xml` and `values-hi/strings.xml`. The Hindi strings in this file are suggestions. Keep them short, in Devanagari, using the everyday words shopkeepers use (udhaar, jama, hisaab, baaki), not formal Sanskritised Hindi.

0.4. Never copy anything from another khata app: not names, icons, illustrations, colours, layouts pixel for pixel, or text. The patterns in Section 3 are conventions shared by the whole category (a list of people with balances, a ledger per person, two big action buttons). The identity in this file (ruled-paper ledger, ink, marigold, the "likhai" write-in motion) is original to Hisaab.

0.5. Do not add dependencies without asking. The only additions this file requests are bundled fonts (OFL licensed) and, optionally, `androidx.compose.material:material-icons-extended` or a set of custom vector drawables. Everything else is already in the approved list. Do **not** adopt alpha Material 3 Expressive APIs. This file gives you its own spring motion tokens so the app feels alive on the stable artifact.

0.6. Every screen you finish must be verified on the real phone in light mode, dark mode, Hindi, and at 130% font size. Attach screenshots. A screen is not done without them.

0.8. Work through OpenCode's own skills and subagents as described in Section 22. That section is mandatory: split this file into skills first, then run every slice through the builder, reviewer and device-verifier loop.

0.7. If a decision in this file is marked **DECISION**, put it in exactly one place in code (a single mapping function or token) so the owner can flip it in one line after user testing.

---

## 1. Honest diagnosis: why the current UI feels bad

The owner looked at the build after Step 5 and called the UI poor. That judgement is fair. These are the concrete reasons, so the fix is aimed at causes and not at taste.

1. **It is a component catalogue, not a product.** Palette swatches, chips and avatars on a white page say "design system demo". A shopkeeper has no emotional anchor. There is no moment where the app feels like a *khata*.

2. **Flat and uniform.** Every surface is the same near-white, every card the same radius, no depth hierarchy. When nothing is more important than anything else, nothing feels premium.

3. **The balance is not the hero.** In a khata app the single most important object is "how much will I receive". It must dominate the home screen the way a bank balance dominates a banking app. Right now it is just another number.

4. **Colour is used as decoration instead of information.** Green and red must carry meaning in a way that is checked everywhere, and they must be paired with an arrow or a word so colour is never the only signal.

5. **Generic type.** Default sans-serif at default weights, amounts not set in a face that makes numbers feel solid and trustworthy.

6. **No motion that answers the user.** Premium feel in fintech comes less from decoration and more from how the app responds: a number that counts up, a save that visibly "lands", a list item that slides away with an undo. Static screens feel cheap.

7. **No sense of place.** The app does not look like it belongs to an Indian shop counter. A bahi-khata (the traditional ruled ledger with a red margin line), a steel tiffin, a marigold garland, a shutter lit by a tungsten bulb: this is the visual world of the user, and the UI should quietly borrow from it.

The fix is not "more decoration". It is: one strong identity idea, a hero balance, a disciplined colour and type system, and motion that confirms every action.

---

## 2. Concept and design principles

### 2.1 The one big idea: "The ledger that writes itself"

Hisaab looks like a modern, calm, dark-ink-and-paper product, and has **one memorable signature**: whenever an amount is saved, it is *written into the ledger* with a left-to-right ink reveal, the running balance updates with a short count, and a faint tick settles. The user's old habit (writing with a pen in a notebook) becomes the app's motion language. The intro video tells the same story (a man writes in a notebook, the numbers lift off the page and organise themselves in his phone). The app's motion must feel like the continuation of that film.

Everything else stays quiet. Follow the rule: spend boldness in one place.

### 2.2 Six principles

1. **Balance first.** On every screen where money is shown, the biggest, boldest thing is the money that matters most.
2. **One screen, one job, one primary button.** Maximum two primary choices on any screen.
3. **Thumb zone.** Primary actions live in the bottom 40% of the screen. Titles and read-only info live at the top.
4. **Numbers are sacred.** Large, tabular, Indian-grouped (`₹1,25,000`), never truncated, never wrapped, never shown in a thin weight.
5. **Colour carries meaning, shape repeats it.** Every money state has colour, an arrow or sign, and a word.
6. **Motion confirms, never decorates.** Non-user-triggered looping animation is banned. Motion happens in response to a tap, a save, a screen change or a reveal at launch.

### 2.3 Brand personality in three words

Steady. Warm. Sharp. The app should feel like a trusted munim (accountant) who is quick with numbers, never rude about money, and never wastes the shopkeeper's time.

### 2.4 Who we design for

Age 25 to 55. Stands at a counter, one hand free. Often reads Hindi more easily than English. Sunlight and shop bulbs hit the screen, so contrast matters. Phones are frequently mid-range with 3 to 4 GB RAM, so the UI must stay smooth without heavy effects. Some users have never used a banking app. They know "udhaar", "jama", "baaki", "hisaab", "kitna dena hai".

---

## 3. Research summary and category patterns

### 3.1 What was actually looked at

An online search was run on khata and ledger apps, Indian small-business finance apps, Material 3 Expressive and Compose motion practice. Some of the pages could not be read in full (several were store listings and reviews with little UI detail), so the patterns below mix what those sources show with long-established practice in this category and in payment apps. Treat them as conventions, not as quotes.

One public design case study described the main khata app's reality in one sentence worth keeping on the wall: the users are not designers and many are not fully comfortable even with banking apps. Another source, a free design guide for credit-entry apps, listed the exact core set that matters: a customer list with a clear balance, a per-customer ledger with a "new entry" action, an entry screen with a big number pad and a given/received toggle, instant balance update on save, a clear path to reminders, friendly empty states, and speed above all.

The Material 3 documentation and sample apps show the current direction on Android: tonal surfaces rather than heavy shadows, spring based motion instead of fixed easing curves, large rounded shapes, and shared-element transitions.

### 3.2 Patterns that every successful khata app shares (adopt as conventions)

| Pattern | Why it works | How Hisaab does it |
|---|---|---|
| Person list with a signed balance on the right | Answers "who owes me" in one glance | Party row with name, last activity, balance with arrow |
| Total receivable at the very top | Gives the owner a daily scoreboard | Hero balance card |
| Two big buttons on the ledger screen | Two verbs cover 95% of actions | "Udhaar diya" and "Paisa mila" sticky at bottom |
| Custom number pad | Keyboard is slow and error-prone | Own numpad, large keys, haptic |
| Chat-like ledger | Entries feel like a conversation, easy to read | Bubble entries, left and right |
| One-tap WhatsApp reminder | The awkward conversation made polite | Reminder chip on the ledger header |
| Running balance on each row | Builds trust, settles arguments | Small muted figure under every amount |
| Search at top of the list | Hundreds of customers | Pull-down search field |

### 3.3 Where Hisaab is deliberately different

1. **Ink and ruled-paper identity.** Not a copy of a blue or red corporate UI. A dark teal-ink hero, ruled-line background on ledger screens, a thin red margin line like a bahi-khata, and a marigold accent used only for the voice mic and the single most important call to action on a screen.
2. **Voice is a first-class citizen.** The mic is not a hidden icon. It is the marigold button on the home screen.
3. **The write-in motion.** Nobody else makes saving feel like writing.
4. **Hindi typography treated with care.** A font family that supports Devanagari natively, with line heights tuned for matras, not a Latin font with a fallback.
5. **Calm numbers.** Counting animations are short (400 ms max) and only on balance changes, never on scroll.

### 3.4 Patterns to avoid (seen in the category, harmful for trust)

- Banner ads, promo carousels and coin schemes on the core screens. Hisaab has none in V1.
- Five or six bottom-nav tabs. Hisaab keeps four.
- Red for *everything* money-related. Red is for money going out or owed by the shop, not a general alert colour.
- Icon-only actions without labels.
- Long forms. Maximum three fields on any add screen before "Save".

---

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

## 12. Microcopy (Hinglish default, Hindi and English variants)

Voice: short, respectful, active, in the everyday language of the shop counter. No jargon (not "ledger", "transaction", "sync"). No exclamation marks except the first success. Errors say what happened and what to do. Buttons name the action. Use "aap" form. The same action keeps one name through its whole flow (Save karo, then the toast says "Save ho gaya").

| Key | Hindi (values-hi) | English (values) |
|---|---|---|
| `hero_receive_label` | आपको लेना है | You will receive |
| `hero_pay_label` | देना है | To pay |
| `hero_net_label` | कुल | Net |
| `btn_got` | पैसा मिला | Payment received |
| `btn_gave` | उधार दिया | Gave credit |
| `btn_got_supplier` | माल लिया | Took goods |
| `btn_gave_supplier` | पैसे दिए | Paid |
| `btn_save` | सेव करो | Save |
| `btn_continue` | आगे बढ़ो | Continue |
| `btn_start` | शुरू करो | Get started |
| `btn_remind` | रिमाइंडर भेजो | Send reminder |
| `running_balance` | बाकी %1$s | Balance %1$s |
| `settled` | हिसाब साफ़ | All settled |
| `owes_you` | लेना है | Owes you |
| `you_owe` | देना है | You owe |
| `days_pending` | %1$d दिन से बाकी | Pending %1$d days |
| `search_hint` | नाम या नंबर खोजो | Search name or number |
| `note_hint` | नोट लिखो (ज़रूरी नहीं) | Add a note (optional) |
| `undo` | वापस लाओ | Undo |
| `entry_deleted` | एंट्री हटा दी | Entry deleted |
| `saved` | सेव हो गया | Saved |
| `pin_warning` | PIN भूल गए तो डेटा वापस नहीं आएगा | If you forget the PIN, data cannot be recovered |
| `pin_wrong` | गलत PIN। %1$d मौके बचे | Wrong PIN. %1$d tries left |
| `pin_locked` | %1$d सेकंड बाद कोशिश करो | Try again in %1$d seconds |
| `empty_customers_title` | पहला कस्टमर जोड़ो | Add your first customer |
| `empty_customers_body` | नाम और नंबर डालो, बाकी हम संभालेंगे | Add a name and number, we handle the rest |
| `empty_ledger_title` | पहली एंट्री लिखो | Write the first entry |
| `empty_reminders_title` | कोई रिमाइंडर नहीं | No reminders |
| `empty_search_title` | कोई नहीं मिला | No matches |
| `voice_listening` | बोलो… | Listening… |
| `voice_confirm` | सही है, सेव करो | Looks right, save |
| `backup_last` | आखिरी बैकअप: %1$s | Last backup: %1$s |
| `backup_stale` | 7 दिन से बैकअप नहीं लिया | No backup in 7 days |
| `offline_note` | ये सिर्फ़ आपके फ़ोन में रहता है | This stays only on your phone |
| `reminder_default_hi` | नमस्ते {name} जी, आपका ₹{amount} बाकी है। कृपया सुविधा से भेज दीजिए। धन्यवाद, {shop} | (Hindi only) |
| `reminder_default_en` | (English only) | Hello {name}, a gentle reminder that ₹{amount} is pending. Kindly pay when convenient. Thank you, {shop} |

Rules for errors and emptiness: never "Oops", never apologise, always give the fix ("Mobile number 10 digit ka hona chahiye"). Reminder messages are polite, never threatening, and must be editable before sending.

---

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

---

## 19. Intro video link (for the Google Flow clips)

The video is made outside the app. The app only needs `res/raw/intro.mp4` (720x1280, 24 fps, H.264, under 8 MB). Match the colours of the video's last frame to `peacockDeep` (`#08454A`), so the cut into Get Started is invisible. Keep the video's palette warm tungsten with a teal glow from the phone, the same teal as `peacock`. The numbers that lift off the notebook should be golden (close to `marigold`), and the clean amounts that settle into the phone should be white on teal, the exact look of the hero card.

---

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

---

## 21. Final note to the agent

The previous UI failed because it was correct but anonymous. The target is the opposite: a calm, confident app that feels like a trusted ledger, with a single signature moment (the write-in), a hero balance that always answers the owner's first question, and numbers that look expensive. Restraint is the premium. When in doubt, remove a decoration, enlarge the number, and make the next action obvious.

---

## 22. How OpenCode must work: use your own subagents and skills

This section is mandatory. The agent (OpenCode) must not do the whole redesign in one long context. It must split the work between **skills** (reusable instructions loaded on demand) and **subagents** (specialised helpers that get a small, focused task). This keeps context small, makes each step checkable, and lowers token cost.

> Folder names and frontmatter fields below follow OpenCode's own documentation at the time of writing. OpenCode has had V1 and V2 docs, so before creating files, check the docs for the installed version (`opencode.ai/docs`) and adjust names if they differ. If a field is unsupported, drop it and keep the intent.

### 22.1 What goes where

| Thing | Location | Purpose |
|---|---|---|
| Project rules | `AGENTS.md` in the repo root | Short rules every agent reads (see 22.5) |
| Skills | `.opencode/skills/<name>/SKILL.md` | Reusable instructions, loaded on demand with the `skill` tool |
| Subagents | `.opencode/agents/<name>.md` | Specialised helpers, `mode: subagent`, invoked by the main agent or with an @mention |
| Permissions | `opencode.json` or agent frontmatter | Which skills and tools each agent may use |

Skill rules: the file must be named `SKILL.md` in capitals, inside a folder with the skill's name. The frontmatter needs `name` and `description`. Names are lowercase with hyphens and must be unique. The description must say when to use the skill, because that is what the agent sees before loading it.

### 22.2 Step 0: split this master file into skills (do this first)

Do **not** keep the whole 13,000-word file in context for every task. Create these skills from the matching sections, copying the text and code verbatim, and keep this master file as the source of truth in `docs/`.

| Skill name | Built from | Use when |
|---|---|---|
| `hisaab-design-tokens` | Sections 4, 5, 6, 7 | Writing or changing colours, fonts, shapes, spacing, motion |
| `hisaab-components` | Sections 8 and 9 | Building or editing any shared composable |
| `hisaab-screens` | Sections 10 and 11 | Building or editing a screen layout |
| `hisaab-copy-hindi` | Section 12 | Adding or changing any user-visible string |
| `hisaab-a11y-perf` | Sections 13, 14, 15, 16 | Reviewing accessibility, haptics, dark mode, performance |
| `hisaab-code-rules` | Sections 17 and 18 | Any Kotlin or Compose code |
| `hisaab-device-verify` | Section 20 plus 22.4 | Finishing any slice: build, test, install, screenshot |

Template for each skill file:

```markdown
---
name: hisaab-components
description: Use when building or editing a shared Compose component in Hisaab (buttons, hero card, party row, entry bubble, numpad). Contains the exact spec and code.
---

# Hisaab components
(copy Section 8 and 9 here)
```

### 22.3 Subagents to create

Create these files in `.opencode/agents/`. Each one has a narrow job, so it gets a short prompt and returns a short result. Tune the `model` to a cheaper one for read-only work if available.

```markdown
---
description: Implements one Compose slice (tokens, a component, or a screen) exactly as specified in the Hisaab master file. Use for all UI code writing.
mode: subagent
temperature: 0.2
permission:
  skill:
    "hisaab-*": "allow"
---
You are the Hisaab UI builder. Before writing code, load the skills that match the task
(hisaab-design-tokens, hisaab-components, hisaab-screens, hisaab-code-rules, hisaab-copy-hindi).
Build only the slice you were given. Use theme tokens and string resources only. Add previews
(light, dark, Hindi, large font). Do not touch the data layer, navigation or security code.
Return: files changed, what was built, anything that deviates from the spec and why.
```
Name it `ui-builder.md`.

```markdown
---
description: Read-only reviewer. Compares finished UI code against the Hisaab master file and lists violations. Never edits files.
mode: subagent
temperature: 0.1
permission:
  edit: deny
  skill:
    "hisaab-*": "allow"
---
You are the Hisaab UI reviewer. Load hisaab-code-rules, hisaab-design-tokens and hisaab-a11y-perf.
Check the given files for: hard-coded colours, sizes or strings; missing Hindi strings; amounts that can
wrap or truncate; gradients outside the two allowed; more than one marigold element per screen; colour used
as the only signal; missing contentDescription; touch targets under 48dp; looping animations;
missing reduced-motion handling. Return a numbered list: file, line, rule broken, suggested fix.
```
Name it `ui-reviewer.md`.

```markdown
---
description: Writes and checks Hindi and English UI strings for Hisaab in the shopkeeper's everyday language. Edits only strings.xml files.
mode: subagent
temperature: 0.3
permission:
  skill:
    "hisaab-copy-hindi": "allow"
---
You are the Hisaab copywriter. Load hisaab-copy-hindi. Every key must exist in values/strings.xml and
values-hi/strings.xml. Hindi must use simple Devanagari words shopkeepers use (udhaar, jama, baaki, hisaab),
polite "aap" form, short, no jargon. Errors say what happened and what to do. Keep one name per action
across the flow. Return a table of the keys you added or changed.
```
Name it `copywriter-hi.md`.

```markdown
---
description: Read-only accessibility and performance auditor for Hisaab screens (font scale, TalkBack semantics, contrast, jank risks).
mode: subagent
temperature: 0.1
permission:
  edit: deny
  skill:
    "hisaab-a11y-perf": "allow"
---
You audit accessibility and performance. Check: merged semantics on rows with spoken amounts, 48dp targets,
behaviour at 130 / 150 / 200 percent font scale, contrast of every token pair used, no per-row shadows in
lists, stable keys in LazyColumn, animations on graphicsLayer, reduced-motion path. Return findings sorted by
severity with the exact fix.
```
Name it `a11y-auditor.md`.

```markdown
---
description: Builds, runs unit tests, installs on the connected phone, takes screenshots in light, dark, Hindi and large font, and reports pass or fail. Does not change app code.
mode: subagent
temperature: 0.1
permission:
  skill:
    "hisaab-device-verify": "allow"
---
You verify slices on the real device. Load hisaab-device-verify. Run assembleDebug and testDebugUnitTest,
install the APK for user 0, then capture screenshots in the four modes (light, dark, Hindi, 130 percent font).
Report: build result, test counts, failures with the first error lines, and the screenshot file names.
Never edit source files. Clean up temporary files afterwards.
```
Name it `device-verifier.md`.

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

### 22.5 `AGENTS.md` (create or update at the repo root)

```markdown
# Hisaab: rules for all agents
- Android, Kotlin, Jetpack Compose, Material 3. Offline-first. SPEC.md is the product truth.
- UI truth is docs/HISAAB_UI_MASTER_SKILL.md and the hisaab-* skills built from it.
- Money is Long paise through MoneyFormat. Never Double or Float.
- No hard-coded colours, sizes or strings. Both values/ and values-hi/ for every string.
- No new dependency or permission without asking the owner first.
- Use the orchestrator loop: copywriter-hi, ui-builder, ui-reviewer + a11y-auditor, device-verifier.
- A slice is done only with build green, tests green, and light/dark/Hindi/large-font screenshots.
- Never delete or ignore a failing test to get green.
```

### 22.6 Permissions example (`opencode.json`)

```json
{
  "permission": {
    "skill": {
      "*": "deny",
      "hisaab-*": "allow"
    }
  }
}
```

Adjust if other skills are already in use. The goal is that Hisaab's skills are always available and that read-only subagents cannot edit files.

### 22.7 Definition of done for this section

- [ ] The seven skills exist and show up in OpenCode's available skills.
- [ ] The five subagents exist and can be called by @mention.
- [ ] `AGENTS.md` is updated.
- [ ] Slice 1 (tokens) was completed through the full loop, with review findings and device screenshots reported.
