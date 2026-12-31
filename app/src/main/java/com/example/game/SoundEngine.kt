package com.example.game

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.tanh
import kotlin.random.Random

/**
 * Game audio engine that layers real underground cave ambience recordings
 * (dripping cave water, bat house ambience, and distant bat chirps) via MediaPlayer
 * when a [Context] is supplied, with an automatic procedural cave-air fallback,
 * plus multi-layered realistic SFX (metallic coins, leathery wing flaps,
 * guttural dragon roar, crackling thunder, bone/rock crushes, and organ game-over).
 */
class SoundEngine(context: Context? = null) {
    private val appContext: Context? = context?.applicationContext
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    private class ActiveOneShot(val samples: FloatArray, var index: Int = 0)

    private class AmbientLayer(
        val resId: Int,
        val baseGain: Float,
        var player: MediaPlayer? = null,
    )

    private val mediaLock = Any()
    private val oneShotPlayers = mutableListOf<MediaPlayer>()
    private val ambientLayers = listOf(
        AmbientLayer(resId = R.raw.bg_cave_water_drips, baseGain = 0.26f),
        AmbientLayer(resId = R.raw.bg_bat_house, baseGain = 0.22f),
        AmbientLayer(resId = R.raw.bg_bat_chirping, baseGain = 0.14f),
    )

    @Volatile
    private var ambientWanted: Boolean = false
    private var darkHorrorJob: Job? = null
    private var occasionalHorrorPlayer: MediaPlayer? = null

    @Volatile
    var enabled: Boolean = true

    @Volatile
    var effectsEnabled: Boolean = true

    @Volatile
    var soundVolume: Float = 1f
        set(value) {
            field = value.coerceIn(0f, 1f)
        }

    @Volatile
    var effectsVolume: Float = 1f
        set(value) {
            val clamped = value.coerceIn(0f, 1f)
            field = clamped
            runCatching { activeMusicTrack?.setVolume((clamped * FALLBACK_AMBIENT_GAIN).coerceIn(0f, 1f)) }
            updateAmbientVolumes(clamped)
        }

    @Volatile
    private var activeMusicTrack: AudioTrack? = null

    @Volatile
    private var released: Boolean = false

    private var musicJob: Job? = null
    private var cachedCaveAirLoop: FloatArray? = null

    private companion object {
        const val MASTER_SFX_GAIN = 0.42f
        const val FALLBACK_AMBIENT_GAIN = 0.40f
        const val HORROR_AMBIENT_BASE_GAIN = 0.38f
        const val BAT_SWARM_SFX_GAIN = 0.36f
        const val DRAGON_GROWL_SFX_GAIN = 0.56f
    }

    /** Starts the layered cave & bat background ambience (controlled by effectsEnabled / music toggle). */
    fun startHorrorMusic() {
        if (released) return
        if (!effectsEnabled) {
            stopHorrorMusic()
            return
        }
        ambientWanted = true
        ensureDarkHorrorBedRunning()

        val ctx = appContext
        if (ctx != null) {
            // Fast path: resume already-prepared MediaPlayer layers immediately without reloading.
            val allPrepared = synchronized(mediaLock) {
                if (released || !ambientWanted || !effectsEnabled) return@synchronized true
                val vol = effectsVolume.coerceIn(0f, 1f)
                var preparedCount = 0
                ambientLayers.forEach { layer ->
                    val p = layer.player ?: return@forEach
                    preparedCount++
                    val gain = (layer.baseGain * vol).coerceIn(0f, 1f)
                    runCatching { p.setVolume(gain, gain) }
                    runCatching { if (!p.isPlaying) p.start() }
                }
                preparedCount == ambientLayers.size
            }
            if (allPrepared) return

            if (musicJob?.isActive == true) return
            musicJob = scope.launch(Dispatchers.IO) {
                val started = startAmbientMediaPlayers(ctx)
                if (!started && isActive && !released && ambientWanted && effectsEnabled) {
                    runProceduralCaveAmbience()
                }
            }
            return
        }

        if (musicJob?.isActive == true) return
        musicJob = scope.launch(Dispatchers.IO) {
            runProceduralCaveAmbience()
        }
    }

    private fun ensureDarkHorrorBedRunning() {
        val ctx = appContext ?: return
        if (released || !ambientWanted || !effectsEnabled) return
        if (darkHorrorJob?.isActive == true) return
        darkHorrorJob = scope.launch(Dispatchers.IO) {
            val rng = Random(System.nanoTime())
            // Let the cave drips and bats settle first, then fade in the dark horror ambience occasionally
            var waitMs = rng.nextLong(6_000L, 10_000L)
            while (isActive && ambientWanted && effectsEnabled && !released) {
                delay(waitMs)
                if (!isActive || !ambientWanted || !effectsEnabled || released) break

                val playDurationMs = playOccasionalHorrorAmbience(ctx)
                val gapMs = rng.nextLong(18_000L, 32_000L)
                waitMs = if (playDurationMs > 0L) playDurationMs + gapMs else gapMs
            }
        }
    }

