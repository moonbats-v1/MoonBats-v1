package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BatSkin
import com.example.data.BloodChallenge
import com.example.data.BoostCalendar
import com.example.data.BoostType
import com.example.data.DailyChallengeSystem
import com.example.data.GameRun
import com.example.data.LeaderboardEntry
import com.example.data.LevelSystem
import com.example.data.MoonbatsRepository
import com.example.data.PendingRun
import com.example.data.PendingRunSyncQueue
import com.example.data.RunSummary
import com.example.data.SyncStatus
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.WeekCalendar
import com.example.data.WeeklyPrizeAward
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: MoonbatsRepository,
    val currentUserId: String,
    initialDisplayName: String?,
    private val syncQueue: PendingRunSyncQueue? = null,
) : ViewModel() {

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _activeChallenge = MutableStateFlow<BloodChallenge?>(null)
    val activeChallenge: StateFlow<BloodChallenge?> = _activeChallenge.asStateFlow()

    private val _lastRunSummary = MutableStateFlow<RunSummary?>(null)
    val lastRunSummary: StateFlow<RunSummary?> = _lastRunSummary.asStateFlow()

    private val _savingRun = MutableStateFlow(false)
    val savingRun: StateFlow<Boolean> = _savingRun.asStateFlow()

    private val _pendingSyncCount = MutableStateFlow(syncQueue?.count(currentUserId) ?: 0)
    val pendingSyncCount: StateFlow<Int> = _pendingSyncCount.asStateFlow()

    private val _syncBusy = MutableStateFlow(false)
    val syncBusy: StateFlow<Boolean> = _syncBusy.asStateFlow()

    private val _arenaActionInFlight = MutableStateFlow(false)
    val arenaActionInFlight: StateFlow<Boolean> = _arenaActionInFlight.asStateFlow()

    private val _isProfileBootstrapped = MutableStateFlow(false)
    val isProfileBootstrapped: StateFlow<Boolean> = _isProfileBootstrapped.asStateFlow()

    private val _lastWeeklyPrizeAward = MutableStateFlow<WeeklyPrizeAward?>(null)
    val lastWeeklyPrizeAward: StateFlow<WeeklyPrizeAward?> = _lastWeeklyPrizeAward.asStateFlow()

    private val claimingChallengeIds = mutableSetOf<String>()
    private val claimingWeeklyPrizeKeys = mutableSetOf<String>()
    private var latestLeaderboardEntries: List<LeaderboardEntry> = emptyList()
    private var hasLeaderboardSnapshot: Boolean = false
    private var lastSyncedLeaderboardSig: String? = null
    private var syncLeaderboardInFlight: Boolean = false
    private var lastSubmittedRunId: String? = null

    val profileState: StateFlow<UiState<UserProfile?>> = repository.observeProfile(currentUserId)
        .map<UserProfile?, UiState<UserProfile?>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing profile", root)
            emit(UiState.Error(root.message ?: "Failed to load profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val recentRunsState: StateFlow<UiState<List<GameRun>>> = repository.observeRecentRuns(currentUserId)
        .map<List<GameRun>, UiState<List<GameRun>>> { UiState.Success(it) }
        .catch { error ->
            val fsError = unwrapFirestoreError(error)
            if (fsError == null && error is CancellationException) throw error
            val root = fsError ?: error
            Log.w(TAG, "Error observing runs", root)
            emit(UiState.Error(root.message ?: "Failed to load runs"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading,
        )

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        repository.observeLeaderboard(currentUserId)
            .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing leaderboard", root)
                emit(UiState.Error(root.message ?: "Failed to load leaderboard"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val openChallengesState: StateFlow<UiState<List<BloodChallenge>>> =
        repository.observeOpenChallenges(currentUserId)
            .map<List<BloodChallenge>, UiState<List<BloodChallenge>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing open challenges", root)
                emit(UiState.Error(root.message ?: "Failed to load challenges"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    val myChallengesState: StateFlow<UiState<List<BloodChallenge>>> =
        repository.observeMyChallenges(currentUserId)
            .map<List<BloodChallenge>, UiState<List<BloodChallenge>>> { UiState.Success(it) }
            .catch { error ->
                val fsError = unwrapFirestoreError(error)
                if (fsError == null && error is CancellationException) throw error
                val root = fsError ?: error
                Log.w(TAG, "Error observing my challenges", root)
                emit(UiState.Error(root.message ?: "Failed to load challenge history"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading,
            )

    private var cachedProfile: UserProfile = UserProfile(
        uid = currentUserId,
        userId = currentUserId,
        displayName = initialDisplayName?.substringBefore('@')?.take(28)?.ifBlank { "NightWing" }
            ?: "NightWing",
    )

    init {
        viewModelScope.launch {
            // Recover any unsaved game-over draft left behind if app was killed mid-run-end
            syncQueue?.loadDraftGameOver(currentUserId)?.let { draft ->
                syncQueue.enqueue(draft)
                syncQueue.clearDraftGameOver(currentUserId)
                refreshPendingCount()
            }

            // Never wipe existing cloud progress! Preserve all player accounts and progress.
            val result = repository.ensureProfileExists(currentUserId, initialDisplayName)
            result.onSuccess { profile ->
                cachedProfile = profile
                _isProfileBootstrapped.value = true
                retryPendingSync()
                checkAndClaimWeeklyPrize(latestLeaderboardEntries)
                syncLeaderboardIfNeeded(profile)
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Playing offline — cloud profile will sync later."
                _isProfileBootstrapped.value = true
            }
        }

        viewModelScope.launch {
            profileState.collect { state ->
                if (state is UiState.Success && state.data != null) {
                    cachedProfile = state.data
                    checkAndClaimWeeklyPrize(latestLeaderboardEntries)
                    syncLeaderboardIfNeeded(state.data)
                }
            }
        }

        // Automatically deliver Player of the Week prizes (#1/#2/#3) once the week resets to zero
        viewModelScope.launch {
            leaderboardState.collect { state ->
                if (state is UiState.Success) {
                    latestLeaderboardEntries = state.data
                    hasLeaderboardSnapshot = true
                    checkAndClaimWeeklyPrize(state.data)
                    syncLeaderboardIfNeeded(cachedProfile)
                }
            }
        }

        // Automatically claim unclaimed creator payouts for completed won duels (idempotent tx)
        viewModelScope.launch {
            myChallengesState.collect { state ->
                if (state is UiState.Success) {
                    val unclaimedWins = state.data.filter { ch ->
                        ch.isCompleted &&
                            ch.winnerId == currentUserId &&
                            !ch.winnerClaimed &&
                            ch.id.isNotBlank() &&
                            ch.id !in claimingChallengeIds
                    }
                    unclaimedWins.forEach { ch ->
                        claimChallengeReward(ch.id, silentIfZero = true)
                    }
                }
            }
        }
    }

    fun consumeWeeklyPrizeAward() {
        _lastWeeklyPrizeAward.value = null
    }

    /**
     * Keeps `/leaderboards/{currentUserId}` aligned with the player's exact live profile
     * (blood balance after spending, slowed level progression, bat friends balance, score, name, avatar, skin).
     */
    private fun syncLeaderboardIfNeeded(profile: UserProfile) {
        if (!_isProfileBootstrapped.value || syncLeaderboardInFlight) return
        val safeName = profile.displayName.trim().take(30).ifBlank { "NightWing" }
        val safeSkin = BatSkin.fromNameSafe(profile.selectedSkin).name
        val safeAvatar = profile.avatarPreset.trim().take(32)
        val safeLevel = LevelSystem.progressFor(profile).level.coerceIn(LevelSystem.MIN_LEVEL, LevelSystem.MAX_LEVEL)
        val safeBlood = profile.totalBlood.coerceIn(0L, 10_000_000L)
        val safeFriends = profile.totalBatFriends.coerceIn(0L, 1_000_000L)
        val safeScore = profile.highScore.coerceIn(0L, 10_000_000L)
        val sig = "$safeName|$safeScore|$safeBlood|$safeFriends|$safeSkin|$safeAvatar|$safeLevel"

        if (hasLeaderboardSnapshot) {
            val myEntry = latestLeaderboardEntries.firstOrNull { it.userId == currentUserId }
            val alreadyMatches = myEntry != null &&
                myEntry.playerName == safeName &&
                myEntry.bestScore >= safeScore &&
                myEntry.totalBlood == safeBlood &&
                myEntry.totalBatFriends == safeFriends &&
                myEntry.skin == safeSkin &&
                myEntry.avatarPreset == safeAvatar &&
                myEntry.level == safeLevel
            if (alreadyMatches) {
                lastSyncedLeaderboardSig = sig
                return
            }
        } else if (sig == lastSyncedLeaderboardSig) {
            return
        }

        if (sig == lastSyncedLeaderboardSig && !hasLeaderboardSnapshot) return

        syncLeaderboardInFlight = true
        viewModelScope.launch {
            try {
                repository.syncProfileToLeaderboard(currentUserId, profile)
                    .onSuccess {
                        lastSyncedLeaderboardSig = sig
                    }
            } finally {
                syncLeaderboardInFlight = false
            }
        }
    }

    fun checkAndClaimWeeklyPrize(entries: List<LeaderboardEntry> = latestLeaderboardEntries) {
        if (!_isProfileBootstrapped.value || entries.isEmpty()) return
        val prevWeekKey = WeekCalendar.previousWeekKey()
        if (cachedProfile.lastWeeklyPrizeWeek == prevWeekKey) return
        if (prevWeekKey in claimingWeeklyPrizeKeys) return

        val topThreeLastWeek = entries
            .filter { it.pointsForWeek(prevWeekKey) > 0L }
            .sortedWith(
                compareByDescending<LeaderboardEntry> { it.pointsForWeek(prevWeekKey) }
                    .thenByDescending { it.bestScoreForWeek(prevWeekKey) }
                    .thenByDescending { it.bloodForWeek(prevWeekKey) }
                    .thenByDescending { it.batFriendsForWeek(prevWeekKey) },
            )
            .take(3)
        val myRank = topThreeLastWeek.indexOfFirst { it.userId == currentUserId } + 1
        if (myRank !in 1..3) return

        claimingWeeklyPrizeKeys.add(prevWeekKey)
        viewModelScope.launch {
            repository.claimWeeklyPrizeIfEligible(
                userId = currentUserId,
                previousWeekKey = prevWeekKey,
                rank = myRank,
            ).onSuccess { award ->
                if (award != null) {
                    cachedProfile = cachedProfile.copy(lastWeeklyPrizeWeek = award.weekKey)
                    _lastWeeklyPrizeAward.value = award
                    _statusMessage.value = "#${award.rank} Player of the Week! Awarded ${award.prize.summaryText()}."
                }
            }.onFailure {
                claimingWeeklyPrizeKeys.remove(prevWeekKey)
            }
        }
    }

    private fun refreshPendingCount() {
        _pendingSyncCount.value = syncQueue?.count(currentUserId) ?: 0
    }

    fun startChallengeRun(challenge: BloodChallenge) {
        _activeChallenge.value = challenge
        _lastRunSummary.value = null
    }

    fun clearActiveChallenge() {
        _activeChallenge.value = null
    }

    fun clearLastSummary() {
        _lastRunSummary.value = null
    }

    fun consumeStatusMessage() {
        _statusMessage.value = null
    }

    /** Flushes any queued offline runs to Firestore (deduplicated by runId on server). */
    fun retryPendingSync() {
        val queue = syncQueue ?: return
        if (_syncBusy.value) return
        val pending = queue.getPending(currentUserId)
        if (pending.isEmpty()) {
            refreshPendingCount()
            return
        }
        viewModelScope.launch {
            _syncBusy.value = true
            var syncedAny = 0
            for (item in pending) {
                val res = repository.recordCompletedRun(
                    userId = currentUserId,
                    runId = item.runId,
                    currentProfile = cachedProfile,
                    score = item.score,
                    blood = item.blood,
                    batFriends = item.batFriends,
                    bestCombo = item.bestCombo,
                    dragonsSurvived = item.dragonsSurvived,
                    inversions = item.inversions,
                    distance = item.distance,
                    activeChallenge = item.toChallengeOrNull(),
                )
                if (res.isSuccess) {
                    queue.remove(currentUserId, item.runId)
                    syncedAny++
                    val syncedSummary = res.getOrNull()
                    if (syncedSummary != null && _lastRunSummary.value?.runId == item.runId) {
                        _lastRunSummary.value = syncedSummary
                    }
                } else {
                    queue.markAttempt(currentUserId, item.runId)
                }
            }
            refreshPendingCount()
            _syncBusy.value = false
            if (syncedAny > 0) {
                _statusMessage.value = "Synced $syncedAny saved run${if (syncedAny == 1) "" else "s"} to cloud."
            }
        }
    }

    fun onRunFinished(
        score: Long,
        blood: Long,
        batFriends: Long,
        bestCombo: Long,
        dragonsSurvived: Long,
        inversions: Long,
        distance: Long,
        runId: String = PendingRun.newRunId(),
    ) {
        if (lastSubmittedRunId == runId) return
        lastSubmittedRunId = runId

        val currentChal = _activeChallenge.value
        val pendingItem = PendingRun(
            runId = runId,
            userId = currentUserId,
            score = score.coerceAtLeast(0L),
            blood = blood.coerceAtLeast(0L),
            batFriends = batFriends.coerceAtLeast(0L),
            bestCombo = bestCombo.coerceAtLeast(0L),
            dragonsSurvived = dragonsSurvived.coerceAtLeast(0L),
            inversions = inversions.coerceAtLeast(0L),
            distance = distance.coerceAtLeast(0L),
            challengeId = currentChal?.id,
            challengeCreatorId = currentChal?.creatorId,
            challengeCreatorName = currentChal?.creatorName,
            challengeCreatorScore = currentChal?.creatorScore ?: 0L,
            challengeWagerBlood = currentChal?.wagerBlood ?: 0L,
        )

        // Persist immediately before network write so completed runs are never lost
        syncQueue?.enqueue(pendingItem)
        syncQueue?.clearDraftGameOver(currentUserId)
        refreshPendingCount()

        val immediate = RunSummary(
            score = score,
            blood = blood,
            batFriends = batFriends,
            bestCombo = bestCombo,
            dragonsSurvived = dragonsSurvived,
            inversions = inversions,
            distance = distance,
            isNewBest = score > cachedProfile.highScore,
            newlyUnlocked = emptyList(),
            bonusBloodFromAchievements = 0L,
            challengeId = currentChal?.id,
            challengeWon = currentChal?.let { score > it.creatorScore },
            challengeWager = currentChal?.wagerBlood ?: 0L,
            challengeOpponentName = currentChal?.creatorName ?: "",
            challengeTargetScore = currentChal?.creatorScore ?: 0L,
            runId = runId,
            syncStatus = SyncStatus.PENDING_SYNC,
        )
        _lastRunSummary.value = immediate
        _savingRun.value = true

        viewModelScope.launch {
            val result = repository.recordCompletedRun(
                userId = currentUserId,
                runId = runId,
                currentProfile = cachedProfile,
                score = score,
                blood = blood,
                batFriends = batFriends,
                bestCombo = bestCombo,
                dragonsSurvived = dragonsSurvived,
                inversions = inversions,
                distance = distance,
                activeChallenge = currentChal,
            )
            result.onSuccess { syncedSummary ->
                syncQueue?.remove(currentUserId, runId)
                refreshPendingCount()
                _lastRunSummary.value = syncedSummary.copy(
                    runId = runId,
                    syncStatus = SyncStatus.SYNCED,
                )
                if (currentChal != null) {
                    _activeChallenge.value = null
                }
            }.onFailure { err ->
                syncQueue?.markAttempt(currentUserId, runId)
                refreshPendingCount()
                _lastRunSummary.value = immediate.copy(syncStatus = SyncStatus.PENDING_SYNC)
                Log.w(TAG, "Run queued for retry: $runId", err)
                _statusMessage.value = "Saved locally — will sync to cloud when back online."
            }
            _savingRun.value = false
        }
    }

    fun claimDailyQuest(
        slotKey: String,
        onClaimed: ((com.example.data.DailyChallengeDef) -> Unit)? = null,
    ) {
        val today = BoostCalendar.todayKey()
        val quest = DailyChallengeSystem.challengesForDay(today)
            .firstOrNull { it.slotKey == slotKey } ?: return
        if (DailyChallengeSystem.isQuestClaimed(cachedProfile, quest, today)) return
        if (!DailyChallengeSystem.isQuestCompleted(cachedProfile, quest, today)) {
            _statusMessage.value = "Complete this quest objective first!"
            return
        }
        viewModelScope.launch {
            repository.claimDailyQuest(currentUserId, slotKey, today)
                .onSuccess { def ->
                    _statusMessage.value = "Quest claimed! +${def.rewardCoins} Coins & +${def.rewardBlood} Blood!"
                    onClaimed?.invoke(def)
                }
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not claim daily quest."
                }
        }
    }

    fun claimDailyChallenge() = claimDailyQuest("q0")

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSoundEnabled(currentUserId, enabled).onFailure {
                _statusMessage.value = "Could not update audio setting."
            }
        }
    }

    fun toggleEffects(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateEffectsEnabled(currentUserId, enabled).onFailure {
                _statusMessage.value = "Could not update sound effects setting."
            }
        }
    }

    fun updateLanguage(code: String) {
        cachedProfile = cachedProfile.copy(languageCode = code)
        viewModelScope.launch {
            repository.updateLanguage(currentUserId, code).onFailure {
                _statusMessage.value = "Could not update language setting."
            }
        }
    }

    fun updateProfileInfo(newName: String, avatarPreset: String) {
        val cleanedName = newName.trim().ifBlank { cachedProfile.displayName }.take(28)
        val snapshotBefore = cachedProfile
        cachedProfile = cachedProfile.copy(displayName = cleanedName, avatarPreset = avatarPreset)
        viewModelScope.launch {
            repository.updateProfileInfo(currentUserId, snapshotBefore, cleanedName, avatarPreset)
                .onSuccess {
                    _statusMessage.value = "Profile updated!"
                }
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not update profile."
                }
        }
    }

    fun claimDailyRoulette(reward: RouletteReward) {
        val today = BoostCalendar.todayKey()
        if (cachedProfile.hasClaimedRouletteToday(today)) return
        val snapshotBefore = cachedProfile
        viewModelScope.launch {
            repository.claimDailyRoulette(
                userId = currentUserId,
                currentProfile = snapshotBefore,
                coinsBonus = reward.coinsBonus,
                bloodBonus = reward.bloodBonus,
                boostBonus = reward.boostBonus,
                extraBoostBonuses = reward.extraBoostBonuses,
                today = today,
            ).onSuccess {
                _statusMessage.value = if (reward.isBoomSurprise) {
                    "SURPRISE! +${reward.coinsBonus} Coins, +${reward.bloodBonus} Blood & +1 Heart/Shield/Magnet!"
                } else {
                    "Daily Roulette: ${reward.label} ${reward.subLabel}!"
                }
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not claim Daily Roulette."
            }
        }
    }

    fun selectSkin(
        skin: BatSkin,
        onUnlocked: ((BatSkin) -> Unit)? = null,
    ) {
        val alreadyOwned = cachedProfile.isSkinUnlocked(skin)
        if (!alreadyOwned && (cachedProfile.totalBlood < skin.bloodCost || cachedProfile.totalBatFriends < skin.friendCost)) {
            _statusMessage.value = "Need ${skin.bloodCost} Blood & ${skin.friendCost} Bat Friends to unlock ${skin.title}."
            return
        }
        viewModelScope.launch {
            repository.selectSkin(currentUserId, cachedProfile, skin).onSuccess { purchased ->
                if (purchased) {
                    _statusMessage.value = "Unlocked ${skin.title}! (${skin.powerLabel})"
                    onUnlocked?.invoke(skin)
                } else {
                    _statusMessage.value = "${skin.title} equipped! (${skin.powerLabel})"
                }
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not equip skin."
            }
        }
    }

    fun buyBoost(type: BoostType) {
        val currentLevel = cachedProfile.boostLevel(type)
        val boughtToday = cachedProfile.purchasedCountToday(type)
        val usedToday = cachedProfile.usedCountToday(type)
        if (currentLevel >= UserProfile.MAX_BOOST_LEVEL) {
            _statusMessage.value = "${type.title} is already full (3/3)!"
            return
        }
        if (usedToday >= UserProfile.MAX_BOOST_LEVEL) {
            _statusMessage.value = "${type.title} max used today — wait until tomorrow!"
            return
        }
        if (boughtToday >= UserProfile.MAX_BOOST_LEVEL) {
            _statusMessage.value = "${type.title} max bought today (3/3) — wait until tomorrow!"
            return
        }
        if (cachedProfile.coins < type.coinCost) {
            _statusMessage.value = "Need ${type.coinCost} Coins for ${type.title}. You have ${cachedProfile.coins} Coins."
            return
        }
        val nextLevel = (currentLevel + 1).coerceAtMost(UserProfile.MAX_BOOST_LEVEL)
        viewModelScope.launch {
            repository.buyBoost(currentUserId, cachedProfile, type).onSuccess {
                _statusMessage.value = "${type.title} stocked ($nextLevel/${UserProfile.MAX_BOOST_LEVEL})! Tap in-game to use."
            }.onFailure { err ->
                _statusMessage.value = err.message ?: "Could not buy ${type.title}."
            }
        }
    }

    fun useBoostInGame(type: BoostType): Boolean {
        if (!cachedProfile.canUseBoostNow(type)) return false
        val today = BoostCalendar.todayKey()
        val baseUsed = if (cachedProfile.boostDay == today) cachedProfile.boostUsedToday else emptyMap()
        val nextUsedCount = (cachedProfile.usedCountToday(type, today) + 1L)
            .coerceAtMost(UserProfile.MAX_BOOST_LEVEL.toLong())
        val nextLevel = (cachedProfile.boostLevel(type) - 1).coerceAtLeast(0)
        val snapshotBefore = cachedProfile
        cachedProfile = when (type) {
            BoostType.HEART -> cachedProfile.copy(extraLives = nextLevel, boostDay = today, boostUsedToday = baseUsed + (type.id to nextUsedCount))
            BoostType.SHIELD -> cachedProfile.copy(shieldCharges = nextLevel, boostDay = today, boostUsedToday = baseUsed + (type.id to nextUsedCount))
            BoostType.MAGNET -> cachedProfile.copy(magnetLevel = nextLevel, boostDay = today, boostUsedToday = baseUsed + (type.id to nextUsedCount))
            BoostType.DOUBLE_X2 -> cachedProfile.copy(doubleScoreLevel = nextLevel, boostDay = today, boostUsedToday = baseUsed + (type.id to nextUsedCount))
        }
        viewModelScope.launch {
            repository.useBoostCharge(currentUserId, snapshotBefore, type, today)
                .onFailure { err ->
                    Log.w(TAG, "Could not consume boost charge", err)
                }
        }
        return true
    }

    fun spendForRevive(useBlood: Boolean, cost: Long): Boolean {
        if (cost <= 0L) return false
        val snapshotBefore = cachedProfile
        if (useBlood) {
            if (snapshotBefore.totalBlood < cost) return false
            cachedProfile = snapshotBefore.copy(totalBlood = (snapshotBefore.totalBlood - cost).coerceAtLeast(0L))
        } else {
            if (snapshotBefore.coins < cost) return false
            cachedProfile = snapshotBefore.copy(coins = (snapshotBefore.coins - cost).coerceAtLeast(0L))
        }
        viewModelScope.launch {
            repository.spendForRevive(currentUserId, snapshotBefore, useBlood, cost)
                .onFailure { err ->
                    Log.w(TAG, "Could not spend currency for revive", err)
                }
        }
        return true
    }

    fun postChallenge(targetScore: Long, wagerBlood: Long) {
        if (_arenaActionInFlight.value) return
        if (targetScore <= 0L) {
            _statusMessage.value = "Fly at least once to set a target score!"
            return
        }
        if (cachedProfile.totalBlood < wagerBlood) {
            _statusMessage.value = "Need $wagerBlood Blood to post this duel."
            return
        }
        viewModelScope.launch {
            _arenaActionInFlight.value = true
            repository.createChallenge(currentUserId, cachedProfile, targetScore, wagerBlood)
                .onSuccess {
                    _statusMessage.value = "Challenge posted! $wagerBlood Blood locked in escrow."
                }
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not post challenge."
                }
            _arenaActionInFlight.value = false
        }
    }

    /** Atomically locks the opponent's matching Blood wager BEFORE launching the duel run. */
    fun acceptChallenge(challenge: BloodChallenge, onAccepted: (BloodChallenge) -> Unit) {
        if (_arenaActionInFlight.value) return
        if (cachedProfile.totalBlood < challenge.wagerBlood) {
            _statusMessage.value = "Need ${challenge.wagerBlood} Blood to accept this duel."
            return
        }
        viewModelScope.launch {
            _arenaActionInFlight.value = true
            repository.acceptChallenge(currentUserId, cachedProfile, challenge.id)
                .onSuccess { locked ->
                    startChallengeRun(locked)
                    onAccepted(locked)
                }
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not accept duel."
                }
            _arenaActionInFlight.value = false
        }
    }

    fun claimChallengeReward(challengeId: String, silentIfZero: Boolean = false) {
        if (challengeId.isBlank() || challengeId in claimingChallengeIds) return
        claimingChallengeIds.add(challengeId)
        viewModelScope.launch {
            repository.claimChallengeReward(currentUserId, challengeId)
                .onSuccess { payout ->
                    if (payout > 0L) {
                        _statusMessage.value = "Duel Victory! Claimed +$payout Blood pot!"
                    } else if (!silentIfZero) {
                        _statusMessage.value = "Reward already claimed."
                    }
                }
                .onFailure { err ->
                    claimingChallengeIds.remove(challengeId)
                    if (!silentIfZero) {
                        _statusMessage.value = err.message ?: "Could not claim duel reward."
                    }
                }
        }
    }

    fun deleteChallenge(challengeId: String) {
        if (_arenaActionInFlight.value) return
        viewModelScope.launch {
            _arenaActionInFlight.value = true
            repository.deleteOpenChallenge(currentUserId, challengeId)
                .onSuccess {
                    _statusMessage.value = "Challenge cancelled and Blood wager refunded."
                }
                .onFailure { err ->
                    _statusMessage.value = err.message ?: "Could not cancel challenge."
                }
            _arenaActionInFlight.value = false
        }
    }

    suspend fun submitSupportTicket(
        senderEmail: String,
        description: String,
        attachmentBase64: String? = null,
    ): Result<Unit> = repository.submitSupportTicket(
        userId = currentUserId,
        senderEmail = senderEmail,
        description = description,
        attachmentBase64 = attachmentBase64,
    )

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private companion object {
        const val TAG = "MainViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
