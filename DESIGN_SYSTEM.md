# Hisaab — Design System

**Status:** Stitch foundation applied to `core/ui` tokens, shared components and launcher mark.

> **Visual truth (owner decision):** [`docs/STITCH_UI_DECISION.md`](docs/STITCH_UI_DECISION.md)
> and the owner-made Stitch export
> `D:\downloads\stitch_new_project (1)\stitch_new_project\vyapar_ledger\DESIGN.md`.
> These supersede the earlier bahi-khata look described in `docs/HISAAB_UI_MASTER_SKILL.md`
> (ruled paper, red margin, likhai write-in, peacock/marigold/ink palette). Product and
> engineering constraints in `SPEC.md` still apply. This file records the token names in
> code, the measured contrast of every pair actually used, and the compatibility shims.

**Rule:** feature code never writes a literal `Color(0x…)`, `sp` or `dp`. It reads
`MaterialTheme.colorScheme`, `Hisaab.colors`, `LocalHisaabText`, `LocalHisaabSpacing` or
`LocalHisaabMotion`.

---

## 1. The identity in one paragraph

Clean corporate-fintech: crisp white cards on slate `#F8FAFC`, one deep-emerald hero
(`#004D40 → #00796B`) as the single memorable surface, mint `#E6F4EA` for selected chips,
and amber `#F59E0B` reserved for the voice action. Money ink stays green/red and always
carries a word or arrow. Mukta sets UI copy, Manrope sets money with tabular figures.
Motion answers an action only: 150ms fades and small press scales; nothing loops, nothing
writes itself in.

Typography note: Stitch asks for Plus Jakarta Sans + Inter, but the owner rejected new
fonts. The bundled **Mukta + Manrope** are kept (same clean feel, Devanagari coverage).
The app opens in **English**; `values-hi/` remains for an explicit later choice.

---

## 2. Implemented tokens

All in `app/src/main/java/com/hisaab/app/core/ui/theme/`.

### 2.1 `Color.kt`

| Symbol | Kind | Notes |
|---|---|---|
| `HisaabPalette` | object | Raw hex, light (`Ink*`, `Paper`, `Surface`, `Peacock*`, `Marigold*`, `Lena*`, `Dena*`, `Overdue`, `MarginRed`, `OnMarigold*`) and dark (`D*`). Not read by feature code. |
| `HisaabColors` | `@Immutable` data class | `lena`, `lenaSoft`, `onLenaSoft`, `dena`, `denaSoft`, `onDenaSoft`, `marigold`, `marigoldSoft`, `overdue`, `surfaceSunken`, `surfaceHigh`, `outlineStrong`, `marginRed`, `heroStart`, `heroEnd`, `onHero`, `onHeroMuted`, `onHeroLena`, `onHeroDena`, `settled` |
| `LightHisaabColors` / `DarkHisaabColors` | values | |
| `LocalHisaabColors` | CompositionLocal | |
| `Hisaab.colors` | `@Composable` accessor | in `Theme.kt` |
| `AvatarTonesLight` / `AvatarTonesDark` | 6 pairs | teal/slate/amber/green/red pairs, none mistaken for money |
| `LocalAvatarTones` | CompositionLocal | |

**Palette mapping (old name → Stitch value):**

