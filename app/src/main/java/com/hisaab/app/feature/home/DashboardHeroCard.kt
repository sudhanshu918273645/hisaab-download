package com.hisaab.app.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.hisaab.app.R
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.animatedPaise
import com.hisaab.app.core.ui.component.currentLocale
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.util.MoneyFormat

/**
 * Home's single money card. It replaces the old tall hero plus the separate receivables
 * banner: one narrower emerald surface, the 36sp display amount (never wrapped, Indian
 * grouping from [MoneyFormat]) and the two future actions centred beneath it.
 *
 * The mini actions stay disabled — they are honest placeholders, not false collect/share
 * flows. The live primary action on this screen is the + button in the thumb zone.
 */
@Composable
internal fun DashboardHeroCard(
    receivablePaise: Long,
    payablePaise: Long,
    modifier: Modifier = Modifier,
) {
    val spacing = LocalHisaabSpacing.current
    val c = Hisaab.colors
    val shown = animatedPaise(receivablePaise)
    val receiveLabel = stringResource(R.string.hero_receive_label)
    val payLabel = stringResource(R.string.hero_pay_label)
    val collectLabel = stringResource(R.string.collect_now)
    val shareLabel = stringResource(R.string.share_hisaab)
    val collectDescription = stringResource(R.string.cd_collect_soon)
    val shareDescription = stringResource(R.string.cd_share_soon)
    val description = buildString {
        append(receiveLabel).append(", ").append(MoneyFormat.spoken(shown, currentLocale()))
        if (payablePaise != 0L) {
            append(". ").append(payLabel).append(", ")
            append(MoneyFormat.spoken(payablePaise, currentLocale()))
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = spacing.touch * 9)
            .clip(HeroShape)
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)))
            .padding(spacing.l)
            .semantics(mergeDescendants = true) { contentDescription = description },
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = receiveLabel,
                style = MaterialTheme.typography.labelLarge,
                color = c.onHeroMuted,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth(),
            )
            FitAmountText(
                text = MoneyFormat.rupees(shown),
                style = LocalHisaabText.current.displayAmount,
                color = c.onHero,
                modifier = Modifier.fillMaxWidth(),
            )
            if (payablePaise != 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                ) {
                    Text(
                        text = payLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = c.onHeroMuted,
                        maxLines = 1,
                    )
                    FitAmountText(
                        text = MoneyFormat.rupees(payablePaise),
                        style = LocalHisaabText.current.amountSmall,
                        color = c.onHero,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = spacing.m),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HeroAction(text = collectLabel, description = collectDescription)
                Spacer(Modifier.width(spacing.s))
                HeroAction(text = shareLabel, description = shareDescription)
            }
        }
    }
}

@Composable
private fun HeroAction(text: String, description: String) {
    val spacing = LocalHisaabSpacing.current
    val c = Hisaab.colors
    Surface(
        onClick = {},
        enabled = false,
        shape = ChipShape,
        color = c.onHero.copy(alpha = 0.16f),
        contentColor = c.onHero,
        modifier = Modifier
            .heightIn(min = spacing.touch)
            .semantics { contentDescription = description },
    ) {
        // Surface places children top-start by default; centre the label in its own capsule.
        Box(
            modifier = Modifier.heightIn(min = spacing.touch),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = spacing.m),
            )
        }
    }
}

@PreviewHisaab
@Composable
private fun DashboardHeroCardPreview() = HisaabPreviewSurface {
    DashboardHeroCard(receivablePaise = 12_500_000L, payablePaise = 450_000L)
}
