package com.example.ui

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.AchievementsCatalog
import com.example.data.BatSkin
import com.example.data.LevelSystem
import com.example.data.UserProfile
import com.example.game.BatSkinPreview
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletDark
import com.example.ui.theme.VoidMidnight
import java.io.File

data class MoonbatsAvatarPreset(
    val id: String,
    val drawableRes: Int,
    val label: String,
)

val MOONBATS_AVATARS: List<MoonbatsAvatarPreset> = listOf(
    MoonbatsAvatarPreset("angel_bat", R.drawable.avatar_angel_bat, "Angel Bat"),
    MoonbatsAvatarPreset("devil_bat", R.drawable.avatar_devil_bat, "Devil Bat"),
    MoonbatsAvatarPreset("skeleton_bat", R.drawable.avatar_skeleton_bat, "Skeleton Bat"),
    MoonbatsAvatarPreset("crowned_bat", R.drawable.avatar_crowned_bat, "Crowned Bat"),
    MoonbatsAvatarPreset("bow_bat", R.drawable.avatar_bow_bat, "Bow Bat"),
    MoonbatsAvatarPreset("hypno_bat", R.drawable.avatar_hypno_bat, "Hypno Bat"),
    MoonbatsAvatarPreset("blood_cap_bat", R.drawable.avatar_blood_cap_bat, "Blood Cap Bat"),
    MoonbatsAvatarPreset("squirrel", R.drawable.avatar_squirrel, "Squirrel"),
    MoonbatsAvatarPreset("dragon", R.drawable.avatar_dragon, "Dragon"),
)

internal fun resolveAvatarDrawable(preset: String): Int =
    MOONBATS_AVATARS.firstOrNull { it.id.equals(preset, ignoreCase = true) }?.drawableRes
        ?: R.drawable.avatar_angel_bat