| Old token | New value | Role |
|---|---|---|
| `Ink900` | `#0F172A` | primary text |
| `Ink700` | `#334155` | secondary emphasis |
| `Ink500` | `#475569` | secondary text |
| `Ink400` | `#5F6F85` | placeholder (darkened from Stitch `#94A3B8`, which failed) |
| `Paper` | `#F8FAFC` | slate canvas |
| `Surface` | `#FFFFFF` | card |
| `SurfaceSunken` | `#F1F5F9` | segmented control, PIN tiles, input fill |
| `Outline` | `#E2E8F0` | card/search border |
| `OutlineStrong` | `#64748B` | input border, inactive nav |
| `Peacock` | `#00796B` | teal primary / hero end |
| `PeacockDeep` | `#004D40` | deep emerald / hero start |
| `PeacockSoft` | `#E6F4EA` | mint selected pill |
| `Marigold` | `#F59E0B` | voice FAB only |
| `MarigoldSoft` | `#FEF3C7` | amber badge fill |
| `OnMarigold` | `#0F172A` | dark glyph on amber (white was 2.15:1) |
| `OnMarigoldSoft` | `#92400E` | amber badge text |
| `Lena` / `LenaSoft` / `OnLenaSoft` | `#15803D` / `#DCFCE7` / `#15803D` | credit |
| `Dena` / `DenaSoft` / `OnDenaSoft` | `#B91C1C` / `#FEE2E2` / `#B91C1C` | debit |
| `Overdue` | `#B45309` | overdue hint |
| `MarginRed` | `#B91C1C` | retired; kept only for compilation |

Every previous public name survives: `credit`, `onCredit`, `creditContainer`,
`onCreditContainer`, `debit`, `onDebit`, `debitContainer`, `onDebitContainer` remain as
deprecated aliases over the lena/dena fields. Nothing new may use them.

### 2.2 `Type.kt`

Unchanged families (owner decision): `Mukta` (UI) and `Manrope` (money, `fontFeatureSettings
= "tnum"`, never wrapped). `HisaabTextStyles` = `heroAmount` 44/52 ExtraBold, `displayAmount`
36/44 Bold, `numpadAmount` 48/56 Bold, `amountRow` 18/24 SemiBold, `amountSmall` 13/18
SemiBold. `hisaabTypography(hindi)` adds +3sp line height when the locale is `hi`.
Deprecated `AmountStyles` / `AmountStyleSet` kept.

### 2.3 `Shape.kt`

`CardRadius` 16 · `ButtonRadius` 14 · `FieldRadius` 12 · `PinKeyRadius` 14 ·
`ChipRadius` pill (percent 50) · `SheetRadius` 16 · `HeroRadius` 16 · `FullShape` 50%.
Matching `CardShape`, `ButtonShape`, `FieldShape`, `PinKeyShape`, `ChipShape`, `SheetShape`
(top corners only), `HeroShape`; `HisaabShapes` maps them onto Material slots.
`HisaabCardShape` is kept as an alias.

### 2.4 `Spacing.kt`

`xxs 2 · xs 4 · s 8 · m 12 · l 16 · xl 20 · xxl 24 · x3 32 · x4 40 · x5 56 · x6 72`;
`screenH 16` (Stitch gutter), `touch 48`, `button 48`, `navBar 64`, `searchHeight 48`,
`pinKey 56`. `MinTouchTarget`, `PrimaryButtonHeight`, `ListRowMinHeight`, `NumpadKeyHeight`,
`BottomNavHeight`, `SearchFieldHeight` are exported constants. Deprecated aliases `sm`,
`md`, `lg`, `xxxl`, `screenHorizontal`, `cardEdge`, `LocalSpacing` are kept.

### 2.5 `Motion.kt`

Springs `spatialFast` 0.8/900, `spatial` 0.8/380, `spatialSlow` 0.85/200, `effectsFast`
1/1600, `effects` 1/800. Fixed: `countUpMs 400`, `screenMs 260`, `fadeMs 150`,
`snackbarMs 150`. `inkWriteMs` is deprecated and aliased to 150ms — the likhai reveal is
gone. `rememberReduceMotion()` reads `ANIMATOR_DURATION_SCALE`; `orSnap()` snaps when set.

### 2.6 `MoneyTone.kt`

`MoneyTone { Lena, Dena, Settled }`, `EntryType.rowTone()`, `balanceTone(netPaise)`,
`MoneyTone.color()`. `net = Σ GAVE − Σ GOT`; positive = receive, negative = pay.

### 2.7 Retired effects

