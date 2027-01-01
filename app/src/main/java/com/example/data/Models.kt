package com.example.data

import androidx.annotation.Keep
import androidx.compose.ui.graphics.Color
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class BatWingStyle {
    CLASSIC,
    GLOW_RIBS,
    STARLIGHT,
    DRAGON_WING,
    NEON_PULSE,
}

enum class BatSkinPower {
    NONE,
    BLOOD_BOOST,
    LIGHT_GLIDE,
    COIN_MAGNET,
    ENERGY_CHARGE,
    DRAGON_GUARD,
    EXTRA_HEART,
    START_SHIELD,
    X2_EXTEND,
    LUCKY_POWERUP,
    FRIEND_MAGNET,
    WIDE_PICKUP,
    ROYAL_AURA,
    SPEED_SHIELD,
}

enum class BatSkin(
    val title: String,
    val subtitle: String,
    val bloodCost: Int,
    val friendCost: Int,
    val power: BatSkinPower,
    val powerLabel: String,
    val bodyColor: Color,
    val wingEdgeColor: Color,
    val eyeColor: Color,
    val auraColor: Color,
    val ribColor: Color = Color(0xFFD6DEE2),
    val wingStyle: BatWingStyle = BatWingStyle.CLASSIC,
) {
    OBSIDIAN(
        title = "Night Shadow",
        subtitle = "Starter Skin",
        bloodCost = 0,
        friendCost = 0,
        power = BatSkinPower.NONE,
        powerLabel = "Classic Flight",
        bodyColor = Color(0xFF101316),
        wingEdgeColor = Color(0xFF07080A),
        eyeColor = Color(0xFFE6EDF0),
        auraColor = Color(0xFFB8CFD4),
        ribColor = Color(0xFFD6E0E5),
        wingStyle = BatWingStyle.CLASSIC,
    ),
    CRIMSON(
        title = "Blood Fang",
        subtitle = "+Blood Drop",
        bloodCost = 100,
        friendCost = 10,
        power = BatSkinPower.BLOOD_BOOST,
        powerLabel = "+Blood Drops",
        bodyColor = Color(0xFF4A0C14),
        wingEdgeColor = Color(0xFF220509),
        eyeColor = Color(0xFFFF5964),
        auraColor = Color(0xFFFF3642),
        ribColor = Color(0xFFFF6673),
        wingStyle = BatWingStyle.GLOW_RIBS,
    ),
    MOONGLOW(
        title = "Mist Cyan",
        subtitle = "Soft Glide",
        bloodCost = 250,
        friendCost = 20,
        power = BatSkinPower.LIGHT_GLIDE,
        powerLabel = "Soft Glide",
        bodyColor = Color(0xFF153D42),
        wingEdgeColor = Color(0xFF091F22),
        eyeColor = Color(0xFF9BF0EA),
        auraColor = Color(0xFF8ADBD5),
        ribColor = Color(0xFF9BEBE5),
        wingStyle = BatWingStyle.GLOW_RIBS,
    ),
    VIOLET(
        title = "Shroom Glow",
        subtitle = "Mini Magnet",
        bloodCost = 350,
        friendCost = 35,
        power = BatSkinPower.COIN_MAGNET,
        powerLabel = "Mini Magnet",
        bodyColor = Color(0xFF2B1454),
        wingEdgeColor = Color(0xFF15092B),
        eyeColor = Color(0xFF5CE1FF),
        auraColor = Color(0xFF8B5CF6),
        ribColor = Color(0xFF66D9FF),
        wingStyle = BatWingStyle.STARLIGHT,
    ),
    STORM(
        title = "Gold Ember",
        subtitle = "Fast Energy",
        bloodCost = 500,
        friendCost = 40,
        power = BatSkinPower.ENERGY_CHARGE,
        powerLabel = "Fast Energy",
        bodyColor = Color(0xFF3A2806),
        wingEdgeColor = Color(0xFF1B1202),
        eyeColor = Color(0xFFFFD84D),
        auraColor = Color(0xFFF7CA18),
        ribColor = Color(0xFFFFD84D),
        wingStyle = BatWingStyle.NEON_PULSE,
    ),
    FROST(
        title = "Ice Phantom",
        subtitle = "Slow Fireball",
        bloodCost = 700,
        friendCost = 50,
        power = BatSkinPower.DRAGON_GUARD,
        powerLabel = "Dragon Guard",
        bodyColor = Color(0xFF1A3140),
        wingEdgeColor = Color(0xFF0B1821),
        eyeColor = Color(0xFFD9F3FF),
        auraColor = Color(0xFFBAE6FD),
        ribColor = Color(0xFF8CD3FA),
        wingStyle = BatWingStyle.STARLIGHT,
    ),
    MOSS(
        title = "Cave Jade",
        subtitle = "+1 Heart",
        bloodCost = 950,
        friendCost = 60,
        power = BatSkinPower.EXTRA_HEART,
        powerLabel = "+1 Start Heart",
        bodyColor = Color(0xFF1C3A25),
        wingEdgeColor = Color(0xFF0D1E12),
        eyeColor = Color(0xFFA7E398),
        auraColor = Color(0xFF7FB87F),
        ribColor = Color(0xFF9EE687),
        wingStyle = BatWingStyle.GLOW_RIBS,
    ),
    ECLIPSE(
        title = "Eclipse Ink",
        subtitle = "+1 Shield",
        bloodCost = 1250,
        friendCost = 100,
        power = BatSkinPower.START_SHIELD,
        powerLabel = "+1 Start Shield",
        bodyColor = Color(0xFF0C0C10),
        wingEdgeColor = Color(0xFF1F0A0D),
        eyeColor = Color(0xFFFF6B35),
        auraColor = Color(0xFFE25B33),
        ribColor = Color(0xFFFF7A3D),
        wingStyle = BatWingStyle.DRAGON_WING,
    ),
    SCARLET(
        title = "Crimson Dusk",
        subtitle = "Longer x2",
        bloodCost = 1600,
        friendCost = 200,
        power = BatSkinPower.X2_EXTEND,
        powerLabel = "+10s x2 Boost",
        bodyColor = Color(0xFF5A1233),
        wingEdgeColor = Color(0xFF2B0718),
        eyeColor = Color(0xFFFFB3CF),
        auraColor = Color(0xFFFF5C93),
        ribColor = Color(0xFFFF92BA),
        wingStyle = BatWingStyle.NEON_PULSE,
    ),
    SILVER(
        title = "Arctic Mist",
        subtitle = "+Power-ups",
        bloodCost = 2000,
        friendCost = 300,
        power = BatSkinPower.LUCKY_POWERUP,
        powerLabel = "Lucky Drops",
        bodyColor = Color(0xFF333840),
        wingEdgeColor = Color(0xFF1A1D21),
        eyeColor = Color(0xFFFFFFFF),
        auraColor = Color(0xFFE3E6EA),
        ribColor = Color(0xFFE8EDF2),
        wingStyle = BatWingStyle.CLASSIC,
    ),
    THUNDER(
        title = "Storm Bolt",
        subtitle = "+Bat Friends",
        bloodCost = 2500,
        friendCost = 400,
        power = BatSkinPower.FRIEND_MAGNET,
        powerLabel = "+Friend Rate",
        bodyColor = Color(0xFF141D3B),
        wingEdgeColor = Color(0xFF080C1C),
        eyeColor = Color(0xFFFFF066),
        auraColor = Color(0xFF38BDF8),
        ribColor = Color(0xFFFFE44D),
        wingStyle = BatWingStyle.NEON_PULSE,
    ),
    TOXIC(
        title = "Venom Wing",
        subtitle = "Wide Pickup",
        bloodCost = 3100,
        friendCost = 500,
        power = BatSkinPower.WIDE_PICKUP,
        powerLabel = "Wide Pickup",
        bodyColor = Color(0xFF112919),
        wingEdgeColor = Color(0xFF07120B),
        eyeColor = Color(0xFFA3FF4D),
        auraColor = Color(0xFF70E000),
        ribColor = Color(0xFFA3F74D),
        wingStyle = BatWingStyle.DRAGON_WING,
    ),
    AMETHYST(
        title = "Royal Astral",
        subtitle = "Heart+Magnet",
        bloodCost = 3800,
        friendCost = 600,
        power = BatSkinPower.ROYAL_AURA,
        powerLabel = "Heart + Magnet",
        bodyColor = Color(0xFF35134A),
        wingEdgeColor = Color(0xFF190724),
        eyeColor = Color(0xFFFFE599),
        auraColor = Color(0xFFD8B4FE),
        ribColor = Color(0xFFE5BDFF),
        wingStyle = BatWingStyle.STARLIGHT,
    ),
    SOLAR(
        title = "Solar Drake",
        subtitle = "Shield+Energy",
        bloodCost = 4600,
        friendCost = 700,
        power = BatSkinPower.SPEED_SHIELD,
        powerLabel = "Shield + Energy",
        bodyColor = Color(0xFF521508),
        wingEdgeColor = Color(0xFF240802),
        eyeColor = Color(0xFFFFF3B0),
        auraColor = Color(0xFFFF9E00),
        ribColor = Color(0xFFFFC14D),
        wingStyle = BatWingStyle.DRAGON_WING,
    );

    companion object {
        fun fromNameSafe(raw: String?): BatSkin =
            entries.firstOrNull { it.name == raw } ?: OBSIDIAN
    }
}

