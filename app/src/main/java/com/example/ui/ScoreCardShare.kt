package com.example.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AchievementDef
import com.example.data.AchievementsCatalog
import com.example.data.BadgeTier
import java.io.File
import java.io.FileOutputStream

/**
 * Generates a styled 1080x1350 Moonbats result card PNG featuring the circular bat logo
 * (top-left), full MOONBATS wordmark (top-right), player profile picture with LVL badge,
 * snug player name pill, top 3 highest achieved badges, run score, and stats, and shares
 * it via FileProvider with zero storage permissions.
 */
fun shareMoonbatsScore(
    context: Context,
    playerName: String,
    score: Long,
    personalBest: Long,
    coinsCollected: Long,
    bloodCollected: Long,
    isNewBest: Boolean,
    avatarPreset: String = "",
    localAvatarPath: String = "",
    level: Int = 1,
    unlockedAchievementIds: List<String> = emptyList(),
) {
    val result = runCatching {
        val topBadges = resolveTopBadges(unlockedAchievementIds, limit = 3)
        val bitmap = renderScoreCardBitmap(
            context = context,
            playerName = playerName.ifBlank { "NightWing" },
            score = score.coerceAtLeast(0L),
            personalBest = maxOf(personalBest, score).coerceAtLeast(0L),
            coinsCollected = coinsCollected.coerceAtLeast(0L),
            bloodCollected = bloodCollected.coerceAtLeast(0L),
            isNewBest = isNewBest,
            avatarPreset = avatarPreset,
            localAvatarPath = localAvatarPath,
            level = level.coerceAtLeast(1),
            topBadges = topBadges,
        )
        val sharedDir = File(context.cacheDir, "shared").apply { mkdirs() }
        val outFile = File(sharedDir, "moonbats_score.png")
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }
        bitmap.recycle()

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            outFile,
        )
        val caption = if (isNewBest) {
            "NEW RECORD! I scored $score (LVL $level) in MOONBATS – UPSIDE DOWN!"
        } else {
            "I scored $score (Best: ${maxOf(personalBest, score)}, LVL $level) in MOONBATS – UPSIDE DOWN!"
        }
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share Moonbats Score").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    if (result.isFailure) {
        Toast.makeText(
            context,
            "Could not share score card.",
            Toast.LENGTH_SHORT,
        ).show()
    }
}

private fun resolveTopBadges(unlockedIds: List<String>, limit: Int): List<AchievementDef> {
    if (unlockedIds.isEmpty()) return emptyList()
    val unlockedSet = unlockedIds.toSet()
    return AchievementsCatalog.all
        .filter { it.id in unlockedSet }
        .sortedWith(
            compareByDescending<AchievementDef> { it.tier.ordinal }
                .thenByDescending { it.rewardXp },
        )
        .take(limit)
}

private fun loadCenterCroppedAvatar(
    context: Context,
    avatarPreset: String,
    localAvatarPath: String,
    targetSize: Int,
): Bitmap? {
    val raw = if (localAvatarPath.isNotBlank()) {
        runCatching {
            val f = File(localAvatarPath)
            if (f.exists()) BitmapFactory.decodeFile(f.absolutePath) else null
        }.getOrNull()
    } else {
        null
    } ?: runCatching {
        BitmapFactory.decodeResource(context.resources, resolveAvatarDrawable(avatarPreset))
    }.getOrNull() ?: return null

    val side = minOf(raw.width, raw.height).coerceAtLeast(1)
    val left = (raw.width - side) / 2
    val top = (raw.height - side) / 2
    val square = Bitmap.createBitmap(raw, left, top, side, side)
    if (square !== raw) raw.recycle()
    val scaled = Bitmap.createScaledBitmap(square, targetSize, targetSize, true)
    if (scaled !== square) square.recycle()
    return scaled
}

