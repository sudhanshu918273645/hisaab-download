package com.hisaab.app.core.ui.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalHisaabText

/**
 * An amount that never ellipsises or wraps.
 *
 * Compose 1.7 (BOM 2024.12.01) has no `TextAutoSize`/`autoSize`, so this is a
 * [SubcomposeLayout]: it measures the number with `rememberTextMeasurer`, steps the font
 * size down by 2sp until it fits, then composes the Text at that size. The slot key is the
 * chosen size, so nothing recomposes while the surrounding list scrolls.
 *
 * @param minSize smallest font size allowed; an amount stays readable even at 20sp
 * @param stepSize how much to shrink per attempt (2sp by default)
 */
@Composable
fun FitAmountText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    minSize: TextUnit = 20.sp,
    stepSize: TextUnit = 2.sp,
    horizontalAlignment: Alignment.Horizontal = Alignment.Start,
    verticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    contentDescription: String? = null,
) {
    val measurer = rememberTextMeasurer()
    val semantics = if (contentDescription == null) Modifier else Modifier.semantics {
        this.contentDescription = contentDescription
    }

    SubcomposeLayout(modifier = modifier.then(semantics)) { constraints ->
        val baseSize = if (style.fontSize != TextUnit.Unspecified) style.fontSize else 18.sp

        fun styleAt(size: TextUnit): TextStyle {
            val scale = size.value / baseSize.value
            val lineHeight = if (style.lineHeight != TextUnit.Unspecified) {
                style.lineHeight * scale
            } else {
                style.lineHeight
            }
            return style.copy(fontSize = size, lineHeight = lineHeight)
        }

        fun measureAt(size: TextUnit): TextLayoutResult = measurer.measure(
            text = text,
            style = styleAt(size),
            softWrap = false,
            maxLines = 1,
            overflow = TextOverflow.Clip,
        )

        var candidate = baseSize
        var result = measureAt(candidate)
        while (
            result.size.width > constraints.maxWidth &&
            candidate.value - stepSize.value >= minSize.value
        ) {
            candidate = (candidate.value - stepSize.value).sp
            result = measureAt(candidate)
        }

        val placeable = subcompose(candidate.value) {
            Text(
                text = text,
                style = styleAt(candidate),
                color = color,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Clip,
            )
        }.first().measure(constraints)

        val width = placeable.width.coerceIn(constraints.minWidth, constraints.maxWidth)
        val height = placeable.height.coerceIn(constraints.minHeight, constraints.maxHeight)
        val x = when (horizontalAlignment) {
            Alignment.Start -> 0
            Alignment.End -> width - placeable.width
            else -> (width - placeable.width) / 2
        }
        val y = when (verticalAlignment) {
            Alignment.Top -> 0
            Alignment.Bottom -> height - placeable.height
            else -> (height - placeable.height) / 2
        }

        layout(width, height) {
            placeable.place(x, y)
        }
    }
}

@PreviewHisaab
@Composable
private fun FitAmountTextPreview() = HisaabPreviewSurface {
    androidx.compose.foundation.layout.Column {
        FitAmountText(
            text = "₹12,45,000",
            style = LocalHisaabText.current.heroAmount,
            color = com.hisaab.app.core.ui.theme.Hisaab.colors.lena,
            contentDescription = "12 lakh 45 hazaar rupaye",
        )
        FitAmountText(
            text = "₹1,250.50",
            style = LocalHisaabText.current.amountRow,
            color = com.hisaab.app.core.ui.theme.Hisaab.colors.dena,
        )
    }
}
