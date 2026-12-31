package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.BatSkin
import com.example.game.BatSkinPreview
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.DragonEmber
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletDark
import com.example.ui.theme.VoidMidnight

@Composable
fun HowToPlayScreen(
    onPlayClick: () -> Unit,
    onClose: () -> Unit = {},
    showPlayButton: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val strings = appStrings()
    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        MistyCaveBackground()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Header
            item {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = strings.howToPlayTitle,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontStyle = FontStyle.Normal,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.howToPlaySubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonMuted,
                    )
                }
            }

            // Section 1: Controls & Lives
            item {
                GuideSectionCard(title = strings.controlsAndLives) {
                    GuideRow(
                        title = strings.tapToFlapTitle,
                        description = strings.tapToFlapDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.TouchApp,
                                contentDescription = null,
                                tint = StormViolet,
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.threeHeartsTitle,
                        description = strings.threeHeartsDesc,
                        icon = {
                            MintHeartIcon(filled = true, modifier = Modifier.size(26.dp))
                        },
                    )
                    GuideRow(
                        title = strings.portalsTitle,
                        description = strings.portalsDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.SwapVert,
                                contentDescription = null,
                                tint = StormViolet,
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                }
            }

            // Section 2: Collectibles & Power-Ups
            item {
                GuideSectionCard(title = strings.itemsAndPowerUps) {
                    GuideRow(
                        title = strings.bloodDropsTitle,
                        description = strings.bloodDropsDesc,
                        icon = {
                            BloodDropIcon(modifier = Modifier.size(28.dp))
                        },
                    )
                    GuideRow(
                        title = strings.coinsTitle,
                        description = strings.coinsDesc,
                        icon = {
                            BatCoinIcon(modifier = Modifier.size(28.dp))
                        },
                    )
                    GuideRow(
                        title = strings.batFriendsTitle,
                        description = strings.batFriendsDesc,
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_bat_friend_plus),
                                contentDescription = "Bat Friend",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.moonShieldTitle,
                        description = strings.moonShieldDesc,
                        icon = {
                            BatShieldBubbleIcon(active = true, modifier = Modifier.size(34.dp))
                        },
                    )
                    GuideRow(
                        title = strings.extraHeartTitle,
                        description = strings.extraHeartDesc,
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_powerup_extra_heart),
                                contentDescription = "Extra Heart power-up",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.magnetTitle,
                        description = strings.magnetDesc,
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_powerup_magnet),
                                contentDescription = "Magnet power-up",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.doubleTitle,
                        description = strings.doubleDesc,
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_double_x2),
                                contentDescription = "2x Points and Blood power-up",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(34.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.energyTitle,
                        description = strings.energyDesc,
                        icon = {
                            Image(
                                painter = painterResource(id = R.drawable.ic_energy_bolt),
                                contentDescription = "Energy Ultra-Wave power-up",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(36.dp),
                            )
                        },
                    )
                }
            }

            // Section 3: Hazards & Dynamic Caves
            item {
                GuideSectionCard(title = strings.hazardsTitle) {
                    GuideRow(
                        title = strings.caveObstaclesTitle,
                        description = strings.caveObstaclesDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Warning,
                                contentDescription = null,
                                tint = StormViolet,
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.dragonTitle,
                        description = strings.dragonDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = null,
                                tint = DragonEmber,
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.lightningTitle,
                        description = strings.lightningDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = RelicGold,
                                modifier = Modifier.size(28.dp),
                            )
                        },
                    )
                    GuideRow(
                        title = strings.darknessTitle,
                        description = strings.darknessDesc,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Visibility,
                                contentDescription = null,
                                tint = BloodBright,
                                modifier = Modifier.size(26.dp),
                            )
                        },
                    )
                }
            }

            // Section 4: Playable Bats Preview
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CavernIndigo.copy(alpha = 0.90f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, CavernOutline.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Text(
                                text = "BAT SKINS",
                                style = MaterialTheme.typography.labelLarge,
                                color = StormViolet,
                            )
                            Text(
                                text = "Collect bat skins in the Store to customize your look and unlock unique flight perks.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MoonMuted,
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(BatSkin.entries, key = { it.name }) { skin ->
                                GuideSkinCard(skin = skin)
                            }
                        }
                    }
                }
            }

            // Bottom CTA matching HomeScreen PLAY bevel button
            if (showPlayButton) {
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(StormVioletDark)
                            .clickable(onClick = onPlayClick)
                            .testTag("how_to_play_start_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(StormViolet),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = strings.playAction,
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 26.sp,
                                letterSpacing = 2.sp,
                                color = VoidMidnight,
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .testTag("how_to_play_close_button"),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VoidMidnight.copy(alpha = 0.68f))
                    .border(1.dp, MoonSilver.copy(alpha = 0.36f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = appStrings().close,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun GuideSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CavernIndigo.copy(alpha = 0.90f),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, CavernOutline.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = StormViolet,
            )
            content()
        }
    }
}

@Composable
private fun GuideRow(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CavernElevated,
            modifier = Modifier.size(48.dp),
        ) {
            Box(contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MoonSilver,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MoonMuted,
            )
        }
    }
}

@Composable
private fun GuideSkinCard(skin: BatSkin) {
    var flapTrigger by remember { mutableIntStateOf(0) }
    var frameIndex by remember { mutableIntStateOf(0) }
    val flyProgress = remember { Animatable(0f) }

    LaunchedEffect(flapTrigger) {
        if (flapTrigger > 0) {
            val totalFrames = 18
            flyProgress.snapTo(0f)
            val liftJob = launch {
                flyProgress.animateTo(1f, animationSpec = tween(durationMillis = totalFrames * 40))
            }
            for (step in 1..totalFrames) {
                frameIndex = step % 9
                delay(40L)
            }
            liftJob.join()
            frameIndex = 0
            flyProgress.snapTo(0f)
        }
    }

    val t = flyProgress.value
    val flyArc = kotlin.math.sin(t * kotlin.math.PI).toFloat()
    val bob = kotlin.math.sin(t * kotlin.math.PI * 3.0).toFloat()

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CavernSlate,
        modifier = Modifier
            .width(126.dp)
            .border(1.dp, CavernOutline, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable { flapTrigger++ },
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(72.dp),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_skin_moon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    colorFilter = ColorFilter.tint(Color(0xFF7D9099), BlendMode.Multiply),
                    modifier = Modifier
                        .size(66.dp)
                        .clip(CircleShape)
                        .graphicsLayer { alpha = 0.42f },
                )
                BatSkinPreview(
                    skin = skin,
                    unlocked = true,
                    frameIndex = frameIndex,
                    modifier = Modifier
                        .size(60.dp)
                        .graphicsLayer {
                            translationY = (-8.dp.toPx() * flyArc) + (2.dp.toPx() * bob * flyArc)
                            rotationZ = -7f * flyArc
                            val s = 1f + 0.14f * flyArc
                            scaleX = s
                            scaleY = s
                        },
                )
            }
            Text(
                text = skin.title,
                style = MaterialTheme.typography.labelLarge,
                color = MoonSilver,
                maxLines = 1,
            )
            Text(
                text = skin.powerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = skin.auraColor.copy(alpha = 0.92f),
                maxLines = 1,
            )
        }
    }
}

