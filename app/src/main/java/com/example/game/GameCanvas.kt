package com.example.game

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.BatSkin
import com.example.data.BatWingStyle
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.DragonEmber
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicAmber
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.SilhouetteBlack
import com.example.ui.theme.StormViolet
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private val InkOutline = Color(0xFF0A0B0E)
private val ShroomCyan = Color(0xFF38DDF8)
private val ShroomPurple = Color(0xFF8B5CF6)

@Composable
fun MoonbatsGameCanvas(
    engine: GameEngine,
    renderTick: Int,
    skin: BatSkin,
    modifier: Modifier = Modifier,
) {
    val resources = LocalContext.current.resources
    val bloodOrbBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_blood_orb) }
    val shieldBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_shield_bubble) }
    val coinBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_coin_points) }
    val friendBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_bat_friend_plus) }
    val heartBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_powerup_extra_heart) }
    val dragonFrames = rememberDragonSpriteFrames()
    val plantFrames = rememberPiranhaPlantFrames()
    val fallingSpikeBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_falling_spike) }
    val branchBatBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.img_hanging_branch_bat) }
    val caveStalactitesTop = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.cave_stalactites_top) }
    val caveArchBg = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.cave_arch_bg) }
    val swordStoneBitmap = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.cave_sword_stone) }
    val batSprites = rememberBatSpriteFrames()

    Canvas(modifier = modifier.fillMaxSize()) {
        if (renderTick < 0) return@Canvas
        engine.updateViewport(size.width, size.height)

        val scaleFactor = size.height / engine.logicalHeight
        val shakeX = if (engine.shakeTimer > 0f) {
            (Random.nextFloat() - 0.5f) * 2f * engine.shakeIntensity * (engine.shakeTimer / 0.3f).coerceIn(0f, 1f)
        } else 0f
        val shakeY = if (engine.shakeTimer > 0f) {
            (Random.nextFloat() - 0.5f) * 2f * engine.shakeIntensity * (engine.shakeTimer / 0.3f).coerceIn(0f, 1f)
        } else 0f

        scale(scaleX = scaleFactor, scaleY = scaleFactor, pivot = Offset.Zero) {
            translate(left = shakeX, top = shakeY) {
                val w = engine.logicalWidth
                val h = engine.logicalHeight
                val palette = sampleDistancePalette(engine.distanceMeters.toFloat(), engine.biomeBlend)

                drawDynamicCaveTunnel(w, h, engine.worldScroll, palette, engine.thunderFlash, engine.dragon.enterProgress)
                drawBackgroundCaveArches(w, h, engine.worldScroll, caveArchBg, caveStalactitesTop, palette)
                drawBgBats(engine, batSprites)
                drawHangingBranchBats(w, engine.worldScroll, engine.runTime, branchBatBitmap)
                drawSurpriseBackgroundFootage(engine, w, h)
                drawMotes(engine, palette)
                drawBackgroundLightning(engine, h)
                drawStalactitesBetweenObstacles(engine, caveStalactitesTop, h, palette)
                drawGroundSwordRelics(engine, swordStoneBitmap, h, palette)
                drawPortals(engine, h)
                drawPillars(engine, h, palette, caveStalactitesTop)
                drawCaveSpiders(engine)
                drawPiranhaPlants(engine, plantFrames)
                drawFallingSpikes(engine, fallingSpikeBitmap)
                drawLightningHazards(engine, h)
                drawCollectibles(engine, coinBitmap, bloodOrbBitmap, friendBitmap, heartBitmap, shieldBitmap)
                drawBacklitDragon(engine, w, h, dragonFrames)
                drawFireballs(engine)
                drawSwarmBats(engine, batSprites)
                drawFallingSpores(engine)
                drawCompanionBats(engine, skin, batSprites)

                // Dynamic atmospheric darkness wave with glowing player spotlight so gameplay stays fair!
                if (engine.cavernDarkness > 0.02f) {
                    val dark = engine.cavernDarkness.coerceIn(0f, 0.72f)
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0xFF04070B).copy(alpha = dark * 0.52f),
                                Color(0xFF04070B).copy(alpha = dark),
                            ),
                            center = Offset(engine.batX, engine.batY),
                            radius = 390f - dark * 90f,
                        ),
                        size = Size(w, h),
                    )
                    // Glow highlight over bioluminescent mushrooms seated inside the stalactite clusters
                    drawDarkWaveMushroomGlow(engine, h, dark)
                }

                if (engine.windStrength > 0.03f) {
                    drawWindGusts(engine, w, h)
                }

                drawUltraWaves(engine)
                drawPlayerBat(engine, skin, batSprites)
                drawParticles(engine)
                drawFloatingPopups(engine)
                drawOrganicCaveFrame(w, h, engine.worldScroll, caveStalactitesTop)

                if (engine.hitFlash > 0f) {
                    drawRect(
                        color = BloodCrimson.copy(alpha = engine.hitFlash * 0.28f),
                        size = Size(w, h),
                    )
                }
            }
        }
    }
}

private data class BiomePalette(
    val outerWall: Color,
    val shell1: Color,
    val shell2: Color,
    val shell3: Color,
    val farArch: Color,
    val coreGlow: Color,
    val rimAccent: Color,
    val rockEdge: Color,
    val rockLight: Color,
    val emberAlpha: Float,
)

private fun sampleDistancePalette(meters: Float, dragonBlend: Float): BiomePalette {
    // 0-500m: White & Silver Mist
    val whiteSilver = BiomePalette(
        outerWall = Color(0xFF07080C),
        shell1 = Color(0xFF333946),
        shell2 = Color(0xFF667082),
        shell3 = Color(0xFF9BA5B5),
        farArch = Color(0xFFD2DAE3),
        coreGlow = Color(0xFFF3F6FA),
        rimAccent = Color(0xFFFFFFFF),
        rockEdge = Color(0xFF090A10),
        rockLight = Color(0xFF565E6E),
        emberAlpha = 0.0f,
    )
    // 1500m: Crimson Red
    val bloodRed = BiomePalette(
        outerWall = Color(0xFF0C0406),
        shell1 = Color(0xFF2D0F14),
        shell2 = Color(0xFF581E27),
        shell3 = Color(0xFF8A2D38),
        farArch = Color(0xFFBA424D),
        coreGlow = Color(0xFFE0666E),
        rimAccent = Color(0xFFFF8680),
        rockEdge = Color(0xFF0E0507),
        rockLight = Color(0xFF66242D),
        emberAlpha = 0.28f,
    )
    // 3000m: Blazing Orange
    val emberOrange = BiomePalette(
        outerWall = Color(0xFF0C0603),
        shell1 = Color(0xFF2E170A),
        shell2 = Color(0xFF5A2C12),
        shell3 = Color(0xFF8F471C),
        farArch = Color(0xFFC4682A),
        coreGlow = Color(0xFFF09148),
        rimAccent = Color(0xFFFFB870),
        rockEdge = Color(0xFF0E0704),
        rockLight = Color(0xFF6B3618),
        emberAlpha = 0.34f,
    )
    // 4500m: Royal Purple
    val royalPurple = BiomePalette(
        outerWall = Color(0xFF08040E),
        shell1 = Color(0xFF241338),
        shell2 = Color(0xFF432366),
        shell3 = Color(0xFF6A389A),
        farArch = Color(0xFF945BC9),
        coreGlow = Color(0xFFC290EB),
        rimAccent = Color(0xFFE1C4FF),
        rockEdge = Color(0xFF0A0512),
        rockLight = Color(0xFF522D7A),
        emberAlpha = 0.0f,
    )
    // 6000m+: Deep Silver-Teal looping smoothly back to White & Silver
    val silverTeal = BiomePalette(
        outerWall = Color(0xFF040A0B),
        shell1 = Color(0xFF142B2D),
        shell2 = Color(0xFF274E52),
        shell3 = Color(0xFF3E787E),
        farArch = Color(0xFF67A8AE),
        coreGlow = Color(0xFF9ED4D8),
        rimAccent = Color(0xFFCFF2F5),
        rockEdge = Color(0xFF050C0D),
        rockLight = Color(0xFF2B5B60),
        emberAlpha = 0.0f,
    )
    val dragonStorm = BiomePalette(
        outerWall = Color(0xFF06080E),
        shell1 = Color(0xFF1A202D),
        shell2 = Color(0xFF31394A),
        shell3 = Color(0xFF4E5266),
        farArch = Color(0xFF785B58),
        coreGlow = Color(0xFFB36750),
        rimAccent = Color(0xFFFF7A3B),
        rockEdge = SilhouetteBlack,
        rockLight = Color(0xFF3E3D52),
        emberAlpha = 0.56f,
    )

    val cycle = 6000f
    val m = ((meters % cycle) + cycle) % cycle
    val distanceBase = when {
        // Hold pure White & Silver through first 500m, then blend smoothly to Red by 1500m
        m < 500f -> whiteSilver
        m < 1500f -> lerpPalette(whiteSilver, bloodRed, ((m - 500f) / 1000f).coerceIn(0f, 1f))
        // Blend smoothly from Red (1500m) to Orange (3000m)
        m < 3000f -> lerpPalette(bloodRed, emberOrange, ((m - 1500f) / 1500f).coerceIn(0f, 1f))
        // Blend smoothly from Orange (3000m) to Purple (4500m)
        m < 4500f -> lerpPalette(emberOrange, royalPurple, ((m - 3000f) / 1500f).coerceIn(0f, 1f))
        // 4500m -> 5250m Teal, then back to White & Silver by 6000m
        m < 5250f -> lerpPalette(royalPurple, silverTeal, ((m - 4500f) / 750f).coerceIn(0f, 1f))
        else -> lerpPalette(silverTeal, whiteSilver, ((m - 5250f) / 750f).coerceIn(0f, 1f))
    }

    return if (dragonBlend > 0.02f) {
        lerpPalette(distanceBase, dragonStorm, (dragonBlend * 0.55f).coerceIn(0f, 0.55f))
    } else {
        distanceBase
    }
}

private fun lerpPalette(a: BiomePalette, b: BiomePalette, t: Float) = BiomePalette(
    outerWall = lerpColor(a.outerWall, b.outerWall, t),
    shell1 = lerpColor(a.shell1, b.shell1, t),
    shell2 = lerpColor(a.shell2, b.shell2, t),
    shell3 = lerpColor(a.shell3, b.shell3, t),
    farArch = lerpColor(a.farArch, b.farArch, t),
    coreGlow = lerpColor(a.coreGlow, b.coreGlow, t),
    rimAccent = lerpColor(a.rimAccent, b.rimAccent, t),
    rockEdge = lerpColor(a.rockEdge, b.rockEdge, t),
    rockLight = lerpColor(a.rockLight, b.rockLight, t),
    emberAlpha = a.emberAlpha + (b.emberAlpha - a.emberAlpha) * t,
)

