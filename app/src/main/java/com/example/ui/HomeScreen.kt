package com.example.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.AchievementsCatalog
import com.example.data.ActivityLogEntry
import com.example.data.ActivityType
import com.example.data.BatSkin
import com.example.data.BoostCalendar
import com.example.data.BoostType
import com.example.data.DailyChallengeSystem
import com.example.data.GameRun
import com.example.data.LevelSystem
import com.example.data.UserProfile
import com.example.game.BatSkinPreview
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BloodBright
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
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    profile: UserProfile,
    recentRuns: List<GameRun>,
    onPlayClick: () -> Unit,
    onSelectSkin: (BatSkin) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleEffects: (Boolean) -> Unit = {},
    soundVolume: Float = 1f,
    effectsVolume: Float = 1f,
    onChangeSoundVolume: (Float) -> Unit = {},
    onChangeEffectsVolume: (Float) -> Unit = {},
    onBuyBoost: (BoostType) -> Unit = {},
    onOpenArena: () -> Unit,
    onOpenRanks: () -> Unit = {},
    onOpenTrophies: () -> Unit = {},
    onOpenHowToPlay: () -> Unit = {},
    onSignOut: () -> Unit,
    isGuest: Boolean = false,
    userId: String = "local_guest",
    localAvatarPath: String = "",
    onClaimRoulette: (RouletteReward) -> Unit = {},
    onUpdateProfile: (name: String, avatarPreset: String, localPhotoPath: String?) -> Unit = { _, _, _ -> },
    onChangeLanguage: (String) -> Unit = {},
    onClaimDailyChallenge: () -> Unit = {},
    onClaimDailyQuest: (String) -> Unit = { slotKey -> if (slotKey == "q0") onClaimDailyChallenge() },
    onReplayTutorial: () -> Unit = {},
    dailyActivityHistory: List<ActivityLogEntry> = emptyList(),
    onOpenNotifications: () -> Unit = {},
    onOpenContactUs: () -> Unit = {},
    pendingSyncCount: Int = 0,
    onRetrySync: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val strings = appStrings()
    val levelProgress = remember(profile) { LevelSystem.progressFor(profile) }
    var showSkinsSheet by remember { mutableStateOf(false) }
    var showVaultSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var showDailyHistoryExpanded by remember { mutableStateOf(false) }
    var showRouletteDialog by remember { mutableStateOf(false) }
    var showDailyQuestsDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showGuestSignInDialog by remember { mutableStateOf(false) }
    var activeLegalDoc by remember { mutableStateOf<LegalDocType?>(null) }
    val displayPlayerName = if (isGuest) "Guest Bat" else profile.displayName

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        // Atmospheric misty slate-teal cave backdrop matching the original iOS homepage
        MistyCaveBackground()

        // Main Home Layout centered cleanly without clutter
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Top bar with hanging upside-down pirate bat + left Store/Boosts / right Settings pill buttons
            val todayKey = BoostCalendar.todayKey()
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
            ) {
                HangingTitleBatCanvas(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .size(width = 166.dp, height = 190.dp),
                )

                // Top-left: Small Profile Picture, white LVL/GUEST pill bar, then Coins & Blood (hidden in guest mode)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(start = 18.dp, top = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    PlayerAvatarView(
                        displayName = displayPlayerName,
                        avatarPreset = profile.avatarPreset,
                        localAvatarPath = localAvatarPath,
                        size = 48.dp,
                        modifier = Modifier
                            .clickable { showProfileDialog = true }
                            .testTag("home_profile_avatar"),
                    )
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFF141C21).copy(alpha = 0.72f),
                        modifier = Modifier
                            .width(68.dp)
                            .border(1.dp, Color.White.copy(alpha = 0.90f), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showProfileDialog = true }
                            .testTag("home_level_badge"),
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = if (isGuest) "GUEST" else "LVL ${levelProgress.level}",
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                lineHeight = 13.sp,
                                color = Color.White,
                                maxLines = 1,
                            )
                        }
                    }
                    if (!isGuest) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF1A1505).copy(alpha = 0.72f),
                            modifier = Modifier
                                .width(68.dp)
                                .border(1.dp, RelicGold.copy(alpha = 0.80f), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showSkinsSheet = true }
                                .testTag("home_coins_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                BatCoinIcon(modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.coins}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    lineHeight = 13.sp,
                                    color = RelicGold,
                                    maxLines = 1,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFF28090C).copy(alpha = 0.72f),
                            modifier = Modifier
                                .width(68.dp)
                                .border(1.dp, BloodBright.copy(alpha = 0.80f), RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showVaultSheet = true }
                                .testTag("home_blood_badge"),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                BloodDropIcon(modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${profile.totalBlood}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.sp,
                                    lineHeight = 13.sp,
                                    color = BloodBright,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }

                // Top-right: Settings (parameters) button with Store button directly under it
                Column(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(end = 18.dp, top = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .size(width = 68.dp, height = 48.dp)
                            .border(1.2.dp, MoonSilver.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { showSettingsSheet = true }
                            .testTag("home_settings_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_settings),
                                contentDescription = "Settings",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    if (!isGuest) {
                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color.Transparent,
                            modifier = Modifier
                                .size(width = 68.dp, height = 48.dp)
                                .border(1.2.dp, MoonSilver.copy(alpha = 0.55f), RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .clickable { showSkinsSheet = true }
                                .testTag("open_skins_button"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_ui_store),
                                    contentDescription = "Store (${profile.coins} Coins)",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp),
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(0.55f))

            // Exact user-provided glowing white MOON BATS OG logo (291x154 ≈ 1.89:1)
            Image(
                painter = painterResource(id = R.drawable.img_moonbats_wordmark),
                contentDescription = "Moon Bats logo",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .width(224.dp)
                    .aspectRatio(1.89f),
            )

            // Equal vertical spacing between OG logo -> scoreboard card -> 6 circular buttons
            Spacer(modifier = Modifier.weight(1f))

            // Single translucent Play-button-shaped scoreboard card showing High Score only
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color(0xFF0A1B1F).copy(alpha = 0.24f))
                    .border(1.2.dp, MoonSilver.copy(alpha = 0.28f), RoundedCornerShape(18.dp)),
            ) {
                ScoreboardCardRow(
                    title = strings.highScore,
                    value = "${profile.highScore}",
                    icon = { BatCoinIcon(modifier = Modifier.size(44.dp)) },
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // 6 circular translucent shortcut buttons (Trophies, Ranks, Vault, Roulette, Arena, How to Play)
            val rouletteClaimedToday = profile.hasClaimedRouletteToday(todayKey)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                HomeCircleAction(
                    painterRes = R.drawable.ic_ui_trophy,
                    icon = null,
                    contentDescription = "${strings.navTrophies} (${profile.unlockedAchievementIds.size}/${AchievementsCatalog.all.size})",
                    badgeCount = null,
                    onClick = onOpenTrophies,
                    testTag = "home_circle_trophies",
                    enabled = !isGuest,
                )
                HomeCircleAction(
                    painterRes = R.drawable.ic_ui_podium,
                    icon = null,
                    contentDescription = strings.navRanks,
                    badgeCount = null,
                    onClick = onOpenRanks,
                    testTag = "home_circle_ranks",
                    enabled = !isGuest,
                )
                HomeCircleAction(
                    painterRes = R.drawable.ic_ui_treasure,
                    icon = null,
                    contentDescription = strings.treasureVault,
                    badgeCount = null,
                    onClick = { showVaultSheet = true },
                    testTag = "home_circle_treasure",
                    enabled = !isGuest,
                )
                // Daily Roulette placed directly beside the Treasure Vault
                Box(contentAlignment = Alignment.TopEnd) {
                    HomeCircleAction(
                        painterRes = R.drawable.ic_ui_roulette,
                        icon = null,
                        contentDescription = strings.dailyRoulette,
                        badgeCount = null,
                        onClick = { showRouletteDialog = true },
                        testTag = "home_circle_roulette",
                        enabled = !isGuest,
                    )
                    if (!isGuest && !rouletteClaimedToday) {
                        Box(
                            modifier = Modifier
                                .offset(x = (-1).dp, y = 1.dp)
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(RelicGold)
                                .border(1.5.dp, VoidMidnight, CircleShape),
                        )
                    }
                }
                HomeCircleAction(
                    painterRes = null,
                    icon = Icons.Rounded.Whatshot,
                    contentDescription = strings.arenaTitle,
                    badgeCount = null,
                    onClick = onOpenArena,
                    testTag = "home_arena_banner",
                    enabled = !isGuest,
                )
                // How to Play on the far right
                HomeCircleAction(
                    painterRes = R.drawable.ic_ui_help,
                    icon = null,
                    contentDescription = strings.navGuide,
                    badgeCount = null,
                    onClick = onOpenHowToPlay,
                    testTag = "home_circle_how_to_play",
                    enabled = !isGuest,
                )
            }

            if (pendingSyncCount > 0) {
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = CavernIndigo.copy(alpha = 0.85f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, RelicGold.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onRetrySync)
                        .testTag("home_pending_sync_pill"),
                ) {
                    Text(
                        text = "$pendingSyncCount ${strings.pendingSyncTapRetry}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = RelicGold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    )
                }
            }

            // Slim Daily Quests summary pill — hidden in guest mode
            if (!isGuest) {
            Spacer(modifier = Modifier.height(10.dp))
            run {
                val dailyQuests = remember(todayKey) { DailyChallengeSystem.challengesForDay(todayKey) }
                val claimableQuest = dailyQuests.firstOrNull { DailyChallengeSystem.canClaimQuest(profile, it, todayKey) }
                val activeQuest = claimableQuest
                    ?: dailyQuests.firstOrNull { !DailyChallengeSystem.isQuestClaimed(profile, it, todayKey) }
                    ?: dailyQuests.first()
                val claimedCount = dailyQuests.count { DailyChallengeSystem.isQuestClaimed(profile, it, todayKey) }
                val allClaimed = claimedCount >= dailyQuests.size
                val overallRatio = dailyQuests.map { quest ->
                    val p = DailyChallengeSystem.progressForQuest(profile, quest, todayKey)
                    (p.toFloat() / quest.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)
                }.average().toFloat().coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFF0A1B1F).copy(alpha = 0.30f),
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        when {
                            claimableQuest != null -> RelicGold.copy(alpha = 0.85f)
                            allClaimed -> ShieldEmerald.copy(alpha = 0.45f)
                            else -> MoonSilver.copy(alpha = 0.25f)
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDailyQuestsDialog = true }
                        .testTag("home_daily_challenge_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (allClaimed) {
                                        "DAILY QUESTS: ALL DONE"
                                    } else {
                                        "DAILY QUESTS • ${activeQuest.shortLabel()}"
                                    },
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = MoonSilver,
                                    maxLines = 1,
                                    modifier = Modifier.weight(1f, fill = false),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$claimedCount/${dailyQuests.size}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = if (claimableQuest != null || allClaimed) RelicGold else StormViolet,
                                )
                            }
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(CavernIndigo),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(overallRatio)
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(if (allClaimed) ShieldEmerald else RelicGold),
                                )
                            }
                        }
                        when {
                            claimableQuest != null -> Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = RelicGold,
                                modifier = Modifier
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onClaimDailyQuest(claimableQuest.slotKey) }
                                    .testTag("claim_daily_challenge_button"),
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                ) {
                                    Text(
                                        text = strings.claimReward,
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 13.sp,
                                        color = VoidMidnight,
                                    )
                                }
                            }
                            allClaimed -> Text(
                                text = strings.claimedLabel,
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = ShieldEmerald,
                            )
                            else -> Icon(
                                imageVector = Icons.Rounded.ChevronRight,
                                contentDescription = "Open daily quests",
                                tint = MoonSilver.copy(alpha = 0.85f),
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Slim transparent BOOST rectangle bar in one line between the 6 buttons and PLAY
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0A1B1F).copy(alpha = 0.24f))
                    .border(1.2.dp, MoonSilver.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
                    .testTag("home_boost_bar"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = "BOOST",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        letterSpacing = 1.2.sp,
                        color = MoonSilver,
                        maxLines = 1,
                    )
                    BoostMiniBarPill(
                        iconRes = R.drawable.ic_heart_plus,
                        contentDescription = "Heart+ stock ${profile.extraLives} of 3",
                        level = profile.extraLives,
                        accentColor = Color(0xFFFF3B82),
                        bgColor = Color(0xFF280B18),
                        maxUsedToday = profile.isBoostMaxUsedToday(BoostType.HEART, todayKey),
                        onClick = { showSkinsSheet = true },
                        testTag = "home_heart_boost_badge",
                        modifier = Modifier.weight(1f),
                    )
                    BoostMiniBarPill(
                        iconRes = R.drawable.ic_shield_plus,
                        contentDescription = "Shield+ stock ${profile.shieldCharges} of 3",
                        level = profile.shieldCharges,
                        accentColor = Color(0xFF00D4FF),
                        bgColor = Color(0xFF07212A),
                        maxUsedToday = profile.isBoostMaxUsedToday(BoostType.SHIELD, todayKey),
                        onClick = { showSkinsSheet = true },
                        testTag = "home_shield_boost_badge",
                        modifier = Modifier.weight(1f),
                    )
                    BoostMiniBarPill(
                        iconRes = R.drawable.ic_magnet_plus,
                        contentDescription = "Magnet+ stock ${profile.magnetLevel} of 3",
                        level = profile.magnetLevel,
                        accentColor = Color(0xFFBA55FF),
                        bgColor = Color(0xFF1F0A2E),
                        maxUsedToday = profile.isBoostMaxUsedToday(BoostType.MAGNET, todayKey),
                        onClick = { showSkinsSheet = true },
                        testTag = "home_magnet_boost_badge",
                        modifier = Modifier.weight(1f),
                    )
                    BoostMiniBarPill(
                        iconRes = R.drawable.ic_double_x2,
                        contentDescription = "x2 Points stock ${profile.doubleScoreLevel} of 3",
                        level = profile.doubleScoreLevel,
                        accentColor = Color(0xFF39D353),
                        bgColor = Color(0xFF092410),
                        maxUsedToday = profile.isBoostMaxUsedToday(BoostType.DOUBLE_X2, todayKey),
                        onClick = { showSkinsSheet = true },
                        testTag = "home_double_boost_badge",
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Iconic chunky icy mint-cyan PLAY button with 3D bevel lip
            Box(
                modifier = Modifier
                    .padding(horizontal = 36.dp)
                    .fillMaxWidth()
                    .height(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(StormVioletDark)
                    .clickable {
                        onPlayClick()
                    }
                    .testTag("play_button"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(StormViolet),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.playAction,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 30.sp,
                        letterSpacing = 2.5.sp,
                        color = VoidMidnight,
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Social links row: Black X, Blue OpenSea, Website
            MoonbatsSocialLinksRow()

            Spacer(modifier = Modifier.height(18.dp))
        }
    }

    // Wing Skins & Recent Flights Sheet
    if (!isGuest && showSkinsSheet) {
        ModalBottomSheet(
            onDismissRequest = { showSkinsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CavernIndigo,
            contentColor = MoonSilver,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                val unlockedCount = BatSkin.entries.count { profile.isSkinUnlocked(it) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.store,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CavernSlate,
                            modifier = Modifier.border(1.dp, RelicGold.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                BatCoinIcon(modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${profile.coins}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = RelicGold,
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = CavernSlate,
                            modifier = Modifier.border(1.dp, BloodBright.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                BloodDropIcon(modifier = Modifier.size(18.dp))
                                Text(
                                    text = "${profile.totalBlood}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp,
                                    color = BloodBright,
                                )
                            }
                        }
                    }
                }
                val sheetTodayKey = BoostCalendar.todayKey()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.boosts,
                        style = MaterialTheme.typography.labelLarge,
                        color = MoonMuted,
                    )
                    Text(
                        text = strings.maxPerDayHint,
                        style = MaterialTheme.typography.labelSmall,
                        color = StormViolet.copy(alpha = 0.85f),
                    )
                }
                // 4x1 horizontal store grid for Heart+, Shield+, Magnet+ & x2
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    val boosts = listOf(
                        Triple(BoostType.HEART, R.drawable.ic_heart_plus, Color(0xFFFF3B82)),
                        Triple(BoostType.SHIELD, R.drawable.ic_shield_plus, Color(0xFF00D4FF)),
                        Triple(BoostType.MAGNET, R.drawable.ic_magnet_plus, Color(0xFFBA55FF)),
                        Triple(BoostType.DOUBLE_X2, R.drawable.ic_double_x2, Color(0xFF39D353)),
                    )
                    boosts.forEach { (type, iconRes, accent) ->
                        StoreBoostCard(
                            iconRes = iconRes,
                            title = type.title,
                            level = profile.boostLevel(type),
                            coinCost = type.coinCost,
                            canAfford = profile.coins >= type.coinCost,
                            maxBoughtToday = profile.isBoostMaxPurchasedToday(type, sheetTodayKey),
                            maxUsedToday = profile.isBoostMaxUsedToday(type, sheetTodayKey),
                            accentColor = accent,
                            onClick = { onBuyBoost(type) },
                            testTag = "store_buy_${type.id.lowercase()}",
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
                HorizontalDivider(color = CavernOutline.copy(alpha = 0.5f))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.batSkins,
                        style = MaterialTheme.typography.labelLarge,
                        color = MoonMuted,
                    )
                    Text(
                        text = "$unlockedCount / ${BatSkin.entries.size} ${strings.skinsOwnedSuffix}",
                        style = MaterialTheme.typography.labelSmall,
                        color = StormViolet.copy(alpha = 0.85f),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    BatSkin.entries.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            pair.forEach { skin ->
                                val unlocked = profile.isSkinUnlocked(skin)
                                val equipped = profile.skin == skin
                                val canAfford = profile.totalBlood >= skin.bloodCost &&
                                    profile.totalBatFriends >= skin.friendCost
                                SkinCard(
                                    skin = skin,
                                    unlocked = unlocked,
                                    equipped = equipped,
                                    canAfford = canAfford,
                                    currentBlood = profile.totalBlood,
                                    currentFriends = profile.totalBatFriends,
                                    onClick = { onSelectSkin(skin) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    // Treasure Vault full-screen page matching Ranks, Trophies, Blood Arena & How to Play
    if (!isGuest && showVaultSheet) {
        Dialog(
            onDismissRequest = { showVaultSheet = false },
            properties = DialogProperties(
                usePlatformDefaultWidth = false,
                decorFitsSystemWindows = false,
            ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(VoidMidnight),
            ) {
                MistyCaveBackground()

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                        .widthIn(max = 600.dp)
                        .align(Alignment.TopCenter)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 18.dp, vertical = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    // Header matching How to Play / Trophies / Arena
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp, bottom = 4.dp, start = 40.dp, end = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = strings.treasureVault.uppercase(),
                            fontFamily = ArcadeDisplayFontFamily,
                            fontStyle = FontStyle.Normal,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = 1.5.sp,
                            color = MoonSilver,
                            textAlign = TextAlign.Center,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.vaultSubtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MoonMuted,
                            textAlign = TextAlign.Center,
                        )
                    }

                    // 4x1 Stat Card matching section card chrome
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CavernIndigo.copy(alpha = 0.90f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CavernOutline.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = strings.treasureSummary,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = StormViolet,
                                )
                                Surface(
                                    shape = RoundedCornerShape(18.dp),
                                    color = CavernSlate,
                                    modifier = Modifier
                                        .border(1.dp, StormViolet.copy(alpha = 0.6f), RoundedCornerShape(18.dp))
                                        .clip(RoundedCornerShape(18.dp))
                                        .clickable {
                                            showVaultSheet = false
                                            showSkinsSheet = true
                                        },
                                ) {
                                    Text(
                                        text = strings.store,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = StormViolet,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                    )
                                }
                            }

                            val ownedSkins = BatSkin.entries.count { profile.isSkinUnlocked(it) }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                VaultStatTile(
                                    value = "${profile.coins}",
                                    label = strings.coins,
                                    valueColor = RelicGold,
                                    modifier = Modifier.weight(1f),
                                    icon = { BatCoinIcon(modifier = Modifier.size(22.dp)) },
                                )
                                VaultStatTile(
                                    value = "${profile.totalBlood}",
                                    label = strings.totalBlood,
                                    valueColor = BloodBright,
                                    modifier = Modifier.weight(1f),
                                    icon = { BloodDropIcon(modifier = Modifier.size(22.dp)) },
                                )
                                VaultStatTile(
                                    value = "${profile.totalBatFriends}",
                                    label = strings.batRescued,
                                    valueColor = RelicGold,
                                    modifier = Modifier.weight(1f),
                                    icon = {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_bat_friend_orb),
                                            contentDescription = strings.batRescued,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                )
                                VaultStatTile(
                                    value = "$ownedSkins/${BatSkin.entries.size}",
                                    label = strings.batSkinsLabel,
                                    valueColor = StormViolet,
                                    modifier = Modifier.weight(1f),
                                    icon = {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_bat_skin_white_orb),
                                            contentDescription = strings.batSkinsLabel,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(22.dp),
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Flight Stats Section Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CavernIndigo.copy(alpha = 0.90f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CavernOutline.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = strings.flightStats,
                                style = MaterialTheme.typography.labelLarge,
                                color = StormViolet,
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${strings.totalRuns}: ${profile.totalRuns}", style = MaterialTheme.typography.bodyMedium, color = MoonSilver)
                                Text("${strings.bestCombo}: ${profile.bestCombo}x", style = MaterialTheme.typography.bodyMedium, color = RelicGold)
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text("${strings.dragonsSurvived}: ${profile.dragonsSurvived}", style = MaterialTheme.typography.bodyMedium, color = MoonSilver)
                                Text("${strings.flips}: ${profile.inversionsSurvived}", style = MaterialTheme.typography.bodyMedium, color = StormViolet)
                            }
                        }
                    }

                    // Recent Flights Section Card
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = CavernIndigo.copy(alpha = 0.90f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, CavernOutline.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text(
                                text = strings.recentFlights,
                                style = MaterialTheme.typography.labelLarge,
                                color = StormViolet,
                            )
                            if (recentRuns.isEmpty()) {
                                Text(
                                    text = strings.noFlightsVault,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MoonMuted,
                                )
                            } else {
                                recentRuns.take(6).forEach { run ->
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = CavernSlate,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 14.dp, vertical = 10.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                            ) {
                                                Text(
                                                    text = "${run.distance}m",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MoonSilver,
                                                )
                                                Text(
                                                    text = "${run.inversions} ${strings.flips.lowercase()} • ${run.dragonsSurvived} dragons",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MoonMuted,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp),
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    BatCoinIcon(modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = "${run.score}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = RelicGold,
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    BloodDropIcon(modifier = Modifier.size(14.dp))
                                                    Text(
                                                        text = "${run.blood}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = BloodBright,
                                                    )
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.ic_bat_friend_orb),
                                                        contentDescription = "Bat Rescued",
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(14.dp),
                                                    )
                                                    Text(
                                                        text = "${run.batFriends}",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = RelicGold,
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Top-right circular X close button matching Ranks, Trophies, Arena & How to Play
                IconButton(
                    onClick = { showVaultSheet = false },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(top = 8.dp, end = 10.dp)
                        .testTag("vault_close_button"),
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
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }

    // Settings / Parameters Sheet (Sound + Music note emoji + Profile + Language + Account)
    if (showSettingsSheet) {
        val activeLang = AppLanguage.fromCode(profile.languageCode)
        ModalBottomSheet(
            onDismissRequest = { showSettingsSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = CavernIndigo,
            contentColor = MoonSilver,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.settings,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 32.sp,
                        letterSpacing = 1.5.sp,
                        color = MoonSilver,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    if (!isGuest) {
                        ContactUsIconButton(
                            onClick = {
                                showSettingsSheet = false
                                onOpenContactUs()
                            },
                        )
                    }
                }

                // Profile Button (opens ProfileEditorDialog to change name or profile picture)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showSettingsSheet = false
                            showProfileDialog = true
                        }
                        .testTag("settings_profile_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            PlayerAvatarView(
                                displayName = displayPlayerName,
                                avatarPreset = profile.avatarPreset,
                                localAvatarPath = localAvatarPath,
                                size = 44.dp,
                            )
                            Column {
                                Text(displayPlayerName, style = MaterialTheme.typography.titleMedium, color = MoonSilver, maxLines = 1)
                                Text(
                                    text = if (isGuest) "Avatar only • Name locked" else "${strings.profile} • ${strings.profileDesc}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonMuted,
                                    maxLines = 1,
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MoonMuted,
                        )
                    }
                }

                // Expandable Notifications inside Settings (between 1st & 2nd buttons; hidden in Guest mode)
                if (!isGuest) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CavernSlate,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { showDailyHistoryExpanded = !showDailyHistoryExpanded }
                                .padding(horizontal = 16.dp, vertical = 14.dp)
                                .testTag("settings_daily_history_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Notifications,
                                    contentDescription = null,
                                    tint = StormViolet,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Notifications",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MoonSilver,
                                    )
                                    Text(
                                        text = "Today's quests, unlocked skins & last games",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonMuted,
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showDailyHistoryExpanded) {
                                    Icons.Rounded.KeyboardArrowUp
                                } else {
                                    Icons.Rounded.KeyboardArrowDown
                                },
                                contentDescription = if (showDailyHistoryExpanded) "Collapse notifications" else "Expand notifications",
                                tint = MoonSilver,
                            )
                        }

                        AnimatedVisibility(visible = showDailyHistoryExpanded) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                HorizontalDivider(color = CavernOutline.copy(alpha = 0.45f))
                                if (dailyActivityHistory.isEmpty()) {
                                    Text(
                                        text = "No activity recorded today yet.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonMuted,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp),
                                    )
                                } else {
                                    // Show latest today entry for each group (Quest, Skin, Last Game) plus any recent extras
                                    val latestQuest = dailyActivityHistory.firstOrNull { it.type == ActivityType.QUEST_ACHIEVED }
                                    val latestSkin = dailyActivityHistory.firstOrNull { it.type == ActivityType.SKIN_UNLOCKED }
                                    val latestGame = dailyActivityHistory.firstOrNull { it.type == ActivityType.FLIGHT_PLAYED }
                                    val orderedPreview = listOfNotNull(latestQuest, latestSkin, latestGame)
                                    val remainingToday = dailyActivityHistory
                                        .filter { entry -> orderedPreview.none { it.id == entry.id } }
                                        .take(3)
                                    (orderedPreview + remainingToday).forEach { entry ->
                                        val entryTint = when (entry.type) {
                                            ActivityType.QUEST_ACHIEVED -> RelicGold
                                            ActivityType.SKIN_UNLOCKED -> Color(0xFFBA55FF)
                                            ActivityType.FLIGHT_PLAYED -> StormViolet
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(CavernIndigo.copy(alpha = 0.72f))
                                                .border(0.8.dp, entryTint.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        ) {
                                            when (entry.type) {
                                                ActivityType.QUEST_ACHIEVED -> Icon(
                                                    imageVector = Icons.Rounded.EmojiEvents,
                                                    contentDescription = null,
                                                    tint = entryTint,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                                ActivityType.SKIN_UNLOCKED -> Icon(
                                                    painter = painterResource(id = R.drawable.ic_notif_bat_skin),
                                                    contentDescription = null,
                                                    tint = entryTint,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                                ActivityType.FLIGHT_PLAYED -> Icon(
                                                    painter = painterResource(id = R.drawable.ic_notif_game),
                                                    contentDescription = null,
                                                    tint = entryTint,
                                                    modifier = Modifier.size(19.dp),
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = entry.title,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = MoonSilver,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                )
                                                if (entry.detail.isNotBlank()) {
                                                    Text(
                                                        text = entry.detail,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MoonMuted,
                                                        maxLines = 1,
                                                    )
                                                }
                                                Text(
                                                    text = entry.formattedDateTime(),
                                                    fontFamily = BarlowCondensedFontFamily,
                                                    fontWeight = FontWeight.SemiBold,
                                                    fontSize = 11.sp,
                                                    color = entryTint.copy(alpha = 0.92f),
                                                )
                                            }
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(CavernIndigo)
                                        .border(1.dp, StormViolet.copy(alpha = 0.65f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            showSettingsSheet = false
                                            showDailyHistoryExpanded = false
                                            onOpenNotifications()
                                        }
                                        .testTag("settings_daily_history_view_all_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = "VIEW ALL",
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp,
                                        letterSpacing = 1.4.sp,
                                        color = StormViolet,
                                    )
                                }
                            }
                        }
                    }
                }
                }

                // Language Button (Arabic, French, Spanish, Chinese, English)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showSettingsSheet = false
                            showLanguageDialog = true
                        }
                        .testTag("settings_language_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_settings_languages),
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(strings.languageLabel, style = MaterialTheme.typography.titleMedium, color = MoonSilver)
                                Text(activeLang.nativeLabel, style = MaterialTheme.typography.bodySmall, color = StormViolet)
                            }
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MoonMuted,
                        )
                    }
                }

                // Game Sound Toggle + slim volume line
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernSlate,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    painter = painterResource(
                                        id = if (profile.soundEnabled) R.drawable.ic_ui_sound_on else R.drawable.ic_ui_sound_off,
                                    ),
                                    contentDescription = if (profile.soundEnabled) strings.gameSound else "Game sound off",
                                    tint = if (profile.soundEnabled) Color.White else MoonMuted,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.gameSound, style = MaterialTheme.typography.titleMedium, color = MoonSilver)
                                    Text(
                                        text = strings.gameSoundDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonMuted,
                                    )
                                }
                            }
                            Switch(
                                checked = profile.soundEnabled,
                                onCheckedChange = onToggleSound,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = VoidMidnight,
                                    checkedTrackColor = StormViolet,
                                    checkedBorderColor = StormViolet,
                                    uncheckedThumbColor = MoonSilver,
                                    uncheckedTrackColor = CavernIndigo,
                                    uncheckedBorderColor = CavernOutline,
                                ),
                                modifier = Modifier.testTag("home_mute_button"),
                            )
                        }
                        SettingsVolumeLine(
                            volume = soundVolume,
                            enabled = profile.soundEnabled,
                            onVolumeChange = onChangeSoundVolume,
                            testTag = "settings_sound_volume_slider",
                        )
                    }
                }

                // Music & Effects Toggle + slim volume line
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernSlate,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = if (profile.effectsEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                    contentDescription = if (profile.effectsEnabled) strings.soundEffectsMusic else "Music and effects off",
                                    tint = if (profile.effectsEnabled) Color.White else MoonMuted,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(strings.soundEffectsMusic, style = MaterialTheme.typography.titleMedium, color = MoonSilver)
                                    Text(
                                        text = strings.soundEffectsMusicDesc,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MoonMuted,
                                    )
                                }
                            }
                            Switch(
                                checked = profile.effectsEnabled,
                                onCheckedChange = onToggleEffects,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = VoidMidnight,
                                    checkedTrackColor = StormViolet,
                                    checkedBorderColor = StormViolet,
                                    uncheckedThumbColor = MoonSilver,
                                    uncheckedTrackColor = CavernIndigo,
                                    uncheckedBorderColor = CavernOutline,
                                ),
                                modifier = Modifier.testTag("home_effects_toggle"),
                            )
                        }
                        SettingsVolumeLine(
                            volume = effectsVolume,
                            enabled = profile.effectsEnabled,
                            onVolumeChange = onChangeEffectsVolume,
                            testTag = "settings_effects_volume_slider",
                        )
                    }
                }

                // Replay interactive tutorial option
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = CavernSlate,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable {
                            showSettingsSheet = false
                            onReplayTutorial()
                        }
                        .testTag("settings_replay_tutorial_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_ui_help),
                                contentDescription = null,
                                tint = StormViolet,
                                modifier = Modifier.size(22.dp),
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = strings.replayTutorial,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MoonSilver,
                                )
                                Text(
                                    text = strings.replayTutorialDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MoonMuted,
                                )
                            }
                        }
                        Icon(
                            Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = MoonMuted,
                        )
                    }
                }

                // Sign out button styled identically to the chunky bevel Play as Guest button
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(CavernIndigo)
                        .border(1.2.dp, StormViolet.copy(alpha = 0.55f), RoundedCornerShape(18.dp))
                        .clickable {
                            showSettingsSheet = false
                            onSignOut()
                        }
                        .testTag("sign_out_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(CavernElevated),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = MoonSilver,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = (if (isGuest) strings.switchToGoogle else strings.signOut).uppercase(),
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 18.sp,
                                letterSpacing = 1.2.sp,
                                color = MoonSilver,
                            )
                        }
                    }
                }

                // Terms of Service & Privacy Policy links
                LegalLinksRow(
                    onOpenTerms = {
                        showSettingsSheet = false
                        activeLegalDoc = LegalDocType.TERMS
                    },
                    onOpenPrivacy = {
                        showSettingsSheet = false
                        activeLegalDoc = LegalDocType.PRIVACY
                    },
                )
            }
        }
    }

    // Daily Roulette Dialog (once per day)
    if (!isGuest && showRouletteDialog) {
        DailyRouletteDialog(
            alreadyClaimedToday = profile.hasClaimedRouletteToday(BoostCalendar.todayKey()),
            onClaimReward = { reward -> onClaimRoulette(reward) },
            onDismiss = { showRouletteDialog = false },
        )
    }

    // Profile Editor Dialog (Name + Photo Picker + Moonbats Avatars)
    if (showProfileDialog) {
        ProfileEditorDialog(
            userId = userId,
            profile = profile,
            currentName = displayPlayerName,
            currentPreset = profile.avatarPreset,
            currentLocalAvatarPath = localAvatarPath,
            onSave = { newName, preset, localPhotoPath ->
                onUpdateProfile(newName, preset, localPhotoPath)
            },
            onSelectSkin = onSelectSkin,
            onDismiss = { showProfileDialog = false },
            isGuest = isGuest,
        )
    }

    // Daily Quests Dialog (3 quests per day)
    if (!isGuest && showDailyQuestsDialog) {
        DailyQuestsDialog(
            profile = profile,
            todayKey = BoostCalendar.todayKey(),
            onClaimQuest = onClaimDailyQuest,
            onDismiss = { showDailyQuestsDialog = false },
        )
    }

    // Language Picker Dialog (EN, AR, FR, ES, ZH)
    if (showLanguageDialog) {
        LanguagePickerDialog(
            currentLanguageCode = profile.languageCode,
            onSelectLanguage = { lang -> onChangeLanguage(lang.code) },
            onDismiss = { showLanguageDialog = false },
        )
    }

    // Guest 2-flight limit Sign In Required dialog
    if (showGuestSignInDialog) {
        GuestSignInRequiredDialog(
            onSignInClick = {
                showGuestSignInDialog = false
                onSignOut()
            },
            onDismiss = { showGuestSignInDialog = false },
        )
    }

    activeLegalDoc?.let { doc ->
        LegalDocumentDialog(
            docType = doc,
            onDismiss = { activeLegalDoc = null },
        )
    }
}