private fun drawCircularBitmap(
    canvas: Canvas,
    source: Bitmap,
    cx: Float,
    cy: Float,
    radius: Float,
) {
    val diameter = (radius * 2f).toInt().coerceAtLeast(1)
    val scaled = if (source.width == diameter && source.height == diameter) {
        source
    } else {
        Bitmap.createScaledBitmap(source, diameter, diameter, true)
    }
    val shader = BitmapShader(scaled, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
    val matrix = Matrix().apply {
        setTranslate(cx - radius, cy - radius)
    }
    shader.setLocalMatrix(matrix)
    val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
        this.shader = shader
    }
    canvas.drawCircle(cx, cy, radius, paint)
    if (scaled !== source) {
        scaled.recycle()
    }
}

private fun buildBadgePath(tier: BadgeTier, cx: Float, cy: Float, r: Float): Path = Path().apply {
    when (tier) {
        BadgeTier.BRONZE -> {
            addOval(RectF(cx - r, cy - r, cx + r, cy + r), Path.Direction.CW)
        }
        BadgeTier.SILVER -> {
            moveTo(cx, cy - r * 1.02f)
            lineTo(cx + r * 0.88f, cy - r * 0.72f)
            lineTo(cx + r * 0.82f, cy + r * 0.14f)
            quadTo(cx + r * 0.60f, cy + r * 0.74f, cx, cy + r * 1.04f)
            quadTo(cx - r * 0.60f, cy + r * 0.74f, cx - r * 0.82f, cy + r * 0.14f)
            lineTo(cx - r * 0.88f, cy - r * 0.72f)
            close()
        }
        BadgeTier.GOLD -> {
            val k = 0.42f
            moveTo(cx - r * k, cy - r)
            lineTo(cx + r * k, cy - r)
            lineTo(cx + r, cy - r * k)
            lineTo(cx + r, cy + r * k)
            lineTo(cx + r * k, cy + r)
            lineTo(cx - r * k, cy + r)
            lineTo(cx - r, cy + r * k)
            lineTo(cx - r, cy - r * k)
            close()
        }
        BadgeTier.CRYSTAL -> {
            moveTo(cx, cy - r * 1.06f)
            lineTo(cx + r * 0.96f, cy - r * 0.08f)
            lineTo(cx + r * 0.62f, cy + r * 0.92f)
            lineTo(cx, cy + r * 1.06f)
            lineTo(cx - r * 0.62f, cy + r * 0.92f)
            lineTo(cx - r * 0.96f, cy - r * 0.08f)
            close()
        }
    }
}

private data class ShareBadgePalette(
    val rimLight: Int,
    val rimDark: Int,
    val bgTop: Int,
    val bgBottom: Int,
    val batFill: Int,
    val batDark: Int,
    val eyeColor: Int,
    val labelColor: Int,
)

private fun sharePaletteForTier(tier: BadgeTier): ShareBadgePalette = when (tier) {
    BadgeTier.BRONZE -> ShareBadgePalette(
        rimLight = Color.parseColor("#E6A15C"),
        rimDark = Color.parseColor("#6E3B16"),
        bgTop = Color.parseColor("#3A2112"),
        bgBottom = Color.parseColor("#160B06"),
        batFill = Color.parseColor("#D98A46"),
        batDark = Color.parseColor("#8C4B1D"),
        eyeColor = Color.parseColor("#FFE0B2"),
        labelColor = Color.parseColor("#F0B87F"),
    )
    BadgeTier.SILVER -> ShareBadgePalette(
        rimLight = Color.parseColor("#F1F5F9"),
        rimDark = Color.parseColor("#64748B"),
        bgTop = Color.parseColor("#273445"),
        bgBottom = Color.parseColor("#0D141D"),
        batFill = Color.parseColor("#D8E2EE"),
        batDark = Color.parseColor("#7B8B9E"),
        eyeColor = Color.WHITE,
        labelColor = Color.parseColor("#E2E8F0"),
    )
    BadgeTier.GOLD -> ShareBadgePalette(
        rimLight = Color.parseColor("#FFF099"),
        rimDark = Color.parseColor("#9C6500"),
        bgTop = Color.parseColor("#3D2B05"),
        bgBottom = Color.parseColor("#170F02"),
        batFill = Color.parseColor("#FFCA28"),
        batDark = Color.parseColor("#B87600"),
        eyeColor = Color.parseColor("#FFFDE7"),
        labelColor = Color.parseColor("#F7CA18"),
    )
    BadgeTier.CRYSTAL -> ShareBadgePalette(
        rimLight = Color.parseColor("#E0FCFF"),
        rimDark = Color.parseColor("#0097B2"),
        bgTop = Color.parseColor("#103C4D"),
        bgBottom = Color.parseColor("#0E1330"),
        batFill = Color.parseColor("#9BF6FF"),
        batDark = Color.parseColor("#2EC4E6"),
        eyeColor = Color.WHITE,
        labelColor = Color.parseColor("#9BF6FF"),
    )
}

