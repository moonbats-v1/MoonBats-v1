package com.example.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AchievementCategory
import com.example.data.AchievementDef
import com.example.data.AchievementsCatalog
import com.example.data.BadgeTier
import com.example.data.BoostType
import com.example.data.UserProfile
import com.example.ui.theme.ArcadeDisplayFontFamily
import com.example.ui.theme.BloodBright
import com.example.ui.theme.BloodCrimson
import com.example.ui.theme.CavernElevated
import com.example.ui.theme.CavernIndigo
import com.example.ui.theme.CavernOutline
import com.example.ui.theme.MoonMuted
import com.example.ui.theme.MoonSilver
import com.example.ui.theme.RelicGold
import com.example.ui.theme.StormViolet
import com.example.ui.theme.StormVioletLight
import com.example.ui.theme.VoidMidnight

private enum class TrophyFilter(val label: String) {
    ALL("All"),
    UNLOCKED("Unlocked"),
    LOCKED("Locked"),
}

@Composable
fun TrophiesScreen(
    profile: UserProfile,
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var filter by remember { mutableStateOf(TrophyFilter.ALL) }
    val unlockedIds = remember(profile.unlockedAchievementIds) {
        profile.unlockedAchievementIds.toSet()
    }
    val all = AchievementsCatalog.all
    val filtered = remember(filter, unlockedIds) {
        when (filter) {
            TrophyFilter.ALL -> all
            TrophyFilter.UNLOCKED -> all.filter { it.id in unlockedIds }
            TrophyFilter.LOCKED -> all.filter { it.id !in unlockedIds }
        }
    }
    val progress = if (all.isNotEmpty()) unlockedIds.size.toFloat() / all.size else 0f

    Box(modifier = modifier.fillMaxSize().background(VoidMidnight)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            // Trophy Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(146.dp),
            ) {
                MistyCaveBackground(modifier = Modifier.fillMaxSize())
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(VoidMidnight.copy(alpha = 0.25f), VoidMidnight.copy(alpha = 0.94f)),
                            ),
                        ),
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Text(
                            text = appStrings().trophiesTitle,
                            fontFamily = ArcadeDisplayFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            letterSpacing = 1.5.sp,
                            color = MoonSilver,
                        )
                        Text(
                            "${unlockedIds.size} / ${all.size}",
                            style = MaterialTheme.typography.titleLarge,
                            color = StormViolet,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = StormViolet,
                        trackColor = CavernElevated,
                    )
                }
            }

            // Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                TrophyFilter.entries.forEach { item ->
                    FilterChip(
                        selected = filter == item,
                        onClick = { filter = item },
                        label = { Text(item.label, style = MaterialTheme.typography.labelLarge) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = StormViolet,
                            selectedLabelColor = VoidMidnight,
                            containerColor = CavernIndigo,
                            labelColor = MoonMuted,
                        ),
                        modifier = Modifier.testTag("trophy_filter_${item.name.lowercase()}"),
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (filtered.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = CavernIndigo,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = "No trophies match this filter yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MoonMuted,
                                modifier = Modifier.padding(18.dp),
                            )
                        }
                    }
                } else {
                    items(filtered, key = { it.id }) { ach ->
                        AchievementCard(ach = ach, unlocked = ach.id in unlockedIds)
                    }
                }
                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }

        IconButton(
            onClick = onClose,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 10.dp, end = 10.dp)
                .testTag("trophies_close_button"),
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
                    contentDescription = appStrings().close,
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

private fun tierAccentColor(tier: BadgeTier): Color = when (tier) {
    BadgeTier.BRONZE -> Color(0xFFCD7F32)
    BadgeTier.SILVER -> Color(0xFFC8D3E0)
    BadgeTier.GOLD -> Color(0xFFFFCA28)
    BadgeTier.CRYSTAL -> Color(0xFF7BF2FF)
}