private fun DrawScope.drawDynamicCaveTunnel(
    w: Float,
    h: Float,
    scroll: Float,
    p: BiomePalette,
    flash: Float,
    dragonProgress: Float,
) {
    // Deep luminous lavender-grey back wall (3D cavern vanishing core)
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(p.farArch, p.coreGlow, p.farArch),
        ),
        size = Size(w, h),
    )

    // Soft central 3D depth glow so foreground dark silhouettes pop cleanly
    val coreX = w * 0.52f + sin(scroll * 0.0009f) * 38f
    val coreY = h * 0.50f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                p.coreGlow.copy(alpha = 0.92f),
                p.farArch.copy(alpha = 0.58f),
                Color.Transparent,
            ),
            center = Offset(coreX, coreY),
            radius = h * 0.72f,
        ),
        radius = h * 0.72f,
        center = Offset(coreX, coreY),
    )

    // Distant sculpted low-poly faceted cave chambers (parallax layer 0 — slowest)
    drawLowPolyBackFacets(w, h, scroll * 0.07f, p.coreGlow, p.farArch, p.shell3)

    // Layered concentric faceted rock rings stepping outward toward the camera for true 3D depth
    drawLowPolyBand(
        w = w,
        h = h,
        scroll = scroll * 0.14f,
        step = 320f,
        topBase = h * 0.27f,
        botBase = h * 0.74f,
        amp = 62f,
        color = p.shell3,
        facetLight = p.farArch,
        rim = p.rimAccent.copy(alpha = 0.16f),
        seedOffset = 0.4f,
    )

    drawLowPolyBand(
        w = w,
        h = h,
        scroll = scroll * 0.28f,
        step = 380f,
        topBase = h * 0.19f,
        botBase = h * 0.81f,
        amp = 54f,
        color = p.shell2,
        facetLight = p.shell3,
        rim = p.rimAccent.copy(alpha = 0.18f),
        seedOffset = 1.9f,
    )

    drawLowPolyBand(
        w = w,
        h = h,
        scroll = scroll * 0.46f,
        step = 440f,
        topBase = h * 0.12f,
        botBase = h * 0.88f,
        amp = 42f,
        color = p.shell1,
        facetLight = p.shell2,
        rim = p.rimAccent.copy(alpha = 0.20f),
        seedOffset = 3.5f,
    )

    // Subtle stormy ember backlight rising from right side during dragon encounters
    val ember = (p.emberAlpha + dragonProgress * 0.52f).coerceAtMost(0.88f)
    if (ember > 0.02f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFF7A3B).copy(alpha = ember * 0.72f),
                    DragonEmber.copy(alpha = ember * 0.42f),
                    Color(0xFF9C301E).copy(alpha = ember * 0.22f),
                    Color.Transparent,
                ),
                center = Offset(w * 0.64f, h * 0.44f),
                radius = w * 0.58f,
            ),
            radius = w * 0.58f,
            center = Offset(w * 0.64f, h * 0.44f),
        )
    }

    if (flash > 0f) {
        drawRect(
            color = Color(0xFFDCEFFF).copy(alpha = (flash * 0.28f).coerceAtMost(0.32f)),
            size = Size(w, h),
        )
    }
}

private fun DrawScope.drawLowPolyBackFacets(
    w: Float,
    h: Float,
    parallax: Float,
    bright: Color,
    mid: Color,
    dark: Color,
) {
    val segW = 220f
    val off = -(parallax) % segW
    var x = off - segW
    var i = 0
    while (x < w + segW * 2f) {
        val peakY = h * (0.28f + 0.10f * sin(i * 1.7f))
        val midY = h * (0.52f + 0.08f * cos(i * 1.3f))
        val lowY = h * (0.76f + 0.08f * sin(i * 2.1f))
        val ridgeX = x + segW * (0.42f + 0.12f * sin(i * 2.7f))

        // Left angled bright facet (catches ambient cavern light)
        val leftFacet = Path().apply {
            moveTo(x, h * 0.14f)
            lineTo(ridgeX, peakY)
            lineTo(ridgeX - segW * 0.08f, midY)
            lineTo(x + segW * 0.14f, lowY)
            lineTo(x, h * 0.88f)
            close()
        }
        drawPath(leftFacet, lerpColor(bright, mid, if (i % 2 == 0) 0.18f else 0.44f))

        // Right angled shadow facet
        val rightFacet = Path().apply {
            moveTo(ridgeX, peakY)
            lineTo(x + segW, h * 0.18f)
            lineTo(x + segW, h * 0.86f)
            lineTo(x + segW * 0.82f, lowY)
            lineTo(ridgeX - segW * 0.08f, midY)
            close()
        }
        drawPath(rightFacet, lerpColor(mid, dark, if (i % 2 == 0) 0.42f else 0.25f))

        // Subtle diagonal polygonal bevel triangle
        val lowerShard = Path().apply {
            moveTo(x + segW * 0.14f, lowY)
            lineTo(ridgeX - segW * 0.08f, midY)
            lineTo(x + segW * 0.82f, lowY)
            close()
        }
        drawPath(lowerShard, dark.copy(alpha = 0.22f))

        x += segW
        i++
    }
}

private fun DrawScope.drawLowPolyBand(
    w: Float,
    h: Float,
    scroll: Float,
    step: Float,
    topBase: Float,
    botBase: Float,
    amp: Float,
    color: Color,
    facetLight: Color,
    rim: Color,
    seedOffset: Float,
) {
    val off = -(scroll) % step

    // Upper ceiling low-poly shell
    val topPath = Path().apply {
        moveTo(off - step, 0f)
        var x = off - step
        var idx = 0
        while (x < w + step * 2f) {
            val n = idx + seedOffset
            val y1 = topBase + sin(n * 1.9f) * amp * 0.72f
            val y2 = topBase + amp * 0.95f * abs(cos(n * 2.3f))
            val y3 = topBase + cos(n * 1.4f) * amp * 0.55f
            lineTo(x + step * 0.24f, y1)
            lineTo(x + step * 0.48f, y2)
            lineTo(x + step * 0.76f, y3)
            lineTo(x + step, topBase + sin((n + 1f) * 1.9f) * amp * 0.3f)
            x += step
            idx++
        }
        lineTo(w + step * 2f, 0f)
        close()
    }
    drawPath(topPath, color)

    // Upper left-facing bevel plane for crisp 3D depth
    var bx = off - step
    var bi = 0
    while (bx < w + step * 2f) {
        val n = bi + seedOffset
        val y1 = topBase + sin(n * 1.9f) * amp * 0.72f
        val y2 = topBase + amp * 0.95f * abs(cos(n * 2.3f))
        val bevel = Path().apply {
            moveTo(bx + step * 0.24f, y1)
            lineTo(bx + step * 0.48f, y2)
            lineTo(bx + step * 0.36f, (y1 - 46f).coerceAtLeast(0f))
            close()
        }
        drawPath(bevel, facetLight.copy(alpha = 0.42f))
        bx += step
        bi++
    }
    drawPath(topPath, rim, style = Stroke(width = 1.6f, join = StrokeJoin.Miter))

    // Lower floor low-poly shell
    val botPath = Path().apply {
        moveTo(off - step, h)
        var x = off - step
        var idx = 0
        while (x < w + step * 2f) {
            val n = idx + seedOffset + 0.7f
            val y1 = botBase - sin(n * 2.1f) * amp * 0.6f
            val y2 = botBase - amp * 0.92f * abs(sin(n * 1.6f))
            val y3 = botBase - cos(n * 2.4f) * amp * 0.45f
            lineTo(x + step * 0.22f, y1)
            lineTo(x + step * 0.50f, y2)
            lineTo(x + step * 0.78f, y3)
            lineTo(x + step, botBase - sin((n + 1f) * 2.1f) * amp * 0.28f)
            x += step
            idx++
        }
        lineTo(w + step * 2f, h)
        close()
    }
    drawPath(botPath, color)

    var fx = off - step
    var fi = 0
    while (fx < w + step * 2f) {
        val n = fi + seedOffset + 0.7f
        val y1 = botBase - sin(n * 2.1f) * amp * 0.6f
        val y2 = botBase - amp * 0.92f * abs(sin(n * 1.6f))
        val bevel = Path().apply {
            moveTo(fx + step * 0.22f, y1)
            lineTo(fx + step * 0.50f, y2)
            lineTo(fx + step * 0.42f, (y1 + 48f).coerceAtMost(h))
            close()
        }
        drawPath(bevel, facetLight.copy(alpha = 0.45f))
        fx += step
        fi++
    }
    drawPath(botPath, rim, style = Stroke(width = 1.6f, join = StrokeJoin.Miter))
}

/**
 * Surprising cinematic footage unfolding inside the background cave tunnel:
 * - Giant passing winged beast shadow gliding across the misty core
 * - Huge eerie blinking eyes staring out from the dark cave
 * - Dramatic sweeping moonlight / skylight beam
 */
private fun DrawScope.drawSurpriseBackgroundFootage(engine: GameEngine, w: Float, h: Float) {
    val ev = engine.surpriseEvent
    if (!ev.active) return
    val p = ev.progress

    when (ev.type) {
        SurpriseEventType.GIANT_SHADOW -> {
            val sx = w + 180f - p * (w + 460f)
            val sy = h * (0.36f + ev.seed * 0.18f) + sin(p * 12f) * 24f
            val flap = sin(p * 26f) * 44f
            val shadowColor = Color(0xFF0A1014).copy(alpha = 0.46f * sin(p * 3.14159f).coerceAtLeast(0f))
            val beast = Path().apply {
                moveTo(sx, sy)
                lineTo(sx - 68f, sy - 110f + flap)
                lineTo(sx - 155f, sy - 35f + flap * 0.6f)
                lineTo(sx - 82f, sy + 20f)
                lineTo(sx + 10f, sy + 38f)
                lineTo(sx + 110f, sy + 72f)
                lineTo(sx + 158f, sy + 40f)
                lineTo(sx + 92f, sy + 8f)
                lineTo(sx + 148f, sy - 85f - flap * 0.5f)
                lineTo(sx + 54f, sy - 22f)
                close()
            }
            drawPath(beast, shadowColor)
        }
        SurpriseEventType.BLINKING_EYES -> {
            val fade = sin(p * 3.14159f).coerceIn(0f, 1f)
            // Blink twice during the event!
            val blink = when {
                p in 0.34f..0.42f -> abs(p - 0.38f) / 0.04f
                p in 0.72f..0.80f -> abs(p - 0.76f) / 0.04f
                else -> 1f
            }.coerceIn(0.08f, 1f)
            val ex = w * (0.52f + (ev.seed - 0.5f) * 0.28f)
            val ey = h * (0.40f + (ev.seed - 0.5f) * 0.14f)
            val eyeColor = if (ev.seed > 0.5f) BloodBright else RelicGold
            val spacing = 54f
            // Soft outer eerie glow
            drawCircle(eyeColor.copy(alpha = 0.22f * fade * blink), 34f, Offset(ex - spacing, ey))
            drawCircle(eyeColor.copy(alpha = 0.22f * fade * blink), 34f, Offset(ex + spacing, ey))
            // Slit glowing eyes
            drawOval(
                color = eyeColor.copy(alpha = 0.9f * fade),
                topLeft = Offset(ex - spacing - 22f, ey - 11f * blink),
                size = Size(44f, 22f * blink),
            )
            drawOval(
                color = eyeColor.copy(alpha = 0.9f * fade),
                topLeft = Offset(ex + spacing - 22f, ey - 11f * blink),
                size = Size(44f, 22f * blink),
            )
            // Dark vertical predator pupils
            drawOval(
                color = Color(0xFF0A0608).copy(alpha = fade),
                topLeft = Offset(ex - spacing - 4f, ey - 9f * blink),
                size = Size(8f, 18f * blink),
            )
            drawOval(
                color = Color(0xFF0A0608).copy(alpha = fade),
                topLeft = Offset(ex + spacing - 4f, ey - 9f * blink),
                size = Size(8f, 18f * blink),
            )
        }
        SurpriseEventType.CAVE_SMOKE, SurpriseEventType.DARK_WIND_STORM -> {
            // Billowing cavern smoke surprise (even thicker & faster during DARK_WIND_STORM!)
            val isStorm = ev.type == SurpriseEventType.DARK_WIND_STORM
            val fadeIn = (p / 0.16f).coerceIn(0f, 1f)
            val fadeOut = ((1f - p) / 0.22f).coerceIn(0f, 1f)
            val smokeAlpha = (fadeIn * fadeOut).coerceIn(0f, 1f)
            val puffCount = if (isStorm) 14 else 11
            val speedBoost = if (isStorm) 2.2f else 1.0f
            for (i in 0 until puffCount) {
                val fi = i.toFloat()
                val driftX = (w + 380f) - (((fi * 173f + ev.seed * 410f + engine.runTime * (54f + (i % 3) * 24f) * speedBoost) % (w + 380f))) - 190f
                val puffY = h * (0.12f + ((i * 0.21f + ev.seed) % 0.76f)) + sin(engine.runTime * 1.6f + fi) * 28f
                val radius = (if (isStorm) 175f else 155f) + (i % 4) * 52f + sin(p * 6.28f + fi) * 22f
                val puffColor = if (i % 2 == 0) Color(0xFF47505E) else Color(0xFF232833)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            puffColor.copy(alpha = (if (isStorm) 0.64f else 0.56f) * smokeAlpha),
                            puffColor.copy(alpha = 0.30f * smokeAlpha),
                            Color.Transparent,
                        ),
                        center = Offset(driftX, puffY),
                        radius = radius,
                    ),
                    radius = radius,
                    center = Offset(driftX, puffY),
                )
            }
        }
        SurpriseEventType.MOONBEAM_SWEEP -> {
            val fade = sin(p * 3.14159f).coerceIn(0f, 1f)
            val bx = -120f + p * (w + 320f)
            val beam = Path().apply {
                moveTo(bx + 120f, 0f)
                lineTo(bx + 260f, 0f)
                lineTo(bx + 60f, h)
                lineTo(bx - 90f, h)
                close()
            }
            drawPath(
                beam,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFEAF7E4).copy(alpha = 0.26f * fade),
                        Color(0xFF9CD4B8).copy(alpha = 0.14f * fade),
                        Color.Transparent,
                    ),
                ),
            )
        }
        else -> Unit
    }
}