@Composable
fun PlayerAvatarView(
    displayName: String,
    avatarPreset: String,
    localAvatarPath: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val localBitmap = remember(localAvatarPath) {
        if (localAvatarPath.isNotBlank()) {
            runCatching {
                val f = File(localAvatarPath)
                if (f.exists()) BitmapFactory.decodeFile(f.absolutePath)?.asImageBitmap() else null
            }.getOrNull()
        } else null
    }

    val presetRes = remember(avatarPreset) { resolveAvatarDrawable(avatarPreset) }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(CavernElevated)
            .border(1.5.dp, StormViolet.copy(alpha = 0.65f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        if (localBitmap != null) {
            Image(
                bitmap = localBitmap,
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            Image(
                painter = painterResource(id = presetRes),
                contentDescription = displayName,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}

@Composable
fun ProfileEditorDialog(
    userId: String,
    profile: UserProfile,
    currentName: String,
    currentPreset: String,
    currentLocalAvatarPath: String,
    onSave: (newName: String, avatarPreset: String, localAvatarPath: String?) -> Unit,
    onDismiss: () -> Unit,
    onSelectSkin: (BatSkin) -> Unit = {},
    isGuest: Boolean = false,
) {
    val strings = appStrings()
    val context = LocalContext.current
    val lockedGuestName = "Guest Bat"

    var draftName by remember(currentName) { mutableStateOf(currentName) }
    var draftPreset by remember(currentPreset) {
        val valid = MOONBATS_AVATARS.any { it.id.equals(currentPreset, ignoreCase = true) }
        mutableStateOf(if (valid) currentPreset.lowercase() else "angel_bat")
    }
    var draftLocalPath by remember(currentLocalAvatarPath) { mutableStateOf(currentLocalAvatarPath) }
    var photoCleared by remember { mutableStateOf(false) }

    val earnedSkins = remember(profile.unlockedSkins, profile.selectedSkin) {
        BatSkin.entries.filter { profile.isSkinUnlocked(it) }.ifEmpty { listOf(BatSkin.OBSIDIAN) }
    }
    var draftSkin by remember(profile.selectedSkin, earnedSkins) {
        mutableStateOf(if (profile.skin in earnedSkins) profile.skin else earnedSkins.first())
    }
    var skinMenuExpanded by remember { mutableStateOf(false) }
    var selectorWidthPx by remember { mutableIntStateOf(0) }
    var flapTrigger by remember { mutableIntStateOf(0) }
    var skinFrameIndex by remember { mutableIntStateOf(0) }
    val flyProgress = remember { Animatable(0f) }

    LaunchedEffect(flapTrigger) {
        if (flapTrigger > 0) {
            val totalFrames = 18
            flyProgress.snapTo(0f)
            val liftJob = launch {
                flyProgress.animateTo(1f, animationSpec = tween(durationMillis = totalFrames * 40))
            }
            for (step in 1..totalFrames) {
                skinFrameIndex = step % 9
                delay(40L)
            }
            liftJob.join()
            skinFrameIndex = 0
            flyProgress.snapTo(0f)
        }
    }
    val flyT = flyProgress.value
    val flyArc = kotlin.math.sin(flyT * kotlin.math.PI).toFloat()
    val bob = kotlin.math.sin(flyT * kotlin.math.PI * 3.0).toFloat()

    val levelProgress = remember(profile) { LevelSystem.progressFor(profile) }
    val unlockedBadges = remember(profile.unlockedAchievementIds) {
        val set = profile.unlockedAchievementIds.toSet()
        AchievementsCatalog.all.filter { it.id in set }
    }

    // Zero-permission Android Photo Picker (Play Policy compliant — no READ_MEDIA_IMAGES / READ_EXTERNAL_STORAGE)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            runCatching {
                val safeId = userId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
                val dest = File(context.filesDir, "avatar_${safeId}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    dest.outputStream().use { output -> input.copyTo(output) }
                }
                if (dest.exists() && dest.length() > 0L) {
                    draftLocalPath = dest.absolutePath
                    photoCleared = false
                }
            }
        }
    }

    val presetItems = remember { MOONBATS_AVATARS }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidMidnight.copy(alpha = 0.76f))
                .padding(horizontal = 20.dp, vertical = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CavernIndigo,
                modifier = Modifier
                    .widthIn(max = 390.dp)
                    .fillMaxWidth()
                    .border(1.2.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(26.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.editProfile,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal,
                            fontSize = 32.sp,
                            letterSpacing = 1.5.sp,
                            color = Color.White,
                        )
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("profile_close_button"),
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
                                    contentDescription = strings.close,
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }

                    if (isGuest) {
                        // Guest mode: centered bigger profile picture only (avatars only, no photo picker)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            PlayerAvatarView(
                                displayName = lockedGuestName,
                                avatarPreset = draftPreset,
                                localAvatarPath = "",
                                size = 136.dp,
                                modifier = Modifier.testTag("guest_profile_avatar_large"),
                            )
                        }
                    } else {
                    // Left: Bigger Profile Picture + Pick Photo | Right: Equipped Earned Bat Skin rectangle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PlayerAvatarView(
                                displayName = draftName.ifBlank { currentName },
                                avatarPreset = draftPreset,
                                localAvatarPath = if (photoCleared) "" else draftLocalPath,
                                size = 104.dp,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("profile_pick_photo_button"),
                                ) {
                                    Icon(
                                        Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = null,
                                        tint = StormViolet,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = strings.choosePhoto,
                                        color = MoonSilver,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                    )
                                }
                                if (draftLocalPath.isNotBlank() && !photoCleared) {
                                    IconButton(
                                        onClick = {
                                            draftLocalPath = ""
                                            photoCleared = true
                                        },
                                        modifier = Modifier.testTag("profile_clear_photo_button"),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(30.dp)
                                                .clip(CircleShape)
                                                .background(BloodCrimson.copy(alpha = 0.24f))
                                                .border(1.dp, BloodBright.copy(alpha = 0.65f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.removePhoto,
                                                tint = BloodBright,
                                                modifier = Modifier.size(16.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Right rectangle: active bat skin (same moon + bat view as Store) with dropdown list of earned skins only
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = CavernSlate,
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, StormViolet.copy(alpha = 0.50f), RoundedCornerShape(18.dp))
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { flapTrigger++ }
                                .testTag("profile_skin_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(88.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.img_skin_moon),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        colorFilter = ColorFilter.tint(Color(0xFF7D9099), BlendMode.Multiply),
                                        modifier = Modifier
                                            .size(82.dp)
                                            .clip(CircleShape)
                                            .graphicsLayer { alpha = 0.42f },
                                    )
                                    BatSkinPreview(
                                        skin = draftSkin,
                                        unlocked = true,
                                        frameIndex = skinFrameIndex,
                                        modifier = Modifier
                                            .size(72.dp)
                                            .graphicsLayer {
                                                translationY = (-8.dp.toPx() * flyArc) + (2.dp.toPx() * bob * flyArc)
                                                rotationZ = -7f * flyArc
                                                val s = 1f + 0.14f * flyArc
                                                scaleX = s
                                                scaleY = s
                                            },
                                    )
                                }

                                val density = LocalDensity.current
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .minimumInteractiveComponentSize()
                                        .clickable { skinMenuExpanded = true },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .onGloballyPositioned { selectorWidthPx = it.size.width }
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(VoidMidnight.copy(alpha = 0.45f))
                                            .border(
                                                1.dp,
                                                StormViolet.copy(alpha = if (skinMenuExpanded) 0.9f else 0.45f),
                                                RoundedCornerShape(10.dp),
                                            )
                                            .padding(horizontal = 8.dp, vertical = 5.dp)
                                            .testTag("profile_skin_list_button"),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = draftSkin.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MoonSilver,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        Spacer(modifier = Modifier.width(2.dp))
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowDown,
                                            contentDescription = "Choose earned bat skin",
                                            tint = StormViolet,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .graphicsLayer {
                                                    rotationZ = if (skinMenuExpanded) 180f else 0f
                                                },
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = skinMenuExpanded,
                                        onDismissRequest = { skinMenuExpanded = false },
                                        modifier = Modifier
                                            .then(
                                                if (selectorWidthPx > 0) {
                                                    Modifier.width(with(density) { selectorWidthPx.toDp() })
                                                } else {
                                                    Modifier
                                                },
                                            )
                                            .background(CavernElevated)
                                            .border(
                                                0.8.dp,
                                                StormViolet.copy(alpha = 0.45f),
                                                RoundedCornerShape(8.dp),
                                            ),
                                    ) {
                                        earnedSkins.forEachIndexed { index, skin ->
                                            val isSelected = skin == draftSkin
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .background(
                                                        if (isSelected) StormViolet.copy(alpha = 0.18f)
                                                        else Color.Transparent,
                                                    )
                                                    .clickable {
                                                        draftSkin = skin
                                                        skinMenuExpanded = false
                                                        flapTrigger++
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                                                    .testTag("profile_skin_option_${skin.name.lowercase()}"),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Text(
                                                    text = skin.title,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontSize = 11.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isSelected) MoonSilver else MoonSilver.copy(alpha = 0.85f),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f),
                                                )
                                                if (isSelected) {
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = "Selected",
                                                        tint = StormViolet,
                                                        modifier = Modifier.size(13.dp),
                                                    )
                                                }
                                            }
                                            if (index < earnedSkins.lastIndex) {
                                                HorizontalDivider(
                                                    thickness = 0.5.dp,
                                                    color = CavernOutline.copy(alpha = 0.35f),
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Compact Level 1-100 Bar (PLAY button color) + Small Achieved Badges beside it
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CavernSlate,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .border(
                                    1.dp,
                                    StormViolet.copy(alpha = 0.45f),
                                    RoundedCornerShape(14.dp),
                                )
                                .testTag("profile_level_card"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (levelProgress.isMaxLevel) "LVL ${LevelSystem.MAX_LEVEL}" else "LVL ${levelProgress.level}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = StormViolet,
                                    )
                                    Text(
                                        text = if (levelProgress.isMaxLevel) {
                                            "MAX"
                                        } else {
                                            "${levelProgress.currentXpInLevel}/${levelProgress.xpForNextLevel}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MoonMuted,
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(VoidMidnight),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(levelProgress.progressFraction.coerceIn(0.05f, 1f))
                                            .fillMaxHeight()
                                            .clip(RoundedCornerShape(4.dp))
                                            .background(StormViolet),
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CavernSlate,
                            modifier = Modifier
                                .weight(1f)
                                .height(64.dp)
                                .border(
                                    1.dp,
                                    CavernOutline.copy(alpha = 0.55f),
                                    RoundedCornerShape(14.dp),
                                )
                                .testTag("profile_badges_section"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "BADGES",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MoonMuted,
                                    )
                                    Text(
                                        text = "${unlockedBadges.size}/${AchievementsCatalog.all.size}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = RelicGold,
                                    )
                                }
                                if (unlockedBadges.isEmpty()) {
                                    Text(
                                        text = "None yet",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = MoonMuted.copy(alpha = 0.7f),
                                        textAlign = TextAlign.Start,
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp),
                                    )
                                } else {
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        items(unlockedBadges, key = { it.id }) { ach ->
                                            TrophyBadgeLogo(
                                                achievementId = ach.id,
                                                category = ach.category,
                                                tier = ach.tier,
                                                unlocked = true,
                                                showLockOverlay = false,
                                                modifier = Modifier.size(30.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    }

                    // Display Name Input (locked to "Guest Bat" in guest mode)
                    OutlinedTextField(
                        value = if (isGuest) lockedGuestName else draftName,
                        onValueChange = { if (!isGuest && it.length <= 28) draftName = it },
                        readOnly = isGuest,
                        enabled = !isGuest,
                        label = { Text(strings.displayName) },
                        trailingIcon = if (isGuest) {
                            {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = MoonMuted,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        } else null,
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = StormViolet,
                            unfocusedBorderColor = CavernOutline,
                            disabledBorderColor = CavernOutline.copy(alpha = 0.65f),
                            focusedTextColor = MoonSilver,
                            unfocusedTextColor = MoonSilver,
                            disabledTextColor = MoonSilver.copy(alpha = 0.85f),
                            focusedLabelColor = StormViolet,
                            unfocusedLabelColor = MoonMuted,
                            disabledLabelColor = MoonMuted,
                            cursorColor = StormViolet,
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_input"),
                    )

                    // Built-in Moonbats avatar presets
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = strings.chooseAvatar,
                            style = MaterialTheme.typography.labelMedium,
                            color = MoonMuted,
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(presetItems, key = { it.id }) { preset ->
                                val selected = (photoCleared || draftLocalPath.isBlank()) &&
                                    draftPreset.equals(preset.id, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(CircleShape)
                                        .background(CavernSlate)
                                        .border(
                                            width = if (selected) 2.5.dp else 1.2.dp,
                                            color = if (selected) ShieldEmerald else CavernOutline,
                                            shape = CircleShape,
                                        )
                                        .clickable {
                                            draftPreset = preset.id
                                            draftLocalPath = ""
                                            photoCleared = true
                                        }
                                        .testTag("profile_preset_${preset.id}"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Image(
                                        painter = painterResource(id = preset.drawableRes),
                                        contentDescription = "${preset.label} avatar",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize().clip(CircleShape),
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Action Buttons styled like the chunky 3D bevel PLAY button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        // Cancel (chunky 3D bevel, slate face matching PLAY shape)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color(0xFF0A0F16))
                                .clickable(onClick = onDismiss)
                                .testTag("profile_cancel_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(47.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(CavernElevated)
                                    .border(1.2.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(16.dp)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.cancel.uppercase(),
                                    fontFamily = ArcadeDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.4.sp,
                                    color = MoonSilver,
                                )
                            }
                        }

                        // Save (chunky 3D bevel, exact PLAY button colors)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(StormVioletDark)
                                .clickable {
                                    val cleaned = if (isGuest) {
                                        lockedGuestName
                                    } else {
                                        draftName.trim().ifBlank { currentName }.take(28)
                                    }
                                    val pathOut = if (isGuest || photoCleared) "" else draftLocalPath
                                    if (!isGuest && draftSkin != profile.skin) {
                                        onSelectSkin(draftSkin)
                                    }
                                    onSave(cleaned, draftPreset, pathOut)
                                    onDismiss()
                                }
                                .testTag("profile_save_button"),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(47.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(StormViolet),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = strings.save.uppercase(),
                                    fontFamily = ArcadeDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontStyle = FontStyle.Italic,
                                    fontSize = 18.sp,
                                    letterSpacing = 1.4.sp,
                                    color = VoidMidnight,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LanguagePickerDialog(
    currentLanguageCode: String,
    onSelectLanguage: (AppLanguage) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = appStrings()
    val current = AppLanguage.fromCode(currentLanguageCode)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidMidnight.copy(alpha = 0.76f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CavernIndigo,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .border(1.2.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(26.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.languageLabel.uppercase(),
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = 1.5.sp,
                            color = MoonSilver,
                        )
                        IconButton(onClick = onDismiss) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = MoonSilver)
                        }
                    }

                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == current
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) StormViolet.copy(alpha = 0.18f) else CavernSlate,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) StormViolet else CavernOutline.copy(alpha = 0.5f),
                                    shape = RoundedCornerShape(16.dp),
                                )
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    onSelectLanguage(lang)
                                    onDismiss()
                                }
                                .testTag("language_option_${lang.code}"),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    LanguageFlagIcon(
                                        language = lang,
                                        selected = selected,
                                    )
                                    Text(
                                        text = lang.nativeLabel,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MoonSilver,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        Icons.Rounded.CheckCircle,
                                        contentDescription = null,
                                        tint = StormViolet,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LanguageFlagIcon(
    language: AppLanguage,
    selected: Boolean,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .size(width = 34.dp, height = 24.dp)
            .clip(shape)
            .border(
                width = if (selected) 1.4.dp else 0.8.dp,
                color = if (selected) StormViolet else MoonSilver.copy(alpha = 0.30f),
                shape = shape,
            ),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            when (language) {
                AppLanguage.EN -> {
                    // United Kingdom (Union Jack)
                    drawRect(Color(0xFF012169))
                    // White diagonal saltire
                    drawLine(Color.White, Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.24f)
                    drawLine(Color.White, Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.24f)
                    // Red diagonal saltire
                    drawLine(Color(0xFFC8102E), Offset(0f, 0f), Offset(w, h), strokeWidth = h * 0.11f)
                    drawLine(Color(0xFFC8102E), Offset(w, 0f), Offset(0f, h), strokeWidth = h * 0.11f)
                    // White central cross
                    drawRect(Color.White, Offset(0f, h * 0.33f), Size(w, h * 0.34f))
                    drawRect(Color.White, Offset(w * 0.38f, 0f), Size(w * 0.24f, h))
                    // Red central cross
                    drawRect(Color(0xFFC8102E), Offset(0f, h * 0.40f), Size(w, h * 0.20f))
                    drawRect(Color(0xFFC8102E), Offset(w * 0.43f, 0f), Size(w * 0.14f, h))
                }
                AppLanguage.AR -> {
                    // Saudi Arabia flag (emerald field with crisp white calligraphy motif + sword)
                    drawRect(Color(0xFF006C35))
                    // Stylized white Arabic script strokes
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.18f, h * 0.28f),
                        size = Size(w * 0.64f, h * 0.09f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.24f, h * 0.42f),
                        size = Size(w * 0.52f, h * 0.07f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                    // Sword blade + hilt
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.22f, h * 0.64f),
                        size = Size(w * 0.52f, h * 0.07f),
                        cornerRadius = CornerRadius(2f, 2f),
                    )
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.70f, h * 0.58f),
                        size = Size(w * 0.04f, h * 0.19f),
                    )
                }
                AppLanguage.FR -> {
                    // France tricolor
                    val sw = w / 3f
                    drawRect(Color(0xFF0055A4), Offset(0f, 0f), Size(sw + 1f, h))
                    drawRect(Color.White, Offset(sw, 0f), Size(sw + 1f, h))
                    drawRect(Color(0xFFEF4135), Offset(sw * 2f, 0f), Size(sw + 1f, h))
                }
                AppLanguage.ES -> {
                    // Spain flag
                    drawRect(Color(0xFFAA151B), Offset(0f, 0f), Size(w, h * 0.26f))
                    drawRect(Color(0xFFF1BF00), Offset(0f, h * 0.25f), Size(w, h * 0.50f))
                    drawRect(Color(0xFFAA151B), Offset(0f, h * 0.74f), Size(w, h * 0.26f))
                    // Simplified crest emblem
                    drawOval(
                        color = Color(0xFFAA151B),
                        topLeft = Offset(w * 0.22f, h * 0.36f),
                        size = Size(w * 0.14f, h * 0.28f),
                    )
                    drawOval(
                        color = Color(0xFFF1BF00),
                        topLeft = Offset(w * 0.25f, h * 0.42f),
                        size = Size(w * 0.08f, h * 0.16f),
                    )
                }
                AppLanguage.ZH -> {
                    // China flag (red field with big star + 4 small arc stars)
                    drawRect(Color(0xFFDE2910))
                    val gold = Color(0xFFFFDE00)
                    fun drawFivePointStar(cx: Float, cy: Float, outerR: Float) {
                        val innerR = outerR * 0.38f
                        val path = Path()
                        for (i in 0 until 10) {
                            val angle = -Math.PI / 2.0 + i * (Math.PI / 5.0)
                            val rad = if (i % 2 == 0) outerR else innerR
                            val px = cx + (Math.cos(angle) * rad).toFloat()
                            val py = cy + (Math.sin(angle) * rad).toFloat()
                            if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
                        }
                        path.close()
                        drawPath(path, gold)
                    }
                    drawFivePointStar(w * 0.20f, h * 0.30f, h * 0.18f)
                    drawFivePointStar(w * 0.36f, h * 0.14f, h * 0.06f)
                    drawFivePointStar(w * 0.43f, h * 0.24f, h * 0.06f)
                    drawFivePointStar(w * 0.43f, h * 0.37f, h * 0.06f)
                    drawFivePointStar(w * 0.36f, h * 0.47f, h * 0.06f)
                }
            }
        }
    }
}

@Composable
fun GuestSignInRequiredDialog(
    onSignInClick: () -> Unit,
    onDismiss: () -> Unit,
    dismissLabel: String = "LATER",
) {
    val strings = appStrings()
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidMidnight.copy(alpha = 0.82f))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = CavernIndigo,
                shadowElevation = 18.dp,
                modifier = Modifier
                    .widthIn(max = 360.dp)
                    .fillMaxWidth()
                    .border(1.4.dp, StormViolet.copy(alpha = 0.55f), RoundedCornerShape(26.dp))
                    .testTag("guest_sign_in_required_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(StormViolet.copy(alpha = 0.16f))
                            .border(1.2.dp, StormViolet.copy(alpha = 0.65f), CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = "Sign in required",
                            tint = StormViolet,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Text(
                        text = "SIGN IN TO SAVE PROGRESS",
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 21.sp,
                        letterSpacing = 1.3.sp,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                    )
                    Text(
                        text = "Sign in with Google to save your scores, unlock skins & boosts, and access Daily Quests, Leaderboards, and Arena. You can keep flying as a guest anytime!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MoonSilver.copy(alpha = 0.86f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(StormVioletDark)
                            .clickable(onClick = onSignInClick)
                            .testTag("guest_limit_sign_in_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(49.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(StormViolet),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = strings.switchToGoogle.uppercase(),
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp,
                                letterSpacing = 1.2.sp,
                                color = VoidMidnight,
                                maxLines = 1,
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(CavernSlate)
                            .border(1.dp, MoonSilver.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onDismiss)
                            .testTag("guest_limit_dismiss_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = dismissLabel,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.2.sp,
                            color = MoonSilver,
                        )
                    }
                }
            }
        }
    }
}

