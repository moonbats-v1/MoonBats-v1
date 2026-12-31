package com.example.ui

import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.game.DRAGON_GIF_RES_IDS
import kotlinx.coroutines.delay
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CaveTealBot
import com.example.ui.theme.CaveTealMid
import com.example.ui.theme.CaveTealTop
import com.example.ui.theme.DragonEmber
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicAmber
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.SilhouetteBlack
import com.example.ui.theme.StormSkyBot
import com.example.ui.theme.StormSkyMid
import com.example.ui.theme.StormSkyTop
import com.example.ui.theme.StormViolet
import kotlin.math.sin

/**
 * Official user-supplied glossy crimson blood medallion icon.
 */
@Composable
fun BloodDropIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_blood_orb),
        contentDescription = "Blood",
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}

/**
 * Official user-supplied glossy crimson blood medallion HUD icon.
 */
@Composable
fun BloodOrbHudIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_blood_orb),
        contentDescription = "Blood",
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}

/**
 * Official user-supplied glossy golden Bat-Coin points icon.
 */
@Composable
fun BatCoinIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_coin_points),
        contentDescription = "Points coin",
        contentScale = ContentScale.Fit,
        modifier = modifier,
    )
}

/**
 * Pale mint-cyan heart matching the 3 lives centered at the top of Gameplay.
 */
@Composable
fun MintHeartIcon(
    filled: Boolean,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val path = Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            cubicTo(w * 0.12f, h * 0.62f, w * 0.04f, h * 0.28f, w * 0.28f, h * 0.16f)
            cubicTo(w * 0.41f, h * 0.10f, w * 0.48f, h * 0.21f, w * 0.5f, h * 0.28f)
            cubicTo(w * 0.52f, h * 0.21f, w * 0.59f, h * 0.10f, w * 0.72f, h * 0.16f)
            cubicTo(w * 0.96f, h * 0.28f, w * 0.88f, h * 0.62f, w * 0.5f, h * 0.88f)
            close()
        }
        if (filled) {
            drawPath(
                path,
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFFBDF2EF), StormViolet),
                    startY = h * 0.12f,
                    endY = h * 0.88f,
                ),
            )
            drawPath(
                path,
                color = Color(0xFF0A1417).copy(alpha = 0.28f),
                style = Stroke(width = w * 0.04f, join = StrokeJoin.Round),
            )
        } else {
            drawPath(
                path,
                color = StormViolet.copy(alpha = 0.28f),
                style = Stroke(width = w * 0.08f, join = StrokeJoin.Round),
            )
        }
    }
}

/**
 * Official user-supplied glossy blue glass Bat-Shield bubble icon.
 */
@Composable
fun BatShieldBubbleIcon(
    active: Boolean,
    modifier: Modifier = Modifier,
) {
    Image(
        painter = painterResource(id = R.drawable.ic_shield_bubble),
        contentDescription = if (active) "Moon Shield active" else "Moon Shield inactive",
        contentScale = ContentScale.Fit,
        modifier = modifier.graphicsLayer {
            alpha = if (active) 1f else 0.42f
        },
    )
}

/**
 * User-supplied black X social button logo.
 */
@Composable
fun XSocialIcon(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black)
            .border(1.2.dp, Color.White.copy(alpha = 0.28f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_x_social_logo),
            contentDescription = "X",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
        )
    }
}

/**
 * User-supplied blue OpenSea social button logo.
 */
@Composable
fun OpenSeaSocialIcon(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.ic_opensea_social_logo),
        contentDescription = "OpenSea",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(CircleShape)
            .border(1.2.dp, Color(0xFF75BCFF).copy(alpha = 0.45f), CircleShape),
    )
}

/**
 * Crisp white globe website icon badge matching the dark slate-teal cavern UI.
 */
@Composable
fun WebsiteSocialIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val r = size.minDimension / 2f
        val c = Offset(w / 2f, h / 2f)
        val stroke = (w * 0.055f).coerceAtLeast(1.8f)

        drawCircle(color = Color(0xFF284147).copy(alpha = 0.90f), radius = r, center = c)
        drawCircle(
            color = Color.White.copy(alpha = 0.42f),
            radius = r - 1f,
            center = c,
            style = Stroke(width = (w * 0.04f).coerceAtLeast(1.2f)),
        )
        // Outer white globe circle
        val gr = r * 0.54f
        drawCircle(Color.White, gr, c, style = Stroke(width = stroke))
        // Equator
        drawLine(Color.White, Offset(c.x - gr, c.y), Offset(c.x + gr, c.y), strokeWidth = stroke * 0.85f)
        // Center meridian oval
        drawOval(
            color = Color.White,
            topLeft = Offset(c.x - gr * 0.46f, c.y - gr),
            size = Size(gr * 0.92f, gr * 2f),
            style = Stroke(width = stroke * 0.85f),
        )
    }
}

