package com.hisaab.app.core.ui.component

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.hisaab.app.core.ui.preview.HisaabPreviewSurface
import com.hisaab.app.core.ui.preview.PreviewHisaab
import com.hisaab.app.core.ui.theme.FieldShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing

/**
 * Filled Hisaab field: the label sits **above** the field so Devanagari matras never
 * collide with the border, the container is `surfaceSunken`, focus is a 2dp peacock
 * border and an error is a 2dp dena border plus a message line.
 *
 * [prefix] is non-editable; pass `"+91"` for phone fields (or set [phone] = true). The
 * dial code is not translated.
 */
@Composable
fun HisaabTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    error: String? = null,
    helper: String? = null,
    prefix: String? = null,
    phone: Boolean = false,
    keyboardOptions: KeyboardOptions? = null,
    imeAction: ImeAction = ImeAction.Done,
    onImeAction: () -> Unit = {},
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = 1,
) {
    val spacing = LocalHisaabSpacing.current
    val options = keyboardOptions ?: when {
        phone || prefix != null -> KeyboardOptions(
            keyboardType = KeyboardType.Phone,
            imeAction = imeAction,
        )
        else -> KeyboardOptions(
            capitalization = KeyboardCapitalization.Words,
            imeAction = imeAction,
        )
    }
    val visiblePrefix = prefix ?: if (phone) "+91" else null
    val borderColor = when {
        error != null -> Hisaab.colors.dena
        else -> MaterialTheme.colorScheme.outline
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = spacing.xs),
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            isError = error != null,
            shape = FieldShape,
            singleLine = singleLine,
            maxLines = maxLines,
            keyboardOptions = options,
            keyboardActions = KeyboardActions(onAny = { onImeAction() }),
            placeholder = if (placeholder != null) {
                { Text(placeholder, style = MaterialTheme.typography.bodyMedium) }
            } else null,
            prefix = if (visiblePrefix != null) {
                {
                    Text(
                        text = visiblePrefix,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = spacing.xs),
                    )
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Hisaab.colors.surfaceSunken,
                unfocusedContainerColor = Hisaab.colors.surfaceSunken,
                disabledContainerColor = Hisaab.colors.surfaceSunken,
                errorContainerColor = Hisaab.colors.surfaceSunken,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = borderColor,
                disabledBorderColor = borderColor.copy(alpha = 0.38f),
                errorBorderColor = borderColor,
                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                errorTextColor = MaterialTheme.colorScheme.onSurface,
                cursorColor = MaterialTheme.colorScheme.primary,
                errorCursorColor = Hisaab.colors.dena,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = spacing.button),
        )
        val message = error ?: helper
        if (message != null) {
            RowWithMessage(message, isError = error != null)
        }
    }
}

@Composable
private fun RowWithMessage(message: String, isError: Boolean) {
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.padding(top = 4.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
    ) {
        if (isError) {
            Icon(
                Icons.Rounded.ErrorOutline,
                contentDescription = null,
                tint = Hisaab.colors.dena,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = if (isError) Hisaab.colors.dena else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@PreviewHisaab
@Composable
private fun HisaabTextFieldPreview() = HisaabPreviewSurface {
    Column {
        HisaabTextField(value = "Sharma", onValueChange = {}, label = "Naam")
        HisaabTextField(value = "98765", onValueChange = {}, label = "Phone", phone = true)
        HisaabTextField(
            value = "",
            onValueChange = {},
            label = "PIN",
            error = "PIN galat hai",
        )
    }
}
