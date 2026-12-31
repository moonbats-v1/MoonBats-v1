package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.data.BatSkin
import com.example.data.BatSkinPower
import com.example.ui.theme.BloodBright
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StormVioletLight
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/**
 * Pure Kotlin 60fps arcade cave-flyer simulation engine for MOONBATS - Upside Down.
 * Logical vertical height is always 1000f; logical width scales with viewport aspect ratio.
 */
class GameEngine {
    val logicalHeight = 1000f
    var logicalWidth = 562f
        private set

    var phase: GamePhase = GamePhase.READY
        private set

    // Player bat physics
    var batX = 138f
    var batY = 470f
    var batVy = 0f
    var batRadius = 19f
    var wingPhase = 0f
    var flapImpulseVisual = 0f
    var isUpsideDown = false
        private set
    var cameraFlipBlend = 0f // 0 = normal, 1 = inverted visual cue
        private set
    var activeSkin: BatSkin = BatSkin.OBSIDIAN
        private set
    var maxLives = 3
        private set
    var lives = 3
        private set
    var shieldHitsLeft = 0
        private set
    var magnetTimer = 0f
        private set
    var doubleScoreTimer = 0f
        private set
    var energyCharge = 0f
        private set
    var energyUsesThisRun = 0
        private set
    var hasShield = false
        private set
    var invulnTimer = 0f
        private set
    var hitFlash = 0f
        private set
    var shakeTimer = 0f
        private set
    var shakeIntensity = 0f
        private set

    // Scoring & stats
    var score = 0.0
        private set
    var bloodCollected = 0L
        private set
    var batFriendsRescued = 0L
        private set
    var combo = 0
        private set
    var comboTimer = 0f
        private set
    var bestCombo = 0L
        private set
    var dragonsSurvived = 0L
        private set
    var inversions = 0L
        private set
    var distanceMeters = 0.0
        private set
    var runTime = 0f
        private set

    // Environment & effects
    var worldScroll = 0f
        private set
    var thunderFlash = 0f
        private set
    var currentBiome: CaveBiome = CaveBiome.MOSS_SHROOM
        private set
    var biomeBlend: Float = 0f // 0 = MOSS_SHROOM, 1 = MONO_MIST, 2 = STORM_EMBER
        private set
    var targetBiomeBlend: Float = 0f
        private set
    var cavernDarkness: Float = 0f // 0 = normal bright cavern, ~0.68 = dark atmospheric eclipse
        private set
    var windStrength: Float = 0f // 0 = calm air, 1 = fierce windstorm gusts
        private set
    private var nextBiomeTime = 16f
    private var nextDarkWaveTime = 11f
    private var darkWaveRemaining = 0f
    private var nextSurpriseTime = 7.5f
    val surpriseEvent = SurpriseEventState()
    val swarmBats = mutableListOf<SwarmBat>()
    val fallingSpores = mutableListOf<FallingSpore>()
    var nextBackgroundLightning = 3.2f
    var nextStormHazardDist = 240.0
    var nextInvertScore = 260.0
    var nextDragonDist = 440.0
    var deathSequenceTimer = 0f
        private set
    val isDying: Boolean get() = deathSequenceTimer > 0f
    var bannerText: String? = null
        private set
    var bannerTimer = 0f
        private set
    var renderTick = 0
        private set

    // Entities
    val pillars = mutableListOf<CavePillar>()
    val coinOrbs = mutableListOf<CoinOrb>()
    val bloodDrops = mutableListOf<BloodDrop>()
    val friendOrbs = mutableListOf<BatFriendOrb>()
    val heartOrbs = mutableListOf<ExtraHeartOrb>()
    val shieldOrbs = mutableListOf<ShieldOrb>()
    val portals = mutableListOf<GravityPortal>()
    val lightningStrikes = mutableListOf<LightningStrike>()
    val fireballs = mutableListOf<Fireball>()
    val particles = mutableListOf<Particle>()
    val popups = mutableListOf<FloatingPopup>()
    val trail = ArrayDeque<CompanionTrail>()
    val motes = mutableListOf<StarMote>()
    val caveSpiders = mutableListOf<CaveSpider>()
    val piranhaPlants = mutableListOf<PiranhaPlant>()
    val fallingSpikes = mutableListOf<FallingSpike>()
    val bgBats = mutableListOf<BgBat>()
    val darkCaves = mutableListOf<DarkCaveEntrance>()
    val groundSwords = mutableListOf<GroundSwordRelic>()
    val ultraWaves = mutableListOf<UltraWaveEffect>()
    val dragon = DragonState()

    private var nextSpiderTime = 5.5f
    private var nextPlantTime = 4.5f
    private var nextFallingSpikeTime = 3.2f
    private var nextSwordTime = 7.5f
    private var piranhaSnapCooldown = 0f
    private var rockfallActiveTimer = 0f
    private var nextRockfallTimer = 6.5f
    private var nextId = 1L
    private var spawnDistanceAccum = 0f
    private var pillarsSpawned = 0
    private var lastObstacleType: CaveObstacleType? = null
    private val pendingEvents = mutableListOf<GameEvent>()

    init {
        seedMotes()
        seedBgBats()
    }

    private fun seedBgBats() {
        bgBats.clear()
        // A light, atmospheric flock of little bats flying randomly across the background
        repeat(5) { i ->
            val depthT = Random.nextFloat() // 0 = tiny distant bat, 1 = closer dark bat
            bgBats.add(
                BgBat(
                    id = nextId++,
                    x = (i * 180f + Random.nextFloat() * 140f) % (logicalWidth.coerceAtLeast(560f) + 280f),
                    y = 120f + Random.nextFloat() * 720f,
                    speed = 28f + depthT * 74f + Random.nextFloat() * 24f,
                    scale = 0.16f + depthT * 0.19f,
                    phase = Random.nextFloat() * 6.28f,
                    isHanging = false,
                    waveAmp = 22f + Random.nextFloat() * 48f,
                    waveFreq = 2.4f + Random.nextFloat() * 3.6f,
                    flapRate = 8.4f + Random.nextFloat() * 5.2f,
                    alpha = 0.34f + depthT * 0.42f,
                    driftY = (Random.nextFloat() - 0.5f) * 30f,
                ),
            )
        }
        // Subtle hanging upside-down bats along the cave ceiling
        repeat(3) { i ->
            bgBats.add(
                BgBat(
                    id = nextId++,
                    x = 120f + i * 280f + Random.nextFloat() * 90f,
                    y = 54f + Random.nextFloat() * 22f,
                    speed = 0.48f,
                    scale = 0.24f + Random.nextFloat() * 0.12f,
                    phase = Random.nextFloat() * 6.28f,
                    isHanging = true,
                    alpha = 0.78f,
                ),
            )
        }
    }

    private fun seedMotes() {
        motes.clear()
        // Start parked above ceiling so rocks fall time-by-time in bursts, not continuously all game
        repeat(24) {
            motes.add(
                StarMote(
                    x = Random.nextFloat() * 900f,
                    y = -130f - Random.nextFloat() * 120f,
                    size = 4.2f + Random.nextFloat() * 6.8f,
                    speedFactor = 0.16f + Random.nextFloat() * 0.32f,
                    alpha = 0.58f + Random.nextFloat() * 0.36f,
                    crimson = Random.nextFloat() < 0.22f,
                    vy = 115f + Random.nextFloat() * 175f,
                    rotation = Random.nextFloat() * 360f,
                    rotSpeed = (if (Random.nextBoolean()) 1f else -1f) * (65f + Random.nextFloat() * 145f),
                    shapeSeed = Random.nextFloat() * 100f,
                ),
            )
        }
    }

    fun updateViewport(widthPx: Float, heightPx: Float) {
        if (widthPx > 0f && heightPx > 0f) {
            val aspect = (widthPx / heightPx).coerceIn(0.42f, 2.2f)
            logicalWidth = (aspect * logicalHeight).coerceIn(420f, 1400f)
            batX = (logicalWidth * 0.20f).coerceIn(92f, 215f)
        }
    }

    fun setActiveSkin(skin: BatSkin) {
        activeSkin = skin
    }