enum class BadgeTier(val label: String) {
    BRONZE("Bronze"),
    SILVER("Silver"),
    GOLD("Gold"),
    CRYSTAL("Crystal"),
}

enum class AchievementCategory(val label: String) {
    FLIGHT("Flight"),
    GAME_OVER("Game Over"),
    BLOOD("Blood"),
    FRIENDS("Bat Friends"),
    UPSIDE_DOWN("Upside Down"),
    STORM("Storm & Dragon"),
    ARENA("Distance"),
    SKINS("Skins"),
}

data class AchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val category: AchievementCategory,
    val rewardBlood: Int = 0,
    val rewardCoins: Int = 0,
    val rewardBoost: BoostType? = null,
    val rewardXp: Int = 5,
    val tier: BadgeTier = BadgeTier.BRONZE,
)

data class LevelProgress(
    val level: Int,
    val currentXpInLevel: Long,
    val xpForNextLevel: Long,
    val progressFraction: Float,
    val isMaxLevel: Boolean,
    val totalXp: Long,
)

object LevelSystem {
    const val MIN_LEVEL = 1
    const val MAX_LEVEL = 500

    fun totalXpFor(profile: UserProfile): Long {
        val scoreXp = profile.highScore.coerceAtLeast(0L) * 2L
        val runsXp = profile.totalRuns.coerceAtLeast(0L) * 40L
        val distanceXp = profile.totalDistance.coerceAtLeast(0L) / 15L
        val bloodXp = profile.totalBlood.coerceAtLeast(0L) * 5L
        val friendsXp = profile.totalBatFriends.coerceAtLeast(0L) * 25L
        val dragonsXp = profile.dragonsSurvived.coerceAtLeast(0L) * 60L
        val inversionsXp = profile.inversionsSurvived.coerceAtLeast(0L) * 20L
        val questXp = profile.unlockedAchievementIds
            .distinct()
            .sumOf { (AchievementsCatalog.byId[it]?.rewardXp ?: 0).toLong() }
        return scoreXp + runsXp + distanceXp + bloodXp + friendsXp + dragonsXp + inversionsXp + questXp
    }