`Modifier.ruledPaper(...)` is a no-op (public signature kept). `InkRevealText(...)` renders
text immediately with a 150ms fade only — no clip, no pen tip (public signature kept).
`HisaabMark(...)` in `core/ui/component` draws the launcher mark as vectors for splash and
empty states.

---

## 3. Contrast, measured

WCAG 2.1 relative luminance computed from the shipped hex values (`(Lmax+0.05)/(Lmin+0.05)`).
Body text and amounts ≥ 4.5:1; large text and non-text UI (dots, borders, icons) ≥ 3:1.
Amounts are held to 4.5:1 even when large. Values are rounded to two decimals.

### 3.1 Light

| Foreground | Background | Ratio | Need | Result |
|---|---|---|---|---|
| `Ink900` `#0F172A` | canvas `#F8FAFC` | 17.06 | 4.5 | pass |
| `Ink900` `#0F172A` | card `#FFFFFF` | 17.85 | 4.5 | pass |
| `Ink700` `#334155` | card `#FFFFFF` | 10.35 | 4.5 | pass |
| `Ink700` `#334155` | canvas `#F8FAFC` | 9.90 | 4.5 | pass |
| `Ink500` `#475569` | canvas `#F8FAFC` | 7.24 | 4.5 | pass |
| `Ink500` `#475569` | card `#FFFFFF` | 7.58 | 4.5 | pass |
| `Ink500` `#475569` | sunken `#F1F5F9` | 6.92 | 4.5 | pass |
| `Ink400` `#5F6F85` | card `#FFFFFF` | 5.12 | 4.5 | pass |
| `Ink400` `#5F6F85` | canvas `#F8FAFC` | 4.55 | 4.5 | pass |
| `Ink400` `#5F6F85` | sunken `#F1F5F9` | 4.68 | 4.5 | pass |
| `onPrimary` `#FFFFFF` | `primary` `#00796B` | 5.32 | 4.5 | pass |
| `onPrimaryContainer` `#0F172A` | `#E6F4EA` | 15.72 | 4.5 | pass |
| `onSecondary` `#FFFFFF` | `#334155` | 10.35 | 4.5 | pass |
| `onTertiary` `#0F172A` | amber `#F59E0B` | 8.31 | 4.5 | pass |
| `onTertiaryContainer` `#92400E` | `#FEF3C7` | 6.37 | 4.5 | pass |
| `onError` `#FFFFFF` | `error` `#B91C1C` | 6.47 | 4.5 | pass |
| `onErrorContainer` `#B91C1C` | `#FEE2E2` | 5.30 | 4.5 | pass |
| `lena` `#15803D` | card `#FFFFFF` | 5.02 | 4.5 | pass |
| `lena` `#15803D` | `#DCFCE7` | 4.57 | 4.5 | pass |
| `dena` `#B91C1C` | card `#FFFFFF` | 6.47 | 4.5 | pass |
| `dena` `#B91C1C` | `#FEE2E2` | 5.30 | 4.5 | pass |
| `overdue` `#B45309` | card `#FFFFFF` | 5.02 | 4.5 | pass |
| selected pill `#004D40` | mint `#E6F4EA` | 8.66 | 4.5 | pass |
| inactive nav `#64748B` | card `#FFFFFF` | 4.76 | 4.5 | pass |
| PIN digit `#0F172A` | tile `#F1F5F9` | 16.30 | 4.5 | pass |
| `outlineStrong` `#64748B` | card `#FFFFFF` | 4.76 | 3.0 | pass |
| `outlineStrong` `#64748B` | canvas `#F8FAFC` | 4.55 | 3.0 | pass |
| `outlineStrong` `#64748B` | sunken `#F1F5F9` | 4.34 | 3.0 | pass |
| `onHero` `#FFFFFF` | heroStart `#004D40` | 9.83 | 4.5 | pass |
| `onHero` `#FFFFFF` | heroEnd `#00796B` | 5.32 | 4.5 | pass |
| `onHeroMuted` `#D1FAE5` | heroEnd `#00796B` | 4.69 | 4.5 | pass |
| `onHeroMuted` `#D1FAE5` | heroStart `#004D40` | 8.67 | 4.5 | pass |
| `onHeroLena` `#86EFAC` | heroEnd `#00796B` | 3.79 | 3.0 | pass (8dp dot) |
| `onHeroDena` `#FECACA` | heroEnd `#00796B` | 3.68 | 3.0 | pass (8dp dot) |
| `outline` `#E2E8F0` | card `#FFFFFF` | 1.23 | — | decorative hairline, exempt |