private fun DrawScope.drawMotes(engine: GameEngine, p: BiomePalette) {
    engine.motes.forEach { rock ->
        if (rock.y < -55f) return@forEach
        drawFallingRock(
            x = rock.x,
            y = rock.y,
            radius = rock.size,
            rotation = rock.rotation,
            seed = rock.shapeSeed,
            alpha = rock.alpha,
            darkColor = p.rockEdge,
            lightColor = lerpColor(p.rockLight, p.coreGlow, 0.35f),
            showStreak = true,
        )
    }
}

private fun DrawScope.drawBackgroundLightning(engine: GameEngine, h: Float) {
    engine.lightningStrikes.filter { it.isBackgroundOnly && it.isActive }.forEach { strike ->
        val alpha = 1f - ((strike.timer - strike.telegraphDuration) / strike.activeDuration).coerceIn(0f, 1f)
        drawForkedBolt(strike.x, 0f, h * 0.82f, strike.seed, Color(0xFFBCE6FF).copy(alpha = alpha * 0.6f), 11f)
        drawForkedBolt(strike.x, 0f, h * 0.82f, strike.seed, Color.White.copy(alpha = alpha * 0.9f), 4.2f)
    }
}

private fun DrawScope.drawWindGusts(engine: GameEngine, w: Float, h: Float) {
    val strength = engine.windStrength.coerceIn(0f, 1f)
    val streakColor = Color(0xFFE2ECF8).copy(alpha = 0.34f * strength)
    repeat(12) { i ->
        val fi = i.toFloat()
        val len = 110f + (i % 4) * 55f
        val speed = 640f + (i % 3) * 220f
        val x = (w + 200f) - ((engine.runTime * speed + fi * 197f) % (w + 360f))
        val y = h * (0.10f + ((i * 0.17f) % 0.80f)) + sin(engine.runTime * 4f + fi) * 14f
        drawLine(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, streakColor, Color.Transparent),
                startX = x - len,
                endX = x,
            ),
            start = Offset(x - len, y + 4f),
            end = Offset(x, y - 4f),
            strokeWidth = 2.0f + (i % 2) * 1.4f,
            cap = StrokeCap.Round,
        )
    }
}

private fun DrawScope.drawBackgroundCaveArches(
    w: Float,
    h: Float,
    scroll: Float,
    caveArchBg: ImageBitmap,
    caveStalactitesTop: ImageBitmap,
    p: BiomePalette,
) {
    val stalAspect = caveStalactitesTop.width.toFloat() / caveStalactitesTop.height.toFloat()

    // Layer 1 (far distant): dense sharp stalactites hanging DOWN & rising UP across the cavern background
    val farTint = ColorFilter.tint(lerpColor(p.shell2, p.shell3, 0.45f))
    val farTopH = 195f
    val farTopW = farTopH * stalAspect
    val farStep = farTopW * 0.82f
    val farOff = -((scroll * 0.10f) % farStep)
    var fx = farOff - farStep
    var fi = 0
    while (fx < w + farStep) {
        val tilt = when (fi % 3) { 0 -> -10f; 1 -> 8f; else -> 0f }
        rotate(degrees = tilt, pivot = Offset(fx + farTopW * 0.5f, 0f)) {
            drawImage(
                image = caveStalactitesTop,
                dstOffset = IntOffset(fx.toInt(), -24),
                dstSize = IntSize(farTopW.toInt(), farTopH.toInt()),
                alpha = 0.42f,
                colorFilter = farTint,
            )
        }
        val bTilt = when (fi % 3) { 0 -> 9f; 1 -> -12f; else -> 0f }
        val bH = 155f + (fi % 2) * 38f
        val bW = bH * stalAspect
        rotate(degrees = bTilt, pivot = Offset(fx + bW * 0.5f, h)) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(fx + bW * 0.5f, h - bH * 0.5f)) {
                drawImage(
                    image = caveStalactitesTop,
                    dstOffset = IntOffset(fx.toInt(), (h - bH + 18f).toInt()),
                    dstSize = IntSize(bW.toInt(), bH.toInt()),
                    alpha = 0.36f,
                    colorFilter = farTint,
                )
            }
        }
        fx += farStep
        fi++
    }

    // Small, distant background cave arch (with tiny upside-down hanging bat) far along the horizon
    val archAspect = caveArchBg.width.toFloat() / caveArchBg.height.toFloat()
    val archH = h * 0.34f
    val archW = archH * archAspect
    val archSpacing = archW * 2.25f
    val archOff = -((scroll * 0.16f) % archSpacing)
    val archTopY = h * 0.44f
    var ax = archOff - archSpacing
    while (ax < w + archSpacing) {
        drawImage(
            image = caveArchBg,
            dstOffset = IntOffset(ax.toInt(), archTopY.toInt()),
            dstSize = IntSize(archW.toInt(), archH.toInt()),
            alpha = 0.34f,
            colorFilter = ColorFilter.tint(p.shell1),
        )
        ax += archSpacing
    }

    // Layer 2 (mid-depth): extra sharp inclined stalactite & stalagmite triangles adding strong 3D cavern depth
    val midTint = ColorFilter.tint(lerpColor(p.shell1, p.shell2, 0.30f))
    val midH = 225f
    val midW = midH * stalAspect
    val midStep = midW * 0.92f
    val midOff = -((scroll * 0.24f) % midStep)
    var sx = midOff - midStep
    var si = 0
    while (sx < w + midStep) {
        val tilt = if (si % 2 == 0) -14f else 14f
        rotate(degrees = tilt, pivot = Offset(sx + midW * 0.5f, 0f)) {
            drawImage(
                image = caveStalactitesTop,
                dstOffset = IntOffset(sx.toInt(), -26),
                dstSize = IntSize(midW.toInt(), midH.toInt()),
                alpha = 0.46f,
                colorFilter = midTint,
            )
        }
        val mbH = 165f + (si % 3) * 26f
        val mbW = mbH * stalAspect
        val mbTilt = if (si % 2 == 0) 13f else -11f
        rotate(degrees = mbTilt, pivot = Offset(sx + mbW * 0.5f + 55f, h)) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(sx + mbW * 0.5f + 55f, h - mbH * 0.5f)) {
                drawImage(
                    image = caveStalactitesTop,
                    dstOffset = IntOffset((sx + 55f).toInt(), (h - mbH + 16f).toInt()),
                    dstSize = IntSize(mbW.toInt(), mbH.toInt()),
                    alpha = 0.42f,
                    colorFilter = midTint,
                )
            }
        }
        sx += midStep
        si++
    }
}

private fun DrawScope.drawStalactitesBetweenObstacles(
    engine: GameEngine,
    caveStalactitesTop: ImageBitmap,
    h: Float,
    p: BiomePalette,
) {
    val stalAspect = caveStalactitesTop.width.toFloat() / caveStalactitesTop.height.toFloat()
    val tint = ColorFilter.tint(lerpColor(p.rockEdge, p.shell1, 0.42f))

    // Draw sharp downward stalactite triangles & upward/inclined stalagmite triangles tucked between obstacles
    engine.pillars.forEachIndexed { idx, pillar ->
        val clusterX = pillar.x + pillar.width + 135f
        val topTilt = if (idx % 2 == 0) -10f else 12f
        val stalH = 148f + (idx % 3) * 24f
        val stalW = stalH * stalAspect
        rotate(degrees = topTilt, pivot = Offset(clusterX, 0f)) {
            drawImage(
                image = caveStalactitesTop,
                dstOffset = IntOffset((clusterX - stalW * 0.5f).toInt(), -22),
                dstSize = IntSize(stalW.toInt(), stalH.toInt()),
                alpha = 0.72f,
                colorFilter = tint,
            )
        }

        // Mirrored sharp floor stalagmite triangles pointing UP (with slight inclined tilt)
        val botTilt = if (idx % 2 == 0) 11f else -9f
        val botH = 112f + ((idx + 1) % 3) * 20f
        val botW = botH * stalAspect
        rotate(degrees = botTilt, pivot = Offset(clusterX + 24f, h)) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(clusterX + 24f, h - botH * 0.5f)) {
                drawImage(
                    image = caveStalactitesTop,
                    dstOffset = IntOffset((clusterX + 24f - botW * 0.5f).toInt(), (h - botH).toInt()),
                    dstSize = IntSize(botW.toInt(), botH.toInt()),
                    alpha = 0.68f,
                    colorFilter = tint,
                )
            }
        }
        // Bioluminescent mushrooms rooted firmly on the cave floor!
        drawGlowingMushroom(clusterX + 10f, h - 14f, 0.80f, 0.90f)
        drawGlowingMushroom(clusterX + 42f, h - 10f, 0.64f, 0.84f)
    }
}

