package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.GroupAdd
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.MusicOff
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import kotlinx.coroutines.delay
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.BatSkin
import com.example.data.BatSkinPower
import com.example.data.BloodChallenge
import com.example.data.BoostType
import com.example.data.PendingRun
import com.example.data.RunSummary
import com.example.data.SyncStatus
import com.example.game.GameEngine
import com.example.game.GameEvent
import com.example.game.GamePhase
import com.example.game.GameSnapshot
import com.example.game.MoonbatsGameCanvas
import com.example.game.SoundEngine
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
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

@Composable
fun GamePlayScreen(
    skin: BatSkin,
    heartStock: Int = 0,
    shieldStock: Int = 0,
    magnetStock: Int = 0,
    doubleStock: Int = 0,
    heartMaxUsedToday: Boolean = false,
    shieldMaxUsedToday: Boolean = false,
    magnetMaxUsedToday: Boolean = false,
    doubleMaxUsedToday: Boolean = false,
    soundEnabled: Boolean,
    effectsEnabled: Boolean = true,
    soundVolume: Float = 1f,
    effectsVolume: Float = 1f,
    activeChallenge: BloodChallenge?,
    lastSummary: RunSummary?,
    savingRun: Boolean,
    soundEngine: SoundEngine,
    onToggleSound: (Boolean) -> Unit,
    onToggleEffects: (Boolean) -> Unit = {},
    onUseBoost: (BoostType) -> Boolean = { false },
    onRunFinished: (
        score: Long,
        blood: Long,
        batFriends: Long,
        bestCombo: Long,
        dragonsSurvived: Long,
        inversions: Long,
        distance: Long,
        runId: String,
    ) -> Unit,
    onPlayAgain: () -> Unit,
    onExitToMenu: () -> Unit,
    coins: Long = 0L,
    totalBlood: Long = 0L,
    highScore: Long = 0L,
    playerName: String = "NightWing",
    avatarPreset: String = "",
    localAvatarPath: String = "",
    level: Int = 1,
    unlockedAchievementIds: List<String> = emptyList(),
    isGuestMode: Boolean = false,
    guestFlightsCompleted: Long = 0L,
    onRequireSignIn: () -> Unit = onExitToMenu,
    showTutorialOnStart: Boolean = false,
    onTutorialCompleted: () -> Unit = {},
    startWithPiranhaTest: Boolean = false,
    onConsumePiranhaTest: () -> Unit = {},
    startWithFallingSpikeTest: Boolean = false,
    onConsumeFallingSpikeTest: () -> Unit = {},
    onReviveSpend: (useBlood: Boolean, cost: Long) -> Boolean = { _, _ -> false },
    onOpenRanks: () -> Unit = onExitToMenu,
    onOpenArena: () -> Unit = onExitToMenu,
    onOpenTrophies: () -> Unit = onExitToMenu,
    modifier: Modifier = Modifier,
) {
    val strings = appStrings()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val haptics = LocalHapticFeedback.current
    val engine = remember {
        GameEngine().apply {
            when {
                startWithFallingSpikeTest -> prepareFallingSpikeTest(skin)
                startWithPiranhaTest -> preparePiranhaPlantTest(skin)
                else -> reset(skin)
            }
        }
    }
    var renderTick by remember { mutableIntStateOf(0) }
    var snapshot by remember { mutableStateOf(engine.snapshot()) }
    var currentRunId by remember { mutableStateOf(PendingRun.newRunId()) }
    var reportedRunOver by remember { mutableStateOf(false) }
    var hasRevivedThisRun by remember { mutableStateOf(false) }
    var isPiranhaTestRun by remember { mutableStateOf(startWithPiranhaTest) }
    var isFallingSpikeTestRun by remember { mutableStateOf(startWithFallingSpikeTest) }
    var showTutorialOverlay by remember(showTutorialOnStart, startWithPiranhaTest, startWithFallingSpikeTest) {
        mutableStateOf(showTutorialOnStart && !startWithPiranhaTest && !startWithFallingSpikeTest)
    }
    var showGuestSignInDialog by remember { mutableStateOf(false) }

    LaunchedEffect(startWithPiranhaTest) {
        if (startWithPiranhaTest) {
            showTutorialOverlay = false
            isPiranhaTestRun = true
            isFallingSpikeTestRun = false
            engine.preparePiranhaPlantTest(skin)
            snapshot = engine.snapshot()
            onConsumePiranhaTest()
        }
    }

    LaunchedEffect(startWithFallingSpikeTest) {
        if (startWithFallingSpikeTest) {
            showTutorialOverlay = false
            isFallingSpikeTestRun = true
            isPiranhaTestRun = false
            engine.prepareFallingSpikeTest(skin)
            snapshot = engine.snapshot()
            onConsumeFallingSpikeTest()
        }
    }

    val commitRunIfNeeded: () -> Unit = {
        val snap = engine.snapshot()
        if (!reportedRunOver && snap.phase == GamePhase.GAME_OVER) {
            reportedRunOver = true
            onRunFinished(
                snap.score,
                snap.blood,
                snap.batFriends,
                snap.bestCombo,
                snap.dragonsSurvived,
                snap.inversions,
                snap.distance,
                currentRunId,
            )
        }
    }

    LaunchedEffect(snapshot.phase, isGuestMode) {
        if (snapshot.phase == GamePhase.GAME_OVER && isGuestMode) {
            commitRunIfNeeded()
            showGuestSignInDialog = true
        }
    }

    // Pause simulation and audio safely whenever app backgrounds, locks, or is interrupted
    DisposableEffect(lifecycleOwner, engine, soundEngine) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE, Lifecycle.Event.ON_STOP -> {
                    if (engine.phase == GamePhase.PLAYING) {
                        engine.pause()
                        snapshot = engine.snapshot()
                    }
                    soundEngine.pauseAll()
                }
                Lifecycle.Event.ON_RESUME -> {
                    if (effectsEnabled && engine.phase == GamePhase.READY) {
                        soundEngine.startHorrorMusic()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            soundEngine.stopHorrorMusic()
        }
    }

    LaunchedEffect(skin) {
        engine.setActiveSkin(skin)
        if (engine.phase == GamePhase.READY) {
            engine.reset(skin)
            snapshot = engine.snapshot()
        }
    }

    LaunchedEffect(soundEnabled, effectsEnabled, soundVolume, effectsVolume) {
        soundEngine.enabled = soundEnabled
        soundEngine.effectsEnabled = effectsEnabled
        soundEngine.soundVolume = soundVolume
        soundEngine.effectsVolume = effectsVolume
        if (!effectsEnabled) {
            soundEngine.stopHorrorMusic()
        }
    }

    LaunchedEffect(snapshot.phase, effectsEnabled) {
        if ((snapshot.phase == GamePhase.READY || snapshot.phase == GamePhase.PLAYING) && effectsEnabled) {
            soundEngine.startHorrorMusic()
        } else {
            soundEngine.stopHorrorMusic()
        }
    }

    DisposableEffect(soundEngine) {
        onDispose {
            soundEngine.stopHorrorMusic()
        }
    }

    // Intercept system back cleanly
    BackHandler {
        when (engine.phase) {
            GamePhase.PLAYING -> engine.pause()
            GamePhase.PAUSED -> {
                engine.forceEndRun()
                commitRunIfNeeded()
                onExitToMenu()
            }
            GamePhase.GAME_OVER -> {
                commitRunIfNeeded()
                onExitToMenu()
            }
            else -> onExitToMenu()
        }
    }

    // 60fps simulation loop
    LaunchedEffect(engine) {
        var lastNanos = withFrameNanos { it }
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.045f)
            lastNanos = now

            if (!showTutorialOverlay) {
                engine.step(dt)
            }
            renderTick++

            val events = engine.consumeEvents()
            events.forEach { ev ->
                when (ev) {
                    GameEvent.FLAP_NORMAL -> soundEngine.playFlap(false)
                    GameEvent.FLAP_INVERTED -> soundEngine.playFlap(true)
                    GameEvent.COIN_PICKUP -> {
                        soundEngine.playCoin(engine.doubleScoreTimer > 0f)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    GameEvent.BLOOD_PICKUP -> {
                        soundEngine.playBlood(if (engine.doubleScoreTimer > 0f) 2 else 1)
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    GameEvent.FRIEND_RESCUED -> {
                        soundEngine.playFriend()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.HEART_PICKUP -> {
                        soundEngine.playHeartPickup()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.SHIELD_PICKUP -> soundEngine.playShield()
                    GameEvent.SHIELD_BREAK -> {
                        soundEngine.playInvert()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.GRAVITY_FLIP -> {
                        soundEngine.playInvert()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.THUNDER -> soundEngine.playThunder()
                    GameEvent.DRAGON_ENTER -> soundEngine.playDragonRoar()
                    GameEvent.BAT_SWARM -> soundEngine.playBatSwarm()
                    GameEvent.ULTRA_WAVE -> {
                        soundEngine.playUltraWave()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.SPIDER_DROP -> soundEngine.playSpiderDrop()
                    GameEvent.PIRANHA_SNAP -> {
                        soundEngine.playPiranhaSnap()
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    GameEvent.SPIKE_FALL -> soundEngine.playSpikeFall()
                    GameEvent.SPIKE_IMPACT -> {
                        soundEngine.playSpikeImpact()
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    }
                    GameEvent.DARK_STORM -> soundEngine.playDarkStorm()
                    GameEvent.HIT -> {
                        soundEngine.playHit()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.GAME_OVER -> {
                        soundEngine.playGameOver()
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    }
                    GameEvent.RUN_STARTED -> Unit
                }
            }

            if (renderTick % 2 == 0 || events.isNotEmpty()) {
                val snap = engine.snapshot()
                snapshot = snap
                val canOfferRevive = !isGuestMode && activeChallenge == null && !hasRevivedThisRun
                if (snap.phase == GamePhase.GAME_OVER && !reportedRunOver && !canOfferRevive) {
                    reportedRunOver = true
                    onRunFinished(
                        snap.score,
                        snap.blood,
                        snap.batFriends,
                        snap.bestCombo,
                        snap.dragonsSurvived,
                        snap.inversions,
                        snap.distance,
                        currentRunId,
                    )
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(VoidMidnight)
            .pointerInput(engine) {
                detectTapGestures(
                    onPress = {
                        if (!showTutorialOverlay && (engine.phase == GamePhase.READY || engine.phase == GamePhase.PLAYING)) {
                            engine.onTap()
                            snapshot = engine.snapshot()
                        }
                    },
                )
            }
            .testTag("game_canvas_area"),
    ) {
        MoonbatsGameCanvas(
            engine = engine,
            renderTick = renderTick,
            skin = skin,
            modifier = Modifier.fillMaxSize(),
        )

        // Top HUD matching Image 3 (Bat Coin score + Blood Orb, 3 mint hearts center, white Pause right)
        GameHudOverlay(
            snapshot = snapshot,
            skin = skin,
            activeChallenge = activeChallenge,
            onPause = {
                engine.pause()
                snapshot = engine.snapshot()
            },
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp),
        )

        // Bottom bar: the 4 power-up bubbles + the larger in-game Energy Ultra-Wave recharging bottle (1x per game)
        if (snapshot.phase == GamePhase.PLAYING || snapshot.phase == GamePhase.READY) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = 12.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InGameBoostButton(
                    iconRes = R.drawable.ic_heart_plus,
                    count = heartStock,
                    maxUsedToday = heartMaxUsedToday,
                    accentColor = Color(0xFFFF3B82),
                    enabled = snapshot.phase == GamePhase.PLAYING && heartStock > 0 && !heartMaxUsedToday,
                    contentDescription = "Use Heart+ boost ($heartStock left)",
                    testTag = "ingame_use_heart",
                    onClick = {
                        if (onUseBoost(BoostType.HEART)) {
                            engine.activateHeartBoost()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            snapshot = engine.snapshot()
                        }
                    },
                )
                InGameBoostButton(
                    iconRes = R.drawable.ic_shield_plus,
                    count = shieldStock,
                    maxUsedToday = shieldMaxUsedToday,
                    accentColor = Color(0xFF00D4FF),
                    enabled = snapshot.phase == GamePhase.PLAYING && shieldStock > 0 && !shieldMaxUsedToday,
                    contentDescription = "Use Shield+ boost ($shieldStock left)",
                    testTag = "ingame_use_shield",
                    onClick = {
                        if (onUseBoost(BoostType.SHIELD)) {
                            engine.activateShieldBoost()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            snapshot = engine.snapshot()
                        }
                    },
                )
                EnergyBottleButton(
                    charge = snapshot.energyCharge,
                    usesThisRun = snapshot.energyUsesThisRun,
                    enabled = snapshot.phase == GamePhase.PLAYING && snapshot.energyCharge >= 1f,
                    onClick = {
                        if (engine.activateEnergyUltraWave()) {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            snapshot = engine.snapshot()
                        }
                    },
                )
                InGameBoostButton(
                    iconRes = R.drawable.ic_magnet_plus,
                    count = magnetStock,
                    maxUsedToday = magnetMaxUsedToday,
                    accentColor = Color(0xFFBA55FF),
                    enabled = snapshot.phase == GamePhase.PLAYING && magnetStock > 0 && !magnetMaxUsedToday,
                    contentDescription = "Use Magnet+ boost ($magnetStock left)",
                    testTag = "ingame_use_magnet",
                    onClick = {
                        if (onUseBoost(BoostType.MAGNET)) {
                            engine.activateMagnetBoost()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            snapshot = engine.snapshot()
                        }
                    },
                )
                InGameBoostButton(
                    iconRes = R.drawable.ic_double_x2,
                    count = doubleStock,
                    maxUsedToday = doubleMaxUsedToday,
                    accentColor = Color(0xFF39D353),
                    enabled = snapshot.phase == GamePhase.PLAYING && doubleStock > 0 && !doubleMaxUsedToday,
                    contentDescription = "Use x2 Points boost ($doubleStock left)",
                    testTag = "ingame_use_double",
                    onClick = {
                        if (onUseBoost(BoostType.DOUBLE_X2)) {
                            engine.activateDoubleScoreBoost()
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            snapshot = engine.snapshot()
                        }
                    },
                )
            }
        }

        // Event banner (UPSIDE DOWN / DRAGON INCOMING)
        AnimatedVisibility(
            visible = snapshot.bannerText != null && snapshot.phase == GamePhase.PLAYING,
            enter = fadeIn() + scaleIn(initialScale = 0.85f),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 86.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (snapshot.dragonActive) BloodCrimson.copy(alpha = 0.9f) else StormViolet.copy(alpha = 0.9f),
                modifier = Modifier.border(1.dp, MoonSilver.copy(alpha = 0.55f), RoundedCornerShape(20.dp)),
            ) {
                Text(
                    text = snapshot.bannerText.orEmpty(),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MoonSilver,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 8.dp),
                    letterSpacing = 1.6.sp,
                )
            }
        }

        // Ready prompt overlay
        AnimatedVisibility(
            visible = snapshot.phase == GamePhase.READY,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.align(Alignment.Center).padding(top = 140.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (activeChallenge != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = BloodCrimson.copy(alpha = 0.88f),
                        modifier = Modifier.padding(bottom = 12.dp),
                    ) {
                        Text(
                            text = "Beat ${activeChallenge.creatorName}'s ${activeChallenge.creatorScore} for ${activeChallenge.wagerBlood} Blood",
                            style = MaterialTheme.typography.labelLarge,
                            color = MoonSilver,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = VoidMidnight.copy(alpha = 0.72f),
                    modifier = Modifier.border(1.5.dp, StormVioletLight.copy(alpha = 0.65f), RoundedCornerShape(24.dp)),
                ) {
                    Text(
                        text = strings.tapToFlap,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MoonSilver,
                        modifier = Modifier.padding(horizontal = 28.dp, vertical = 12.dp),
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = strings.flipPortalHint,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = VoidMidnight,
                )
            }
        }

        // Pause Overlay matching reference design & play page colors
        if (snapshot.phase == GamePhase.PAUSED) {
            PauseOverlay(
                soundEnabled = soundEnabled,
                effectsEnabled = effectsEnabled,
                onResume = {
                    engine.resume()
                    snapshot = engine.snapshot()
                },
                onToggleSound = { onToggleSound(!soundEnabled) },
                onToggleEffects = { onToggleEffects(!effectsEnabled) },
                onHome = {
                    engine.forceEndRun()
                    commitRunIfNeeded()
                    onExitToMenu()
                },
            )
        }

        // Game Over Summary Overlay matching reference design & play page colors
        if (snapshot.phase == GamePhase.GAME_OVER) {
            val reviveAvailable = !isGuestMode && activeChallenge == null && !hasRevivedThisRun && !reportedRunOver
            GameOverOverlay(
                snapshot = snapshot,
                coins = coins,
                totalBlood = totalBlood,
                highScore = highScore,
                summary = lastSummary,
                savingRun = savingRun,
                reviveAvailable = reviveAvailable,
                isGuestMode = isGuestMode,
                onShareScore = {
                    shareMoonbatsScore(
                        context = context,
                        playerName = playerName,
                        score = snapshot.score,
                        personalBest = maxOf(highScore, snapshot.score),
                        coinsCollected = snapshot.score,
                        bloodCollected = snapshot.blood,
                        isNewBest = lastSummary?.isNewBest == true || snapshot.score > highScore,
                        avatarPreset = avatarPreset,
                        localAvatarPath = localAvatarPath,
                        level = level,
                        unlockedAchievementIds = (unlockedAchievementIds + lastSummary?.newlyUnlocked.orEmpty().map { it.id }).distinct(),
                    )
                },
                onRevive = { useBlood, cost ->
                    if (reviveAvailable && onReviveSpend(useBlood, cost) && engine.reviveWithHeart()) {
                        hasRevivedThisRun = true
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        snapshot = engine.snapshot()
                    }
                },
                onPlayAgain = {
                    commitRunIfNeeded()
                    showGuestSignInDialog = false
                    currentRunId = PendingRun.newRunId()
                    reportedRunOver = false
                    hasRevivedThisRun = false
                    onPlayAgain()
                    when {
                        isFallingSpikeTestRun -> engine.prepareFallingSpikeTest(skin)
                        isPiranhaTestRun -> engine.preparePiranhaPlantTest(skin)
                        else -> engine.reset(skin)
                    }
                    snapshot = engine.snapshot()
                },
                onOpenRanks = {
                    commitRunIfNeeded()
                    onOpenRanks()
                },
                onOpenArena = {
                    commitRunIfNeeded()
                    onOpenArena()
                },
                onOpenTrophies = {
                    commitRunIfNeeded()
                    onOpenTrophies()
                },
                onExitToMenu = {
                    commitRunIfNeeded()
                    onExitToMenu()
                },
            )
        }

        // First-time or replayed short interactive 4-step tutorial
        if (showTutorialOverlay && snapshot.phase == GamePhase.READY) {
            InteractiveTutorialOverlay(
                skin = skin,
                onFinish = {
                    showTutorialOverlay = false
                    onTutorialCompleted()
                },
                modifier = Modifier.zIndex(20f),
            )
        }

        if (showGuestSignInDialog) {
            GuestSignInRequiredDialog(
                onSignInClick = {
                    showGuestSignInDialog = false
                    commitRunIfNeeded()
                    onRequireSignIn()
                },
                onDismiss = {
                    showGuestSignInDialog = false
                },
                dismissLabel = "CLOSE",
            )
        }
    }
}

@Composable
private fun GameHudOverlay(
    snapshot: GameSnapshot,
    skin: BatSkin,
    activeChallenge: BloodChallenge?,
    onPause: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = appStrings()
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Left: Bat Coin score (yellow) + Blood Orb counter (red) matching Image 3
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BatCoinIcon(modifier = Modifier.size(28.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${snapshot.score}",
                        style = MaterialTheme.typography.headlineLarge,
                        color = RelicGold,
                        fontWeight = FontWeight.Bold,
                    )
                    if (snapshot.doubleScoreSecondsLeft > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "x2",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF69F0AE),
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BloodOrbHudIcon(modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${snapshot.blood}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = BloodBright,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Center: mint-cyan hearts (base 3 + purchased Heart+ upgrades) + small distance chronometer
            val compactHearts = snapshot.maxLives > 4
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 6.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compactHearts) 3.dp else 6.dp),
                ) {
                    repeat(snapshot.maxLives) { idx ->
                        val alive = idx < snapshot.lives
                        MintHeartIcon(
                            filled = alive,
                            modifier = Modifier.size(
                                width = if (compactHearts) 22.dp else 30.dp,
                                height = if (compactHearts) 20.dp else 27.dp,
                            ),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF0A1B1F).copy(alpha = 0.62f))
                        .border(0.7.dp, MoonSilver.copy(alpha = 0.25f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 6.dp, vertical = 1.dp)
                        .testTag("hud_distance_meter"),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_hud_distance),
                        contentDescription = "Distance flown",
                        tint = MoonSilver.copy(alpha = 0.92f),
                        modifier = Modifier.size(12.dp),
                    )
                    Text(
                        text = "${snapshot.distance}m",
                        fontFamily = BarlowCondensedFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.5.sp,
                        lineHeight = 11.sp,
                        color = Color.White,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }

            // Right: Crisp white Pause button (48dp touch target; sound toggle lives in Pause menu)
            IconButton(
                onClick = onPause,
                modifier = Modifier.testTag("hud_pause_button"),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_ui_pause),
                    contentDescription = "Pause game",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
        }

        // Active power-up chips centered directly under the 3 hearts; max 3 per row, extras wrap underneath
        val activeChips = buildList<@Composable () -> Unit> {
            if (skin.power != BatSkinPower.NONE) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0A1B1F).copy(alpha = 0.85f),
                        modifier = Modifier.border(1.dp, skin.auraColor.copy(alpha = 0.72f), RoundedCornerShape(10.dp)),
                    ) {
                        Text(
                            text = skin.powerLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = skin.auraColor,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            if (snapshot.hasShield) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF0B3A54).copy(alpha = 0.88f),
                        modifier = Modifier.border(1.dp, Color(0xFF00D4FF).copy(alpha = 0.72f), RoundedCornerShape(10.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_shield_bubble),
                                contentDescription = "Active shield",
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (snapshot.shieldCharges > 1) "x${snapshot.shieldCharges}" else "SHIELD",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            if (snapshot.magnetActive) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF4A148C).copy(alpha = 0.88f),
                        modifier = Modifier.border(1.dp, Color(0xFFCE93D8).copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_magnet_plus),
                                contentDescription = "Magnet boost active",
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "MAG ${snapshot.magnetSecondsLeft}s",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            if (snapshot.doubleScoreSecondsLeft > 0) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF1B5E20).copy(alpha = 0.9f),
                        modifier = Modifier.border(1.dp, Color(0xFF69F0AE).copy(alpha = 0.7f), RoundedCornerShape(10.dp)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_double_x2),
                                contentDescription = "Double score active",
                                modifier = Modifier.size(13.dp),
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "x2 ${snapshot.doubleScoreSecondsLeft}s",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            if (snapshot.isUpsideDown) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = StormViolet.copy(alpha = 0.85f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = null, tint = MoonSilver, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(2.dp))
                            Text(
                                text = strings.upsideDown,
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 10.sp,
                                color = MoonSilver,
                                maxLines = 1,
                                softWrap = false,
                            )
                        }
                    }
                }
            }
            if (activeChallenge != null) {
                add {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = BloodCrimson.copy(alpha = 0.78f),
                    ) {
                        Text(
                            text = "Target: ${activeChallenge.creatorScore}",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = MoonSilver,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
        if (activeChips.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                activeChips.chunked(3).forEach { rowChips ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        rowChips.forEach { chip -> chip() }
                    }
                }
            }
        }
    }
}