    /** Cumulative XP required to reach [level] (LVL 1 = 0 XP, LVL 2 = 800 XP, LVL 5 = 5,600 XP, LVL 500 = 50,099,400 XP). */
    fun cumulativeXpForLevel(level: Int): Long {
        val clamped = level.coerceIn(MIN_LEVEL, MAX_LEVEL)
        val n = (clamped - 1).toLong()
        return n * n * 200L + n * 600L
    }

    fun progressFor(profile: UserProfile): LevelProgress {
        val totalXp = totalXpFor(profile)
        var lvl = MIN_LEVEL
        while (lvl < MAX_LEVEL && totalXp >= cumulativeXpForLevel(lvl + 1)) {
            lvl++
        }
        if (lvl >= MAX_LEVEL) {
            return LevelProgress(
                level = MAX_LEVEL,
                currentXpInLevel = 0L,
                xpForNextLevel = 0L,
                progressFraction = 1f,
                isMaxLevel = true,
                totalXp = totalXp,
            )
        }
        val floorXp = cumulativeXpForLevel(lvl)
        val nextXp = cumulativeXpForLevel(lvl + 1)
        val span = (nextXp - floorXp).coerceAtLeast(1L)
        val inLevel = (totalXp - floorXp).coerceIn(0L, span)
        return LevelProgress(
            level = lvl,
            currentXpInLevel = inLevel,
            xpForNextLevel = span,
            progressFraction = (inLevel.toFloat() / span.toFloat()).coerceIn(0f, 1f),
            isMaxLevel = false,
            totalXp = totalXp,
        )
    }
}