private fun drawShareBadge(
    canvas: Canvas,
    badge: AchievementDef,
    cx: Float,
    cy: Float,
    badgeSize: Float,
    labelFont: Typeface,
) {
    val palette = sharePaletteForTier(badge.tier)
    val r = badgeSize * 0.46f

    // Soft metallic glow behind Gold & Crystal badges
    if (badge.tier == BadgeTier.GOLD || badge.tier == BadgeTier.CRYSTAL) {
        val glowR = badgeSize * 0.68f
        val glow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, glowR,
                intArrayOf(
                    Color.argb(
                        82,
                        Color.red(palette.rimLight),
                        Color.green(palette.rimLight),
                        Color.blue(palette.rimLight),
                    ),
                    Color.TRANSPARENT,
                ),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawCircle(cx, cy, glowR, glow)
    }

    val outerPath = buildBadgePath(badge.tier, cx, cy, r * 1.02f)
    val innerPath = buildBadgePath(badge.tier, cx, cy, r * 0.84f)

    // Outer metallic / crystal frame
    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            cx - r, cy - r, cx + r, cy + r,
            intArrayOf(palette.rimLight, palette.rimDark, palette.rimLight),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawPath(outerPath, framePaint)

    val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f
        strokeJoin = Paint.Join.ROUND
        color = Color.parseColor("#070B10")
    }
    canvas.drawPath(outerPath, outerStroke)

    // Inner dark recessed face
    val facePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            cx, cy - r, cx, cy + r,
            palette.bgTop,
            palette.bgBottom,
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawPath(innerPath, facePaint)

    // Crystal facet sheen
    if (badge.tier == BadgeTier.CRYSTAL) {
        val facet = Path().apply {
            moveTo(cx, cy - r * 0.86f)
            lineTo(cx + r * 0.76f, cy - r * 0.08f)
            lineTo(cx, cy + r * 0.22f)
            lineTo(cx - r * 0.42f, cy - r * 0.34f)
            close()
        }
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(42, 255, 255, 255)
        }
        canvas.drawPath(facet, sheenPaint)
    }

    // Classic bat silhouette centered inside the badge
    val s = r * 0.68f
    val by = cy + r * 0.02f
    val bat = Path().apply {
        moveTo(cx - s * 0.16f, by - s * 0.12f)
        lineTo(cx - s * 0.22f, by - s * 0.36f)
        lineTo(cx - s * 0.07f, by - s * 0.22f)
        lineTo(cx + s * 0.07f, by - s * 0.22f)
        lineTo(cx + s * 0.22f, by - s * 0.36f)
        lineTo(cx + s * 0.16f, by - s * 0.12f)
        quadTo(cx + s * 0.56f, by - s * 0.46f, cx + s * 1.00f, by - s * 0.20f)
        quadTo(cx + s * 0.72f, by - s * 0.02f, cx + s * 0.68f, by + s * 0.22f)
        quadTo(cx + s * 0.46f, by + s * 0.04f, cx + s * 0.28f, by + s * 0.26f)
        quadTo(cx + s * 0.14f, by + s * 0.12f, cx, by + s * 0.36f)
        quadTo(cx - s * 0.14f, by + s * 0.12f, cx - s * 0.28f, by + s * 0.26f)
        quadTo(cx - s * 0.46f, by + s * 0.04f, cx - s * 0.68f, by + s * 0.22f)
        quadTo(cx - s * 0.72f, by - s * 0.02f, cx - s * 1.00f, by - s * 0.20f)
        quadTo(cx - s * 0.56f, by - s * 0.46f, cx - s * 0.16f, by - s * 0.12f)
        close()
    }
    val batFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            cx, by - s * 0.38f, cx, by + s * 0.36f,
            palette.batFill,
            palette.batDark,
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawPath(bat, batFillPaint)

    val batStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        strokeJoin = Paint.Join.ROUND
        color = Color.argb(
            185,
            Color.red(palette.rimLight),
            Color.green(palette.rimLight),
            Color.blue(palette.rimLight),
        )
    }
    canvas.drawPath(bat, batStroke)

    // Bat eyes
    val eyePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.eyeColor
    }
    val eyeR = (s * 0.06f).coerceAtLeast(1.8f)
    canvas.drawCircle(cx - s * 0.09f, by - s * 0.06f, eyeR, eyePaint)
    canvas.drawCircle(cx + s * 0.09f, by - s * 0.06f, eyeR, eyePaint)

    // Short badge title underneath
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = palette.labelColor
        textSize = 18.5f
        typeface = labelFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.03f
    }
    val shortTitle = badge.title.uppercase().let {
        if (it.length > 13) it.take(12).trimEnd() + "…" else it
    }
    canvas.drawText(shortTitle, cx, cy + badgeSize * 0.5f + 24f, labelPaint)
}