@Composable
private fun HudStatBadge(icon: androidx.compose.ui.graphics.vector.ImageVector, value: String, tint: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = VoidMidnight.copy(alpha = 0.6f),
        modifier = Modifier.border(1.dp, CavernOutline.copy(alpha = 0.65f), RoundedCornerShape(14.dp)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(value, style = MaterialTheme.typography.labelLarge, color = MoonSilver)
        }
    }
}

@Composable
private fun PauseOverlay(
    soundEnabled: Boolean,
    effectsEnabled: Boolean,
    onResume: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleEffects: () -> Unit,
    onHome: () -> Unit,
) {
    val strings = appStrings()
    // Match Game Over overlay background palette
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidMidnight.copy(alpha = 0.74f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .padding(horizontal = 28.dp)
                .widthIn(max = 310.dp)
                .fillMaxWidth(),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Surface(
                shape = RoundedCornerShape(30.dp),
                color = CavernIndigo.copy(alpha = 0.94f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 28.dp)
                    .border(1.dp, MoonSilver.copy(alpha = 0.08f), RoundedCornerShape(30.dp)),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    // Compact Home icon in top-left corner (48dp touch target)
                    IconButton(
                        onClick = onHome,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .testTag("end_run_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Home,
                            contentDescription = strings.mainMenu,
                            tint = Color.White.copy(alpha = 0.90f),
                            modifier = Modifier.size(24.dp),
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 26.dp, bottom = 52.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = strings.pauseTitle,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 40.sp,
                            letterSpacing = 2.sp,
                            color = StormViolet,
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            // Small button 1: Music note emoji toggle (horror music) matching Play page circles
                            Surface(
                                shape = CircleShape,
                                color = if (effectsEnabled) CavernSlate else CavernSlate.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .size(56.dp)
                                    .border(
                                        1.dp,
                                        if (effectsEnabled) MoonSilver.copy(alpha = 0.16f) else MoonSilver.copy(alpha = 0.08f),
                                        CircleShape,
                                    )
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleEffects)
                                    .testTag("pause_effects_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (effectsEnabled) Icons.Rounded.MusicNote else Icons.Rounded.MusicOff,
                                        contentDescription = if (effectsEnabled) strings.soundEffectsMusic else "Music off",
                                        tint = if (effectsEnabled) Color.White else MoonMuted,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }

                            // Middle circle Play button: solid white circle with dark triangle icon
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .zIndex(1f)
                                    .size(92.dp)
                                    .border(2.dp, Color.White, CircleShape)
                                    .clip(CircleShape)
                                    .clickable(onClick = onResume)
                                    .testTag("pause_play_circle_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_ui_play),
                                        contentDescription = strings.continueAction,
                                        tint = VoidMidnight,
                                        modifier = Modifier
                                            .size(40.dp)
                                            .padding(start = 4.dp),
                                    )
                                }
                            }

                            // Small button 2: Game Sound toggle matching Play page circles
                            Surface(
                                shape = CircleShape,
                                color = if (soundEnabled) CavernSlate else CavernSlate.copy(alpha = 0.45f),
                                modifier = Modifier
                                    .size(56.dp)
                                    .border(
                                        1.dp,
                                        if (soundEnabled) MoonSilver.copy(alpha = 0.16f) else MoonSilver.copy(alpha = 0.08f),
                                        CircleShape,
                                    )
                                    .clip(CircleShape)
                                    .clickable(onClick = onToggleSound)
                                    .testTag("pause_sound_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(
                                            id = if (soundEnabled) R.drawable.ic_ui_sound_on else R.drawable.ic_ui_sound_off,
                                        ),
                                        contentDescription = if (soundEnabled) strings.soundLabel else "Muted",
                                        tint = if (soundEnabled) Color.White else MoonMuted,
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Straddling icy mint-cyan beveled CONTINUE button matching Play page PLAY button
            Box(
                modifier = Modifier
                    .width(204.dp)
                    .height(60.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(StormVioletDark)
                    .clickable(onClick = onResume)
                    .testTag("resume_button"),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StormViolet),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = strings.continueAction,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontStyle = FontStyle.Italic,
                        fontSize = 26.sp,
                        letterSpacing = 2.sp,
                        color = VoidMidnight,
                    )
                }
            }
        }
    }
}