private fun DrawScope.drawGroundSwordRelics(
    engine: GameEngine,
    swordStoneBitmap: ImageBitmap,
    h: Float,
    p: BiomePalette,
) {
    val aspect = swordStoneBitmap.width.toFloat() / swordStoneBitmap.height.toFloat()
    engine.groundSwords.forEach { sw ->
        val drawH = 156f * sw.scale
        val drawW = drawH * aspect
        val leftX = sw.x - drawW * 0.5f
        val topY = h - drawH + 14f
        val hiltY = topY + drawH * 0.25f

        // Subtle cool mystic aura glowing behind the sword blade on the cave ground
        val pulse = 0.72f + sin(engine.runTime * 2.4f + sw.id) * 0.18f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFF9BE7FF).copy(alpha = 0.28f * pulse),
                    p.rimAccent.copy(alpha = 0.18f * pulse),
                    Color.Transparent,
                ),
                center = Offset(sw.x, hiltY),
                radius = 74f * sw.scale,
            ),
            radius = 74f * sw.scale,
            center = Offset(sw.x, hiltY),
        )

        drawImage(
            image = swordStoneBitmap,
            dstOffset = IntOffset(leftX.toInt(), topY.toInt()),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
        )
    }
}

private fun DrawScope.drawDarkWaveMushroomGlow(
    engine: GameEngine,
    h: Float,
    darkness: Float,
) {
    val glowAlpha = darkness * 0.48f
    engine.pillars.forEach { pillar ->
        val cx = pillar.x + pillar.width * 0.5f + pillar.botOffsetX * 0.45f
        val my = h - 20f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ShroomCyan.copy(alpha = glowAlpha), Color.Transparent),
                center = Offset(cx + 18f, my - 10f),
                radius = 58f,
            ),
            radius = 58f,
            center = Offset(cx + 18f, my - 10f),
        )
    }
}

private fun DrawScope.drawGlowingMushroom(cx: Float, baseY: Float, s: Float, alpha: Float) {
    // Purple glowing stem
    drawLine(
        color = ShroomPurple.copy(alpha = alpha),
        start = Offset(cx, baseY),
        end = Offset(cx - 2f * s, baseY - 18f * s),
        strokeWidth = 5f * s,
        cap = StrokeCap.Round,
    )
    // Bright cyan-blue mushroom cap
    val cap = Path().apply {
        moveTo(cx - 16f * s, baseY - 15f * s)
        quadraticTo(cx - 2f * s, baseY - 30f * s, cx + 14f * s, baseY - 15f * s)
        close()
    }
    drawPath(cap, ShroomCyan.copy(alpha = alpha))
    drawPath(
        cap,
        color = Color(0xFFA5F3FC).copy(alpha = alpha * 0.85f),
        style = Stroke(width = 1.6f * s, join = StrokeJoin.Round),
    )
}

private fun DrawScope.drawPillars(
    engine: GameEngine,
    h: Float,
    p: BiomePalette,
    caveStalactitesTop: ImageBitmap,
) {
    val stalAspect = caveStalactitesTop.width.toFloat() / caveStalactitesTop.height.toFloat()
    val rockTint = ColorFilter.tint(p.rockEdge)
    val rimLight = p.rimAccent.copy(alpha = 0.44f)

    engine.pillars.forEach { pillar ->
        val gapTop = pillar.gapCenterY - pillar.gapHeight / 2f
        val gapBottom = pillar.gapCenterY + pillar.gapHeight / 2f
        val cx = pillar.x + pillar.width * 0.5f
        val w = pillar.width
        val s = pillar.seed

        val (topTilt, botTilt) = when (pillar.type) {
            CaveObstacleType.CEILING_OVERHANG -> -12f to 8f
            CaveObstacleType.FLOOR_SPIRE -> 4f to -6f
            CaveObstacleType.HANGING_CLUSTER -> 0f to 10f
            CaveObstacleType.JAGGED_OUTCROP -> (if (s > 50f) 18f else -18f) to (if (s > 50f) -16f else 16f)
            CaveObstacleType.ASYMMETRIC_ARCH -> -14f to -14f
        }

        // 1. Sharp downward-hanging stalactite cluster (upright or inclined) reaching cleanly to gapTop
        val topCx = cx + pillar.topOffsetX * 0.45f
        val topHeight = (gapTop + 34f).coerceAtLeast(70f)
        val topWidth = (topHeight * stalAspect).coerceIn(w * 1.45f, 340f)
        drawStalactiteTriangleObstacle(
            bitmap = caveStalactitesTop,
            centerX = topCx,
            baseY = -28f,
            height = topHeight,
            width = topWidth,
            tiltDeg = topTilt,
            pointingUp = false,
            tint = rockTint,
            accentColor = rimLight,
            fillDark = p.rockEdge,
            fillLight = p.rockLight,
        )

        // 2. Sharp upward-rising stalagmite cluster (flipped vertical, upright or inclined) reaching cleanly to gapBottom
        val botCx = cx + pillar.botOffsetX * 0.45f
        val botHeight = ((h - gapBottom) + 34f).coerceAtLeast(70f)
        val botWidth = (botHeight * stalAspect).coerceIn(w * 1.45f, 340f)
        drawStalactiteTriangleObstacle(
            bitmap = caveStalactitesTop,
            centerX = botCx,
            baseY = h + 28f,
            height = botHeight,
            width = botWidth,
            tiltDeg = botTilt,
            pointingUp = true,
            tint = rockTint,
            accentColor = ShroomCyan.copy(alpha = 0.42f),
            fillDark = p.rockEdge,
            fillLight = p.rockLight,
        )

        // Bioluminescent mushrooms rooted firmly on the cave floor next to each stalagmite base!
        drawGlowingMushroom(botCx + 22f, h - 14f, 0.86f, 0.92f)
        drawGlowingMushroom(botCx - 18f, h - 10f, 0.66f, 0.84f)
        if (pillar.type == CaveObstacleType.JAGGED_OUTCROP) {
            val crX = botCx - 12f
            val crY = h - 16f
            val crystal = Path().apply {
                moveTo(crX - 8f, crY + 14f)
                lineTo(crX - 13f, crY - 6f)
                lineTo(crX - 2f, crY + 6f)
                lineTo(crX + 3f, crY - 14f)
                lineTo(crX + 11f, crY + 12f)
                close()
            }
            drawPath(crystal, ShroomPurple.copy(alpha = 0.85f))
            drawCircle(ShroomCyan.copy(alpha = 0.34f), 18f, Offset(crX, crY))
        }
    }
}

private fun DrawScope.drawStalactiteTriangleObstacle(
    bitmap: ImageBitmap,
    centerX: Float,
    baseY: Float,
    height: Float,
    width: Float,
    tiltDeg: Float,
    pointingUp: Boolean,
    tint: ColorFilter,
    accentColor: Color,
    fillDark: Color,
    fillLight: Color,
) {
    val dir = if (pointingUp) -1f else 1f
    val tipY = baseY + dir * height
    // Align the main spire tip near the center-left of cave_stalactites_top.png (~38% width) so hitbox matches visual tip!
    val drawLeft = centerX - width * 0.39f
    val drawTop = if (pointingUp) tipY else baseY

    rotate(degrees = tiltDeg, pivot = Offset(centerX, baseY)) {
        // Subtle 3D beveled backing triangle behind the main spike for crisp depth against the cave background
        val backTri = Path().apply {
            moveTo(centerX - width * 0.24f, baseY)
            lineTo(centerX + width * 0.04f, baseY)
            lineTo(centerX - 6f, tipY + dir * 4f)
            close()
        }
        drawPath(backTri, fillLight.copy(alpha = 0.55f))

        // Main jagged stalactite/stalagmite cluster silhouette from the uploaded image
        if (pointingUp) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(centerX, drawTop + height * 0.5f)) {
                drawImage(
                    image = bitmap,
                    dstOffset = IntOffset(drawLeft.toInt(), drawTop.toInt()),
                    dstSize = IntSize(width.toInt(), height.toInt()),
                    colorFilter = tint,
                )
            }
        } else {
            drawImage(
                image = bitmap,
                dstOffset = IntOffset(drawLeft.toInt(), drawTop.toInt()),
                dstSize = IntSize(width.toInt(), height.toInt()),
                colorFilter = tint,
            )
        }

        // Sharp faceted accent edge tracing the leading diagonal tooth for clean readability
        drawLine(
            color = accentColor,
            start = Offset(centerX - width * 0.14f, baseY),
            end = Offset(centerX, tipY),
            strokeWidth = 2.0f,
            cap = StrokeCap.Round,
        )
        drawCircle(fillDark.copy(alpha = 0.0f), 1f, Offset(centerX, tipY))
    }
}

private fun DrawScope.drawPortals(engine: GameEngine, h: Float) {
    engine.portals.forEach { portal ->
        val pulse = 0.8f + sin(engine.runTime * 8f) * 0.2f
        val color = if (portal.targetUpsideDown) StormViolet else ShieldEmerald

        drawOval(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.Transparent, color.copy(alpha = 0.34f * pulse), Color.Transparent),
                startX = portal.x - 46f,
                endX = portal.x + 46f,
            ),
            topLeft = Offset(portal.x - 46f, 52f),
            size = Size(92f, h - 104f),
        )
        drawLine(
            color = MoonSilver.copy(alpha = 0.8f),
            start = Offset(portal.x, 70f),
            end = Offset(portal.x, h - 70f),
            strokeWidth = 3.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), engine.runTime * 90f),
        )

        val cy = h * 0.5f
        drawCircle(color.copy(alpha = 0.22f), 58f * pulse, Offset(portal.x, cy))
        drawCircle(MoonSilver, 38f, Offset(portal.x, cy), style = Stroke(width = 4f))
        drawCircle(color, 30f, Offset(portal.x, cy), style = Stroke(width = 3.5f))
    }
}

private fun DrawScope.drawLightningHazards(engine: GameEngine, h: Float) {
    engine.lightningStrikes.filter { !it.isBackgroundOnly }.forEach { strike ->
        if (!strike.isActive) {
            val warnAlpha = 0.35f + strike.telegraphProgress * 0.65f
            drawLine(
                color = RelicGold.copy(alpha = warnAlpha),
                start = Offset(strike.x, 60f),
                end = Offset(strike.x, h - 60f),
                strokeWidth = 4f + strike.telegraphProgress * 5f,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f), engine.runTime * 120f),
            )
            drawCircle(RelicGold.copy(alpha = warnAlpha), 14f, Offset(strike.x, 82f))
            drawCircle(RelicGold.copy(alpha = warnAlpha), 14f, Offset(strike.x, h - 82f))
        } else {
            drawOval(
                brush = Brush.horizontalGradient(
                    colors = listOf(Color.Transparent, Color(0xFFBAE6FD).copy(alpha = 0.34f), Color.Transparent),
                    startX = strike.x - 32f,
                    endX = strike.x + 32f,
                ),
                topLeft = Offset(strike.x - 32f, 45f),
                size = Size(64f, h - 90f),
            )
            drawForkedBolt(strike.x, 50f, h - 50f, strike.seed + 7, Color(0xFF7DD3FC), 14f)
            drawForkedBolt(strike.x, 50f, h - 50f, strike.seed, Color.White, 6.5f)
        }
    }
}

