package com.hisaab.app.core.ui.preview

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.component.BalanceChip
import com.hisaab.app.core.ui.component.BalanceHeroCard
import com.hisaab.app.core.ui.component.EntryBubble
import com.hisaab.app.core.ui.component.EntryRow
import com.hisaab.app.core.ui.component.EntryUi
import com.hisaab.app.core.ui.component.GaveGotBar
import com.hisaab.app.core.ui.component.PartyRow
import com.hisaab.app.core.ui.component.FitAmountText
import com.hisaab.app.core.ui.component.HisaabScaffold
import com.hisaab.app.core.ui.component.NumpadContent
import com.hisaab.app.core.ui.component.PrimaryButton
import com.hisaab.app.core.ui.theme.ButtonShape
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.ChipShape
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.HeroShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import com.hisaab.app.core.ui.theme.LocalHisaabText
import com.hisaab.app.core.ui.theme.MoneyTone
import com.hisaab.app.core.ui.theme.SheetRadius
import com.hisaab.app.core.ui.theme.color
import com.hisaab.app.core.util.MoneyFormat
import com.hisaab.app.domain.model.EntryType
import com.hisaab.app.domain.model.PartySummary
import com.hisaab.app.domain.model.PartyType

/**
 * Internal design-token sheet. Not product UI: it exists so the palette, the type scale and
 * the radius ladder can be eyeballed on a real device in every theme.
 *
 * Labels are developer-facing literals on purpose — this screen never ships and is deleted
 * once the home and ledger screens land.
 */