    private fun playOccasionalHorrorAmbience(context: Context): Long {
        if (released || !ambientWanted || !effectsEnabled) return 0L
        releaseOccasionalHorrorPlayer()
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()
        return runCatching {
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(audioAttrs)
                context.resources.openRawResourceFd(R.raw.bg_dark_horror_ambient).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                mp.isLooping = false
                mp.setOnCompletionListener { player ->
                    synchronized(mediaLock) {
                        if (occasionalHorrorPlayer === player) {
                            occasionalHorrorPlayer = null
                        }
                    }
                    runCatching { player.release() }
                }
                mp.setOnErrorListener { player, _, _ ->
                    synchronized(mediaLock) {
                        if (occasionalHorrorPlayer === player) {
                            occasionalHorrorPlayer = null
                        }
                    }
                    runCatching { player.release() }
                    true
                }
                mp.prepare()
                val durationMs = mp.duration.toLong().coerceIn(0L, 60_000L)
                val gain = (HORROR_AMBIENT_BASE_GAIN * effectsVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                mp.setVolume(gain, gain)
                var discard = false
                synchronized(mediaLock) {
                    if (released || !ambientWanted || !effectsEnabled) {
                        discard = true
                    } else {
                        occasionalHorrorPlayer = mp
                    }
                }
                if (discard) {
                    runCatching { mp.release() }
                    return@runCatching 0L
                }
                mp.start()
                durationMs
            } catch (t: Throwable) {
                synchronized(mediaLock) {
                    if (occasionalHorrorPlayer === mp) {
                        occasionalHorrorPlayer = null
                    }
                }
                runCatching { mp.release() }
                throw t
            }
        }.getOrDefault(0L)
    }

    private fun releaseOccasionalHorrorPlayer() {
        val player = synchronized(mediaLock) {
            occasionalHorrorPlayer.also { occasionalHorrorPlayer = null }
        } ?: return
        runCatching { if (player.isPlaying) player.stop() }
        runCatching { player.release() }
    }