### 3.2 Dark

| Foreground | Background | Ratio | Need | Result |
|---|---|---|---|---|
| `DTextPrimary` `#F8FAFC` | `DPaper` `#0B1220` | 17.89 | 4.5 | pass |
| `DTextPrimary` `#F8FAFC` | `DSurface` `#111C2B` | 16.39 | 4.5 | pass |
| `DTextPrimary` `#F8FAFC` | `DSurfaceHigh` `#1B2A3B` | 13.93 | 4.5 | pass |
| `DTextPrimary` `#F8FAFC` | `DSurfaceSunken` `#0F1A2A` | 16.71 | 4.5 | pass |
| `DTextSecondary` `#CBD5E1` | `DPaper` `#0B1220` | 12.61 | 4.5 | pass |
| `DTextSecondary` `#CBD5E1` | `DSurface` `#111C2B` | 11.55 | 4.5 | pass |
| `DTextSecondary` `#CBD5E1` | `DSurfaceSunken` `#0F1A2A` | 11.77 | 4.5 | pass |
| `onPrimary` `#042F2E` | `DPeacock` `#5EEAD4` | 9.78 | 4.5 | pass |
| `onPrimaryContainer` `#F8FAFC` | `#134E4A` | 9.06 | 4.5 | pass |
| `onSecondary` `#0B1220` | `#CBD5E1` | 12.61 | 4.5 | pass |
| `onSecondaryContainer` `#F8FAFC` | `#1B2A3B` | 13.93 | 4.5 | pass |
| `onTertiary` `#0F172A` | `#FBBF24` | 11.22 | 4.5 | pass |
| `onTertiaryContainer` `#FFD98A` | `#3A2A05` | 10.27 | 4.5 | pass |
| `onError` `#3A0A0A` | `#FCA5A5` | 9.01 | 4.5 | pass |
| `onErrorContainer` `#FEE2E2` | `#450A0A` | 8.51 | 4.5 | pass |
| `DLena` `#4ADE80` | `DSurface` `#111C2B` | 9.84 | 4.5 | pass |
| `DDena` `#FCA5A5` | `DSurface` `#111C2B` | 9.03 | 4.5 | pass |
| `DOnLenaSoft` `#BBF7D0` | `#052E16` | 12.30 | 4.5 | pass |
| `DOnDenaSoft` `#FEE2E2` | `#450A0A` | 8.51 | 4.5 | pass |
| `DOverdue` `#FBBF24` | `DSurface` `#111C2B` | 11.22 | 4.5 | pass |
| `DOutlineStrong` `#64748B` | `DSurface` `#111C2B` | 3.60 | 3.0 | pass |
| `DOutlineStrong` `#64748B` | `DPaper` `#0B1220` | 3.93 | 3.0 | pass |
| `onHero` `#FFFFFF` | hero gradient endpoints | 9.83 / 5.32 | 4.5 | pass |
| `onHeroMuted` `#D1FAE5` | heroEnd `#00796B` | 4.69 | 4.5 | pass |
| `onHeroLena` `#86EFAC` / `onHeroDena` `#FECACA` | heroEnd | 3.79 / 3.68 | 3.0 | pass |

