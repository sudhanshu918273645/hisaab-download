package com.hisaab.app.core.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hisaab.app.R
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.LocalAvatarTones
import com.hisaab.app.core.ui.theme.pressScale

/** The three avatar sizes: dense rows, standard rows, party form. */
enum class AvatarSize(val size: Dp) {
    Dense(36.dp),
    Default(44.dp),
    Form(72.dp),
}

/**
 * Circle with the party's initials.
 *
 * The tone is picked deterministically from the name, so the same party is always the same
 * colour — a shopkeeper recognises rows by colour before reading them. Six soft pairs are
 * supplied by `LocalAvatarTones` (none of them a lena/dena money hue).
 */
@Composable
fun PartyAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = AvatarSize.Default.size,
    onClick: (() -> Unit)? = null,
) {
    val tones = LocalAvatarTones.current
    val initials = remember(name) { initialsOf(name) }
    val tone = remember(name, tones) {
        val index = ((name.hashCode() % tones.size) + tones.size) % tones.size
        tones[index]
    }
    val description = stringResource(R.string.cd_avatar, name)
    val interaction = remember { MutableInteractionSource() }

    val clickable = if (onClick != null) {
        Modifier
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .pressScale(interaction)
    } else Modifier

    Box(
        modifier = modifier
            .size(size)
            .then(clickable)
            .clip(CircleShape)
            .background(tone.first)
            .clearAndSetSemantics {
                contentDescription = description
                if (onClick != null) role = Role.Button
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initials,
            color = tone.second,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = (size.value * 0.36f).sp,
                fontWeight = FontWeight.SemiBold,
            ),
        )
    }
}

/** Convenience overload for the form and dense-list call sites. */
@Composable
fun PartyAvatar(
    name: String,
    style: AvatarSize,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) = PartyAvatar(name = name, modifier = modifier, size = style.size, onClick = onClick)

/**
 * "Sharma Kirana Store" -> "SK"; "राम किशन" -> "राक"; empty -> "?".
 *
 * Uses [firstGrapheme] rather than `take(1)` so a Devanagari cluster is never cut in half —
 * `take(1)` on "क्या" would leave a dangling virama that renders as a broken glyph.
 */
internal fun initialsOf(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "?"
        words.size == 1 -> firstGrapheme(words[0])
        else -> firstGrapheme(words[0]) + firstGrapheme(words[1])
    }.uppercase()
}

/**
 * First visible character of [text], including any combining marks that belong to it.
 *
 * Devanagari vowel signs (U+093E-U+094C), virama (U+094D), nukta (U+093C), the candrabindu
 * and anusvara (U+0900-U+0903) and Vedic accents (U+0951-U+0957) all modify the preceding
 * letter, so they must travel with it.
 */
internal fun firstGrapheme(text: String): String {
    if (text.isEmpty()) return ""
    val builder = StringBuilder().append(text[0])
    var i = 1
    var viramaSeen = false

    while (i < text.length) {
        val c = text[i]
        val code = c.code
        val isCombining = code in 0x0900..0x0903 ||
            code in 0x093A..0x094F ||
            code in 0x0951..0x0957 ||
            code in 0x0962..0x0963 ||
            code == 0x200D || // zero-width joiner
            code == 0x200C // zero-width non-joiner

        when {
            isCombining -> {
                builder.append(c)
                if (code == 0x094D) viramaSeen = true // U+094D virama
            }

            // A virama binds the next consonant into the same cluster: "क्ष" must stay "क्ष",
            // not become a dead "क्".
            viramaSeen -> {
                builder.append(c)
                viramaSeen = false
            }

            else -> break
        }
        i++
    }
    return builder.toString()
}

@PreviewHisaab
@Composable
private fun PartyAvatarPreview() = HisaabPreviewSurface {
    androidx.compose.foundation.layout.Row(
        horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        PartyAvatar(name = "Sharma Kirana Store")
        PartyAvatar(name = "राम किशन", style = AvatarSize.Dense)
        PartyAvatar(name = "Patel General", style = AvatarSize.Form)
    }
}
