package com.hisaab.app.core.ui.component

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.DarkHisaabColors
import com.hisaab.app.core.ui.theme.FullShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.pressScale
import com.hisaab.app.core.util.MoneyFormat

/**
 * Home balance card and ledger header (docs §9.5).
 *
 * One deep-emerald surface: the Stitch #004D40 -> #00796B gradient, 16dp corners and a
 * soft teal shadow. A hairline divider separates the two sub-metrics; tone dots and words
 * carry meaning, never colour alone. The card is not a button on home — pass [onClick]
 * only for the ledger header.
 */
@Composable
fun BalanceHeroCard(
    receivablePaise: Long,
    payablePaise: Long,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val c = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val shown = animatedPaise(receivablePaise)
    val net = receivablePaise - payablePaise
    val isDark = c == DarkHisaabColors

    val receiveLabel = stringResource(R.string.hero_receive_label)
    val payLabel = stringResource(R.string.hero_pay_label)
    val netLabel = stringResource(R.string.hero_net_label)
    val description = buildString {
        append(receiveLabel).append(", ")
        append(MoneyFormat.spoken(receivablePaise, currentLocale()))
        append(". ").append(payLabel).append(", ")
        append(MoneyFormat.spoken(payablePaise, currentLocale()))
        append(". ").append(netLabel).append(", ")
        append(MoneyFormat.spoken(net, currentLocale()))
    }

    val interaction = remember { MutableInteractionSource() }
    val edge = if (isDark) {
        Modifier.border(1.dp, scheme.outline.copy(alpha = 0.6f), HeroShape)
    } else {
        Modifier.shadow(
            elevation = 12.dp,
            shape = HeroShape,
            ambientColor = Color(0xFF004D40).copy(alpha = 0.12f),
            spotColor = Color(0xFF004D40).copy(alpha = 0.25f),
        )
    }
    val tap = if (onClick != null) {
        Modifier
            .clickable(
                interactionSource = interaction,
                indication = LocalIndication.current,
                onClick = onClick,
            )
            .pressScale(interaction)
    } else Modifier

    CompositionLocalProvider(LocalContentColor provides c.onHero) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 168.dp)
            .then(edge)
            .clip(HeroShape)
            .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)))
            .padding(spacing.xl)
            .then(tap)
            .semantics(mergeDescendants = true) {
                contentDescription = description
                if (onClick != null) role = Role.Button
            },
    ) {
        Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing.xs)) {
            Text(
                text = receiveLabel,
                color = c.onHeroMuted,
                style = MaterialTheme.typography.labelLarge,
            )
            FitAmountText(
                text = MoneyFormat.rupees(shown),
                style = LocalHisaabText.current.heroAmount,
                color = c.onHero,
                modifier = Modifier.fillMaxWidth(),
                contentDescription = MoneyFormat.spoken(shown, currentLocale()),
            )
            Spacer(Modifier.height(spacing.s))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(spacing.l),
            ) {
                HeroStat(payLabel, payablePaise, c.onHeroDena)
                Box(
                    Modifier
                        .width(1.dp)
                        .height(28.dp)
                        .background(c.onHero.copy(alpha = 0.2f)),
                )
                HeroStat(netLabel, net, if (net >= 0L) c.onHeroLena else c.onHeroDena)
            }
        }
    }
    }
}

/** Tone is carried by a dot + word; the amount itself always stays in the hero ink. */
@Composable
private fun HeroStat(label: String, paise: Long, dot: Color) {
    val c = Hisaab.colors
    Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(2.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .width(8.dp)
                    .height(8.dp)
                    .clip(FullShape)
                    .background(dot),
            )
            Spacer(Modifier.width(4.dp))
            Text(
                text = label,
                color = c.onHeroMuted,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
            )
        }
        FitAmountText(
            text = MoneyFormat.rupees(paise, withSign = paise > 0L),
            style = LocalHisaabText.current.amountSmall,
            color = c.onHero,
        )
    }
}

@PreviewHisaab
@Composable
private fun BalanceHeroCardPreview() = HisaabPreviewSurface {
    BalanceHeroCard(receivablePaise = 12_500_000L, payablePaise = 450_000L)
}