    private fun startAmbientMediaPlayers(context: Context): Boolean {
        var preparedCount = 0
        val audioAttrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        for (layer in ambientLayers) {
            if (released || !ambientWanted || !effectsEnabled) break
            val alreadyExists = synchronized(mediaLock) { layer.player != null }
            if (alreadyExists) {
                preparedCount++
                continue
            }

            val created = runCatching {
                val mp = MediaPlayer()
                try {
                    mp.setAudioAttributes(audioAttrs)
                    context.resources.openRawResourceFd(layer.resId).use { afd ->
                        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                    mp.isLooping = true
                    mp.prepare()
                    val gain = (layer.baseGain * effectsVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                    mp.setVolume(gain, gain)
                    mp
                } catch (t: Throwable) {
                    runCatching { mp.release() }
                    throw t
                }
            }.getOrNull() ?: continue

            var discardPlayer = false
            synchronized(mediaLock) {
                if (released) {
                    discardPlayer = true
                } else if (layer.player != null) {
                    discardPlayer = true
                } else {
                    layer.player = created
                    preparedCount++
                    if (ambientWanted && effectsEnabled) {
                        val gain = (layer.baseGain * effectsVolume.coerceIn(0f, 1f)).coerceIn(0f, 1f)
                        runCatching { created.setVolume(gain, gain) }
                        runCatching { created.start() }
                    }
                }
            }
            if (discardPlayer) {
                runCatching { created.release() }
            }
        }
        return preparedCount > 0
    }

    private fun updateAmbientVolumes(masterVolume: Float) {
        synchronized(mediaLock) {
            val clamped = masterVolume.coerceIn(0f, 1f)
            ambientLayers.forEach { layer ->
                val player = layer.player ?: return@forEach
                val gain = (layer.baseGain * clamped).coerceIn(0f, 1f)
                runCatching { player.setVolume(gain, gain) }
            }
            occasionalHorrorPlayer?.let { player ->
                val gain = (HORROR_AMBIENT_BASE_GAIN * clamped).coerceIn(0f, 1f)
                runCatching { player.setVolume(gain, gain) }
            }
        }
    }

    private fun pauseAmbientPlayers() {
        synchronized(mediaLock) {
            ambientLayers.forEach { layer ->
                val player = layer.player ?: return@forEach
                runCatching {
                    if (player.isPlaying) {
                        player.pause()
                    }
                }
            }
        }
    }

    private fun releaseAmbientPlayers() {
        synchronized(mediaLock) {
            ambientLayers.forEach { layer ->
                val player = layer.player ?: return@forEach
                layer.player = null
                runCatching {
                    if (player.isPlaying) player.stop()
                }
                runCatching { player.release() }
            }
        }
    }

    private suspend fun kotlinx.coroutines.CoroutineScope.runProceduralCaveAmbience() {
        val airLoop = cachedCaveAirLoop ?: synthesizeCaveAirBed().also { cachedCaveAirLoop = it }
        var track: AudioTrack? = null
        try {
            val minBuf = AudioTrack.getMinBufferSize(
                sampleRate,
                AudioFormat.CHANNEL_OUT_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
            ).coerceAtLeast(4096)
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(minBuf * 2)
                .setTransferMode(AudioTrack.MODE_STREAM)
                .build()
            activeMusicTrack = track
            runCatching { track.setVolume((effectsVolume * FALLBACK_AMBIENT_GAIN).coerceIn(0f, 1f)) }
            track.play()

            val chunkSize = 2048
            val outBuf = ShortArray(chunkSize)
            val activeEvents = ArrayList<ActiveOneShot>(6)
            val rng = Random(System.nanoTime())
            var airOffset = 0
            // Schedule first water drop & subtle bat sound naturally so ambience feels alive immediately
            var nextDropIn = (sampleRate * rng.nextDouble(0.7, 1.6)).toInt()
            var nextBatIn = (sampleRate * rng.nextDouble(2.4, 4.2)).toInt()
            var pendingDoubleDrip = false

            while (isActive && ambientWanted && effectsEnabled) {
                runCatching { track.setVolume((effectsVolume * FALLBACK_AMBIENT_GAIN).coerceIn(0f, 1f)) }
                for (i in 0 until chunkSize) {
                    var sample = airLoop[airOffset]
                    airOffset++
                    if (airOffset >= airLoop.size) airOffset = 0

                    nextDropIn--
                    if (nextDropIn <= 0) {
                        activeEvents.add(ActiveOneShot(synthesizeCaveWaterDrop(rng)))
                        if (!pendingDoubleDrip && rng.nextDouble() < 0.28) {
                            // Occasional natural stalactite double-drip
                            pendingDoubleDrip = true
                            nextDropIn = (sampleRate * rng.nextDouble(0.28, 0.58)).toInt()
                        } else {
                            pendingDoubleDrip = false
                            nextDropIn = (sampleRate * rng.nextDouble(1.8, 5.2)).toInt()
                        }
                    }

                    nextBatIn--
                    if (nextBatIn <= 0) {
                        activeEvents.add(ActiveOneShot(synthesizeCaveBatEvent(rng)))
                        nextBatIn = (sampleRate * rng.nextDouble(3.8, 8.8)).toInt()
                    }

                    var eIdx = activeEvents.size - 1
                    while (eIdx >= 0) {
                        val ev = activeEvents[eIdx]
                        sample += ev.samples[ev.index]
                        ev.index++
                        if (ev.index >= ev.samples.size) {
                            activeEvents.removeAt(eIdx)
                        }
                        eIdx--
                    }

                    val limited = tanh(sample.toDouble() * 1.15) * 0.68
                    outBuf[i] = (limited * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                track.write(outBuf, 0, chunkSize)
            }
        } catch (_: Exception) {
            // Safely ignore on headless devices without audio sink
        } finally {
            activeMusicTrack = null
            try {
                track?.pause()
                track?.flush()
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }

    fun stopHorrorMusic() {
        ambientWanted = false
        musicJob?.cancel()
        musicJob = null
        darkHorrorJob?.cancel()
        darkHorrorJob = null
        pauseAmbientPlayers()
        releaseOccasionalHorrorPlayer()
        activeMusicTrack?.let { track ->
            runCatching {
                track.pause()
                track.flush()
            }
        }
        activeMusicTrack = null
    }

    /** Pause all active audio when app moves to background or is interrupted. */
    fun pauseAll() {
        stopHorrorMusic()
    }

    /** Release cached audio players/buffers and cancel background audio scope when UI root is disposed. */
    fun release() {
        released = true
        ambientWanted = false
        stopHorrorMusic()
        releaseAmbientPlayers()
        releaseOccasionalHorrorPlayer()
        releaseOneShotPlayers()
        cachedCaveAirLoop = null
        scope.cancel()
    }

    private fun releaseOneShotPlayers() {
        synchronized(mediaLock) {
            val copy = oneShotPlayers.toList()
            oneShotPlayers.clear()
            copy.forEach { mp ->
                runCatching { if (mp.isPlaying) mp.stop() }
                runCatching { mp.release() }
            }
        }
    }

    private fun playRawOneShot(resId: Int, gain: Float = 0.85f): Boolean {
        val ctx = appContext ?: return false
        if (released || !enabled) return false
        val vol = (soundVolume.coerceIn(0f, 1f) * gain).coerceIn(0f, 1f)
        if (vol <= 0.001f) return true
        return runCatching {
            val audioAttrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val mp = MediaPlayer()
            try {
                mp.setAudioAttributes(audioAttrs)
                ctx.resources.openRawResourceFd(resId).use { afd ->
                    mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                }
                mp.setVolume(vol, vol)
                mp.setOnCompletionListener { player ->
                    synchronized(mediaLock) { oneShotPlayers.remove(player) }
                    runCatching { player.release() }
                }
                mp.setOnErrorListener { player, _, _ ->
                    synchronized(mediaLock) { oneShotPlayers.remove(player) }
                    runCatching { player.release() }
                    true
                }
                mp.prepare()
                synchronized(mediaLock) {
                    if (released) {
                        runCatching { mp.release() }
                        return@runCatching false
                    }
                    oneShotPlayers.add(mp)
                }
                mp.start()
                true
            } catch (t: Throwable) {
                synchronized(mediaLock) { oneShotPlayers.remove(mp) }
                runCatching { mp.release() }
                throw t
            }
        }.getOrDefault(false)
    }

    fun playFlap(upsideDown: Boolean) {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizeWingFlap(upsideDown))
        }
    }

    fun playCoin(doubled: Boolean = false) {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeCoinClink(doubled))
        }
    }

    fun playBlood(combo: Int) {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeBloodPickup(combo))
        }
    }