private fun DrawScope.drawForkedBolt(
    x: Float,
    topY: Float,
    bottomY: Float,
    seed: Long,
    color: Color,
    strokeWidth: Float,
) {
    val rng = Random(seed)
    val segments = 10
    val stepY = (bottomY - topY) / segments
    val path = Path().apply {
        moveTo(x, topY)
        for (i in 1 until segments) {
            lineTo(x + (rng.nextFloat() - 0.5f) * 68f, topY + i * stepY)
        }
        lineTo(x + (rng.nextFloat() - 0.5f) * 24f, bottomY)
    }
    drawPath(path, color, style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round))
}

private fun DrawScope.drawCollectibles(
    engine: GameEngine,
    coinBitmap: ImageBitmap,
    bloodOrbBitmap: ImageBitmap,
    friendBitmap: ImageBitmap,
    heartBitmap: ImageBitmap,
    shieldBitmap: ImageBitmap,
) {
    // Small spinning 3D yellow Coins (1-by-1 score & Boost currency)
    engine.coinOrbs.forEach { c ->
        val cy = c.y + sin(engine.runTime * 4.2f + c.phase) * 7f
        val spinScale = abs(cos(engine.runTime * 4.5f + c.phase)).coerceIn(0.24f, 1f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(RelicGold.copy(alpha = 0.36f), Color.Transparent),
                center = Offset(c.x, cy),
                radius = 30f,
            ),
            radius = 30f,
            center = Offset(c.x, cy),
        )
        val coinSize = 36
        scale(scaleX = spinScale, scaleY = 1f, pivot = Offset(c.x, cy)) {
            drawImage(
                image = coinBitmap,
                dstOffset = IntOffset((c.x - coinSize / 2f).toInt(), (cy - coinSize / 2f).toInt()),
                dstSize = IntSize(coinSize, coinSize),
            )
        }
    }

    // Rare Blood medallion pickups — VISIBLY BIGGER than Coin (Skin currency)
    engine.bloodDrops.forEach { d ->
        val cy = d.y + sin(engine.runTime * 4.4f + d.phase) * 10f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(BloodBright.copy(alpha = 0.46f), Color.Transparent),
                center = Offset(d.x, cy),
                radius = 44f,
            ),
            radius = 44f,
            center = Offset(d.x, cy),
        )
        val orbSize = 62
        drawImage(
            image = bloodOrbBitmap,
            dstOffset = IntOffset((d.x - orbSize / 2f).toInt(), (cy - orbSize / 2f).toInt()),
            dstSize = IntSize(orbSize, orbSize),
        )
    }

    // Rare Bat Friend glossy orange +1 bat bubble — VISIBLY BIGGER than Coin
    engine.friendOrbs.forEach { f ->
        val cy = f.y + sin(engine.runTime * 3.8f + f.phase) * 12f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF8C2B).copy(alpha = 0.48f), Color.Transparent),
                center = Offset(f.x, cy),
                radius = 58f,
            ),
            radius = 58f,
            center = Offset(f.x, cy),
        )
        val friendSize = 68
        drawImage(
            image = friendBitmap,
            dstOffset = IntOffset((f.x - friendSize / 2f).toInt(), (cy - friendSize / 2f).toInt()),
            dstSize = IntSize(friendSize, friendSize),
        )
    }

    // Rare Extra Heart (+1 Heart) glossy pink bubble — VISIBLY BIGGER than Coin
    engine.heartOrbs.forEach { hOrb ->
        val cy = hOrb.y + sin(engine.runTime * 4.0f + hOrb.phase) * 11f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF3B82).copy(alpha = 0.48f), Color.Transparent),
                center = Offset(hOrb.x, cy),
                radius = 58f,
            ),
            radius = 58f,
            center = Offset(hOrb.x, cy),
        )
        val heartSize = 68
        drawImage(
            image = heartBitmap,
            dstOffset = IntOffset((hOrb.x - heartSize / 2f).toInt(), (cy - heartSize / 2f).toInt()),
            dstSize = IntSize(heartSize, heartSize),
        )
    }

    // Protective Blue Moon Shield Bubble — VISIBLY BIGGER than Coin
    engine.shieldOrbs.forEach { s ->
        val pulse = 1f + sin(engine.runTime * 6.5f) * 0.06f
        val r = 34f * pulse
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ShieldEmerald.copy(alpha = 0.52f), Color.Transparent),
                center = Offset(s.x, s.y),
                radius = r * 1.9f,
            ),
            radius = r * 1.9f,
            center = Offset(s.x, s.y),
        )
        val bubbleSize = (r * 2.15f).toInt()
        drawImage(
            image = shieldBitmap,
            dstOffset = IntOffset((s.x - bubbleSize / 2f).toInt(), (s.y - bubbleSize / 2f).toInt()),
            dstSize = IntSize(bubbleSize, bubbleSize),
        )
    }
}

private fun DrawScope.drawSwarmBats(engine: GameEngine, frames: BatSpriteFrames) {
    // Use the exact same animated game bat sprite for the swarming flock!
    val baseFrame = ((engine.runTime * 11.5f).toInt()) % frames.frameCount
    engine.swarmBats.forEachIndexed { idx, sb ->
        val drawH = (sb.scale * 118f).coerceIn(48f, 96f)
        drawBatSprite(
            frames = frames,
            frameIndex = baseFrame + idx * 2,
            cx = sb.x,
            cy = sb.y,
            drawHeight = drawH,
            bodyColor = Color(0xFF141622).copy(alpha = 0.88f),
            ribColor = Color(0xFF7D85AD).copy(alpha = 0.72f),
            upsideDown = false,
        )
    }
}

private fun DrawScope.drawFallingRock(
    x: Float,
    y: Float,
    radius: Float,
    rotation: Float,
    seed: Float,
    alpha: Float,
    darkColor: Color,
    lightColor: Color,
    showStreak: Boolean,
) {
    if (showStreak) {
        drawLine(
            color = lightColor.copy(alpha = alpha * 0.28f),
            start = Offset(x, y - radius * 2.6f),
            end = Offset(x, y - radius * 0.4f),
            strokeWidth = (radius * 0.28f).coerceAtLeast(1.2f),
            cap = StrokeCap.Round,
        )
    }
    rotate(degrees = rotation, pivot = Offset(x, y)) {
        val r0 = radius * (0.92f + 0.22f * sin(seed * 1.3f))
        val r1 = radius * (0.86f + 0.25f * cos(seed * 2.1f))
        val r2 = radius * (0.95f + 0.18f * sin(seed * 3.4f))
        val r3 = radius * (0.78f + 0.28f * cos(seed * 1.7f))
        val r4 = radius * (0.88f + 0.20f * sin(seed * 2.9f))
        val rockPath = Path().apply {
            moveTo(x - r0 * 0.8f, y - r0 * 0.5f)
            lineTo(x + r1 * 0.15f, y - r1)
            lineTo(x + r2 * 0.95f, y - r2 * 0.22f)
            lineTo(x + r3 * 0.62f, y + r3 * 0.88f)
            lineTo(x - r4 * 0.72f, y + r4 * 0.64f)
            close()
        }
        val facetLight = Path().apply {
            moveTo(x - r0 * 0.8f, y - r0 * 0.5f)
            lineTo(x + r1 * 0.15f, y - r1)
            lineTo(x + r2 * 0.25f, y - r2 * 0.05f)
            lineTo(x - r4 * 0.72f, y + r4 * 0.64f)
            close()
        }
        drawPath(rockPath, darkColor.copy(alpha = alpha))
        drawPath(facetLight, lightColor.copy(alpha = alpha * 0.92f))
        drawPath(rockPath, Color(0xFF0A0B0E).copy(alpha = alpha * 0.55f), style = Stroke(width = 1.1f, join = StrokeJoin.Miter))
    }
}

private fun DrawScope.drawFallingSpores(engine: GameEngine) {
    engine.fallingSpores.forEach { sp ->
        val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
        drawFallingRock(
            x = sp.x,
            y = sp.y,
            radius = sp.size,
            rotation = sp.rotation,
            seed = sp.shapeSeed,
            alpha = alpha * 0.95f,
            darkColor = if (sp.isPurple) Color(0xFF282633) else Color(0xFF1A1D24),
            lightColor = if (sp.isPurple) Color(0xFF6A647A) else Color(0xFF535966),
            showStreak = true,
        )
    }
}

private fun DrawScope.drawHangingBranchBats(
    w: Float,
    scroll: Float,
    runTime: Float,
    branchBatBitmap: ImageBitmap,
) {
    // Small upside-down hanging bat perched on a branch, appearing randomly along the upper cave background
    val aspect = branchBatBitmap.width.toFloat() / branchBatBitmap.height.toFloat()
    val slotSpacing = 410f
    val off = -((scroll * 0.28f) % slotSpacing)
    var x = off - slotSpacing
    var idx = ((scroll * 0.28f) / slotSpacing).toInt()
    while (x < w + slotSpacing) {
        val hash = sin((idx * 127.1 + 311.7).toFloat())
        // Appear at varied, random-looking upper positions rather than every slot
        if (hash > -0.25f) {
            val scaleVar = 0.78f + ((idx * 37) % 10) * 0.045f
            val drawH = 68f * scaleVar
            val drawW = drawH * aspect
            val jitterX = sin(idx * 4.3f) * 95f
            val cx = x + slotSpacing * 0.5f + jitterX
            val topY = 14f + abs(cos(idx * 2.7f)) * 44f
            val sway = sin(runTime * 1.9f + idx * 1.7f) * 6.5f
            rotate(degrees = sway, pivot = Offset(cx, topY)) {
                drawImage(
                    image = branchBatBitmap,
                    dstOffset = IntOffset((cx - drawW * 0.5f).toInt(), topY.toInt()),
                    dstSize = IntSize(drawW.toInt(), drawH.toInt()),
                    alpha = 0.72f,
                )
            }
        }
        x += slotSpacing
        idx++
    }
}

private fun DrawScope.drawBgBats(engine: GameEngine, frames: BatSpriteFrames) {
    engine.bgBats.forEachIndexed { idx, b ->
        if (b.isHanging) {
            // Little bats hanging upside down from the jagged cave ceiling, gently swaying
            val sway = sin(engine.runTime * 2.1f + b.phase) * 7f
            rotate(degrees = sway, pivot = Offset(b.x, b.y - 8f)) {
                drawBatSprite(
                    frames = frames,
                    frameIndex = 2, // tucked hanging pose
                    cx = b.x,
                    cy = b.y + 12f * b.scale * 3f,
                    drawHeight = 68f * b.scale * 2.2f,
                    bodyColor = Color(0xFF0A0A10).copy(alpha = b.alpha),
                    ribColor = Color(0xFF565973).copy(alpha = b.alpha * 0.55f),
                    upsideDown = true,
                )
            }
        } else {
            // Realistic little dark bats flying randomly at varied speeds, flap cadences & tilts
            val flapIdx = ((engine.runTime * b.flapRate).toInt()) + idx * 3
            val tiltDeg = (b.vy * 0.26f).coerceIn(-20f, 20f)
            rotate(degrees = tiltDeg, pivot = Offset(b.x, b.y)) {
                drawBatSprite(
                    frames = frames,
                    frameIndex = flapIdx,
                    cx = b.x,
                    cy = b.y,
                    drawHeight = 82f * b.scale * 2.1f,
                    bodyColor = Color(0xFF0D0E16).copy(alpha = b.alpha),
                    ribColor = Color(0xFF6B7094).copy(alpha = b.alpha * 0.54f),
                    upsideDown = false,
                )
            }
        }
    }
}

