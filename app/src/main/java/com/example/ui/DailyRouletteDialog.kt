package com.example.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.BoostType
import com.example.data.DailyChallengeSystem
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BarlowCondensedFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernSlate
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.ShieldEmerald
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletDark
import com.example.ui.theme.VoidMidnight
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

enum class RouletteIconType {
    COIN,
    BLOOD,
    HEART,
    SHIELD,
    MAGNET,
    BOOM,
}

data class RouletteReward(
    val id: String,
    val label: String,
    val subLabel: String,
    val sliceColor: Color,
    val sliceAccent: Color,
    val iconType: RouletteIconType,
    val coinsBonus: Long = 0L,
    val bloodBonus: Long = 0L,
    val boostBonus: BoostType? = null,
    val extraBoostBonuses: List<BoostType> = emptyList(),
    val isBoomSurprise: Boolean = false,
)

object DailyRouletteCatalog {
    // Sleek Play-page slate-teal & nocturnal neon wheel palette with crisp contrast for high readability
    private val SlateTeal = Color(0xFF1A3A40)
    private val SlateTealDeep = Color(0xFF102529)
    private val MintTeal = Color(0xFF285961)
    private val MintTealDeep = Color(0xFF17363C)
    private val CrimsonSlice = Color(0xFF8C2032)
    private val CrimsonDeep = Color(0xFF56111D)
    private val PlumSlice = Color(0xFF5C2D7A)
    private val PlumDeep = Color(0xFF39184E)
    private val RoseSlice = Color(0xFF9C2957)
    private val RoseDeep = Color(0xFF5F1432)
    private val CyanSlice = Color(0xFF145E7D)
    private val CyanDeep = Color(0xFF0B374A)
    private val GoldSlice = Color(0xFF9E7614)
    private val GoldDeep = Color(0xFF5F4509)
    private val EmberSlice = Color(0xFF7D2E18)
    private val EmberDeep = Color(0xFF421509)

    val slices: List<RouletteReward> = listOf(
        RouletteReward("coin_1", "+1", "COIN", SlateTeal, SlateTealDeep, RouletteIconType.COIN, coinsBonus = 1L),
        RouletteReward("heart_1", "+1", "HEART", RoseSlice, RoseDeep, RouletteIconType.HEART, boostBonus = BoostType.HEART),
        RouletteReward("coin_10", "+10", "COINS", MintTeal, MintTealDeep, RouletteIconType.COIN, coinsBonus = 10L),
        RouletteReward("magnet_1", "+1", "MAGNET", PlumSlice, PlumDeep, RouletteIconType.MAGNET, boostBonus = BoostType.MAGNET),
        RouletteReward("coin_5", "+5", "COINS", SlateTeal, SlateTealDeep, RouletteIconType.COIN, coinsBonus = 5L),
        RouletteReward("blood_1", "+1", "BLOOD", CrimsonSlice, CrimsonDeep, RouletteIconType.BLOOD, bloodBonus = 1L),
        RouletteReward("coin_50", "+50", "COINS", GoldSlice, GoldDeep, RouletteIconType.COIN, coinsBonus = 50L),
        RouletteReward("blood_5", "+5", "BLOOD", CrimsonSlice, CrimsonDeep, RouletteIconType.BLOOD, bloodBonus = 5L),
        RouletteReward(
            id = "boom",
            label = "",
            subLabel = "SURPRISE",
            sliceColor = EmberSlice,
            sliceAccent = EmberDeep,
            iconType = RouletteIconType.BOOM,
            coinsBonus = 50L,
            bloodBonus = 10L,
            extraBoostBonuses = listOf(BoostType.HEART, BoostType.SHIELD, BoostType.MAGNET),
            isBoomSurprise = true,
        ),
        RouletteReward("coin_100", "+100", "COINS", GoldSlice, GoldDeep, RouletteIconType.COIN, coinsBonus = 100L),
        RouletteReward("shield_1", "+1", "SHIELD", CyanSlice, CyanDeep, RouletteIconType.SHIELD, boostBonus = BoostType.SHIELD),
        RouletteReward("blood_10b", "+10", "BLOOD", CrimsonSlice, CrimsonDeep, RouletteIconType.BLOOD, bloodBonus = 10L),
    )

