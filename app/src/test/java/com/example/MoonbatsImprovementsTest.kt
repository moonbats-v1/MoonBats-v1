package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.DailyChallengeSystem
import com.example.data.DailyChallengeType
import com.example.data.GuestProfileStore
import com.example.data.PendingRun
import com.example.data.PendingRunSyncQueue
import com.example.data.SyncStatus
import com.example.data.UserProfile
import com.example.game.GameEngine
import com.example.game.GamePhase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MoonbatsImprovementsTest {

    @Test
    fun dailyChallenge_rotatesDeterministicallyAndResetsAcrossDays() {
        val dayA = "2026-12-27"
        val dayB = "2026-12-28"
        val defA1 = DailyChallengeSystem.challengeForDay(dayA)
        val defA2 = DailyChallengeSystem.challengeForDay(dayA)
        assertEquals(defA1, defA2)

        val baseProfile = UserProfile(
            dailyChallengeDay = dayA,
            dailyChallengeProgress = defA1.target,
            dailyChallengeClaimedDay = "",
        )
        assertTrue(DailyChallengeSystem.isCompleted(baseProfile, dayA))
        assertTrue(DailyChallengeSystem.canClaim(baseProfile, dayA))

        // Next day resets progress cleanly
        assertEquals(0L, DailyChallengeSystem.currentProgress(baseProfile, dayB))
        assertFalse(DailyChallengeSystem.isClaimed(baseProfile, dayB))

        // Already claimed today blocks double-claim
        val claimedProfile = baseProfile.copy(dailyChallengeClaimedDay = dayA)
        assertFalse(DailyChallengeSystem.canClaim(claimedProfile, dayA))

        // Consecutive days must yield 3 strictly different quest types
        val days = listOf("2026-12-27", "2026-12-28", "2026-12-29", "2026-12-30", "2026-12-31")
        for (i in 0 until days.lastIndex) {
            val todayTypes = DailyChallengeSystem.challengesForDay(days[i]).map { it.type }.toSet()
            val tomorrowTypes = DailyChallengeSystem.challengesForDay(days[i + 1]).map { it.type }.toSet()
            assertEquals(3, todayTypes.size)
            assertEquals(3, tomorrowTypes.size)
            assertTrue(
                "Expected disjoint quests between ${days[i]} and ${days[i + 1]}",
                todayTypes.intersect(tomorrowTypes).isEmpty(),
            )
            val todayQuests = DailyChallengeSystem.challengesForDay(days[i])
            assertEquals(5L, todayQuests[0].rewardCoins)
            assertEquals(1L, todayQuests[0].rewardBlood)
            assertEquals(10L, todayQuests[1].rewardCoins)
            assertEquals(2L, todayQuests[1].rewardBlood)
            assertEquals(15L, todayQuests[2].rewardCoins)
            assertEquals(3L, todayQuests[2].rewardBlood)
        }
    }

    @Test
    fun dailyChallenge_nextProgressMatchesObjectiveType() {
        val day = "2026-12-27"
        val def = DailyChallengeSystem.challengeForDay(day)
        val start = UserProfile(dailyChallengeDay = day, dailyChallengeProgress = 3L)
        val quests = DailyChallengeSystem.challengesForDay(day)
        assertEquals(3, quests.size)
        assertEquals(3, quests.map { it.type }.toSet().size)
        val next = DailyChallengeSystem.nextProgressMap(
            profile = start,
            runScore = 10L,
            runBlood = 4L,
            runBatFriends = 2L,
            runBestCombo = 5L,
            runDragonsSurvived = 1L,
            runInversions = 2L,
            runDistance = 300L,
            today = day,
        )["q0"] ?: 0L
        when (def.type) {
            DailyChallengeType.SCORE_IN_RUN -> assertEquals(10L, next)
            DailyChallengeType.COLLECT_COINS -> assertEquals(13L, next)
            DailyChallengeType.COLLECT_BLOOD -> assertEquals(7L, next)
            DailyChallengeType.GRAVITY_FLIPS -> assertEquals(5L, next)
            DailyChallengeType.RESCUE_FRIENDS -> assertEquals(5L, next)
            DailyChallengeType.SURVIVE_DRAGONS -> assertEquals(4L, next)
            DailyChallengeType.BEST_COMBO -> assertEquals(5L, next)
            DailyChallengeType.FLY_DISTANCE -> assertEquals(303L, next)
        }
    }

    @Test
    fun pendingRunSyncQueue_deduplicatesTracksAttemptsAndRecoversDraft() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val queue = PendingRunSyncQueue(ctx)
        val uid = "user_sync_test"

        val run1 = PendingRun(
            runId = "run_unique_1",
            userId = uid,
            score = 42L,
            blood = 5L,
            batFriends = 1L,
            bestCombo = 3L,
            dragonsSurvived = 0L,
            inversions = 1L,
            distance = 400L,
        )
        queue.enqueue(run1)
        // Duplicate runId must not double-enqueue
        queue.enqueue(run1.copy(score = 999L))
        assertEquals(1, queue.count(uid))
        assertEquals(42L, queue.getPending(uid).first().score)

        queue.markAttempt(uid, "run_unique_1")
        assertEquals(1, queue.getPending(uid).first().attempts)

        // Draft save/load/clear
        val draft = run1.copy(runId = "run_draft_2", score = 88L)
        queue.saveDraftGameOver(draft)
        val loaded = queue.loadDraftGameOver(uid)
        assertNotNull(loaded)
        assertEquals("run_draft_2", loaded?.runId)
        queue.clearDraftGameOver(uid)
        assertNull(queue.loadDraftGameOver(uid))

        queue.remove(uid, "run_unique_1")
        assertEquals(0, queue.count(uid))
    }

    @Test
    fun guestStore_preservesProgressPersistsTutorialAndPreventsDoubleClaim() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store1 = GuestProfileStore(ctx)
        val (afterRun, _, summary) = store1.recordCompletedRun(
            score = 120L,
            blood = 15L,
            batFriends = 2L,
            bestCombo = 4L,
            dragonsSurvived = 1L,
            inversions = 6L,
            distance = 900L,
        )
        assertTrue(summary.runId.startsWith("run_"))
        assertEquals(SyncStatus.LOCAL_ONLY, summary.syncStatus)

        // Re-initializing GuestProfileStore must NEVER wipe existing player data
        val store2 = GuestProfileStore(ctx)
        val reloaded = store2.loadProfile()
        assertEquals(afterRun.highScore, reloaded.highScore)
        assertEquals(afterRun.totalBlood, reloaded.totalBlood)

        // Tutorial persistence
        assertFalse(store2.isTutorialCompleted(GuestProfileStore.GUEST_UID))
        store2.setTutorialCompleted(true, GuestProfileStore.GUEST_UID)
        assertTrue(store2.isTutorialCompleted(GuestProfileStore.GUEST_UID))

        // Daily challenge single-claim check
        val today = "2026-12-27"
        val def = DailyChallengeSystem.challengeForDay(today)
        val ready = reloaded.copy(
            dailyChallengeDay = today,
            dailyChallengeProgress = def.target,
            dailyChallengeClaimedDay = "",
        )
        val claimedOnce = store2.claimDailyChallenge(ready, today)
        assertNotNull(claimedOnce)
        assertEquals(ready.coins + def.rewardCoins, claimedOnce?.coins)
        assertEquals(ready.totalBlood + def.rewardBlood, claimedOnce?.totalBlood)
        // Second claim same day must return null
        assertNull(store2.claimDailyChallenge(claimedOnce!!, today))
    }

    @Test
    fun gameEngine_pausePreventsBackgroundSimulation() {
        val engine = GameEngine()
        engine.reset()
        engine.onTap()
        assertEquals(GamePhase.PLAYING, engine.phase)
        engine.step(0.016f)
        val beforePause = engine.snapshot()

        engine.pause()
        assertEquals(GamePhase.PAUSED, engine.phase)
        repeat(30) { engine.step(0.033f) }
        val afterPausedSteps = engine.snapshot()
        assertEquals(beforePause.distance, afterPausedSteps.distance)
        assertEquals(beforePause.score, afterPausedSteps.score)
        assertEquals(GamePhase.PAUSED, afterPausedSteps.phase)

        engine.resume()
        assertEquals(GamePhase.PLAYING, engine.phase)
    }

    @Test
    fun gameEngine_piranhaPlantTestSpawnsPast2200mAndStopsSpiders() {
        val engine = GameEngine()
        engine.preparePiranhaPlantTest()
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertTrue(engine.distanceMeters >= GameEngine.PIRANHA_PLANT_DISTANCE)
        assertTrue("Expected an active Piranha Plant", engine.piranhaPlants.isNotEmpty())
        assertTrue("Expected no ceiling spiders at 2200m+", engine.caveSpiders.isEmpty())

        // Stepping past 2200m should never spawn new ceiling spiders
        repeat(120) {
            engine.step(0.033f)
        }
        assertTrue("Ceiling spiders must stay disabled past 2200m", engine.caveSpiders.isEmpty())
    }

    @Test
    fun guestStore_boomSurpriseGrants50Coins10BloodAndThreeBoosts() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = GuestProfileStore(ctx)
        val boom = com.example.ui.DailyRouletteCatalog.slices.first { it.isBoomSurprise }
        assertEquals(50L, boom.coinsBonus)
        assertEquals(10L, boom.bloodBonus)
        assertEquals(
            listOf(
                com.example.data.BoostType.HEART,
                com.example.data.BoostType.SHIELD,
                com.example.data.BoostType.MAGNET,
            ),
            boom.extraBoostBonuses,
        )

        val base = UserProfile(
            coins = 10L,
            totalBlood = 5L,
            extraLives = 0,
            shieldCharges = 1,
            magnetLevel = 2,
            lastRouletteDay = "",
        )
        val updated = store.claimDailyRoulette(
            current = base,
            coinsBonus = boom.coinsBonus,
            bloodBonus = boom.bloodBonus,
            boostBonus = boom.boostBonus,
            extraBoostBonuses = boom.extraBoostBonuses,
            today = "2026-12-28",
        )
        assertEquals(60L, updated.coins)
        assertEquals(15L, updated.totalBlood)
        assertEquals(1, updated.extraLives)
        assertEquals(2, updated.shieldCharges)
        assertEquals(3, updated.magnetLevel)
    }

    @Test
    fun activityHistoryStore_persistsDeduplicatesAndFiltersToday() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = com.example.data.ActivityHistoryStore(ctx)
        val uid = "history_test_user"
        val now = System.currentTimeMillis()
        val yesterday = now - 24L * 60L * 60L * 1000L

        store.record(
            userId = uid,
            type = com.example.data.ActivityType.QUEST_ACHIEVED,
            title = "Quest Achieved: Fly 500m",
            detail = "+25 Coins • +5 Blood",
            timestampMillis = now,
            id = "q_1",
        )
        // Duplicate ID must be ignored
        store.record(
            userId = uid,
            type = com.example.data.ActivityType.QUEST_ACHIEVED,
            title = "Duplicate",
            detail = "",
            timestampMillis = now,
            id = "q_1",
        )
        store.record(
            userId = uid,
            type = com.example.data.ActivityType.SKIN_UNLOCKED,
            title = "Bat Skin Unlocked: Crimson",
            detail = "Blood Aura",
            timestampMillis = yesterday,
            id = "s_1",
        )
        store.record(
            userId = uid,
            type = com.example.data.ActivityType.FLIGHT_PLAYED,
            title = "Flight Played",
            detail = "Score 88 • 640m • +12 Blood",
            timestampMillis = now,
            id = "f_1",
        )

        val all = store.loadAll(uid)
        assertEquals(3, all.size)
        val today = store.loadToday(uid, now)
        assertEquals(2, today.size)
        assertTrue(today.all { it.id != "s_1" })
        assertTrue(all.first().formattedDateTime().contains(":"))
    }

    @Test
    fun weeklyLeaderboard_scoresAllSevenMetricsAndResetsToZeroEachWeek() {
        val thisWeek = "2026-W53"
        val lastWeek = "2026-W52"

        val entry = com.example.data.LeaderboardEntry(
            userId = "u1",
            playerName = "AlphaBat",
            bestScore = 900L,
            totalBlood = 500L,
            totalBatFriends = 40L,
            level = 12,
            weekKey = thisWeek,
            weeklyGamesPlayed = 3L,
            weeklyHighScore = 100L,
            weeklyCoins = 120L,
            weeklyBlood = 10L,
            weeklyBatFriends = 2L,
            weeklySkinsUnlocked = 1L,
            weeklyQuestsAchieved = 2L,
            weeklyLevel = 4,
        )

        // All 7 weekly metrics contribute: 3*10 + 100 + 120 + 10*5 + 2*15 + 1*100 + 2*50 = 530
        assertEquals(530L, entry.weeklyPoints(thisWeek))
        assertEquals(10L, entry.displayBlood(thisWeek))
        assertEquals(4, entry.displayLevel(thisWeek))
        assertEquals(2L, entry.displayBatFriends(thisWeek))

        // On a new week, all leaderboard values and composite score reset to zero
        val nextWeek = "2027-W01"
        assertEquals(0L, entry.weeklyPoints(nextWeek))
        assertEquals(0L, entry.displayBlood(nextWeek))
        assertEquals(0, entry.displayLevel(nextWeek))
        assertEquals(0L, entry.displayBatFriends(nextWeek))
        assertEquals(0L, entry.displayBestScore(nextWeek))
        assertEquals(0L, entry.displayGamesPlayed(nextWeek))

        // Stale entry from lastWeek also resets to zero in thisWeek
        val stale = entry.copy(weekKey = lastWeek)
        assertEquals(0L, stale.weeklyPoints(thisWeek))
        assertEquals(0L, stale.displayBlood(thisWeek))
        assertEquals(0, stale.displayLevel(thisWeek))
        assertEquals(0L, stale.displayBatFriends(thisWeek))

        // Changing each single metric changes weeklyPoints
        val zero = com.example.data.LeaderboardEntry(weekKey = thisWeek)
        assertTrue(zero.copy(weeklyGamesPlayed = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklyHighScore = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklyCoins = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklyBlood = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklyBatFriends = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklySkinsUnlocked = 1L).weeklyPoints(thisWeek) > 0L)
        assertTrue(zero.copy(weeklyQuestsAchieved = 1L).weeklyPoints(thisWeek) > 0L)

        // ISO week key changes across Monday UTC boundary
        val sundayUtc = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, java.util.Calendar.DECEMBER, 27, 23, 59, 0)
        }.timeInMillis
        val mondayUtc = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, java.util.Calendar.DECEMBER, 28, 0, 1, 0)
        }.timeInMillis
        assertEquals("2026-W52", com.example.data.WeekCalendar.currentWeekKey(sundayUtc))
        assertEquals("2026-W53", com.example.data.WeekCalendar.currentWeekKey(mondayUtc))

        // GuestProfileStore tracks weekly stats and returns zeros for a different week
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val store = GuestProfileStore(ctx)
        store.recordCompletedRun(
            score = 50L,
            blood = 8L,
            batFriends = 1L,
            bestCombo = 2L,
            dragonsSurvived = 0L,
            inversions = 1L,
            distance = 300L,
        )
        val currentStats = store.loadWeeklyStats()
        assertTrue(currentStats.gamesPlayed >= 1L)
        assertTrue(currentStats.highScore >= 50L)
        assertTrue(currentStats.blood >= 8L)
        assertTrue(currentStats.batFriends >= 1L)
        val futureWeekStats = store.loadWeeklyStats("2099-W01")
        assertEquals(0L, futureWeekStats.gamesPlayed)
        assertEquals(0L, futureWeekStats.highScore)
        assertEquals(0L, futureWeekStats.coins)
        assertEquals(0L, futureWeekStats.blood)
        assertEquals(0L, futureWeekStats.batFriends)
        assertEquals(0L, futureWeekStats.skinsUnlocked)
        assertEquals(0L, futureWeekStats.questsAchieved)
        assertEquals(0, futureWeekStats.weeklyLevel)
    }
}