private fun DrawScope.drawCaveSpiders(engine: GameEngine) {
    engine.caveSpiders.forEach { sp ->
        val sx = sp.x
        val sy = sp.currentY
        val s = sp.scale

        // Thin pale silk thread stretching cleanly from the black cave ceiling down to the spider
        drawLine(
            color = Color(0xFFD6DCE8).copy(alpha = 0.62f),
            start = Offset(sx, 26f),
            end = Offset(sx, sy - 10f * s),
            strokeWidth = 1.6f,
        )

        // Dark angular legs wiggling slightly while descending/climbing
        val wiggle = sin(engine.runTime * 11f + sp.id) * 4.5f
        val legColor = Color(0xFF0C0C12)
        for (side in listOf(-1f, 1f)) {
            for (i in 0 until 4) {
                val dy = (i - 1.5f) * 6.5f * s
                val kx = sx + side * (16f + (i % 2) * 5f) * s
                val ky = sy + dy - 5f * s + (if (i % 2 == 0) wiggle else -wiggle)
                val fx = sx + side * (25f + (i % 2) * 4f) * s
                val fy = sy + dy + 9f * s - (if (i % 2 == 0) wiggle * 0.5f else -wiggle * 0.5f)
                val p = Path().apply {
                    moveTo(sx + side * 6f * s, sy + dy * 0.4f)
                    lineTo(kx, ky)
                    lineTo(fx, fy)
                }
                drawPath(p, legColor, style = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round))
            }
        }

        // Spider abdomen & head
        drawCircle(Color(0xFF0A0A10), 13.5f * s, Offset(sx, sy - 5f * s))
        drawCircle(Color(0xFF282838), 13.5f * s, Offset(sx, sy - 5f * s), style = Stroke(width = 1.4f))
        drawCircle(Color(0xFF14141E), 9.5f * s, Offset(sx, sy + 7f * s))

        // Tiny glowing red eyes
        drawCircle(Color(0xFFFF304F), 2.3f * s, Offset(sx - 3.6f * s, sy + 9f * s))
        drawCircle(Color(0xFFFF304F), 2.3f * s, Offset(sx + 3.6f * s, sy + 9f * s))
    }
}

private val PIRANHA_PLANT_RES_IDS = intArrayOf(
    R.drawable.plant_frame_00,
    R.drawable.plant_frame_01,
    R.drawable.plant_frame_02,
    R.drawable.plant_frame_03,
    R.drawable.plant_frame_04,
    R.drawable.plant_frame_05,
    R.drawable.plant_frame_06,
    R.drawable.plant_frame_07,
    R.drawable.plant_frame_08,
    R.drawable.plant_frame_09,
    R.drawable.plant_frame_10,
    R.drawable.plant_frame_11,
)

@Composable
private fun rememberPiranhaPlantFrames(): List<ImageBitmap> {
    val resources = LocalContext.current.resources
    return remember(resources) {
        PIRANHA_PLANT_RES_IDS.map { ImageBitmap.imageResource(resources, it) }
    }
}

private fun DrawScope.drawPiranhaPlants(
    engine: GameEngine,
    frames: List<ImageBitmap>,
) {
    if (frames.isEmpty()) return
    engine.piranhaPlants.forEach { plant ->
        val sizePx = (200f * plant.scale).toInt().coerceAtLeast(80)
        val topY = plant.baseY - plant.currentRise - plant.lungeOffset
        val leftX = plant.x - sizePx * 0.56f
        val frameIndex = ((plant.animTime * 11f).toInt() + plant.id.toInt()) % frames.size
        val bmp = frames[frameIndex.coerceIn(0, frames.lastIndex)]

        // Extend thick dark root-stem beneath the sprite so it never floats above the cave floor while lunging
        val spriteBottomY = topY + sizePx * 0.96f
        if (spriteBottomY < engine.logicalHeight + 40f) {
            drawLine(
                color = Color(0xFF06060B),
                start = Offset(plant.x - sizePx * 0.04f, spriteBottomY - 18f),
                end = Offset(plant.x - sizePx * 0.04f, engine.logicalHeight + 40f),
                strokeWidth = (18f * plant.scale).coerceAtLeast(10f),
                cap = StrokeCap.Round,
            )
        }

        // Subtle crimson jaw backlight so the snapping mouth reads cleanly against dark cave walls
        val jawCenter = Offset(plant.x - sizePx * 0.16f, topY + sizePx * 0.24f)
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFF2438).copy(alpha = 0.28f), Color.Transparent),
                center = jawCenter,
                radius = 52f * plant.scale,
            ),
            radius = 52f * plant.scale,
            center = jawCenter,
        )

        drawImage(
            image = bmp,
            dstOffset = IntOffset(leftX.toInt(), topY.toInt()),
            dstSize = IntSize(sizePx, sizePx),
        )

        // Small dark cave soil mound right where the plant breaks through the ground
        drawOval(
            color = Color(0xFF07070D),
            topLeft = Offset(plant.x - 42f * plant.scale, engine.logicalHeight - 34f),
            size = Size(84f * plant.scale, 36f),
        )
    }
}

private fun DrawScope.drawFallingSpikes(
    engine: GameEngine,
    spikeBitmap: ImageBitmap,
) {
    engine.fallingSpikes.forEach { sp ->
        val drawW = (56f * sp.scale).toInt().coerceAtLeast(32)
        val drawH = (112f * sp.scale).toInt().coerceAtLeast(64)
        val jitterX = if (!sp.falling) {
            kotlin.math.sin(sp.warnTimer * 52f + sp.id.toFloat()) * 4.5f
        } else {
            0f
        }
        val drawX = sp.x + jitterX - drawW * 0.5f
        val drawY = sp.y

        // Subtle ceiling telegraph glow before the spike breaks free
        if (!sp.falling) {
            val pulse = (0.5f + 0.5f * kotlin.math.sin(sp.warnTimer * 18f)).coerceIn(0.2f, 1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF8ADBD5).copy(alpha = 0.28f * pulse), Color.Transparent),
                    center = Offset(sp.x, sp.y + 18f),
                    radius = drawW * 1.15f,
                ),
                radius = drawW * 1.15f,
                center = Offset(sp.x, sp.y + 18f),
            )
            // Faint falling trajectory line so player can dodge cleanly
            drawLine(
                color = Color(0xFFE8F7F6).copy(alpha = 0.14f * pulse),
                start = Offset(sp.x, sp.y + drawH * 0.85f),
                end = Offset(sp.x, engine.logicalHeight - 24f),
                strokeWidth = 2f,
            )
        } else {
            // Crisp falling air-streak trail above the stalactite
            drawLine(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.Transparent, Color(0xFF93BCBC).copy(alpha = 0.42f)),
                    startY = (drawY - 96f).coerceAtLeast(0f),
                    endY = drawY + 18f,
                ),
                start = Offset(sp.x, (drawY - 96f).coerceAtLeast(0f)),
                end = Offset(sp.x, drawY + 18f),
                strokeWidth = 3.5f * sp.scale,
                cap = StrokeCap.Round,
            )
        }

        // Subtle cool-mint rim glow behind the black silhouette so it reads crisply against dark cave walls
        drawOval(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFF8ADBD5).copy(alpha = 0.20f), Color.Transparent),
                center = Offset(sp.x + jitterX, drawY + drawH * 0.44f),
                radius = drawH * 0.52f,
            ),
            topLeft = Offset(drawX - 10f, drawY - 8f),
            size = Size(drawW + 20f, drawH + 16f),
        )

        drawImage(
            image = spikeBitmap,
            dstOffset = IntOffset(drawX.toInt(), drawY.toInt()),
            dstSize = IntSize(drawW, drawH),
        )
    }
}

private fun DrawScope.drawUltraWaves(engine: GameEngine) {
    engine.ultraWaves.forEach { wv ->
        val p = wv.progress
        val alpha = (1f - p).coerceIn(0f, 1f)
        repeat(4) { i ->
            val rp = (p * 1.45f - i * 0.16f).coerceIn(0f, 1f)
            if (rp > 0f && rp < 1f) {
                val radius = rp * 980f + 24f
                val ringAlpha = (1f - rp) * alpha
                val color = if (i % 2 == 0) Color(0xFF56F0FF) else Color(0xFFFFE042)
                drawCircle(
                    color = color.copy(alpha = ringAlpha * 0.85f),
                    radius = radius,
                    center = Offset(wv.originX, wv.originY),
                    style = Stroke(width = (14f - rp * 9f).coerceAtLeast(2.5f)),
                )
            }
        }
    }
}

private fun DrawScope.drawOrganicCaveFrame(
    w: Float,
    h: Float,
    scroll: Float,
    caveStalactitesTop: ImageBitmap,
) {
    // Seamless scrolling sharp stalactite triangles pointing DOWN (ceiling) & UP (floor), some inclined!
    val aspect = caveStalactitesTop.width.toFloat() / caveStalactitesTop.height.toFloat()
    val tint = ColorFilter.tint(Color(0xFF06060B))

    val topH = 98f
    val topW = topH * aspect
    val topStep = topW * 0.88f
    val topOff = -((scroll * 0.90f) % topStep)
    var tx = topOff - topStep
    var ti = 0
    while (tx < w + topStep) {
        val tilt = when (ti % 3) {
            0 -> 0f
            1 -> -6f
            else -> 6f
        }
        rotate(degrees = tilt, pivot = Offset(tx + topW * 0.5f, 0f)) {
            drawImage(
                image = caveStalactitesTop,
                dstOffset = IntOffset(tx.toInt(), -18),
                dstSize = IntSize((topW + 4f).toInt(), topH.toInt()),
                colorFilter = tint,
            )
        }
        tx += topStep
        ti++
    }

    val botH = 88f
    val botW = botH * aspect
    val botStep = botW * 0.90f
    val botOff = -((scroll * 0.90f) % botStep)
    var bx = botOff - botStep
    var bi = 0
    while (bx < w + botStep) {
        val tilt = when (bi % 3) {
            0 -> 0f
            1 -> 7f
            else -> -6f
        }
        val pivotX = bx + botW * 0.5f
        rotate(degrees = tilt, pivot = Offset(pivotX, h)) {
            scale(scaleX = 1f, scaleY = -1f, pivot = Offset(pivotX, h - botH * 0.5f + 16f)) {
                drawImage(
                    image = caveStalactitesTop,
                    dstOffset = IntOffset(bx.toInt(), (h - botH + 16f).toInt()),
                    dstSize = IntSize((botW + 4f).toInt(), botH.toInt()),
                    colorFilter = tint,
                )
            }
        }
        bx += botStep
        bi++
    }
}

