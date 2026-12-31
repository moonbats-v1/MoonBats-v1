package com.example

import android.content.Context
import android.graphics.Color as AndroidColor
import android.net.ConnectivityManager
import android.net.Network
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Whatshot
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ActivityHistoryStore
import com.example.data.ActivityType
import com.example.data.BatSkin
import com.example.data.BloodChallenge
import com.example.data.BoostCalendar
import com.example.data.BoostType
import com.example.data.DailyChallengeSystem
import com.example.data.GameRun
import com.example.data.GuestProfileStore
import com.example.data.LeaderboardEntry
import com.example.data.LevelSystem
import com.example.data.MoonbatsRepository
import com.example.data.PendingRunSyncQueue
import com.example.data.RunSummary
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.game.SoundEngine
import com.example.ui.AppLanguage
import com.example.ui.AppStrings
import com.example.ui.ArenaScreen
import com.example.ui.AuthScreen
import com.example.ui.ContactUsScreen
import com.example.ui.GamePlayScreen
import com.example.ui.HomeScreen
import com.example.ui.HowToPlayScreen
import com.example.ui.LocalAppStrings
import com.example.ui.MainViewModel
import com.example.ui.MoonbatsLoadingOverlay
import com.example.ui.NotificationsScreen
import com.example.ui.RanksScreen
import com.example.ui.TrophiesScreen
import com.example.ui.appStrings
import com.example.ui.appStringsFor
import com.example.ui.signOutUser
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.MoonbatsTheme
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class AppTab(
    val labelRes: Int,
    val iconRes: Int?,
    val selectedIcon: ImageVector?,
    val unselectedIcon: ImageVector?,
    val testTag: String,
) {
    PLAY(R.string.nav_play, R.drawable.ic_ui_gamepad, null, null, "nav_play"),
    RANKS(R.string.nav_ranks, R.drawable.ic_ui_podium, null, null, "nav_ranks"),
    TROPHIES(R.string.nav_trophies, R.drawable.ic_ui_trophy, null, null, "nav_trophies"),
    ARENA(R.string.nav_arena, null, Icons.Rounded.Whatshot, Icons.Outlined.Whatshot, "nav_arena"),
    HOW_TO_PLAY(R.string.nav_how_to_play, R.drawable.ic_ui_help, null, null, "nav_how_to_play"),
    NOTIFICATIONS(R.string.nav_notifications, null, Icons.Rounded.Notifications, Icons.Outlined.Notifications, "nav_notifications"),
    CONTACT_US(R.string.nav_contact_us, null, Icons.Rounded.Email, Icons.Outlined.Email, "nav_contact_us"),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        setContent {
            MoonbatsTheme {
                MoonbatsAppRoot()
            }
        }
    }
}