    fun playHeartPickup() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizePowerupChime(doubleChord = false, baseHz = 440.0, warmHeart = true))
        }
    }

    fun playFriend() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeFriendChirp())
        }
    }

    fun playBatSwarm() {
        if (released || !enabled) return
        scope.launch(Dispatchers.IO) {
            if (!playRawOneShot(R.raw.sfx_bat_swarm, gain = BAT_SWARM_SFX_GAIN)) {
                playPcm(synthesizeBatSwarm())
            }
        }
    }

    fun playSpiderDrop() {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizeSpiderDrop())
        }
    }

    fun playPiranhaSnap() {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizePiranhaSnap())
        }
    }

    fun playSpikeFall() {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizeSpikeFall())
        }
    }

    fun playSpikeImpact() {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizeSpikeImpact())
        }
    }

    fun playDarkStorm() {
        if (released || !enabled) return
        scope.launch {
            playPcm(synthesizeDarkStorm())
        }
    }

    fun playInvert() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeGravityWhoosh())
        }
    }

    fun playThunder() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeLightningThunder())
        }
    }

    fun playHit() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeCrushImpact())
        }
    }

    fun playShield() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizePowerupChime(doubleChord = true, baseHz = 523.25, warmHeart = false))
        }
    }

    fun playDragonRoar() {
        if (released || !enabled) return
        scope.launch(Dispatchers.IO) {
            if (!playRawOneShot(R.raw.sfx_dragon_growl, gain = DRAGON_GROWL_SFX_GAIN)) {
                playPcm(synthesizeDragonRoar())
            }
        }
    }

    fun playUltraWave() {
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeUltraWave())
        }
    }

    fun playGameOver() {
        stopHorrorMusic()
        if (!enabled) return
        scope.launch {
            playPcm(synthesizeHorrorGameOver())
        }
    }

    private fun synthesizeUltraWave(): ShortArray {
        val durationMs = 950
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        var phaseHigh = 0.0
        var phaseMid = 0.0
        var phaseSub = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            // High ultrasonic bat sonar sweep pulsating downward while echoing
            val pulseMod = 0.55 + 0.45 * sin(2.0 * PI * 14.0 * t)
            val highFreq = 3200.0 * exp(-u * 1.45) + 920.0
            val midFreq = 1280.0 * exp(-u * 1.6) + 260.0
            val subFreq = 180.0 * exp(-u * 2.2) + 48.0
            phaseHigh += 2.0 * PI * highFreq / sampleRate
            phaseMid += 2.0 * PI * midFreq / sampleRate
            phaseSub += 2.0 * PI * subFreq / sampleRate
            val env = (1.0 - exp(-t * 48.0)) * exp(-u * 2.15)
            val wave = (
                sin(phaseHigh) * 0.42 * pulseMod +
                    sin(phaseMid) * 0.36 +
                    sin(phaseSub) * 0.48
                ) * env
            buf[i] = (tanh(wave * 1.55) * 0.62 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    // --- Seamless 8-second underground limestone cave air bed ---
    private fun synthesizeCaveAirBed(): FloatArray {
        val durationSec = 8.0
        val samples = (sampleRate * durationSec).toInt()
        val rawBuf = FloatArray(samples)
        val rng = Random(2026L)

        var brown = 0.0
        var lpSub = 0.0
        var lpAir1 = 0.0
        var lpAir2 = 0.0
        var hollowLp = 0.0
        var hollowPrev = 0.0

        for (i in 0 until samples) {
            val loopT = i.toDouble() / samples
            val twoPiT = 2.0 * PI * loopT
            val white = rng.nextDouble(-1.0, 1.0)

            // 1. Deep subterranean room rumble (slow brownian air mass)
            brown = (brown + white * 0.032).coerceIn(-1.0, 1.0)
            brown *= 0.996
            lpSub += (brown - lpSub) * 0.012
            val subSwell = 0.78 + 0.22 * sin(twoPiT)
            val deepCave = lpSub * 0.92 * subSwell

            // 2. Damp cavern airflow / distant tunnel breeze (slow sweeping filter)
            val cut = 0.016 + 0.014 * (0.5 + 0.5 * sin(twoPiT * 2.0 + 0.7))
            lpAir1 += (white - lpAir1) * cut
            lpAir2 += (lpAir1 - lpAir2) * (cut * 1.25)
            val breezeMod = 0.62 + 0.38 * cos(twoPiT + 0.4)
            val caveAir = lpAir2 * 0.62 * breezeMod

            // 3. Subtle hollow stone-tunnel resonance (soft mid-low air band)
            hollowLp += (white - hollowLp) * (0.048 + 0.018 * sin(twoPiT * 3.0))
            val hollowBand = hollowLp - hollowPrev
            hollowPrev += (hollowLp - hollowPrev) * 0.022
            val stoneResonance = hollowBand * 0.14 * (0.6 + 0.4 * sin(twoPiT * 2.0))

            rawBuf[i] = (deepCave + caveAir + stoneResonance).toFloat()
        }

        // Cross-fade last/first 0.4s so the cave air loops seamlessly without any click
        val fadeLen = (sampleRate * 0.4).toInt()
        val buf = rawBuf.copyOf()
        for (i in 0 until fadeLen) {
            val u = i.toFloat() / fadeLen
            val w = 0.5f - 0.5f * cos(PI * u).toFloat()
            val tailIdx = samples - fadeLen + i
            buf[i] = rawBuf[tailIdx] * (1f - w) + rawBuf[i] * w
        }
        return buf
    }

    // --- Realistic echoing limestone water droplet (Minnaert bubble plink + cave reflections) ---
    private fun synthesizeCaveWaterDrop(rng: Random): FloatArray {
        val durationSec = 1.25
        val samples = (sampleRate * durationSec).toInt()
        val buf = FloatArray(samples)

        val baseFreq = rng.nextDouble(860.0, 2120.0)
        val pitchRise = rng.nextDouble(0.42, 0.78)
        val riseRate = rng.nextDouble(58.0, 92.0)
        val decayRate = rng.nextDouble(18.0, 28.0)
        val volume = rng.nextDouble(0.18, 0.36)

        val dryLen = (sampleRate * 0.18).toInt().coerceAtMost(samples)
        val dry = FloatArray(dryLen)
        var phase = 0.0
        for (i in 0 until dryLen) {
            val t = i.toDouble() / sampleRate
            // Natural water-drop bubble resonance rises smoothly right after surface pinch-off
            val f = baseFreq * (1.0 + pitchRise * (1.0 - exp(-t * riseRate)))
            phase += 2.0 * PI * f / sampleRate
            val env = (1.0 - exp(-t * 420.0)) * exp(-t * decayRate)
            val click = rng.nextDouble(-1.0, 1.0) * exp(-t * 620.0) * 0.18
            val drop = (sin(phase) * 0.88 + sin(phase * 2.0) * 0.14) * env + click
            dry[i] = (drop * volume).toFloat()
        }

        // Add direct drop + damped multi-tap cavern stone echoes
        val tapDelays = doubleArrayOf(0.0, 0.16 + rng.nextDouble(0.0, 0.04), 0.33 + rng.nextDouble(0.0, 0.05), 0.54 + rng.nextDouble(0.0, 0.07), 0.78 + rng.nextDouble(0.0, 0.09))
        val tapGains = doubleArrayOf(1.0, 0.40, 0.24, 0.14, 0.07)
        val tapSmoothing = doubleArrayOf(1.0, 0.52, 0.34, 0.24, 0.18)
        for (tIdx in tapDelays.indices) {
            val offset = (tapDelays[tIdx] * sampleRate).toInt()
            val gain = tapGains[tIdx].toFloat()
            val lpAlpha = tapSmoothing[tIdx].toFloat()
            var lp = 0f
            for (i in dry.indices) {
                val dst = offset + i
                if (dst >= samples) break
                lp += (dry[i] - lp) * lpAlpha
                buf[dst] += lp * gain
            }
        }
        return buf
    }

    // --- Soft distant cave bat sounds (tiny echolocation chirps or faint passing wing flutter) ---
    private fun synthesizeCaveBatEvent(rng: Random): FloatArray {
        return if (rng.nextDouble() < 0.72) {
            synthesizeDistantBatChirps(rng)
        } else {
            synthesizeDistantBatFlutter(rng)
        }
    }

    private fun synthesizeDistantBatChirps(rng: Random): FloatArray {
        val durationSec = 1.15
        val samples = (sampleRate * durationSec).toInt()
        val buf = FloatArray(samples)
        val dry = FloatArray((sampleRate * 0.55).toInt())

        val chirpCount = rng.nextInt(2, 5)
        var cursorSec = 0.02
        val overallGain = rng.nextDouble(0.075, 0.14)
        var lp = 0.0

        for (c in 0 until chirpCount) {
            val chirpDur = rng.nextDouble(0.026, 0.052)
            val startF = rng.nextDouble(4100.0, 6200.0)
            val endF = startF * rng.nextDouble(0.46, 0.62)
            val startIdx = (cursorSec * sampleRate).toInt()
            val len = (chirpDur * sampleRate).toInt()
            val chirpAmp = rng.nextDouble(0.55, 1.0)
            var phase = 0.0

            for (i in 0 until len) {
                val dst = startIdx + i
                if (dst >= dry.size) break
                val u = i.toDouble() / len
                val freq = startF * exp(-u * 1.15) + (endF - startF * exp(-1.15)) * u
                phase += 2.0 * PI * freq / sampleRate
                val env = sin(PI * u).let { it * it }
                val sig = (sin(phase) * 0.85 + sin(phase * 1.5) * 0.12) * env * chirpAmp * overallGain
                // Gentle air damping so high bat ticks sound far away and never harsh
                lp += (sig - lp) * 0.62
                dry[dst] += lp.toFloat()
            }
            cursorSec += chirpDur + rng.nextDouble(0.055, 0.115)
        }

        // Soft stone cavern echo trail
        val tapDelays = doubleArrayOf(0.0, 0.19, 0.38, 0.56)
        val tapGains = doubleArrayOf(1.0, 0.36, 0.18, 0.09)
        val tapSmooth = doubleArrayOf(0.85, 0.45, 0.30, 0.20)
        for (tIdx in tapDelays.indices) {
            val offset = (tapDelays[tIdx] * sampleRate).toInt()
            val gain = tapGains[tIdx].toFloat()
            val alpha = tapSmooth[tIdx].toFloat()
            var echoLp = 0f
            for (i in dry.indices) {
                val dst = offset + i
                if (dst >= samples) break
                echoLp += (dry[i] - echoLp) * alpha
                buf[dst] += echoLp * gain
            }
        }
        return buf
    }

    private fun synthesizeDistantBatFlutter(rng: Random): FloatArray {
        val durationSec = rng.nextDouble(0.55, 0.90)
        val samples = (sampleRate * durationSec).toInt()
        val buf = FloatArray(samples)
        val flapRate = rng.nextDouble(11.5, 15.5)
        val gain = rng.nextDouble(0.14, 0.24)
        var lp = 0.0
        var prevLp = 0.0

        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val passEnv = sin(PI * u).let { it * it }
            val flapMod = 0.35 + 0.65 * (0.5 + 0.5 * sin(2.0 * PI * flapRate * t))
            val n = rng.nextDouble(-1.0, 1.0)
            lp += (n - lp) * 0.14
            val bp = lp - prevLp
            prevLp += (lp - prevLp) * 0.045
            buf[i] = (bp * passEnv * flapMod * gain).toFloat()
        }
        return buf
    }

    // --- Realistic SFX synthesizers ---

    private fun synthesizeCoinClink(doubled: Boolean): ShortArray {
        val durationMs = if (doubled) 340 else 250
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        val base = if (doubled) 2480.0 else 2180.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            // Sharp metallic clink transient + rich inharmonic bell partials
            val hitClick = rng.nextDouble(-1.0, 1.0) * exp(-t * 420.0) * 0.35
            val partial1 = sin(2.0 * PI * base * t) * exp(-t * 14.0) * 0.42
            val partial2 = sin(2.0 * PI * base * 1.52 * t) * exp(-t * 18.0) * 0.28
            val partial3 = sin(2.0 * PI * base * 2.71 * t) * exp(-t * 28.0) * 0.18
            val partial4 = sin(2.0 * PI * base * 4.07 * t) * exp(-t * 42.0) * 0.11
            var value = hitClick + partial1 + partial2 + partial3 + partial4
            if (doubled && t > 0.085) {
                val t2 = t - 0.085
                val b2 = base * 1.25
                value += (
                    sin(2.0 * PI * b2 * t2) * exp(-t2 * 13.0) * 0.40 +
                        sin(2.0 * PI * b2 * 2.71 * t2) * exp(-t2 * 26.0) * 0.16
                    )
            }
            buf[i] = (tanh(value * 1.2) * 0.48 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeWingFlap(upsideDown: Boolean): ShortArray {
        val durationMs = 155
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var prevLp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            // Realistic leathery air-whoosh envelope (soft rise, peak mid-stroke, brisk decay)
            val whooshEnv = sin(PI * u).let { it * it }
            val n = rng.nextDouble(-1.0, 1.0)
            // Bandpass sweeps low->mid->low like air pushed by leathery membrane
            val cut = if (upsideDown) 0.14 + 0.10 * sin(PI * u) else 0.11 + 0.13 * sin(PI * u)
            lp += (n - lp) * cut
            val bp = lp - prevLp
            prevLp += (lp - prevLp) * 0.04
            val thump = sin(2.0 * PI * (if (upsideDown) 92.0 else 78.0) * t) * exp(-t * 28.0) * 0.25
            val valOut = (bp * 2.4 * whooshEnv + thump * whooshEnv) * 0.58
            buf[i] = (tanh(valOut * 1.3) * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeSpiderDrop(): ShortArray {
        val durationMs = 420
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var prevLp = 0.0
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            // Rapid descending taut silk zip
            val zipFreq = 1950.0 * exp(-u * 2.2) + 340.0
            phase += 2.0 * PI * zipFreq / sampleRate
            val silk = sin(phase) * exp(-t * 11.0) * 0.16
            // Creepy chitin leg-skitter clicks
            val skitterGate = if (sin(2.0 * PI * 36.0 * t) > 0.35) 1.0 else 0.18
            val n = rng.nextDouble(-1.0, 1.0)
            lp += (n - lp) * 0.28
            val bp = lp - prevLp
            prevLp += (lp - prevLp) * 0.09
            val skitter = bp * skitterGate * sin(PI * u) * 0.85
            val out = tanh((silk + skitter) * 1.4) * 0.46
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizePiranhaSnap(): ShortArray {
        val durationMs = 360
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val n = rng.nextDouble(-1.0, 1.0)
            // Fibrous vine rush-up
            lp += (n - lp) * (0.14 + 0.16 * u)
            val vine = lp * sin(PI * u) * 0.42
            // Sharp snapping jaw clack at t = 0.11s and quick second bite at t = 0.24s
            var snap = 0.0
            if (t >= 0.10) {
                val dt = t - 0.10
                val f = 420.0 * exp(-dt * 38.0) + 92.0
                phase += 2.0 * PI * f / sampleRate
                snap += (sin(phase) * 0.65 + n * exp(-dt * 55.0) * 0.68) * exp(-dt * 24.0)
            }
            if (t >= 0.23) {
                val dt = t - 0.23
                snap += (sin(2.0 * PI * (310.0 * exp(-dt * 36.0) + 76.0) * dt) * 0.48 + n * exp(-dt * 58.0) * 0.42) * exp(-dt * 28.0)
            }
            val out = tanh((vine + snap * 0.92) * 1.55) * 0.56
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeSpikeFall(): ShortArray {
        val durationMs = 520
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var whistlePhase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val n = rng.nextDouble(-1.0, 1.0)
            // Initial brittle stone/ice snap cracking off the ceiling
            val crack = (n * exp(-t * 62.0) * 0.72 + sin(2.0 * PI * 1480.0 * t) * exp(-t * 48.0) * 0.34)
            // Eerie whistling air drop falling downward
            val wf = 1120.0 * exp(-u * 1.45) + 210.0
            whistlePhase += 2.0 * PI * wf / sampleRate
            lp += (n - lp) * (0.20 * (1.0 - u * 0.55))
            val whistle = (sin(whistlePhase) * 0.22 + lp * 0.36) * sin(PI * u)
            val out = tanh((crack + whistle) * 1.35) * 0.50
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeSpikeImpact(): ShortArray {
        val durationMs = 340
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val n = rng.nextDouble(-1.0, 1.0)
            val thud = sin(2.0 * PI * (120.0 * exp(-t * 20.0) + 38.0) * t) * exp(-t * 16.0) * 0.72
            lp += (n - lp) * 0.34
            val shatter = (lp * exp(-t * 18.0) * 0.65) + (n * exp(-t * 42.0) * 0.42)
            val tink = sin(2.0 * PI * 2150.0 * t) * exp(-t * 30.0) * 0.14
            val out = tanh((thud + shatter + tink) * 1.45) * 0.58
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeDarkStorm(): ShortArray {
        val durationMs = 1550
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp1 = 0.0
        var lp2 = 0.0
        var lpSub = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val n = rng.nextDouble(-1.0, 1.0)
            // Sweeping dark cavern wind gust
            val cut = 0.035 + 0.11 * sin(PI * u)
            lp1 += (n - lp1) * cut
            lp2 += (lp1 - lp2) * (cut * 0.75)
            val windEnv = sin(PI * u)
            val wind = (lp1 - lp2) * 3.2 * windEnv * 0.65
            // Deep rolling background storm rumble
            lpSub += (n - lpSub) * 0.028
            val rumbleEnv = (1.0 - exp(-t * 9.0)) * exp(-u * 1.45)
            val rumble = lpSub * 3.8 * rumbleEnv * (0.72 + 0.28 * sin(2.0 * PI * 3.1 * t))
            val out = tanh((wind + rumble) * 1.35) * 0.56
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeDragonRoar(): ShortArray {
        val durationMs = 1380
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random(991L)
        var lp1 = 0.0
        var lp2 = 0.0
        var phase = 0.0
        var phase2 = 0.0
        var modPhase = 0.0
        val echoDelay = (sampleRate * 0.24).toInt()
        val dry = FloatArray(samples)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val attack = 1.0 - exp(-t * 16.0)
            val decay = exp(-(u - 0.22).coerceAtLeast(0.0) * 2.15)
            val env = attack * decay
            // Terrifying guttural dual-oscillator monster roar dropping deep into sub-chest rumble
            val baseFreq = 104.0 - 62.0 * u + sin(2.0 * PI * 7.8 * t) * 11.0
            modPhase += 2.0 * PI * (baseFreq * 0.49) / sampleRate
            val fm = sin(modPhase) * 3.4
            phase += 2.0 * PI * baseFreq / sampleRate
            phase2 += 2.0 * PI * (baseFreq * 0.51) / sampleRate
            val growl = sin(phase + fm) * 0.58 + sin(phase * 2.0 + fm * 0.75) * 0.32 + sin(phase2) * 0.44

            // Scorching cavernous throat breath
            val raw = rng.nextDouble(-1.0, 1.0)
            val cut = 0.14 + 0.20 * (1.0 - u)
            lp1 += (raw - lp1) * cut
            lp2 += (lp1 - lp2) * (cut * 0.58)
            val breath = (lp1 - lp2) * 3.6
            dry[i] = (tanh((growl * 0.78 + breath * 0.92) * 2.15) * env).toFloat()
        }
        for (i in 0 until samples) {
            val echo = if (i >= echoDelay) dry[i - echoDelay] * 0.32f else 0f
            val combined = tanh((dry[i] + echo).toDouble() * 1.15) * 0.72
            buf[i] = (combined * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeLightningThunder(): ShortArray {
        val durationMs = 1650
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var rumbleLp = 0.0
        var rumbleLp2 = 0.0
        var crackHp = 0.0
        var lastRaw = 0.0
        var rainLp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val raw = rng.nextDouble(-1.0, 1.0)
            // 1. Razor-sharp electric bolt snap & double arc crackle
            crackHp = (raw - lastRaw) * 0.74 + crackHp * 0.26
            lastRaw = raw
            val crackEnv = exp(-t * 24.0) +
                (if (t in 0.05..0.14) 0.58 * exp(-(t - 0.05) * 44.0) else 0.0) +
                (if (t in 0.19..0.28) 0.35 * exp(-(t - 0.19) * 38.0) else 0.0)
            val crack = crackHp * crackEnv * 0.68

            // 2. Massive rolling storm thunderclap echo
            val rumbleMod = 0.64 + 0.36 * sin(2.0 * PI * 3.8 * t + sin(2.0 * PI * 1.6 * t))
            rumbleLp += (raw - rumbleLp) * 0.038
            rumbleLp2 += (rumbleLp - rumbleLp2) * 0.032
            val rumbleEnv = (1.0 - exp(-t * 20.0)) * exp(-t * 1.62)
            val subBoom = sin(2.0 * PI * (60.0 - 26.0 * u) * t) * exp(-t * 3.4) * 0.36

            // 3. Brief rushing rain/wind storm hiss behind the thunder
            rainLp += (raw - rainLp) * 0.16
            val rainEnv = sin(PI * u) * exp(-u * 0.8)
            val stormAir = rainLp * rainEnv * 0.24

            val out = tanh((crack + rumbleLp2 * 4.2 * rumbleEnv * rumbleMod + subBoom + stormAir) * 1.4) * 0.66
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeCrushImpact(): ShortArray {
        val durationMs = 270
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val raw = rng.nextDouble(-1.0, 1.0)
            // Deep heavy body/rock punch
            val punchFreq = 135.0 * exp(-t * 18.0) + 36.0
            val punch = sin(2.0 * PI * punchFreq * t) * exp(-t * 16.0) * 0.72
            // Crunchy splintering stone/bone crack
            lp += (raw - lp) * 0.38
            val crunchEnv = exp(-t * 22.0) * (0.65 + 0.35 * sin(2.0 * PI * 52.0 * t))
            val grit = raw * exp(-t * 68.0) * 0.45
            val out = tanh((punch + lp * crunchEnv * 1.15 + grit) * 1.65) * 0.62
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeHorrorGameOver(): ShortArray {
        val durationMs = 1300
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random(77L)
        var lp = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val env = (1.0 - exp(-t * 32.0)) * exp(-t * 1.95)
            // Descending haunted organ / brass minor-second sting + cathedral bell toll
            val drop = (1.0 - 0.14 * t).coerceAtLeast(0.75)
            val organ = (
                sin(2.0 * PI * 146.83 * drop * t) * 0.42 +
                    sin(2.0 * PI * 155.56 * drop * t) * 0.34 + // chilling minor 2nd
                    sin(2.0 * PI * 220.0 * drop * t) * 0.24 +
                    sin(2.0 * PI * 73.42 * t) * 0.48
                )
            val bell = (
                sin(2.0 * PI * 293.66 * t) * 0.28 +
                    sin(2.0 * PI * 293.66 * 2.41 * t) * 0.16
                ) * exp(-t * 2.4)
            lp += (rng.nextDouble(-1.0, 1.0) - lp) * 0.06
            val rumble = lp * exp(-t * 3.5) * 0.35
            val out = tanh((organ * 0.72 + bell + rumble) * env * 1.35) * 0.56
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizePowerupChime(doubleChord: Boolean, baseHz: Double, warmHeart: Boolean): ShortArray {
        val durationMs = 420
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        val ratios = if (doubleChord) doubleArrayOf(1.0, 1.25, 1.5, 2.0) else doubleArrayOf(1.0, 1.25, 1.5)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            lp += (rng.nextDouble(-1.0, 1.0) - lp) * 0.25
            val air = lp * exp(-t * 8.0) * sin(PI * (i.toDouble() / samples)) * 0.28
            var notes = 0.0
            for (idx in ratios.indices) {
                val start = idx * 0.055
                if (t >= start) {
                    val dt = t - start
                    val f = baseHz * ratios[idx]
                    val e = (1.0 - exp(-dt * 120.0)) * exp(-dt * 6.5)
                    notes += (sin(2.0 * PI * f * dt) * 0.65 + sin(2.0 * PI * f * 2.02 * dt) * 0.22) * e
                }
            }
            val heartbeat = if (warmHeart && t < 0.28) {
                sin(2.0 * PI * 72.0 * t) * exp(-t * 16.0) * 0.30
            } else 0.0
            val out = tanh((notes * 0.36 + air + heartbeat) * 1.2) * 0.50
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeBloodPickup(combo: Int): ShortArray {
        val durationMs = 210
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val base = 360.0 + (combo.coerceAtMost(4) * 55.0)
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            // Glossy droplet plop rising rapidly in pitch + eerie harmonic shimmer
            val freq = base + (base * 1.35) * u * u
            phase += 2.0 * PI * freq / sampleRate
            val env = (1.0 - exp(-t * 110.0)) * exp(-t * 14.0)
            val valOut = (sin(phase) * 0.72 + sin(phase * 2.0) * 0.22) * env * 0.45
            buf[i] = (valOut * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeFriendChirp(): ShortArray {
        val durationMs = 280
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            lp += (rng.nextDouble(-1.0, 1.0) - lp) * 0.18
            val flutter = lp * sin(PI * (i.toDouble() / samples)) * 0.22
            val freq = if (t < 0.11) 1400.0 + (t / 0.11) * 900.0 else 1850.0 + ((t - 0.11) / 0.17) * 950.0
            phase += 2.0 * PI * freq / sampleRate
            val env = exp(-((t % 0.13) * 20.0))
            val out = tanh((sin(phase) * 0.35 * env + flutter) * 1.15) * 0.46
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeBatSwarm(): ShortArray {
        val durationMs = 680
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var prevLp = 0.0
        val chirpStarts = doubleArrayOf(0.05, 0.18, 0.29, 0.43, 0.56)
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val n = rng.nextDouble(-1.0, 1.0)
            // Rapid overlapping wing-flutter gusts
            val flutterMod = 0.5 + 0.5 * sin(2.0 * PI * 14.0 * t)
            lp += (n - lp) * 0.16
            val bp = lp - prevLp
            prevLp += (lp - prevLp) * 0.05
            var sig = bp * 2.1 * flutterMod * sin(PI * u)

            // Realistic high-frequency echolocation bat chirps
            for (k in chirpStarts.indices) {
                val cs = chirpStarts[k]
                if (t in cs..(cs + 0.055)) {
                    val dt = t - cs
                    val f = (4600.0 + (k % 3) * 650.0) - dt * 32000.0
                    val e = sin(PI * (dt / 0.055))
                    sig += sin(2.0 * PI * f * dt) * e * 0.14
                }
            }
            buf[i] = (tanh(sig * 1.35) * 0.48 * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun synthesizeGravityWhoosh(): ShortArray {
        val durationMs = 360
        val samples = (sampleRate * durationMs) / 1000
        val buf = ShortArray(samples)
        val rng = Random.nextLong().let { Random(it) }
        var lp = 0.0
        var phase = 0.0
        for (i in 0 until samples) {
            val t = i.toDouble() / sampleRate
            val u = i.toDouble() / samples
            val freq = 580.0 * exp(-u * 1.9) + 75.0
            phase += 2.0 * PI * freq / sampleRate
            val env = sin(PI * u)
            lp += (rng.nextDouble(-1.0, 1.0) - lp) * (0.06 + 0.24 * (1.0 - u))
            val out = tanh((sin(phase) * 0.42 + lp * 0.85) * env * 1.25) * 0.50
            buf[i] = (out * Short.MAX_VALUE).toInt()
                .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
        }
        return buf
    }

    private fun playPcm(samples: ShortArray) {
        if (released || !enabled) return
        val vol = (soundVolume.coerceIn(0f, 1f) * MASTER_SFX_GAIN).coerceIn(0f, 1f)
        if (vol <= 0.001f) return
        var track: AudioTrack? = null
        try {
            val byteSize = samples.size * 2
            track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(byteSize.coerceAtLeast(1024))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            runCatching { track.setVolume(vol) }
            track.play()
            Thread.sleep((samples.size * 1000L) / sampleRate + 25L)
        } catch (_: Exception) {
            // Silently ignore audio device restrictions in headless environments
        } finally {
            try {
                track?.stop()
                track?.release()
            } catch (_: Exception) {
            }
        }
    }
}