@Composable
private fun DailyQuestsDialog(
    profile: UserProfile,
    todayKey: String,
    onClaimQuest: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = appStrings()
    val quests = remember(todayKey) { DailyChallengeSystem.challengesForDay(todayKey) }
    var countdown by remember { mutableStateOf(DailyChallengeSystem.formatCountdownToMidnight()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            countdown = DailyChallengeSystem.formatCountdownToMidnight()
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(VoidMidnight.copy(alpha = 0.82f))
                .padding(horizontal = 16.dp),
            contentAlignment = Alignment.Center,
        ) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = CavernIndigo.copy(alpha = 0.94f),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .widthIn(max = 392.dp)
                    .fillMaxWidth()
                    .border(1.4.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(28.dp))
                    .testTag("daily_quests_dialog"),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header matching DailyRouletteDialog with white timer pill beside the title
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(start = 4.dp, end = 48.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "DAILY QUESTS",
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Normal,
                                fontSize = 32.sp,
                                letterSpacing = 1.5.sp,
                                color = Color.White,
                                maxLines = 1,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Text(
                                    text = "3 new quests every day",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoonSilver.copy(alpha = 0.72f),
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VoidMidnight.copy(alpha = 0.45f))
                                        .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                        .testTag("daily_quests_timer"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = "Daily reset timer",
                                        tint = Color.White,
                                        modifier = Modifier.size(11.dp),
                                    )
                                    Text(
                                        text = countdown,
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        letterSpacing = 0.8.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("close_daily_quests_button"),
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

                    Spacer(modifier = Modifier.height(14.dp))

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        quests.forEach { quest ->
                            val progress = DailyChallengeSystem.progressForQuest(profile, quest, todayKey)
                            val claimed = DailyChallengeSystem.isQuestClaimed(profile, quest, todayKey)
                            val canClaim = DailyChallengeSystem.canClaimQuest(profile, quest, todayKey)
                            val ratio = (progress.toFloat() / quest.target.coerceAtLeast(1L).toFloat()).coerceIn(0f, 1f)

                            Surface(
                                shape = RoundedCornerShape(18.dp),
                                color = CavernSlate,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    when {
                                        canClaim -> RelicGold.copy(alpha = 0.85f)
                                        claimed -> ShieldEmerald.copy(alpha = 0.55f)
                                        else -> StormViolet.copy(alpha = 0.32f)
                                    },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("daily_quest_row_${quest.slotKey}"),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = quest.shortLabel(),
                                                fontFamily = BarlowCondensedFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 14.sp,
                                                color = Color.White,
                                                maxLines = 1,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "${progress.coerceAtMost(quest.target)}/${quest.target}",
                                                fontFamily = BarlowCondensedFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (canClaim || claimed) RelicGold else StormViolet,
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(8.dp)
                                                .clip(RoundedCornerShape(4.dp))
                                                .background(VoidMidnight.copy(alpha = 0.72f)),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth(ratio)
                                                    .height(8.dp)
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(
                                                        if (claimed) ShieldEmerald else RelicGold,
                                                    ),
                                            )
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                BatCoinIcon(modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "+${quest.rewardCoins}",
                                                    fontFamily = BarlowCondensedFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = RelicGold,
                                                )
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                            ) {
                                                BloodDropIcon(modifier = Modifier.size(12.dp))
                                                Text(
                                                    text = "+${quest.rewardBlood}",
                                                    fontFamily = BarlowCondensedFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = BloodBright,
                                                )
                                            }
                                        }
                                    }

                                    when {
                                        canClaim -> Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = RelicGold,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { onClaimQuest(quest.slotKey) }
                                                .testTag("claim_daily_quest_${quest.slotKey}"),
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                            ) {
                                                Text(
                                                    text = strings.claimReward,
                                                    fontFamily = BarlowCondensedFontFamily,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 13.sp,
                                                    color = VoidMidnight,
                                                )
                                            }
                                        }
                                        claimed -> Icon(
                                            imageVector = Icons.Rounded.CheckCircle,
                                            contentDescription = strings.claimedLabel,
                                            tint = ShieldEmerald,
                                            modifier = Modifier.size(24.dp),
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
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsVolumeLine(
    volume: Float,
    enabled: Boolean,
    onVolumeChange: (Float) -> Unit,
    testTag: String,
) {
    val clamped = volume.coerceIn(0f, 1f)
    val percent = (clamped * 100f).toInt()
    val activeColor = if (enabled) StormViolet else MoonMuted.copy(alpha = 0.45f)
    val trackBg = VoidMidnight.copy(alpha = if (enabled) 0.72f else 0.42f)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 36.dp, top = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Slider(
            value = clamped,
            onValueChange = { onVolumeChange(it.coerceIn(0f, 1f)) },
            valueRange = 0f..1f,
            enabled = enabled,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = activeColor,
                inactiveTrackColor = trackBg,
                disabledThumbColor = MoonMuted.copy(alpha = 0.6f),
                disabledActiveTrackColor = activeColor,
                disabledInactiveTrackColor = trackBg,
            ),
            thumb = {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(if (enabled) Color.White else MoonMuted.copy(alpha = 0.6f))
                        .border(1.dp, VoidMidnight.copy(alpha = 0.6f), CircleShape),
                )
            },
            track = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(trackBg),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(clamped)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(activeColor),
                    )
                }
            },
            modifier = Modifier
                .weight(1f)
                .height(28.dp)
                .testTag(testTag),
        )
        Text(
            text = "$percent%",
            fontFamily = BarlowCondensedFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = if (enabled) MoonSilver.copy(alpha = 0.9f) else MoonMuted.copy(alpha = 0.5f),
            textAlign = TextAlign.End,
            maxLines = 1,
            modifier = Modifier.width(34.dp),
        )
    }
}