@Composable
fun DesignSystemScreen(modifier: Modifier = Modifier) {
    val c = Hisaab.colors
    val spacing = LocalHisaabSpacing.current
    val text = LocalHisaabText.current
    val scheme = MaterialTheme.colorScheme

    HisaabScaffold(modifier = modifier) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = spacing.screenH)
                .padding(top = spacing.xl, bottom = spacing.x6),
            verticalArrangement = Arrangement.spacedBy(spacing.m),
        ) {
            Text(
                text = "Hisaab",
                style = MaterialTheme.typography.titleLarge,
                color = scheme.onBackground,
            )
            Text(
                text = "Design tokens · light and dark",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )

            // region Money — three amounts, three tones, each with a word
            SectionLabel("Money")
            AmountSample(
                word = "Lena hai  \u2193",
                amount = 12_500_000L,
                style = text.heroAmount,
                tone = MoneyTone.Lena,
            )
            AmountSample(
                word = "Dena hai  \u2191",
                amount = -450_000L,
                style = text.displayAmount,
                tone = MoneyTone.Dena,
            )
            AmountSample(
                word = "Hisaab saaf",
                amount = 0L,
                style = text.numpadAmount,
                tone = MoneyTone.Settled,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.l)) {
                Column {
                    Text(
                        text = "amountRow",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.xs),
                    ) {
                        Text(
                            text = "Lena hai  \u2199",
                            style = MaterialTheme.typography.labelLarge,
                            color = c.lena,
                        )
                        Text(
                            text = MoneyFormat.rupees(12_500_000L),
                            style = text.amountRow,
                            color = c.lena,
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                }
                Column {
                    Text(
                        text = "amountSmall",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                    Text(
                        text = "Baaki ${MoneyFormat.format(1_800_00L)}",
                        style = text.amountSmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }
            // endregion

            // region Palette
            SectionLabel("Palette")
            Swatch("lena", c.lena)
            Swatch("lenaSoft · onLenaSoft", c.lenaSoft, on = c.onLenaSoft)
            Swatch("dena", c.dena)
            Swatch("denaSoft · onDenaSoft", c.denaSoft, on = c.onDenaSoft)
            Swatch("marigold", c.marigold)
            Swatch("marigoldSoft", c.marigoldSoft)
            Swatch("overdue", c.overdue)
            Swatch("surfaceSunken", c.surfaceSunken)
            Swatch("outlineStrong", c.outlineStrong)
            Swatch("marginRed", c.marginRed)
            Swatch("primary · onPrimary", scheme.primary, on = scheme.onPrimary)
            Swatch("primaryContainer · onPrimaryContainer", scheme.primaryContainer, on = scheme.onPrimaryContainer)
            Swatch("surface · onSurface", scheme.surface, on = scheme.onSurface)
            Swatch("surfaceVariant · onSurfaceVariant", scheme.surfaceVariant, on = scheme.onSurfaceVariant)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(HeroShape)
                    .background(Brush.linearGradient(listOf(c.heroStart, c.heroEnd)))
                    .padding(spacing.l),
                contentAlignment = Alignment.CenterStart,
            ) {
                Column {
                    Text(
                        text = "heroStart \u2192 heroEnd",
                        style = MaterialTheme.typography.labelLarge,
                        color = c.onHeroMuted,
                    )
                    FitAmountText(
                        text = MoneyFormat.rupees(12_500_000L),
                        style = text.heroAmount,
                        color = c.onHero,
                        modifier = Modifier.fillMaxWidth(),
                        contentDescription = MoneyFormat.spoken(12_500_000L),
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(spacing.s),
                    ) {
                        ToneDot(c.onHeroLena)
                        ToneDot(c.onHeroDena)
                        Text(
                            text = "onHeroLena · onHeroDena",
                            style = MaterialTheme.typography.bodySmall,
                            color = c.onHeroMuted,
                        )
                    }
                }
            }
            // endregion

            // region Type scale
            SectionLabel("Type scale")
            TypeSample("heroAmount · Manrope ExtraBold 44/52", text.heroAmount, "₹12,45,000")
            TypeSample("displayAmount · Manrope Bold 36/44", text.displayAmount, "₹1,25,000")
            TypeSample("numpadAmount · Manrope Bold 48/56", text.numpadAmount, "₹4,500")
            TypeSample("amountRow · Manrope SemiBold 18/24", text.amountRow, "₹1,250.50")
            TypeSample("amountSmall · Manrope SemiBold 13/18", text.amountSmall, "Baaki ₹1,800")
            TypeSample(
                "titleLarge · Mukta SemiBold 26/34",
                MaterialTheme.typography.titleLarge,
                "Naya grahak",
            )
            TypeSample(
                "titleMedium · Mukta SemiBold 20/28",
                MaterialTheme.typography.titleMedium,
                "Aakhri entry",
            )
            TypeSample(
                "bodyLarge · Mukta Regular 17/26",
                MaterialTheme.typography.bodyLarge,
                "Sharma Kirana Store",
            )
            TypeSample(
                "bodyMedium · Mukta Regular 15/22",
                MaterialTheme.typography.bodyMedium,
                "Teen din se baaki hai",
            )
            TypeSample(
                "labelLarge · Mukta Medium 14/20",
                MaterialTheme.typography.labelLarge,
                "Paisa mila",
            )
            TypeSample(
                "bodySmall · Mukta Regular 12.5/18",
                MaterialTheme.typography.bodySmall,
                "12 Nov, 6:10 PM",
            )
            // endregion

            // region Radius ladder
            SectionLabel("Radius")
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                RadiusChip("pill", ChipShape)
                RadiusChip("12", FieldShape)
                RadiusChip("14", ButtonShape)
                RadiusChip("16", CardShape)
                RadiusChip("16", HeroShape)
            }
            Text(
                text = "chip pill · field 12 · button 14 · card 16 · sheet ${SheetRadius.value.toInt()} · hero 16",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
            // endregion

            // region Slice 3 specimens — fake data, developer-facing labels (never ships)
            SectionLabel("Hero · rows · bubbles")
            BalanceHeroCard(
                receivablePaise = 12_500_000L,
                payablePaise = 450_000L,
            )
            PartyRow(
                party = PartySummary(
                    partyId = "sample-1",
                    name = "Sharma Kirana Store",
                    phone = null,
                    type = PartyType.CUSTOMER,
                    netPaise = 12_500_00L,
                    updatedAt = System.currentTimeMillis() - 3L * 24L * 60L * 60L * 1000L,
                ),
                onClick = {},
            )
            PartyRow(
                party = PartySummary(
                    partyId = "sample-2",
                    name = "राम किशन",
                    phone = null,
                    type = PartyType.CUSTOMER,
                    netPaise = -450_00L,
                    updatedAt = System.currentTimeMillis(),
                ),
                onClick = {},
            )
            EntryBubble(
                entry = EntryUi(
                    id = "sample-got",
                    type = EntryType.GOT,
                    amountPaise = 500_00L,
                    note = "Cash",
                    timeLabel = "10:42 AM",
                    runningPaise = 1_800_00L,
                ),
                playWriteIn = false,
                onClick = {},
            )
            EntryBubble(
                entry = EntryUi(
                    id = "sample-gave",
                    type = EntryType.GAVE,
                    amountPaise = 1_250_50L,
                    note = "Atta aur cheeni",
                    timeLabel = "Kal, 6:10 PM",
                    runningPaise = 1_250_50L,
                ),
                playWriteIn = false,
                onClick = {},
            )
            GaveGotBar(isSupplier = false, onGot = {}, onGave = {})
            // endregion

            // region Slice 4 specimen — same content the modal sheet hosts, fake labels only
            SectionLabel("Numpad · amount entry")
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(620.dp)
                    .clip(CardShape)
                    .background(scheme.surface)
                    .border(1.dp, scheme.outlineVariant, CardShape),
            ) {
                NumpadContent(
                    partyName = "Sharma Kirana Store",
                    partyType = PartyType.CUSTOMER,
                    onDismiss = {},
                    onSave = { _, _, _ -> },
                    quickAmounts = listOf(500_00L, 200_00L, 1_000_00L),
                    initialKind = EntryType.GOT,
                    notePlaceholder = "Note likho (zaroori nahi)",
                    todayLabel = "Aaj",
                    yesterdayLabel = "Kal",
                    cameraLabel = "Bill photo",
                    showDragHandle = false,
                )
            }
            // endregion

            // region Components still on the old API (deleted in Slice 2)
            SectionLabel("Compatibility")
            Row(horizontalArrangement = Arrangement.spacedBy(spacing.s)) {
                BalanceChip(paise = 12_500_000L)
                BalanceChip(paise = -450_000L)
                BalanceChip(paise = 0L)
            }
            EntryRow(
                note = "Atta aur cheeni",
                timeLabel = "10:42 AM",
                amountPaise = 50_000L,
                runningBalancePaise = 1_250_000L,
                isGave = true,
            )
            EntryRow(
                note = "Cash",
                timeLabel = "Kal, 6:10 PM",
                amountPaise = 20_000L,
                runningBalancePaise = 1_200_000L,
                isGave = false,
            )
            PrimaryButton(text = "Sahi hai, save karo", onClick = {})
            // endregion
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = LocalHisaabSpacing.current.m),
    )
}

