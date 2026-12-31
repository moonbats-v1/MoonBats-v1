package com.example.game

import androidx.compose.ui.graphics.Color

enum class GamePhase {
    READY,
    PLAYING,
    PAUSED,
    GAME_OVER,
}

enum class GameEvent {
    FLAP_NORMAL,
    FLAP_INVERTED,
    COIN_PICKUP,
    BLOOD_PICKUP,
    FRIEND_RESCUED,
    HEART_PICKUP,
    SHIELD_PICKUP,
    SHIELD_BREAK,
    GRAVITY_FLIP,
    THUNDER,
    DRAGON_ENTER,
    BAT_SWARM,
    ULTRA_WAVE,
    SPIDER_DROP,
    PIRANHA_SNAP,
    SPIKE_FALL,
    SPIKE_IMPACT,
    DARK_STORM,
    HIT,
    GAME_OVER,
    RUN_STARTED,
}

enum class CaveObstacleType {
    ASYMMETRIC_ARCH,
    CEILING_OVERHANG,
    FLOOR_SPIRE,
    HANGING_CLUSTER,
    JAGGED_OUTCROP,
}

data class CavePillar(
    val id: Long,
    var x: Float,
    val width: Float,
    val gapCenterY: Float,
    val gapHeight: Float,
    var passed: Boolean = false,
    val seed: Float = 0f,
    val type: CaveObstacleType = CaveObstacleType.ASYMMETRIC_ARCH,
    val topOffsetX: Float = 0f,
    val botOffsetX: Float = 0f,
)

data class BloodDrop(
    val id: Long,
    var x: Float,
    var y: Float,
    val phase: Float = 0f,
    var collected: Boolean = false,
)

data class BatFriendOrb(
    val id: Long,
    var x: Float,
    var y: Float,
    val phase: Float = 0f,
    var collected: Boolean = false,
)

data class CoinOrb(
    val id: Long,
    var x: Float,
    var y: Float,
    val phase: Float = 0f,
    var collected: Boolean = false,
)

data class ExtraHeartOrb(
    val id: Long,
    var x: Float,
    var y: Float,
    val phase: Float = 0f,
    var collected: Boolean = false,
)

data class ShieldOrb(
    val id: Long,
    var x: Float,
    var y: Float,
    var collected: Boolean = false,
)

data class GravityPortal(
    val id: Long,
    var x: Float,
    var triggered: Boolean = false,
    val targetUpsideDown: Boolean,
)

data class LightningStrike(
    val id: Long,
    var x: Float,
    var timer: Float = 0f,
    val telegraphDuration: Float = 1.05f,
    val activeDuration: Float = 0.42f,
    val isBackgroundOnly: Boolean = false,
    val seed: Long = 0L,
    var hitPlayer: Boolean = false,
) {
    val isActive: Boolean get() = timer >= telegraphDuration && timer < telegraphDuration + activeDuration
    val isFinished: Boolean get() = timer >= telegraphDuration + activeDuration
    val telegraphProgress: Float get() = (timer / telegraphDuration).coerceIn(0f, 1f)
}

data class DragonState(
    var active: Boolean = false,
    var y: Float = 450f,
    var targetY: Float = 450f,
    var enterProgress: Float = 0f,
    var timeRemaining: Float = 0f,
    var fireCooldown: Float = 1.8f,
    var mouthCharge: Float = 0f,
    var shotsRemaining: Int = 3,
    var wingPhase: Float = 0f,
)

data class Fireball(
    val id: Long,
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    var hitPlayer: Boolean = false,
    val radius: Float = 24f,
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var life: Float,
    val maxLife: Float,
    val size: Float,
    val color: Color,
)

data class FloatingPopup(
    var x: Float,
    var y: Float,
    val text: String,
    val color: Color,
    var life: Float = 0.9f,
    val maxLife: Float = 0.9f,
)

data class CompanionTrail(
    val x: Float,
    val y: Float,
)

data class StarMote(
    var x: Float,
    var y: Float,
    val size: Float,
    val speedFactor: Float,
    val alpha: Float,
    val crimson: Boolean,
    val vy: Float = 72f,
    var rotation: Float = 0f,
    val rotSpeed: Float = 85f,
    val shapeSeed: Float = 0f,
)