    fun reset(skin: BatSkin = activeSkin) {
        activeSkin = skin
        phase = GamePhase.READY
        batX = (logicalWidth * 0.20f).coerceIn(92f, 215f)
        batY = logicalHeight * 0.48f
        batVy = 0f
        wingPhase = 0f
        flapImpulseVisual = 0f
        isUpsideDown = false
        cameraFlipBlend = 0f
        val extraStartHeart = skin.power == BatSkinPower.EXTRA_HEART || skin.power == BatSkinPower.ROYAL_AURA
        val startShield = skin.power == BatSkinPower.START_SHIELD || skin.power == BatSkinPower.SPEED_SHIELD
        maxLives = if (extraStartHeart) 4 else 3
        lives = maxLives
        shieldHitsLeft = if (startShield) 1 else 0
        hasShield = startShield
        magnetTimer = 0f
        doubleScoreTimer = 0f
        energyCharge = 0f
        energyUsesThisRun = 0
        invulnTimer = 0f
        hitFlash = 0f
        shakeTimer = 0f
        shakeIntensity = 0f

        score = 0.0
        bloodCollected = 0L
        batFriendsRescued = 0L
        combo = 0
        comboTimer = 0f
        bestCombo = 0L
        dragonsSurvived = 0L
        inversions = 0L
        distanceMeters = 0.0
        runTime = 0f
        worldScroll = 0f
        thunderFlash = 0f
        currentBiome = if (Random.nextBoolean()) CaveBiome.MOSS_SHROOM else CaveBiome.MONO_MIST
        targetBiomeBlend = currentBiome.ordinal.toFloat()
        biomeBlend = targetBiomeBlend
        cavernDarkness = 0f
        windStrength = 0f
        nextBiomeTime = 14f + Random.nextFloat() * 6f
        nextDarkWaveTime = 9f + Random.nextFloat() * 5f
        darkWaveRemaining = 0f
        nextSurpriseTime = 6.5f + Random.nextFloat() * 3f
        surpriseEvent.type = SurpriseEventType.NONE
        surpriseEvent.timer = 0f
        surpriseEvent.duration = 0f
        swarmBats.clear()
        fallingSpores.clear()
        nextBackgroundLightning = 2.8f
        nextStormHazardDist = 18.0
        nextInvertScore = 12.0
        nextDragonDist = 16.0
        deathSequenceTimer = 0f
        bannerText = null
        bannerTimer = 0f
        spawnDistanceAccum = 0f
        pillarsSpawned = 0
        lastObstacleType = null

        pillars.clear()
        coinOrbs.clear()
        bloodDrops.clear()
        friendOrbs.clear()
        heartOrbs.clear()
        shieldOrbs.clear()
        portals.clear()
        lightningStrikes.clear()
        fireballs.clear()
        particles.clear()
        popups.clear()
        trail.clear()
        caveSpiders.clear()
        piranhaPlants.clear()
        fallingSpikes.clear()
        darkCaves.clear()
        groundSwords.clear()
        ultraWaves.clear()
        nextSpiderTime = 5.0f + Random.nextFloat() * 2.5f
        nextPlantTime = 3.2f + Random.nextFloat() * 2.0f
        nextFallingSpikeTime = 2.4f + Random.nextFloat() * 1.8f
        nextSwordTime = 7.5f + Random.nextFloat() * 4.5f
        rockfallActiveTimer = 0f
        nextRockfallTimer = 6.0f + Random.nextFloat() * 3.0f
        pendingEvents.clear()

        dragon.active = false
        dragon.enterProgress = 0f
        dragon.mouthCharge = 0f

        // Pre-seed inviting starter coins
        val startX = batX + 190f
        coinOrbs.add(CoinOrb(nextId++, startX, batY - 18f, 0f))
        coinOrbs.add(CoinOrb(nextId++, startX + 100f, batY - 34f, 1.1f))
        coinOrbs.add(CoinOrb(nextId++, startX + 200f, batY - 14f, 2.2f))
        seedMotes()
        seedBgBats()
    }

    fun consumeEvents(): List<GameEvent> {
        if (pendingEvents.isEmpty()) return emptyList()
        val copy = pendingEvents.toList()
        pendingEvents.clear()
        return copy
    }

    fun onTap() {
        if (isDying) return
        when (phase) {
            GamePhase.READY -> {
                phase = GamePhase.PLAYING
                pendingEvents.add(GameEvent.RUN_STARTED)
                activateSkinBoostOnStart()
                flap()
            }
            GamePhase.PLAYING -> flap()
            else -> Unit
        }
    }

    /** Second-chance revive after Game Over: grants 1 heart, brief invulnerability, and clears immediate hazards. */
    fun reviveWithHeart(): Boolean {
        if (phase != GamePhase.GAME_OVER) return false
        phase = GamePhase.PLAYING
        deathSequenceTimer = 0f
        lives = 1
        invulnTimer = 2.4f
        batY = (logicalHeight * 0.5f)
        batVy = if (isUpsideDown) -140f else -190f
        hitFlash = 0f
        shakeTimer = 0f
        fireballs.clear()
        caveSpiders.forEach { it.scaredUp = true }
        piranhaPlants.forEach { it.retreating = true }
        fallingSpikes.clear()
        // Push away any pillar directly overlapping the bat so revive never kills instantly
        pillars.removeAll { p ->
            p.x + p.width > batX - 90f && p.x < batX + 190f
        }
        spawnBurst(batX, batY, ShieldEmerald, 24)
        showBanner("SECOND CHANCE!")
        popups.add(FloatingPopup(batX, batY - 34f, "REVIVED!", ShieldEmerald))
        pendingEvents.add(GameEvent.HEART_PICKUP)
        return true
    }

    /** Jumps directly past 1500m and spawns an active Piranha Plant so the player can preview it live. */
    fun preparePiranhaPlantTest(skin: BatSkin = activeSkin) {
        reset(skin)
        phase = GamePhase.PLAYING
        distanceMeters = PIRANHA_PLANT_DISTANCE + 5.0
        batY = logicalHeight * 0.45f
        batVy = -160f
        pillars.clear()
        caveSpiders.clear()
        fallingSpikes.clear()
        nextPlantTime = 2.6f
        piranhaPlants.add(
            PiranhaPlant(
                id = nextId++,
                x = logicalWidth * 0.78f,
                baseY = logicalHeight - 18f,
                maxRiseHeight = 320f,
                scale = 1.48f,
                timer = 0.75f,
                currentRise = 230f,
            ),
        )
        pendingEvents.add(GameEvent.PIRANHA_SNAP)
        showBanner("PIRANHA PLANT TEST!")
    }

    /** Jumps directly past 2500m and drops a pair of falling stalactite spikes so the player can preview them live. */
    fun prepareFallingSpikeTest(skin: BatSkin = activeSkin) {
        reset(skin)
        phase = GamePhase.PLAYING
        distanceMeters = FALLING_SPIKE_DISTANCE + 5.0
        batY = logicalHeight * 0.56f
        batVy = -140f
        pillars.clear()
        caveSpiders.clear()
        piranhaPlants.clear()
        fallingSpikes.clear()
        nextFallingSpikeTime = 2.2f
        fallingSpikes.add(
            FallingSpike(
                id = nextId++,
                x = logicalWidth * 0.60f,
                y = 32f,
                scale = 0.96f,
                warnTimer = 0.45f,
            ),
        )
        fallingSpikes.add(
            FallingSpike(
                id = nextId++,
                x = logicalWidth * 0.80f,
                y = 32f,
                scale = 0.84f,
                warnTimer = 0.82f,
            ),
        )
        showBanner("FALLING SPIKES TEST!")
    }

    private fun activateSkinBoostOnStart() {
        if (activeSkin.power == BatSkinPower.NONE) return
        spawnBurst(batX, batY, activeSkin.auraColor, 18)
        showBanner("${activeSkin.title.uppercase()}: ${activeSkin.powerLabel.uppercase()}")
        popups.add(
            FloatingPopup(
                x = batX + 12f,
                y = batY - 38f,
                text = activeSkin.powerLabel.uppercase(),
                color = activeSkin.auraColor,
            ),
        )
    }

    private fun energyRechargeScale(): Float = when (energyUsesThisRun) {
        0 -> 1.0f   // 1st charge: fast (~10s passive)
        1 -> 0.48f  // 2nd charge: slower (~21s passive)
        2 -> 0.24f  // 3rd charge: even slower (~42s passive)
        else -> 0.13f // 4th+ charge: very slow
    }

    private fun flap() {
        val impulse = if (isUpsideDown) FLAP_IMPULSE else -FLAP_IMPULSE
        batVy = impulse
        flapImpulseVisual = 1f
        wingPhase = 0f
        pendingEvents.add(if (isUpsideDown) GameEvent.FLAP_INVERTED else GameEvent.FLAP_NORMAL)
        repeat(5) {
            particles.add(
                Particle(
                    x = batX - 10f,
                    y = batY + (if (isUpsideDown) -14f else 14f),
                    vx = -90f - Random.nextFloat() * 120f,
                    vy = (Random.nextFloat() - 0.5f) * 140f,
                    life = 0.28f + Random.nextFloat() * 0.16f,
                    maxLife = 0.44f,
                    size = 4f + Random.nextFloat() * 4f,
                    color = if (isUpsideDown) StormVioletLight else MoonSilver,
                ),
            )
        }
    }

    fun activateHeartBoost() {
        if (phase != GamePhase.PLAYING) return
        lives++
        if (lives > maxLives) maxLives = lives.coerceAtMost(6)
        spawnBurst(batX, batY, Color(0xFFFF3B82), 16)
        popups.add(FloatingPopup(batX, batY - 24f, "+1 HEART", Color(0xFFFF3B82)))
        pendingEvents.add(GameEvent.SHIELD_PICKUP)
    }

    fun activateShieldBoost() {
        if (phase != GamePhase.PLAYING) return
        shieldHitsLeft = (shieldHitsLeft + 1).coerceAtMost(3)
        hasShield = true
        spawnBurst(batX, batY, Color(0xFF00D4FF), 18)
        popups.add(FloatingPopup(batX, batY - 24f, "SHIELD +1", Color(0xFF00D4FF)))
        pendingEvents.add(GameEvent.SHIELD_PICKUP)
    }

    fun activateMagnetBoost() {
        if (phase != GamePhase.PLAYING) return
        magnetTimer = (magnetTimer + 15f).coerceAtMost(45f)
        spawnBurst(batX, batY, Color(0xFFBA55FF), 18)
        popups.add(FloatingPopup(batX, batY - 24f, "MAGNET ON!", Color(0xFFBA55FF)))
        pendingEvents.add(GameEvent.SHIELD_PICKUP)
    }

    fun activateDoubleScoreBoost() {
        if (phase != GamePhase.PLAYING) return
        val extraSec = if (activeSkin.power == BatSkinPower.X2_EXTEND) 10f else 0f
        doubleScoreTimer = (doubleScoreTimer + 20f + extraSec).coerceAtMost(60f)
        spawnBurst(batX, batY, Color(0xFF39D353), 18)
        popups.add(FloatingPopup(batX, batY - 24f, "x2 ACTIVE!", Color(0xFF39D353)))
        pendingEvents.add(GameEvent.SHIELD_PICKUP)
    }

