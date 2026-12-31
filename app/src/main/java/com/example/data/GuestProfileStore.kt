package com.example.data

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Device-local guest profile storage using SharedPreferences.
 * Allows playing, unlocking all playable bat variants, earning trophies,
 * and tracking recent flights without signing in with Google or touching Firestore.
 */
class GuestProfileStore(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    // Preserve existing player progress across app updates (never auto-wipe on launch).

    /** Wipes all saved player stats, coins, blood, skins, boosts, trophies, runs, and roulette history like a new game. */
    fun resetAllPlayerData() {
        val keepGuestActive = prefs.getBoolean(KEY_GUEST_ACTIVE, false)
        val keepLang = prefs.getString(KEY_LANGUAGE_CODE, "en") ?: "en"
        val keepSound = prefs.getBoolean(KEY_SOUND_ENABLED, true)
        val keepEffects = prefs.getBoolean(KEY_EFFECTS_ENABLED, true)
        val keepSoundVol = prefs.getFloat(KEY_SOUND_VOLUME, 1f).coerceIn(0f, 1f)
        val keepEffectsVol = prefs.getFloat(KEY_EFFECTS_VOLUME, 1f).coerceIn(0f, 1f)
        prefs.edit()
            .clear()
            .putBoolean(KEY_FRESH_RESET_V39, true)
            .putBoolean(KEY_GUEST_ACTIVE, keepGuestActive)
            .putString(KEY_LANGUAGE_CODE, keepLang)
            .putBoolean(KEY_SOUND_ENABLED, keepSound)
            .putBoolean(KEY_EFFECTS_ENABLED, keepEffects)
            .putFloat(KEY_SOUND_VOLUME, keepSoundVol)
            .putFloat(KEY_EFFECTS_VOLUME, keepEffectsVol)
            .putString(KEY_AVATAR_PRESET, DEFAULT_AVATAR_PRESET)
            .apply()
    }

    fun isTutorialCompleted(userId: String = GUEST_UID): Boolean =
        prefs.getBoolean("${KEY_TUTORIAL_DONE_PREFIX}$userId", false)

    fun setTutorialCompleted(completed: Boolean, userId: String = GUEST_UID) {
        prefs.edit().putBoolean("${KEY_TUTORIAL_DONE_PREFIX}$userId", completed).apply()
    }

    fun hasRunCloudResetV37(userId: String): Boolean =
        prefs.getBoolean("${KEY_CLOUD_RESET_V39_PREFIX}$userId", false)

    fun markCloudResetV37Done(userId: String) {
        prefs.edit().putBoolean("${KEY_CLOUD_RESET_V39_PREFIX}$userId", true).apply()
    }

    fun isGuestActive(): Boolean = prefs.getBoolean(KEY_GUEST_ACTIVE, false)

    fun setGuestActive(active: Boolean) {
        prefs.edit().putBoolean(KEY_GUEST_ACTIVE, active).apply()
    }

    fun loadProfile(): UserProfile {
        val rawAchievements = prefs.getString(KEY_ACHIEVEMENTS, "[]") ?: "[]"
        val achievements = runCatching {
            val arr = JSONArray(rawAchievements)
            List(arr.length()) { idx -> arr.getString(idx) }
        }.getOrDefault(emptyList())

        val highScore = prefs.getLong(KEY_HIGH_SCORE, 0L)
        val rawSkins = prefs.getString(KEY_UNLOCKED_SKINS, null)
        val unlockedSkins = if (rawSkins != null) {
            runCatching {
                val arr = JSONArray(rawSkins)
                List(arr.length()) { idx -> arr.getString(idx) }
            }.getOrDefault(listOf(BatSkin.OBSIDIAN.name))
        } else {
            listOf(BatSkin.OBSIDIAN.name)
        }.let { (it + BatSkin.OBSIDIAN.name).distinct() }

        val coins = if (prefs.contains(KEY_COINS)) {
            prefs.getLong(KEY_COINS, 0L)
        } else {
            highScore
        }

        val displayName = prefs.getString(KEY_DISPLAY_NAME, DEFAULT_GUEST_NAME)
            ?.take(28)
            ?.ifBlank { DEFAULT_GUEST_NAME }
            ?: DEFAULT_GUEST_NAME

        val lastPurchased = decodeStringMap(prefs.getString(KEY_BOOST_LAST_PURCHASED, "{}"))
        val lastUsed = decodeStringMap(prefs.getString(KEY_BOOST_LAST_USED, "{}"))
        val boostDay = prefs.getString(KEY_BOOST_DAY, "") ?: ""
        val purchasedToday = decodeLongMap(prefs.getString(KEY_BOOST_PURCHASED_TODAY, "{}"))
        val usedToday = decodeLongMap(prefs.getString(KEY_BOOST_USED_TODAY, "{}"))

        return UserProfile(
            uid = GUEST_UID,
            userId = GUEST_UID,
            displayName = displayName,
            highScore = highScore,
            totalBlood = prefs.getLong(KEY_TOTAL_BLOOD, 0L),
            totalBatFriends = prefs.getLong(KEY_TOTAL_BAT_FRIENDS, 0L),
            totalRuns = prefs.getLong(KEY_TOTAL_RUNS, 0L),
            bestCombo = prefs.getLong(KEY_BEST_COMBO, 0L),
            dragonsSurvived = prefs.getLong(KEY_DRAGONS_SURVIVED, 0L),
            inversionsSurvived = prefs.getLong(KEY_INVERSIONS_SURVIVED, 0L),
            totalDistance = prefs.getLong(KEY_TOTAL_DISTANCE, 0L),
            unlockedAchievementIds = achievements,
            soundEnabled = prefs.getBoolean(KEY_SOUND_ENABLED, true),
            effectsEnabled = prefs.getBoolean(KEY_EFFECTS_ENABLED, true),
            selectedSkin = BatSkin.fromNameSafe(prefs.getString(KEY_SELECTED_SKIN, BatSkin.OBSIDIAN.name)).name,
            coins = coins,
            unlockedSkins = unlockedSkins,
            extraLives = prefs.getInt(KEY_EXTRA_LIVES, 0).coerceIn(0, UserProfile.MAX_BOOST_LEVEL),
            shieldCharges = prefs.getInt(KEY_SHIELD_CHARGES, 0).coerceIn(0, UserProfile.MAX_BOOST_LEVEL),
            magnetLevel = prefs.getInt(KEY_MAGNET_LEVEL, 0).coerceIn(0, UserProfile.MAX_BOOST_LEVEL),
            doubleScoreLevel = prefs.getInt(KEY_DOUBLE_SCORE_LEVEL, 0).coerceIn(0, UserProfile.MAX_BOOST_LEVEL),
            boostLastPurchased = lastPurchased,
            boostLastUsed = lastUsed,
            boostDay = boostDay,
            boostPurchasedToday = purchasedToday,
            boostUsedToday = usedToday,
            lastRouletteDay = prefs.getString(KEY_LAST_ROULETTE_DAY, "") ?: "",
            languageCode = prefs.getString(KEY_LANGUAGE_CODE, "en") ?: "en",
            avatarPreset = prefs.getString(KEY_AVATAR_PRESET, DEFAULT_AVATAR_PRESET)
                ?.ifBlank { DEFAULT_AVATAR_PRESET } ?: DEFAULT_AVATAR_PRESET,
            dailyChallengeDay = prefs.getString(KEY_DAILY_CHALLENGE_DAY, "") ?: "",
            dailyChallengeProgress = prefs.getLong(KEY_DAILY_CHALLENGE_PROGRESS, 0L).coerceAtLeast(0L),
            dailyChallengeClaimedDay = prefs.getString(KEY_DAILY_CHALLENGE_CLAIMED_DAY, "") ?: "",
            dailyQuestProgressMap = decodeLongMap(prefs.getString(KEY_DAILY_QUEST_PROGRESS_MAP, "{}")),
            dailyQuestClaimedIds = runCatching {
                val arr = JSONArray(prefs.getString(KEY_DAILY_QUEST_CLAIMED_IDS, "[]") ?: "[]")
                List(arr.length()) { idx -> arr.getString(idx) }
            }.getOrDefault(emptyList()),
        )
    }

    fun saveProfile(profile: UserProfile) {
        val achJson = JSONArray().apply {
            profile.unlockedAchievementIds.distinct().forEach { put(it) }
        }.toString()
        val skinsJson = JSONArray().apply {
            (profile.unlockedSkins + BatSkin.OBSIDIAN.name).distinct().forEach { put(it) }
        }.toString()

        prefs.edit()
            .putString(KEY_DISPLAY_NAME, profile.displayName.take(28).ifBlank { DEFAULT_GUEST_NAME })
            .putLong(KEY_HIGH_SCORE, profile.highScore)
            .putLong(KEY_TOTAL_BLOOD, profile.totalBlood)
            .putLong(KEY_TOTAL_BAT_FRIENDS, profile.totalBatFriends)
            .putLong(KEY_TOTAL_RUNS, profile.totalRuns)
            .putLong(KEY_BEST_COMBO, profile.bestCombo)
            .putLong(KEY_DRAGONS_SURVIVED, profile.dragonsSurvived)
            .putLong(KEY_INVERSIONS_SURVIVED, profile.inversionsSurvived)
            .putLong(KEY_TOTAL_DISTANCE, profile.totalDistance)
            .putString(KEY_ACHIEVEMENTS, achJson)
            .putBoolean(KEY_SOUND_ENABLED, profile.soundEnabled)
            .putBoolean(KEY_EFFECTS_ENABLED, profile.effectsEnabled)
            .putString(KEY_SELECTED_SKIN, profile.selectedSkin)
            .putLong(KEY_COINS, profile.coins.coerceAtLeast(0L))
            .putString(KEY_UNLOCKED_SKINS, skinsJson)
            .putInt(KEY_EXTRA_LIVES, profile.extraLives.coerceIn(0, UserProfile.MAX_BOOST_LEVEL))
            .putInt(KEY_SHIELD_CHARGES, profile.shieldCharges.coerceIn(0, UserProfile.MAX_BOOST_LEVEL))
            .putInt(KEY_MAGNET_LEVEL, profile.magnetLevel.coerceIn(0, UserProfile.MAX_BOOST_LEVEL))
            .putInt(KEY_DOUBLE_SCORE_LEVEL, profile.doubleScoreLevel.coerceIn(0, UserProfile.MAX_BOOST_LEVEL))
            .putString(KEY_BOOST_LAST_PURCHASED, encodeStringMap(profile.boostLastPurchased))
            .putString(KEY_BOOST_LAST_USED, encodeStringMap(profile.boostLastUsed))
            .putString(KEY_BOOST_DAY, profile.boostDay)
            .putString(KEY_BOOST_PURCHASED_TODAY, encodeLongMap(profile.boostPurchasedToday))
            .putString(KEY_BOOST_USED_TODAY, encodeLongMap(profile.boostUsedToday))
            .putString(KEY_LAST_ROULETTE_DAY, profile.lastRouletteDay)
            .putString(KEY_LANGUAGE_CODE, profile.languageCode)
            .putString(KEY_AVATAR_PRESET, profile.avatarPreset)
            .putString(KEY_DAILY_CHALLENGE_DAY, profile.dailyChallengeDay)
            .putLong(KEY_DAILY_CHALLENGE_PROGRESS, profile.dailyChallengeProgress.coerceAtLeast(0L))
            .putString(KEY_DAILY_CHALLENGE_CLAIMED_DAY, profile.dailyChallengeClaimedDay)
            .putString(KEY_DAILY_QUEST_PROGRESS_MAP, encodeLongMap(profile.dailyQuestProgressMap))
            .putString(
                KEY_DAILY_QUEST_CLAIMED_IDS,
                JSONArray().apply { profile.dailyQuestClaimedIds.distinct().forEach { put(it) } }.toString(),
            )
            .apply()
    }

    private fun decodeStringMap(raw: String?): Map<String, String> = runCatching {
        val obj = JSONObject(raw ?: "{}")
        buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "")
                if (v.isNotBlank()) put(k, v)
            }
        }
    }.getOrDefault(emptyMap())

    private fun encodeStringMap(map: Map<String, String>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    private fun decodeLongMap(raw: String?): Map<String, Long> = runCatching {
        val obj = JSONObject(raw ?: "{}")
        buildMap {
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                put(k, obj.optLong(k, 0L).coerceAtLeast(0L))
            }
        }
    }.getOrDefault(emptyMap())

    private fun encodeLongMap(map: Map<String, Long>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun loadRecentRuns(): List<GameRun> {
        val raw = prefs.getString(KEY_RECENT_RUNS, "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            buildList(arr.length()) {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        GameRun(
                            id = obj.optString("id", "guest_run_$i"),
                            userId = GUEST_UID,
                            score = obj.optLong("score", 0L),
                            blood = obj.optLong("blood", 0L),
                            batFriends = obj.optLong("batFriends", 0L),
                            bestCombo = obj.optLong("bestCombo", 0L),
                            dragonsSurvived = obj.optLong("dragonsSurvived", 0L),
                            inversions = obj.optLong("inversions", 0L),
                            distance = obj.optLong("distance", 0L),
                        ),
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveRecentRuns(runs: List<GameRun>) {
        val arr = JSONArray()
        runs.take(MAX_RECENT_RUNS).forEach { run ->
            val obj = JSONObject()
                .put("id", run.id)
                .put("score", run.score)
                .put("blood", run.blood)
                .put("batFriends", run.batFriends)
                .put("bestCombo", run.bestCombo)
                .put("dragonsSurvived", run.dragonsSurvived)
                .put("inversions", run.inversions)
                .put("distance", run.distance)
            arr.put(obj)
        }
        prefs.edit().putString(KEY_RECENT_RUNS, arr.toString()).apply()
    }

    fun updateDisplayName(name: String): UserProfile {
        val clean = name.trim().take(28).ifBlank { DEFAULT_GUEST_NAME }
        val updated = loadProfile().copy(displayName = clean)
        saveProfile(updated)
        return updated
    }

    fun updateSoundEnabled(enabled: Boolean): UserProfile {
        val updated = loadProfile().copy(soundEnabled = enabled)
        saveProfile(updated)
        return updated
    }

    fun updateEffectsEnabled(enabled: Boolean): UserProfile {
        val updated = loadProfile().copy(effectsEnabled = enabled)
        saveProfile(updated)
        return updated
    }

    fun getSoundVolume(): Float = prefs.getFloat(KEY_SOUND_VOLUME, 1f).coerceIn(0f, 1f)

    fun setSoundVolume(volume: Float): Float {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_SOUND_VOLUME, clamped).apply()
        return clamped
    }

    fun getEffectsVolume(): Float = prefs.getFloat(KEY_EFFECTS_VOLUME, 1f).coerceIn(0f, 1f)

    fun setEffectsVolume(volume: Float): Float {
        val clamped = volume.coerceIn(0f, 1f)
        prefs.edit().putFloat(KEY_EFFECTS_VOLUME, clamped).apply()
        return clamped
    }

    fun updateLanguage(code: String): UserProfile {
        val safe = if (code in listOf("en", "ar", "fr", "es", "zh")) code else "en"
        val updated = loadProfile().copy(languageCode = safe)
        saveProfile(updated)
        return updated
    }

    fun updateAvatarPreset(preset: String): UserProfile {
        val updated = loadProfile().copy(avatarPreset = preset)
        saveProfile(updated)
        return updated
    }

    fun getLocalAvatarPath(userId: String = GUEST_UID): String =
        prefs.getString("${KEY_LOCAL_AVATAR_PREFIX}$userId", "") ?: ""

    fun setLocalAvatarPath(path: String, userId: String = GUEST_UID) {
        prefs.edit().putString("${KEY_LOCAL_AVATAR_PREFIX}$userId", path).apply()
    }

    fun claimDailyRoulette(
        current: UserProfile,
        coinsBonus: Long,
        bloodBonus: Long,
        boostBonus: BoostType?,
        extraBoostBonuses: List<BoostType> = emptyList(),
        today: String = BoostCalendar.todayKey(),
    ): UserProfile {
        if (current.hasClaimedRouletteToday(today)) return current
        val nextCoins = (current.coins + coinsBonus).coerceAtLeast(0L)
        val nextBlood = (current.totalBlood + bloodBonus).coerceAtLeast(0L)
        var nextExtraLives = current.extraLives
        var nextShieldCharges = current.shieldCharges
        var nextMagnetLevel = current.magnetLevel
        var nextDoubleScoreLevel = current.doubleScoreLevel
        val allBoosts = listOfNotNull(boostBonus) + extraBoostBonuses
        allBoosts.forEach { boost ->
            when (boost) {
                BoostType.HEART -> nextExtraLives = (nextExtraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.SHIELD -> nextShieldCharges = (nextShieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.MAGNET -> nextMagnetLevel = (nextMagnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.DOUBLE_X2 -> nextDoubleScoreLevel = (nextDoubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
            }
        }
        val updated = current.copy(
            coins = nextCoins,
            totalBlood = nextBlood,
            extraLives = nextExtraLives,
            shieldCharges = nextShieldCharges,
            magnetLevel = nextMagnetLevel,
            doubleScoreLevel = nextDoubleScoreLevel,
            lastRouletteDay = today,
        )
        saveProfile(updated)
        if (coinsBonus > 0L || bloodBonus > 0L) {
            recordWeeklyDelta(
                addCoins = coinsBonus.coerceAtLeast(0L),
                addBlood = bloodBonus.coerceAtLeast(0L),
            )
        }
        return updated
    }

    fun purchaseOrSelectSkin(current: UserProfile, skin: BatSkin): Pair<UserProfile, Boolean> {
        val alreadyOwned = current.isSkinUnlocked(skin)
        val remainingBlood = if (alreadyOwned) {
            current.totalBlood
        } else {
            require(current.totalBlood >= skin.bloodCost) {
                "Need ${skin.bloodCost} Blood to unlock ${skin.title}"
            }
            require(current.totalBatFriends >= skin.friendCost) {
                "Need ${skin.friendCost} Bat Friends to unlock ${skin.title}"
            }
            (current.totalBlood - skin.bloodCost).coerceAtLeast(0L)
        }
        val remainingFriends = if (alreadyOwned) {
            current.totalBatFriends
        } else {
            (current.totalBatFriends - skin.friendCost).coerceAtLeast(0L)
        }
        val ownedSkins = (current.unlockedSkins + BatSkin.OBSIDIAN.name + skin.name).distinct()
        val updatedBase = current.copy(
            selectedSkin = skin.name,
            totalBlood = remainingBlood,
            totalBatFriends = remainingFriends,
            unlockedSkins = ownedSkins,
        )
        val newUnlocks = AchievementsCatalog.evaluateNewUnlocks(
            existingIds = current.unlockedAchievementIds.toSet(),
            profileAfterRun = updatedBase,
            runScore = 0L,
            runBlood = 0L,
            runBatFriends = 0L,
            runCombo = 0L,
            runInversions = 0L,
        )
        val bonusBlood = newUnlocks.sumOf { it.rewardBlood.toLong() }
        val bonusCoins = newUnlocks.sumOf { it.rewardCoins.toLong() }
        var extraLives = updatedBase.extraLives
        var shieldCharges = updatedBase.shieldCharges
        var magnetLevel = updatedBase.magnetLevel
        var doubleScoreLevel = updatedBase.doubleScoreLevel
        newUnlocks.mapNotNull { it.rewardBoost }.forEach { boost ->
            when (boost) {
                BoostType.HEART -> extraLives = (extraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.SHIELD -> shieldCharges = (shieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.MAGNET -> magnetLevel = (magnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.DOUBLE_X2 -> doubleScoreLevel = (doubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
            }
        }
        val updated = updatedBase.copy(
            totalBlood = updatedBase.totalBlood + bonusBlood,
            coins = updatedBase.coins + bonusCoins,
            extraLives = extraLives,
            shieldCharges = shieldCharges,
            magnetLevel = magnetLevel,
            doubleScoreLevel = doubleScoreLevel,
            unlockedAchievementIds = (updatedBase.unlockedAchievementIds + newUnlocks.map { it.id }).distinct().take(100),
        )
        saveProfile(updated)
        recordWeeklyDelta(
            addCoins = bonusCoins,
            addBlood = bonusBlood,
            addSkinsUnlocked = if (!alreadyOwned) 1L else 0L,
        )
        return updated to !alreadyOwned
    }

    fun buyBoost(current: UserProfile, type: BoostType, today: String = BoostCalendar.todayKey()): UserProfile {
        val level = current.boostLevel(type)
        val boughtToday = current.purchasedCountToday(type, today)
        val usedToday = current.usedCountToday(type, today)
        require(level < UserProfile.MAX_BOOST_LEVEL) { "${type.title} is already full (3/3)!" }
        require(usedToday < UserProfile.MAX_BOOST_LEVEL) {
            "${type.title} max used today — come back tomorrow!"
        }
        require(boughtToday < UserProfile.MAX_BOOST_LEVEL) {
            "${type.title} max bought today (3/3) — come back tomorrow!"
        }
        require(current.coins >= type.coinCost) {
            "Need ${type.coinCost} Coins for ${type.title}."
        }
        val basePurchased = if (current.boostDay == today) current.boostPurchasedToday else emptyMap()
        val baseUsed = if (current.boostDay == today) current.boostUsedToday else emptyMap()
        val nextLevel = (level + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
        val nextPurchasedMap = basePurchased + (type.id to (boughtToday + 1L))
        val nextCoins = (current.coins - type.coinCost).coerceAtLeast(0L)
        val updated = when (type) {
            BoostType.HEART -> current.copy(extraLives = nextLevel, coins = nextCoins, boostDay = today, boostPurchasedToday = nextPurchasedMap, boostUsedToday = baseUsed)
            BoostType.SHIELD -> current.copy(shieldCharges = nextLevel, coins = nextCoins, boostDay = today, boostPurchasedToday = nextPurchasedMap, boostUsedToday = baseUsed)
            BoostType.MAGNET -> current.copy(magnetLevel = nextLevel, coins = nextCoins, boostDay = today, boostPurchasedToday = nextPurchasedMap, boostUsedToday = baseUsed)
            BoostType.DOUBLE_X2 -> current.copy(doubleScoreLevel = nextLevel, coins = nextCoins, boostDay = today, boostPurchasedToday = nextPurchasedMap, boostUsedToday = baseUsed)
        }
        saveProfile(updated)
        return updated
    }

    fun useBoostCharge(
        current: UserProfile,
        type: BoostType,
        today: String = BoostCalendar.todayKey(),
    ): UserProfile? {
        val level = current.boostLevel(type)
        val usedToday = current.usedCountToday(type, today)
        if (level <= 0 || usedToday >= UserProfile.MAX_BOOST_LEVEL) return null
        val basePurchased = if (current.boostDay == today) current.boostPurchasedToday else emptyMap()
        val baseUsed = if (current.boostDay == today) current.boostUsedToday else emptyMap()
        val nextLevel = (level - 1).coerceAtLeast(0)
        val nextUsedMap = baseUsed + (type.id to (usedToday + 1L).coerceAtMost(UserProfile.MAX_BOOST_LEVEL.toLong()))
        val updated = when (type) {
            BoostType.HEART -> current.copy(extraLives = nextLevel, boostDay = today, boostPurchasedToday = basePurchased, boostUsedToday = nextUsedMap)
            BoostType.SHIELD -> current.copy(shieldCharges = nextLevel, boostDay = today, boostPurchasedToday = basePurchased, boostUsedToday = nextUsedMap)
            BoostType.MAGNET -> current.copy(magnetLevel = nextLevel, boostDay = today, boostPurchasedToday = basePurchased, boostUsedToday = nextUsedMap)
            BoostType.DOUBLE_X2 -> current.copy(doubleScoreLevel = nextLevel, boostDay = today, boostPurchasedToday = basePurchased, boostUsedToday = nextUsedMap)
        }
        saveProfile(updated)
        return updated
    }

    fun spendForRevive(
        current: UserProfile,
        useBlood: Boolean,
        cost: Long,
    ): UserProfile? {
        if (cost <= 0L) return current
        val updated = if (useBlood) {
            if (current.totalBlood < cost) return null
            current.copy(totalBlood = (current.totalBlood - cost).coerceAtLeast(0L))
        } else {
            if (current.coins < cost) return null
            current.copy(coins = (current.coins - cost).coerceAtLeast(0L))
        }
        saveProfile(updated)
        return updated
    }

    fun recordCompletedRun(
        score: Long,
        blood: Long,
        batFriends: Long,
        bestCombo: Long,
        dragonsSurvived: Long,
        inversions: Long,
        distance: Long,
    ): Triple<UserProfile, List<GameRun>, RunSummary> {
        val current = loadProfile()
        val isNewBest = score > current.highScore

        val baseUpdated = current.copy(
            highScore = maxOf(current.highScore, score),
            totalBlood = current.totalBlood + blood,
            totalBatFriends = current.totalBatFriends + batFriends,
            totalRuns = current.totalRuns + 1L,
            bestCombo = maxOf(current.bestCombo, bestCombo),
            dragonsSurvived = current.dragonsSurvived + dragonsSurvived,
            inversionsSurvived = current.inversionsSurvived + inversions,
            totalDistance = current.totalDistance + distance,
            coins = current.coins + score,
        )

        val newlyUnlocked = AchievementsCatalog.evaluateNewUnlocks(
            existingIds = current.unlockedAchievementIds.toSet(),
            profileAfterRun = baseUpdated,
            runScore = score,
            runBlood = blood,
            runBatFriends = batFriends,
            runCombo = bestCombo,
            runInversions = inversions,
        )
        val bonusBlood = newlyUnlocked.sumOf { it.rewardBlood.toLong() }
        val bonusCoins = newlyUnlocked.sumOf { it.rewardCoins.toLong() }
        val bonusBoosts = newlyUnlocked.mapNotNull { it.rewardBoost }
        var extraLives = baseUpdated.extraLives
        var shieldCharges = baseUpdated.shieldCharges
        var magnetLevel = baseUpdated.magnetLevel
        var doubleScoreLevel = baseUpdated.doubleScoreLevel
        bonusBoosts.forEach { boost ->
            when (boost) {
                BoostType.HEART -> extraLives = (extraLives + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.SHIELD -> shieldCharges = (shieldCharges + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.MAGNET -> magnetLevel = (magnetLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
                BoostType.DOUBLE_X2 -> doubleScoreLevel = (doubleScoreLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
            }
        }
        val today = BoostCalendar.todayKey()
        val nextQuestMap = DailyChallengeSystem.nextProgressMap(
            profile = current,
            runScore = score,
            runBlood = blood,
            runBatFriends = batFriends,
            runBestCombo = bestCombo,
            runDragonsSurvived = dragonsSurvived,
            runInversions = inversions,
            runDistance = distance,
            today = today,
        )
        val nextDailyProgress = nextQuestMap["q0"] ?: 0L
        val nextClaimedIds = if (current.dailyChallengeDay == today) {
            current.dailyQuestClaimedIds.distinct().take(6)
        } else {
            emptyList()
        }

        val finalProfile = baseUpdated.copy(
            totalBlood = baseUpdated.totalBlood + bonusBlood,
            coins = baseUpdated.coins + bonusCoins,
            extraLives = extraLives,
            shieldCharges = shieldCharges,
            magnetLevel = magnetLevel,
            doubleScoreLevel = doubleScoreLevel,
            unlockedAchievementIds = (baseUpdated.unlockedAchievementIds + newlyUnlocked.map { it.id }).distinct().take(100),
            dailyChallengeDay = today,
            dailyChallengeProgress = nextDailyProgress,
            dailyQuestProgressMap = nextQuestMap,
            dailyQuestClaimedIds = nextClaimedIds,
        )
        saveProfile(finalProfile)
        recordWeeklyDelta(
            addGamesPlayed = 1L,
            runScoreForHigh = score.coerceAtLeast(0L),
            addCoins = score.coerceAtLeast(0L) + bonusCoins,
            addBlood = blood.coerceAtLeast(0L) + bonusBlood,
            addBatFriends = batFriends.coerceAtLeast(0L),
        )

        val runId = PendingRun.newRunId()
        val newRun = GameRun(
            id = runId,
            userId = GUEST_UID,
            score = score,
            blood = blood,
            batFriends = batFriends,
            bestCombo = bestCombo,
            dragonsSurvived = dragonsSurvived,
            inversions = inversions,
            distance = distance,
        )
        val updatedRuns = (listOf(newRun) + loadRecentRuns()).take(MAX_RECENT_RUNS)
        saveRecentRuns(updatedRuns)

        val summary = RunSummary(
            score = score,
            blood = blood,
            batFriends = batFriends,
            bestCombo = bestCombo,
            dragonsSurvived = dragonsSurvived,
            inversions = inversions,
            distance = distance,
            isNewBest = isNewBest,
            newlyUnlocked = newlyUnlocked,
            bonusBloodFromAchievements = bonusBlood,
            bonusCoinsFromAchievements = bonusCoins,
            bonusBoostsFromAchievements = bonusBoosts,
            runId = runId,
            syncStatus = SyncStatus.LOCAL_ONLY,
        )
        return Triple(finalProfile, updatedRuns, summary)
    }

    fun claimDailyQuest(
        current: UserProfile,
        slotKey: String,
        today: String = BoostCalendar.todayKey(),
    ): UserProfile? {
        val def = DailyChallengeSystem.challengesForDay(today)
            .firstOrNull { it.slotKey == slotKey } ?: return null
        if (!DailyChallengeSystem.canClaimQuest(current, def, today)) return null
        val baseClaimed = if (current.dailyChallengeDay == today) current.dailyQuestClaimedIds else emptyList()
        val nextClaimed = (baseClaimed + def.slotKey).distinct().take(6)
        val updated = current.copy(
            coins = (current.coins + def.rewardCoins).coerceAtLeast(0L),
            totalBlood = (current.totalBlood + def.rewardBlood).coerceAtLeast(0L),
            dailyChallengeDay = today,
            dailyChallengeClaimedDay = if (def.slotKey == "q0") today else current.dailyChallengeClaimedDay,
            dailyQuestClaimedIds = nextClaimed,
        )
        saveProfile(updated)
        recordWeeklyDelta(
            addCoins = def.rewardCoins,
            addBlood = def.rewardBlood,
            addQuestsAchieved = 1L,
        )
        return updated
    }

    fun loadWeeklyStats(weekKey: String = WeekCalendar.currentWeekKey()): WeeklyLeaderboardStats {
        val storedWeek = prefs.getString(KEY_WEEKLY_KEY, "") ?: ""
        if (storedWeek != weekKey) {
            return WeeklyLeaderboardStats(weekKey = weekKey)
        }
        return WeeklyLeaderboardStats(
            weekKey = weekKey,
            gamesPlayed = prefs.getLong(KEY_WEEKLY_GAMES, 0L).coerceAtLeast(0L),
            highScore = prefs.getLong(KEY_WEEKLY_HIGH_SCORE, 0L).coerceAtLeast(0L),
            coins = prefs.getLong(KEY_WEEKLY_COINS, 0L).coerceAtLeast(0L),
            blood = prefs.getLong(KEY_WEEKLY_BLOOD, 0L).coerceAtLeast(0L),
            batFriends = prefs.getLong(KEY_WEEKLY_BAT_FRIENDS, 0L).coerceAtLeast(0L),
            skinsUnlocked = prefs.getLong(KEY_WEEKLY_SKINS, 0L).coerceAtLeast(0L),
            questsAchieved = prefs.getLong(KEY_WEEKLY_QUESTS, 0L).coerceAtLeast(0L),
        )
    }

    private fun recordWeeklyDelta(
        weekKey: String = WeekCalendar.currentWeekKey(),
        addGamesPlayed: Long = 0L,
        runScoreForHigh: Long = 0L,
        addCoins: Long = 0L,
        addBlood: Long = 0L,
        addBatFriends: Long = 0L,
        addSkinsUnlocked: Long = 0L,
        addQuestsAchieved: Long = 0L,
    ): WeeklyLeaderboardStats {
        val base = loadWeeklyStats(weekKey)
        val next = WeeklyLeaderboardStats(
            weekKey = weekKey,
            gamesPlayed = (base.gamesPlayed + addGamesPlayed).coerceAtLeast(0L),
            highScore = maxOf(base.highScore, runScoreForHigh.coerceAtLeast(0L)),
            coins = (base.coins + addCoins).coerceAtLeast(0L),
            blood = (base.blood + addBlood).coerceAtLeast(0L),
            batFriends = (base.batFriends + addBatFriends).coerceAtLeast(0L),
            skinsUnlocked = (base.skinsUnlocked + addSkinsUnlocked).coerceAtLeast(0L),
            questsAchieved = (base.questsAchieved + addQuestsAchieved).coerceAtLeast(0L),
        )
        prefs.edit()
            .putString(KEY_WEEKLY_KEY, next.weekKey)
            .putLong(KEY_WEEKLY_GAMES, next.gamesPlayed)
            .putLong(KEY_WEEKLY_HIGH_SCORE, next.highScore)
            .putLong(KEY_WEEKLY_COINS, next.coins)
            .putLong(KEY_WEEKLY_BLOOD, next.blood)
            .putLong(KEY_WEEKLY_BAT_FRIENDS, next.batFriends)
            .putLong(KEY_WEEKLY_SKINS, next.skinsUnlocked)
            .putLong(KEY_WEEKLY_QUESTS, next.questsAchieved)
            .apply()
        return next
    }

    fun claimDailyChallenge(
        current: UserProfile,
        today: String = BoostCalendar.todayKey(),
    ): UserProfile? = claimDailyQuest(current, "q0", today)

    companion object {
        const val GUEST_UID = "local_guest"
        const val DEFAULT_GUEST_NAME = "Guest Bat"

        private const val PREFS_NAME = "moonbats_guest_prefs"
        private const val KEY_GUEST_ACTIVE = "guest_active"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_HIGH_SCORE = "high_score"
        private const val KEY_TOTAL_BLOOD = "total_blood"
        private const val KEY_TOTAL_BAT_FRIENDS = "total_bat_friends"
        private const val KEY_TOTAL_RUNS = "total_runs"
        private const val KEY_BEST_COMBO = "best_combo"
        private const val KEY_DRAGONS_SURVIVED = "dragons_survived"
        private const val KEY_INVERSIONS_SURVIVED = "inversions_survived"
        private const val KEY_TOTAL_DISTANCE = "total_distance"
        private const val KEY_ACHIEVEMENTS = "unlocked_achievements"
        private const val KEY_SOUND_ENABLED = "sound_enabled"
        private const val KEY_EFFECTS_ENABLED = "effects_enabled"
        private const val KEY_SOUND_VOLUME = "sound_volume"
        private const val KEY_EFFECTS_VOLUME = "effects_volume"
        private const val KEY_SELECTED_SKIN = "selected_skin"
        private const val KEY_COINS = "coins"
        private const val KEY_UNLOCKED_SKINS = "unlocked_skins"
        private const val KEY_EXTRA_LIVES = "extra_lives"
        private const val KEY_SHIELD_CHARGES = "shield_charges"
        private const val KEY_MAGNET_LEVEL = "magnet_level"
        private const val KEY_DOUBLE_SCORE_LEVEL = "double_score_level"
        private const val KEY_BOOST_LAST_PURCHASED = "boost_last_purchased"
        private const val KEY_BOOST_LAST_USED = "boost_last_used"
        private const val KEY_BOOST_DAY = "boost_day"
        private const val KEY_BOOST_PURCHASED_TODAY = "boost_purchased_today"
        private const val KEY_BOOST_USED_TODAY = "boost_used_today"
        private const val KEY_LAST_ROULETTE_DAY = "last_roulette_day"
        private const val KEY_LANGUAGE_CODE = "language_code"
        private const val KEY_AVATAR_PRESET = "avatar_preset"
        private const val KEY_LOCAL_AVATAR_PREFIX = "local_avatar_"
        private const val KEY_RECENT_RUNS = "recent_runs"
        private const val KEY_FRESH_RESET_V39 = "fresh_reset_v39_done"
        private const val KEY_CLOUD_RESET_V39_PREFIX = "cloud_reset_v39_done_"
        private const val KEY_TUTORIAL_DONE_PREFIX = "tutorial_done_"
        private const val KEY_DAILY_CHALLENGE_DAY = "daily_challenge_day"
        private const val KEY_DAILY_CHALLENGE_PROGRESS = "daily_challenge_progress"
        private const val KEY_DAILY_CHALLENGE_CLAIMED_DAY = "daily_challenge_claimed_day"
        private const val KEY_DAILY_QUEST_PROGRESS_MAP = "daily_quest_progress_map"
        private const val KEY_DAILY_QUEST_CLAIMED_IDS = "daily_quest_claimed_ids"
        private const val KEY_WEEKLY_KEY = "weekly_lb_key"
        private const val KEY_WEEKLY_GAMES = "weekly_lb_games"
        private const val KEY_WEEKLY_HIGH_SCORE = "weekly_lb_high_score"
        private const val KEY_WEEKLY_COINS = "weekly_lb_coins"
        private const val KEY_WEEKLY_BLOOD = "weekly_lb_blood"
        private const val KEY_WEEKLY_BAT_FRIENDS = "weekly_lb_bat_friends"
        private const val KEY_WEEKLY_SKINS = "weekly_lb_skins"
        private const val KEY_WEEKLY_QUESTS = "weekly_lb_quests"
        const val DEFAULT_AVATAR_PRESET = "angel_bat"
        private const val MAX_RECENT_RUNS = 15
    }
}
