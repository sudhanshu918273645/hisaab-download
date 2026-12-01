package com.hisaab.app.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.color
import com.hisaab.app.core.util.MoneyFormat
import java.util.Locale

/** Locale from the app configuration, with the device default as a safe fallback. */
@Composable
internal fun currentLocale(): Locale {
    val locales = LocalConfiguration.current.locales
    return if (locales.size() > 0) locales[0] else Locale.getDefault()
}

/**
 * The only way a money value reaches the screen.
 *
 * The amount is rendered through [FitAmountText], so it never ellipsises, and carries one
 * merged semantics node with the spoken value in the current language. Colour comes from
 * [MoneyTone]; a word or arrow always carries the same meaning for colour-blind users.
 *
 * @param paise amount in paise; see [MoneyFormat]
 * @param tone lena / dena / settled
 * @param showSign prefix an explicit `+` for a positive amount; negatives always show `−`
 */
@Composable
fun AmountText(
    paise: Long,
    tone: MoneyTone,
    style: TextStyle = LocalHisaabText.current.amountRow,
    showSign: Boolean = false,
    modifier: Modifier = Modifier,
    color: Color? = null,
) {
    val spoken = MoneyFormat.spoken(paise, currentLocale())
    FitAmountText(
        text = MoneyFormat.rupees(paise, withSign = showSign),
        style = style,
        color = color ?: tone.color(),
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = spoken
        },
    )
}

/**
 * Compatibility overload used by the pre-redesign rows and lock/onboarding screens.
 *
 * It keeps the old named arguments (`signed`, `showSymbol`, `color`) and derives the same
 * tone from the sign, so no call site has to change while screens migrate.
 */
@Composable
fun AmountText(
    paise: Long,
    modifier: Modifier = Modifier,
    signed: Boolean = false,
    style: TextStyle = LocalHisaabText.current.amountRow,
    color: Color? = null,
    showSymbol: Boolean = true,
) {
    val tone = when {
        paise > 0L -> MoneyTone.Lena
        paise < 0L -> MoneyTone.Dena
        else -> MoneyTone.Settled
    }
    val text = when {
        signed -> MoneyFormat.signed(paise)
        showSymbol -> MoneyFormat.rupees(paise)
        else -> MoneyFormat.format(paise, withSymbol = false)
    }
    val spoken = MoneyFormat.spoken(paise, currentLocale())
    FitAmountText(
        text = text,
        style = style,
        color = color ?: tone.color(),
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = spoken
        },
    )
}

@PreviewHisaab
@Composable
private fun AmountTextPreview() = HisaabPreviewSurface {
    androidx.compose.foundation.layout.Column {
        AmountText(paise = 125_000_00L, tone = MoneyTone.Lena, showSign = true)
        AmountText(paise = -45_000_00L, tone = MoneyTone.Dena)
        AmountText(paise = 0L, tone = MoneyTone.Settled)
        AmountText(paise = 1_250_50L, signed = true, style = LocalHisaabText.current.amountRow)
    }
}
