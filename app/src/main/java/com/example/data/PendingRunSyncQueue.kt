package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID

enum class SyncStatus {
    SYNCED,
    PENDING_SYNC,
    LOCAL_ONLY,
}

data class PendingRun(
    val runId: String,
    val userId: String,
    val score: Long,
    val blood: Long,
    val batFriends: Long,
    val bestCombo: Long,
    val dragonsSurvived: Long,
    val inversions: Long,
    val distance: Long,
    val challengeId: String? = null,
    val challengeCreatorId: String? = null,
    val challengeCreatorName: String? = null,
    val challengeCreatorScore: Long = 0L,
    val challengeWagerBlood: Long = 0L,
    val createdAtMs: Long = System.currentTimeMillis(),
    val attempts: Int = 0,
) {
    fun toChallengeOrNull(): BloodChallenge? {
        val id = challengeId?.takeIf { it.isNotBlank() } ?: return null
        val creatorId = challengeCreatorId?.takeIf { it.isNotBlank() } ?: return null
        return BloodChallenge(
            id = id,
            creatorId = creatorId,
            creatorName = challengeCreatorName.orEmpty().ifBlank { "Rival" },
            creatorScore = challengeCreatorScore,
            wagerBlood = challengeWagerBlood,
            status = "ACCEPTED",
            opponentId = userId,
        )
    }

    fun toJson(): JSONObject = JSONObject().apply {
        put("runId", runId)
        put("userId", userId)
        put("score", score)
        put("blood", blood)
        put("batFriends", batFriends)
        put("bestCombo", bestCombo)
        put("dragonsSurvived", dragonsSurvived)
        put("inversions", inversions)
        put("distance", distance)
        put("challengeId", challengeId ?: JSONObject.NULL)
        put("challengeCreatorId", challengeCreatorId ?: JSONObject.NULL)
        put("challengeCreatorName", challengeCreatorName ?: JSONObject.NULL)
        put("challengeCreatorScore", challengeCreatorScore)
        put("challengeWagerBlood", challengeWagerBlood)
        put("createdAtMs", createdAtMs)
        put("attempts", attempts)
    }

    companion object {
        fun newRunId(): String = "run_${UUID.randomUUID().toString().replace("-", "")}"

        fun fromJson(obj: JSONObject): PendingRun? = runCatching {
            val runId = obj.optString("runId", "").takeIf { it.isNotBlank() } ?: return null
            val userId = obj.optString("userId", "").takeIf { it.isNotBlank() } ?: return null
            PendingRun(
                runId = runId,
                userId = userId,
                score = obj.optLong("score", 0L).coerceAtLeast(0L),
                blood = obj.optLong("blood", 0L).coerceAtLeast(0L),
                batFriends = obj.optLong("batFriends", 0L).coerceAtLeast(0L),
                bestCombo = obj.optLong("bestCombo", 0L).coerceAtLeast(0L),
                dragonsSurvived = obj.optLong("dragonsSurvived", 0L).coerceAtLeast(0L),
                inversions = obj.optLong("inversions", 0L).coerceAtLeast(0L),
                distance = obj.optLong("distance", 0L).coerceAtLeast(0L),
                challengeId = obj.optString("challengeId", "").takeIf { it.isNotBlank() && it != "null" },
                challengeCreatorId = obj.optString("challengeCreatorId", "").takeIf { it.isNotBlank() && it != "null" },
                challengeCreatorName = obj.optString("challengeCreatorName", "").takeIf { it.isNotBlank() && it != "null" },
                challengeCreatorScore = obj.optLong("challengeCreatorScore", 0L).coerceAtLeast(0L),
                challengeWagerBlood = obj.optLong("challengeWagerBlood", 0L).coerceAtLeast(0L),
                createdAtMs = obj.optLong("createdAtMs", System.currentTimeMillis()),
                attempts = obj.optInt("attempts", 0).coerceAtLeast(0),
            )
        }.getOrNull()
    }
}

/**
 * Persistent device-local queue for completed runs waiting for Firestore synchronization.
 * Ensures runs survive disconnects, app restarts, and transient permission/network failures
 * without losing progress or duplicating rewards (deduplicated by runId).
 */
class PendingRunSyncQueue(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    @Synchronized
    fun getPending(userId: String): List<PendingRun> {
        val raw = prefs.getString(queueKey(userId), "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    PendingRun.fromJson(arr.getJSONObject(i))?.let(::add)
                }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun enqueue(run: PendingRun) {
        val existing = getPending(run.userId).toMutableList()
        if (existing.any { it.runId == run.runId }) return
        existing.add(run)
        // Bound queue size safely while keeping newest runs
        val bounded = if (existing.size > MAX_QUEUE_SIZE) existing.takeLast(MAX_QUEUE_SIZE) else existing
        saveList(run.userId, bounded)
    }

    @Synchronized
    fun remove(userId: String, runId: String) {
        val filtered = getPending(userId).filterNot { it.runId == runId }
        saveList(userId, filtered)
    }

    @Synchronized
    fun markAttempt(userId: String, runId: String) {
        val updated = getPending(userId).map { item ->
            if (item.runId == runId) item.copy(attempts = item.attempts + 1) else item
        }
        saveList(userId, updated)
    }

    @Synchronized
    fun count(userId: String): Int = getPending(userId).size

    @Synchronized
    fun saveDraftGameOver(run: PendingRun) {
        prefs.edit().putString(draftKey(run.userId), run.toJson().toString()).apply()
    }

    @Synchronized
    fun loadDraftGameOver(userId: String): PendingRun? {
        val raw = prefs.getString(draftKey(userId), null) ?: return null
        return runCatching { PendingRun.fromJson(JSONObject(raw)) }.getOrNull()
    }

    @Synchronized
    fun clearDraftGameOver(userId: String) {
        prefs.edit().remove(draftKey(userId)).apply()
    }

    private fun saveList(userId: String, list: List<PendingRun>) {
        val arr = JSONArray()
        list.forEach { arr.put(it.toJson()) }
        prefs.edit().putString(queueKey(userId), arr.toString()).apply()
    }

    private fun queueKey(userId: String): String = "pending_runs_$userId"
    private fun draftKey(userId: String): String = "draft_gameover_$userId"

    companion object {
        private const val PREFS_NAME = "moonbats_sync_queue"
        private const val MAX_QUEUE_SIZE = 50
    }
}
