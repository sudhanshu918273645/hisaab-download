package com.hisaab.app.core.ui.component

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.hisaab.app.R
import com.hisaab.app.core.ui.theme.CardShape
import com.hisaab.app.core.ui.theme.Hisaab
import com.hisaab.app.core.ui.theme.LocalHisaabSpacing
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * In-app bill preview: the photo is decoded from the app's own `filesDir/bills` file and drawn
 * here, so no external gallery app and no "Open with" chooser is involved. [onRemove] detaches
 * the photo from the entry (the caller deletes the file).
 */
@Composable
fun BillPreviewDialog(
    file: File,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
) {
    val spacing = LocalHisaabSpacing.current
    val scheme = MaterialTheme.colorScheme
    val colors = Hisaab.colors
    val title = stringResource(R.string.bill_preview_title)
    val photoLabel = stringResource(R.string.bill_photo)
    val missingLabel = stringResource(R.string.bill_missing)
    val closeLabel = stringResource(R.string.action_close)
    val removeLabel = stringResource(R.string.action_remove_bill)

    // Decoding a camera JPEG off the main thread keeps the dialog from freezing on open.
    val decoded by produceState<BillImage>(BillImage(), file.path) {
        value = withContext(Dispatchers.IO) {
            BillImage(done = true, bitmap = decodeBillBitmap(file)?.asImageBitmap())
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = CardShape,
            color = scheme.surface,
            contentColor = scheme.onSurface,
            modifier = modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = spacing.l),
        ) {
            Column(
                modifier = Modifier.padding(spacing.m),
                verticalArrangement = Arrangement.spacedBy(spacing.s),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 160.dp)
                        .clip(CardShape)
                        .background(colors.surfaceSunken),
                    contentAlignment = Alignment.Center,
                ) {
                    val bitmap = decoded.bitmap
                    when {
                        bitmap != null -> Image(
                            bitmap = bitmap,
                            contentDescription = photoLabel,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 440.dp),
                        )

                        !decoded.done -> CircularProgressIndicator(
                            color = scheme.primary,
                            modifier = Modifier.height(40.dp),
                        )

                        else -> Text(
                            text = missingLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            color = scheme.onSurfaceVariant,
                            modifier = Modifier.padding(spacing.m),
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(spacing.s),
                ) {
                    if (onRemove != null) {
                        TextButton(
                            onClick = onRemove,
                            colors = ButtonDefaults.textButtonColors(contentColor = colors.dena),
                        ) {
                            Text(
                                text = removeLabel,
                                style = MaterialTheme.typography.labelLarge,
                                maxLines = 1,
                            )
                        }
                    }
                    Box(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = closeLabel,
                            style = MaterialTheme.typography.labelLarge,
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

private data class BillImage(
    val done: Boolean = false,
    val bitmap: ImageBitmap? = null,
)

/**
 * Camera bill photos are multi-megapixel, so the bitmap is subsampled before it reaches Compose,
 * and the EXIF rotation is applied so a portrait bill is never shown sideways.
 */
internal fun decodeBillBitmap(file: File, maxPx: Int = 2_048): Bitmap? {
    if (!file.isFile || file.length() <= 0L) return null
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(file.path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
    var sample = 1
    while (bounds.outWidth / sample > maxPx || bounds.outHeight / sample > maxPx) sample *= 2
    val bitmap = BitmapFactory.decodeFile(file.path, BitmapFactory.Options().apply {
        inSampleSize = sample
    }) ?: return null

    val rotation = runCatching {
        val exif = android.media.ExifInterface(file.path)
        when (
            exif.getAttributeInt(
                android.media.ExifInterface.TAG_ORIENTATION,
                android.media.ExifInterface.ORIENTATION_NORMAL,
            )
        ) {
            android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }.getOrDefault(0f)
    if (rotation == 0f) return bitmap

    val matrix = Matrix().apply { postRotate(rotation) }
    val rotated = Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    if (rotated !== bitmap) bitmap.recycle()
    return rotated
}
