package com.newton.notifix.presentation.components

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment

@Composable
fun AppIcon(
    packageName: String,
    iconBytes: ByteArray? = null,
    size: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val sizePx = with(LocalDensity.current) { size.toPx().toInt().coerceAtLeast(1) }

    val imageBitmap = remember(packageName, iconBytes, sizePx) {
        val fromBytes = iconBytes?.let {
            BitmapFactory.decodeByteArray(it, 0, it.size)?.asImageBitmap()
        }
        if (fromBytes != null) return@remember mutableStateOf(fromBytes)

        val drawable = runCatching { context.packageManager.getApplicationIcon(packageName) }.getOrNull()
        val bmp = drawable?.let { drawableToBitmap(it, sizePx, sizePx) }
        mutableStateOf(bmp?.asImageBitmap())
    }

    val cd = null as String?
    val finalModifier = modifier.size(size)
    val bitmap = imageBitmap.value
    if (bitmap != null) {
        Image(bitmap = bitmap, contentDescription = cd, modifier = finalModifier)
    } else {
        // Simple fallback placeholder box with package initial
        Box(modifier = finalModifier.background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
            val letter = packageName.substringAfterLast('.').firstOrNull()?.uppercaseChar()?.toString() ?: "?"
            Text(
                text = letter,
                style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun drawableToBitmap(drawable: Drawable, width: Int, height: Int): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val w = if (drawable.intrinsicWidth > 0) drawable.intrinsicWidth else width
    val h = if (drawable.intrinsicHeight > 0) drawable.intrinsicHeight else height
    val bmp = Bitmap.createBitmap(w.coerceAtLeast(1), h.coerceAtLeast(1), Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bmp
}