@Composable
private fun MoonbatsAppRoot() {
    val context = LocalContext.current
    val guestStore = remember(context) { GuestProfileStore(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var isGuestMode by remember { mutableStateOf(guestStore.isGuestActive()) }
    var showAuthHowToPlay by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
            if (auth.currentUser != null) {
                guestStore.setGuestActive(false)
                isGuestMode = false
                showAuthHowToPlay = false
            }
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    when {
        user != null -> {
            key(user.uid) {
                AuthenticatedMoonbatsApp(
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName ?: user.email,
                )
            }
        }
        isGuestMode -> {
            GuestMoonbatsApp(
                guestStore = guestStore,
                onSwitchToAuth = {
                    guestStore.setGuestActive(false)
                    isGuestMode = false
                },
            )
        }
        showAuthHowToPlay -> {
            BackHandler { showAuthHowToPlay = false }
            val strings = appStringsFor(AppLanguage.fromCode(guestStore.loadProfile().languageCode))
            CompositionLocalProvider(LocalAppStrings provides strings) {
                val snackbarHostState = remember { SnackbarHostState() }
                MoonbatsNavigationShell(snackbarHostState = snackbarHostState) {
                    HowToPlayScreen(
                        onPlayClick = {
                            showAuthHowToPlay = false
                            guestStore.setGuestActive(true)
                            isGuestMode = true
                        },
                        onClose = { showAuthHowToPlay = false },
                        showPlayButton = false,
                    )
                }
            }
        }
        else -> {
            AuthScreen(
                onAuthSuccess = {
                    guestStore.setGuestActive(false)
                    isGuestMode = false
                    showAuthHowToPlay = false
                    currentUser = Firebase.auth.currentUser
                },
                onCreateGuestAccount = {
                    guestStore.setGuestActive(true)
                    isGuestMode = true
                },
                onOpenHowToPlay = { showAuthHowToPlay = true },
            )
        }
    }
}

@Composable
private fun GuestMoonbatsApp(
    guestStore: GuestProfileStore,
    onSwitchToAuth: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val soundEngine = remember(context) { SoundEngine(context.applicationContext) }
    val snackbarHostState = remember { SnackbarHostState() }
    val historyStore = remember(context) { ActivityHistoryStore(context) }

    var profile by remember { mutableStateOf(guestStore.loadProfile()) }
    var recentRuns by remember { mutableStateOf(guestStore.loadRecentRuns()) }
    var activityHistory by remember {
        mutableStateOf(historyStore.syncExistingRuns(GuestProfileStore.GUEST_UID, recentRuns))
    }
    var localAvatarPath by remember { mutableStateOf(guestStore.getLocalAvatarPath(GuestProfileStore.GUEST_UID)) }
    var lastSummary by remember { mutableStateOf<RunSummary?>(null) }
    var currentTab by remember { mutableStateOf(AppTab.PLAY) }
    var isPlaying by remember { mutableStateOf(false) }
    var soundVolume by remember { mutableStateOf(guestStore.getSoundVolume()) }
    var effectsVolume by remember { mutableStateOf(guestStore.getEffectsVolume()) }
    var showTutorialReplay by remember { mutableStateOf(false) }

    DisposableEffect(soundEngine) {
        onDispose { soundEngine.release() }
    }

    LaunchedEffect(soundVolume, effectsVolume) {
        soundEngine.soundVolume = soundVolume
        soundEngine.effectsVolume = effectsVolume
    }

    val dailyActivityHistory = remember(activityHistory) {
        historyStore.loadToday(GuestProfileStore.GUEST_UID)
    }

    val activeLanguage = AppLanguage.fromCode(profile.languageCode)
    val strings = appStringsFor(activeLanguage)
    val showMessage: (String) -> Unit = { message ->
        scope.launch { snackbarHostState.showSnackbar(message) }
    }

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
    if (isPlaying) {
        GamePlayScreen(
            skin = profile.skin,
            heartStock = profile.extraLives,
            shieldStock = profile.shieldCharges,
            magnetStock = profile.magnetLevel,
            doubleStock = profile.doubleScoreLevel,
            heartMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.HEART),
            shieldMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.SHIELD),
            magnetMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.MAGNET),
            doubleMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.DOUBLE_X2),
            soundEnabled = profile.soundEnabled,
            effectsEnabled = profile.effectsEnabled,
            soundVolume = soundVolume,
            effectsVolume = effectsVolume,
            activeChallenge = null,
            lastSummary = lastSummary,
            savingRun = false,
            soundEngine = soundEngine,
            onToggleSound = { enabled ->
                profile = guestStore.updateSoundEnabled(enabled)
            },
            onToggleEffects = { enabled ->
                profile = guestStore.updateEffectsEnabled(enabled)
            },
            onUseBoost = { type ->
                val updated = guestStore.useBoostCharge(profile, type)
                if (updated != null) {
                    profile = updated
                    true
                } else {
                    false
                }
            },
            onRunFinished = { score, blood, batFriends, bestCombo, dragonsSurvived, inversions, distance, runId ->
                val (updatedProfile, updatedRuns, summary) = guestStore.recordCompletedRun(
                    score = score,
                    blood = blood,
                    batFriends = batFriends,
                    bestCombo = bestCombo,
                    dragonsSurvived = dragonsSurvived,
                    inversions = inversions,
                    distance = distance,
                )
                profile = updatedProfile
                recentRuns = updatedRuns
                lastSummary = summary
                activityHistory = historyStore.record(
                    userId = GuestProfileStore.GUEST_UID,
                    type = ActivityType.FLIGHT_PLAYED,
                    title = "Last Game",
                    detail = "Score $score • ${distance}m • +$blood Blood",
                    id = "run_$runId",
                )
            },
            onPlayAgain = { lastSummary = null },
            onExitToMenu = {
                lastSummary = null
                isPlaying = false
            },
            coins = profile.coins,
            totalBlood = profile.totalBlood,
            highScore = profile.highScore,
            playerName = GuestProfileStore.DEFAULT_GUEST_NAME,
            avatarPreset = profile.avatarPreset,
            localAvatarPath = "",
            level = LevelSystem.progressFor(profile).level,
            unlockedAchievementIds = profile.unlockedAchievementIds,
            isGuestMode = true,
            guestFlightsCompleted = profile.totalRuns,
            onRequireSignIn = onSwitchToAuth,
            showTutorialOnStart = showTutorialReplay || !guestStore.isTutorialCompleted(GuestProfileStore.GUEST_UID),
            onTutorialCompleted = {
                showTutorialReplay = false
                guestStore.setTutorialCompleted(true, GuestProfileStore.GUEST_UID)
            },
            onReviveSpend = { useBlood, cost ->
                val updated = guestStore.spendForRevive(profile, useBlood, cost)
                if (updated != null) {
                    profile = updated
                    true
                } else {
                    false
                }
            },
            onOpenRanks = {
                lastSummary = null
                currentTab = AppTab.RANKS
                isPlaying = false
            },
            onOpenArena = {
                lastSummary = null
                currentTab = AppTab.ARENA
                isPlaying = false
            },
            onOpenTrophies = {
                lastSummary = null
                currentTab = AppTab.TROPHIES
                isPlaying = false
            },
        )
        return@CompositionLocalProvider
    }

    if (currentTab != AppTab.PLAY) {
        BackHandler { currentTab = AppTab.PLAY }
    }

    val guestLeaderboard = remember(profile) {
        val weekly = guestStore.loadWeeklyStats()
        val hasProgress = profile.totalRuns > 0L || profile.highScore > 0L || profile.totalBlood > 0L || profile.totalBatFriends > 0L ||
            weekly.gamesPlayed > 0L || weekly.skinsUnlocked > 0L || weekly.questsAchieved > 0L
        UiState.Success(
            if (!hasProgress) {
                emptyList()
            } else {
                listOf(
                    LeaderboardEntry(
                        id = GuestProfileStore.GUEST_UID,
                        userId = GuestProfileStore.GUEST_UID,
                        playerName = profile.displayName,
                        bestScore = profile.highScore,
                        totalBlood = profile.totalBlood,
                        totalBatFriends = profile.totalBatFriends,
                        skin = profile.selectedSkin,
                        avatarPreset = profile.avatarPreset,
                        level = LevelSystem.progressFor(profile).level,
                        weekKey = weekly.weekKey,
                        weeklyGamesPlayed = weekly.gamesPlayed,
                        weeklyHighScore = weekly.highScore,
                        weeklyCoins = weekly.coins,
                        weeklyBlood = weekly.blood,
                        weeklyBatFriends = weekly.batFriends,
                        weeklySkinsUnlocked = weekly.skinsUnlocked,
                        weeklyQuestsAchieved = weekly.questsAchieved,
                        weeklyLevel = weekly.weeklyLevel,
                    ),
                )
            },
        )
    }

    MoonbatsNavigationShell(
        snackbarHostState = snackbarHostState,
    ) {
        when (currentTab) {
            AppTab.PLAY -> HomeScreen(
                profile = profile,
                recentRuns = recentRuns,
                onPlayClick = {
                    lastSummary = null
                    isPlaying = true
                },
                onSelectSkin = { _ ->
                    showMessage("Sign in with Google to unlock and equip bat skins.")
                },
                onToggleSound = { enabled ->
                    profile = guestStore.updateSoundEnabled(enabled)
                },
                onToggleEffects = { enabled ->
                    profile = guestStore.updateEffectsEnabled(enabled)
                },
                soundVolume = soundVolume,
                effectsVolume = effectsVolume,
                onChangeSoundVolume = { vol ->
                    val saved = guestStore.setSoundVolume(vol)
                    soundVolume = saved
                    soundEngine.soundVolume = saved
                },
                onChangeEffectsVolume = { vol ->
                    val saved = guestStore.setEffectsVolume(vol)
                    effectsVolume = saved
                    soundEngine.effectsVolume = saved
                },
                onBuyBoost = { _ ->
                    showMessage("Sign in with Google to buy boosts.")
                },
                onOpenArena = { currentTab = AppTab.ARENA },
                onOpenRanks = { currentTab = AppTab.RANKS },
                onOpenTrophies = { currentTab = AppTab.TROPHIES },
                onOpenHowToPlay = { currentTab = AppTab.HOW_TO_PLAY },
                onSignOut = onSwitchToAuth,
                isGuest = true,
                userId = GuestProfileStore.GUEST_UID,
                localAvatarPath = "",
                onClaimRoulette = { reward ->
                    val updated = guestStore.claimDailyRoulette(
                        current = profile,
                        coinsBonus = reward.coinsBonus,
                        bloodBonus = reward.bloodBonus,
                        boostBonus = reward.boostBonus,
                        extraBoostBonuses = reward.extraBoostBonuses,
                    )
                    if (updated != null) {
                        profile = updated
                        showMessage(
                            if (reward.isBoomSurprise) {
                                "${strings.boomSurprise} +${reward.coinsBonus} ${strings.coins}, +${reward.bloodBonus} ${strings.totalBlood} & +1 Heart/Shield/Magnet!"
                            } else {
                                "${strings.youWon}: ${reward.label} ${reward.subLabel}!"
                            },
                        )
                    }
                },
                onUpdateProfile = { _, preset, _ ->
                    guestStore.setLocalAvatarPath("", GuestProfileStore.GUEST_UID)
                    localAvatarPath = ""
                    profile = guestStore.updateDisplayName(GuestProfileStore.DEFAULT_GUEST_NAME)
                    profile = guestStore.updateAvatarPreset(preset)
                    showMessage("Avatar updated!")
                },
                onChangeLanguage = { code ->
                    profile = guestStore.updateLanguage(code)
                },
                onClaimDailyChallenge = {
                    val today = BoostCalendar.todayKey()
                    val questDef = DailyChallengeSystem.challengesForDay(today).firstOrNull { it.slotKey == "q0" }
                    val updated = guestStore.claimDailyChallenge(profile, today)
                    if (updated != null) {
                        profile = updated
                        if (questDef != null) {
                            activityHistory = historyStore.record(
                                userId = GuestProfileStore.GUEST_UID,
                                type = ActivityType.QUEST_ACHIEVED,
                                title = "Quest Achieved: ${questDef.shortLabel()}",
                                detail = "+${questDef.rewardCoins} Coins • +${questDef.rewardBlood} Blood",
                                id = "quest_${today}_${questDef.slotKey}",
                            )
                        }
                        showMessage("Daily Quest claimed!")
                    } else {
                        showMessage("Complete today's objective first!")
                    }
                },
                onClaimDailyQuest = { slotKey ->
                    val today = BoostCalendar.todayKey()
                    val questDef = DailyChallengeSystem.challengesForDay(today).firstOrNull { it.slotKey == slotKey }
                    val updated = guestStore.claimDailyQuest(profile, slotKey, today)
                    if (updated != null) {
                        profile = updated
                        if (questDef != null) {
                            activityHistory = historyStore.record(
                                userId = GuestProfileStore.GUEST_UID,
                                type = ActivityType.QUEST_ACHIEVED,
                                title = "Quest Achieved: ${questDef.shortLabel()}",
                                detail = "+${questDef.rewardCoins} Coins • +${questDef.rewardBlood} Blood",
                                id = "quest_${today}_${questDef.slotKey}",
                            )
                        }
                        showMessage("Daily Quest claimed!")
                    } else {
                        showMessage("Complete this quest objective first!")
                    }
                },
                onReplayTutorial = {
                    showTutorialReplay = true
                    lastSummary = null
                    isPlaying = true
                },
                dailyActivityHistory = dailyActivityHistory,
                onOpenNotifications = { currentTab = AppTab.NOTIFICATIONS },
                onOpenContactUs = { currentTab = AppTab.CONTACT_US },
            )
            AppTab.RANKS -> RanksScreen(
                leaderboardState = guestLeaderboard,
                currentUserId = GuestProfileStore.GUEST_UID,
                localAvatarPath = localAvatarPath,
                onSwitchToGoogle = onSwitchToAuth,
                onClose = { currentTab = AppTab.PLAY },
            )
            AppTab.TROPHIES -> TrophiesScreen(
                profile = profile,
                onClose = { currentTab = AppTab.PLAY },
            )
            AppTab.ARENA -> ArenaScreen(
                profile = profile,
                currentUserId = GuestProfileStore.GUEST_UID,
                openChallengesState = UiState.Success(emptyList<BloodChallenge>()),
                myChallengesState = UiState.Success(emptyList<BloodChallenge>()),
                onPostChallenge = { _, _ -> onSwitchToAuth() },
                onAcceptChallenge = { onSwitchToAuth() },
                onDeleteChallenge = {},
                onSwitchToGoogle = onSwitchToAuth,
                onClose = { currentTab = AppTab.PLAY },
            )
            AppTab.HOW_TO_PLAY -> HowToPlayScreen(
                onPlayClick = {
                    currentTab = AppTab.PLAY
                    lastSummary = null
                    isPlaying = true
                },
                onClose = { currentTab = AppTab.PLAY },
            )
            AppTab.NOTIFICATIONS -> NotificationsScreen(
                entries = activityHistory,
                onClose = { currentTab = AppTab.PLAY },
            )
            AppTab.CONTACT_US -> ContactUsScreen(
                onClose = { currentTab = AppTab.PLAY },
            )
        }
    }
    }
}