    /** Repeatable sonic ultra-wave attack launched from the bat once the energy bottle reaches 100%. Each recharge gets slower. */
    fun activateEnergyUltraWave(): Boolean {
        if (phase != GamePhase.PLAYING || energyCharge < 1f) return false
        energyUsesThisRun++
        energyCharge = 0f
        ultraWaves.add(UltraWaveEffect(id = nextId++, originX = batX, originY = batY))
        pendingEvents.add(GameEvent.ULTRA_WAVE)
        triggerShake(0.42f, 14f)
        spawnBurst(batX, batY, Color(0xFFFFE042), 28)

        // Shatter all incoming fireballs in the cavern
        if (fireballs.isNotEmpty()) {
            fireballs.forEach { fb ->
                spawnBurst(fb.x, fb.y, Color(0xFF56F0FF), 12)
            }
            fireballs.clear()
        }

        // Scare descending cave spiders back up, retreat plants underground, and shatter falling spikes
        caveSpiders.forEach { it.scaredUp = true }
        piranhaPlants.forEach { it.retreating = true }
        if (fallingSpikes.isNotEmpty()) {
            fallingSpikes.forEach { fs ->
                spawnBurst(fs.x, fs.y + 40f * fs.scale, Color(0xFF56F0FF), 10)
            }
            fallingSpikes.clear()
        }

        // Blast & banish the active dragon immediately!
        if (dragon.active) {
            dragon.mouthCharge = 0f
            dragon.shotsRemaining = 0
            dragon.timeRemaining = dragon.timeRemaining.coerceAtMost(0.85f)
            dragonsSurvived++
            bloodCollected += 1L
            score += 2.0
            spawnBurst(logicalWidth - 130f, dragon.y, Color(0xFFFFE042), 30)
            showBanner("DRAGON BLASTED!")
            popups.add(FloatingPopup(batX + 24f, batY - 34f, "ULTRA-WAVE!", Color(0xFFFFE042)))
        } else {
            showBanner("ULTRA-WAVE!")
            popups.add(FloatingPopup(batX + 20f, batY - 30f, "ULTRA-WAVE!", Color(0xFF56F0FF)))
        }
        return true
    }

    fun pause() {
        if (phase == GamePhase.PLAYING) {
            phase = GamePhase.PAUSED
        }
    }

    fun resume() {
        if (phase == GamePhase.PAUSED) {
            phase = GamePhase.PLAYING
        }
    }

    fun forceEndRun() {
        if (phase == GamePhase.PLAYING || phase == GamePhase.PAUSED) {
            phase = GamePhase.GAME_OVER
            pendingEvents.add(GameEvent.GAME_OVER)
        }
    }

    fun step(rawDt: Float) {
        val dt = rawDt.coerceIn(0f, 0.045f)
        renderTick++

        // Slow-motion dramatic crash sequence before transitioning to GAME_OVER
        if (deathSequenceTimer > 0f) {
            deathSequenceTimer = (deathSequenceTimer - dt).coerceAtLeast(0f)
            val slowDt = dt * 0.26f
            thunderFlash = (thunderFlash - slowDt * 2.8f).coerceAtLeast(0f)
            hitFlash = (hitFlash - dt * 1.4f).coerceAtLeast(0f)
            if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
            updateParticles(slowDt)
            updatePopups(slowDt)
            updateMotes(slowDt, currentScrollSpeed())
            if (deathSequenceTimer <= 0f) {
                phase = GamePhase.GAME_OVER
                pendingEvents.add(GameEvent.GAME_OVER)
            }
            return
        }

        // Update ambient motes & visual timers even on READY
        thunderFlash = (thunderFlash - dt * 2.8f).coerceAtLeast(0f)
        hitFlash = (hitFlash - dt * 2.8f).coerceAtLeast(0f)
        flapImpulseVisual = (flapImpulseVisual - dt * 4.5f).coerceAtLeast(0f)
        if (shakeTimer > 0f) shakeTimer = (shakeTimer - dt).coerceAtLeast(0f)
        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerText = null
        }

        val targetFlip = if (isUpsideDown) 1f else 0f
        cameraFlipBlend += (targetFlip - cameraFlipBlend) * (dt * 6.5f).coerceAtMost(1f)

        when (phase) {
            GamePhase.READY -> {
                runTime += dt
                worldScroll += 110f * dt
                wingPhase += dt * 9.5f
                batY = logicalHeight * 0.48f + sin(runTime * 3.1f) * 26f
                updateMotes(dt, 110f)
                updateBgBats(dt, 110f)
                updateAtmosphere(dt, 110f, allowSurprises = false)
                nextBackgroundLightning -= dt
                if (nextBackgroundLightning <= 0f) {
                    triggerBackgroundLightning()
                }
                updateLightning(dt)
                updateParticles(dt)
                return
            }
            GamePhase.PAUSED, GamePhase.GAME_OVER -> {
                updateParticles(dt)
                return
            }
            GamePhase.PLAYING -> Unit
        }

        runTime += dt
        val speed = currentScrollSpeed()
        worldScroll += speed * dt
        distanceMeters += speed * dt * 0.065
        if (magnetTimer > 0f) {
            magnetTimer = (magnetTimer - dt).coerceAtLeast(0f)
        }
        if (doubleScoreTimer > 0f) {
            doubleScoreTimer = (doubleScoreTimer - dt).coerceAtLeast(0f)
        }
        // Repeatable Energy bottle recharge: 1st fast, 2nd slower, 3rd+ progressively slower
        val energyMult = if (activeSkin.power == BatSkinPower.ENERGY_CHARGE || activeSkin.power == BatSkinPower.SPEED_SHIELD) 1.45f else 1.0f
        if (energyCharge < 1f) {
            energyCharge = (energyCharge + dt * 0.085f * energyRechargeScale() * energyMult).coerceAtMost(1f)
            if (energyCharge >= 1f) {
                popups.add(FloatingPopup(batX, batY - 36f, "ENERGY FULL!", Color(0xFFFFE042)))
            }
        }
        // Coins are counted strictly 1-by-1 when collected (or 2-by-2 with x2 active) — no passive score inflation!

        // Physics
        val gravityBase = if (activeSkin.power == BatSkinPower.LIGHT_GLIDE) GRAVITY * 0.86f else GRAVITY
        val gravity = if (isUpsideDown) -gravityBase else gravityBase
        batVy = (batVy + gravity * dt).coerceIn(-MAX_VELOCITY, MAX_VELOCITY)
        batY += batVy * dt
        wingPhase += dt * (11f + abs(batVy) * 0.012f)

        if (invulnTimer > 0f) invulnTimer = (invulnTimer - dt).coerceAtLeast(0f)
        if (comboTimer > 0f) {
            comboTimer -= dt
            if (comboTimer <= 0f) combo = 0
        }

        // Record companion bat trail
        trail.addFirst(CompanionTrail(batX, batY))
        while (trail.size > 48) {
            trail.removeLast()
        }

        // Ceiling and floor collision (soft cavern ledge bounce when losing a life)
        val topLimit = 72f + batRadius
        val bottomLimit = logicalHeight - 72f - batRadius
        if (batY < topLimit) {
            batY = topLimit
            batVy = if (isUpsideDown) -220f else 180f
            handleDamage()
        } else if (batY > bottomLimit) {
            batY = bottomLimit
            batVy = if (isUpsideDown) -200f else -280f
            handleDamage()
        }

        // Spawning
        updateMotes(dt, speed)
        updateBgBats(dt, speed)
        updateAtmosphere(dt, speed, allowSurprises = true)
        updateSpawning(dt, speed)
        updateDarkCaves(dt, speed)
        updateGroundSwords(dt, speed)
        updateCaveSpiders(dt, speed)
        updatePiranhaPlants(dt, speed)
        updateFallingSpikes(dt, speed)
        updatePillars(dt, speed)
        updateCollectibles(dt, speed)
        updatePortals(dt, speed)
        updateLightning(dt)
        updateDragon(dt, speed)
        updateFireballs(dt)
        updateUltraWaves(dt)
        updateParticles(dt)
        updatePopups(dt)

