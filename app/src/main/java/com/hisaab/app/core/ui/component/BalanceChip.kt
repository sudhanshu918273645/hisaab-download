package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.theme.AmountStyles
import com.hisaab.app.core.ui.theme.LocalHisaabColors
import com.hisaab.app.core.util.MoneyFormat

/**
 * A pill carrying the balance *word* plus the amount, e.g. `Lena ₹1,25,000`.
 *
 * The word is always present so the meaning survives without colour perception.
 */
@Composable
fun BalanceChip(
    paise: Long,
    modifier: Modifier = Modifier,
) {
    val palette = LocalHisaabColors.current
    val surfaceVariant = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceVariant = MaterialTheme.colorScheme.onSurfaceVariant

    val background: androidx.compose.ui.graphics.Color
    val foreground: androidx.compose.ui.graphics.Color
    val label: String

    when {
        paise > 0L -> {
            background = palette.creditContainer
            foreground = palette.onCreditContainer
            label = stringResource(R.string.balance_receive_short)
        }

        paise < 0L -> {
            background = palette.debitContainer
            foreground = palette.onDebitContainer
            label = stringResource(R.string.balance_pay_short)
        }

        else -> {
            background = surfaceVariant
            foreground = onSurfaceVariant
            label = stringResource(R.string.balance_settled)
        }
    }

    val description = when {
        paise > 0L -> stringResource(R.string.cd_amount_receive, MoneyFormat.format(paise))
        paise < 0L -> stringResource(R.string.cd_amount_pay, MoneyFormat.format(-paise))
        else -> stringResource(R.string.cd_amount_settled, MoneyFormat.format(0))
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(background)
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .clearAndSetSemantics { contentDescription = description },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = label,
            style = AmountStyles.small,
            color = foreground,
        )
        if (paise != 0L) {
            Text(
                text = MoneyFormat.format(if (paise < 0L) -paise else paise),
                style = AmountStyles.small,
                color = foreground,
            )
        }
    }
}