/**
 * Stylized weathered 3-plank stone/wood sign board modeled after the user's
 * reference board graphic — drawn crisply as a vector Canvas with true transparency,
 * dark top/bottom post caps, curved notched planks, inner bevel highlights,
 * diagonal subtle sheen, and soft cool slate offset drop shadow.
 */
@Composable
fun CaveScoreBoard(
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.BoxScope.() -> Unit,
) {
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val shadowDx = w * 0.022f
            val shadowDy = h * 0.026f

            fun buildTopCap(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                moveTo(w * 0.355f + dx, h * 0.068f + dy)
                quadraticTo(w * 0.455f + dx, h * 0.022f + dy, w * 0.565f + dx, h * 0.028f + dy)
                lineTo(w * 0.578f + dx, h * 0.115f + dy)
                lineTo(w * 0.362f + dx, h * 0.130f + dy)
                close()
            }

            fun buildBottomCap(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                moveTo(w * 0.398f + dx, h * 0.875f + dy)
                lineTo(w * 0.535f + dx, h * 0.885f + dy)
                lineTo(w * 0.542f + dx, h * 0.968f + dy)
                quadraticTo(w * 0.468f + dx, h * 0.976f + dy, w * 0.402f + dx, h * 0.960f + dy)
                close()
            }

            // Three slightly curved weathered planks matching the reference silhouette
            fun buildPlank1(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                moveTo(w * 0.052f + dx, h * 0.150f + dy)
                quadraticTo(w * 0.47f + dx, h * 0.055f + dy, w * 0.935f + dx, h * 0.120f + dy)
                lineTo(w * 0.902f + dx, h * 0.335f + dy)
                // Notch on right side
                lineTo(w * 0.882f + dx, h * 0.340f + dy)
                lineTo(w * 0.892f + dx, h * 0.358f + dy)
                quadraticTo(w * 0.47f + dx, h * 0.295f + dy, w * 0.095f + dx, h * 0.365f + dy)
                lineTo(w * 0.080f + dx, h * 0.275f + dy)
                lineTo(w * 0.100f + dx, h * 0.268f + dy)
                lineTo(w * 0.090f + dx, h * 0.248f + dy)
                lineTo(w * 0.068f + dx, h * 0.250f + dy)
                close()
            }

            fun buildPlank2(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                moveTo(w * 0.048f + dx, h * 0.398f + dy)
                quadraticTo(w * 0.48f + dx, h * 0.330f + dy, w * 0.955f + dx, h * 0.415f + dy)
                lineTo(w * 0.908f + dx, h * 0.640f + dy)
                quadraticTo(w * 0.48f + dx, h * 0.568f + dy, w * 0.098f + dx, h * 0.625f + dy)
                close()
            }

            fun buildPlank3(dx: Float = 0f, dy: Float = 0f): Path = Path().apply {
                moveTo(w * 0.102f + dx, h * 0.660f + dy)
                quadraticTo(w * 0.47f + dx, h * 0.600f + dy, w * 0.865f + dx, h * 0.675f + dy)
                lineTo(w * 0.835f + dx, h * 0.875f + dy)
                quadraticTo(w * 0.48f + dx, h * 0.840f + dy, w * 0.155f + dx, h * 0.885f + dy)
                close()
            }

            val shadowColor = Color(0xFF0A161A).copy(alpha = 0.48f)
            val outlineColor = Color(0xFF2B2F3A)
            val topCapColor = Color(0xFF4B4F5C)
            val plankBrushTop = Brush.verticalGradient(
                colors = listOf(Color(0xFF7B808E), Color(0xFF626673)),
                startY = h * 0.08f,
                endY = h * 0.38f,
            )
            val plankBrushMid = Brush.verticalGradient(
                colors = listOf(Color(0xFF767B89), Color(0xFF5D616E)),
                startY = h * 0.35f,
                endY = h * 0.66f,
            )
            val plankBrushBot = Brush.verticalGradient(
                colors = listOf(Color(0xFF717684), Color(0xFF565A66)),
                startY = h * 0.62f,
                endY = h * 0.90f,
            )
            val bevelHighlight = Color(0xFFB7BECC).copy(alpha = 0.42f)
            val bevelShade = Color(0xFF3A3E4A).copy(alpha = 0.55f)
            val crackColor = Color(0xFF3D414D).copy(alpha = 0.60f)

            // 1) Offset soft drop shadows
            drawPath(buildTopCap(shadowDx, shadowDy), shadowColor)
            drawPath(buildBottomCap(shadowDx, shadowDy), shadowColor)
            drawPath(buildPlank1(shadowDx, shadowDy), shadowColor)
            drawPath(buildPlank2(shadowDx, shadowDy), shadowColor)
            drawPath(buildPlank3(shadowDx, shadowDy), shadowColor)

            // 2) Vertical post caps
            val topCap = buildTopCap()
            drawPath(topCap, topCapColor)
            drawPath(topCap, outlineColor, style = Stroke(width = 3f, join = StrokeJoin.Round))
            val botCap = buildBottomCap()
            drawPath(botCap, Color(0xFF454954))
            drawPath(botCap, outlineColor, style = Stroke(width = 3f, join = StrokeJoin.Round))

            // 3) Plank fills
            val p1 = buildPlank1()
            val p2 = buildPlank2()
            val p3 = buildPlank3()
            drawPath(p1, plankBrushTop)
            drawPath(p2, plankBrushMid)
            drawPath(p3, plankBrushBot)

            // 4) Subtle recessed inner panel border lines + highlights on each plank
            val innerStroke = Stroke(width = 2.6f, cap = StrokeCap.Round, join = StrokeJoin.Round)
            drawPath(
                Path().apply {
                    moveTo(w * 0.130f, h * 0.185f)
                    quadraticTo(w * 0.48f, h * 0.110f, w * 0.870f, h * 0.165f)
                },
                bevelHighlight,
                style = innerStroke,
            )
            drawPath(
                Path().apply {
                    moveTo(w * 0.125f, h * 0.435f)
                    quadraticTo(w * 0.48f, h * 0.375f, w * 0.895f, h * 0.448f)
                },
                bevelHighlight,
                style = innerStroke,
            )
            drawPath(
                Path().apply {
                    moveTo(w * 0.155f, h * 0.695f)
                    quadraticTo(w * 0.47f, h * 0.642f, w * 0.815f, h * 0.705f)
                },
                bevelHighlight,
                style = innerStroke,
            )

            // Subtle dark bottom inner rim on each plank for carved depth
            drawPath(
                Path().apply {
                    moveTo(w * 0.125f, h * 0.320f)
                    quadraticTo(w * 0.47f, h * 0.258f, w * 0.862f, h * 0.312f)
                },
                bevelShade,
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
            )
            drawPath(
                Path().apply {
                    moveTo(w * 0.132f, h * 0.585f)
                    quadraticTo(w * 0.48f, h * 0.530f, w * 0.865f, h * 0.598f)
                },
                bevelShade,
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
            )
            drawPath(
                Path().apply {
                    moveTo(w * 0.185f, h * 0.842f)
                    quadraticTo(w * 0.48f, h * 0.806f, w * 0.800f, h * 0.838f)
                },
                bevelShade,
                style = Stroke(width = 2.4f, cap = StrokeCap.Round),
            )

            // Tiny weathered stone chips/cracks matching the reference style
            drawLine(crackColor, Offset(w * 0.21f, h * 0.16f), Offset(w * 0.225f, h * 0.21f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawLine(crackColor, Offset(w * 0.79f, h * 0.66f), Offset(w * 0.775f, h * 0.715f), strokeWidth = 2.2f, cap = StrokeCap.Round)
            drawCircle(crackColor.copy(alpha = 0.28f), radius = w * 0.012f, center = Offset(w * 0.16f, h * 0.52f))
            drawCircle(crackColor.copy(alpha = 0.24f), radius = w * 0.014f, center = Offset(w * 0.84f, h * 0.24f))

            // 5) Crisp comic outlines around all three planks
            val outerStroke = Stroke(width = 3.2f, join = StrokeJoin.Round)
            drawPath(p1, outlineColor, style = outerStroke)
            drawPath(p2, outlineColor, style = outerStroke)
            drawPath(p3, outlineColor, style = outerStroke)
        }
        content()
    }
}