private fun DrawScope.drawBacklitDragon(
    engine: GameEngine,
    w: Float,
    h: Float,
    dragonFrames: DragonSpriteFrames,
) {
    val d = engine.dragon
    if (!d.active && d.enterProgress <= 0f) return
    val p = d.enterProgress.coerceIn(0f, 1f)
    val isAttacking = d.mouthCharge > 0f

    // Resize the animated flying black dragon larger than the bat while keeping open space between them
    val drawW = if (isAttacking) 468f else 435f
    val drawH = drawW / dragonFrames.aspectRatio
    val targetCenterX = (w - 58f).coerceAtLeast(engine.batX + 290f)
    val attackPullback = if (isAttacking) 26f * d.mouthCharge.coerceIn(0f, 1f) else 0f
    val dragonX = (w + 250f) + ((targetCenterX - (w + 250f)) * p) + attackPullback
    val hoverBob = sin(d.wingPhase * 0.85f) * 14f
    val dragonY = d.y + hoverBob

    // Fiery backlight blooming behind the flapping black dragon silhouette
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFFFF8C3A).copy(alpha = 0.72f * p),
                Color(0xFFE04820).copy(alpha = 0.42f * p),
                Color(0xFF8C2418).copy(alpha = 0.18f * p),
                Color.Transparent,
            ),
            center = Offset(dragonX + 6f, dragonY - 8f),
            radius = 240f,
        ),
        radius = 240f,
        center = Offset(dragonX + 6f, dragonY - 8f),
    )

    // 3. Draw animated flying black dragon GIF frame
    val frameIdx = ((engine.runTime * 10.5f).toInt()) % dragonFrames.frameCount
    val frame = dragonFrames.frames[((frameIdx % dragonFrames.frameCount) + dragonFrames.frameCount) % dragonFrames.frameCount]
    val tiltDeg = sin(d.wingPhase * 0.7f) * 2.5f + (d.mouthCharge * -5.0f)
    val topLeftX = dragonX - drawW * 0.50f
    val topLeftY = dragonY - drawH * 0.48f

    rotate(degrees = tiltDeg, pivot = Offset(dragonX, dragonY)) {
        drawImage(
            image = frame,
            dstOffset = IntOffset(topLeftX.toInt(), topLeftY.toInt()),
            dstSize = IntSize(drawW.toInt(), drawH.toInt()),
            alpha = p,
        )
    }

    // 4. Glowing fiery predator eye glint & charging fireball aligned to the GIF dragon's upper-left head
    val eyeX = topLeftX + drawW * 0.355f
    val eyeY = topLeftY + drawH * 0.255f
    val mouthX = topLeftX + drawW * 0.320f
    val mouthY = topLeftY + drawH * 0.285f

    drawCircle(Color(0xFFFFFFFF).copy(alpha = 0.55f * p), 10f, Offset(eyeX, eyeY))
    drawCircle(Color(0xFFFFE57F).copy(alpha = 0.96f * p), 4.0f, Offset(eyeX, eyeY))

    if (d.mouthCharge > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, RelicGold, DragonEmber, Color.Transparent),
                center = Offset(mouthX, mouthY),
                radius = 20f + d.mouthCharge * 56f,
            ),
            radius = 20f + d.mouthCharge * 56f,
            center = Offset(mouthX, mouthY),
        )
    }
}

private fun DrawScope.drawFireballs(engine: GameEngine) {
    engine.fireballs.forEach { fb ->
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color.White, RelicGold, DragonEmber, Color.Transparent),
                center = Offset(fb.x, fb.y),
                radius = fb.radius * 2.2f,
            ),
            radius = fb.radius * 2.2f,
            center = Offset(fb.x, fb.y),
        )
        drawCircle(RelicAmber, fb.radius * 0.9f, Offset(fb.x, fb.y))
        drawCircle(Color(0xFFFFF5B5), fb.radius * 0.5f, Offset(fb.x - 4f, fb.y - 3f))
    }
}

private val BAT_BODY_RES_IDS = intArrayOf(
    R.drawable.bat_gif_body_0,
    R.drawable.bat_gif_body_1,
    R.drawable.bat_gif_body_2,
    R.drawable.bat_gif_body_3,
    R.drawable.bat_gif_body_4,
    R.drawable.bat_gif_body_5,
    R.drawable.bat_gif_body_6,
    R.drawable.bat_gif_body_7,
    R.drawable.bat_gif_body_8,
)

private val BAT_RIB_RES_IDS = intArrayOf(
    R.drawable.bat_gif_ribs_0,
    R.drawable.bat_gif_ribs_1,
    R.drawable.bat_gif_ribs_2,
    R.drawable.bat_gif_ribs_3,
    R.drawable.bat_gif_ribs_4,
    R.drawable.bat_gif_ribs_5,
    R.drawable.bat_gif_ribs_6,
    R.drawable.bat_gif_ribs_7,
    R.drawable.bat_gif_ribs_8,
)

internal val DRAGON_GIF_RES_IDS = intArrayOf(
    R.drawable.dragon_gif_0,
    R.drawable.dragon_gif_1,
    R.drawable.dragon_gif_2,
    R.drawable.dragon_gif_3,
    R.drawable.dragon_gif_4,
    R.drawable.dragon_gif_5,
    R.drawable.dragon_gif_6,
    R.drawable.dragon_gif_7,
    R.drawable.dragon_gif_8,
    R.drawable.dragon_gif_9,
    R.drawable.dragon_gif_10,
    R.drawable.dragon_gif_11,
)

private class DragonSpriteFrames(
    val frames: List<ImageBitmap>,
) {
    val frameCount: Int get() = frames.size
    val aspectRatio: Float get() = frames.first().width.toFloat() / frames.first().height.toFloat()
}

@Composable
private fun rememberDragonSpriteFrames(): DragonSpriteFrames {
    val resources = LocalContext.current.resources
    return remember(resources) {
        DragonSpriteFrames(
            frames = DRAGON_GIF_RES_IDS.map { ImageBitmap.imageResource(resources, it) },
        )
    }
}

private class BatSpriteFrames(
    val bodies: List<ImageBitmap>,
    val ribs: List<ImageBitmap>,
) {
    val frameCount: Int get() = bodies.size
    val aspectRatio: Float get() = bodies.first().width.toFloat() / bodies.first().height.toFloat()
}

@Composable
private fun rememberBatSpriteFrames(): BatSpriteFrames {
    val resources = LocalContext.current.resources
    return remember(resources) {
        BatSpriteFrames(
            bodies = BAT_BODY_RES_IDS.map { ImageBitmap.imageResource(resources, it) },
            ribs = BAT_RIB_RES_IDS.map { ImageBitmap.imageResource(resources, it) },
        )
    }
}

/**
 * Reusable static preview of the exact animated GIF bat tinted for any BatSkin.
 * Used on the Home top-left pill, BAT SKINS grid, How to Play, and Ranks list.
 */
@Composable
fun BatSkinPreview(
    skin: BatSkin,
    modifier: Modifier = Modifier,
    unlocked: Boolean = true,
    frameIndex: Int = 0,
) {
    val idx = frameIndex.coerceIn(0, BAT_BODY_RES_IDS.lastIndex)
    val bodyTint = if (unlocked) skin.bodyColor else skin.bodyColor.copy(alpha = 0.50f)
    val ribTint = if (unlocked) skin.ribColor else skin.ribColor.copy(alpha = 0.55f)
    Box(modifier = modifier) {
        Image(
            painter = painterResource(id = BAT_BODY_RES_IDS[idx]),
            contentDescription = skin.title,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(bodyTint),
            modifier = Modifier.fillMaxSize(),
        )
        Image(
            painter = painterResource(id = BAT_RIB_RES_IDS[idx]),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(ribTint),
            modifier = Modifier.fillMaxSize(),
        )
    }
}

private fun DrawScope.drawBatSprite(
    frames: BatSpriteFrames,
    frameIndex: Int,
    cx: Float,
    cy: Float,
    drawHeight: Float,
    bodyColor: Color,
    ribColor: Color,
    upsideDown: Boolean = false,
) {
    val idx = ((frameIndex % frames.frameCount) + frames.frameCount) % frames.frameCount
    val dstH = drawHeight.toInt().coerceAtLeast(1)
    val dstW = (drawHeight * frames.aspectRatio).toInt().coerceAtLeast(1)
    // Shift vertically slightly so the bat's torso sits centered on its hitbox
    val torsoOffsetY = dstH * 0.08f
    val topLeft = IntOffset((cx - dstW / 2f).toInt(), (cy - dstH / 2f + torsoOffsetY).toInt())
    val dstSize = IntSize(dstW, dstH)

    val drawLayers: DrawScope.() -> Unit = {
        drawImage(
            image = frames.bodies[idx],
            dstOffset = topLeft,
            dstSize = dstSize,
            colorFilter = ColorFilter.tint(bodyColor),
        )
        drawImage(
            image = frames.ribs[idx],
            dstOffset = topLeft,
            dstSize = dstSize,
            colorFilter = ColorFilter.tint(ribColor),
        )
    }

    if (upsideDown) {
        scale(scaleX = 1f, scaleY = -1f, pivot = Offset(cx, cy)) {
            drawLayers()
        }
    } else {
        drawLayers()
    }
}

private fun DrawScope.drawCompanionBats(engine: GameEngine, skin: BatSkin, frames: BatSpriteFrames) {
    val shown = engine.batFriendsRescued.toInt().coerceAtMost(4)
    if (shown <= 0 || engine.trail.isEmpty()) return

    val baseFrame = ((engine.runTime * 8.5f).toInt()) % frames.frameCount
    for (i in 1..shown) {
        val trailIdx = (i * 9).coerceAtMost(engine.trail.size - 1)
        val pos = engine.trail[trailIdx]
        val offsetX = pos.x - (i * 34f)
        val offsetY = pos.y + sin(engine.runTime * 6f + i * 1.5f) * 10f
        drawBatSprite(
            frames = frames,
            frameIndex = baseFrame + i * 2,
            cx = offsetX,
            cy = offsetY,
            drawHeight = 52f,
            bodyColor = skin.bodyColor,
            ribColor = skin.ribColor,
            upsideDown = engine.isUpsideDown,
        )
    }
}

private fun DrawScope.drawPlayerBat(engine: GameEngine, skin: BatSkin, frames: BatSpriteFrames) {
    val flicker = engine.invulnTimer > 0f && ((engine.invulnTimer * 16f).toInt() % 2 == 0)
    if (flicker) return

    val tilt = (engine.batVy * 0.042f).coerceIn(-26f, 26f)
    // Match the original GIF ~8.3 fps cadence (120ms per frame), slightly faster right after a tap!
    val flapSpeed = 8.5f + engine.flapImpulseVisual * 2.5f
    val frameIndex = (engine.runTime * flapSpeed).toInt()

    if (engine.hasShield) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(ShieldEmerald.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(engine.batX, engine.batY),
                radius = 64f,
            ),
            radius = 64f,
            center = Offset(engine.batX, engine.batY),
        )
        drawCircle(ShieldEmerald, 48f, Offset(engine.batX, engine.batY), style = Stroke(width = 3.5f))
    }

    // Extra subtle halo so the playable bat always pops clearly against dark caves
    val haloBoost = 0.24f + engine.cavernDarkness * 0.28f
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(skin.auraColor.copy(alpha = haloBoost), Color.Transparent),
            center = Offset(engine.batX, engine.batY),
            radius = 60f,
        ),
        radius = 60f,
        center = Offset(engine.batX, engine.batY),
    )

    rotate(degrees = tilt, pivot = Offset(engine.batX, engine.batY)) {
        drawBatSprite(
            frames = frames,
            frameIndex = frameIndex,
            cx = engine.batX,
            cy = engine.batY,
            drawHeight = 78f * (1f + engine.flapImpulseVisual * 0.06f),
            bodyColor = skin.bodyColor,
            ribColor = skin.ribColor,
            upsideDown = engine.isUpsideDown,
        )
    }
}