@Composable
private fun AchievementCard(ach: AchievementDef, unlocked: Boolean) {
    val tierColor = if (unlocked) tierAccentColor(ach.tier) else CavernOutline.copy(alpha = 0.55f)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (unlocked) CavernElevated else CavernIndigo,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                tierColor.copy(alpha = if (unlocked) 0.70f else 0.45f),
                RoundedCornerShape(18.dp),
            ),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TrophyBadgeLogo(
                achievementId = ach.id,
                category = ach.category,
                tier = ach.tier,
                unlocked = unlocked,
                showLockOverlay = true,
                modifier = Modifier.size(54.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        ach.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (unlocked) MoonSilver else MoonMuted,
                    )
                    Text(
                        text = ach.tier.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (unlocked) tierAccentColor(ach.tier) else MoonMuted.copy(alpha = 0.6f),
                    )
                }
                Text(
                    text = "${ach.category.label} • ${ach.description}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MoonMuted,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            val rewardBoost = ach.rewardBoost
            val (iconRes, labelText, pillBg, textColor) = when {
                rewardBoost != null -> {
                    val res = when (rewardBoost) {
                        BoostType.HEART -> R.drawable.ic_heart_plus
                        BoostType.SHIELD -> R.drawable.ic_shield_plus
                        BoostType.MAGNET -> R.drawable.ic_magnet_plus
                        BoostType.DOUBLE_X2 -> R.drawable.ic_double_x2
                    }
                    val tintBg = when (rewardBoost) {
                        BoostType.HEART -> Color(0xFF4A1329)
                        BoostType.SHIELD -> Color(0xFF0E3546)
                        BoostType.MAGNET -> Color(0xFF2D164A)
                        BoostType.DOUBLE_X2 -> Color(0xFF143A22)
                    }
                    RewardChipStyle(res, "+1", if (unlocked) tintBg else VoidMidnight, if (unlocked) RelicGold else MoonSilver)
                }
                ach.rewardCoins > 0 -> RewardChipStyle(
                    R.drawable.ic_coin_points,
                    "+${ach.rewardCoins.coerceIn(10, 100)}",
                    if (unlocked) Color(0xFF40310E) else VoidMidnight,
                    RelicGold,
                )
                else -> RewardChipStyle(
                    R.drawable.ic_blood_orb,
                    "+${ach.rewardBlood.coerceIn(1, 50)}",
                    if (unlocked) BloodCrimson.copy(alpha = 0.30f) else VoidMidnight,
                    if (unlocked) RelicGold else BloodBright,
                )
            }
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg,
                    modifier = Modifier.border(
                        0.8.dp,
                        if (unlocked) RelicGold.copy(alpha = 0.45f) else CavernOutline.copy(alpha = 0.4f),
                        RoundedCornerShape(12.dp),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = labelText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = textColor,
                        )
                    }
                }
                Text(
                    text = "+${ach.rewardXp} XP",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (unlocked) StormViolet else MoonMuted.copy(alpha = 0.85f),
                )
            }
        }
    }
}

private data class RewardChipStyle(
    val iconRes: Int,
    val label: String,
    val bgColor: Color,
    val textColor: Color,
)

private data class TierPalette(
    val rimLight: Color,
    val rimDark: Color,
    val bgTop: Color,
    val bgBottom: Color,
    val batFill: Color,
    val batDark: Color,
    val eyeColor: Color,
)

private fun paletteForTier(tier: BadgeTier, unlocked: Boolean): TierPalette {
    if (!unlocked) {
        return TierPalette(
            rimLight = Color(0xFF4E5B6B),
            rimDark = Color(0xFF202832),
            bgTop = Color(0xFF1F2731),
            bgBottom = Color(0xFF0E1319),
            batFill = Color(0xFF3E4A59),
            batDark = Color(0xFF232C38),
            eyeColor = Color(0xFF64748B),
        )
    }
    return when (tier) {
        BadgeTier.BRONZE -> TierPalette(
            rimLight = Color(0xFFE6A15C),
            rimDark = Color(0xFF6E3B16),
            bgTop = Color(0xFF3A2112),
            bgBottom = Color(0xFF160B06),
            batFill = Color(0xFFD98A46),
            batDark = Color(0xFF8C4B1D),
            eyeColor = Color(0xFFFFE0B2),
        )
        BadgeTier.SILVER -> TierPalette(
            rimLight = Color(0xFFF1F5F9),
            rimDark = Color(0xFF64748B),
            bgTop = Color(0xFF273445),
            bgBottom = Color(0xFF0D141D),
            batFill = Color(0xFFD8E2EE),
            batDark = Color(0xFF7B8B9E),
            eyeColor = Color(0xFFFFFFFF),
        )
        BadgeTier.GOLD -> TierPalette(
            rimLight = Color(0xFFFFF099),
            rimDark = Color(0xFF9C6500),
            bgTop = Color(0xFF3D2B05),
            bgBottom = Color(0xFF170F02),
            batFill = Color(0xFFFFCA28),
            batDark = Color(0xFFB87600),
            eyeColor = Color(0xFFFFFDE7),
        )
        BadgeTier.CRYSTAL -> TierPalette(
            rimLight = Color(0xFFE0FCFF),
            rimDark = Color(0xFF0097B2),
            bgTop = Color(0xFF103C4D),
            bgBottom = Color(0xFF0E1330),
            batFill = Color(0xFF9BF6FF),
            batDark = Color(0xFF2EC4E6),
            eyeColor = Color(0xFFFFFFFF),
        )
    }
}