/**
 * Shared row of external community link icon buttons (X, OpenSea, Website)
 * used on both the sign-in screen and the main play screen.
 */
@Composable
fun MoonbatsSocialLinksRow(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val openExternalUrl: (String) -> Unit = { url ->
        runCatching {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            context.startActivity(intent)
        }
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { openExternalUrl("https://x.com/Moon_Bats") }
                .semantics { contentDescription = "Open Moonbats on X" }
                .testTag("social_x_button"),
            contentAlignment = Alignment.Center,
        ) {
            XSocialIcon(modifier = Modifier.size(44.dp))
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { openExternalUrl("https://opensea.io/moonbat-king/created") }
                .semantics { contentDescription = "Open Moonbats on OpenSea" }
                .testTag("social_opensea_button"),
            contentAlignment = Alignment.Center,
        ) {
            OpenSeaSocialIcon(modifier = Modifier.size(44.dp))
        }
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .clickable { openExternalUrl("https://share.google/43DTt54VndwDxBDw6") }
                .semantics { contentDescription = "Open Moonbats website" }
                .testTag("social_website_button"),
            contentAlignment = Alignment.Center,
        ) {
            WebsiteSocialIcon(modifier = Modifier.size(44.dp))
        }
    }
}

/**
 * Misty dark slate-teal cave backdrop matching the original MOON BATS home screen.
 * Uses drawWithCache so heavy gradients and stalactite paths are built once per layout size,
 * preventing SurfaceSyncGroup stalls during initial window sync.
 */
