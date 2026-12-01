package com.hisaab.app.feature.parties

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource

/**
 * Temporary bridge for the handful of strings this slice needs that the copywriter owns.
 *
 * Production reads the real resource as soon as it exists (`getIdentifier` finds it at
 * runtime), so no string is hard-coded once `strings.xml` / `values-hi/strings.xml` are
 * updated. Until then the short literal below keeps the build green and previews legible.
 * Keys and translations are reported to the copywriter at hand-off.
 */
@Composable
internal fun partyString(name: String, fallback: String, vararg formatArgs: Any): String {
    val context = LocalContext.current
    val id = remember(name) {
        context.resources.getIdentifier(name, "string", context.packageName)
    }
    return if (id == 0) fallback else stringResource(id = id, *formatArgs)
}
