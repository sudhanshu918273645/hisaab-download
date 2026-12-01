package com.hisaab.app.core.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/*
 * Radius ladder — Stitch shapes (Stitch DESIGN.md §Shapes).
 *
 * Cards and the hero: 16dp. Buttons and PIN keys: 14dp. Inputs: 12dp.
 * Chips and pills: full. Old names are kept; only the values changed.
 */

val CardRadius = 16.dp
val ButtonRadius = 14.dp
val FieldRadius = 12.dp
val PinKeyRadius = 14.dp
val ChipRadius = 999.dp
val SheetRadius = 16.dp
val HeroRadius = 16.dp

val CardShape = RoundedCornerShape(CardRadius)
val ButtonShape = RoundedCornerShape(ButtonRadius)
val FieldShape = RoundedCornerShape(FieldRadius)
val PinKeyShape = RoundedCornerShape(PinKeyRadius)
val ChipShape = RoundedCornerShape(percent = 50)
val SheetShape = RoundedCornerShape(
    topStart = SheetRadius,
    topEnd = SheetRadius,
    bottomStart = 0.dp,
    bottomEnd = 0.dp,
)
val HeroShape = RoundedCornerShape(HeroRadius)

/** Circles for avatars, FABs and the numpad confirm key. */
val FullShape = RoundedCornerShape(percent = 50)

/** Material shape slots mapped onto the Stitch ladder. */
val HisaabShapes = Shapes(
    extraSmall = ChipShape,
    small = FieldShape,
    medium = ButtonShape,
    large = CardShape,
    extraLarge = HeroShape,
)

/** Card shape alias kept for the pre-redesign components. */
val HisaabCardShape = CardShape