/**
 * Sleek aerodynamic flying Moonbat inspired by the user's VID-20261221-WA0001.mp4:
 * pointed needle tail trailing left, curved streamlined torso, rounded forward head with
 * twin crisp pointed ears facing right, giant crescent scalloped wing smoothly sweeping from
 * full upstroke (+1) through flush mid-glide (0) to deep downstroke (-1), and signature
 * curved silver/colored bone highlight lines tracing the wing membrane and body flank.
 * Supports all 14 playable BatSkins and distinct wing visual styles!
 */
fun DrawScope.drawBatShape(
    cx: Float,
    cy: Float,
    scale: Float,
    wingFlap: Float,
    bodyColor: Color,
    edgeColor: Color,
    eyeColor: Color,
    upsideDown: Boolean = false,
    ribColor: Color = Color(0xFFDCE4E8),
    wingStyle: BatWingStyle = BatWingStyle.CLASSIC,
) {
    val f = if (upsideDown) -1f else 1f
    val s = scale
    val strokeW = (1.9f * s).coerceAtLeast(1.1f)
    val ribW = (1.65f * s).coerceAtLeast(0.95f)
    val flap = wingFlap.coerceIn(-1f, 1f)
    val absFlap = abs(flap)

    // 1. Sleek curved sweeping crescent wing (exact mirrored silhouette from VID-20261221-WA0001!)
    val wingDir = flap * f
    val wingHeight = absFlap * 54f * s + 6f * s
    val shoulderX = cx + 8f * s
    val shoulderY = cy - 3f * s * f

    if (absFlap > 0.14f) {
        val tipX = cx - (14f + absFlap * 18f) * s
        val tipY = cy - wingHeight * wingDir
        val crestSpurX = cx - (4f + absFlap * 14f) * s
        val crestSpurY = cy - (wingHeight * 0.96f) * wingDir
        val midSpurX = cx + (2f - absFlap * 10f) * s
        val midSpurY = cy - (wingHeight * 0.60f) * wingDir
        val lowSpurX = cx + (6f - absFlap * 2f) * s
        val lowSpurY = cy - (wingHeight * 0.28f) * wingDir
        val tailJoinX = cx - 20f * s
        val tailJoinY = cy - 1f * s * f

        val wingPath = Path().apply {
            moveTo(shoulderX, shoulderY)
            // Sweeping convex leading edge curving back-up (or back-down) from shoulder to sharp tip
            cubicTo(
                cx + (20f * s), cy - (wingHeight * 0.26f) * wingDir,
                cx + (14f * s), cy - (wingHeight * 0.86f) * wingDir,
                crestSpurX, crestSpurY,
            )
            // Sharp outer wing tip extending slightly back-left
            lineTo(tipX, tipY)
            // First crisp concave crescent scallop biting right-inward to mid finger spur
            quadraticTo(
                cx - (8f * s), cy - (wingHeight * 0.72f) * wingDir,
                midSpurX, midSpurY,
            )
            // Second crisp concave crescent scallop biting inward to inner wing spur
            quadraticTo(
                cx + (0f * s), cy - (wingHeight * 0.42f) * wingDir,
                lowSpurX, lowSpurY,
            )
            // Trailing sweep connecting cleanly along the sleek upper flank toward tail
            quadraticTo(
                cx - (8f * s), cy - (wingHeight * 0.14f) * wingDir,
                tailJoinX, tailJoinY,
            )
            close()
        }

        // Extra luminous outer glow for GLOW_RIBS and NEON_PULSE skins
        if (wingStyle == BatWingStyle.GLOW_RIBS || wingStyle == BatWingStyle.NEON_PULSE) {
            drawPath(
                wingPath,
                color = ribColor.copy(alpha = 0.28f),
                style = Stroke(width = strokeW * 3.2f, join = StrokeJoin.Round, cap = StrokeCap.Round),
            )
        }

        // Filled sleek membrane
        drawPath(
            path = wingPath,
            brush = Brush.verticalGradient(
                colors = if (wingDir >= 0f) listOf(edgeColor, bodyColor) else listOf(bodyColor, edgeColor),
                startY = cy - wingHeight,
                endY = cy + wingHeight,
            ),
        )

        // Crisp silhouette outline (with blazing rim on DRAGON_WING & NEON_PULSE)
        val edgeStrokeColor = when (wingStyle) {
            BatWingStyle.DRAGON_WING -> ribColor.copy(alpha = 0.94f)
            BatWingStyle.NEON_PULSE -> ribColor.copy(alpha = 0.88f)
            else -> edgeColor.copy(alpha = 0.92f)
        }
        drawPath(
            wingPath,
            edgeStrokeColor,
            style = Stroke(width = strokeW, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )

        // Signature curved silver/colored wing bone highlight ribs from the video!
        val ribAlpha = if (wingStyle == BatWingStyle.CLASSIC) 0.82f else 0.96f
        val ribMain = Path().apply {
            moveTo(shoulderX - 1f * s, shoulderY)
            quadraticTo(
                cx + 12f * s, cy - (wingHeight * 0.56f) * wingDir,
                crestSpurX + 1f * s, crestSpurY + 1.5f * s * wingDir,
            )
        }
        drawPath(ribMain, ribColor.copy(alpha = ribAlpha), style = Stroke(width = ribW, cap = StrokeCap.Round))

        val ribSecondary = Path().apply {
            moveTo(shoulderX - 2f * s, shoulderY)
            quadraticTo(
                cx + 2f * s, cy - (wingHeight * 0.36f) * wingDir,
                midSpurX, midSpurY,
            )
        }
        drawPath(ribSecondary, ribColor.copy(alpha = ribAlpha * 0.80f), style = Stroke(width = ribW * 0.82f, cap = StrokeCap.Round))

        val ribLower = Path().apply {
            moveTo(shoulderX - 4f * s, shoulderY + 1f * s * f)
            quadraticTo(
                cx - 6f * s, cy - (wingHeight * 0.22f) * wingDir,
                lowSpurX, lowSpurY,
            )
        }
        drawPath(ribLower, ribColor.copy(alpha = ribAlpha * 0.58f), style = Stroke(width = ribW * 0.68f, cap = StrokeCap.Round))

        // Tiny glowing stars inside the wing for STARLIGHT skins
        if (wingStyle == BatWingStyle.STARLIGHT && absFlap > 0.32f) {
            drawCircle(ribColor, 1.9f * s, Offset(cx - 2f * s, cy - wingHeight * 0.72f * wingDir))
            drawCircle(ribColor.copy(alpha = 0.88f), 1.4f * s, Offset(cx + 5f * s, cy - wingHeight * 0.44f * wingDir))
            drawCircle(ribColor.copy(alpha = 0.92f), 1.5f * s, Offset(cx - 10f * s, cy - wingHeight * 0.54f * wingDir))
        }
    } else {
        // Streamlined tucked wing blade (exact middle glide frame of the video!)
        val tuckedWing = Path().apply {
            moveTo(cx + 12f * s, cy - 3f * s * f)
            quadraticTo(cx - 8f * s, cy - 12f * s * f, cx - 34f * s, cy - 10f * s * f)
            quadraticTo(cx - 16f * s, cy - 4f * s * f, cx + 6f * s, cy - 1f * s * f)
            close()
        }
        drawPath(tuckedWing, edgeColor)
        drawPath(
            tuckedWing,
            ribColor.copy(alpha = 0.85f),
            style = Stroke(width = ribW * 0.85f, join = StrokeJoin.Round, cap = StrokeCap.Round),
        )
    }

    // 2. Aerodynamic bullet-shaped bat body facing RIGHT (pointed needle tail left, twin ears right!)
    val bodyPath = Path().apply {
        // Needle tail tip trailing left
        moveTo(cx - 48f * s, cy + 1f * s * f)
        // Smooth curved tail base sweeping down into rounded belly
        quadraticTo(cx - 32f * s, cy + 12f * s * f, cx - 6f * s, cy + 12f * s * f)
        quadraticTo(cx + 20f * s, cy + 12f * s * f, cx + 31f * s, cy + 5f * s * f)
        // Rounded snout curving up into twin pointed bat ears facing right
        quadraticTo(cx + 35f * s, cy + 1f * s * f, cx + 33f * s, cy - 4f * s * f)
        lineTo(cx + 35f * s, cy - 12f * s * f) // front pointed ear
        lineTo(cx + 28f * s, cy - 7f * s * f) // notch between ears
        lineTo(cx + 24f * s, cy - 12f * s * f) // rear ear tip
        lineTo(cx + 21f * s, cy - 6f * s * f) // crown descending smoothly to neck
        // Sleek aerodynamic upper back sweeping cleanly to needle tail
        quadraticTo(cx + 2f * s, cy - 6f * s * f, cx - 22f * s, cy - 3f * s * f)
        quadraticTo(cx - 36f * s, cy - 1f * s * f, cx - 48f * s, cy + 1f * s * f)
        close()
    }
    drawPath(bodyPath, bodyColor)
    drawPath(
        bodyPath,
        if (wingStyle == BatWingStyle.DRAGON_WING || wingStyle == BatWingStyle.NEON_PULSE) {
            ribColor.copy(alpha = 0.78f)
        } else {
            edgeColor.copy(alpha = 0.9f)
        },
        style = Stroke(width = strokeW * 0.95f, join = StrokeJoin.Round, cap = StrokeCap.Round),
    )

    // 3. Signature sweeping silver/colored flank rim highlight (exact detail from video!)
    val flankHighlight = Path().apply {
        moveTo(cx - 34f * s, cy + 2f * s * f)
        quadraticTo(cx - 4f * s, cy + 4.5f * s * f, cx + 22f * s, cy + 1f * s * f)
    }
    drawPath(
        flankHighlight,
        ribColor.copy(alpha = 0.76f),
        style = Stroke(width = ribW * 0.85f, cap = StrokeCap.Round),
    )

    // 4. Crisp focused eye glint on the forward head
    drawCircle(
        color = eyeColor,
        radius = (2.1f * s).coerceAtLeast(1.2f),
        center = Offset(cx + 28f * s, cy - 1.5f * s * f),
    )
}

private fun DrawScope.drawParticles(engine: GameEngine) {
    engine.particles.forEach { p ->
        val alpha = (p.life / p.maxLife).coerceIn(0f, 1f)
        drawCircle(p.color.copy(alpha = alpha), p.size * alpha, Offset(p.x, p.y))
    }
}

private fun DrawScope.drawFloatingPopups(engine: GameEngine) {
    val paint = Paint().apply {
        isAntiAlias = true
        textAlign = Paint.Align.CENTER
        textSize = 30f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    engine.popups.forEach { pop ->
        val alpha = (pop.life / pop.maxLife).coerceIn(0f, 1f)
        paint.color = pop.color.copy(alpha = alpha).toArgb()
        drawContext.canvas.nativeCanvas.drawText(pop.text, pop.x, pop.y, paint)
    }
}

private fun lerpColor(a: Color, b: Color, t: Float): Color {
    val c = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * c,
        green = a.green + (b.green - a.green) * c,
        blue = a.blue + (b.blue - a.blue) * c,
        alpha = a.alpha + (b.alpha - a.alpha) * c,
    )
}
