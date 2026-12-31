package com.example.data

import java.util.Calendar
import java.util.Locale
import kotlin.math.abs

enum class DailyChallengeType {
    SCORE_IN_RUN,
    COLLECT_COINS,
    COLLECT_BLOOD,
    GRAVITY_FLIPS,
    RESCUE_FRIENDS,
    SURVIVE_DRAGONS,
    BEST_COMBO,
    FLY_DISTANCE,
}

data class DailyChallengeDef(
    val dayKey: String,
    val type: DailyChallengeType,
    val target: Long,
    val rewardCoins: Long,
    val rewardBlood: Long,
    val slotKey: String = "q0",
) {
    fun shortLabel(): String = when (type) {
        DailyChallengeType.SCORE_IN_RUN -> "Score $target in one run"
        DailyChallengeType.COLLECT_COINS -> "Collect $target coins today"
        DailyChallengeType.COLLECT_BLOOD -> "Collect $target Blood today"
        DailyChallengeType.GRAVITY_FLIPS -> "Survive $target flips today"
        DailyChallengeType.RESCUE_FRIENDS -> "Rescue $target Bat Friends"
        DailyChallengeType.SURVIVE_DRAGONS -> "Survive $target Dragons"
        DailyChallengeType.BEST_COMBO -> "Reach ${target}x combo"
        DailyChallengeType.FLY_DISTANCE -> "Fly ${target}m today"
    }
}

object DailyChallengeSystem {
    const val QUESTS_PER_DAY = 3
    val VALID_SLOT_KEYS: List<String> = listOf("q0", "q1", "q2")

    /**
     * 4 non-overlapping blocks of 3 distinct quest types.
     * Consecutive calendar days strictly cycle 0 -> 1 -> 2 -> 3 -> 0,
     * so no quest type ever repeats from one day to the next.
     */
    private val dailyBlocks: List<List<DailyChallengeTemplate>> = listOf(
        listOf(
            DailyChallengeTemplate(DailyChallengeType.SCORE_IN_RUN, target = 20L, rewardCoins = 5L, rewardBlood = 1L),
            DailyChallengeTemplate(DailyChallengeType.COLLECT_BLOOD, target = 6L, rewardCoins = 10L, rewardBlood = 2L),
            DailyChallengeTemplate(DailyChallengeType.GRAVITY_FLIPS, target = 4L, rewardCoins = 15L, rewardBlood = 3L),
        ),
        listOf(
            DailyChallengeTemplate(DailyChallengeType.COLLECT_COINS, target = 35L, rewardCoins = 5L, rewardBlood = 1L),
            DailyChallengeTemplate(DailyChallengeType.RESCUE_FRIENDS, target = 2L, rewardCoins = 10L, rewardBlood = 2L),
            DailyChallengeTemplate(DailyChallengeType.BEST_COMBO, target = 4L, rewardCoins = 15L, rewardBlood = 3L),
        ),
        listOf(
            DailyChallengeTemplate(DailyChallengeType.SURVIVE_DRAGONS, target = 1L, rewardCoins = 5L, rewardBlood = 1L),
            DailyChallengeTemplate(DailyChallengeType.FLY_DISTANCE, target = 600L, rewardCoins = 10L, rewardBlood = 2L),
            DailyChallengeTemplate(DailyChallengeType.SCORE_IN_RUN, target = 35L, rewardCoins = 15L, rewardBlood = 3L),
        ),
        listOf(
            DailyChallengeTemplate(DailyChallengeType.COLLECT_COINS, target = 60L, rewardCoins = 5L, rewardBlood = 1L),
            DailyChallengeTemplate(DailyChallengeType.RESCUE_FRIENDS, target = 4L, rewardCoins = 10L, rewardBlood = 2L),
            DailyChallengeTemplate(DailyChallengeType.BEST_COMBO, target = 6L, rewardCoins = 15L, rewardBlood = 3L),
        ),
    )

    private data class DailyChallengeTemplate(
        val type: DailyChallengeType,
        val target: Long,
        val rewardCoins: Long,
        val rewardBlood: Long,
    )