enum class CaveBiome {
    MOSS_SHROOM,   // Inspired by Image 2: teal cave arch, pale sage glow, cyan-purple mushrooms
    MONO_MIST,     // Inspired by Image 3: grayscale misty cavern tunnel with bright silver fog
    STORM_EMBER,   // Dark stormy cavern lit by dragon ember glow
}

enum class SurpriseEventType {
    NONE,
    BAT_SWARM,
    GIANT_SHADOW,
    BLINKING_EYES,
    SPORE_CASCADE,
    CAVE_SMOKE,
    DARK_WIND_STORM,
    MOONBEAM_SWEEP,
}

data class SwarmBat(
    var x: Float,
    var y: Float,
    val speed: Float,
    val scale: Float,
    val phase: Float,
)

data class FallingSpore(
    var x: Float,
    var y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val isPurple: Boolean,
    var life: Float,
    val maxLife: Float,
    var rotation: Float = 0f,
    val rotSpeed: Float = 120f,
    val shapeSeed: Float = 0f,
)

data class SurpriseEventState(
    var type: SurpriseEventType = SurpriseEventType.NONE,
    var timer: Float = 0f,
    var duration: Float = 0f,
    var seed: Float = 0f,
) {
    val active: Boolean get() = type != SurpriseEventType.NONE && timer < duration
    val progress: Float get() = if (duration > 0f) (timer / duration).coerceIn(0f, 1f) else 0f
}

data class CaveSpider(
    val id: Long,
    var x: Float,
    val maxDropY: Float,
    val scale: Float = 1f,
    var timer: Float = 0f,
    var currentY: Float = 42f,
    var scaredUp: Boolean = false,
)

data class PiranhaPlant(
    val id: Long,
    var x: Float,
    val baseY: Float,
    val maxRiseHeight: Float,
    val scale: Float = 1f,
    var timer: Float = 0f,
    var currentRise: Float = 0f,
    var animTime: Float = 0f,
    var retreating: Boolean = false,
    var lungeOffset: Float = 0f,
)

data class FallingSpike(
    val id: Long,
    var x: Float,
    var y: Float = 38f,
    var vy: Float = 0f,
    val scale: Float = 1f,
    var warnTimer: Float = 0.72f,
    var falling: Boolean = false,
    var dustSpawnTimer: Float = 0f,
)

data class BgBat(
    val id: Long,
    var x: Float,
    var y: Float,
    val speed: Float,
    val scale: Float,
    val phase: Float,
    val isHanging: Boolean = false,
    val waveAmp: Float = 26f,
    val waveFreq: Float = 3.8f,
    val flapRate: Float = 9.5f,
    val alpha: Float = 0.65f,
    var vy: Float = 0f,
    val driftY: Float = 0f,
)

data class DarkCaveEntrance(
    val id: Long,
    var x: Float,
    val width: Float = 260f,
    var dragonTriggered: Boolean = false,
)

data class GroundSwordRelic(
    val id: Long,
    var x: Float,
    val scale: Float = 1f,
)

data class UltraWaveEffect(
    val id: Long,
    var originX: Float,
    var originY: Float,
    var timer: Float = 0f,
    val duration: Float = 1.05f,
) {
    val progress: Float get() = (timer / duration).coerceIn(0f, 1f)
    val finished: Boolean get() = timer >= duration
}

data class GameSnapshot(
    val phase: GamePhase = GamePhase.READY,
    val score: Long = 0L,
    val blood: Long = 0L,
    val batFriends: Long = 0L,
    val lives: Int = 3,
    val maxLives: Int = 3,
    val combo: Int = 0,
    val bestCombo: Long = 0L,
    val dragonsSurvived: Long = 0L,
    val inversions: Long = 0L,
    val distance: Long = 0L,
    val isUpsideDown: Boolean = false,
    val hasShield: Boolean = false,
    val shieldCharges: Int = 0,
    val magnetActive: Boolean = false,
    val magnetSecondsLeft: Int = 0,
    val doubleScoreSecondsLeft: Int = 0,
    val energyCharge: Float = 0f,
    val energyUsesThisRun: Int = 0,
    val dragonActive: Boolean = false,
    val bannerText: String? = null,
)