@Composable
private fun AmountSample(
    word: String,
    amount: Long,
    style: TextStyle,
    tone: MoneyTone,
) {
    Column {
        Text(
            text = word,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = MoneyFormat.format(amount),
            style = style,
            color = tone.color(),
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun Swatch(label: String, color: Color, on: Color? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(LocalHisaabSpacing.current.s),
    ) {
        Box(
            modifier = Modifier
                .heightIn(min = 40.dp)
                .clip(ChipShape)
                .background(color)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, ChipShape)
                .padding(LocalHisaabSpacing.current.s),
            contentAlignment = Alignment.CenterStart,
        ) {
            if (on != null) {
                Text(text = "Aa", style = MaterialTheme.typography.labelLarge, color = on)
            }
        }
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = color.hexLabel(),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun ToneDot(color: Color) {
    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(RoundedCornerShape(percent = 50))
            .background(color),
    )
}

@Composable
private fun TypeSample(label: String, style: TextStyle, sample: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = sample,
            style = style,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
        )
    }
}

@Composable
private fun RadiusChip(label: String, shape: androidx.compose.ui.graphics.Shape) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .heightIn(min = 48.dp)
                .widthIn(min = 56.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {}
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = LocalHisaabSpacing.current.xs),
        )
    }
}

/** `#RRGGBB`, with the alpha appended when the token is translucent. */
private fun Color.hexLabel(): String {
    val argb = toArgb()
    val hex = "#%06X".format(argb and 0xFFFFFF)
    val alpha = (argb ushr 24) and 0xFF
    return if (alpha == 0xFF) hex else "$hex · ${(alpha * 100 / 255)}%"
}

@PreviewHisaab
@Composable
private fun DesignSystemPreview() = HisaabPreviewSurface { DesignSystemScreen() }