    private fun epochDayIndex(dayKey: String): Int {
        val parts = dayKey.split("-")
        if (parts.size == 3) {
            val y = parts[0].toIntOrNull()
            val m = parts[1].toIntOrNull()
            val d = parts[2].toIntOrNull()
            if (y != null && m != null && d != null) {
                val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                    clear()
                    set(y, m - 1, d, 12, 0, 0)
                }
                val days = cal.timeInMillis / 86_400_000L
                return ((days % dailyBlocks.size) + dailyBlocks.size).toInt() % dailyBlocks.size
            }
        }
        return abs(dayKey.hashCode()) % dailyBlocks.size
    }

    /** Returns the primary daily quest (slot q0) for backward compatibility. */
    fun challengeForDay(dayKey: String = BoostCalendar.todayKey()): DailyChallengeDef =
        challengesForDay(dayKey).first()

    /** Returns 3 distinct daily quests that strictly change to 3 different objectives each day. */
    fun challengesForDay(dayKey: String = BoostCalendar.todayKey()): List<DailyChallengeDef> {
        val block = dailyBlocks[epochDayIndex(dayKey)]
        return block.mapIndexed { idx, tpl ->
            DailyChallengeDef(
                dayKey = dayKey,
                type = tpl.type,
                target = tpl.target,
                rewardCoins = tpl.rewardCoins,
                rewardBlood = tpl.rewardBlood,
                slotKey = "q$idx",
            )
        }
    }

    fun progressForQuest(
        profile: UserProfile,
        quest: DailyChallengeDef,
        today: String = BoostCalendar.todayKey(),
    ): Long {
        if (profile.dailyChallengeDay != today) return 0L
        val fromMap = profile.dailyQuestProgressMap[quest.slotKey]
        if (fromMap != null) return fromMap.coerceAtLeast(0L)
        return if (quest.slotKey == "q0") profile.dailyChallengeProgress.coerceAtLeast(0L) else 0L
    }

    fun isQuestClaimed(
        profile: UserProfile,
        quest: DailyChallengeDef,
        today: String = BoostCalendar.todayKey(),
    ): Boolean {
        if (quest.slotKey == "q0" && profile.dailyChallengeClaimedDay == today) return true
        if (profile.dailyChallengeDay != today) return false
        return quest.slotKey in profile.dailyQuestClaimedIds
    }

    fun isQuestCompleted(
        profile: UserProfile,
        quest: DailyChallengeDef,
        today: String = BoostCalendar.todayKey(),
    ): Boolean = progressForQuest(profile, quest, today) >= quest.target

    fun canClaimQuest(
        profile: UserProfile,
        quest: DailyChallengeDef,
        today: String = BoostCalendar.todayKey(),
    ): Boolean = !isQuestClaimed(profile, quest, today) && isQuestCompleted(profile, quest, today)

    fun nextProgressMap(
        profile: UserProfile,
        runScore: Long,
        runBlood: Long,
        runBatFriends: Long = 0L,
        runBestCombo: Long = 0L,
        runDragonsSurvived: Long = 0L,
        runInversions: Long = 0L,
        runDistance: Long = 0L,
        today: String = BoostCalendar.todayKey(),
    ): Map<String, Long> {
        val quests = challengesForDay(today)
        return quests.associate { quest ->
            val base = progressForQuest(profile, quest, today)
            val updated = when (quest.type) {
                DailyChallengeType.SCORE_IN_RUN -> maxOf(base, runScore.coerceAtLeast(0L))
                DailyChallengeType.COLLECT_COINS -> base + runScore.coerceAtLeast(0L)
                DailyChallengeType.COLLECT_BLOOD -> base + runBlood.coerceAtLeast(0L)
                DailyChallengeType.GRAVITY_FLIPS -> base + runInversions.coerceAtLeast(0L)
                DailyChallengeType.RESCUE_FRIENDS -> base + runBatFriends.coerceAtLeast(0L)
                DailyChallengeType.SURVIVE_DRAGONS -> base + runDragonsSurvived.coerceAtLeast(0L)
                DailyChallengeType.BEST_COMBO -> maxOf(base, runBestCombo.coerceAtLeast(0L))
                DailyChallengeType.FLY_DISTANCE -> base + runDistance.coerceAtLeast(0L)
            }
            quest.slotKey to updated.coerceIn(0L, minOf(100_000L, quest.target * 10L))
        }
    }

    // Legacy slot-0 helpers preserved for backward compatibility
    fun currentProgress(profile: UserProfile, today: String = BoostCalendar.todayKey()): Long =
        progressForQuest(profile, challengeForDay(today), today)

    fun isClaimed(profile: UserProfile, today: String = BoostCalendar.todayKey()): Boolean =
        isQuestClaimed(profile, challengeForDay(today), today)

    fun isCompleted(profile: UserProfile, today: String = BoostCalendar.todayKey()): Boolean =
        isQuestCompleted(profile, challengeForDay(today), today)

    fun canClaim(profile: UserProfile, today: String = BoostCalendar.todayKey()): Boolean =
        canClaimQuest(profile, challengeForDay(today), today)

    fun nextProgress(
        profile: UserProfile,
        runScore: Long,
        runBlood: Long,
        runInversions: Long,
        today: String = BoostCalendar.todayKey(),
    ): Long = nextProgressMap(
        profile = profile,
        runScore = runScore,
        runBlood = runBlood,
        runInversions = runInversions,
        today = today,
    )["q0"] ?: 0L

    /** Formats remaining time until local midnight reset as HH:MM:SS. */
    fun formatCountdownToMidnight(nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val diffSec = ((cal.timeInMillis - nowMillis) / 1000L).coerceAtLeast(0L)
        val hours = diffSec / 3600L
        val minutes = (diffSec % 3600L) / 60L
        val seconds = diffSec % 60L
        return String.format(Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
    }
}
