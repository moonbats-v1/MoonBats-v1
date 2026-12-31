package com.example.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class ActivityType(val groupTitle: String) {
    QUEST_ACHIEVED("Quest Achieved"),
    SKIN_UNLOCKED("Bat Skin Unlocked"),
    FLIGHT_PLAYED("Last Game Played"),
}

data class ActivityLogEntry(
    val id: String,
    val type: ActivityType,
    val title: String,
    val detail: String,
    val timestampMillis: Long,
) {
    fun formattedDateTime(): String {
        val fmt = SimpleDateFormat("MMM dd, yyyy • HH:mm", Locale.getDefault())
        return fmt.format(Date(timestampMillis))
    }

    fun dayKey(): String {
        val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return fmt.format(Date(timestampMillis))
    }
}

class ActivityHistoryStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun loadAll(userId: String): List<ActivityLogEntry> {
        val raw = prefs.getString(keyFor(userId), null) ?: return emptyList()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        val result = ArrayList<ActivityLogEntry>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val typeName = obj.optString("type", "")
            val type = ActivityType.entries.firstOrNull { it.name == typeName } ?: continue
            val id = obj.optString("id", "")
            val rawTitle = obj.optString("title", "")
            val title = if (type == ActivityType.FLIGHT_PLAYED && rawTitle == "Flight Played") "Last Game" else rawTitle
            val detail = obj.optString("detail", "")
            val ts = obj.optLong("timestampMillis", 0L)
            if (id.isNotBlank() && title.isNotBlank() && ts > 0L) {
                result.add(ActivityLogEntry(id, type, title, detail, ts))
            }
        }
        return result.sortedByDescending { it.timestampMillis }
    }

    fun loadToday(userId: String, nowMillis: Long = System.currentTimeMillis()): List<ActivityLogEntry> {
        val todayKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(nowMillis))
        return loadAll(userId).filter { it.dayKey() == todayKey }
    }

    fun record(
        userId: String,
        type: ActivityType,
        title: String,
        detail: String,
        timestampMillis: Long = System.currentTimeMillis(),
        id: String = "act_${UUID.randomUUID().toString().take(12)}",
    ): List<ActivityLogEntry> {
        val existing = loadAll(userId)
        if (existing.any { it.id == id }) return existing
        val updated = (listOf(ActivityLogEntry(id, type, title, detail, timestampMillis)) + existing)
            .sortedByDescending { it.timestampMillis }
            .take(MAX_ENTRIES)
        saveAll(userId, updated)
        return updated
    }

    /**
     * Merges any historical GameRuns into the persistent activity log once,
     * preserving their real timestamps without duplicating entries.
     */
    fun syncExistingRuns(userId: String, runs: List<GameRun>): List<ActivityLogEntry> {
        val existing = loadAll(userId)
        val existingIds = existing.map { it.id }.toMutableSet()
        val additions = mutableListOf<ActivityLogEntry>()
        runs.forEach { run ->
            val ts = run.createdAt?.toDate()?.time ?: return@forEach
            val dedupeId = if (run.id.isNotBlank()) "run_${run.id}" else "run_ts_$ts"
            if (existingIds.add(dedupeId)) {
                additions.add(
                    ActivityLogEntry(
                        id = dedupeId,
                        type = ActivityType.FLIGHT_PLAYED,
                        title = "Last Game",
                        detail = "Score ${run.score} • ${run.distance}m • +${run.blood} Blood",
                        timestampMillis = ts,
                    ),
                )
            }
        }
        if (additions.isEmpty()) return existing
        val merged = (existing + additions)
            .sortedByDescending { it.timestampMillis }
            .take(MAX_ENTRIES)
        saveAll(userId, merged)
        return merged
    }

    private fun saveAll(userId: String, entries: List<ActivityLogEntry>) {
        val arr = JSONArray()
        entries.forEach { entry ->
            arr.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("type", entry.type.name)
                    .put("title", entry.title)
                    .put("detail", entry.detail)
                    .put("timestampMillis", entry.timestampMillis),
            )
        }
        prefs.edit().putString(keyFor(userId), arr.toString()).apply()
    }

    private fun keyFor(userId: String): String = "history_${userId.ifBlank { GuestProfileStore.GUEST_UID }}"

    companion object {
        private const val PREFS_NAME = "moonbats_activity_history"
        private const val MAX_ENTRIES = 250
    }
}