    /**
     * Weighted probabilities requested by the player:
     * - +1 coin, +1 blood, Magnet, Shield, Extra Heart (5 slices): 70% total (14.0 each)
     * - +5 coins, +5 blood, +10 coins, +10 blood (4 slices): 10% total (2.5 each)
     * - +50 coins: 7% (7.0)
     * - +100 coins: 3% (3.0)
     * - Surprise: 0.1% (0.1)
     */
    fun weightFor(reward: RouletteReward): Double = when (reward.id) {
        "coin_1", "blood_1", "magnet_1", "shield_1", "heart_1" -> 14.0
        "coin_5", "blood_5", "coin_10", "blood_10b" -> 2.5
        "coin_50" -> 7.0
        "coin_100" -> 3.0
        "boom" -> 0.1
        else -> 1.0
    }

    fun pickWeightedIndex(): Int {
        val total = slices.sumOf { weightFor(it) }
        var roll = Random.nextDouble() * total
        slices.forEachIndexed { idx, reward ->
            roll -= weightFor(reward)
            if (roll <= 0.0) return idx
        }
        return 0
    }
}

@Composable
fun DailyRouletteDialog(
    alreadyClaimedToday: Boolean,
    onClaimReward: (RouletteReward) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = appStrings()
    val resources = LocalContext.current.resources
    val coinBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_coin_points) }
    val bloodBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_blood_orb) }
    val heartBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_heart_plus) }
    val shieldBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_shield_plus) }
    val magnetBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_magnet_plus) }
    val chestBmp = remember(resources) { ImageBitmap.imageResource(resources, R.drawable.ic_roulette_chest) }

    val scope = rememberCoroutineScope()
    val rotationAnim = remember { Animatable(0f) }
    var isSpinning by remember { mutableStateOf(false) }
    var wonReward by remember { mutableStateOf<RouletteReward?>(null) }

    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            nowMillis = System.currentTimeMillis()
        }
    }
    val dailyTimerText = remember(nowMillis) {
        DailyChallengeSystem.formatCountdownToMidnight(nowMillis)
    }

    val slices = DailyRouletteCatalog.slices
    val sliceAngle = 360f / slices.size
    val canSpin = !alreadyClaimedToday && !isSpinning && wonReward == null

    // Unified CavernIndigo & CavernSlate palette matching Pause, Game Over, Vault & Ranks
    val playCardBg = CavernIndigo
    val playSurfaceBg = CavernSlate

    Dialog(
        onDismissRequest = { if (!isSpinning) onDismiss() },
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
                color = playCardBg.copy(alpha = 0.94f),
                shadowElevation = 18.dp,
                modifier = Modifier
                    .widthIn(max = 392.dp)
                    .fillMaxWidth()
                    .border(1.4.dp, StormViolet.copy(alpha = 0.45f), RoundedCornerShape(28.dp)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    // Header row matching Play page typography & Ranks close button
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 40.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(
                                text = strings.dailyRoulette,
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Normal,
                                fontSize = 32.sp,
                                letterSpacing = 1.5.sp,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = if (alreadyClaimedToday && wonReward == null) strings.comeBackTomorrow else strings.onePerDay,
                                style = MaterialTheme.typography.labelSmall,
                                color = MoonSilver.copy(alpha = 0.72f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(VoidMidnight.copy(alpha = 0.45f))
                                    .border(0.8.dp, Color.White.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("roulette_daily_timer"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = "Daily reset timer",
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp),
                                )
                                Text(
                                    text = dailyTimerText,
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = Color.White,
                                )
                            }
                        }
                        IconButton(
                            onClick = { if (!isSpinning) onDismiss() },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .testTag("roulette_close_button"),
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

                    // Enlarged, high-contrast 12-slice Roulette Wheel styled like the Play page
                    Box(
                        modifier = Modifier.size(322.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val radius = size.minDimension / 2f - 14f
                            val center = Offset(size.width / 2f, size.height / 2f)

                            // Soft outer atmospheric cyan glow matching Play page theme
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        StormViolet.copy(alpha = 0.24f),
                                        Color.Transparent,
                                    ),
                                    center = center,
                                    radius = radius + 22f,
                                ),
                                radius = radius + 22f,
                                center = center,
                            )

                            // Sleek beveled slate-teal outer ring with mint-cyan highlight
                            drawCircle(
                                brush = Brush.linearGradient(
                                    colors = listOf(
                                        StormViolet.copy(alpha = 0.90f),
                                        playSurfaceBg,
                                        StormVioletDark,
                                        StormViolet.copy(alpha = 0.85f),
                                    ),
                                ),
                                radius = radius + 11f,
                                center = center,
                            )
                            drawCircle(
                                color = VoidMidnight,
                                radius = radius + 2f,
                                center = center,
                            )

                            // Rotating slices
                            rotate(degrees = rotationAnim.value, pivot = center) {
                                slices.forEachIndexed { idx, reward ->
                                    val startDeg = -90f - sliceAngle / 2f + idx * sliceAngle
                                    drawArc(
                                        brush = Brush.radialGradient(
                                            colors = listOf(reward.sliceColor, reward.sliceAccent),
                                            center = center,
                                            radius = radius,
                                        ),
                                        startAngle = startDeg,
                                        sweepAngle = sliceAngle,
                                        useCenter = true,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2f, radius * 2f),
                                    )
                                    // Crisp divider lines for maximum readability
                                    drawArc(
                                        color = StormViolet.copy(alpha = 0.48f),
                                        startAngle = startDeg,
                                        sweepAngle = sliceAngle,
                                        useCenter = true,
                                        topLeft = Offset(center.x - radius, center.y - radius),
                                        size = Size(radius * 2f, radius * 2f),
                                        style = Stroke(width = 2.6f),
                                    )

                                    val midDeg = startDeg + sliceAngle / 2f
                                    val rad = midDeg * (PI / 180.0)
                                    // Layout: crisp value text INNER, vivid icon MIDDLE, category title ABOVE (OUTER)
                                    val textDist = radius * 0.45f
                                    val tx = center.x + (cos(rad) * textDist).toFloat()
                                    val ty = center.y + (sin(rad) * textDist).toFloat()
                                    val iconDist = radius * 0.67f
                                    val ix = center.x + (cos(rad) * iconDist).toFloat()
                                    val iy = center.y + (sin(rad) * iconDist).toFloat()
                                    val catDist = radius * 0.87f
                                    val cx = center.x + (cos(rad) * catDist).toFloat()
                                    val cy = center.y + (sin(rad) * catDist).toFloat()

                                    val categoryText = when (reward.iconType) {
                                        RouletteIconType.COIN -> "COINS"
                                        RouletteIconType.SHIELD -> "SHIELD"
                                        RouletteIconType.HEART -> "EXTRA HEART"
                                        RouletteIconType.MAGNET -> "MAGNET"
                                        RouletteIconType.BLOOD -> "BLOOD"
                                        RouletteIconType.BOOM -> "SURPRISE"
                                    }

                                    // Category label positioned cleanly above each icon
                                    rotate(degrees = midDeg + 90f, pivot = Offset(cx, cy)) {
                                        val catPaint = android.graphics.Paint().apply {
                                            isAntiAlias = true
                                            textAlign = android.graphics.Paint.Align.CENTER
                                            color = Color.White.toArgb()
                                            textSize = if (reward.iconType == RouletteIconType.HEART || reward.iconType == RouletteIconType.BOOM) {
                                                radius * 0.043f
                                            } else {
                                                radius * 0.052f
                                            }
                                            typeface = android.graphics.Typeface.create(
                                                android.graphics.Typeface.DEFAULT,
                                                android.graphics.Typeface.BOLD,
                                            )
                                            setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.BLACK)
                                        }
                                        drawContext.canvas.nativeCanvas.drawText(
                                            categoryText,
                                            cx,
                                            cy + catPaint.textSize * 0.34f,
                                            catPaint,
                                        )
                                    }

                                    // Vivid reward icon below category label
                                    rotate(degrees = midDeg + 90f, pivot = Offset(ix, iy)) {
                                        val bmp = when (reward.iconType) {
                                            RouletteIconType.COIN -> coinBmp
                                            RouletteIconType.BLOOD -> bloodBmp
                                            RouletteIconType.HEART -> heartBmp
                                            RouletteIconType.SHIELD -> shieldBmp
                                            RouletteIconType.MAGNET -> magnetBmp
                                            RouletteIconType.BOOM -> chestBmp
                                        }
                                        val sz = (radius * 0.175f).toInt().coerceAtLeast(38)
                                        drawImage(
                                            image = bmp,
                                            dstOffset = IntOffset((ix - sz / 2f).toInt(), (iy - sz / 2f).toInt()),
                                            dstSize = IntSize(sz, sz),
                                        )
                                    }

                                    // Crisp readable value label on inner ring (omitted for SURPRISE slice)
                                    if (reward.label.isNotEmpty()) {
                                        rotate(degrees = midDeg + 90f, pivot = Offset(tx, ty)) {
                                            val paint = android.graphics.Paint().apply {
                                                isAntiAlias = true
                                                textAlign = android.graphics.Paint.Align.CENTER
                                                color = Color.White.toArgb()
                                                textSize = radius * 0.088f
                                                typeface = android.graphics.Typeface.create(
                                                    android.graphics.Typeface.DEFAULT,
                                                    android.graphics.Typeface.BOLD,
                                                )
                                                setShadowLayer(4f, 0f, 1.5f, android.graphics.Color.BLACK)
                                            }
                                            drawContext.canvas.nativeCanvas.drawText(reward.label, tx, ty + paint.textSize * 0.34f, paint)
                                        }
                                    }
                                }

                                // Glowing mint-silver rivets along the wheel bezel
                                for (i in slices.indices) {
                                    val ang = (-90f + i * sliceAngle) * (PI / 180.0)
                                    val rx = center.x + (cos(ang) * (radius + 6.5f)).toFloat()
                                    val ry = center.y + (sin(ang) * (radius + 6.5f)).toFloat()
                                    drawCircle(
                                        color = if (i % 2 == 0) Color.White else StormViolet,
                                        radius = 4.4f,
                                        center = Offset(rx, ry),
                                    )
                                    drawCircle(VoidMidnight, 4.4f, Offset(rx, ry), style = Stroke(width = 1.2f))
                                }
                            }

                            // Crisp inner ring border
                            drawCircle(
                                color = StormViolet.copy(alpha = 0.65f),
                                radius = radius,
                                center = center,
                                style = Stroke(width = 3f),
                            )

                            // Top mint-cyan pointer arrow pointing straight at the winning reward
                            val tipY = center.y - radius + 24f
                            val topY = center.y - radius - 16f
                            val pointer = Path().apply {
                                moveTo(center.x, tipY)
                                lineTo(center.x - 18f, topY)
                                lineTo(center.x + 18f, topY)
                                close()
                            }
                            drawPath(pointer, StormViolet)
                            drawPath(
                                pointer,
                                VoidMidnight,
                                style = Stroke(width = 3.2f, join = StrokeJoin.Round, cap = StrokeCap.Round),
                            )
                            drawCircle(Color.White, 5.5f, Offset(center.x, topY + 7f))
                        }

                        // Enlarged, crystal-clear MOON BATS center medallion logo
                        Box(
                            modifier = Modifier
                                .size(98.dp)
                                .clip(CircleShape)
                                .background(VoidMidnight)
                                .border(3.5.dp, StormViolet, CircleShape)
                                .padding(4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_launcher_logo),
                                contentDescription = "Moon Bats logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(CircleShape),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Won Reward banner styled like Play page scoreboard
                    val win = wonReward
                    val showSurpriseBox = win?.isBoomSurprise == true
                    if (showSurpriseBox) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = Color(0xFF1F1606).copy(alpha = 0.94f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.6.dp, RelicGold, RoundedCornerShape(16.dp))
                                .testTag("roulette_surprise_banner"),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                                        ) {
                                            Text(
                                                text = strings.congratulations,
                                                fontFamily = ArcadeDisplayFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 19.sp,
                                                letterSpacing = 1.4.sp,
                                                color = RelicGold,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                        Text(
                                            text = strings.surpriseDmInstructions,
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.sp,
                                            letterSpacing = 0.2.sp,
                                            color = Color.White,
                                            textAlign = TextAlign.Center,
                                            maxLines = 2,
                                        )
                                    }
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_surprise_chest),
                                        contentDescription = "Surprise treasure chest",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(74.dp),
                                    )
                                }
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(VoidMidnight.copy(alpha = 0.45f))
                                        .border(0.8.dp, RelicGold.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "BONUS:",
                                        fontFamily = BarlowCondensedFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.8.sp,
                                        color = RelicGold,
                                        maxLines = 1,
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        BatCoinIcon(modifier = Modifier.size(13.dp))
                                        Text(
                                            text = "+${win.coinsBonus}",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = RelicGold,
                                            maxLines = 1,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        BloodDropIcon(modifier = Modifier.size(13.dp))
                                        Text(
                                            text = "+${win.bloodBonus}",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = BloodBright,
                                            maxLines = 1,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_heart_plus),
                                            contentDescription = "Extra Heart bonus",
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "+1",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFFF5E8E),
                                            maxLines = 1,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_shield_plus),
                                            contentDescription = "Shield bonus",
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "+1",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFF00D4FF),
                                            maxLines = 1,
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_magnet_plus),
                                            contentDescription = "Magnet bonus",
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = "+1",
                                            fontFamily = BarlowCondensedFontFamily,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 12.sp,
                                            color = Color(0xFFBA55FF),
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    } else if (win != null) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = playSurfaceBg.copy(alpha = 0.85f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.2.dp, StormViolet.copy(alpha = 0.72f), RoundedCornerShape(16.dp)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = StormViolet,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "${strings.youWon}: ${win.label} ${win.subLabel}",
                                    fontFamily = BarlowCondensedFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 19.sp,
                                    color = MoonSilver,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Beveled icy mint-cyan SPIN button matching Play page PLAY button
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (canSpin || win != null) StormVioletDark else Color(0xFF1A282D))
                            .clickable(enabled = canSpin || win != null) {
                                if (win != null) {
                                    onDismiss()
                                } else if (canSpin) {
                                    isSpinning = true
                                    val chosenIdx = DailyRouletteCatalog.pickWeightedIndex()
                                    val targetSliceDeg = -(chosenIdx * sliceAngle)
                                    val totalTurns = 5f * 360f
                                    val jitter = (Random.nextFloat() - 0.5f) * (sliceAngle * 0.44f)
                                    val finalAngle = totalTurns + targetSliceDeg + jitter
                                    scope.launch {
                                        rotationAnim.snapTo(0f)
                                        rotationAnim.animateTo(
                                            targetValue = finalAngle,
                                            animationSpec = tween(
                                                durationMillis = 3600,
                                                easing = FastOutSlowInEasing,
                                            ),
                                        )
                                        val reward = slices[chosenIdx]
                                        wonReward = reward
                                        isSpinning = false
                                        onClaimReward(reward)
                                    }
                                }
                            }
                            .testTag("roulette_spin_button"),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(51.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    when {
                                        canSpin -> StormViolet
                                        win != null -> ShieldEmerald
                                        else -> playSurfaceBg.copy(alpha = 0.65f)
                                    },
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = when {
                                    isSpinning -> strings.spinning
                                    win != null -> strings.close
                                    alreadyClaimedToday -> strings.claimedToday
                                    else -> strings.spinWheel
                                },
                                fontFamily = ArcadeDisplayFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontStyle = FontStyle.Italic,
                                fontSize = 24.sp,
                                letterSpacing = 2.sp,
                                color = if (canSpin || win != null) VoidMidnight else MoonMuted,
                            )
                        }
                    }
                }
            }
        }
    }
}
