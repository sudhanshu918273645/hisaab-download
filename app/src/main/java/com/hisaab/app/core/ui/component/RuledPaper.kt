package com.hisaab.app.core.ui.component

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Retired bahi-khata texture — now a deliberate no-op.
 *
 * The Stitch UI has no ruled paper and no red margin (docs/STITCH_UI_DECISION.md §4).
 * The signature stays so existing call sites keep compiling; nothing is drawn.
 */
fun Modifier.ruledPaper(
    lineColor: Color,
    marginColor: Color? = null,
    lineSpacing: Dp = 28.dp,
    marginX: Dp = 44.dp,
): Modifier = this