enum class BoostType(
    val id: String,
    val title: String,
    val subtitle: String,
    val coinCost: Int,
) {
    HEART("HEART", "Heart+", "+1 Heart", 100),
    SHIELD("SHIELD", "Shield+", "+1 Shield", 250),
    MAGNET("MAGNET", "Magnet+", "15s Pull", 500),
    DOUBLE_X2("DOUBLE", "x2", "20s 2x", 1000),
}

object BoostCalendar {
    fun todayKey(): String {
        val cal = java.util.Calendar.getInstance()
        val year = cal.get(java.util.Calendar.YEAR)
        val month = cal.get(java.util.Calendar.MONTH) + 1
        val day = cal.get(java.util.Calendar.DAY_OF_MONTH)
        return "%04d-%02d-%02d".format(java.util.Locale.US, year, month, day)
    }
}

/**
 * ISO-8601 UTC week helper (weeks start Monday 00:00 UTC).
 * Produces compact keys like "2026-W53" for weekly leaderboard resets.
 */
object WeekCalendar {
    fun currentWeekKey(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            firstDayOfWeek = java.util.Calendar.MONDAY
            minimalDaysInFirstWeek = 4
            timeInMillis = nowMillis
        }
        val week = cal.get(java.util.Calendar.WEEK_OF_YEAR)
        val month = cal.get(java.util.Calendar.MONTH)
        val year = cal.get(java.util.Calendar.YEAR)
        val isoYear = when {
            week == 1 && month == java.util.Calendar.DECEMBER -> year + 1
            week >= 52 && month == java.util.Calendar.JANUARY -> year - 1
            else -> year
        }
        return "%04d-W%02d".format(java.util.Locale.US, isoYear, week)
    }

    fun previousWeekKey(nowMillis: Long = System.currentTimeMillis()): String =
        currentWeekKey(nowMillis - 7L * 24L * 60L * 60L * 1000L)

    fun computeWeeklyPoints(
        weeklyGamesPlayed: Long,
        weeklyHighScore: Long,
        weeklyCoins: Long,
        weeklyBlood: Long,
        weeklyBatFriends: Long,
        weeklySkinsUnlocked: Long,
        weeklyQuestsAchieved: Long,
    ): Long = (
        weeklyGamesPlayed.coerceAtLeast(0L) * 10L +
            weeklyHighScore.coerceAtLeast(0L) +
            weeklyCoins.coerceAtLeast(0L) +
            weeklyBlood.coerceAtLeast(0L) * 5L +
            weeklyBatFriends.coerceAtLeast(0L) * 15L +
            weeklySkinsUnlocked.coerceAtLeast(0L) * 100L +
            weeklyQuestsAchieved.coerceAtLeast(0L) * 50L
        ).coerceIn(0L, 1_000_000_000L)

    fun computeWeeklyLevel(
        weeklyHighScore: Long,
        weeklyBlood: Long,
        weeklyBatFriends: Long,
        weeklyGamesPlayed: Long = 0L,
        weeklyCoins: Long = 0L,
        weeklySkinsUnlocked: Long = 0L,
        weeklyQuestsAchieved: Long = 0L,
    ): Int {
        val hasActivity = weeklyGamesPlayed > 0L ||
            weeklyHighScore > 0L ||
            weeklyCoins > 0L ||
            weeklyBlood > 0L ||
            weeklyBatFriends > 0L ||
            weeklySkinsUnlocked > 0L ||
            weeklyQuestsAchieved > 0L
        if (!hasActivity) return 0
        val xp = weeklyHighScore.coerceAtLeast(0L) * 2L +
            weeklyBlood.coerceAtLeast(0L) * 5L +
            weeklyBatFriends.coerceAtLeast(0L) * 25L +
            weeklyCoins.coerceAtLeast(0L) +
            weeklySkinsUnlocked.coerceAtLeast(0L) * 100L +
            weeklyQuestsAchieved.coerceAtLeast(0L) * 50L
        var lvl = LevelSystem.MIN_LEVEL
        while (lvl < LevelSystem.MAX_LEVEL && xp >= LevelSystem.cumulativeXpForLevel(lvl + 1)) {
            lvl++
        }
        return lvl
    }
}

