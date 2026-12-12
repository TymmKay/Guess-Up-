package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.CharadesCard
import com.example.data.KenyanCategory
import com.example.data.KenyanDecks
import com.example.data.LeaderboardEntry
import com.example.data.LeaderboardRepository
import com.example.data.PlayMode
import com.example.data.PreferencesRepository
import com.example.data.TiltSensitivity
import com.example.data.UserGameSettings
import com.example.data.UserMatchRecord
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class TeamState(
    val id: Int,
    val name: String,
    val colorIndex: Int,
    val score: Int = 0,
    val correctTotal: Int = 0,
    val passTotal: Int = 0,
    val bestRound: Int = 0
)

data class PlayedCardResult(
    val card: CharadesCard,
    val isCorrect: Boolean
)

enum class GamePhase {
    IDLE,
    READY_HANDOFF,
    COUNTDOWN,
    PLAYING,
    ROUND_REVIEW,
    MATCH_FINALE
}

enum class GestureFlash {
    NONE,
    CORRECT,
    PASS
}

data class ActiveMatchState(
    val phase: GamePhase = GamePhase.IDLE,
    val category: KenyanCategory = KenyanDecks.categories.first(),
    val playMode: PlayMode = PlayMode.QUICK_DESCRIBE,
    val teams: List<TeamState> = defaultTeams(2),
    val roundsPerTeam: Int = 2,
    val roundSeconds: Int = 60,
    val passPenaltyEnabled: Boolean = false,
    val maxPassesPerTurn: Int = 0,
    val isGuestMatch: Boolean = false,
    val currentRoundNumber: Int = 1,
    val currentTeamIndex: Int = 0,
    val countdownValue: Int = 3,
    val remainingSeconds: Int = 60,
    val isPaused: Boolean = false,
    val showCardClue: Boolean = false,
    val deckQueue: List<CharadesCard> = emptyList(),
    val deckCursor: Int = 0,
    val currentTurnResults: List<PlayedCardResult> = emptyList(),
    val gestureFlash: GestureFlash = GestureFlash.NONE,
    val isSubmittingMatch: Boolean = false,
    val matchSavedToLeaderboard: Boolean = false,
    val submitErrorMessage: String? = null
) {
    val currentTeam: TeamState
        get() = teams.getOrElse(currentTeamIndex) { teams.first() }

    val currentCard: CharadesCard?
        get() = deckQueue.getOrNull(deckCursor)

    val turnCorrectCount: Int
        get() = currentTurnResults.count { it.isCorrect }

    val turnPassCount: Int
        get() = currentTurnResults.count { !it.isCorrect }

    val turnScore: Int
        get() = if (passPenaltyEnabled) (turnCorrectCount - turnPassCount).coerceAtLeast(0) else turnCorrectCount

    val passesRemaining: Int?
        get() = if (maxPassesPerTurn > 0) (maxPassesPerTurn - turnPassCount).coerceAtLeast(0) else null

    val canPass: Boolean
        get() = passesRemaining?.let { it > 0 } ?: true
}

private fun defaultTeams(count: Int): List<TeamState> {
    val presetNames = listOf("Team 1", "Team 2", "Team 3", "Team 4", "Team 5", "Team 6")
    return (0 until count.coerceIn(1, 6)).map { idx ->
        TeamState(
            id = idx,
            name = presetNames[idx],
            colorIndex = idx
        )
    }
}

