package com.example.ui

import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Decodes drawable artwork off the main thread and fades it in purely via graphicsLayer alpha
 * so the first UI frame commits immediately with zero relayout or SurfaceSyncGroup stalls.
 */
@Composable
fun AsyncDrawableImage(
    @DrawableRes resId: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alpha: Float = 1f,
) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = resId) {
        value = withContext(Dispatchers.IO) {
            try {
                BitmapFactory.decodeResource(context.resources, resId)?.asImageBitmap()
            } catch (_: Exception) {
                null
            }
        }
    }
    val animatedAlpha by animateFloatAsState(
        targetValue = if (bitmap != null) alpha else 0f,
        animationSpec = tween(durationMillis = 220),
        label = "async_image_alpha",
    )

    Box(modifier = modifier) {
        val img = bitmap
        if (img != null) {
            Image(
                bitmap = img,
                contentDescription = contentDescription,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { this.alpha = animatedAlpha },
                contentScale = contentScale,
            )
        }
    }
}