data class WeeklyPrize(
    val rank: Int,
    val coins: Long,
    val blood: Long,
    val boosts: List<BoostType>,
) {
    fun summaryText(): String {
        val boostNames = boosts.joinToString(", ") { "+1 ${it.title}" }
        return "+$coins Coins, +$blood Blood" + if (boostNames.isNotEmpty()) ", $boostNames" else ""
    }
}

object WeeklyPrizeCatalog {
    private val first = WeeklyPrize(
        rank = 1,
        coins = 100L,
        blood = 10L,
        boosts = listOf(BoostType.HEART, BoostType.SHIELD, BoostType.MAGNET, BoostType.DOUBLE_X2),
    )
    private val second = WeeklyPrize(
        rank = 2,
        coins = 50L,
        blood = 5L,
        boosts = listOf(BoostType.HEART, BoostType.SHIELD, BoostType.MAGNET),
    )
    private val third = WeeklyPrize(
        rank = 3,
        coins = 20L,
        blood = 2L,
        boosts = listOf(BoostType.HEART, BoostType.SHIELD),
    )

    fun forRank(rank: Int): WeeklyPrize? = when (rank) {
        1 -> first
        2 -> second
        3 -> third
        else -> null
    }
}

data class WeeklyPrizeAward(
    val weekKey: String,
    val rank: Int,
    val prize: WeeklyPrize,
)