private fun renderScoreCardBitmap(
    context: Context,
    playerName: String,
    score: Long,
    personalBest: Long,
    coinsCollected: Long,
    bloodCollected: Long,
    isNewBest: Boolean,
    avatarPreset: String,
    localAvatarPath: String,
    level: Int,
    topBadges: List<AchievementDef>,
): Bitmap {
    val w = 1080
    val h = 1350
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)

    val titleFont = runCatching { ResourcesCompat.getFont(context, R.font.oswald) }.getOrNull()
        ?: Typeface.DEFAULT_BOLD
    val bodyFont = runCatching { ResourcesCompat.getFont(context, R.font.barlow_condensed) }.getOrNull()
        ?: Typeface.SANS_SERIF

    // 1. Original Moonbats Cave Teal background gradient
    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(
                Color.parseColor("#1D3338"),
                Color.parseColor("#304B52"),
                Color.parseColor("#152529"),
                Color.parseColor("#0D1B1F"),
            ),
            floatArrayOf(0f, 0.38f, 0.78f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

    // 2. Soft moon glow halo behind the enlarged player's profile picture
    val avatarCx = w / 2f
    val avatarCy = 364f
    val avatarRadius = 136f
    val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            avatarCx, avatarCy, 290f,
            intArrayOf(
                Color.argb(120, 138, 219, 213),
                Color.argb(40, 138, 219, 213),
                Color.TRANSPARENT,
            ),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP,
        )
    }
    canvas.drawCircle(avatarCx, avatarCy, 290f, glowPaint)

    // Subtle framed border matching original game card chrome
    val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 6f
        color = Color.parseColor("#4A6E75")
    }
    canvas.drawRoundRect(RectF(36f, 36f, w - 36f, h - 36f), 42f, 42f, framePaint)

    val innerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f
        color = Color.argb(95, 138, 219, 213)
    }
    canvas.drawRoundRect(RectF(52f, 52f, w - 52f, h - 52f), 32f, 32f, innerGlowPaint)

    // 3. Top Header Row: bigger transparent circular bat logo (left) & smaller full MOONBATS wordmark (right)
    val headerCy = 152f
    val circleLogo = runCatching {
        BitmapFactory.decodeResource(context.resources, R.drawable.img_moonbats_circle_logo)
    }.getOrNull()
    if (circleLogo != null) {
        val logoW = 168f
        val logoH = logoW * (circleLogo.height.toFloat() / circleLogo.width.coerceAtLeast(1))
        val leftEdge = 76f
        val dst = RectF(
            leftEdge,
            headerCy - logoH / 2f,
            leftEdge + logoW,
            headerCy + logoH / 2f,
        )
        canvas.drawBitmap(circleLogo, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        circleLogo.recycle()
    }

    val wordmark = runCatching {
        BitmapFactory.decodeResource(context.resources, R.drawable.img_moonbats_wordmark)
    }.getOrNull()
    if (wordmark != null) {
        val targetW = 228f
        val targetH = targetW * (wordmark.height.toFloat() / wordmark.width.coerceAtLeast(1))
        val rightEdge = w - 84f
        val dst = RectF(
            rightEdge - targetW,
            headerCy - targetH / 2f,
            rightEdge,
            headerCy + targetH / 2f,
        )
        canvas.drawBitmap(wordmark, null, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        wordmark.recycle()
    } else {
        val wmPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#E8F7F6")
            textSize = 52f
            typeface = titleFont
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("MOONBATS", w - 84f, headerCy + 18f, wmPaint)
    }

    // 4. Player circular profile picture + LVL badge
    val avatarSizePx = (avatarRadius * 2f).toInt()
    val avatarBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1D3338")
    }
    canvas.drawCircle(avatarCx, avatarCy, avatarRadius, avatarBgPaint)

    val avatarBitmap = loadCenterCroppedAvatar(context, avatarPreset, localAvatarPath, avatarSizePx)
    if (avatarBitmap != null) {
        drawCircularBitmap(canvas, avatarBitmap, avatarCx, avatarCy, avatarRadius - 5f)
        avatarBitmap.recycle()
    }

    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 9f
        color = Color.parseColor("#8ADBD5")
    }
    canvas.drawCircle(avatarCx, avatarCy, avatarRadius, ringPaint)

    // Crisp white LVL badge anchored over the bottom rim of the profile picture
    val lvlText = "LVL $level"
    val lvlPillW = 206f
    val lvlPillH = 56f
    val lvlRect = RectF(
        avatarCx - lvlPillW / 2f,
        avatarCy + avatarRadius - 26f,
        avatarCx + lvlPillW / 2f,
        avatarCy + avatarRadius - 26f + lvlPillH,
    )
    val lvlFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#141C21")
    }
    val lvlBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4f
        color = Color.WHITE
    }
    canvas.drawRoundRect(lvlRect, 28f, 28f, lvlFillPaint)
    canvas.drawRoundRect(lvlRect, 28f, 28f, lvlBorderPaint)
    val lvlPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 33f
        typeface = titleFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.06f
    }
    val lvlFm = lvlPaint.fontMetrics
    canvas.drawText(lvlText, avatarCx, lvlRect.centerY() - (lvlFm.ascent + lvlFm.descent) / 2f, lvlPaint)

    // 5. Enlarged player name pill tightly sized to fit the text only
    val displayName = playerName.trim().ifBlank { "NightWing" }.take(24).uppercase()
    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#E8F7F6")
        textSize = 52f
        typeface = titleFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.05f
    }
    val maxPillW = w - 160f
    val nameHorizPad = 46f
    var measuredNameW = namePaint.measureText(displayName)
    if (measuredNameW + nameHorizPad * 2f > maxPillW && measuredNameW > 0f) {
        val ratio = (maxPillW - nameHorizPad * 2f) / measuredNameW
        namePaint.textSize = (namePaint.textSize * ratio).coerceAtLeast(30f)
        measuredNameW = namePaint.measureText(displayName)
    }
    val namePillW = (measuredNameW + nameHorizPad * 2f).coerceIn(160f, maxPillW)
    val namePillTop = 552f
    val namePillH = 82f
    val nameRect = RectF(
        w / 2f - namePillW / 2f,
        namePillTop,
        w / 2f + namePillW / 2f,
        namePillTop + namePillH,
    )
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#172B30")
    }
    val pillBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.5f
        color = Color.parseColor("#8ADBD5")
    }
    canvas.drawRoundRect(nameRect, 41f, 41f, pillPaint)
    canvas.drawRoundRect(nameRect, 41f, 41f, pillBorder)
    val nameFm = namePaint.fontMetrics
    canvas.drawText(
        displayName,
        w / 2f,
        nameRect.centerY() - (nameFm.ascent + nameFm.descent) / 2f,
        namePaint,
    )

    // 6. Top 3 highest achieved badges placed closer together under the profile name
    val badgeCy = 704f
    if (topBadges.isNotEmpty()) {
        val badgeSize = 86f
        val spacing = 148f
        val startX = w / 2f - spacing * (topBadges.size - 1) / 2f
        topBadges.forEachIndexed { idx, badge ->
            drawShareBadge(
                canvas = canvas,
                badge = badge,
                cx = startX + idx * spacing,
                cy = badgeCy,
                badgeSize = badgeSize,
                labelFont = bodyFont,
            )
        }
    } else {
        val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#7FA3A6")
            textSize = 24f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.12f
        }
        canvas.drawText("NO BADGES UNLOCKED YET", w / 2f, badgeCy + 8f, emptyPaint)
    }

    // 7. Optional New Record badge
    if (isNewBest) {
        val badgeRect = RectF(320f, 790f, w - 320f, 836f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F7CA18")
        }
        canvas.drawRoundRect(badgeRect, 23f, 23f, badgePaint)
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0D1B1F")
            textSize = 28f
            typeface = titleFont
            textAlign = Paint.Align.CENTER
        }
        val bFm = badgeText.fontMetrics
        canvas.drawText(
            "NEW PERSONAL BEST",
            w / 2f,
            badgeRect.centerY() - (bFm.ascent + bFm.descent) / 2f,
            badgeText,
        )
    }

    // 8. Big current run score
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93BCBC")
        textSize = 33f
        typeface = bodyFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.14f
    }
    canvas.drawText("RUN SCORE", w / 2f, 884f, labelPaint)

    val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#F7CA18")
        textSize = 142f
        typeface = titleFont
        textAlign = Paint.Align.CENTER
        setShadowLayer(18f, 0f, 8f, Color.argb(160, 0, 0, 0))
    }
    canvas.drawText(score.toString(), w / 2f, 1012f, scorePaint)

    // 9. Stats row (Best • Coins • Blood)
    val cardYTop = 1062f
    val cardYBot = 1222f
    val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(225, 23, 43, 48)
    }
    val boxStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.parseColor("#4A6E75")
    }
    val cols = listOf(
        Triple("BEST", personalBest.toString(), Color.parseColor("#8ADBD5")),
        Triple("COINS", coinsCollected.toString(), Color.parseColor("#F7CA18")),
        Triple("BLOOD", bloodCollected.toString(), Color.parseColor("#FF3642")),
    )
    val gap = 26f
    val totalW = w - 160f
    val colW = (totalW - gap * 2f) / 3f
    val coinIcon = runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.ic_coin_points) }.getOrNull()
    val bloodIcon = runCatching { BitmapFactory.decodeResource(context.resources, R.drawable.ic_blood_orb) }.getOrNull()

    cols.forEachIndexed { idx, (label, value, accent) ->
        val left = 80f + idx * (colW + gap)
        val rect = RectF(left, cardYTop, left + colW, cardYBot)
        canvas.drawRoundRect(rect, 26f, 26f, boxFill)
        canvas.drawRoundRect(rect, 26f, 26f, boxStroke)

        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 60f
            typeface = titleFont
            textAlign = Paint.Align.CENTER
        }
        val capPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#93BCBC")
            textSize = 27f
            typeface = bodyFont
            textAlign = Paint.Align.CENTER
            letterSpacing = 0.08f
        }
        canvas.drawText(label, rect.centerX(), rect.top + 52f, capPaint)
        canvas.drawText(value, rect.centerX(), rect.top + 128f, valPaint)

        val icon = when (idx) {
            1 -> coinIcon
            2 -> bloodIcon
            else -> null
        }
        if (icon != null) {
            val iconSize = 36f
            val src = Rect(0, 0, icon.width, icon.height)
            val dst = RectF(
                rect.left + 20f,
                rect.top + 22f,
                rect.left + 20f + iconSize,
                rect.top + 22f + iconSize,
            )
            canvas.drawBitmap(icon, src, dst, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
        }
    }
    coinIcon?.recycle()
    bloodIcon?.recycle()

    // 10. Footer tagline
    val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#93BCBC")
        textSize = 30f
        typeface = bodyFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.16f
    }
    canvas.drawText("MOONBATS  •  UPSIDE DOWN", w / 2f, 1280f, footerPaint)

    return bitmap
}
