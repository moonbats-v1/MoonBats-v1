package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BatSkin
import com.example.game.BatSkinPreview
import com.example.ui.theme.BloodBright
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletDark
import com.example.ui.theme.VoidMidnight

/**
 * Short 5-step interactive tutorial overlay preserving Moonbats' original dark teal
 * bevel card aesthetic and existing bat/coin/blood/power-up assets.
 */
@Composable
fun InteractiveTutorialOverlay(
    skin: BatSkin,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = appStrings()
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    val pulse = rememberInfiniteTransition(label = "tutorialPulse")
    val bobY by pulse.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bobY",
    )
    val frameTick by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 8.9f,
        animationSpec = infiniteRepeatable(tween(720), RepeatMode.Restart),
        label = "batFrame",
    )
    val powerScale by pulse.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "powerScale",
    )

    val title: String
    val description: String
    when (step) {
        0 -> {
            title = strings.tutorialStep1Title
            description = strings.tutorialStep1Desc
        }
        1 -> {
            title = strings.tutorialStep2Title
            description = strings.tutorialStep2Desc
        }
        2 -> {
            title = strings.tutorialStep3Title
            description = strings.tutorialStep3Desc
        }
        3 -> {
            title = strings.tutorialStep4Title
            description = strings.tutorialStep4Desc
        }
        else -> {
            title = "4 Power-Ups"
            description = "Heart+ adds a life, Shield+ blocks one hit, Magnet+ pulls coins & blood, and x2 doubles your points & blood."
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidMidnight.copy(alpha = 0.72f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                if (step < totalSteps - 1) step++ else onFinish()
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .widthIn(max = 380.dp)
                .fillMaxWidth()
                .testTag("interactive_tutorial_card")
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                ),
            shape = RoundedCornerShape(24.dp),
            color = CavernIndigo.copy(alpha = 0.96f),
            border = BorderStroke(1.5.dp, StormViolet.copy(alpha = 0.55f)),
            shadowElevation = 18.dp,
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header with step dots + Skip
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        repeat(totalSteps) { idx ->
                            val active = idx == step
                            Box(
                                modifier = Modifier
                                    .size(width = if (active) 22.dp else 8.dp, height = 8.dp)
                                    .clip(CircleShape)
                                    .background(if (active) StormViolet else CavernOutline.copy(alpha = 0.6f)),
                            )
                        }
                    }
                    TextButton(
                        onClick = onFinish,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("tutorial_skip_button"),
                    ) {
                        Text(
                            text = strings.tutorialSkip,
                            color = MoonMuted,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }

                // Visual stage using existing Moonbats assets
                Box(
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                listOf(StormViolet.copy(alpha = 0.25f), CavernSlate.copy(alpha = 0.5f)),
                            ),
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    when (step) {
                        0 -> {
                            BatSkinPreview(
                                skin = skin,
                                frameIndex = frameTick.toInt(),
                                modifier = Modifier
                                    .size(84.dp)
                                    .offset(y = bobY.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = RelicGold,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .size(28.dp),
                            )
                        }
                        1 -> {
                            BatSkinPreview(
                                skin = skin,
                                frameIndex = frameTick.toInt(),
                                modifier = Modifier
                                    .size(80.dp)
                                    .offset(y = (-bobY).dp)
                                    .graphicsLayer { scaleY = -1f },
                            )
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = null,
                                tint = StormViolet,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(10.dp)
                                    .size(28.dp),
                            )
                        }
                        2 -> {
                            BatSkinPreview(
                                skin = skin,
                                frameIndex = frameTick.toInt(),
                                modifier = Modifier.size(72.dp),
                            )
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = Color(0xFF3EA6F5),
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(14.dp)
                                    .size(30.dp),
                            )
                        }
                        3 -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_coin_points),
                                    contentDescription = "Coins",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .offset(y = (bobY * 0.6f).dp),
                                )
                                Image(
                                    painter = painterResource(id = R.drawable.ic_blood_orb),
                                    contentDescription = "Blood",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .offset(y = (-bobY * 0.6f).dp),
                                )
                            }
                        }
                        else -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_powerup_extra_heart),
                                        contentDescription = "Heart+ power-up",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .offset(y = (bobY * 0.35f).dp)
                                            .graphicsLayer {
                                                scaleX = powerScale
                                                scaleY = powerScale
                                            },
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_shield_bubble),
                                        contentDescription = "Shield+ power-up",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .offset(y = (-bobY * 0.35f).dp)
                                            .graphicsLayer {
                                                scaleX = 2f - powerScale
                                                scaleY = 2f - powerScale
                                            },
                                    )
                                }
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_powerup_magnet),
                                        contentDescription = "Magnet+ power-up",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .offset(y = (-bobY * 0.35f).dp)
                                            .graphicsLayer {
                                                scaleX = powerScale
                                                scaleY = powerScale
                                            },
                                    )
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_double_x2),
                                        contentDescription = "x2 power-up",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(36.dp)
                                            .offset(y = (bobY * 0.35f).dp)
                                            .graphicsLayer {
                                                scaleX = 2f - powerScale
                                                scaleY = 2f - powerScale
                                            },
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    text = title.uppercase(),
                    color = when (step) {
                        3 -> BloodBright
                        4 -> RelicGold
                        1 -> StormViolet
                        else -> MoonSilver
                    },
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(8.dp))

                Text(
                    text = description,
                    color = MoonSilver.copy(alpha = 0.88f),
                    fontSize = 14.sp,
                    lineHeight = 20.sp,
                    textAlign = TextAlign.Center,
                )

                Spacer(Modifier.height(20.dp))

                Button(
                    onClick = {
                        if (step < totalSteps - 1) step++ else onFinish()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag(if (step < totalSteps - 1) "tutorial_next_button" else "tutorial_start_button"),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StormViolet,
                        contentColor = VoidMidnight,
                    ),
                    border = BorderStroke(1.5.dp, StormVioletDark),
                ) {
                    Text(
                        text = if (step < totalSteps - 1) strings.tutorialNext else strings.tutorialStart,
                        fontWeight = FontWeight.Black,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}