/**
 * Classic old-school simple bat badge emblem in 4 distinct shapes & finishes:
 * Bronze (circle medallion), Silver (heraldic shield), Gold (octagon crest),
 * and Crystal (diamond facet emblem).
 */
@Composable
internal fun TrophyBadgeLogo(
    achievementId: String,
    category: AchievementCategory,
    tier: BadgeTier,
    unlocked: Boolean,
    showLockOverlay: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val palette = remember(tier, unlocked) { paletteForTier(tier, unlocked) }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = size.minDimension * 0.45f

            fun buildBadgePath(scale: Float): Path = Path().apply {
                val sr = r * scale
                when (tier) {
                    BadgeTier.BRONZE -> {
                        // Old classic round coin medallion
                        addOval(
                            androidx.compose.ui.geometry.Rect(cx - sr, cy - sr, cx + sr, cy + sr),
                        )
                    }
                    BadgeTier.SILVER -> {
                        // Classic simple heraldic shield
                        moveTo(cx, cy - sr * 1.02f)
                        lineTo(cx + sr * 0.88f, cy - sr * 0.72f)
                        lineTo(cx + sr * 0.82f, cy + sr * 0.14f)
                        quadraticTo(cx + sr * 0.60f, cy + sr * 0.74f, cx, cy + sr * 1.04f)
                        quadraticTo(cx - sr * 0.60f, cy + sr * 0.74f, cx - sr * 0.82f, cy + sr * 0.14f)
                        lineTo(cx - sr * 0.88f, cy - sr * 0.72f)
                        close()
                    }
                    BadgeTier.GOLD -> {
                        // Classic 8-sided champion crest
                        val k = 0.42f
                        moveTo(cx - sr * k, cy - sr)
                        lineTo(cx + sr * k, cy - sr)
                        lineTo(cx + sr, cy - sr * k)
                        lineTo(cx + sr, cy + sr * k)
                        lineTo(cx + sr * k, cy + sr)
                        lineTo(cx - sr * k, cy + sr)
                        lineTo(cx - sr, cy + sr * k)
                        lineTo(cx - sr, cy - sr * k)
                        close()
                    }
                    BadgeTier.CRYSTAL -> {
                        // Classic diamond crystal crest
                        moveTo(cx, cy - sr * 1.06f)
                        lineTo(cx + sr * 0.96f, cy - sr * 0.08f)
                        lineTo(cx + sr * 0.62f, cy + sr * 0.92f)
                        lineTo(cx, cy + sr * 1.06f)
                        lineTo(cx - sr * 0.62f, cy + sr * 0.92f)
                        lineTo(cx - sr * 0.96f, cy - sr * 0.08f)
                        close()
                    }
                }
            }

            // Soft glow behind unlocked Gold & Crystal badges
            if (unlocked && (tier == BadgeTier.GOLD || tier == BadgeTier.CRYSTAL)) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.rimLight.copy(alpha = 0.28f), Color.Transparent),
                        center = Offset(cx, cy),
                        radius = size.minDimension * 0.56f,
                    ),
                    radius = size.minDimension * 0.56f,
                    center = Offset(cx, cy),
                )
            }

            val outerPath = buildBadgePath(1.02f)
            val innerPath = buildBadgePath(0.84f)

            // Outer metallic / crystal frame
            drawPath(
                outerPath,
                brush = Brush.linearGradient(
                    colors = listOf(palette.rimLight, palette.rimDark, palette.rimLight.copy(alpha = 0.78f)),
                    start = Offset(cx - r, cy - r),
                    end = Offset(cx + r, cy + r),
                ),
            )
            drawPath(
                outerPath,
                color = Color(0xFF070B10),
                style = Stroke(width = 1.6f, join = StrokeJoin.Round),
            )

            // Inner dark recessed face
            drawPath(
                innerPath,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.bgTop, palette.bgBottom),
                    startY = cy - r,
                    endY = cy + r,
                ),
            )

            // Subtle crystal diagonal facet sheen
            if (tier == BadgeTier.CRYSTAL) {
                val facet = Path().apply {
                    moveTo(cx, cy - r * 0.86f)
                    lineTo(cx + r * 0.76f, cy - r * 0.08f)
                    lineTo(cx, cy + r * 0.22f)
                    lineTo(cx - r * 0.42f, cy - r * 0.34f)
                    close()
                }
                drawPath(facet, Color.White.copy(alpha = if (unlocked) 0.14f else 0.05f))
            }

            // Old simple classic bat silhouette centered inside the badge
            val s = r * 0.68f
            val by = cy + r * 0.02f
            val bat = Path().apply {
                // Classic ears + head top
                moveTo(cx - s * 0.16f, by - s * 0.12f)
                lineTo(cx - s * 0.22f, by - s * 0.36f)
                lineTo(cx - s * 0.07f, by - s * 0.22f)
                lineTo(cx + s * 0.07f, by - s * 0.22f)
                lineTo(cx + s * 0.22f, by - s * 0.36f)
                lineTo(cx + s * 0.16f, by - s * 0.12f)
                // Right wing sweep & classic 3-scallop arc
                quadraticTo(cx + s * 0.56f, by - s * 0.46f, cx + s * 1.00f, by - s * 0.20f)
                quadraticTo(cx + s * 0.72f, by - s * 0.02f, cx + s * 0.68f, by + s * 0.22f)
                quadraticTo(cx + s * 0.46f, by + s * 0.04f, cx + s * 0.28f, by + s * 0.26f)
                quadraticTo(cx + s * 0.14f, by + s * 0.12f, cx, by + s * 0.36f)
                // Left wing mirror
                quadraticTo(cx - s * 0.14f, by + s * 0.12f, cx - s * 0.28f, by + s * 0.26f)
                quadraticTo(cx - s * 0.46f, by + s * 0.04f, cx - s * 0.68f, by + s * 0.22f)
                quadraticTo(cx - s * 0.72f, by - s * 0.02f, cx - s * 1.00f, by - s * 0.20f)
                quadraticTo(cx - s * 0.56f, by - s * 0.46f, cx - s * 0.16f, by - s * 0.12f)
                close()
            }

            drawPath(
                bat,
                brush = Brush.verticalGradient(
                    colors = listOf(palette.batFill, palette.batDark),
                    startY = by - s * 0.38f,
                    endY = by + s * 0.36f,
                ),
            )
            drawPath(
                bat,
                color = if (unlocked) palette.rimLight.copy(alpha = 0.72f) else Color(0xFF475569).copy(alpha = 0.5f),
                style = Stroke(width = (size.minDimension * 0.022f).coerceAtLeast(0.8f), join = StrokeJoin.Round),
            )

            // Simple crisp bat eyes
            val eyeR = (s * 0.055f).coerceAtLeast(1.0f)
            drawCircle(palette.eyeColor, radius = eyeR, center = Offset(cx - s * 0.09f, by - s * 0.06f))
            drawCircle(palette.eyeColor, radius = eyeR, center = Offset(cx + s * 0.09f, by - s * 0.06f))
        }

        if (!unlocked && showLockOverlay) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(17.dp)
                    .clip(CircleShape)
                    .background(VoidMidnight)
                    .border(1.dp, CavernOutline, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = "Locked trophy",
                    tint = MoonMuted,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