@Composable
fun MistyCaveBackground(modifier: Modifier = Modifier) {
    var animateBats by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(800L)
        animateBats = true
    }
    val drift = if (animateBats) {
        val infinite = rememberInfiniteTransition(label = "misty_cave")
        val value by infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(tween(18000, easing = LinearEasing), RepeatMode.Restart),
            label = "drift",
        )
        value
    } else 0f
    val miniBatPath = remember { Path() }

    Box(modifier = modifier.fillMaxSize()) {
        // Cached static cavern gradients & rock silhouettes (built once per size change)
        Spacer(
            modifier = Modifier
                .fillMaxSize()
                .drawWithCache {
                    val w = size.width
                    val h = size.height
                    val bgBrush = Brush.verticalGradient(
                        colors = listOf(CaveTealTop, CaveTealMid, Color(0xFF23393F), CaveTealBot),
                        startY = 0f,
                        endY = h,
                    )
                    val mistBrush = Brush.radialGradient(
                        colors = listOf(Color(0xFF476970).copy(alpha = 0.45f), Color.Transparent),
                        center = Offset(w * 0.5f, h * 0.40f),
                        radius = w * 0.85f,
                    )
                    val backStal = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.25f)
                        lineTo(w * 0.88f, h * 0.16f)
                        lineTo(w * 0.80f, h * 0.28f)
                        lineTo(w * 0.72f, h * 0.12f)
                        lineTo(w * 0.62f, h * 0.08f)
                        lineTo(w * 0.38f, h * 0.09f)
                        lineTo(w * 0.26f, h * 0.16f)
                        lineTo(w * 0.18f, h * 0.32f)
                        lineTo(w * 0.10f, h * 0.18f)
                        lineTo(0f, h * 0.30f)
                        close()
                    }
                    val nearStal = Path().apply {
                        moveTo(0f, 0f)
                        lineTo(w, 0f)
                        lineTo(w, h * 0.12f)
                        lineTo(w * 0.90f, h * 0.06f)
                        lineTo(w * 0.84f, h * 0.15f)
                        lineTo(w * 0.74f, h * 0.04f)
                        lineTo(w * 0.26f, h * 0.04f)
                        lineTo(w * 0.14f, h * 0.17f)
                        lineTo(w * 0.06f, h * 0.08f)
                        lineTo(0f, h * 0.16f)
                        close()
                    }
                    val floor = Path().apply {
                        moveTo(0f, h)
                        lineTo(0f, h * 0.86f)
                        quadraticTo(w * 0.22f, h * 0.78f, w * 0.45f, h * 0.88f)
                        quadraticTo(w * 0.74f, h * 0.76f, w, h * 0.87f)
                        lineTo(w, h)
                        close()
                    }
                    onDrawBehind {
                        drawRect(brush = bgBrush, size = size)
                        drawCircle(brush = mistBrush, radius = w * 0.85f, center = Offset(w * 0.5f, h * 0.40f))
                        drawPath(backStal, Color(0xFF1A2E33).copy(alpha = 0.68f))
                        drawPath(nearStal, Color(0xFF112024).copy(alpha = 0.85f))
                        drawPath(floor, Color(0xFF0E1B1E).copy(alpha = 0.55f))
                    }
                },
        )

        // Ultra-lightweight drifting distant silhouette bats layer
        if (animateBats) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                drawMiniSilhouetteBat(
                    path = miniBatPath,
                    cx = ((w * 0.82f - drift * w * 1.1f) + w * 2f) % (w + 80f) - 40f,
                    cy = h * 0.62f + sin(drift * 6.283f * 3f) * 14f,
                    s = 0.85f,
                    flap = sin(drift * 6.283f * 14f),
                )
                drawMiniSilhouetteBat(
                    path = miniBatPath,
                    cx = ((w * 0.18f + drift * w * 0.9f) + w * 2f) % (w + 80f) - 40f,
                    cy = h * 0.36f + sin(drift * 6.283f * 2f + 1.4f) * 10f,
                    s = 0.62f,
                    flap = sin(drift * 6.283f * 18f + 1f),
                )
                drawMiniSilhouetteBat(
                    path = miniBatPath,
                    cx = w * 0.78f + sin(drift * 6.283f) * 18f,
                    cy = h * 0.68f + sin(drift * 6.283f * 2f) * 8f,
                    s = 0.52f,
                    flap = sin(drift * 6.283f * 16f + 2f),
                )
            }
        }
    }
}

