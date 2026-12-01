package com.hisaab.app.core.ui.component

import androidx.compose.runtime.Composable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.hisaab.app.R

/**
 * The owner's approved Hisaab brand mark (shield + ₹ + spark) shipped as a PNG.
 *
 * The same artwork is the launcher icon and the in-app mark on splash, lock and empty
 * states, so the identity reads as one logo everywhere. Vector-free by design: the source
 * artwork uses gradients and a soft shadow that cannot be faithfully drawn with paths.
 *
 * @param size rendered box size; the artwork is square and scales to fit.
 * @param contentDescription spoken label; pass null for a purely decorative mark.
 */
@Composable
fun HisaabMark(
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    contentDescription: String? = null,
) {
    val semantics = if (contentDescription == null) {
        Modifier.clearAndSetSemantics {}
    } else {
        Modifier.clearAndSetSemantics { this.contentDescription = contentDescription }
    }
    Image(
        painter = painterResource(R.drawable.brand_logo),
        contentDescription = null,
        modifier = modifier.then(semantics).size(size),
    )
}