@Composable
private fun AuthenticatedMoonbatsApp(
    currentUserId: String,
    initialDisplayName: String?,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val soundEngine = remember(context) { SoundEngine(context.applicationContext) }
    val snackbarHostState = remember { SnackbarHostState() }

    val guestStore = remember(context) { GuestProfileStore(context) }
    val historyStore = remember(context) { ActivityHistoryStore(context) }

    val viewModel: MainViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    repository = MoonbatsRepository(db),
                    currentUserId = currentUserId,
                    initialDisplayName = initialDisplayName,
                    syncQueue = PendingRunSyncQueue(app),
                )
            }
        },
    )

    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val runsState by viewModel.recentRunsState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val openChallengesState by viewModel.openChallengesState.collectAsStateWithLifecycle()
    val myChallengesState by viewModel.myChallengesState.collectAsStateWithLifecycle()
    val activeChallenge by viewModel.activeChallenge.collectAsStateWithLifecycle()
    val lastSummary by viewModel.lastRunSummary.collectAsStateWithLifecycle()
    val savingRun by viewModel.savingRun.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()
    val lastWeeklyPrizeAward by viewModel.lastWeeklyPrizeAward.collectAsStateWithLifecycle()
    val pendingSyncCount by viewModel.pendingSyncCount.collectAsStateWithLifecycle()
    val arenaActionInFlight by viewModel.arenaActionInFlight.collectAsStateWithLifecycle()
    val isProfileBootstrapped by viewModel.isProfileBootstrapped.collectAsStateWithLifecycle()
    var loadingTimedOut by remember(currentUserId) { mutableStateOf(false) }

    LaunchedEffect(currentUserId) {
        delay(4500L)
        loadingTimedOut = true
    }

    var currentTab by remember { mutableStateOf(AppTab.PLAY) }
    var isPlaying by remember { mutableStateOf(false) }
    var showTutorialReplay by remember { mutableStateOf(false) }
    var soundVolume by remember { mutableStateOf(guestStore.getSoundVolume()) }
    var effectsVolume by remember { mutableStateOf(guestStore.getEffectsVolume()) }

    DisposableEffect(soundEngine) {
        onDispose { soundEngine.release() }
    }

    // Automatically flush queued offline runs whenever connectivity returns
    DisposableEffect(context, viewModel) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                viewModel.retryPendingSync()
            }
        }
        runCatching { cm?.registerDefaultNetworkCallback(callback) }
        onDispose {
            runCatching { cm?.unregisterNetworkCallback(callback) }
        }
    }

    LaunchedEffect(soundVolume, effectsVolume) {
        soundEngine.soundVolume = soundVolume
        soundEngine.effectsVolume = effectsVolume
    }

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeStatusMessage()
        }
    }

    var localAvatarPath by remember(currentUserId) { mutableStateOf(guestStore.getLocalAvatarPath(currentUserId)) }
    val cloudRuns = (runsState as? UiState.Success)?.data.orEmpty()
    var activityHistory by remember(currentUserId) { mutableStateOf(historyStore.loadAll(currentUserId)) }
    LaunchedEffect(currentUserId, cloudRuns) {
        if (cloudRuns.isNotEmpty()) {
            activityHistory = historyStore.syncExistingRuns(currentUserId, cloudRuns)
        }
    }
    LaunchedEffect(lastWeeklyPrizeAward) {
        val award = lastWeeklyPrizeAward ?: return@LaunchedEffect
        activityHistory = historyStore.record(
            userId = currentUserId,
            type = ActivityType.QUEST_ACHIEVED,
            title = "#${award.rank} Player of the Week!",
            detail = award.prize.summaryText(),
            id = "weekly_prize_${award.weekKey}",
        )
        viewModel.consumeWeeklyPrizeAward()
    }
    val dailyActivityHistory = remember(activityHistory) {
        historyStore.loadToday(currentUserId)
    }

    val profile: UserProfile = remember(profileState, currentUserId, initialDisplayName) {
        val loaded = (profileState as? UiState.Success)?.data
        loaded ?: UserProfile(
            uid = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName?.substringBefore('@')?.take(28)?.ifBlank { "NightWing" }
                ?: "NightWing",
        )
    }

    val activeLanguage = AppLanguage.fromCode(profile.languageCode)
    val strings = appStringsFor(activeLanguage)

    CompositionLocalProvider(
        LocalAppStrings provides strings,
        LocalLayoutDirection provides if (activeLanguage.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr,
    ) {
    if (isPlaying) {
        GamePlayScreen(
            skin = profile.skin,
            heartStock = profile.extraLives,
            shieldStock = profile.shieldCharges,
            magnetStock = profile.magnetLevel,
            doubleStock = profile.doubleScoreLevel,
            heartMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.HEART),
            shieldMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.SHIELD),
            magnetMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.MAGNET),
            doubleMaxUsedToday = profile.isBoostMaxUsedToday(BoostType.DOUBLE_X2),
            soundEnabled = profile.soundEnabled,
            effectsEnabled = profile.effectsEnabled,
            soundVolume = soundVolume,
            effectsVolume = effectsVolume,
            activeChallenge = activeChallenge,
            lastSummary = lastSummary,
            savingRun = savingRun,
            soundEngine = soundEngine,
            onToggleSound = viewModel::toggleSound,
            onToggleEffects = viewModel::toggleEffects,
            onUseBoost = viewModel::useBoostInGame,
            onRunFinished = { score, blood, batFriends, bestCombo, dragonsSurvived, inversions, distance, runId ->
                viewModel.onRunFinished(score, blood, batFriends, bestCombo, dragonsSurvived, inversions, distance, runId)
                activityHistory = historyStore.record(
                    userId = currentUserId,
                    type = ActivityType.FLIGHT_PLAYED,
                    title = "Last Game",
                    detail = "Score $score • ${distance}m • +$blood Blood",
                    id = "run_$runId",
                )
            },
            onPlayAgain = {
                viewModel.clearLastSummary()
                viewModel.clearActiveChallenge()
            },
            onExitToMenu = {
                viewModel.clearLastSummary()
                viewModel.clearActiveChallenge()
                isPlaying = false
            },
            coins = profile.coins,
            totalBlood = profile.totalBlood,
            highScore = profile.highScore,
            playerName = profile.displayName,
            avatarPreset = profile.avatarPreset,
            localAvatarPath = localAvatarPath,
            level = LevelSystem.progressFor(profile).level,
            unlockedAchievementIds = profile.unlockedAchievementIds,
            isGuestMode = false,
            showTutorialOnStart = showTutorialReplay || !guestStore.isTutorialCompleted(currentUserId),
            onTutorialCompleted = {
                showTutorialReplay = false
                guestStore.setTutorialCompleted(true, currentUserId)
            },
            onReviveSpend = viewModel::spendForRevive,
            onOpenRanks = {
                viewModel.clearLastSummary()
                viewModel.clearActiveChallenge()
                currentTab = AppTab.RANKS
                isPlaying = false
            },
            onOpenArena = {
                viewModel.clearLastSummary()
                viewModel.clearActiveChallenge()
                currentTab = AppTab.ARENA
                isPlaying = false
            },
            onOpenTrophies = {
                viewModel.clearLastSummary()
                viewModel.clearActiveChallenge()
                currentTab = AppTab.TROPHIES
                isPlaying = false
            },
        )
        return@CompositionLocalProvider
    }

    if (currentTab != AppTab.PLAY) {
        BackHandler { currentTab = AppTab.PLAY }
    }

    MoonbatsNavigationShell(
        snackbarHostState = snackbarHostState,
    ) {
        when {
            profileState is UiState.Loading && !isProfileBootstrapped && !loadingTimedOut -> {
                MoonbatsLoadingOverlay(
                    skin = profile.skin,
                    modifier = Modifier.fillMaxSize(),
                )
            }
            else -> {
                when (currentTab) {
                    AppTab.PLAY -> HomeScreen(
                        profile = profile,
                        recentRuns = (runsState as? UiState.Success)?.data.orEmpty(),
                        onPlayClick = {
                            viewModel.clearActiveChallenge()
                            viewModel.clearLastSummary()
                            isPlaying = true
                        },
                        onSelectSkin = { skin ->
                            viewModel.selectSkin(skin) { unlocked ->
                                activityHistory = historyStore.record(
                                    userId = currentUserId,
                                    type = ActivityType.SKIN_UNLOCKED,
                                    title = "Bat Skin Unlocked: ${unlocked.title}",
                                    detail = unlocked.powerLabel,
                                    id = "skin_${unlocked.name}",
                                )
                            }
                        },
                        onToggleSound = viewModel::toggleSound,
                        onToggleEffects = viewModel::toggleEffects,
                        soundVolume = soundVolume,
                        effectsVolume = effectsVolume,
                        onChangeSoundVolume = { vol ->
                            val saved = guestStore.setSoundVolume(vol)
                            soundVolume = saved
                            soundEngine.soundVolume = saved
                        },
                        onChangeEffectsVolume = { vol ->
                            val saved = guestStore.setEffectsVolume(vol)
                            effectsVolume = saved
                            soundEngine.effectsVolume = saved
                        },
                        onBuyBoost = viewModel::buyBoost,
                        onOpenArena = { currentTab = AppTab.ARENA },
                        onOpenRanks = { currentTab = AppTab.RANKS },
                        onOpenTrophies = { currentTab = AppTab.TROPHIES },
                        onOpenHowToPlay = { currentTab = AppTab.HOW_TO_PLAY },
                        onSignOut = {
                            signOutUser(
                                credentialManager = credentialManager,
                                scope = scope,
                            )
                        },
                        userId = currentUserId,
                        localAvatarPath = localAvatarPath,
                        onClaimRoulette = viewModel::claimDailyRoulette,
                        onUpdateProfile = { newName, preset, photoPath ->
                            guestStore.setLocalAvatarPath(photoPath.orEmpty(), currentUserId)
                            localAvatarPath = photoPath.orEmpty()
                            viewModel.updateProfileInfo(newName, preset)
                        },
                        onChangeLanguage = viewModel::updateLanguage,
                        onClaimDailyChallenge = {
                            val today = BoostCalendar.todayKey()
                            viewModel.claimDailyQuest("q0") { def ->
                                activityHistory = historyStore.record(
                                    userId = currentUserId,
                                    type = ActivityType.QUEST_ACHIEVED,
                                    title = "Quest Achieved: ${def.shortLabel()}",
                                    detail = "+${def.rewardCoins} Coins • +${def.rewardBlood} Blood",
                                    id = "quest_${today}_${def.slotKey}",
                                )
                            }
                        },
                        onClaimDailyQuest = { slotKey ->
                            val today = BoostCalendar.todayKey()
                            viewModel.claimDailyQuest(slotKey) { def ->
                                activityHistory = historyStore.record(
                                    userId = currentUserId,
                                    type = ActivityType.QUEST_ACHIEVED,
                                    title = "Quest Achieved: ${def.shortLabel()}",
                                    detail = "+${def.rewardCoins} Coins • +${def.rewardBlood} Blood",
                                    id = "quest_${today}_${def.slotKey}",
                                )
                            }
                        },
                        onReplayTutorial = {
                            showTutorialReplay = true
                            viewModel.clearActiveChallenge()
                            viewModel.clearLastSummary()
                            isPlaying = true
                        },
                        dailyActivityHistory = dailyActivityHistory,
                        onOpenNotifications = { currentTab = AppTab.NOTIFICATIONS },
                        onOpenContactUs = { currentTab = AppTab.CONTACT_US },
                        pendingSyncCount = pendingSyncCount,
                        onRetrySync = viewModel::retryPendingSync,
                    )
                    AppTab.RANKS -> RanksScreen(
                        leaderboardState = leaderboardState,
                        currentUserId = currentUserId,
                        localAvatarPath = localAvatarPath,
                        onClose = { currentTab = AppTab.PLAY },
                    )
                    AppTab.TROPHIES -> TrophiesScreen(
                        profile = profile,
                        onClose = { currentTab = AppTab.PLAY },
                    )
                    AppTab.ARENA -> ArenaScreen(
                        profile = profile,
                        currentUserId = currentUserId,
                        openChallengesState = openChallengesState,
                        myChallengesState = myChallengesState,
                        onPostChallenge = viewModel::postChallenge,
                        onAcceptChallenge = { challenge ->
                            if (challenge.isAccepted && challenge.opponentId == currentUserId) {
                                currentTab = AppTab.PLAY
                                viewModel.startChallengeRun(challenge)
                                isPlaying = true
                            } else {
                                viewModel.acceptChallenge(challenge) {
                                    currentTab = AppTab.PLAY
                                    isPlaying = true
                                }
                            }
                        },
                        onDeleteChallenge = viewModel::deleteChallenge,
                        onClaimChallengeReward = { id -> viewModel.claimChallengeReward(id) },
                        actionInFlight = arenaActionInFlight,
                        onClose = { currentTab = AppTab.PLAY },
                    )
                    AppTab.HOW_TO_PLAY -> HowToPlayScreen(
                        onPlayClick = {
                            currentTab = AppTab.PLAY
                            viewModel.clearActiveChallenge()
                            viewModel.clearLastSummary()
                            isPlaying = true
                        },
                        onClose = { currentTab = AppTab.PLAY },
                    )
                    AppTab.NOTIFICATIONS -> NotificationsScreen(
                        entries = activityHistory,
                        onClose = { currentTab = AppTab.PLAY },
                    )
                    AppTab.CONTACT_US -> ContactUsScreen(
                        defaultEmail = Firebase.auth.currentUser?.email.orEmpty(),
                        onSubmitReport = viewModel::submitSupportTicket,
                        onClose = { currentTab = AppTab.PLAY },
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun MoonbatsNavigationShell(
    snackbarHostState: SnackbarHostState,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = VoidMidnight,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            content = content,
        )
    }
}