data class WeeklyLeaderboardStats(
    val weekKey: String = WeekCalendar.currentWeekKey(),
    val gamesPlayed: Long = 0L,
    val highScore: Long = 0L,
    val coins: Long = 0L,
    val blood: Long = 0L,
    val batFriends: Long = 0L,
    val skinsUnlocked: Long = 0L,
    val questsAchieved: Long = 0L,
) {
    val weeklyLevel: Int
        get() = WeekCalendar.computeWeeklyLevel(
            weeklyHighScore = highScore,
            weeklyBlood = blood,
            weeklyBatFriends = batFriends,
            weeklyGamesPlayed = gamesPlayed,
            weeklyCoins = coins,
            weeklySkinsUnlocked = skinsUnlocked,
            weeklyQuestsAchieved = questsAchieved,
        )
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val uid: String = "",
    val userId: String = "",
    val displayName: String = "NightWing",
    val highScore: Long = 0L,
    val totalBlood: Long = 0L,
    val totalBatFriends: Long = 0L,
    val totalRuns: Long = 0L,
    val bestCombo: Long = 0L,
    val dragonsSurvived: Long = 0L,
    val inversionsSurvived: Long = 0L,
    val totalDistance: Long = 0L,
    val unlockedAchievementIds: List<String> = emptyList(),
    val soundEnabled: Boolean = true,
    val effectsEnabled: Boolean = true,
    val selectedSkin: String = BatSkin.OBSIDIAN.name,
    val coins: Long = 0L,
    val unlockedSkins: List<String> = listOf(BatSkin.OBSIDIAN.name),
    val extraLives: Int = 0,
    val shieldCharges: Int = 0,
    val magnetLevel: Int = 0,
    val doubleScoreLevel: Int = 0,
    val boostLastPurchased: Map<String, String> = emptyMap(),
    val boostLastUsed: Map<String, String> = emptyMap(),
    val boostDay: String = "",
    val boostPurchasedToday: Map<String, Long> = emptyMap(),
    val boostUsedToday: Map<String, Long> = emptyMap(),
    val lastRouletteDay: String = "",
    val languageCode: String = "en",
    val avatarPreset: String = "",
    val dailyChallengeDay: String = "",
    val dailyChallengeProgress: Long = 0L,
    val dailyChallengeClaimedDay: String = "",
    val dailyQuestProgressMap: Map<String, Long> = emptyMap(),
    val dailyQuestClaimedIds: List<String> = emptyList(),
    val lastWeeklyPrizeWeek: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val skin: BatSkin
        get() = BatSkin.fromNameSafe(selectedSkin)

    fun hasClaimedRouletteToday(today: String = BoostCalendar.todayKey()): Boolean =
        lastRouletteDay == today

    fun isSkinUnlocked(target: BatSkin): Boolean =
        target == BatSkin.OBSIDIAN || target.name in unlockedSkins

    fun boostLevel(type: BoostType): Int = when (type) {
        BoostType.HEART -> extraLives
        BoostType.SHIELD -> shieldCharges
        BoostType.MAGNET -> magnetLevel
        BoostType.DOUBLE_X2 -> doubleScoreLevel
    }.coerceIn(0, MAX_BOOST_LEVEL)

    fun purchasedCountToday(type: BoostType, today: String = BoostCalendar.todayKey()): Int =
        if (boostDay == today) (boostPurchasedToday[type.id] ?: 0L).toInt().coerceIn(0, MAX_BOOST_LEVEL) else 0

    fun usedCountToday(type: BoostType, today: String = BoostCalendar.todayKey()): Int =
        if (boostDay == today) (boostUsedToday[type.id] ?: 0L).toInt().coerceIn(0, MAX_BOOST_LEVEL) else 0

    fun isBoostMaxUsedToday(type: BoostType, today: String = BoostCalendar.todayKey()): Boolean =
        usedCountToday(type, today) >= MAX_BOOST_LEVEL

    fun isBoostMaxPurchasedToday(type: BoostType, today: String = BoostCalendar.todayKey()): Boolean =
        purchasedCountToday(type, today) >= MAX_BOOST_LEVEL

    fun canUseBoostNow(type: BoostType, today: String = BoostCalendar.todayKey()): Boolean =
        boostLevel(type) > 0 && !isBoostMaxUsedToday(type, today)

    fun canPurchaseBoost(type: BoostType, today: String = BoostCalendar.todayKey()): Boolean =
        boostLevel(type) < MAX_BOOST_LEVEL &&
            !isBoostMaxPurchasedToday(type, today) &&
            !isBoostMaxUsedToday(type, today)

    companion object {
        const val MAX_BOOST_LEVEL = 3
        const val HEART_BOOST_COIN_COST = 100
        const val SHIELD_BOOST_COIN_COST = 250
        const val MAGNET_BOOST_COIN_COST = 500
        const val DOUBLE_X2_BOOST_COIN_COST = 1000
    }
}