Avatar pairs all clear 4.5:1 in both themes; the six light pairs are 15.72, 6.37, 14.48,
5.30, 5.02, 10.35 and the dark pairs 9.06, 8.31, 9.82, 8.51, 12.30, 16.71.

### 3.3 Contrast fixes applied to Stitch literals

| Stitch value | Shipped | Why |
|---|---|---|
| hero muted `#A7F3D0` | `#D1FAE5` | 4.15:1 on `#00796B` → 4.69:1 |
| 85% white hero label | solid `#D1FAE5` | 4.31:1 composited → 4.69:1 |
| to-pay dot `#F87171` | `#FECACA` | 1.92:1 → 3.68:1 on hero |
| receivable dot `#86EFAC` | kept | 3.79:1 on hero |
| placeholder `#94A3B8` | `#5F6F85` | 2.56:1 → 5.12:1 on white, 4.68:1 on sunken |
| white glyph on amber | `#0F172A` | 2.15:1 → 8.31:1 |
| outline `#94A3B8` | `#64748B` | 2.56:1 → 4.76:1 on white |

Colour is never the only signal: every money state also renders a word or arrow.

---

## 4. Type

Unchanged from the previous system: Manrope money styles (44, 36, 48, 18, 13sp; all `tnum`),
Mukta interface styles (26, 20, 17, 15, 14, 13, 12.5sp). Hindi gets +3sp line height when
explicitly selected. Amounts are never ellipsised, wrapped or truncated.

---

## 5. Spacing, radius, elevation

Stitch gutter 16dp, 8pt vertical rhythm with a 4pt sub-grid. Touch targets ≥ 48dp.
Inputs/search/primary buttons 48dp; PIN keys 56dp; bottom nav 64dp with a mint selected
pill. Cards 16dp, hero 16dp, sheets 16dp, buttons 14dp, inputs 12dp, chips pill.

Elevation: canvas level 0 `#F8FAFC`; cards/search/chips level 1 white with `#E2E8F0`
border and `0 2px 8px -2px rgba(15,23,42,.06)`; hero level 2 with the emerald gradient and
`0 8px 20px -4px rgba(0,77,64,.25)`; bottom navigation has a `#E2E8F0` top hairline.
Dark mode uses lighter surfaces plus a border instead of shadows.

---

## 6. Motion

Press scale 0.97 (spring), screen fade 260ms, count-up 400ms, text/undo fade 150ms.
The likhai write-in is removed; `InkRevealText` keeps its signature but only fades.
`rememberReduceMotion()` turns every spec into a snap. No looping animations.

---

## 7. Compatibility shims

`HisaabColors.credit/onCredit/creditContainer/onCreditContainer/debit/onDebit/
debitContainer/onDebitContainer`, `AmountStyles`/`AmountStyleSet`, `HisaabTypography`,
`LocalSpacing`, `Spacing.sm/md/lg/xxxl/screenHorizontal/cardEdge`, `HisaabCardShape`,
`Modifier.ruledPaper(...)` and `InkRevealText(...)` all keep their old signatures so the
118 tests and existing feature code compile. Nothing new may depend on them.

---

## 8. File map

```
core/ui/theme/
├── Color.kt       Stitch palette, HisaabColors, LocalHisaabColors, avatar tones
├── Type.kt        Mukta + Manrope, HisaabTextStyles, hisaabTypography(hindi)
├── Shape.kt       Stitch radius ladder + named shapes
├── Spacing.kt     Spacing data class + control heights
├── Motion.kt      HisaabMotion, rememberReduceMotion, pressScale
├── MoneyTone.kt   DECISION D1 lives here
└── Theme.kt       LightScheme/DarkScheme, HisaabTheme, Hisaab.colors

core/ui/component/
├── HisaabMark.kt  vector brand mark for splash/empty states
├── RuledPaper.kt  retired texture, no-op
└── animatedPaise.kt  InkRevealText = 150ms fade only
```
