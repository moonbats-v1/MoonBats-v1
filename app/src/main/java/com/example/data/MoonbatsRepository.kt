package com.example.data

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class MoonbatsRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun sanitizeAlias(raw: String?): String {
        val cleaned = raw
            ?.substringBefore('@')
            ?.replace(Regex("[^a-zA-Z0-9 _-]"), "")
            ?.trim()
            ?.take(28)
            .orEmpty()
        return cleaned.ifBlank { "NightWing" }
    }

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                },
        )
    }

    fun observeRecentRuns(userId: String, limitCount: Long = 10): Flow<List<GameRun>> = flow {
        val path = "users/$userId/runs"
        emitAll(
            db.collection("users").document(userId).collection("runs")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(limitCount)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        GameRun::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeLeaderboard(userId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboards"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "PUBLIC")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeOpenChallenges(userId: String): Flow<List<BloodChallenge>> = flow {
        val path = "challenges"
        emitAll(
            db.collection(path)
                .whereEqualTo("status", "OPEN")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BloodChallenge::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    fun observeMyChallenges(userId: String): Flow<List<BloodChallenge>> = flow {
        val path = "challenges"
        emitAll(
            db.collection(path)
                .whereArrayContains("participantUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        BloodChallenge::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == userId) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                },
        )
    }

    suspend fun ensureProfileExists(userId: String, rawDisplayName: String?): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val snap = userRef.get().await()
            val profile = if (snap.exists()) {
                val parsed = snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    ?: throw IllegalStateException("Profile could not be deserialized")
                val hasCoins = snap.contains("coins")
                val safeUnlocked = (parsed.unlockedSkins + BatSkin.OBSIDIAN.name).distinct()
                parsed.copy(
                    coins = if (hasCoins) parsed.coins else parsed.highScore,
                    unlockedSkins = safeUnlocked,
                )
            } else {
                val safeName = sanitizeAlias(rawDisplayName)
            val payload = mapOf(
                    "userId" to uid,
                    "displayName" to safeName,
                    "highScore" to 0L,
                    "totalBlood" to 0L,
                    "totalBatFriends" to 0L,
                    "totalRuns" to 0L,
                    "bestCombo" to 0L,
                    "dragonsSurvived" to 0L,
                    "inversionsSurvived" to 0L,
                    "totalDistance" to 0L,
                    "unlockedAchievementIds" to emptyList<String>(),
                    "soundEnabled" to true,
                    "effectsEnabled" to true,
                    "selectedSkin" to BatSkin.OBSIDIAN.name,
                    "coins" to 0L,
                    "unlockedSkins" to listOf(BatSkin.OBSIDIAN.name),
                    "extraLives" to 0,
                    "shieldCharges" to 0,
                    "magnetLevel" to 0,
                    "doubleScoreLevel" to 0,
                    "boostLastPurchased" to emptyMap<String, String>(),
                    "boostLastUsed" to emptyMap<String, String>(),
                    "boostDay" to "",
                    "boostPurchasedToday" to emptyMap<String, Long>(),
                    "boostUsedToday" to emptyMap<String, Long>(),
                    "lastRouletteDay" to "",
                    "languageCode" to "en",
                    "avatarPreset" to "angel_bat",
                    "dailyChallengeDay" to "",
                    "dailyChallengeProgress" to 0L,
                    "dailyChallengeClaimedDay" to "",
                    "dailyQuestProgressMap" to emptyMap<String, Long>(),
                    "dailyQuestClaimedIds" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                userRef.set(payload).await()
                UserProfile(uid = uid, userId = uid, displayName = safeName, avatarPreset = "angel_bat")
            }
            Result.success(profile)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /** Explicit fresh-game reset (never invoked automatically on launch). */
    suspend fun resetPlayerData(userId: String, currentDisplayName: String): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeName = sanitizeAlias(currentDisplayName)
            val userRef = db.collection("users").document(uid)
            val payload = mapOf(
                "userId" to uid,
                "displayName" to safeName,
                "highScore" to 0L,
                "totalBlood" to 0L,
                "totalBatFriends" to 0L,
                "totalRuns" to 0L,
                "bestCombo" to 0L,
                "dragonsSurvived" to 0L,
                "inversionsSurvived" to 0L,
                "totalDistance" to 0L,
                "unlockedAchievementIds" to emptyList<String>(),
                "soundEnabled" to true,
                "effectsEnabled" to true,
                "selectedSkin" to BatSkin.OBSIDIAN.name,
                "coins" to 0L,
                "unlockedSkins" to listOf(BatSkin.OBSIDIAN.name),
                "extraLives" to 0,
                "shieldCharges" to 0,
                "magnetLevel" to 0,
                "doubleScoreLevel" to 0,
                "boostLastPurchased" to emptyMap<String, String>(),
                "boostLastUsed" to emptyMap<String, String>(),
                "boostDay" to "",
                "boostPurchasedToday" to emptyMap<String, Long>(),
                "boostUsedToday" to emptyMap<String, Long>(),
                "lastRouletteDay" to "",
                "languageCode" to "en",
                "avatarPreset" to "angel_bat",
                "dailyChallengeDay" to "",
                "dailyChallengeProgress" to 0L,
                "dailyChallengeClaimedDay" to "",
                "dailyQuestProgressMap" to emptyMap<String, Long>(),
                "dailyQuestClaimedIds" to emptyList<String>(),
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            userRef.update(payload).await()
            runCatching {
                val oldRuns = userRef.collection("runs").get().await()
                oldRuns.documents.forEach { doc ->
                    runCatching { doc.reference.delete().await() }
                }
            }
            runCatching {
                db.collection("leaderboards").document(uid).delete().await()
            }
            runCatching {
                val myChallenges = db.collection("challenges")
                    .whereArrayContains("participantUids", uid)
                    .get()
                    .await()
                myChallenges.documents.forEach { doc ->
                    if (doc.getString("creatorId") == uid && doc.getString("status") == "OPEN") {
                        runCatching { doc.reference.delete().await() }
                    }
                }
            }
            Result.success(UserProfile(uid = uid, userId = uid, displayName = safeName, avatarPreset = "angel_bat"))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncLeaderboardEntry(
        uid: String,
        playerName: String,
        bestScore: Long,
        totalBlood: Long,
        totalBatFriends: Long,
        skin: String,
        avatarPreset: String,
        level: Int,
        onlyIfExists: Boolean = false,
        weekKey: String = WeekCalendar.currentWeekKey(),
        addGamesPlayed: Long = 0L,
        runScoreForWeeklyHigh: Long = 0L,
        addWeeklyCoins: Long = 0L,
        addWeeklyBlood: Long = 0L,
        addWeeklyBatFriends: Long = 0L,
        addWeeklySkinsUnlocked: Long = 0L,
        addWeeklyQuestsAchieved: Long = 0L,
    ) {
        val lbRef = db.collection("leaderboards").document(uid)
        val snap = lbRef.get().await()
        if (onlyIfExists && !snap.exists()) return
        val safeName = playerName.trim().take(30).ifBlank { "NightWing" }
        val safeSkin = BatSkin.fromNameSafe(skin).name
        val safeAvatar = avatarPreset.trim().take(32)
        val safeLevel = level.coerceIn(LevelSystem.MIN_LEVEL, LevelSystem.MAX_LEVEL)

        val existingWeekKey = if (snap.exists()) snap.getString("weekKey").orEmpty() else ""
        val sameWeek = snap.exists() && existingWeekKey == weekKey
        val isWeekRollover = snap.exists() && existingWeekKey.isNotBlank() && existingWeekKey != weekKey
        val baseGames = if (sameWeek) (snap.getLong("weeklyGamesPlayed") ?: 0L).coerceAtLeast(0L) else 0L
        val baseHigh = if (sameWeek) (snap.getLong("weeklyHighScore") ?: 0L).coerceAtLeast(0L) else 0L
        val baseCoins = if (sameWeek) (snap.getLong("weeklyCoins") ?: 0L).coerceAtLeast(0L) else 0L
        val baseBlood = if (sameWeek) (snap.getLong("weeklyBlood") ?: 0L).coerceAtLeast(0L) else 0L
        val baseFriends = if (sameWeek) (snap.getLong("weeklyBatFriends") ?: 0L).coerceAtLeast(0L) else 0L
        val baseSkins = if (sameWeek) (snap.getLong("weeklySkinsUnlocked") ?: 0L).coerceAtLeast(0L) else 0L
        val baseQuests = if (sameWeek) (snap.getLong("weeklyQuestsAchieved") ?: 0L).coerceAtLeast(0L) else 0L

        val prevWeekKeyToSave = if (isWeekRollover) {
            existingWeekKey.take(16)
        } else if (snap.exists()) {
            snap.getString("prevWeekKey").orEmpty().take(16)
        } else {
            ""
        }
        val prevWeekPointsToSave = if (isWeekRollover) {
            WeekCalendar.computeWeeklyPoints(
                weeklyGamesPlayed = snap.getLong("weeklyGamesPlayed") ?: 0L,
                weeklyHighScore = snap.getLong("weeklyHighScore") ?: 0L,
                weeklyCoins = snap.getLong("weeklyCoins") ?: 0L,
                weeklyBlood = snap.getLong("weeklyBlood") ?: 0L,
                weeklyBatFriends = snap.getLong("weeklyBatFriends") ?: 0L,
                weeklySkinsUnlocked = snap.getLong("weeklySkinsUnlocked") ?: 0L,
                weeklyQuestsAchieved = snap.getLong("weeklyQuestsAchieved") ?: 0L,
            )
        } else if (snap.exists()) {
            (snap.getLong("prevWeekPoints") ?: 0L).coerceIn(0L, 1_000_000_000L)
        } else {
            0L
        }
        val prevWeekBestScoreToSave = if (isWeekRollover) {
            (snap.getLong("weeklyHighScore") ?: 0L).coerceIn(0L, 10_000_000L)
        } else if (snap.exists()) {
            (snap.getLong("prevWeekBestScore") ?: 0L).coerceIn(0L, 10_000_000L)
        } else {
            0L
        }
        val prevWeekBloodToSave = if (isWeekRollover) {
            (snap.getLong("weeklyBlood") ?: 0L).coerceIn(0L, 10_000_000L)
        } else if (snap.exists()) {
            (snap.getLong("prevWeekBlood") ?: 0L).coerceIn(0L, 10_000_000L)
        } else {
            0L
        }
        val prevWeekBatFriendsToSave = if (isWeekRollover) {
            (snap.getLong("weeklyBatFriends") ?: 0L).coerceIn(0L, 1_000_000L)
        } else if (snap.exists()) {
            (snap.getLong("prevWeekBatFriends") ?: 0L).coerceIn(0L, 1_000_000L)
        } else {
            0L
        }

        val nextGames = (baseGames + addGamesPlayed.coerceAtLeast(0L)).coerceIn(0L, 1_000_000L)
        val nextHigh = maxOf(baseHigh, runScoreForWeeklyHigh.coerceAtLeast(0L)).coerceIn(0L, 10_000_000L)
        val nextCoins = (baseCoins + addWeeklyCoins.coerceAtLeast(0L)).coerceIn(0L, 100_000_000L)
        val nextBlood = (baseBlood + addWeeklyBlood.coerceAtLeast(0L)).coerceIn(0L, 10_000_000L)
        val nextFriends = (baseFriends + addWeeklyBatFriends.coerceAtLeast(0L)).coerceIn(0L, 1_000_000L)
        val nextSkins = (baseSkins + addWeeklySkinsUnlocked.coerceAtLeast(0L)).coerceIn(0L, 1_000L)
        val nextQuests = (baseQuests + addWeeklyQuestsAchieved.coerceAtLeast(0L)).coerceIn(0L, 1_000L)
        val nextWeeklyLevel = WeekCalendar.computeWeeklyLevel(
            weeklyHighScore = nextHigh,
            weeklyBlood = nextBlood,
            weeklyBatFriends = nextFriends,
            weeklyGamesPlayed = nextGames,
            weeklyCoins = nextCoins,
            weeklySkinsUnlocked = nextSkins,
            weeklyQuestsAchieved = nextQuests,
        ).coerceIn(0, 500)

        if (snap.exists()) {
            val existingBest = snap.getLong("bestScore") ?: 0L
            lbRef.update(
                mapOf(
                    "playerName" to safeName,
                    "bestScore" to maxOf(existingBest, bestScore).coerceIn(0L, 10_000_000L),
                    "totalBlood" to totalBlood.coerceIn(0L, 10_000_000L),
                    "totalBatFriends" to totalBatFriends.coerceIn(0L, 1_000_000L),
                    "skin" to safeSkin,
                    "avatarPreset" to safeAvatar,
                    "level" to safeLevel,
                    "weekKey" to weekKey.take(16),
                    "weeklyGamesPlayed" to nextGames,
                    "weeklyHighScore" to nextHigh,
                    "weeklyCoins" to nextCoins,
                    "weeklyBlood" to nextBlood,
                    "weeklyBatFriends" to nextFriends,
                    "weeklySkinsUnlocked" to nextSkins,
                    "weeklyQuestsAchieved" to nextQuests,
                    "weeklyLevel" to nextWeeklyLevel,
                    "prevWeekKey" to prevWeekKeyToSave,
                    "prevWeekPoints" to prevWeekPointsToSave,
                    "prevWeekBestScore" to prevWeekBestScoreToSave,
                    "prevWeekBlood" to prevWeekBloodToSave,
                    "prevWeekBatFriends" to prevWeekBatFriendsToSave,
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        } else {
            lbRef.set(
                mapOf(
                    "userId" to uid,
                    "playerName" to safeName,
                    "bestScore" to bestScore.coerceIn(0L, 10_000_000L),
                    "totalBlood" to totalBlood.coerceIn(0L, 10_000_000L),
                    "totalBatFriends" to totalBatFriends.coerceIn(0L, 1_000_000L),
                    "skin" to safeSkin,
                    "avatarPreset" to safeAvatar,
                    "level" to safeLevel,
                    "weekKey" to weekKey.take(16),
                    "weeklyGamesPlayed" to nextGames,
                    "weeklyHighScore" to nextHigh,
                    "weeklyCoins" to nextCoins,
                    "weeklyBlood" to nextBlood,
                    "weeklyBatFriends" to nextFriends,
                    "weeklySkinsUnlocked" to nextSkins,
                    "weeklyQuestsAchieved" to nextQuests,
                    "weeklyLevel" to nextWeeklyLevel,
                    "prevWeekKey" to "",
                    "prevWeekPoints" to 0L,
                    "prevWeekBestScore" to 0L,
                    "prevWeekBlood" to 0L,
                    "prevWeekBatFriends" to 0L,
                    "visibility" to "PUBLIC",
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()
        }
    }

    /**
     * Synchronizes the player's exact live profile snapshot (blood balance, level, bat friends,
     * best score, name, avatar, skin) to `/leaderboards/{uid}` without modifying weekly podium counters.
     */
    suspend fun syncProfileToLeaderboard(
        userId: String,
        profile: UserProfile,
    ): Result<Unit> {
        val path = "leaderboards/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val lbRef = db.collection("leaderboards").document(uid)
            val snap = lbRef.get().await()
            val safeName = profile.displayName.trim().take(30).ifBlank { "NightWing" }
            val safeSkin = BatSkin.fromNameSafe(profile.selectedSkin).name
            val safeAvatar = profile.avatarPreset.trim().take(32)
            val safeLevel = LevelSystem.progressFor(profile).level.coerceIn(LevelSystem.MIN_LEVEL, LevelSystem.MAX_LEVEL)
            val safeBlood = profile.totalBlood.coerceIn(0L, 10_000_000L)
            val safeFriends = profile.totalBatFriends.coerceIn(0L, 1_000_000L)
            val safeScore = profile.highScore.coerceIn(0L, 10_000_000L)

            if (snap.exists()) {
                val existingBest = (snap.getLong("bestScore") ?: 0L).coerceIn(0L, 10_000_000L)
                lbRef.update(
                    mapOf(
                        "playerName" to safeName,
                        "bestScore" to maxOf(existingBest, safeScore),
                        "totalBlood" to safeBlood,
                        "totalBatFriends" to safeFriends,
                        "skin" to safeSkin,
                        "avatarPreset" to safeAvatar,
                        "level" to safeLevel,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            } else {
                lbRef.set(
                    mapOf(
                        "userId" to uid,
                        "playerName" to safeName,
                        "bestScore" to safeScore,
                        "totalBlood" to safeBlood,
                        "totalBatFriends" to safeFriends,
                        "skin" to safeSkin,
                        "avatarPreset" to safeAvatar,
                        "level" to safeLevel,
                        "weekKey" to WeekCalendar.currentWeekKey().take(16),
                        "weeklyGamesPlayed" to 0L,
                        "weeklyHighScore" to 0L,
                        "weeklyCoins" to 0L,
                        "weeklyBlood" to 0L,
                        "weeklyBatFriends" to 0L,
                        "weeklySkinsUnlocked" to 0L,
                        "weeklyQuestsAchieved" to 0L,
                        "weeklyLevel" to 0,
                        "prevWeekKey" to "",
                        "prevWeekPoints" to 0L,
                        "prevWeekBestScore" to 0L,
                        "prevWeekBlood" to 0L,
                        "prevWeekBatFriends" to 0L,
                        "visibility" to "PUBLIC",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically records a completed run using [runId] as the Firestore document ID so retries
     * and offline-queue flushes never double-grant scores, Coins, Blood, achievements, or duel payouts.
     *
     * Note on server authority: Firestore security rules enforce owner isolation, schema bounds,
     * immutable runs, and atomic challenge state transitions. Full anti-cheat score verification
     * requires Firebase Cloud Functions deployed separately on the project.
     */
    suspend fun recordCompletedRun(
        userId: String,
        runId: String = PendingRun.newRunId(),
        currentProfile: UserProfile,
        score: Long,
        blood: Long,
        batFriends: Long,
        bestCombo: Long,
        dragonsSurvived: Long,
        inversions: Long,
        distance: Long,
        activeChallenge: BloodChallenge?,
        today: String = BoostCalendar.todayKey(),
    ): Result<RunSummary> {
        val safeRunId = runId.replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            .ifBlank { PendingRun.newRunId() }
        val runPath = "users/$userId/runs/$safeRunId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }

            val clampedScore = score.coerceIn(0L, 10_000_000L)
            val clampedBlood = blood.coerceIn(0L, 100_000L)
            val clampedFriends = batFriends.coerceIn(0L, 10_000L)
            val clampedCombo = bestCombo.coerceIn(0L, 10_000L)
            val clampedDragons = dragonsSurvived.coerceIn(0L, 1_000L)
            val clampedInversions = inversions.coerceIn(0L, 10_000L)
            val clampedDistance = distance.coerceIn(0L, 10_000_000L)

            val userRef = db.collection("users").document(uid)
            val runRef = userRef.collection("runs").document(safeRunId)
            val challengeRef = activeChallenge?.id?.takeIf { it.isNotBlank() }
                ?.let { db.collection("challenges").document(it) }

            data class TxResult(
                val summary: RunSummary,
                val lbName: String,
                val lbBestScore: Long,
                val lbTotalBlood: Long,
                val lbTotalFriends: Long,
                val lbSkin: String,
                val lbAvatar: String,
                val lbLevel: Int,
                val weeklyCoinsGain: Long,
                val weeklyBloodGain: Long,
                val alreadySynced: Boolean,
            )

            val txResult = db.runTransaction { tx ->
                // All reads MUST happen before any writes inside a Firestore transaction.
                val existingRunSnap = tx.get(runRef)
                val profileSnap = tx.get(userRef)
                val challengeSnap = if (challengeRef != null) tx.get(challengeRef) else null

                if (existingRunSnap.exists()) {
                    val liveProfile = profileSnap.toObject(UserProfile::class.java) ?: currentProfile
                    return@runTransaction TxResult(
                        summary = RunSummary(
                            score = clampedScore,
                            blood = clampedBlood,
                            batFriends = clampedFriends,
                            bestCombo = clampedCombo,
                            dragonsSurvived = clampedDragons,
                            inversions = clampedInversions,
                            distance = clampedDistance,
                            isNewBest = false,
                            newlyUnlocked = emptyList(),
                            bonusBloodFromAchievements = 0L,
                            challengeId = activeChallenge?.id,
                            challengeWon = null,
                            challengeWager = activeChallenge?.wagerBlood ?: 0L,
                            challengeOpponentName = activeChallenge?.creatorName ?: "",
                            challengeTargetScore = activeChallenge?.creatorScore ?: 0L,
                            runId = safeRunId,
                            syncStatus = SyncStatus.SYNCED,
                        ),
                        lbName = liveProfile.displayName,
                        lbBestScore = liveProfile.highScore,
                        lbTotalBlood = liveProfile.totalBlood,
                        lbTotalFriends = liveProfile.totalBatFriends,
                        lbSkin = liveProfile.selectedSkin,
                        lbAvatar = liveProfile.avatarPreset,
                        lbLevel = LevelSystem.progressFor(liveProfile).level,
                        weeklyCoinsGain = 0L,
                        weeklyBloodGain = 0L,
                        alreadySynced = true,
                    )
                }

                val liveProfile = profileSnap.toObject(UserProfile::class.java) ?: currentProfile

                // Atomically resolve challenge ONLY if currently ACCEPTED by this opponent.
                var challengeWon: Boolean? = null
                var challengePayoutToOpponent = 0L
                var resolvedChallengeTarget = activeChallenge?.creatorScore ?: 0L
                var resolvedChallengeWager = activeChallenge?.wagerBlood ?: 0L
                var resolvedChallengeName = activeChallenge?.creatorName ?: ""

                if (challengeRef != null && challengeSnap != null && challengeSnap.exists()) {
                    val status = challengeSnap.getString("status").orEmpty()
                    val creatorId = challengeSnap.getString("creatorId").orEmpty()
                    val opponentId = challengeSnap.getString("opponentId").orEmpty()
                    val creatorScore = challengeSnap.getLong("creatorScore") ?: 0L
                    val wager = challengeSnap.getLong("wagerBlood") ?: 0L
                    val creatorName = challengeSnap.getString("creatorName").orEmpty()

                    resolvedChallengeTarget = creatorScore
                    resolvedChallengeWager = wager
                    resolvedChallengeName = creatorName

                    if (status == "ACCEPTED" && opponentId == uid && creatorId.isNotBlank() && creatorId != uid) {
                        val won = clampedScore > creatorScore
                        val winnerId = if (won) uid else creatorId
                        challengeWon = won
                        // Winner receives the escrowed 2x pot (opponent already paid wager on accept).
                        // If creator wins, winnerClaimed stays false so creator can atomically claim 2x pot
                        // under strict owner-only /users/{creatorId} rules.
                        if (won) {
                            challengePayoutToOpponent = wager * 2L
                        }
                        tx.update(
                            challengeRef,
                            mapOf(
                                "opponentScore" to clampedScore,
                                "status" to "COMPLETED",
                                "winnerId" to winnerId,
                                "winnerClaimed" to won,
                                "updatedAt" to FieldValue.serverTimestamp(),
                            ),
                        )
                    }
                }

                val isNewBest = clampedScore > liveProfile.highScore
                val projectedHighScore = maxOf(liveProfile.highScore, clampedScore)
                val projectedBlood = (liveProfile.totalBlood + clampedBlood + challengePayoutToOpponent)
                    .coerceIn(0L, 10_000_000L)
                val projectedFriends = (liveProfile.totalBatFriends + clampedFriends)
                    .coerceIn(0L, 1_000_000L)
                val projectedRuns = (liveProfile.totalRuns + 1L).coerceIn(0L, 1_000_000L)
                val projectedCombo = maxOf(liveProfile.bestCombo, clampedCombo)
                val projectedDragons = (liveProfile.dragonsSurvived + clampedDragons)
                    .coerceIn(0L, 100_000L)
                val projectedInversions = (liveProfile.inversionsSurvived + clampedInversions)
                    .coerceIn(0L, 100_000L)
                val projectedDistance = (liveProfile.totalDistance + clampedDistance)
                    .coerceIn(0L, 100_000_000L)

                val candidateProfile = liveProfile.copy(
                    highScore = projectedHighScore,
                    totalBlood = projectedBlood,
                    totalBatFriends = projectedFriends,
                    totalRuns = projectedRuns,
                    bestCombo = projectedCombo,
                    dragonsSurvived = projectedDragons,
                    inversionsSurvived = projectedInversions,
                    totalDistance = projectedDistance,
                )

                val newlyUnlocked = AchievementsCatalog.evaluateNewUnlocks(
                    existingIds = liveProfile.unlockedAchievementIds.toSet(),
                    profileAfterRun = candidateProfile,
                    runScore = clampedScore,
                    runBlood = clampedBlood,
                    runBatFriends = clampedFriends,
                    runCombo = clampedCombo,
                    runInversions = clampedInversions,
                )
                val bonusBlood = newlyUnlocked.sumOf { it.rewardBlood.toLong() }
                val bonusCoins = newlyUnlocked.sumOf { it.rewardCoins.toLong() }
                val bonusBoosts = newlyUnlocked.mapNotNull { it.rewardBoost }
                val finalBlood = (projectedBlood + bonusBlood).coerceIn(0L, 10_000_000L)
                val finalAchievements = (liveProfile.unlockedAchievementIds + newlyUnlocked.map { it.id })
                    .distinct()
                    .take(100)
                val projectedCoins = (liveProfile.coins + clampedScore + bonusCoins)
                    .coerceIn(0L, 100_000_000L)

                var nextExtraLives = liveProfile.extraLives
                var nextShieldCharges = liveProfile.shieldCharges
                var nextMagnetLevel = liveProfile.magnetLevel
                var nextDoubleScoreLevel = liveProfile.doubleScoreLevel
                bonusBoosts.forEach { boost ->
                    when (boost) {
                        BoostType.HEART -> nextExtraLives = (nextExtraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.SHIELD -> nextShieldCharges = (nextShieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.MAGNET -> nextMagnetLevel = (nextMagnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.DOUBLE_X2 -> nextDoubleScoreLevel = (nextDoubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                    }
                }

                val nextQuestMap = DailyChallengeSystem.nextProgressMap(
                    profile = liveProfile,
                    runScore = clampedScore,
                    runBlood = clampedBlood,
                    runBatFriends = clampedFriends,
                    runBestCombo = clampedCombo,
                    runDragonsSurvived = clampedDragons,
                    runInversions = clampedInversions,
                    runDistance = clampedDistance,
                    today = today,
                )
                val nextDailyProgress = nextQuestMap["q0"] ?: 0L
                val nextClaimedIds = if (liveProfile.dailyChallengeDay == today) {
                    liveProfile.dailyQuestClaimedIds.distinct().take(6)
                } else {
                    emptyList()
                }

                tx.set(
                    runRef,
                    mapOf(
                        "userId" to uid,
                        "score" to clampedScore,
                        "blood" to clampedBlood,
                        "batFriends" to clampedFriends,
                        "bestCombo" to clampedCombo,
                        "dragonsSurvived" to clampedDragons,
                        "inversions" to clampedInversions,
                        "distance" to clampedDistance,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )

                tx.update(
                    userRef,
                    mapOf(
                        "highScore" to projectedHighScore,
                        "totalBlood" to finalBlood,
                        "totalBatFriends" to projectedFriends,
                        "totalRuns" to projectedRuns,
                        "bestCombo" to projectedCombo,
                        "dragonsSurvived" to projectedDragons,
                        "inversionsSurvived" to projectedInversions,
                        "totalDistance" to projectedDistance,
                        "unlockedAchievementIds" to finalAchievements,
                        "coins" to projectedCoins,
                        "extraLives" to nextExtraLives,
                        "shieldCharges" to nextShieldCharges,
                        "magnetLevel" to nextMagnetLevel,
                        "doubleScoreLevel" to nextDoubleScoreLevel,
                        "dailyChallengeDay" to today,
                        "dailyChallengeProgress" to nextDailyProgress,
                        "dailyQuestProgressMap" to nextQuestMap,
                        "dailyQuestClaimedIds" to nextClaimedIds,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )

                val finalLevel = LevelSystem.progressFor(
                    candidateProfile.copy(
                        totalBlood = finalBlood,
                        unlockedAchievementIds = finalAchievements,
                    ),
                ).level

                TxResult(
                    summary = RunSummary(
                        score = clampedScore,
                        blood = clampedBlood,
                        batFriends = clampedFriends,
                        bestCombo = clampedCombo,
                        dragonsSurvived = clampedDragons,
                        inversions = clampedInversions,
                        distance = clampedDistance,
                        isNewBest = isNewBest,
                        newlyUnlocked = newlyUnlocked,
                        bonusBloodFromAchievements = bonusBlood,
                        bonusCoinsFromAchievements = bonusCoins,
                        bonusBoostsFromAchievements = bonusBoosts,
                        challengeId = activeChallenge?.id,
                        challengeWon = challengeWon,
                        challengeWager = resolvedChallengeWager,
                        challengeOpponentName = resolvedChallengeName,
                        challengeTargetScore = resolvedChallengeTarget,
                        runId = safeRunId,
                        syncStatus = SyncStatus.SYNCED,
                    ),
                    lbName = liveProfile.displayName,
                    lbBestScore = projectedHighScore,
                    lbTotalBlood = finalBlood,
                    lbTotalFriends = projectedFriends,
                    lbSkin = liveProfile.selectedSkin,
                    lbAvatar = liveProfile.avatarPreset,
                    lbLevel = finalLevel,
                    weeklyCoinsGain = clampedScore + bonusCoins,
                    weeklyBloodGain = clampedBlood + bonusBlood + challengePayoutToOpponent,
                    alreadySynced = false,
                )
            }.await()

            if (!txResult.alreadySynced) {
                runCatching {
                    syncLeaderboardEntry(
                        uid = uid,
                        playerName = txResult.lbName,
                        bestScore = txResult.lbBestScore,
                        totalBlood = txResult.lbTotalBlood,
                        totalBatFriends = txResult.lbTotalFriends,
                        skin = txResult.lbSkin,
                        avatarPreset = txResult.lbAvatar,
                        level = txResult.lbLevel,
                        addGamesPlayed = 1L,
                        runScoreForWeeklyHigh = clampedScore,
                        addWeeklyCoins = txResult.weeklyCoinsGain,
                        addWeeklyBlood = txResult.weeklyBloodGain,
                        addWeeklyBatFriends = clampedFriends,
                    )
                }.onFailure { err ->
                    handleFirestoreError(err as? Exception ?: Exception(err), OperationType.WRITE, "leaderboards/$uid")
                }
            }

            Result.success(txResult.summary)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, runPath)
            Result.failure(e)
        }
    }

    /** Atomically claims a specific daily quest reward once per day inside a Firestore transaction. */
    suspend fun claimDailyQuest(
        userId: String,
        slotKey: String,
        today: String = BoostCalendar.todayKey(),
    ): Result<DailyChallengeDef> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val def = DailyChallengeSystem.challengesForDay(today)
                .firstOrNull { it.slotKey == slotKey }
                ?: throw IllegalArgumentException("Unknown quest slot: $slotKey")
            val userRef = db.collection("users").document(uid)
            val updatedProfile = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java)
                    ?: throw IllegalStateException("Profile not found")
                require(!DailyChallengeSystem.isQuestClaimed(live, def, today)) {
                    "Daily quest already claimed today!"
                }
                require(DailyChallengeSystem.isQuestCompleted(live, def, today)) {
                    "Complete this quest objective first!"
                }
                val nextCoins = (live.coins + def.rewardCoins).coerceIn(0L, 100_000_000L)
                val nextBlood = (live.totalBlood + def.rewardBlood).coerceIn(0L, 10_000_000L)
                val baseClaimed = if (live.dailyChallengeDay == today) live.dailyQuestClaimedIds else emptyList()
                val nextClaimed = (baseClaimed + def.slotKey).distinct().take(6)
                val updates = mutableMapOf<String, Any>(
                    "coins" to nextCoins,
                    "totalBlood" to nextBlood,
                    "dailyChallengeDay" to today,
                    "dailyQuestClaimedIds" to nextClaimed,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (def.slotKey == "q0") {
                    updates["dailyChallengeClaimedDay"] = today
                }
                tx.update(userRef, updates)
                live.copy(coins = nextCoins, totalBlood = nextBlood)
            }.await()
            runCatching {
                syncLeaderboardEntry(
                    uid = uid,
                    playerName = updatedProfile.displayName,
                    bestScore = updatedProfile.highScore,
                    totalBlood = updatedProfile.totalBlood,
                    totalBatFriends = updatedProfile.totalBatFriends,
                    skin = updatedProfile.selectedSkin,
                    avatarPreset = updatedProfile.avatarPreset,
                    level = LevelSystem.progressFor(updatedProfile).level,
                    addWeeklyCoins = def.rewardCoins,
                    addWeeklyBlood = def.rewardBlood,
                    addWeeklyQuestsAchieved = 1L,
                )
            }
            Result.success(def)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Atomically claims today's primary Daily Challenge reward (slot q0). */
    suspend fun claimDailyChallenge(
        userId: String,
        today: String = BoostCalendar.todayKey(),
    ): Result<DailyChallengeDef> = claimDailyQuest(userId, "q0", today)

    suspend fun updateSoundEnabled(userId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "soundEnabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateEffectsEnabled(userId: String, enabled: Boolean): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "effectsEnabled" to enabled,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLanguage(userId: String, code: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safe = if (code in listOf("en", "ar", "fr", "es", "zh")) code else "en"
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "languageCode" to safe,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateProfileInfo(
        userId: String,
        currentProfile: UserProfile,
        newName: String,
        avatarPreset: String,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanName = newName.trim().take(28).ifBlank { "NightWing" }
            val cleanAvatar = avatarPreset.trim().take(32)
            db.collection("users").document(uid)
                .update(
                    mapOf(
                        "displayName" to cleanName,
                        "avatarPreset" to cleanAvatar,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                ).await()
            runCatching {
                syncLeaderboardEntry(
                    uid = uid,
                    playerName = cleanName,
                    bestScore = currentProfile.highScore,
                    totalBlood = currentProfile.totalBlood,
                    totalBatFriends = currentProfile.totalBatFriends,
                    skin = currentProfile.selectedSkin,
                    avatarPreset = cleanAvatar,
                    level = LevelSystem.progressFor(currentProfile).level,
                    onlyIfExists = true,
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimDailyRoulette(
        userId: String,
        currentProfile: UserProfile,
        coinsBonus: Long,
        bloodBonus: Long,
        boostBonus: BoostType?,
        extraBoostBonuses: List<BoostType> = emptyList(),
        today: String = BoostCalendar.todayKey(),
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val rouletteResult = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java) ?: currentProfile
                require(!live.hasClaimedRouletteToday(today)) {
                    "Daily Roulette already claimed today!"
                }
                val safeCoinsBonus = coinsBonus.coerceIn(0L, 500L)
                val safeBloodBonus = bloodBonus.coerceIn(0L, 100L)
                val nextCoins = (live.coins + safeCoinsBonus).coerceIn(0L, 100_000_000L)
                val nextBlood = (live.totalBlood + safeBloodBonus).coerceIn(0L, 10_000_000L)
                var nextExtraLives = live.extraLives
                var nextShieldCharges = live.shieldCharges
                var nextMagnetLevel = live.magnetLevel
                var nextDoubleScoreLevel = live.doubleScoreLevel
                val allBoosts = listOfNotNull(boostBonus) + extraBoostBonuses
                allBoosts.forEach { boost ->
                    when (boost) {
                        BoostType.HEART -> nextExtraLives = (nextExtraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.SHIELD -> nextShieldCharges = (nextShieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.MAGNET -> nextMagnetLevel = (nextMagnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.DOUBLE_X2 -> nextDoubleScoreLevel = (nextDoubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                    }
                }
                val updates = mutableMapOf<String, Any>(
                    "coins" to nextCoins,
                    "totalBlood" to nextBlood,
                    "lastRouletteDay" to today,
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
                if (nextExtraLives != live.extraLives) updates["extraLives"] = nextExtraLives
                if (nextShieldCharges != live.shieldCharges) updates["shieldCharges"] = nextShieldCharges
                if (nextMagnetLevel != live.magnetLevel) updates["magnetLevel"] = nextMagnetLevel
                if (nextDoubleScoreLevel != live.doubleScoreLevel) updates["doubleScoreLevel"] = nextDoubleScoreLevel
                tx.update(userRef, updates)
                Triple(live.copy(coins = nextCoins, totalBlood = nextBlood), safeCoinsBonus, safeBloodBonus)
            }.await()
            if (rouletteResult.second > 0L || rouletteResult.third > 0L) {
                runCatching {
                    val p = rouletteResult.first
                    syncLeaderboardEntry(
                        uid = uid,
                        playerName = p.displayName,
                        bestScore = p.highScore,
                        totalBlood = p.totalBlood,
                        totalBatFriends = p.totalBatFriends,
                        skin = p.selectedSkin,
                        avatarPreset = p.avatarPreset,
                        level = LevelSystem.progressFor(p).level,
                        addWeeklyCoins = rouletteResult.second,
                        addWeeklyBlood = rouletteResult.third,
                    )
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun selectSkin(
        userId: String,
        currentProfile: UserProfile,
        skin: BatSkin,
    ): Result<Boolean> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val txRes = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java) ?: currentProfile
                val alreadyOwned = live.isSkinUnlocked(skin)
                val remainingBlood = if (alreadyOwned) {
                    live.totalBlood
                } else {
                    require(live.totalBlood >= skin.bloodCost) {
                        "Need ${skin.bloodCost} Blood to unlock ${skin.title}"
                    }
                    require(live.totalBatFriends >= skin.friendCost) {
                        "Need ${skin.friendCost} Bat Friends to unlock ${skin.title}"
                    }
                    (live.totalBlood - skin.bloodCost).coerceAtLeast(0L)
                }
                val remainingFriends = if (alreadyOwned) {
                    live.totalBatFriends
                } else {
                    (live.totalBatFriends - skin.friendCost).coerceAtLeast(0L)
                }
                val updatedSkins = (live.unlockedSkins + BatSkin.OBSIDIAN.name + skin.name)
                    .distinct()
                    .take(30)
                val candidate = live.copy(
                    selectedSkin = skin.name,
                    totalBlood = remainingBlood,
                    totalBatFriends = remainingFriends,
                    unlockedSkins = updatedSkins,
                )
                val newlyUnlocked = AchievementsCatalog.evaluateNewUnlocks(
                    existingIds = live.unlockedAchievementIds.toSet(),
                    profileAfterRun = candidate,
                    runScore = 0L,
                    runBlood = 0L,
                    runBatFriends = 0L,
                    runCombo = 0L,
                    runInversions = 0L,
                )
                val bonusBlood = newlyUnlocked.sumOf { it.rewardBlood.toLong() }
                val bonusCoins = newlyUnlocked.sumOf { it.rewardCoins.toLong() }
                val bonusBoosts = newlyUnlocked.mapNotNull { it.rewardBoost }
                val updatedAchievements = (live.unlockedAchievementIds + newlyUnlocked.map { it.id })
                    .distinct()
                    .take(100)
                val updatedBlood = (remainingBlood + bonusBlood).coerceIn(0L, 10_000_000L)
                val updatedCoins = (live.coins + bonusCoins).coerceIn(0L, 100_000_000L)
                var nextExtraLives = live.extraLives
                var nextShieldCharges = live.shieldCharges
                var nextMagnetLevel = live.magnetLevel
                var nextDoubleScoreLevel = live.doubleScoreLevel
                bonusBoosts.forEach { boost ->
                    when (boost) {
                        BoostType.HEART -> nextExtraLives = (nextExtraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.SHIELD -> nextShieldCharges = (nextShieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.MAGNET -> nextMagnetLevel = (nextMagnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.DOUBLE_X2 -> nextDoubleScoreLevel = (nextDoubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                    }
                }
                tx.update(
                    userRef,
                    mapOf(
                        "selectedSkin" to skin.name,
                        "unlockedSkins" to updatedSkins,
                        "totalBlood" to updatedBlood,
                        "totalBatFriends" to remainingFriends,
                        "coins" to updatedCoins,
                        "extraLives" to nextExtraLives,
                        "shieldCharges" to nextShieldCharges,
                        "magnetLevel" to nextMagnetLevel,
                        "doubleScoreLevel" to nextDoubleScoreLevel,
                        "unlockedAchievementIds" to updatedAchievements,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                data class SkinTxResult(
                    val purchased: Boolean,
                    val updatedBlood: Long,
                    val remainingFriends: Long,
                    val level: Int,
                    val bonusCoins: Long,
                    val bonusBlood: Long,
                )
                SkinTxResult(
                    purchased = !alreadyOwned,
                    updatedBlood = updatedBlood,
                    remainingFriends = remainingFriends,
                    level = LevelSystem.progressFor(
                        candidate.copy(
                            totalBlood = updatedBlood,
                            unlockedAchievementIds = updatedAchievements,
                        ),
                    ).level,
                    bonusCoins = bonusCoins,
                    bonusBlood = bonusBlood,
                )
            }.await()

            runCatching {
                syncLeaderboardEntry(
                    uid = uid,
                    playerName = currentProfile.displayName,
                    bestScore = currentProfile.highScore,
                    totalBlood = txRes.updatedBlood,
                    totalBatFriends = txRes.remainingFriends,
                    skin = skin.name,
                    avatarPreset = currentProfile.avatarPreset,
                    level = txRes.level,
                    onlyIfExists = !txRes.purchased,
                    addWeeklyCoins = txRes.bonusCoins,
                    addWeeklyBlood = txRes.bonusBlood,
                    addWeeklySkinsUnlocked = if (txRes.purchased) 1L else 0L,
                )
            }
            Result.success(txRes.purchased)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyBoost(
        userId: String,
        currentProfile: UserProfile,
        type: BoostType,
        today: String = BoostCalendar.todayKey(),
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java) ?: currentProfile
                val currentLevel = live.boostLevel(type)
                val boughtToday = live.purchasedCountToday(type, today)
                val usedToday = live.usedCountToday(type, today)
                require(currentLevel < UserProfile.MAX_BOOST_LEVEL) {
                    "${type.title} is already full (3/3)!"
                }
                require(usedToday < UserProfile.MAX_BOOST_LEVEL) {
                    "${type.title} max used today — come back tomorrow!"
                }
                require(boughtToday < UserProfile.MAX_BOOST_LEVEL) {
                    "${type.title} max bought today (3/3) — come back tomorrow!"
                }
                require(live.coins >= type.coinCost) {
                    "Need ${type.coinCost} Coins for ${type.title}"
                }
                val validKeys = listOf("HEART", "SHIELD", "MAGNET", "DOUBLE")
                val basePurchased = if (live.boostDay == today) {
                    live.boostPurchasedToday.filterKeys { it in validKeys }
                } else {
                    emptyMap()
                }
                val baseUsed = if (live.boostDay == today) {
                    live.boostUsedToday.filterKeys { it in validKeys }
                } else {
                    emptyMap()
                }
                val nextLevel = (currentLevel + 1).coerceIn(0, UserProfile.MAX_BOOST_LEVEL)
                val remainingCoins = (live.coins - type.coinCost).coerceIn(0L, 100_000_000L)
                val fieldName = when (type) {
                    BoostType.HEART -> "extraLives"
                    BoostType.SHIELD -> "shieldCharges"
                    BoostType.MAGNET -> "magnetLevel"
                    BoostType.DOUBLE_X2 -> "doubleScoreLevel"
                }
                val updatedPurchased = basePurchased.plus(type.id to (boughtToday + 1L))
                tx.update(
                    userRef,
                    mapOf(
                        fieldName to nextLevel,
                        "coins" to remainingCoins,
                        "boostDay" to today,
                        "boostPurchasedToday" to updatedPurchased,
                        "boostUsedToday" to baseUsed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun useBoostCharge(
        userId: String,
        currentProfile: UserProfile,
        type: BoostType,
        today: String = BoostCalendar.todayKey(),
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java) ?: currentProfile
                val currentLevel = live.boostLevel(type)
                val usedToday = live.usedCountToday(type, today)
                require(currentLevel > 0) { "No ${type.title} charges left." }
                require(usedToday < UserProfile.MAX_BOOST_LEVEL) {
                    "${type.title} max used today — come back tomorrow!"
                }
                val validKeys = listOf("HEART", "SHIELD", "MAGNET", "DOUBLE")
                val basePurchased = if (live.boostDay == today) {
                    live.boostPurchasedToday.filterKeys { it in validKeys }
                } else {
                    emptyMap()
                }
                val baseUsed = if (live.boostDay == today) {
                    live.boostUsedToday.filterKeys { it in validKeys }
                } else {
                    emptyMap()
                }
                val nextLevel = (currentLevel - 1).coerceAtLeast(0)
                val fieldName = when (type) {
                    BoostType.HEART -> "extraLives"
                    BoostType.SHIELD -> "shieldCharges"
                    BoostType.MAGNET -> "magnetLevel"
                    BoostType.DOUBLE_X2 -> "doubleScoreLevel"
                }
                val updatedUsed = baseUsed.plus(
                    type.id to (usedToday + 1L).coerceAtMost(UserProfile.MAX_BOOST_LEVEL.toLong()),
                )
                tx.update(
                    userRef,
                    mapOf(
                        fieldName to nextLevel,
                        "boostDay" to today,
                        "boostPurchasedToday" to basePurchased,
                        "boostUsedToday" to updatedUsed,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun spendForRevive(
        userId: String,
        currentProfile: UserProfile,
        useBlood: Boolean,
        cost: Long,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeCost = cost.coerceAtLeast(1L)
            val userRef = db.collection("users").document(uid)
            db.runTransaction { tx ->
                val snap = tx.get(userRef)
                val live = snap.toObject(UserProfile::class.java) ?: currentProfile
                val fieldName: String
                val nextAmount: Long
                if (useBlood) {
                    require(live.totalBlood >= safeCost) { "Not enough Blood to revive." }
                    fieldName = "totalBlood"
                    nextAmount = (live.totalBlood - safeCost).coerceIn(0L, 10_000_000L)
                } else {
                    require(live.coins >= safeCost) { "Not enough Coins to revive." }
                    fieldName = "coins"
                    nextAmount = (live.coins - safeCost).coerceIn(0L, 100_000_000L)
                }
                tx.update(
                    userRef,
                    mapOf(
                        fieldName to nextAmount,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Atomically escrows creator's Blood wager and creates an OPEN duel challenge. */
    suspend fun createChallenge(
        userId: String,
        currentProfile: UserProfile,
        targetScore: Long,
        wagerBlood: Long,
    ): Result<Unit> {
        val path = "challenges"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val safeScore = targetScore.coerceIn(1L, 10_000_000L)
            val safeWager = wagerBlood.coerceIn(5L, 250L)
            val userRef = db.collection("users").document(uid)
            val docRef = db.collection(path).document()

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val liveProfile = userSnap.toObject(UserProfile::class.java) ?: currentProfile
                require(liveProfile.totalBlood >= safeWager) {
                    "Need $safeWager Blood to post this duel."
                }
                val remainingBlood = (liveProfile.totalBlood - safeWager).coerceAtLeast(0L)
                tx.update(
                    userRef,
                    mapOf(
                        "totalBlood" to remainingBlood,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.set(
                    docRef,
                    mapOf(
                        "creatorId" to uid,
                        "creatorName" to liveProfile.displayName.take(30).ifBlank { "NightWing" },
                        "creatorScore" to safeScore,
                        "wagerBlood" to safeWager,
                        "status" to "OPEN",
                        "participantUids" to listOf(uid),
                        "winnerClaimed" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically accepts an OPEN duel challenge, deducts the opponent's Blood wager into escrow,
     * and locks the challenge status to ACCEPTED so no other player can double-accept or race it.
     */
    suspend fun acceptChallenge(
        userId: String,
        currentProfile: UserProfile,
        challengeId: String,
    ): Result<BloodChallenge> {
        val path = "challenges/$challengeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val challengeRef = db.collection("challenges").document(challengeId)

            val lockedChallenge = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val chalSnap = tx.get(challengeRef)
                require(chalSnap.exists()) { "Challenge is no longer available." }

                val status = chalSnap.getString("status").orEmpty()
                val creatorId = chalSnap.getString("creatorId").orEmpty()
                val creatorName = chalSnap.getString("creatorName").orEmpty().ifBlank { "Rival" }
                val creatorScore = chalSnap.getLong("creatorScore") ?: 0L
                val wager = chalSnap.getLong("wagerBlood") ?: 0L

                require(status == "OPEN") { "This duel was already taken by another player." }
                require(creatorId != uid) { "You cannot accept your own duel." }

                val liveProfile = userSnap.toObject(UserProfile::class.java) ?: currentProfile
                require(liveProfile.totalBlood >= wager) {
                    "Need $wager Blood to accept this duel."
                }

                val remainingBlood = (liveProfile.totalBlood - wager).coerceAtLeast(0L)
                val opponentName = liveProfile.displayName.take(30).ifBlank { "NightWing" }

                tx.update(
                    userRef,
                    mapOf(
                        "totalBlood" to remainingBlood,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    challengeRef,
                    mapOf(
                        "status" to "ACCEPTED",
                        "opponentId" to uid,
                        "opponentName" to opponentName,
                        "participantUids" to listOf(creatorId, uid),
                        "acceptedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )

                BloodChallenge(
                    id = challengeId,
                    creatorId = creatorId,
                    creatorName = creatorName,
                    creatorScore = creatorScore,
                    wagerBlood = wager,
                    status = "ACCEPTED",
                    participantUids = listOf(creatorId, uid),
                    opponentId = uid,
                    opponentName = opponentName,
                )
            }.await()
            Result.success(lockedChallenge)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Atomically claims the 2x Blood pot for a completed duel won by this user (idempotent, single payout). */
    suspend fun claimChallengeReward(
        userId: String,
        challengeId: String,
    ): Result<Long> {
        val path = "challenges/$challengeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val challengeRef = db.collection("challenges").document(challengeId)

            val payout = db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val chalSnap = tx.get(challengeRef)
                require(chalSnap.exists()) { "Challenge not found." }
                val status = chalSnap.getString("status").orEmpty()
                val winnerId = chalSnap.getString("winnerId").orEmpty()
                val alreadyClaimed = chalSnap.getBoolean("winnerClaimed") ?: false
                val wager = chalSnap.getLong("wagerBlood") ?: 0L

                if (status != "COMPLETED" || winnerId != uid || alreadyClaimed || wager <= 0L) {
                    return@runTransaction 0L
                }

                val currentBlood = userSnap.getLong("totalBlood") ?: 0L
                val reward = wager * 2L
                tx.update(
                    challengeRef,
                    mapOf(
                        "winnerClaimed" to true,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.update(
                    userRef,
                    mapOf(
                        "totalBlood" to (currentBlood + reward).coerceIn(0L, 10_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                reward
            }.await()
            Result.success(payout)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Atomically cancels an OPEN challenge owned by this creator and refunds their escrowed Blood wager. */
    suspend fun deleteOpenChallenge(userId: String, challengeId: String): Result<Unit> {
        val path = "challenges/$challengeId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val challengeRef = db.collection("challenges").document(challengeId)

            db.runTransaction { tx ->
                val userSnap = tx.get(userRef)
                val chalSnap = tx.get(challengeRef)
                require(chalSnap.exists()) { "Challenge no longer exists." }
                val creatorId = chalSnap.getString("creatorId").orEmpty()
                val status = chalSnap.getString("status").orEmpty()
                val wager = chalSnap.getLong("wagerBlood") ?: 0L
                require(creatorId == uid) { "Only the challenger can cancel this duel." }
                require(status == "OPEN") { "Cannot cancel a duel that is already in progress or completed." }

                val currentBlood = userSnap.getLong("totalBlood") ?: 0L
                tx.update(
                    userRef,
                    mapOf(
                        "totalBlood" to (currentBlood + wager).coerceIn(0L, 10_000_000L),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                tx.delete(challengeRef)
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    /**
     * Atomically awards the Player of the Week prize for [previousWeekKey] when this user placed
     * #1, #2, or #3 in the previous week's standings after the leaderboard reset to zero.
     * Guarded by lastWeeklyPrizeWeek inside a transaction so each prize is delivered exactly once.
     */
    suspend fun claimWeeklyPrizeIfEligible(
        userId: String,
        previousWeekKey: String,
        rank: Int,
    ): Result<WeeklyPrizeAward?> {
        val path = "users/$userId"
        val prize = WeeklyPrizeCatalog.forRank(rank) ?: return Result.success(null)
        if (previousWeekKey.isBlank()) return Result.success(null)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val userRef = db.collection("users").document(uid)
            val awarded = db.runTransaction { tx ->
                val snap = tx.get(userRef)
                if (!snap.exists()) return@runTransaction null
                val live = snap.toObject(UserProfile::class.java) ?: return@runTransaction null
                if (live.lastWeeklyPrizeWeek == previousWeekKey) {
                    return@runTransaction null
                }
                val updatedCoins = (live.coins + prize.coins).coerceIn(0L, 100_000_000L)
                val updatedBlood = (live.totalBlood + prize.blood).coerceIn(0L, 10_000_000L)
                var nextExtraLives = live.extraLives
                var nextShieldCharges = live.shieldCharges
                var nextMagnetLevel = live.magnetLevel
                var nextDoubleScoreLevel = live.doubleScoreLevel
                prize.boosts.forEach { boost ->
                    when (boost) {
                        BoostType.HEART -> nextExtraLives = (nextExtraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.SHIELD -> nextShieldCharges = (nextShieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.MAGNET -> nextMagnetLevel = (nextMagnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                        BoostType.DOUBLE_X2 -> nextDoubleScoreLevel = (nextDoubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                    }
                }
                tx.update(
                    userRef,
                    mapOf(
                        "coins" to updatedCoins,
                        "totalBlood" to updatedBlood,
                        "extraLives" to nextExtraLives,
                        "shieldCharges" to nextShieldCharges,
                        "magnetLevel" to nextMagnetLevel,
                        "doubleScoreLevel" to nextDoubleScoreLevel,
                        "lastWeeklyPrizeWeek" to previousWeekKey.take(16),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    ),
                )
                WeeklyPrizeAward(
                    weekKey = previousWeekKey,
                    rank = rank,
                    prize = prize,
                )
            }.await()
            Result.success(awarded)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    /** Saves an in-app support report directly to Firestore without launching external email apps or exposing any support email address. */
    suspend fun submitSupportTicket(
        userId: String,
        senderEmail: String,
        description: String,
        attachmentBase64: String? = null,
    ): Result<Unit> {
        val path = "support_tickets"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val cleanEmail = senderEmail.trim().take(120)
            val cleanDesc = description.trim().take(2000)
            require(cleanEmail.length in 3..120) { "Please enter a valid email address." }
            require(cleanDesc.length in 5..2000) { "Please describe your problem before sending." }
            val payload = mutableMapOf<String, Any>(
                "userId" to uid,
                "senderEmail" to cleanEmail,
                "description" to cleanDesc,
                "hasAttachment" to (!attachmentBase64.isNullOrBlank()),
                "status" to "OPEN",
                "createdAt" to FieldValue.serverTimestamp(),
            )
            if (!attachmentBase64.isNullOrBlank()) {
                require(attachmentBase64.length <= 250_000) { "Attached picture is too large. Please choose a smaller image." }
                payload["attachmentBase64"] = attachmentBase64
            }
            db.collection(path).add(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }
}