class ChezaViewModel(
    private val leaderboardRepository: LeaderboardRepository?,
    private val preferencesRepository: PreferencesRepository,
    private val currentUserId: String,
    private val defaultDisplayName: String
) : ViewModel() {

    val isGuest: Boolean = leaderboardRepository == null

    val settings: StateFlow<UserGameSettings> = preferencesRepository.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UserGameSettings()
        )

    val categories: StateFlow<List<KenyanCategory>> =
        MutableStateFlow(KenyanDecks.allPlayableCategories).asStateFlow()

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> =
        if (leaderboardRepository == null) {
            MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            leaderboardRepository.observeGlobalLeaderboard()
                .map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { entries ->
                    UiState.Success(entries)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing leaderboard", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load global leaderboard."))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    val userMatchesState: StateFlow<UiState<List<UserMatchRecord>>> =
        if (leaderboardRepository == null) {
            MutableStateFlow<UiState<List<UserMatchRecord>>>(UiState.Success(emptyList())).asStateFlow()
        } else {
            leaderboardRepository.observeUserMatches(currentUserId)
                .map<List<UserMatchRecord>, UiState<List<UserMatchRecord>>> { records ->
                    UiState.Success(records)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val rootError = firestoreError ?: error
                    Log.w(TAG, "Error observing match history", rootError)
                    emit(UiState.Error(rootError.message ?: "Unable to load match history."))
                }
                .stateIn(
                    scope = viewModelScope,
                    started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                    initialValue = UiState.Loading
                )
        }

    private val _selectedCategoryId = MutableStateFlow(KenyanDecks.categories.first().id)
    val selectedCategoryId: StateFlow<String> = _selectedCategoryId.asStateFlow()

    private val _configuredTeams = MutableStateFlow(defaultTeams(2))
    val configuredTeams: StateFlow<List<TeamState>> = _configuredTeams.asStateFlow()

    private val _matchState = MutableStateFlow(ActiveMatchState())
    val matchState: StateFlow<ActiveMatchState> = _matchState.asStateFlow()

    private val _nicknameMessage = MutableStateFlow<String?>(null)
    val nicknameMessage: StateFlow<String?> = _nicknameMessage.asStateFlow()

    private val recentlyPlayedWords = mutableSetOf<String>()

    private var timerJob: Job? = null
    private var flashJob: Job? = null

    fun selectCategory(categoryId: String) {
        _selectedCategoryId.value = categoryId
    }

    fun getCategory(categoryId: String): KenyanCategory {
        return categories.value.firstOrNull { it.id == categoryId }
            ?: KenyanDecks.getCategoryById(categoryId)
    }

    fun setTeamCount(count: Int) {
        val target = count.coerceIn(1, 6)
        val current = _configuredTeams.value
        val presets = listOf("Team 1", "Team 2", "Team 3", "Team 4", "Team 5", "Team 6")
        _configuredTeams.value = (0 until target).map { idx ->
            current.getOrNull(idx)?.copy(score = 0, correctTotal = 0, passTotal = 0, bestRound = 0)
                ?: TeamState(id = idx, name = presets[idx], colorIndex = idx)
        }
    }

    fun updateTeamName(index: Int, name: String) {
        val trimmed = name.take(24)
        _configuredTeams.update { list ->
            list.mapIndexed { idx, team ->
                if (idx == index) team.copy(name = trimmed) else team
            }
        }
    }

    fun setRoundSeconds(seconds: Int) {
        viewModelScope.launch {
            preferencesRepository.saveRoundSeconds(seconds.coerceIn(10, 300))
        }
    }

    fun setRoundsPerTeam(rounds: Int) {
        viewModelScope.launch {
            preferencesRepository.saveRoundsPerTeam(rounds.coerceIn(1, 5))
        }
    }

    fun setPlayMode(mode: PlayMode) {
        viewModelScope.launch {
            preferencesRepository.savePlayMode(mode)
        }
    }

    fun setTiltEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.saveTiltEnabled(enabled) }
    }

    fun setTiltSensitivity(sensitivity: TiltSensitivity) {
        viewModelScope.launch { preferencesRepository.saveTiltSensitivity(sensitivity) }
    }

    fun setShowCluesByDefault(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.saveShowCluesByDefault(enabled) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.saveSoundEnabled(enabled) }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.saveHapticsEnabled(enabled) }
    }

    fun setTouchControlsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.saveTouchControlsEnabled(enabled) }
    }

    fun setPassPenaltyEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.savePassPenaltyEnabled(enabled) }
    }

    fun setMaxPassesPerTurn(maxPasses: Int) {
        viewModelScope.launch { preferencesRepository.saveMaxPassesPerTurn(maxPasses) }
    }

    fun updatePlayerNickname(newName: String) {
        val cleaned = newName.trim().take(30)
        if (cleaned.length < 2) {
            _nicknameMessage.value = "Nickname must be at least 2 characters."
            return
        }
        viewModelScope.launch {
            preferencesRepository.saveCustomNickname(cleaned)
            val repo = leaderboardRepository
            if (repo == null) {
                _nicknameMessage.value = "Saved locally; sign in to sync globally."
                return@launch
            }
            val result = repo.updatePlayerNickname(cleaned)
            _nicknameMessage.value = result.fold(
                onSuccess = { "Leaderboard nickname updated!" },
                onFailure = { it.localizedMessage ?: "Saved locally; sync failed." }
            )
        }
    }

    fun clearNicknameMessage() {
        _nicknameMessage.value = null
    }

    private fun buildUnseenFirstDeck(cards: List<CharadesCard>): List<CharadesCard> {
        val (seen, unseen) = cards.partition { it.word in recentlyPlayedWords }
        return if (unseen.isEmpty()) {
            recentlyPlayedWords.removeAll(cards.map { it.word }.toSet())
            cards.shuffled()
        } else {
            unseen.shuffled() + seen.shuffled()
        }
    }

    fun startNewMatch(
        categoryId: String = _selectedCategoryId.value,
        autoStartCountdown: Boolean = true,
        onCountdownTick: () -> Unit = {},
        onRoundEnded: () -> Unit = {}
    ) {
        timerJob?.cancel()
        flashJob?.cancel()
        val category = getCategory(categoryId)
        val currentSettings = settings.value
        val presets = listOf("Team 1", "Team 2", "Team 3", "Team 4", "Team 5", "Team 6")
        val cleanTeams = _configuredTeams.value.mapIndexed { index, team ->
            val fallback = presets.getOrElse(index) { "Team ${index + 1}" }
            team.copy(
                name = team.name.trim().ifBlank { fallback },
                score = 0,
                correctTotal = 0,
                passTotal = 0,
                bestRound = 0
            )
        }
        val shuffledDeck = buildUnseenFirstDeck(category.cards)
        _matchState.value = ActiveMatchState(
            phase = if (autoStartCountdown) GamePhase.COUNTDOWN else GamePhase.READY_HANDOFF,
            category = category,
            playMode = currentSettings.playMode,
            teams = cleanTeams,
            roundsPerTeam = currentSettings.roundsPerTeam,
            roundSeconds = currentSettings.roundSeconds,
            passPenaltyEnabled = currentSettings.passPenaltyEnabled,
            maxPassesPerTurn = currentSettings.maxPassesPerTurn,
            isGuestMatch = isGuest,
            currentRoundNumber = 1,
            currentTeamIndex = 0,
            countdownValue = 3,
            remainingSeconds = currentSettings.roundSeconds,
            isPaused = false,
            showCardClue = currentSettings.showCluesByDefault,
            deckQueue = shuffledDeck,
            deckCursor = 0,
            currentTurnResults = emptyList(),
            gestureFlash = GestureFlash.NONE,
            isSubmittingMatch = false,
            matchSavedToLeaderboard = false,
            submitErrorMessage = null
        )

        if (autoStartCountdown) {
            beginTurnCountdown(onCountdownTick, onRoundEnded)
        }
    }

    fun beginTurnCountdown(onCountdownTick: () -> Unit, onRoundEnded: () -> Unit) {
        timerJob?.cancel()
        _matchState.update { state ->
            val replenishedQueue = if (state.deckCursor + 8 >= state.deckQueue.size) {
                state.deckQueue + buildUnseenFirstDeck(state.category.cards)
            } else {
                state.deckQueue
            }
            state.copy(
                phase = GamePhase.COUNTDOWN,
                countdownValue = 3,
                remainingSeconds = state.roundSeconds,
                isPaused = false,
                currentTurnResults = emptyList(),
                gestureFlash = GestureFlash.NONE,
                deckQueue = replenishedQueue
            )
        }

        timerJob = viewModelScope.launch {
            for (count in 3 downTo 1) {
                _matchState.update { it.copy(countdownValue = count) }
                onCountdownTick()
                delay(650L)
            }
            _matchState.update { it.copy(phase = GamePhase.PLAYING) }
            while (_matchState.value.remainingSeconds > 0 && _matchState.value.phase == GamePhase.PLAYING) {
                if (_matchState.value.isPaused) {
                    delay(200L)
                    continue
                }
                val sec = _matchState.value.remainingSeconds
                if (sec <= 5) {
                    onCountdownTick()
                }
                delay(1000L)
                if (!_matchState.value.isPaused && _matchState.value.phase == GamePhase.PLAYING) {
                    _matchState.update { it.copy(remainingSeconds = (it.remainingSeconds - 1).coerceAtLeast(0)) }
                }
            }
            if (_matchState.value.phase == GamePhase.PLAYING) {
                _matchState.update { it.copy(remainingSeconds = 0, phase = GamePhase.ROUND_REVIEW, isPaused = false) }
                onRoundEnded()
            }
        }
    }

    fun togglePause() {
        _matchState.update { state ->
            if (state.phase == GamePhase.PLAYING) {
                state.copy(isPaused = !state.isPaused)
            } else {
                state
            }
        }
    }

    fun toggleCardClue() {
        _matchState.update { it.copy(showCardClue = !it.showCardClue) }
    }

    fun recordCardOutcome(isCorrect: Boolean) {
        val current = _matchState.value
        if (current.phase != GamePhase.PLAYING || current.isPaused) return
        if (!isCorrect && !current.canPass) return
        val card = current.currentCard ?: return

        recentlyPlayedWords.add(card.word)

        flashJob?.cancel()
        _matchState.update { state ->
            val nextCursor = state.deckCursor + 1
            val extendedQueue = if (nextCursor + 5 >= state.deckQueue.size) {
                state.deckQueue + buildUnseenFirstDeck(state.category.cards)
            } else {
                state.deckQueue
            }
            state.copy(
                currentTurnResults = state.currentTurnResults + PlayedCardResult(card, isCorrect),
                deckCursor = nextCursor,
                deckQueue = extendedQueue,
                gestureFlash = if (isCorrect) GestureFlash.CORRECT else GestureFlash.PASS
            )
        }

        flashJob = viewModelScope.launch {
            delay(220L)
            _matchState.update { it.copy(gestureFlash = GestureFlash.NONE) }
        }
    }

    fun toggleTurnResultAt(index: Int) {
        _matchState.update { state ->
            if (state.phase != GamePhase.ROUND_REVIEW) return@update state
            val updated = state.currentTurnResults.mapIndexed { idx, result ->
                if (idx == index) result.copy(isCorrect = !result.isCorrect) else result
            }
            state.copy(currentTurnResults = updated)
        }
    }

    fun endRoundEarly(onRoundEnded: () -> Unit) {
        if (_matchState.value.phase != GamePhase.PLAYING) return
        timerJob?.cancel()
        _matchState.update { it.copy(phase = GamePhase.ROUND_REVIEW, isPaused = false) }
        onRoundEnded()
    }

    fun confirmTurnAndAdvance() {
        val state = _matchState.value
        if (state.phase != GamePhase.ROUND_REVIEW) return

        val turnCorrect = state.turnCorrectCount
        val turnPass = state.turnPassCount
        val turnScore = state.turnScore

        val updatedTeams = state.teams.mapIndexed { idx, team ->
            if (idx == state.currentTeamIndex) {
                team.copy(
                    score = team.score + turnScore,
                    correctTotal = team.correctTotal + turnCorrect,
                    passTotal = team.passTotal + turnPass,
                    bestRound = maxOf(team.bestRound, turnScore)
                )
            } else {
                team
            }
        }

        val isLastTeamInRound = state.currentTeamIndex + 1 >= updatedTeams.size
        val isLastRound = state.currentRoundNumber >= state.roundsPerTeam

        if (isLastTeamInRound && isLastRound) {
            _matchState.update {
                it.copy(
                    teams = updatedTeams,
                    phase = GamePhase.MATCH_FINALE
                )
            }
            submitMatchToLeaderboard()
        } else {
            val nextTeamIndex = if (isLastTeamInRound) 0 else state.currentTeamIndex + 1
            val nextRoundNumber = if (isLastTeamInRound) state.currentRoundNumber + 1 else state.currentRoundNumber
            _matchState.update {
                it.copy(
                    teams = updatedTeams,
                    currentTeamIndex = nextTeamIndex,
                    currentRoundNumber = nextRoundNumber,
                    phase = GamePhase.READY_HANDOFF,
                    remainingSeconds = state.roundSeconds,
                    isPaused = false,
                    currentTurnResults = emptyList(),
                    gestureFlash = GestureFlash.NONE
                )
            }
        }
    }

    fun submitMatchToLeaderboard() {
        val state = _matchState.value
        if (state.isSubmittingMatch || state.matchSavedToLeaderboard) return

        val repo = leaderboardRepository
        if (repo == null) {
            _matchState.update {
                it.copy(
                    isSubmittingMatch = false,
                    matchSavedToLeaderboard = false,
                    submitErrorMessage = "Guest mode — sign in anytime to sync scores."
                )
            }
            return
        }

        val sortedTeams = state.teams.sortedByDescending { it.score }
        val winner = sortedTeams.first()
        val bestRoundOverall = state.teams.maxOfOrNull { it.bestRound } ?: 0
        val totalCorrect = state.teams.sumOf { it.correctTotal }
        val totalPassed = state.teams.sumOf { it.passTotal }
        val totalPointsScored = state.teams.sumOf { it.score }
        val summaries = sortedTeams.map { "${it.name}: ${it.score} pts" }
        val effectivePlayerName = settings.value.customNickname.trim().ifBlank {
            defaultDisplayName.ifBlank { "Player" }
        }

        _matchState.update { it.copy(isSubmittingMatch = true, submitErrorMessage = null) }
        viewModelScope.launch {
            val result = repo.submitMatchResult(
                playerName = effectivePlayerName,
                categoryId = state.category.id,
                categoryName = state.category.title,
                winningTeam = winner.name,
                winningScore = winner.score,
                bestRoundScore = bestRoundOverall,
                totalMatchPoints = totalPointsScored,
                teamSummaries = summaries,
                roundSeconds = state.roundSeconds,
                totalCorrect = totalCorrect,
                totalPassed = totalPassed
            )
            result.fold(
                onSuccess = {
                    _matchState.update {
                        it.copy(
                            isSubmittingMatch = false,
                            matchSavedToLeaderboard = true,
                            submitErrorMessage = null
                        )
                    }
                },
                onFailure = { err ->
                    _matchState.update {
                        it.copy(
                            isSubmittingMatch = false,
                            matchSavedToLeaderboard = false,
                            submitErrorMessage = err.localizedMessage ?: "Failed to sync score to leaderboard."
                        )
                    }
                }
            )
        }
    }

    fun abortActiveMatch() {
        timerJob?.cancel()
        flashJob?.cancel()
        _matchState.value = ActiveMatchState()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        flashJob?.cancel()
    }

    companion object {
        private const val TAG = "ChezaViewModel"
        private const val STOP_TIMEOUT_MILLIS = 5000L

        fun factory(
            leaderboardRepository: LeaderboardRepository?,
            preferencesRepository: PreferencesRepository,
            currentUserId: String,
            defaultDisplayName: String
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ChezaViewModel(
                    leaderboardRepository = leaderboardRepository,
                    preferencesRepository = preferencesRepository,
                    currentUserId = currentUserId,
                    defaultDisplayName = defaultDisplayName
                ) as T
            }
        }
    }
}