private const val REVIVE_COIN_COST = 150L
private const val REVIVE_BLOOD_COST = 15L

@Composable
private fun GameOverOverlay(
    snapshot: GameSnapshot,
    coins: Long,
    totalBlood: Long,
    highScore: Long,
    summary: RunSummary?,
    savingRun: Boolean,
    reviveAvailable: Boolean,
    isGuestMode: Boolean = false,
    onShareScore: () -> Unit = {},
    onRevive: (useBlood: Boolean, cost: Long) -> Unit,
    onPlayAgain: () -> Unit,
    onOpenRanks: () -> Unit,
    onOpenArena: () -> Unit,
    onOpenTrophies: () -> Unit,
    onExitToMenu: () -> Unit,
) {
    val strings = appStrings()
    val runBloodLabel = strings.bloodCollected
    val bestScoreLabel = strings.bestScoreLabel
    val isNewBestLocal = summary?.isNewBest == true || snapshot.score > highScore
    var reviveSecondsLeft by remember(reviveAvailable) { mutableIntStateOf(if (reviveAvailable) 10 else 0) }
    LaunchedEffect(reviveAvailable) {
        if (reviveAvailable) {
            reviveSecondsLeft = 10
            while (reviveSecondsLeft > 0) {
                delay(1000L)
                reviveSecondsLeft--
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(VoidMidnight.copy(alpha = 0.74f))
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 310.dp)
                    .fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = CavernIndigo.copy(alpha = 0.94f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp)
                        .border(1.dp, MoonSilver.copy(alpha = 0.08f), RoundedCornerShape(30.dp)),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 28.dp, bottom = 52.dp, start = 20.dp, end = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Text(
                            text = strings.gameOverTitle,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Normal,
                            fontSize = 40.sp,
                            letterSpacing = 2.5.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center,
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Last-game Blood row (matching coins from this run only)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            BloodDropIcon(modifier = Modifier.size(38.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${snapshot.blood}",
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 44.sp,
                                lineHeight = 44.sp,
                                color = MoonSilver,
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = runBloodLabel,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 1.4.sp,
                            color = StormViolet,
                        )

                        Spacer(modifier = Modifier.height(22.dp))

                        // Score / Coin row
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            BatCoinIcon(modifier = Modifier.size(38.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${snapshot.score}",
                                fontFamily = BarlowCondensedFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 44.sp,
                                lineHeight = 44.sp,
                                color = MoonSilver,
                                maxLines = 1,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        val displayBest = maxOf(highScore, snapshot.score)
                        Text(
                            text = "$bestScoreLabel  $displayBest",
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            letterSpacing = 1.sp,
                            color = StormViolet,
                            maxLines = 1,
                        )
                        if (isNewBestLocal) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = strings.newHighScore.uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = RelicGold,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        // Arena Challenge outcome (only when playing a duel)
                        if (summary?.challengeId != null && summary.challengeWon != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            val won = summary.challengeWon
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (won) ShieldEmerald.copy(alpha = 0.18f) else BloodCrimson.copy(alpha = 0.22f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(
                                        1.dp,
                                        if (won) ShieldEmerald else BloodBright,
                                        RoundedCornerShape(12.dp),
                                    ),
                            ) {
                                Text(
                                    text = if (won) {
                                        "Duel WON! +${summary.challengeWager} Blood"
                                    } else {
                                        "Missed ${summary.challengeOpponentName}'s ${summary.challengeTargetScore}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MoonSilver,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }

                        if (savingRun) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                    color = StormVioletLight,
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.syncingScore,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MoonMuted,
                                )
                            }
                        } else if (summary != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            val effectiveStatus = if (isGuestMode) SyncStatus.LOCAL_ONLY else summary.syncStatus
                            val (syncIcon, syncLabel, syncTint) = when (effectiveStatus) {
                                SyncStatus.SYNCED -> Triple(Icons.Rounded.CloudDone, strings.syncSynced, ShieldEmerald)
                                SyncStatus.PENDING_SYNC -> Triple(Icons.Rounded.CloudSync, strings.syncPending, RelicGold)
                                SyncStatus.LOCAL_ONLY -> Triple(Icons.Rounded.CloudOff, strings.syncLocalOnly, MoonMuted)
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.testTag("gameover_sync_status"),
                            ) {
                                Icon(
                                    imageVector = syncIcon,
                                    contentDescription = syncLabel,
                                    tint = syncTint,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = syncLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = syncTint,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(22.dp))

                        // 3 circular dark shortcut buttons (locked/closed in guest mode)
                        val shortcutsEnabled = !isGuestMode
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = CavernSlate.copy(alpha = if (shortcutsEnabled) 1f else 0.42f),
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = shortcutsEnabled, onClick = onOpenRanks)
                                    .testTag("gameover_ranks_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_ui_podium),
                                        contentDescription = "Leaderboards",
                                        tint = Color.White.copy(alpha = if (shortcutsEnabled) 1f else 0.40f),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CavernSlate.copy(alpha = if (shortcutsEnabled) 1f else 0.42f),
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = shortcutsEnabled, onClick = onOpenArena)
                                    .testTag("gameover_arena_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.GroupAdd,
                                        contentDescription = "Blood Arena",
                                        tint = Color.White.copy(alpha = if (shortcutsEnabled) 1f else 0.40f),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = CavernSlate.copy(alpha = if (shortcutsEnabled) 1f else 0.42f),
                                modifier = Modifier
                                    .size(58.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = shortcutsEnabled, onClick = onOpenTrophies)
                                    .testTag("gameover_trophies_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_ui_trophy),
                                        contentDescription = "Trophies",
                                        tint = Color.White.copy(alpha = if (shortcutsEnabled) 1f else 0.40f),
                                        modifier = Modifier.size(26.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                // Straddling icy mint-cyan beveled MAIN MENU button matching PLAY button
                Box(
                    modifier = Modifier
                        .width(214.dp)
                        .height(60.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(StormVioletDark)
                        .clickable(onClick = onExitToMenu)
                        .testTag("menu_button"),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(StormViolet),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = strings.mainMenu,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 24.sp,
                            letterSpacing = 1.8.sp,
                            color = VoidMidnight,
                        )
                    }
                }
            }

            // Translucent timed REVIVE rectangle between MAIN MENU and FLY AGAIN / SHARE (visible for 10s only)
            AnimatedVisibility(
                visible = reviveAvailable && reviveSecondsLeft > 0,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                val canCoinRevive = coins >= REVIVE_COIN_COST
                val canBloodRevive = totalBlood >= REVIVE_BLOOD_COST
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFF0A1B1F).copy(alpha = 0.54f),
                        modifier = Modifier
                            .widthIn(max = 264.dp)
                            .fillMaxWidth()
                            .border(1.dp, Color.White.copy(alpha = 0.24f), RoundedCornerShape(16.dp))
                            .testTag("revive_timer_container"),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(
                                    text = strings.reviveTitle,
                                    fontFamily = ArcadeDisplayFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.6.sp,
                                    color = Color.White,
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = "Revive countdown",
                                        tint = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.size(12.dp),
                                    )
                                    Text(
                                        text = "${reviveSecondsLeft}s",
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = if (reviveSecondsLeft <= 3) BloodBright else Color.White,
                                        modifier = Modifier.testTag("revive_timer_text"),
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = canCoinRevive) {
                                            onRevive(false, REVIVE_COIN_COST)
                                        }
                                        .testTag("revive_coins_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (canCoinRevive) RelicGold.copy(alpha = 0.18f)
                                                else CavernSlate.copy(alpha = 0.48f),
                                            )
                                            .border(
                                                1.dp,
                                                if (canCoinRevive) RelicGold.copy(alpha = 0.85f)
                                                else MoonSilver.copy(alpha = 0.16f),
                                                RoundedCornerShape(10.dp),
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        BatCoinIcon(modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "$REVIVE_COIN_COST",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = if (canCoinRevive) RelicGold else MoonMuted,
                                            maxLines = 1,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clickable(enabled = canBloodRevive) {
                                            onRevive(true, REVIVE_BLOOD_COST)
                                        }
                                        .testTag("revive_blood_button"),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (canBloodRevive) BloodCrimson.copy(alpha = 0.28f)
                                                else CavernSlate.copy(alpha = 0.48f),
                                            )
                                            .border(
                                                1.dp,
                                                if (canBloodRevive) BloodBright.copy(alpha = 0.88f)
                                                else MoonSilver.copy(alpha = 0.16f),
                                                RoundedCornerShape(10.dp),
                                            ),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                    ) {
                                        BloodDropIcon(modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "$REVIVE_BLOOD_COST",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp,
                                            color = if (canBloodRevive) BloodBright else MoonMuted,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Quick RETRY + SHARE SCORE row sitting cleanly below
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .height(48.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(CavernIndigo.copy(alpha = 0.84f))
                        .border(1.dp, StormViolet.copy(alpha = 0.48f), RoundedCornerShape(24.dp))
                        .clickable(onClick = onPlayAgain)
                        .padding(horizontal = 18.dp)
                        .testTag("fly_again_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ui_replay),
                        contentDescription = strings.retryQuick,
                        tint = StormViolet,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = strings.retryQuick,
                        fontFamily = ArcadeDisplayFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        letterSpacing = 1.4.sp,
                        color = StormViolet,
                    )
                }
                if (!isGuestMode) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(CavernIndigo.copy(alpha = 0.84f))
                            .border(1.dp, Color.White.copy(alpha = 0.72f), RoundedCornerShape(24.dp))
                            .clickable(onClick = onShareScore)
                            .padding(horizontal = 16.dp)
                            .testTag("gameover_share_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = strings.shareScore,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strings.shareScore,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            letterSpacing = 1.sp,
                            color = Color.White,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InGameBoostButton(
    iconRes: Int,
    count: Int,
    maxUsedToday: Boolean,
    accentColor: Color,
    enabled: Boolean,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit,
) {
    val activeAlpha = if (enabled) 1f else if (count > 0 && !maxUsedToday) 0.62f else 0.42f
    val badgeValue = if (maxUsedToday) 0 else count.coerceIn(0, 99)
    val badgeBg = when {
        maxUsedToday || badgeValue == 0 -> Color(0xFF45525A)
        else -> Color(0xFFFF3040)
    }
    Box(
        modifier = Modifier
            .size(58.dp)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .border(1.2.dp, accentColor.copy(alpha = if (enabled) 0.55f else 0.25f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = contentDescription,
                alpha = activeAlpha,
                modifier = Modifier.size(48.dp),
            )
        }
        Surface(
            shape = CircleShape,
            color = badgeBg,
            shadowElevation = 4.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = 3.dp, y = (-3).dp)
                .size(23.dp)
                .border(1.5.dp, Color(0xFF0A1B1F), CircleShape),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "$badgeValue",
                    fontFamily = BarlowCondensedFontFamily,
                    fontSize = 13.sp,
                    lineHeight = 13.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Larger in-game-only Energy Ultra-Wave bottle button (cannot be bought in the Store).
 * Fills vertically from 0% to 100% as you fly/collect coins & blood; recharges repeatedly,
 * fast the first time and progressively slower on subsequent charges.
 */
@Composable
private fun EnergyBottleButton(
    charge: Float,
    usesThisRun: Int,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    val clamped = charge.coerceIn(0f, 1f)
    val isReady = clamped >= 1f
    val infiniteTransition = rememberInfiniteTransition(label = "energy_ready_pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "energy_pulse_scale",
    )
    val pulseGlow by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 620, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "energy_pulse_glow",
    )
    val borderColor = when {
        isReady -> Color(0xFFFFE042)
        else -> Color(0xFFFFB703).copy(alpha = 0.55f)
    }
    Box(
        modifier = Modifier
            .size(72.dp)
            .scale(if (isReady) pulseScale else 1f)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag("ingame_use_energy"),
        contentAlignment = Alignment.Center,
    ) {
        if (isReady) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFFE042).copy(alpha = pulseGlow * 0.28f))
                    .border(2.dp, Color(0xFFFFE042).copy(alpha = pulseGlow), CircleShape),
            )
        }
        // Bottle container with vertical liquid fill overlay from bottom -> top
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(Color(0xFF0F1B20).copy(alpha = 0.90f))
                .border(
                    width = if (isReady) 3.dp else 2.dp,
                    color = borderColor,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            // Recharging yellow energy liquid level rising inside the bottle
            if (clamped > 0f) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(68.dp * clamped)
                        .background(
                            color = if (isReady) Color(0xFFFFD60A).copy(alpha = 0.45f)
                            else Color(0xFFFFC107).copy(alpha = 0.34f),
                        ),
                )
            }
            Image(
                painter = painterResource(id = R.drawable.ic_energy_bolt),
                contentDescription = "Energy ultra-wave ${(clamped * 100).toInt()} percent charged",
                alpha = if (isReady) 1f else 0.48f + clamped * 0.42f,
                modifier = Modifier.size(60.dp),
            )
        }
        // Compact percentage or READY indicator badge cleanly tucked at bottom
        Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isReady) Color(0xFFFFB703) else Color(0xFF0A1B1F),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .offset(y = 6.dp)
                .border(1.dp, borderColor.copy(alpha = 0.85f), RoundedCornerShape(8.dp)),
        ) {
            Text(
                text = if (isReady) "GO!" else "${(clamped * 100).toInt()}%",
                fontFamily = BarlowCondensedFontFamily,
                fontSize = 11.sp,
                lineHeight = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isReady) Color(0xFF1A1200) else Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                maxLines = 1,
            )
        }
    }
}