@Keep
@IgnoreExtraProperties
data class GameRun(
    @DocumentId val id: String = "",
    val userId: String = "",
    val score: Long = 0L,
    val blood: Long = 0L,
    val batFriends: Long = 0L,
    val bestCombo: Long = 0L,
    val dragonsSurvived: Long = 0L,
    val inversions: Long = 0L,
    val distance: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val playerName: String = "NightWing",
    val bestScore: Long = 0L,
    val totalBlood: Long = 0L,
    val totalBatFriends: Long = 0L,
    val skin: String = BatSkin.OBSIDIAN.name,
    val avatarPreset: String = "",
    val level: Int = 0,
    val visibility: String = "PUBLIC",
    val weekKey: String = "",
    val weeklyGamesPlayed: Long = 0L,
    val weeklyHighScore: Long = 0L,
    val weeklyCoins: Long = 0L,
    val weeklyBlood: Long = 0L,
    val weeklyBatFriends: Long = 0L,
    val weeklySkinsUnlocked: Long = 0L,
    val weeklyQuestsAchieved: Long = 0L,
    val weeklyLevel: Int = 0,
    val prevWeekKey: String = "",
    val prevWeekPoints: Long = 0L,
    val prevWeekBestScore: Long = 0L,
    val prevWeekBlood: Long = 0L,
    val prevWeekBatFriends: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val batSkin: BatSkin
        get() = BatSkin.fromNameSafe(skin)

    val resolvedLevel: Int
        get() = if (level >= LevelSystem.MIN_LEVEL) {
            level.coerceIn(LevelSystem.MIN_LEVEL, LevelSystem.MAX_LEVEL)
        } else {
            val approxXp = bestScore.coerceAtLeast(0L) * 2L +
                totalBlood.coerceAtLeast(0L) * 5L +
                totalBatFriends.coerceAtLeast(0L) * 25L
            var lvl = LevelSystem.MIN_LEVEL
            while (lvl < LevelSystem.MAX_LEVEL && approxXp >= LevelSystem.cumulativeXpForLevel(lvl + 1)) {
                lvl++
            }
            lvl
        }

    fun isCurrentWeek(currentWeek: String = WeekCalendar.currentWeekKey()): Boolean =
        weekKey.isNotBlank() && weekKey == currentWeek

    fun displayGamesPlayed(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyGamesPlayed.coerceAtLeast(0L) else 0L

    fun displayBestScore(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyHighScore.coerceAtLeast(0L) else 0L

    fun displayCoins(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyCoins.coerceAtLeast(0L) else 0L

    fun displayBlood(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyBlood.coerceAtLeast(0L) else 0L

    fun displayBatFriends(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyBatFriends.coerceAtLeast(0L) else 0L

    fun displaySkinsUnlocked(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklySkinsUnlocked.coerceAtLeast(0L) else 0L

    fun displayQuestsAchieved(currentWeek: String = WeekCalendar.currentWeekKey()): Long =
        if (isCurrentWeek(currentWeek)) weeklyQuestsAchieved.coerceAtLeast(0L) else 0L

    fun displayLevel(currentWeek: String = WeekCalendar.currentWeekKey()): Int {
        if (!isCurrentWeek(currentWeek)) return 0
        if (weeklyLevel >= LevelSystem.MIN_LEVEL) {
            return weeklyLevel.coerceIn(LevelSystem.MIN_LEVEL, LevelSystem.MAX_LEVEL)
        }
        return WeekCalendar.computeWeeklyLevel(
            weeklyHighScore = weeklyHighScore,
            weeklyBlood = weeklyBlood,
            weeklyBatFriends = weeklyBatFriends,
            weeklyGamesPlayed = weeklyGamesPlayed,
            weeklyCoins = weeklyCoins,
            weeklySkinsUnlocked = weeklySkinsUnlocked,
            weeklyQuestsAchieved = weeklyQuestsAchieved,
        )
    }

    /**
     * Combined Players of the Week score across all 7 weekly metrics:
     * games played, high score, coins collected, blood collected, bat friends rescued,
     * skins unlocked, and quests achieved. Resets to 0 when the ISO week changes.
     */
    fun weeklyPoints(currentWeek: String = WeekCalendar.currentWeekKey()): Long {
        if (!isCurrentWeek(currentWeek)) return 0L
        return WeekCalendar.computeWeeklyPoints(
            weeklyGamesPlayed = weeklyGamesPlayed,
            weeklyHighScore = weeklyHighScore,
            weeklyCoins = weeklyCoins,
            weeklyBlood = weeklyBlood,
            weeklyBatFriends = weeklyBatFriends,
            weeklySkinsUnlocked = weeklySkinsUnlocked,
            weeklyQuestsAchieved = weeklyQuestsAchieved,
        )
    }

    /** Returns points for [targetWeekKey], using the saved rollover snapshot if the player already started a newer week. */
    fun pointsForWeek(targetWeekKey: String): Long = when {
        targetWeekKey.isBlank() -> 0L
        weekKey == targetWeekKey -> weeklyPoints(targetWeekKey)
        prevWeekKey == targetWeekKey -> prevWeekPoints.coerceAtLeast(0L)
        else -> 0L
    }

    fun bestScoreForWeek(targetWeekKey: String): Long = when {
        targetWeekKey.isBlank() -> 0L
        weekKey == targetWeekKey -> weeklyHighScore.coerceAtLeast(0L)
        prevWeekKey == targetWeekKey -> prevWeekBestScore.coerceAtLeast(0L)
        else -> 0L
    }

    fun bloodForWeek(targetWeekKey: String): Long = when {
        targetWeekKey.isBlank() -> 0L
        weekKey == targetWeekKey -> weeklyBlood.coerceAtLeast(0L)
        prevWeekKey == targetWeekKey -> prevWeekBlood.coerceAtLeast(0L)
        else -> 0L
    }

    fun batFriendsForWeek(targetWeekKey: String): Long = when {
        targetWeekKey.isBlank() -> 0L
        weekKey == targetWeekKey -> weeklyBatFriends.coerceAtLeast(0L)
        prevWeekKey == targetWeekKey -> prevWeekBatFriends.coerceAtLeast(0L)
        else -> 0L
    }
}

@Keep
@IgnoreExtraProperties
data class BloodChallenge(
    @DocumentId val id: String = "",
    val creatorId: String = "",
    val creatorName: String = "NightWing",
    val creatorScore: Long = 0L,
    val wagerBlood: Long = 25L,
    val status: String = "OPEN",
    val participantUids: List<String> = emptyList(),
    val opponentId: String = "",
    val opponentName: String = "",
    val opponentScore: Long = 0L,
    val winnerId: String = "",
    val winnerClaimed: Boolean = false,
    @ServerTimestamp val acceptedAt: Timestamp? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    val isOpen: Boolean get() = status == "OPEN"
    val isAccepted: Boolean get() = status == "ACCEPTED"
    val isCompleted: Boolean get() = status == "COMPLETED"
}

enum class LeaderboardCategory(val label: String) {
    BLOOD("BLOOD"),
    LEVELS("LEVELS"),
    BAT_FRIENDS("BAT FRIENDS"),
}

data class RunSummary(
    val score: Long,
    val blood: Long,
    val batFriends: Long,
    val bestCombo: Long,
    val dragonsSurvived: Long,
    val inversions: Long,
    val distance: Long,
    val isNewBest: Boolean,
    val newlyUnlocked: List<AchievementDef>,
    val bonusBloodFromAchievements: Long,
    val bonusCoinsFromAchievements: Long = 0L,
    val bonusBoostsFromAchievements: List<BoostType> = emptyList(),
    val challengeId: String? = null,
    val challengeWon: Boolean? = null,
    val challengeWager: Long = 0L,
    val challengeOpponentName: String = "",
    val challengeTargetScore: Long = 0L,
    val runId: String = "",
    val syncStatus: SyncStatus = SyncStatus.LOCAL_ONLY,
)