@Composable
private fun BoostMiniBarPill(
    iconRes: Int,
    contentDescription: String,
    level: Int,
    accentColor: Color,
    bgColor: Color,
    maxUsedToday: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier.width(68.dp),
) {
    val clamped = level.coerceIn(0, UserProfile.MAX_BOOST_LEVEL)
    val dimAlpha = if (maxUsedToday) 0.42f else 1f
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bgColor.copy(alpha = if (maxUsedToday) 0.44f else 0.78f),
        modifier = modifier
            .border(1.dp, accentColor.copy(alpha = if (maxUsedToday) 0.28f else 0.72f), RoundedCornerShape(10.dp))
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = if (maxUsedToday) "$contentDescription (max used today)" else contentDescription,
                contentScale = ContentScale.Fit,
                alpha = dimAlpha,
                modifier = Modifier.size(15.dp),
            )
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(UserProfile.MAX_BOOST_LEVEL) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (idx < clamped) accentColor.copy(alpha = dimAlpha)
                                else Color.White.copy(alpha = 0.18f),
                            ),
                    )
                }
            }
        }
    }
}

@Composable
private fun StoreBoostCard(
    iconRes: Int,
    title: String,
    level: Int,
    coinCost: Int,
    canAfford: Boolean,
    maxBoughtToday: Boolean,
    maxUsedToday: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val full = level >= UserProfile.MAX_BOOST_LEVEL
    val borderColor = when {
        maxUsedToday -> MoonMuted.copy(alpha = 0.4f)
        full -> ShieldEmerald.copy(alpha = 0.72f)
        maxBoughtToday -> accentColor.copy(alpha = 0.45f)
        canAfford -> accentColor.copy(alpha = 0.78f)
        else -> CavernOutline.copy(alpha = 0.55f)
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CavernSlate,
        modifier = modifier
            .border(1.2.dp, borderColor, RoundedCornerShape(14.dp))
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = "$title boost",
                contentScale = ContentScale.Fit,
                alpha = if (maxUsedToday) 0.42f else 1f,
                modifier = Modifier.size(36.dp),
            )
            Text(
                text = title,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (maxUsedToday) MoonMuted else MoonSilver,
                maxLines = 1,
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                repeat(UserProfile.MAX_BOOST_LEVEL) { idx ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (idx < level) accentColor.copy(alpha = if (maxUsedToday) 0.45f else 1f)
                                else Color.White.copy(alpha = 0.14f),
                            ),
                    )
                }
            }
            when {
                maxUsedToday -> Text(
                    text = "WAIT",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = MoonMuted,
                    maxLines = 1,
                )
                full -> Text(
                    text = "FULL",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = ShieldEmerald,
                    maxLines = 1,
                )
                maxBoughtToday -> Text(
                    text = "3/3 DAY",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor.copy(alpha = 0.85f),
                    maxLines = 1,
                )
                else -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    BatCoinIcon(modifier = Modifier.size(12.dp))
                    Text(
                        text = "$coinCost",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (canAfford) RelicGold else MoonMuted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun ScoreboardCardRow(
    title: String,
    value: String,
    icon: @Composable () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(horizontalAlignment = Alignment.Start) {
            Text(
                text = title,
                fontFamily = ArcadeDisplayFontFamily,
                fontWeight = FontWeight.Bold,
                fontStyle = FontStyle.Italic,
                fontSize = 30.sp,
                lineHeight = 32.sp,
                letterSpacing = 2.sp,
                color = MoonSilver.copy(alpha = 0.94f),
                maxLines = 1,
            )
            Text(
                text = value,
                fontFamily = BarlowCondensedFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 36.sp,
                lineHeight = 36.sp,
                color = MoonSilver,
                maxLines = 1,
            )
        }
        icon()
    }
}

@Composable
private fun HomeCircleAction(
    painterRes: Int?,
    icon: ImageVector?,
    contentDescription: String,
    badgeCount: Int?,
    onClick: () -> Unit,
    testTag: String,
    enabled: Boolean = true,
) {
    Box(contentAlignment = Alignment.TopEnd) {
        Surface(
            shape = CircleShape,
            color = Color(0xFF284147).copy(alpha = if (enabled) 0.85f else 0.42f),
            modifier = Modifier
                .size(48.dp)
                .border(
                    1.dp,
                    MoonSilver.copy(alpha = if (enabled) 0.16f else 0.10f),
                    CircleShape,
                )
                .clip(CircleShape)
                .clickable(enabled = enabled, onClick = onClick)
                .testTag(testTag),
        ) {
            Box(contentAlignment = Alignment.Center) {
                val tintColor = Color.White.copy(alpha = if (enabled) 1f else 0.42f)
                if (painterRes != null) {
                    Icon(
                        painter = painterResource(id = painterRes),
                        contentDescription = contentDescription,
                        tint = tintColor,
                        modifier = Modifier.size(24.dp),
                    )
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = contentDescription,
                        tint = tintColor,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }
        }
        if (!enabled) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(VoidMidnight.copy(alpha = 0.92f))
                    .border(0.8.dp, MoonSilver.copy(alpha = 0.42f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked",
                    tint = MoonSilver.copy(alpha = 0.85f),
                    modifier = Modifier.size(10.dp),
                )
            }
        } else if (badgeCount != null) {
            Surface(
                shape = CircleShape,
                color = BloodBright,
                modifier = Modifier
                    .offset(x = 2.dp, y = (-2).dp)
                    .size(width = 22.dp, height = 22.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = badgeCount.coerceAtMost(99).toString(),
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@Composable
private fun SkinCard(
    skin: BatSkin,
    unlocked: Boolean,
    equipped: Boolean,
    canAfford: Boolean,
    currentBlood: Long,
    currentFriends: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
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

    val borderColor = when {
        equipped -> StormViolet
        unlocked -> CavernOutline
        canAfford -> BloodBright.copy(alpha = 0.72f)
        else -> CavernElevated
    }
    Surface(
        modifier = modifier
            .border(if (equipped) 2.dp else 1.dp, borderColor, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .clickable {
                flapTrigger++
                onClick()
            }
            .testTag("skin_card_${skin.name.lowercase()}"),
        shape = RoundedCornerShape(18.dp),
        color = if (equipped) CavernElevated else CavernSlate,
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(modifier = Modifier.fillMaxWidth().height(72.dp), contentAlignment = Alignment.Center) {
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
                if (equipped) {
                    Icon(
                        Icons.Rounded.CheckCircle,
                        contentDescription = "Equipped",
                        tint = StormViolet,
                        modifier = Modifier.align(Alignment.TopEnd).size(18.dp),
                    )
                } else if (!unlocked) {
                    Icon(
                        Icons.Rounded.Lock,
                        contentDescription = "Locked",
                        tint = if (canAfford) BloodBright else MoonMuted,
                        modifier = Modifier.align(Alignment.TopEnd).size(16.dp),
                    )
                }
            }
            Text(skin.title, style = MaterialTheme.typography.labelLarge, color = MoonSilver, maxLines = 1)
            Text(
                text = skin.powerLabel,
                style = MaterialTheme.typography.labelSmall,
                color = skin.auraColor.copy(alpha = 0.92f),
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(4.dp))
            when {
                equipped -> Text(
                    text = "Equipped",
                    style = MaterialTheme.typography.labelSmall,
                    color = ShieldEmerald,
                    maxLines = 1,
                )
                unlocked -> Text(
                    text = "Tap to equip",
                    style = MaterialTheme.typography.labelSmall,
                    color = StormViolet,
                    maxLines = 1,
                )
                else -> {
                    val bloodProgress = if (skin.bloodCost > 0L) {
                        (currentBlood.toFloat() / skin.bloodCost.toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    val friendProgress = if (skin.friendCost > 0L) {
                        (currentFriends.toFloat() / skin.friendCost.toFloat()).coerceIn(0f, 1f)
                    } else 1f
                    val bloodMet = currentBlood >= skin.bloodCost
                    val friendMet = currentFriends >= skin.friendCost
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        // Blood progress bar with icon + amount centered in the middle of the line
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(CavernIndigo.copy(alpha = 0.92f))
                                .border(0.7.dp, MoonSilver.copy(alpha = 0.22f), RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxWidth(bloodProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(BloodBright.copy(alpha = if (bloodMet) 0.95f else 0.78f)),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 3.dp),
                            ) {
                                BloodDropIcon(modifier = Modifier.size(10.dp))
                                Text(
                                    text = "${minOf(currentBlood, skin.bloodCost.toLong())}/${skin.bloodCost}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        shadow = Shadow(
                                            color = VoidMidnight,
                                            offset = Offset(0f, 1f),
                                            blurRadius = 3f,
                                        ),
                                    ),
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                )
                            }
                        }

                        // Bat Friends progress bar with soft orange fill and centered amount
                        val softOrange = Color(0xFFFFA552)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(14.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(CavernIndigo.copy(alpha = 0.92f))
                                .border(0.7.dp, MoonSilver.copy(alpha = 0.22f), RoundedCornerShape(7.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .fillMaxWidth(friendProgress)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(softOrange.copy(alpha = if (friendMet) 0.95f else 0.80f)),
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 3.dp),
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_bat_friend_orb),
                                    contentDescription = "Bat Friends required",
                                    modifier = Modifier.size(10.dp),
                                )
                                Text(
                                    text = "${minOf(currentFriends, skin.friendCost.toLong())}/${skin.friendCost}",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        shadow = Shadow(
                                            color = VoidMidnight,
                                            offset = Offset(0f, 1f),
                                            blurRadius = 3f,
                                        ),
                                    ),
                                    fontSize = 9.sp,
                                    lineHeight = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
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
private fun VaultStatTile(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CavernSlate,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            icon()
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = valueColor,
                maxLines = 1,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontSize = 9.5.sp,
                color = MoonMuted,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