        // Periodic background lightning drama
        nextBackgroundLightning -= dt
        if (nextBackgroundLightning <= 0f) {
            triggerBackgroundLightning()
        }
    }

    private fun updateAtmosphere(dt: Float, speed: Float, allowSurprises: Boolean) {
        // Color palette now transitions continuously by distanceMeters in GameCanvas!
        // Keep dragon storm accent smoothly blended only during dragon encounters.
        targetBiomeBlend = if (dragon.active) 1f else 0f
        biomeBlend += (targetBiomeBlend - biomeBlend) * (dt * 0.9f).coerceAtMost(1f)

        val isDarkStorm = surpriseEvent.active && surpriseEvent.type == SurpriseEventType.DARK_WIND_STORM
        // Dynamic darkness waves (including surprise DARK_WIND_STORM combining darkness + smoke + winds!)
        val targetDarkness = when {
            isDarkStorm -> 0.68f
            dragon.active -> 0.34f
            darkWaveRemaining > 0f -> {
                darkWaveRemaining -= dt
                0.62f
            }
            else -> {
                if (allowSurprises) {
                    nextDarkWaveTime -= dt
                    if (nextDarkWaveTime <= 0f) {
                        darkWaveRemaining = 5.5f + Random.nextFloat() * 4.0f
                        nextDarkWaveTime = 12f + Random.nextFloat() * 7f
                        if (!surpriseEvent.active) {
                            val r = Random.nextFloat()
                            when {
                                r < 0.48f -> triggerSurpriseEvent(SurpriseEventType.DARK_WIND_STORM)
                                r < 0.82f -> triggerSurpriseEvent(SurpriseEventType.BLINKING_EYES)
                            }
                        }
                    }
                }
                0.0f
            }
        }
        cavernDarkness += (targetDarkness - cavernDarkness) * (dt * 0.78f).coerceAtMost(1f)

        val targetWind = when {
            isDarkStorm -> 1.0f
            surpriseEvent.active && surpriseEvent.type == SurpriseEventType.CAVE_SMOKE -> 0.55f
            else -> 0f
        }
        windStrength += (targetWind - windStrength) * (dt * 1.1f).coerceAtMost(1f)

        // Surprising atmospheric events (darkness + smoke + wind, bat swarm, blinking eyes, etc.)
        if (surpriseEvent.active) {
            surpriseEvent.timer += dt
            if (surpriseEvent.timer >= surpriseEvent.duration) {
                surpriseEvent.type = SurpriseEventType.NONE
            }
        } else if (allowSurprises) {
            nextSurpriseTime -= dt
            if (nextSurpriseTime <= 0f) {
                nextSurpriseTime = 7.5f + Random.nextFloat() * 6.5f
                val pool = if (cavernDarkness > 0.35f) {
                    listOf(
                        SurpriseEventType.DARK_WIND_STORM,
                        SurpriseEventType.BLINKING_EYES,
                        SurpriseEventType.CAVE_SMOKE,
                        SurpriseEventType.BAT_SWARM,
                        SurpriseEventType.GIANT_SHADOW,
                    )
                } else {
                    listOf(
                        SurpriseEventType.DARK_WIND_STORM,
                        SurpriseEventType.CAVE_SMOKE,
                        SurpriseEventType.BAT_SWARM,
                        SurpriseEventType.GIANT_SHADOW,
                        SurpriseEventType.SPORE_CASCADE,
                        SurpriseEventType.MOONBEAM_SWEEP,
                    )
                }
                triggerSurpriseEvent(pool[Random.nextInt(pool.size)])
            }
        }

        // Update bat swarm flock
        val swarmIter = swarmBats.iterator()
        while (swarmIter.hasNext()) {
            val sb = swarmIter.next()
            sb.x -= (sb.speed + speed * 0.35f + windStrength * 90f) * dt
            sb.y += sin(runTime * 7f + sb.phase) * 32f * dt
            if (sb.x < -90f) swarmIter.remove()
        }

        // Update cascading falling cave rocks
        val sporeIter = fallingSpores.iterator()
        while (sporeIter.hasNext()) {
            val sp = sporeIter.next()
            sp.x += (sp.vx - speed * 0.25f - windStrength * 165f) * dt
            sp.y += sp.vy * dt
            sp.rotation += sp.rotSpeed * dt
            sp.life -= dt
            if (sp.life <= 0f || sp.y > logicalHeight + 40f || sp.x < -40f) {
                sporeIter.remove()
            }
        }
    }

    private fun triggerSurpriseEvent(type: SurpriseEventType) {
        surpriseEvent.type = type
        surpriseEvent.timer = 0f
        surpriseEvent.seed = Random.nextFloat()
        surpriseEvent.duration = when (type) {
            SurpriseEventType.BAT_SWARM -> 3.6f
            SurpriseEventType.GIANT_SHADOW -> 4.8f
            SurpriseEventType.BLINKING_EYES -> 3.8f
            SurpriseEventType.SPORE_CASCADE -> 4.2f
            SurpriseEventType.CAVE_SMOKE -> 5.0f
            SurpriseEventType.DARK_WIND_STORM -> 5.8f
            SurpriseEventType.MOONBEAM_SWEEP -> 2.8f
            SurpriseEventType.NONE -> 0f
        }
        when (type) {
            SurpriseEventType.BAT_SWARM -> {
                val baseY = 180f + Random.nextFloat() * 580f
                val count = 12 + Random.nextInt(8)
                repeat(count) { i ->
                    swarmBats.add(
                        SwarmBat(
                            x = logicalWidth + 50f + i * 42f + Random.nextFloat() * 70f,
                            y = (baseY + (Random.nextFloat() - 0.5f) * 280f).coerceIn(110f, logicalHeight - 110f),
                            speed = 195f + Random.nextFloat() * 170f,
                            scale = 0.42f + Random.nextFloat() * 0.34f,
                            phase = Random.nextFloat() * 6.28f,
                        ),
                    )
                }
                if (phase == GamePhase.PLAYING) {
                    pendingEvents.add(GameEvent.BAT_SWARM)
                }
            }
            SurpriseEventType.SPORE_CASCADE -> {
                repeat(28) {
                    val life = 2.8f + Random.nextFloat() * 2.0f
                    fallingSpores.add(
                        FallingSpore(
                            x = logicalWidth * (0.08f + Random.nextFloat() * 1.15f),
                            y = -20f - Random.nextFloat() * 180f,
                            vx = (Random.nextFloat() - 0.5f) * 55f,
                            vy = 185f + Random.nextFloat() * 230f,
                            size = 6.0f + Random.nextFloat() * 9.5f,
                            isPurple = Random.nextFloat() < 0.35f,
                            life = life,
                            maxLife = life,
                            rotation = Random.nextFloat() * 360f,
                            rotSpeed = (if (Random.nextBoolean()) 1f else -1f) * (90f + Random.nextFloat() * 180f),
                            shapeSeed = Random.nextFloat() * 100f,
                        ),
                    )
                }
            }
            SurpriseEventType.DARK_WIND_STORM -> {
                if (phase == GamePhase.PLAYING) {
                    pendingEvents.add(GameEvent.DARK_STORM)
                }
            }
            else -> Unit
        }
    }

    private fun currentScrollSpeed(): Float {
        val d = distanceMeters.toFloat()
        return if (d <= 453f) {
            285f + d * 0.32f
        } else {
            (430f + (d - 453f) * 0.05f).coerceAtMost(525f)
        }
    }

    private fun currentGapHeight(): Float {
        val d = distanceMeters.toFloat()
        return if (d <= 750f) {
            405f - d * 0.14f
        } else {
            (300f - (d - 750f) * 0.02f).coerceAtLeast(262f)
        }
    }

    private fun triggerBackgroundLightning() {
        thunderFlash = 0.65f
        nextBackgroundLightning = 4.2f + Random.nextFloat() * 3.8f
        lightningStrikes.add(
            LightningStrike(
                id = nextId++,
                x = logicalWidth * (0.2f + Random.nextFloat() * 0.72f),
                telegraphDuration = 0.01f,
                activeDuration = 0.28f,
                isBackgroundOnly = true,
                seed = Random.nextLong(),
            ),
        )
        if (phase == GamePhase.PLAYING) {
            pendingEvents.add(GameEvent.THUNDER)
        }
    }

    private fun updateSpawning(dt: Float, speed: Float) {
        // Generous open cavern spacing early, gently tighter past 750m for endgame tension
        val d = distanceMeters.toFloat()
        val spacing = if (d <= 750f) {
            640f - d * 0.2f
        } else {
            (490f - (d - 750f) * 0.033f).coerceAtLeast(445f)
        }
        spawnDistanceAccum += speed * dt
        if (spawnDistanceAccum >= spacing) {
            spawnDistanceAccum = 0f
            pillarsSpawned++

            val gapHeight = currentGapHeight()
            val minCenter = 175f + gapHeight / 2f
            val maxCenter = logicalHeight - 175f - gapHeight / 2f
            val centerY = minCenter + Random.nextFloat() * (maxCenter - minCenter)
            val spawnX = logicalWidth + 130f

            // Periodic gravity inversion portal (every ~12 coins or ~10 pillars)
            if ((score >= nextInvertScore || pillarsSpawned % 11 == 0) && !dragon.active) {
                nextInvertScore = score + 14.0 + Random.nextDouble(0.0, 6.0)
                portals.add(
                    GravityPortal(
                        id = nextId++,
                        x = spawnX,
                        targetUpsideDown = !isUpsideDown,
                    ),
                )
            } else {
                val candidates = CaveObstacleType.entries.filter { it != lastObstacleType }
                val obstacleType = candidates[Random.nextInt(candidates.size)]
                lastObstacleType = obstacleType
                val obstacleWidth = when (obstacleType) {
                    CaveObstacleType.CEILING_OVERHANG -> 125f + Random.nextFloat() * 40f
                    CaveObstacleType.FLOOR_SPIRE -> 110f + Random.nextFloat() * 42f
                    CaveObstacleType.HANGING_CLUSTER -> 118f + Random.nextFloat() * 34f
                    CaveObstacleType.JAGGED_OUTCROP -> 98f + Random.nextFloat() * 34f
                    CaveObstacleType.ASYMMETRIC_ARCH -> 106f + Random.nextFloat() * 36f
                }
                val topShift = (Random.nextFloat() - 0.5f) * 44f
                val botShift = -topShift * 0.65f + (Random.nextFloat() - 0.5f) * 18f
                pillars.add(
                    CavePillar(
                        id = nextId++,
                        x = spawnX,
                        width = obstacleWidth,
                        gapCenterY = centerY,
                        gapHeight = gapHeight,
                        seed = Random.nextFloat() * 100f,
                        type = obstacleType,
                        topOffsetX = topShift,
                        botOffsetX = botShift,
                    ),
                )

                // More coins: generous 3-to-5 coin trails through gaps and between obstacles
                val coinRoll = Random.nextFloat()
                if (coinRoll < 0.95f) {
                    val offsetY = (Random.nextFloat() - 0.5f) * (gapHeight * 0.42f)
                    val baseCoinY = (centerY + offsetY).coerceIn(145f, logicalHeight - 145f)
                    val gapMidY = centerY.coerceIn(155f, logicalHeight - 155f)
                    val arcSign = if (Random.nextBoolean()) 1f else -1f
                    // Approach coin before the obstacle
                    coinOrbs.add(
                        CoinOrb(
                            id = nextId++,
                            x = spawnX - 225f + Random.nextFloat() * 30f,
                            y = (baseCoinY + arcSign * 18f).coerceIn(145f, logicalHeight - 145f),
                            phase = Random.nextFloat() * 6.28f,
                        ),
                    )
                    // Second coin entering the passage
                    coinOrbs.add(
                        CoinOrb(
                            id = nextId++,
                            x = spawnX - 115f,
                            y = baseCoinY,
                            phase = Random.nextFloat() * 6.28f,
                        ),
                    )
                    // Third coin exiting the passage
                    if (coinRoll < 0.78f) {
                        coinOrbs.add(
                            CoinOrb(
                                id = nextId++,
                                x = spawnX + 125f,
                                y = gapMidY,
                                phase = Random.nextFloat() * 6.28f,
                            ),
                        )
                    }
                    // Fourth & fifth bonus coins sweeping between obstacles
                    if (coinRoll < 0.56f) {
                        coinOrbs.add(
                            CoinOrb(
                                id = nextId++,
                                x = spawnX + 220f,
                                y = (gapMidY - arcSign * 26f).coerceIn(145f, logicalHeight - 145f),
                                phase = Random.nextFloat() * 6.28f,
                            ),
                        )
                    }
                    if (coinRoll < 0.34f) {
                        coinOrbs.add(
                            CoinOrb(
                                id = nextId++,
                                x = spawnX + 315f,
                                y = (gapMidY + arcSign * 12f).coerceIn(145f, logicalHeight - 145f),
                                phase = Random.nextFloat() * 6.28f,
                            ),
                        )
                    }
                }

                // Independent spawn rolls so Blood & Bat Friends never get starved by Heart/Shield
                val powerupBonus = if (activeSkin.power == BatSkinPower.LUCKY_POWERUP) 0.04f else 0f
                val bloodChance = 0.22f + if (activeSkin.power == BatSkinPower.BLOOD_BOOST) 0.08f else 0f
                val friendChance = 0.14f + if (activeSkin.power == BatSkinPower.FRIEND_MAGNET) 0.06f else 0f
                val heartCut = 0.035f + powerupBonus * 0.5f
                val shieldCut = heartCut + 0.04f + powerupBonus * 0.5f

                // 1. Utility roll (Heart or Shield)
                val utilityRoll = Random.nextFloat()
                if (utilityRoll < heartCut && lives < 6) {
                    heartOrbs.add(
                        ExtraHeartOrb(
                            id = nextId++,
                            x = spawnX + 22f,
                            y = centerY.coerceIn(150f, logicalHeight - 150f),
                            phase = Random.nextFloat() * 6.28f,
                        ),
                    )
                } else if (utilityRoll < shieldCut && !hasShield) {
                    shieldOrbs.add(
                        ShieldOrb(
                            id = nextId++,
                            x = spawnX + 22f,
                            y = centerY.coerceIn(150f, logicalHeight - 150f),
                        ),
                    )
                }

                // 2. Independent Blood roll (with occasional 2–3 drop clusters for satisfying streaks)
                if (Random.nextFloat() < bloodChance) {
                    val baseBloodY = (centerY + (Random.nextFloat() - 0.5f) * (gapHeight * 0.34f))
                        .coerceIn(150f, logicalHeight - 150f)
                    val clusterRoll = Random.nextFloat()
                    val count = when {
                        clusterRoll < 0.10f -> 3
                        clusterRoll < 0.38f -> 2
                        else -> 1
                    }
                    repeat(count) { idx ->
                        val offsetX = spawnX + 24f + idx * 104f
                        val offsetY = (baseBloodY + (idx - (count - 1) / 2f) * (if (idx % 2 == 0) -22f else 22f))
                            .coerceIn(145f, logicalHeight - 145f)
                        bloodDrops.add(
                            BloodDrop(
                                id = nextId++,
                                x = offsetX,
                                y = offsetY,
                                phase = Random.nextFloat() * 6.28f + idx * 0.7f,
                            ),
                        )
                    }
                }

                // 3. Independent Bat Friend roll (offset clear of any blood orb cluster so pickups stay clean)
                if (Random.nextFloat() < friendChance) {
                    val lastBloodX = bloodDrops.lastOrNull()?.x ?: spawnX
                    val friendX = maxOf(spawnX + 195f, lastBloodX + 110f) + Random.nextFloat() * 45f
                    friendOrbs.add(
                        BatFriendOrb(
                            id = nextId++,
                            x = friendX,
                            y = (centerY + (Random.nextFloat() - 0.5f) * (gapHeight * 0.40f))
                                .coerceIn(155f, logicalHeight - 155f),
                            phase = Random.nextFloat() * 6.28f,
                        ),
                    )
                }
            }
        }

        // Hazardous lightning arc ahead (moderate pace so game stays easy to enjoy)
        if ((distanceMeters >= nextStormHazardDist * 14.0) && !dragon.active) {
            nextStormHazardDist += 22.0 + Random.nextDouble(0.0, 10.0)
            val strikeX = (batX + logicalWidth * 0.48f).coerceIn(logicalWidth * 0.44f, logicalWidth - 75f)
            lightningStrikes.add(
                LightningStrike(
                    id = nextId++,
                    x = strikeX,
                    telegraphDuration = 1.25f,
                    activeDuration = 0.38f,
                    isBackgroundOnly = false,
                    seed = Random.nextLong(),
                ),
            )
            pendingEvents.add(GameEvent.THUNDER)
        }

        // Spawn a Dark Cave Entrance ahead; the dragon emerges roaring when the bat passes next to it!
        if ((distanceMeters >= nextDragonDist * 11.5) && !dragon.active && darkCaves.isEmpty()) {
            nextDragonDist += 30.0 + Random.nextDouble(0.0, 12.0)
            darkCaves.add(
                DarkCaveEntrance(
                    id = nextId++,
                    x = logicalWidth + 240f,
                    width = 260f,
                ),
            )
        }
    }

    private fun updateDarkCaves(dt: Float, speed: Float) {
        val iter = darkCaves.iterator()
        while (iter.hasNext()) {
            val dc = iter.next()
            dc.x -= speed * 0.78f * dt
            if (!dc.dragonTriggered && !dragon.active && dc.x <= batX + 190f) {
                dc.dragonTriggered = true
                dragon.active = true
                dragon.y = logicalHeight * 0.46f
                dragon.targetY = batY.coerceIn(220f, logicalHeight - 220f)
                dragon.enterProgress = 0f
                dragon.timeRemaining = if (distanceMeters >= 1000.0) 9.8f else 8.5f
                dragon.fireCooldown = if (distanceMeters >= 1200.0) 1.65f else 1.9f
                dragon.mouthCharge = 0f
                dragon.shotsRemaining = if (distanceMeters >= 1000.0) 4 else 3
                showBanner("DRAGON INCOMING")
                pendingEvents.add(GameEvent.DRAGON_ENTER)
                triggerShake(0.32f, 9f)
            }
            if (dc.x + dc.width < -140f) {
                iter.remove()
            }
        }
    }

    private fun updateGroundSwords(dt: Float, speed: Float) {
        // Appears occasionally along the cavern ground (every 13–22s), never continuously
        if (groundSwords.isEmpty()) {
            nextSwordTime -= dt
            if (nextSwordTime <= 0f) {
                groundSwords.add(
                    GroundSwordRelic(
                        id = nextId++,
                        x = logicalWidth + 190f,
                        scale = 0.88f + Random.nextFloat() * 0.26f,
                    ),
                )
                nextSwordTime = 13f + Random.nextFloat() * 9f
            }
        }
        val iter = groundSwords.iterator()
        while (iter.hasNext()) {
            val sw = iter.next()
            sw.x -= speed * 0.88f * dt
            if (sw.x < -220f) {
                iter.remove()
            }
        }
    }

    private fun updateCaveSpiders(dt: Float, speed: Float) {
        if (distanceMeters >= PIRANHA_PLANT_DISTANCE) {
            // Replace ceiling spiders with ground Piranha Plants once past 1500m
            caveSpiders.forEach { it.scaredUp = true }
        } else {
            nextSpiderTime -= dt
            val maxSpiders = if (distanceMeters >= 1000.0) 3 else 2
            if (nextSpiderTime <= 0f && caveSpiders.size < maxSpiders) {
                nextSpiderTime = (if (distanceMeters >= 1000.0) 4.2f else 5.2f) + Random.nextFloat() * 4.2f
                caveSpiders.add(
                    CaveSpider(
                        id = nextId++,
                        x = logicalWidth + 90f + Random.nextFloat() * 140f,
                        maxDropY = 230f + Random.nextFloat() * 340f,
                        scale = 0.58f + Random.nextFloat() * 0.24f,
                    ),
                )
                if (phase == GamePhase.PLAYING) {
                    pendingEvents.add(GameEvent.SPIDER_DROP)
                }
            }
        }

        val iter = caveSpiders.iterator()
        while (iter.hasNext()) {
            val sp = iter.next()
            sp.x -= speed * 0.62f * dt
            val topAnchor = 46f
            if (sp.scaredUp) {
                sp.currentY -= 420f * dt
                if (sp.currentY <= topAnchor - 10f) {
                    iter.remove()
                    continue
                }
            } else {
                // Exact cycle: 2.0s going down, 0.45s linger, 2.0s climbing back up
                sp.timer += dt
                val downDur = 2.0f
                val holdDur = 0.45f
                val upDur = 2.0f
                sp.currentY = when {
                    sp.timer <= downDur -> {
                        val t = (sp.timer / downDur).coerceIn(0f, 1f)
                        val ease = t * t * (3f - 2f * t)
                        topAnchor + (sp.maxDropY - topAnchor) * ease
                    }
                    sp.timer <= downDur + holdDur -> sp.maxDropY
                    sp.timer <= downDur + holdDur + upDur -> {
                        val t = ((sp.timer - downDur - holdDur) / upDur).coerceIn(0f, 1f)
                        val ease = t * t * (3f - 2f * t)
                        sp.maxDropY - (sp.maxDropY - topAnchor) * ease
                    }
                    else -> topAnchor
                }

                // Light fair collision on spider body
                val dx = batX - sp.x
                val dy = batY - sp.currentY
                val hitR = batRadius * 0.72f + 16f * sp.scale
                if (dx * dx + dy * dy < hitR * hitR) {
                    sp.scaredUp = true
                    handleDamage()
                }
            }

            if (sp.x < -80f || sp.timer > 4.6f) {
                iter.remove()
            }
        }
    }

    private fun updatePiranhaPlants(dt: Float, speed: Float) {
        if (distanceMeters >= FALLING_SPIKE_DISTANCE) {
            // Replace Piranha Plants with falling sky spikes once past 2500m
            piranhaPlants.forEach { it.retreating = true }
        } else if (distanceMeters >= PIRANHA_PLANT_DISTANCE) {
            nextPlantTime -= dt
            if (nextPlantTime <= 0f && piranhaPlants.size < 2) {
                nextPlantTime = 4.4f + Random.nextFloat() * 3.8f
                val scale = 1.25f + Random.nextFloat() * 0.35f
                val rise = 250f + Random.nextFloat() * 145f
                piranhaPlants.add(
                    PiranhaPlant(
                        id = nextId++,
                        x = logicalWidth + 120f + Random.nextFloat() * 120f,
                        baseY = logicalHeight - 18f,
                        maxRiseHeight = rise,
                        scale = scale,
                    ),
                )
                if (phase == GamePhase.PLAYING) {
                    pendingEvents.add(GameEvent.PIRANHA_SNAP)
                    piranhaSnapCooldown = 1.4f
                }
            }
        }
        if (piranhaSnapCooldown > 0f) {
            piranhaSnapCooldown = (piranhaSnapCooldown - dt).coerceAtLeast(0f)
        }

        val iter = piranhaPlants.iterator()
        while (iter.hasNext()) {
            val plant = iter.next()
            plant.x -= speed * 0.64f * dt
            plant.animTime += dt * (if (kotlin.math.abs(plant.x - batX) < 250f) 1.35f else 1.0f)

            if (plant.retreating) {
                plant.currentRise -= 440f * dt
                plant.lungeOffset = (plant.lungeOffset - 260f * dt).coerceAtLeast(0f)
                if (plant.currentRise <= -30f) {
                    iter.remove()
                    continue
                }
            } else {
                plant.timer += dt
                val riseDur = 1.35f
                val snapDur = 2.4f
                val sinkDur = 1.45f
                plant.currentRise = when {
                    plant.timer <= riseDur -> {
                        val t = (plant.timer / riseDur).coerceIn(0f, 1f)
                        val ease = 1f - (1f - t) * (1f - t)
                        plant.maxRiseHeight * ease
                    }
                    plant.timer <= riseDur + snapDur -> plant.maxRiseHeight
                    plant.timer <= riseDur + snapDur + sinkDur -> {
                        val t = ((plant.timer - riseDur - snapDur) / sinkDur).coerceIn(0f, 1f)
                        val ease = t * t
                        plant.maxRiseHeight * (1f - ease)
                    }
                    else -> 0f
                }

                // Playful lunge upward toward the bat when it flies nearby
                val horizDist = plant.x - batX
                val targetLunge = if (horizDist in -40f..250f && plant.currentRise > plant.maxRiseHeight * 0.45f) {
                    val reach = ((plant.baseY - plant.currentRise) - batY).coerceIn(0f, 88f)
                    if (piranhaSnapCooldown <= 0f && phase == GamePhase.PLAYING && horizDist in 20f..220f) {
                        pendingEvents.add(GameEvent.PIRANHA_SNAP)
                        piranhaSnapCooldown = 1.6f
                    }
                    reach * 0.7f
                } else {
                    0f
                }
                plant.lungeOffset += (targetLunge - plant.lungeOffset) * (dt * 6f).coerceIn(0f, 1f)

                // Fair collision on snapping head/mouth region (left-upper third of sprite)
                val spriteSize = 200f * plant.scale
                val headCenterX = plant.x - spriteSize * 0.16f
                val headCenterY = plant.baseY - plant.currentRise - plant.lungeOffset + spriteSize * 0.25f
                val dx = batX - headCenterX
                val dy = batY - headCenterY
                val hitR = batRadius * 0.68f + 26f * plant.scale
                if (dx * dx + dy * dy < hitR * hitR && plant.currentRise > 55f) {
                    plant.retreating = true
                    spawnBurst(headCenterX, headCenterY, Color(0xFFFF2438), 14)
                    handleDamage()
                }
            }

            if (plant.x < -190f || plant.timer > 5.3f) {
                iter.remove()
            }
        }
    }

    private fun updateFallingSpikes(dt: Float, speed: Float) {
        if (distanceMeters >= FALLING_SPIKE_DISTANCE) {
            nextFallingSpikeTime -= dt
            if (nextFallingSpikeTime <= 0f && fallingSpikes.size < 4) {
                val dropPair = Random.nextFloat() < 0.42f
                nextFallingSpikeTime = if (dropPair) {
                    2.9f + Random.nextFloat() * 1.9f
                } else {
                    2.1f + Random.nextFloat() * 1.8f
                }
                val firstX = (batX + 280f + Random.nextFloat() * 240f)
                    .coerceIn(logicalWidth * 0.42f, logicalWidth * 0.88f)
                fallingSpikes.add(
                    FallingSpike(
                        id = nextId++,
                        x = firstX,
                        y = 30f,
                        scale = 0.78f + Random.nextFloat() * 0.28f,
                        warnTimer = 0.68f + Random.nextFloat() * 0.16f,
                    ),
                )
                if (dropPair) {
                    val gap = 115f + Random.nextFloat() * 85f
                    val secondX = (firstX + gap).coerceAtMost(logicalWidth * 0.94f)
                    if (kotlin.math.abs(secondX - firstX) > 78f) {
                        fallingSpikes.add(
                            FallingSpike(
                                id = nextId++,
                                x = secondX,
                                y = 30f,
                                scale = 0.72f + Random.nextFloat() * 0.26f,
                                warnTimer = 0.88f + Random.nextFloat() * 0.24f,
                            ),
                        )
                    }
                }
            }
        }

        val iter = fallingSpikes.iterator()
        while (iter.hasNext()) {
            val sp = iter.next()
            sp.x -= speed * 0.34f * dt
            val spikeW = 56f * sp.scale
            val spikeH = 112f * sp.scale

            if (!sp.falling) {
                sp.warnTimer -= dt
                sp.dustSpawnTimer -= dt
                if (sp.dustSpawnTimer <= 0f) {
                    sp.dustSpawnTimer = 0.12f
                    particles.add(
                        Particle(
                            x = sp.x + (Random.nextFloat() - 0.5f) * spikeW * 0.65f,
                            y = sp.y + spikeH * 0.3f,
                            vx = -speed * 0.12f + (Random.nextFloat() - 0.5f) * 35f,
                            vy = 95f + Random.nextFloat() * 80f,
                            life = 0.42f,
                            maxLife = 0.42f,
                            size = 2.6f + Random.nextFloat() * 2.2f,
                            color = Color(0xFFE8F7F6).copy(alpha = 0.75f),
                        ),
                    )
                }
                if (sp.warnTimer <= 0f) {
                    sp.falling = true
                    sp.vy = 160f
                    if (phase == GamePhase.PLAYING) {
                        pendingEvents.add(GameEvent.SPIKE_FALL)
                    }
                }
            } else {
                sp.vy = (sp.vy + 1280f * dt).coerceAtMost(880f)
                sp.y += sp.vy * dt
                if (sp.y + spikeH >= logicalHeight - 10f) {
                    spawnBurst(sp.x, logicalHeight - 16f, Color(0xFF93BCBC), 9)
                    if (phase == GamePhase.PLAYING) {
                        pendingEvents.add(GameEvent.SPIKE_IMPACT)
                    }
                    iter.remove()
                    continue
                }
            }

            // Fair tapered stalactite hitbox along the center core & sharp tip
            val centerTopY = sp.y + spikeH * 0.12f
            val tipY = sp.y + spikeH * 0.94f
            if (batY in (centerTopY - batRadius * 0.65f)..(tipY + batRadius * 0.35f)) {
                val u = ((batY - centerTopY) / (tipY - centerTopY)).coerceIn(0f, 1f)
                val halfWidth = spikeW * (0.34f * (1f - u * 0.78f))
                if (kotlin.math.abs(batX - sp.x) < halfWidth + batRadius * 0.58f) {
                    spawnBurst(sp.x, batY, Color(0xFF93BCBC), 12)
                    iter.remove()
                    handleDamage()
                    continue
                }
            }

            if (sp.x < -120f) {
                iter.remove()
            }
        }
    }

    private fun updateBgBats(dt: Float, speed: Float) {
        bgBats.forEach { b ->
            if (b.isHanging) {
                b.x -= speed * b.speed * dt
                if (b.x < -70f) {
                    b.x = logicalWidth + 70f + Random.nextFloat() * 240f
                    b.y = 50f + Random.nextFloat() * 24f
                }
            } else {
                val vyWave = sin(runTime * b.waveFreq + b.phase) * b.waveAmp + b.driftY
                b.vy = vyWave
                b.x -= (b.speed + speed * (0.14f + b.scale * 0.5f)) * dt
                b.y = (b.y + vyWave * dt).coerceIn(88f, logicalHeight - 92f)
                if (b.x < -80f) {
                    b.x = logicalWidth + 60f + Random.nextFloat() * 280f
                    b.y = 105f + Random.nextFloat() * 760f
                }
            }
        }
    }

    private fun updateUltraWaves(dt: Float) {
        val iter = ultraWaves.iterator()
        while (iter.hasNext()) {
            val wv = iter.next()
            wv.timer += dt
            if (wv.finished) iter.remove()
        }
    }

    private fun updateMotes(dt: Float, speed: Float) {
        // Timed rockfall episodes: calm cavern for 7–12s, then a dramatic 3.5–4.5s rockfall burst
        val isSpawningRocks = if (rockfallActiveTimer > 0f) {
            rockfallActiveTimer -= dt
            if (rockfallActiveTimer <= 0f) {
                nextRockfallTimer = 7.5f + Random.nextFloat() * 4.5f
            }
            true
        } else {
            nextRockfallTimer -= dt
            if (nextRockfallTimer <= 0f) {
                rockfallActiveTimer = 3.5f + Random.nextFloat() * 1.2f
            }
            false
        }

        motes.forEach { rock ->
            val parked = rock.y < -55f
            if (parked) {
                if (isSpawningRocks && Random.nextFloat() < dt * 2.6f) {
                    rock.x = Random.nextFloat() * (logicalWidth + 220f)
                    rock.y = -24f - Random.nextFloat() * 26f
                }
            } else {
                rock.x -= speed * rock.speedFactor * dt
                rock.y += rock.vy * dt
                rock.rotation += rock.rotSpeed * dt
                if (rock.y > logicalHeight + 28f || rock.x < -36f) {
                    if (isSpawningRocks) {
                        rock.x = Random.nextFloat() * (logicalWidth + 220f)
                        rock.y = -24f - Random.nextFloat() * 30f
                    } else {
                        // Park above ceiling until the next rockfall burst
                        rock.y = -140f - Random.nextFloat() * 90f
                    }
                }
            }
        }
    }

    private fun updatePillars(dt: Float, speed: Float) {
        val iter = pillars.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x -= speed * dt

            if (!p.passed && p.x + p.width < batX - batRadius) {
                p.passed = true
                // Passing obstacles does not inflate coins — coins come strictly from picking them up 1-by-1!
            }

            // Forgiving collision circle vs top/bottom stalactite blocks
            val hitMargin = 7f
            val left = p.x + hitMargin
            val right = p.x + p.width - hitMargin
            val gapTop = p.gapCenterY - p.gapHeight / 2f + 4f
            val gapBottom = p.gapCenterY + p.gapHeight / 2f - 4f

            if (batX + batRadius * 0.78f > left && batX - batRadius * 0.78f < right) {
                if (batY - batRadius * 0.72f < gapTop || batY + batRadius * 0.72f > gapBottom) {
                    handleDamage()
                }
            }

            if (p.x + p.width < -140f) {
                iter.remove()
            }
        }
    }

    private fun updateCollectibles(dt: Float, speed: Float) {
        val passiveMagnet = activeSkin.power == BatSkinPower.COIN_MAGNET || activeSkin.power == BatSkinPower.ROYAL_AURA
        val magnetRadius = when {
            magnetTimer > 0f -> 285f
            passiveMagnet -> 118f
            else -> 0f
        }
        val pickupBoost = if (activeSkin.power == BatSkinPower.WIDE_PICKUP) 1.28f else 1.0f
        val magnetPullSpeed = if (magnetTimer > 0f) 760f else 380f
        val x2Active = doubleScoreTimer > 0f

        // 1-by-1 Coins (no combo until x2 Power-up is active -> +2!)
        val coinIter = coinOrbs.iterator()
        while (coinIter.hasNext()) {
            val c = coinIter.next()
            c.x -= speed * dt
            if (magnetRadius > 0f && !c.collected) {
                val mdx = batX - c.x
                val mdy = batY - c.y
                val mDist = kotlin.math.sqrt(mdx * mdx + mdy * mdy)
                if (mDist in 1f..magnetRadius) {
                    val pull = (magnetPullSpeed * dt).coerceAtMost(mDist)
                    c.x += (mdx / mDist) * pull
                    c.y += (mdy / mDist) * pull
                }
            }
            val bobY = c.y + sin(runTime * 4.2f + c.phase) * 7f
            val dx = batX - c.x
            val dy = batY - bobY
            val coinHitR = 50f * pickupBoost
            if (!c.collected && dx * dx + dy * dy < coinHitR * coinHitR) {
                c.collected = true
                val gain = if (x2Active) 2L else 1L
                score += gain
                val chargeBoost = if (activeSkin.power == BatSkinPower.ENERGY_CHARGE || activeSkin.power == BatSkinPower.SPEED_SHIELD) 1.45f else 1.0f
                if (energyCharge < 1f) {
                    energyCharge = (energyCharge + 0.16f * energyRechargeScale() * chargeBoost).coerceAtMost(1f)
                }
                pendingEvents.add(GameEvent.COIN_PICKUP)
                spawnBurst(c.x, bobY, RelicGold, 10)
                popups.add(
                    FloatingPopup(
                        x = c.x,
                        y = bobY - 14f,
                        text = if (x2Active) "+2 x2" else "+1",
                        color = if (x2Active) Color(0xFF39D353) else RelicGold,
                    ),
                )
            }
            if (c.collected || c.x < -80f) {
                coinIter.remove()
            }
        }

        // Rare Blood orbs (+1 Blood, or +2 with x2 active)
        val dropIter = bloodDrops.iterator()
        while (dropIter.hasNext()) {
            val d = dropIter.next()
            d.x -= speed * dt
            if (magnetRadius > 0f && !d.collected) {
                val mdx = batX - d.x
                val mdy = batY - d.y
                val mDist = kotlin.math.sqrt(mdx * mdx + mdy * mdy)
                if (mDist in 1f..magnetRadius) {
                    val pull = (magnetPullSpeed * dt).coerceAtMost(mDist)
                    d.x += (mdx / mDist) * pull
                    d.y += (mdy / mDist) * pull
                }
            }
            val bobY = d.y + sin(runTime * 4.5f + d.phase) * 9f
            val dx = batX - d.x
            val dy = batY - bobY
            val distSq = dx * dx + dy * dy
            if (!d.collected && distSq < 58f * 58f) {
                d.collected = true
                val bloodGain = if (x2Active) 2L else 1L
                bloodCollected += bloodGain
                val bloodChargeBoost = if (activeSkin.power == BatSkinPower.ENERGY_CHARGE || activeSkin.power == BatSkinPower.SPEED_SHIELD) 1.45f else 1.0f
                if (energyCharge < 1f) {
                    energyCharge = (energyCharge + 0.26f * energyRechargeScale() * bloodChargeBoost).coerceAtMost(1f)
                }
                combo++
                comboTimer = COMBO_DURATION_SEC
                if (combo > bestCombo) bestCombo = combo.toLong()
                pendingEvents.add(GameEvent.BLOOD_PICKUP)
                spawnBurst(d.x, bobY, BloodBright, 12)
                popups.add(
                    FloatingPopup(
                        x = d.x,
                        y = bobY - 16f,
                        text = if (x2Active) "+$bloodGain" else "+1",
                        color = BloodBright,
                    ),
                )
            }
            if (d.collected || d.x < -80f) {
                dropIter.remove()
            }
        }

        // Rare Bat Friends (+1 companion bat, also keeps combo streak alive!)
        val friendIter = friendOrbs.iterator()
        while (friendIter.hasNext()) {
            val f = friendIter.next()
            f.x -= speed * dt
            if (magnetRadius > 0f && !f.collected) {
                val mdx = batX - f.x
                val mdy = batY - f.y
                val mDist = kotlin.math.sqrt(mdx * mdx + mdy * mdy)
                if (mDist in 1f..magnetRadius) {
                    val pull = (magnetPullSpeed * dt).coerceAtMost(mDist)
                    f.x += (mdx / mDist) * pull
                    f.y += (mdy / mDist) * pull
                }
            }
            val bobY = f.y + sin(runTime * 3.8f + f.phase) * 12f
            val dx = batX - f.x
            val dy = batY - bobY
            if (!f.collected && dx * dx + dy * dy < 62f * 62f) {
                f.collected = true
                batFriendsRescued++
                combo++
                comboTimer = COMBO_DURATION_SEC
                if (combo > bestCombo) bestCombo = combo.toLong()
                pendingEvents.add(GameEvent.FRIEND_RESCUED)
                spawnBurst(f.x, bobY, Color(0xFFFF8C26), 16)
                popups.add(FloatingPopup(f.x, bobY - 18f, "+1 RESCUED", Color(0xFFFFA54D)))
            }
            if (f.collected || f.x < -80f) friendIter.remove()
        }

        // Rare Extra Heart (+1 life up to 6)
        val heartIter = heartOrbs.iterator()
        while (heartIter.hasNext()) {
            val hr = heartIter.next()
            hr.x -= speed * dt
            if (magnetRadius > 0f && !hr.collected) {
                val mdx = batX - hr.x
                val mdy = batY - hr.y
                val mDist = kotlin.math.sqrt(mdx * mdx + mdy * mdy)
                if (mDist in 1f..magnetRadius) {
                    val pull = (magnetPullSpeed * dt).coerceAtMost(mDist)
                    hr.x += (mdx / mDist) * pull
                    hr.y += (mdy / mDist) * pull
                }
            }
            val bobY = hr.y + sin(runTime * 4.0f + hr.phase) * 10f
            val dx = batX - hr.x
            val dy = batY - bobY
            if (!hr.collected && dx * dx + dy * dy < 62f * 62f) {
                hr.collected = true
                lives = (lives + 1).coerceAtMost(6)
                if (lives > maxLives) maxLives = lives
                pendingEvents.add(GameEvent.HEART_PICKUP)
                spawnBurst(hr.x, bobY, Color(0xFFFF3B82), 16)
                popups.add(FloatingPopup(hr.x, bobY - 18f, "+1 HEART", Color(0xFFFF3B82)))
            }
            if (hr.collected || hr.x < -80f) heartIter.remove()
        }

        // Shield Bubble pickup
        val shieldIter = shieldOrbs.iterator()
        while (shieldIter.hasNext()) {
            val s = shieldIter.next()
            s.x -= speed * dt
            if (magnetRadius > 0f && !s.collected) {
                val mdx = batX - s.x
                val mdy = batY - s.y
                val mDist = kotlin.math.sqrt(mdx * mdx + mdy * mdy)
                if (mDist in 1f..magnetRadius) {
                    val pull = (magnetPullSpeed * dt).coerceAtMost(mDist)
                    s.x += (mdx / mDist) * pull
                    s.y += (mdy / mDist) * pull
                }
            }
            val dx = batX - s.x
            val dy = batY - s.y
            if (!s.collected && dx * dx + dy * dy < 62f * 62f) {
                s.collected = true
                shieldHitsLeft = (shieldHitsLeft + 1).coerceAtMost(3)
                hasShield = true
                pendingEvents.add(GameEvent.SHIELD_PICKUP)
                spawnBurst(s.x, s.y, ShieldEmerald, 14)
                popups.add(FloatingPopup(s.x, s.y - 18f, "SHIELD", ShieldEmerald))
            }
            if (s.collected || s.x < -80f) shieldIter.remove()
        }
    }

    private fun updatePortals(dt: Float, speed: Float) {
        val iter = portals.iterator()
        while (iter.hasNext()) {
            val portal = iter.next()
            portal.x -= speed * dt
            if (!portal.triggered && portal.x <= batX + 18f) {
                portal.triggered = true
                isUpsideDown = portal.targetUpsideDown
                batVy = if (isUpsideDown) -140f else 140f
                invulnTimer = maxOf(invulnTimer, 0.9f)
                inversions++
                pendingEvents.add(GameEvent.GRAVITY_FLIP)
                showBanner(if (isUpsideDown) "UPSIDE DOWN" else "RIGHT SIDE UP")
                spawnBurst(batX, batY, StormVioletLight, 20)
                triggerShake(0.22f, 9f)
                popups.add(
                    FloatingPopup(
                        x = batX + 10f,
                        y = batY - 28f,
                        text = if (isUpsideDown) "FLIPPED!" else "NORMAL!",
                        color = StormVioletLight,
                    ),
                )
            }
            if (portal.x < -120f) iter.remove()
        }
    }

    private fun updateLightning(dt: Float) {
        val iter = lightningStrikes.iterator()
        while (iter.hasNext()) {
            val strike = iter.next()
            strike.timer += dt
            if (!strike.isBackgroundOnly) {
                if (strike.isActive && !strike.hitPlayer) {
                    if (strike.timer - dt < strike.telegraphDuration) {
                        thunderFlash = 0.8f
                        triggerShake(0.18f, 7f)
                        if (phase == GamePhase.PLAYING) {
                            pendingEvents.add(GameEvent.THUNDER)
                        }
                    }
                    if (abs(batX - strike.x) < 28f + batRadius * 0.55f) {
                        strike.hitPlayer = true
                        handleDamage()
                    }
                }
            }
            if (strike.isFinished) {
                iter.remove()
            }
        }
    }

    private fun updateDragon(dt: Float, speed: Float) {
        if (!dragon.active) return
        dragon.wingPhase += dt * 7.2f
        dragon.timeRemaining -= dt

        if (dragon.timeRemaining > 0.9f) {
            dragon.enterProgress = (dragon.enterProgress + dt * 1.4f).coerceAtMost(1f)
            dragon.targetY = batY.coerceIn(190f, logicalHeight - 190f)
            dragon.y += (dragon.targetY - dragon.y) * (dt * 2.2f).coerceAtMost(1f)

            if (dragon.shotsRemaining > 0) {
                dragon.fireCooldown -= dt
                if (dragon.fireCooldown < 0.7f && dragon.fireCooldown > 0f) {
                    dragon.mouthCharge = 1f - (dragon.fireCooldown / 0.7f)
                }
                if (dragon.fireCooldown <= 0f) {
                    dragon.shotsRemaining--
                    dragon.fireCooldown = 2.0f
                    dragon.mouthCharge = 0f
                    val dx = (logicalWidth - 128f).coerceAtLeast(batX + 220f)
                    val dy = dragon.y - 44f
                    val angle = kotlin.math.atan2((batY - dy).toDouble(), (batX - dx).toDouble())
                    val dragonGuardMult = if (activeSkin.power == BatSkinPower.DRAGON_GUARD) 0.78f else 1.0f
                    val fSpeed = (speed * 1.15f * dragonGuardMult).coerceIn(310f, 540f)
                    fireballs.add(
                        Fireball(
                            id = nextId++,
                            x = dx - 20f,
                            y = dy,
                            vx = (cos(angle) * fSpeed).toFloat(),
                            vy = (sin(angle) * fSpeed).toFloat().coerceIn(-210f, 210f),
                        ),
                    )
                    spawnBurst(dx - 20f, dy, RelicGold, 10)
                    triggerShake(0.14f, 5f)
                }
            }
        } else {
            dragon.mouthCharge = 0f
            dragon.enterProgress = (dragon.enterProgress - dt * 1.25f).coerceAtLeast(0f)
            if (dragon.enterProgress <= 0f) {
                dragon.active = false
                dragonsSurvived++
                combo += 2
                comboTimer = COMBO_DURATION_SEC
                if (combo > bestCombo) bestCombo = combo.toLong()
                showBanner("DRAGON SURVIVED!")
                popups.add(FloatingPopup(batX + 20f, batY - 30f, "SURVIVED! (+2x)", RelicGold))
            }
        }
    }

    private fun updateFireballs(dt: Float) {
        val iter = fireballs.iterator()
        while (iter.hasNext()) {
            val fb = iter.next()
            fb.x += fb.vx * dt
            fb.y += fb.vy * dt
            if (!fb.hitPlayer) {
                val dx = batX - fb.x
                val dy = batY - fb.y
                val hitR = batRadius * 0.72f + fb.radius * 0.78f
                if (dx * dx + dy * dy < hitR * hitR) {
                    fb.hitPlayer = true
                    spawnBurst(fb.x, fb.y, BloodBright, 14)
                    handleDamage()
                }
            }
            if (fb.hitPlayer || fb.x < -80f || fb.y < -80f || fb.y > logicalHeight + 80f) {
                iter.remove()
            }
        }
    }

    private fun handleDamage() {
        if (invulnTimer > 0f || phase != GamePhase.PLAYING) return

        if (hasShield) {
            shieldHitsLeft = (shieldHitsLeft - 1).coerceAtLeast(0)
            hasShield = shieldHitsLeft > 0
            invulnTimer = 1.4f
            spawnBurst(batX, batY, ShieldEmerald, 22)
            val label = if (shieldHitsLeft > 0) "SHIELD SAVED! ($shieldHitsLeft LEFT)" else "SHIELD SAVED!"
            popups.add(FloatingPopup(batX, batY - 24f, label, ShieldEmerald))
            triggerShake(0.2f, 8f)
            pendingEvents.add(GameEvent.SHIELD_BREAK)
            return
        }

        lives--
        combo = 0
        comboTimer = 0f
        invulnTimer = if (activeSkin.power == BatSkinPower.DRAGON_GUARD) 2.10f else 1.65f
        hitFlash = 0.85f
        triggerShake(0.32f, 14f)
        spawnBurst(batX, batY, BloodBright, 20)

        if (lives <= 0) {
            // Brief slow-motion impact beat before Game Over overlay appears
            deathSequenceTimer = DEATH_SLOWMO_SEC
            pendingEvents.add(GameEvent.HIT)
        } else {
            // Gently nudge bat back toward safer height
            batY = (batY * 0.65f + (logicalHeight * 0.5f) * 0.35f)
            batVy = if (isUpsideDown) -120f else 120f
            popups.add(FloatingPopup(batX, batY - 30f, "$lives LEFT", BloodBright))
            pendingEvents.add(GameEvent.HIT)
        }
    }

    private fun spawnBurst(x: Float, y: Float, color: Color, count: Int) {
        repeat(count) {
            val angle = Random.nextFloat() * 2f * PI.toFloat()
            val speed = 80f + Random.nextFloat() * 240f
            val maxLife = 0.35f + Random.nextFloat() * 0.32f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = cos(angle) * speed,
                    vy = sin(angle) * speed,
                    life = maxLife,
                    maxLife = maxLife,
                    size = 3.5f + Random.nextFloat() * 5.5f,
                    color = color,
                ),
            )
        }
    }

    private fun updateParticles(dt: Float) {
        val iter = particles.iterator()
        while (iter.hasNext()) {
            val p = iter.next()
            p.x += p.vx * dt
            p.y += p.vy * dt
            p.vx *= 0.94f
            p.vy *= 0.94f
            p.life -= dt
            if (p.life <= 0f) iter.remove()
        }
    }

    private fun updatePopups(dt: Float) {
        val iter = popups.iterator()
        while (iter.hasNext()) {
            val pop = iter.next()
            pop.y -= 62f * dt
            pop.life -= dt
            if (pop.life <= 0f) iter.remove()
        }
    }

    private fun showBanner(text: String) {
        bannerText = text
        bannerTimer = 1.65f
    }

    private fun triggerShake(duration: Float, intensity: Float) {
        shakeTimer = duration
        shakeIntensity = intensity
    }

    fun snapshot(): GameSnapshot = GameSnapshot(
        phase = phase,
        score = score.toLong(),
        blood = bloodCollected,
        batFriends = batFriendsRescued,
        lives = lives,
        maxLives = maxLives,
        combo = combo,
        bestCombo = bestCombo,
        dragonsSurvived = dragonsSurvived,
        inversions = inversions,
        distance = distanceMeters.toLong(),
        isUpsideDown = isUpsideDown,
        hasShield = hasShield,
        shieldCharges = shieldHitsLeft,
        magnetActive = magnetTimer > 0f,
        magnetSecondsLeft = kotlin.math.ceil(magnetTimer.toDouble()).toInt().coerceAtLeast(0),
        doubleScoreSecondsLeft = kotlin.math.ceil(doubleScoreTimer.toDouble()).toInt().coerceAtLeast(0),
        energyCharge = energyCharge,
        energyUsesThisRun = energyUsesThisRun,
        dragonActive = dragon.active,
        bannerText = bannerText,
    )

    companion object {
        const val PIRANHA_PLANT_DISTANCE = 1500.0
        const val FALLING_SPIKE_DISTANCE = 2500.0
        private const val GRAVITY = 1320f
        private const val FLAP_IMPULSE = 485f
        private const val MAX_VELOCITY = 590f
        private const val COMBO_DURATION_SEC = 12f
        private const val DEATH_SLOWMO_SEC = 0.55f
    }
}