private fun DrawScope.drawMiniSilhouetteBat(path: Path, cx: Float, cy: Float, s: Float, flap: Float) {
    val wY = flap * 8f * s
    path.reset()
    path.moveTo(cx, cy - 3f * s)
    path.quadraticTo(cx - 10f * s, cy - 12f * s + wY, cx - 22f * s, cy - 4f * s + wY)
    path.quadraticTo(cx - 12f * s, cy + 4f * s, cx - 4f * s, cy + 6f * s)
    path.lineTo(cx, cy + 9f * s)
    path.lineTo(cx + 4f * s, cy + 6f * s)
    path.quadraticTo(cx + 12f * s, cy + 4f * s, cx + 22f * s, cy - 4f * s + wY)
    path.quadraticTo(cx + 10f * s, cy - 12f * s + wY, cx, cy - 3f * s)
    path.close()
    drawPath(path, Color(0xFF0A1416).copy(alpha = 0.85f))
}

/**
 * Official pirate Moonbat hanging upside-down at the top of the home screen,
 * holding the torn pink note reading "WILL DO ANYTHING 4 BLOOD!".
 * Gentle sway is deferred past startup and applied via graphicsLayer for zero redraw cost.
 */
@Composable
fun HangingTitleBatCanvas(modifier: Modifier = Modifier) {
    var startSway by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(800L)
        startSway = true
    }
    val sway = if (startSway) {
        val infinite = rememberInfiniteTransition(label = "hanging_bat")
        val value by infinite.animateFloat(
            initialValue = -2.2f,
            targetValue = 2.2f,
            animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "sway",
        )
        value
    } else 0f

    Image(
        painter = painterResource(id = R.drawable.img_hanging_bat),
        contentDescription = "Hanging pirate Moonbat holding a note saying Will do anything 4 blood",
        contentScale = ContentScale.Fit,
        alignment = Alignment.TopCenter,
        modifier = modifier.graphicsLayer {
            rotationZ = sway
            transformOrigin = TransformOrigin(0.5f, 0f)
        },
    )
}

/**
 * Dramatic stormy steel-blue & ember-lit animated Dragon banner for the Blood Arena screen,
 * using the exact same flying dragon sprite frames as in gameplay.
 */
@Composable
fun StormDragonBanner(modifier: Modifier = Modifier) {
    var frameIdx by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(95L)
            frameIdx = (frameIdx + 1) % DRAGON_GIF_RES_IDS.size
        }
    }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(StormSkyTop, StormSkyMid, StormSkyBot),
                ),
                size = size,
            )
            // Fiery orange dragon backlight glow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFF8C3A).copy(alpha = 0.78f),
                        DragonEmber.copy(alpha = 0.42f),
                        Color.Transparent,
                    ),
                    center = Offset(w * 0.68f, h * 0.46f),
                    radius = w * 0.40f,
                ),
                radius = w * 0.40f,
                center = Offset(w * 0.68f, h * 0.46f),
            )
        }

        Image(
            painter = painterResource(id = DRAGON_GIF_RES_IDS[frameIdx]),
            contentDescription = "Storm Dragon",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .fillMaxSize()
                .align(Alignment.CenterEnd)
                .graphicsLayer {
                    scaleX = 1.28f
                    scaleY = 1.28f
                    translationX = size.width * 0.16f
                    translationY = -size.height * 0.04f
                },
        )
    }
}
