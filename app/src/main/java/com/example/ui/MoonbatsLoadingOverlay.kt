package com.example.ui

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BatSkin
import com.example.game.BatSkinPreview
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver

/**
 * Lightweight animated bat transition overlay using the original Moonbats cave background
 * and animated sprite frames. Shown only when initial account/profile state is loading.
 */
@Composable
fun MoonbatsLoadingOverlay(
    label: String = "Entering the cavern...",
    skin: BatSkin = BatSkin.OBSIDIAN,
    modifier: Modifier = Modifier,
) {
    val transition = rememberInfiniteTransition(label = "moonbatsLoader")
    val frameVal by transition.animateFloat(
        initialValue = 0f,
        targetValue = 8.9f,
        animationSpec = infiniteRepeatable(tween(650, easing = LinearEasing), RepeatMode.Restart),
        label = "loaderFrame",
    )
    val bobY by transition.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "loaderBob",
    )

    Box(modifier = modifier.fillMaxSize()) {
        MistyCaveBackground()
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            BatSkinPreview(
                skin = skin,
                frameIndex = frameVal.toInt(),
                modifier = Modifier
                    .size(104.dp)
                    .offset(y = bobY.dp),
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "MOONBATS",
                color = MoonSilver,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = label,
                color = MoonMuted,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
