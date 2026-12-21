package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.AiDifficulty
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.BotStyle
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.ChessAiEngine
import com.example.chess.ChessBoard
import com.example.chess.ChessBot
import com.example.chess.ChessMove
import com.example.chess.ChessPuzzle
import com.example.chess.ChessVariant
import com.example.chess.EvaluationResult
import com.example.chess.GameReviewEngine
import com.example.chess.GameReviewSummary
import com.example.chess.GameStatus
import com.example.chess.MoveQuality
import com.example.chess.OddsMode
import com.example.chess.PieceColor
import com.example.chess.PiecePreset
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.PieceType
import com.example.chess.ProfileFrame
import com.example.chess.PuzzleCategory
import com.example.chess.PuzzleLibrary
import com.example.chess.SoundPack
import com.example.chess.Square
import com.example.chess.TimeControl
import com.example.chess.VariantHelper
import com.example.chess.AmbientLoop
import com.example.chess.AntichessHelper
import com.example.chess.BlunderCard
import com.example.chess.CrazyhouseHelper
import com.example.chess.FogOfWarHelper
import com.example.chess.Piece
import com.example.chess.RepertoireNode
import com.example.chess.TournamentBracket
import com.example.chess.TournamentMatch
import com.example.chess.guessBlunderMotif
import com.example.chess.isGameOver
import com.example.util.AmbientAudioManager
import com.example.widget.MonarchWidgetProvider
import com.example.data.AiCoachRepository
import com.example.data.AiCoachState
import com.example.data.BoardScanUiState
import com.example.data.BoardScannerRepository
import com.example.data.DailyProgress
import com.example.data.LeaderboardEntry
import com.example.data.LocalPrefs
import com.example.data.MonarchRepository
import com.example.data.OnlineMatch
import com.example.data.PreferencesManager
import com.example.data.SavedGame
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.util.ChessSoundManager
import com.example.util.MoveNotificationManager
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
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
import kotlinx.coroutines.withContext
import kotlin.math.pow

enum class ActiveGameMode {
    AI,
    ONLINE,
    PASS_AND_PLAY
}

data class MoveRecord(
    val san: String,
    val uci: String,
    val fenAfter: String,
    val move: ChessMove,
    val quality: MoveQuality? = null
)

data class ActiveGameState(
    val mode: ActiveGameMode = ActiveGameMode.AI,
    val board: ChessBoard = ChessBoard.fromFen(ChessBoard.STARTING_FEN),
    val status: GameStatus = GameStatus.IN_PROGRESS,
    val playerColor: PieceColor = PieceColor.WHITE,
    val opponentName: String = "Astra",
    val opponentRating: Int = 1250,
    val bot: ChessBot? = null,
    val difficulty: AiDifficulty = AiDifficulty.INTERMEDIATE,
    val timeControl: TimeControl = TimeControl.BLITZ_5_0,
    val whiteClockMs: Long = 300_000L,
    val blackClockMs: Long = 300_000L,
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val lastMove: ChessMove? = null,
    val history: List<MoveRecord> = emptyList(),
    val boardSnapshots: List<ChessBoard> = listOf(ChessBoard.fromFen(ChessBoard.STARTING_FEN)),
    val flipped: Boolean = false,
    val thinking: Boolean = false,
    val showEvalBar: Boolean = false,
    val liveEval: EvaluationResult? = null,
    val hintMove: ChessMove? = null,
    val pendingPromotion: Pair<Square, Square>? = null,
    val onlineRoomCode: String? = null,
    val onlineStatus: String = "",
    val onlineDrawOfferedBy: String = "",
    val gameOverTitle: String? = null,
    val gameOverReason: String? = null,
    val resultRecorded: Boolean = false,
    val lastRatingDelta: Long = 0L,
    val premove: Pair<Square, Square>? = null,
    val variant: ChessVariant = ChessVariant.STANDARD,
    val oddsMode: OddsMode = OddsMode.STANDARD,
    val bossIndex: Int = -1,
    val customIncrementMs: Long? = null,
    val capturedByWhite: List<PieceType> = emptyList(),
    val capturedByBlack: List<PieceType> = emptyList(),
    val userArrows: List<Pair<Square, Square>> = emptyList(),
    val reactionMessage: String? = null,
    // Monarch 3.0 variant & FX state
    val whiteChecksGiven: Int = 0,
    val blackChecksGiven: Int = 0,
    val whitePocket: List<PieceType> = emptyList(),
    val blackPocket: List<PieceType> = emptyList(),
    val selectedPocketPiece: PieceType? = null,
    val burstEmoji: String? = null,
    val burstSeq: Int = 0
) {
    fun buildPgn(playerName: String): String {
        val white = if (playerColor == PieceColor.WHITE) playerName else opponentName
        val black = if (playerColor == PieceColor.WHITE) opponentName else playerName
        val resultToken = when {
            status == GameStatus.CHECKMATE_WHITE_WINS -> "1-0"
            status == GameStatus.CHECKMATE_BLACK_WINS -> "0-1"
            gameOverTitle == "Victory" && playerColor == PieceColor.WHITE -> "1-0"
            gameOverTitle == "Victory" && playerColor == PieceColor.BLACK -> "0-1"
            gameOverTitle == "Defeat" && playerColor == PieceColor.WHITE -> "0-1"
            gameOverTitle == "Defeat" && playerColor == PieceColor.BLACK -> "1-0"
            status.isGameOver() || gameOverTitle == "Draw" -> "1/2-1/2"
            else -> "*"
        }
        return ChessBoard.buildPgn(
            whiteName = white,
            blackName = black,
            sans = history.map { it.san },
            resultToken = resultToken,
            event = if (mode == ActiveGameMode.ONLINE) "Monarch Online" else "Monarch vs $opponentName",
            date = PuzzleLibrary.todayPgnDate()
        )
    }
}

data class PuzzleSessionState(
    val puzzle: ChessPuzzle = PuzzleLibrary.dailyPuzzle(),
    val category: PuzzleCategory = PuzzleCategory.DAILY,
    val board: ChessBoard = ChessBoard.fromFen(PuzzleLibrary.dailyPuzzle().fen),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val lastMove: ChessMove? = null,
    val hintArrow: ChessMove? = null,
    val showHintText: Boolean = false,
    val stepIndex: Int = 0,
    val solved: Boolean = false,
    val failedAttempt: Boolean = false,
    val attempts: Int = 0,
    val startedAtMs: Long = System.currentTimeMillis(),
    val rushActive: Boolean = false,
    val rushScore: Int = 0,
    val rushStrikes: Int = 0,
    val rushSecondsLeft: Int = 180,
    val feedbackMessage: String = "Find the best move."
)

data class AnalysisState(
    val boardHistory: List<ChessBoard> = listOf(ChessBoard.fromFen(ChessBoard.STARTING_FEN)),
    val moves: List<MoveRecord> = emptyList(),
    val cursorIndex: Int = 0,
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val evaluation: EvaluationResult? = null,
    val analyzing: Boolean = false,
    val showBestArrow: Boolean = true,
    val flipped: Boolean = false,
    val gameLabel: String = "Free Analysis Board",
    val linkedGameId: String? = null,
    val reviewSummary: GameReviewSummary? = null,
    val reviewComputing: Boolean = false
) {
    val currentBoard: ChessBoard get() = boardHistory.getOrElse(cursorIndex) { ChessBoard.fromFen(ChessBoard.STARTING_FEN) }
    val lastMove: ChessMove? get() = if (cursorIndex > 0) moves.getOrNull(cursorIndex - 1)?.move else null
}

class MonarchViewModel(
    private val repository: MonarchRepository?,
    private val aiCoachRepository: AiCoachRepository?,
    private val preferencesManager: PreferencesManager,
    private val appContext: Context,
    private val currentUserId: String,
    private val initialDisplayName: String,
    private val initialPhotoUrl: String?,
    private val boardScannerRepository: BoardScannerRepository? = null
) : ViewModel() {

    val soundManager = ChessSoundManager()
    val ambientAudioManager = AmbientAudioManager()

    private val _tournamentBracket = MutableStateFlow<TournamentBracket?>(null)
    val tournamentBracket: StateFlow<TournamentBracket?> = _tournamentBracket.asStateFlow()
    private var activeTournamentMatchId: String? = null

    private val _spectatedMatch = MutableStateFlow<OnlineMatch?>(null)
    val spectatedMatch: StateFlow<OnlineMatch?> = _spectatedMatch.asStateFlow()
    private val _spectatorError = MutableStateFlow<String?>(null)
    val spectatorError: StateFlow<String?> = _spectatorError.asStateFlow()
    private var spectatorJob: Job? = null

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    val localPrefs: StateFlow<LocalPrefs> = preferencesManager.prefsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), LocalPrefs())

    val profileState: StateFlow<UiState<UserProfile?>> = repository?.observeProfile(currentUserId)
        ?.map<UserProfile?, UiState<UserProfile?>> { profile ->
            profile?.let {
                soundManager.enabled = it.soundEnabled
            }
            UiState.Success(profile)
        }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load profile."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null)).asStateFlow()

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository?.observeLeaderboard(currentUserId)
        ?.map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load leaderboard."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Success(emptyList())).asStateFlow()

    val gamesHistoryState: StateFlow<UiState<List<SavedGame>>> = repository?.observeGames(currentUserId)
        ?.map<List<SavedGame>, UiState<List<SavedGame>>> { UiState.Success(it) }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load game history."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<SavedGame>>>(UiState.Success(emptyList())).asStateFlow()

    val dailyProgressState: StateFlow<UiState<List<DailyProgress>>> = repository?.observeDailyProgress(currentUserId)
        ?.map<List<DailyProgress>, UiState<List<DailyProgress>>> { UiState.Success(it) }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load daily progress."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<DailyProgress>>>(UiState.Success(emptyList())).asStateFlow()

    val myMatchesState: StateFlow<UiState<List<OnlineMatch>>> = repository?.observeMyMatches(currentUserId)
        ?.map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load matches."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<OnlineMatch>>>(UiState.Success(emptyList())).asStateFlow()

    val openLobbyState: StateFlow<UiState<List<OnlineMatch>>> = repository?.observeOpenLobby(currentUserId)
        ?.map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        ?.catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            emit(UiState.Error((firestoreError ?: error).message ?: "Failed to load open lobby."))
        }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<OnlineMatch>>>(UiState.Success(emptyList())).asStateFlow()

    private val _activeGame = MutableStateFlow<ActiveGameState?>(null)
    val activeGame: StateFlow<ActiveGameState?> = _activeGame.asStateFlow()

    private val _puzzleState = MutableStateFlow(PuzzleSessionState())
    val puzzleState: StateFlow<PuzzleSessionState> = _puzzleState.asStateFlow()

    private val _analysisState = MutableStateFlow(AnalysisState())
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    private val _aiCoachState = MutableStateFlow<AiCoachState>(AiCoachState.Idle)
    val aiCoachState: StateFlow<AiCoachState> = _aiCoachState.asStateFlow()

    private val _puzzleCoachState = MutableStateFlow<AiCoachState>(AiCoachState.Idle)
    val puzzleCoachState: StateFlow<AiCoachState> = _puzzleCoachState.asStateFlow()

    private val _boardScanState = MutableStateFlow<BoardScanUiState>(BoardScanUiState.Idle)
    val boardScanState: StateFlow<BoardScanUiState> = _boardScanState.asStateFlow()

    private var clockJob: Job? = null
    private var aiMoveJob: Job? = null
    private var onlineMatchJob: Job? = null
    private var rushTimerJob: Job? = null
    private var lastObservedMoveCounts = mutableMapOf<String, Long>()

    init {
        soundManager.attachContext(appContext)
        viewModelScope.launch {
            localPrefs.collect { prefs ->
                soundManager.enabled = prefs.soundEnabled
                soundManager.hapticsEnabled = prefs.hapticsEnabled
                soundManager.soundPack = prefs.soundPack
                soundManager.voiceCalloutsEnabled = prefs.visualSettings.voiceCallouts
            }
        }
        val repo = repository
        if (repo != null) {
            viewModelScope.launch {
                repo.ensureProfileInitialized(currentUserId, initialDisplayName, initialPhotoUrl)
                    .onSuccess { profile ->
                        soundManager.enabled = profile.soundEnabled
                        soundManager.hapticsEnabled = profile.hapticsEnabled
                        preferencesManager.save(
                            darkMode = profile.darkMode,
                            boardTheme = BoardTheme.fromNameSafe(profile.boardTheme),
                            soundEnabled = profile.soundEnabled,
                            hapticsEnabled = profile.hapticsEnabled,
                            notificationsEnabled = profile.notificationsEnabled
                        )
                    }
            }
            observeMoveAlerts()
        }
        runAnalysisEngine()
    }

    private fun currentProfile(): UserProfile {
        val state = profileState.value
        return (state as? UiState.Success)?.data ?: UserProfile(
            id = currentUserId,
            userId = currentUserId,
            displayName = initialDisplayName,
            photoUrl = initialPhotoUrl
        )
    }

    private fun observeMoveAlerts() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.observeMyMatches(currentUserId)
                .catch { /* Handled by myMatchesState */ }
                .collect { matches ->
                    val profile = currentProfile()
                    if (!profile.notificationsEnabled) return@collect
                    for (match in matches) {
                        val prevCount = lastObservedMoveCounts[match.roomCode]
                        lastObservedMoveCounts[match.roomCode] = match.moveCount
                        if (prevCount != null && match.moveCount > prevCount && match.status == "ACTIVE") {
                            val myColor = if (match.whiteUserId == currentUserId) "WHITE" else "BLACK"
                            if (match.turn == myColor) {
                                val opponent = if (myColor == "WHITE") match.blackName else match.whiteName
                                MoveNotificationManager.sendMoveAlert(
                                    context = appContext,
                                    title = "Your turn vs $opponent",
                                    message = "Match ${match.roomCode}: opponent played their move.",
                                    notificationId = match.roomCode.hashCode()
                                )
                            }
                        }
                    }
                }
        }
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    private fun postToast(message: String) {
        _toastMessage.value = message
    }

    // --- Preferences & Profile ---

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.save(darkMode = enabled)
            repository?.updatePreferences(currentUserId, darkMode = enabled)
        }
    }

    fun setBoardTheme(theme: BoardTheme) {
        viewModelScope.launch {
            preferencesManager.save(boardTheme = theme)
            repository?.updatePreferences(currentUserId, boardTheme = theme)
        }
    }

    fun setPieceStyle(style: PieceStyle) {
        viewModelScope.launch {
            preferencesManager.save(pieceStyle = style)
        }
    }

    fun setLightPieceTint(tint: PieceTint) {
        viewModelScope.launch {
            preferencesManager.save(lightPieceTint = tint)
        }
    }

    fun setDarkPieceTint(tint: PieceTint) {
        viewModelScope.launch {
            preferencesManager.save(darkPieceTint = tint)
        }
    }

    fun applyPiecePreset(preset: PiecePreset) {
        viewModelScope.launch {
            preferencesManager.save(
                pieceStyle = preset.style,
                lightPieceTint = preset.lightTint,
                darkPieceTint = preset.darkTint
            )
        }
    }

    fun setCheckmateEffect(effect: CheckmateEffect) {
        viewModelScope.launch {
            preferencesManager.save(checkmateEffect = effect)
        }
    }

    fun setCaptureEffect(effect: CaptureEffect) {
        viewModelScope.launch {
            preferencesManager.save(captureEffect = effect)
        }
    }

    fun previewCheckmateSound(effect: CheckmateEffect) {
        soundManager.playCheckmateEffect(effect)
    }

    fun setSoundPack(pack: SoundPack) {
        soundManager.soundPack = pack
        soundManager.playMove()
        viewModelScope.launch { preferencesManager.save(soundPack = pack) }
    }

    fun setAtmosphere(atmosphere: BoardAtmosphere) {
        viewModelScope.launch { preferencesManager.save(atmosphere = atmosphere) }
    }

    fun setBoardTexture(texture: BoardTexture) {
        viewModelScope.launch { preferencesManager.save(boardTexture = texture) }
    }

    fun setProfileFrame(frame: ProfileFrame) {
        viewModelScope.launch { preferencesManager.save(profileFrame = frame) }
    }

    fun updateVisualSettings(transform: (BoardVisualSettings) -> BoardVisualSettings) {
        val next = transform(localPrefs.value.visualSettings)
        soundManager.voiceCalloutsEnabled = next.voiceCallouts
        viewModelScope.launch {
            preferencesManager.save(
                showCoordinates = next.showCoordinates,
                showLegalDots = next.showLegalDots,
                showLastMove = next.showLastMove,
                dragToMove = next.dragToMove,
                blindfoldMode = next.blindfoldMode,
                threatVision = next.threatVision,
                voiceCallouts = next.voiceCallouts
            )
        }
    }

    fun recordOpeningCompleted() {
        viewModelScope.launch {
            preferencesManager.recordOpeningCompleted()
        }
    }

    fun recordLessonCompleted() {
        viewModelScope.launch {
            preferencesManager.recordLessonCompleted()
            postToast("Lesson mastered! +70 XP")
        }
    }

    fun recordEndgameCompleted() {
        viewModelScope.launch {
            preferencesManager.recordEndgameCompleted()
            postToast("Endgame drilled! +75 XP")
        }
    }

    fun saveCustomPuzzle(entry: String) {
        viewModelScope.launch {
            preferencesManager.saveCustomPuzzle(entry)
        }
    }

    fun resetH2hScore() {
        viewModelScope.launch {
            preferencesManager.resetH2hScore()
            postToast("Head-to-head score reset.")
        }
    }

    fun sendQuickReaction(message: String) {
        val isEmoji = message.length <= 4
        _activeGame.update { g ->
            g?.copy(
                reactionMessage = message,
                burstEmoji = if (isEmoji) message else g.burstEmoji,
                burstSeq = if (isEmoji) g.burstSeq + 1 else g.burstSeq
            )
        }
        viewModelScope.launch {
            delay(2200L)
            _activeGame.update { if (it?.reactionMessage == message) it.copy(reactionMessage = null) else it }
        }
    }

    fun selectAmbientLoop(loop: AmbientLoop) {
        ambientAudioManager.setLoop(loop, localPrefs.value.soundEnabled)
        viewModelScope.launch { preferencesManager.save(ambientLoop = loop) }
    }

    fun setMoveTrailsEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.save(moveTrailsEnabled = enabled) }
    }

    fun setPieceGlowAuras(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.save(pieceGlowAuras = enabled) }
    }

    fun setCustomHexEnabled(enabled: Boolean) {
        viewModelScope.launch { preferencesManager.save(customHexEnabled = enabled) }
    }

    fun updateCustomHexColors(lightHex: String, darkHex: String) {
        viewModelScope.launch { preferencesManager.save(customLightHex = lightHex, customDarkHex = darkHex) }
    }

    fun saveSurvivalBest(score: Int) {
        viewModelScope.launch { preferencesManager.recordSurvivalBest(score) }
    }

    fun saveCoordBest(score: Int) {
        viewModelScope.launch { preferencesManager.recordCoordBest(score) }
    }

    fun updateBlunderDeck(cards: List<BlunderCard>) {
        viewModelScope.launch { preferencesManager.saveBlunderDeck(cards) }
    }

    fun saveRepertoire(nodes: List<RepertoireNode>) {
        viewModelScope.launch { preferencesManager.saveRepertoire(nodes) }
    }

    fun startEndgameSparring(fen: String, label: String) {
        stopActiveGameJobs()
        val board = ChessBoard.fromFen(fen)
        _activeGame.value = ActiveGameState(
            mode = ActiveGameMode.AI,
            board = board,
            boardSnapshots = listOf(board),
            status = board.evaluateStatus(),
            playerColor = board.sideToMove,
            opponentName = label,
            opponentRating = 1600,
            difficulty = AiDifficulty.ADVANCED,
            timeControl = TimeControl.UNLIMITED,
            flipped = board.sideToMove == PieceColor.BLACK,
            variant = ChessVariant.STANDARD
        )
    }

    fun createTournament(size: Int) {
        val p = currentProfile()
        _tournamentBracket.value = TournamentBracket.create(p.displayName, p.rating.toInt(), size)
    }

    fun playTournamentMatch(match: TournamentMatch) {
        val opp = if (match.p1?.isHuman == true) match.p2 else match.p1
        val bot = opp?.bot ?: return
        activeTournamentMatchId = match.id
        startAiGame(difficulty = bot.difficulty, bot = bot)
    }

    fun resolveTournamentMatch(matchId: String, humanWon: Boolean) {
        val cur = _tournamentBracket.value ?: return
        val match = cur.matches.firstOrNull { it.id == matchId } ?: return
        val humanId: String = (if (match.p1?.isHuman == true) match.p1.id else match.p2?.id) ?: return
        val botId: String = (if (match.p1?.isHuman == true) match.p2?.id else match.p1?.id) ?: return
        _tournamentBracket.value = cur.advanceWinner(matchId, if (humanWon) humanId else botId).simulateBotMatches()
        if (activeTournamentMatchId == matchId) activeTournamentMatchId = null
    }

    fun observeSpectatorRoom(roomCode: String) {
        val repo = repository ?: run {
            _spectatorError.value = "Spectator mode requires Firebase online sync."
            return
        }
        spectatorJob?.cancel()
        _spectatorError.value = null
        spectatorJob = viewModelScope.launch {
            repo.observeMatch(roomCode.uppercase(), currentUserId)
                .catch { e -> _spectatorError.value = e.localizedMessage ?: "Room unavailable." }
                .collect { match ->
                    if (match == null) {
                        _spectatorError.value = "Room $roomCode not found."
                    } else {
                        _spectatorError.value = null
                        _spectatedMatch.value = match
                    }
                }
        }
    }

    fun stopSpectating() {
        spectatorJob?.cancel()
        spectatorJob = null
        _spectatedMatch.value = null
        _spectatorError.value = null
    }

    fun selectPocketPiece(type: PieceType?) {
        _activeGame.update { g ->
            g?.copy(
                selectedPocketPiece = if (g.selectedPocketPiece == type) null else type,
                selectedSquare = null,
                legalMoves = emptyList()
            )
        }
    }

    fun toggleUserArrow(from: Square, to: Square) {
        _activeGame.update { g ->
            g ?: return@update null
            val pair = from to to
            val next = if (pair in g.userArrows) g.userArrows - pair else (g.userArrows + pair).takeLast(8)
            g.copy(userArrows = next)
        }
    }

    fun clearUserArrows() {
        _activeGame.update { it?.copy(userArrows = emptyList()) }
    }

    fun setSoundEnabled(enabled: Boolean) {
        soundManager.enabled = enabled
        viewModelScope.launch {
            preferencesManager.save(soundEnabled = enabled)
            repository?.updatePreferences(currentUserId, soundEnabled = enabled)
        }
    }

    fun setHapticsEnabled(enabled: Boolean) {
        soundManager.hapticsEnabled = enabled
        viewModelScope.launch {
            preferencesManager.save(hapticsEnabled = enabled)
            repository?.updatePreferences(currentUserId, hapticsEnabled = enabled)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesManager.save(notificationsEnabled = enabled)
            repository?.updatePreferences(currentUserId, notificationsEnabled = enabled)
        }
    }

    fun updateDisplayName(name: String) {
        val clean = name.trim()
        if (clean.length < 2) {
            postToast("Name must be at least 2 characters.")
            return
        }
        val repo = repository ?: run {
            postToast("Offline mode: profile sync requires google-services.json.")
            return
        }
        viewModelScope.launch {
            repo.updatePreferences(currentUserId, displayName = clean)
                .onSuccess { postToast("Profile updated.") }
                .onFailure { postToast("Could not update profile name.") }
        }
    }

    // --- Starting Games ---

    fun startAiGame(
        difficulty: AiDifficulty,
        bot: ChessBot? = null,
        playerColor: PieceColor = PieceColor.WHITE,
        timeControl: TimeControl = TimeControl.BLITZ_5_0,
        variant: ChessVariant = ChessVariant.STANDARD,
        oddsMode: OddsMode = OddsMode.STANDARD,
        bossIndex: Int = -1,
        customMinutes: Int? = null,
        customIncrementSec: Int = 0
    ) {
        stopActiveGameJobs()
        val freshBoard = VariantHelper.startingBoardFor(variant, oddsMode, playerColor)
        val oppName = bot?.name ?: "${difficulty.title} AI"
        val oppRating = bot?.rating ?: difficulty.rating
        val initialClockMs = if (customMinutes != null) customMinutes.coerceIn(1, 30) * 60_000L else timeControl.initialMs
        val incMs = if (customMinutes != null) customIncrementSec.coerceIn(0, 30) * 1_000L else null
        _activeGame.value = ActiveGameState(
            mode = ActiveGameMode.AI,
            board = freshBoard,
            boardSnapshots = listOf(freshBoard),
            status = GameStatus.IN_PROGRESS,
            playerColor = playerColor,
            opponentName = oppName,
            opponentRating = oppRating,
            bot = bot,
            difficulty = bot?.difficulty ?: difficulty,
            timeControl = timeControl,
            whiteClockMs = initialClockMs,
            blackClockMs = initialClockMs,
            flipped = playerColor == PieceColor.BLACK,
            showEvalBar = false,
            variant = variant,
            oddsMode = oddsMode,
            bossIndex = bossIndex,
            customIncrementMs = incMs
        )
        startClockLoop()
        if (playerColor == PieceColor.BLACK) {
            triggerAiMoveIfNeeded()
        }
    }

    fun startPassAndPlay(
        timeControl: TimeControl = TimeControl.BLITZ_5_0,
        player1Color: PieceColor = PieceColor.WHITE,
        variant: ChessVariant = ChessVariant.STANDARD,
        oddsMode: OddsMode = OddsMode.STANDARD
    ) {
        stopActiveGameJobs()
        val freshBoard = VariantHelper.startingBoardFor(variant, oddsMode, player1Color)
        _activeGame.value = ActiveGameState(
            mode = ActiveGameMode.PASS_AND_PLAY,
            board = freshBoard,
            boardSnapshots = listOf(freshBoard),
            status = GameStatus.IN_PROGRESS,
            playerColor = player1Color,
            opponentName = "Player 2",
            opponentRating = currentProfile().rating.toInt(),
            timeControl = timeControl,
            whiteClockMs = timeControl.initialMs,
            blackClockMs = timeControl.initialMs,
            flipped = player1Color == PieceColor.BLACK,
            variant = variant,
            oddsMode = oddsMode
        )
        startClockLoop()
    }

    fun createOnlineGame(timeControl: TimeControl, publicLobby: Boolean) {
        val repo = repository ?: run {
            postToast("Online multiplayer requires google-services.json in this build.")
            return
        }
        viewModelScope.launch {
            val profile = currentProfile()
            repo.createOnlineMatch(profile, timeControl, publicLobby)
                .onSuccess { match ->
                    postToast(if (publicLobby) "Lobby room ${match.roomCode} created!" else "Private code: ${match.roomCode}")
                    openOnlineMatch(match.roomCode)
                }
                .onFailure { e ->
                    postToast(e.localizedMessage ?: "Failed to create room.")
                }
        }
    }

    fun joinOnlineGame(roomCode: String) {
        val repo = repository ?: run {
            postToast("Online multiplayer requires google-services.json in this build.")
            return
        }
        viewModelScope.launch {
            val profile = currentProfile()
            repo.joinOnlineMatch(roomCode, profile)
                .onSuccess { match ->
                    openOnlineMatch(match.roomCode)
                }
                .onFailure { e ->
                    postToast(e.localizedMessage ?: "Could not join room.")
                }
        }
    }

    fun openOnlineMatch(roomCode: String) {
        val repo = repository ?: run {
            postToast("Online multiplayer requires google-services.json in this build.")
            return
        }
        stopActiveGameJobs()
        val code = roomCode.uppercase()
        onlineMatchJob = viewModelScope.launch {
            repo.observeMatch(code, currentUserId)
                .catch { e ->
                    postToast("Lost match sync: ${e.localizedMessage}")
                }
                .collect { match ->
                    if (match == null) return@collect
                    val isWhite = match.whiteUserId == currentUserId
                    val myColor = if (isWhite) PieceColor.WHITE else PieceColor.BLACK
                    val oppName = if (isWhite) match.blackName else match.whiteName
                    val oppRating = (if (isWhite) match.blackRating else match.whiteRating).let { if (it > 0) it.toInt() else 1200 }
                    val board = ChessBoard.fromFen(match.fen)
                    val lastMove = match.lastMoveUci.takeIf { it.length >= 4 }?.let {
                        ChessMove.parseUci(it)?.let { (pair, promo) -> ChessMove(pair.first, pair.second, promotion = promo) }
                    }
                    val status = board.evaluateStatus()
                    val finished = match.status == "FINISHED"
                    val title = if (finished) {
                        when (match.winner) {
                            "DRAW" -> "Draw"
                            "WHITE" -> if (myColor == PieceColor.WHITE) "Victory" else "Defeat"
                            "BLACK" -> if (myColor == PieceColor.BLACK) "Victory" else "Defeat"
                            else -> "Game Over"
                        }
                    } else null

                    val prev = _activeGame.value
                    if (prev != null && prev.onlineRoomCode == code && match.moveCount > prev.history.size.toLong()) {
                        soundManager.playMove()
                    }

                    val tc = TimeControl.entries.firstOrNull { it.label == match.timeControl } ?: TimeControl.BLITZ_5_0
                    _activeGame.value = ActiveGameState(
                        mode = ActiveGameMode.ONLINE,
                        board = board,
                        status = status,
                        playerColor = myColor,
                        opponentName = oppName,
                        opponentRating = oppRating,
                        timeControl = tc,
                        whiteClockMs = match.whiteClockMs,
                        blackClockMs = match.blackClockMs,
                        lastMove = lastMove,
                        flipped = prev?.flipped ?: (myColor == PieceColor.BLACK),
                        onlineRoomCode = code,
                        onlineStatus = match.status,
                        onlineDrawOfferedBy = match.drawOfferedBy,
                        gameOverTitle = title,
                        gameOverReason = if (finished) match.resultReason else null,
                        resultRecorded = prev?.resultRecorded ?: false,
                        lastRatingDelta = prev?.lastRatingDelta ?: 0L,
                        premove = if (board.sideToMove == myColor) null else prev?.premove,
                        history = match.pgn.split(" ")
                            .filter { it.isNotBlank() && !it.endsWith(".") && it !in listOf("1-0", "0-1", "1/2-1/2", "*") }
                            .map { MoveRecord(san = it, uci = "", fenAfter = match.fen, move = ChessMove(Square(0, 0), Square(0, 0))) }
                    )

                    // Auto-execute queued online premove as soon as opponent plays
                    val queuedOnline = prev?.premove
                    if (!finished && board.sideToMove == myColor && queuedOnline != null) {
                        val pm = board.findLegalMove(queuedOnline.first, queuedOnline.second, PieceType.QUEEN)
                            ?: board.findLegalMove(queuedOnline.first, queuedOnline.second, null)
                        if (pm != null) {
                            viewModelScope.launch {
                                delay(90L)
                                applyActiveMove(pm)
                            }
                        }
                    }

                    if (finished && prev?.resultRecorded != true) {
                        val resultStr = when (title) {
                            "Victory" -> "WIN"
                            "Defeat" -> "LOSS"
                            else -> "DRAW"
                        }
                        recordMatchOutcome(resultStr, match.resultReason.ifEmpty { "Completed" })
                    }
                }
        }
        startClockLoop()
    }

    fun closeActiveGame() {
        stopActiveGameJobs()
        _activeGame.value = null
    }

    private fun stopActiveGameJobs() {
        clockJob?.cancel()
        aiMoveJob?.cancel()
        onlineMatchJob?.cancel()
        clockJob = null
        aiMoveJob = null
        onlineMatchJob = null
    }

    private fun startClockLoop() {
        clockJob?.cancel()
        clockJob = viewModelScope.launch {
            while (true) {
                delay(250L)
                val g = _activeGame.value ?: break
                if (g.gameOverTitle != null || g.status.isGameOver()) continue
                if (g.mode == ActiveGameMode.ONLINE && g.onlineStatus != "ACTIVE") continue
                if (g.timeControl == TimeControl.UNLIMITED) continue
                if (g.history.isEmpty() && g.mode != ActiveGameMode.ONLINE) continue

                val isWhiteTurn = g.board.sideToMove == PieceColor.WHITE
                val newW = if (isWhiteTurn) (g.whiteClockMs - 250L).coerceAtLeast(0L) else g.whiteClockMs
                val newB = if (!isWhiteTurn) (g.blackClockMs - 250L).coerceAtLeast(0L) else g.blackClockMs

                if (newW == 0L || newB == 0L) {
                    val timeoutWinner = if (newW == 0L) PieceColor.BLACK else PieceColor.WHITE
                    val title = when {
                        g.mode == ActiveGameMode.PASS_AND_PLAY -> if (timeoutWinner == PieceColor.WHITE) "White Wins" else "Black Wins"
                        timeoutWinner == g.playerColor -> "Victory"
                        else -> "Defeat"
                    }
                    _activeGame.update { it?.copy(whiteClockMs = newW, blackClockMs = newB, gameOverTitle = title, gameOverReason = "Time expired") }
                    soundManager.playDefeat()
                    if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
                        repository?.submitOnlineMove(
                            roomCode = g.onlineRoomCode,
                            fen = g.board.toFen(),
                            pgn = g.buildPgn(currentProfile().displayName),
                            nextTurn = g.board.sideToMove.name,
                            lastMoveUci = g.lastMove?.toUci().orEmpty(),
                            moveCount = g.history.size.toLong(),
                            whiteClockMs = newW,
                            blackClockMs = newB,
                            status = "FINISHED",
                            winner = timeoutWinner.name,
                            resultReason = "Time expired"
                        )
                    } else if (!g.resultRecorded) {
                        recordMatchOutcome(if (timeoutWinner == g.playerColor) "WIN" else "LOSS", "Time expired")
                    }
                    break
                } else {
                    _activeGame.update { it?.copy(whiteClockMs = newW, blackClockMs = newB) }
                }
            }
        }
    }

    // --- Board Interaction in Active Game ---

    fun onActiveSquareTap(square: Square) {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null || g.status.isGameOver()) return
        if (g.mode == ActiveGameMode.ONLINE && g.onlineStatus != "ACTIVE") return

        // Premove support on opponent's turn in AI & Online games
        if (g.mode != ActiveGameMode.PASS_AND_PLAY && g.board.sideToMove != g.playerColor) {
            val clickedPiece = g.board.get(square)
            val sel = g.selectedSquare
            if (sel != null) {
                if (sel == square) {
                    _activeGame.update { it?.copy(selectedSquare = null, premove = null) }
                } else {
                    _activeGame.update { it?.copy(selectedSquare = null, premove = sel to square) }
                }
            } else if (clickedPiece != null && clickedPiece.color == g.playerColor) {
                _activeGame.update { it?.copy(selectedSquare = square, legalMoves = emptyList()) }
            } else if (g.premove != null) {
                _activeGame.update { it?.copy(premove = null, selectedSquare = null) }
            }
            return
        }

        if (g.thinking) return

        // Crazyhouse pocket drop placement
        val dropType = g.selectedPocketPiece
        if (g.variant == ChessVariant.CRAZYHOUSE && dropType != null) {
            if (CrazyhouseHelper.canDropOn(g.board, dropType, square)) {
                val mover = g.board.sideToMove
                val nextBoard = CrazyhouseHelper.dropPiece(g.board, Piece(dropType, mover), square)
                val nextWPocket = if (mover == PieceColor.WHITE) g.whitePocket.toMutableList().apply { remove(dropType) } else g.whitePocket
                val nextBPocket = if (mover == PieceColor.BLACK) g.blackPocket.toMutableList().apply { remove(dropType) } else g.blackPocket
                val nextStatus = nextBoard.evaluateStatus()
                val rec = MoveRecord(
                    san = "${dropType.sanSymbol}@${square.toAlgebraic()}",
                    uci = "${dropType.fenChar}@${square.toAlgebraic()}",
                    fenAfter = nextBoard.toFen(),
                    move = ChessMove(square, square)
                )
                soundManager.playMove()
                val (title, reason) = evaluateGameOverBanner(nextStatus, g.mode, g.playerColor)
                _activeGame.update {
                    it?.copy(
                        board = nextBoard,
                        status = nextStatus,
                        selectedPocketPiece = null,
                        lastMove = ChessMove(square, square),
                        history = g.history + rec,
                        boardSnapshots = g.boardSnapshots + nextBoard,
                        whitePocket = nextWPocket,
                        blackPocket = nextBPocket,
                        gameOverTitle = title,
                        gameOverReason = reason
                    )
                }
                if (g.mode == ActiveGameMode.AI && !nextStatus.isGameOver()) triggerAiMoveIfNeeded()
                return
            } else {
                _activeGame.update { it?.copy(selectedPocketPiece = null) }
            }
        }

        val selected = g.selectedSquare
        if (selected != null) {
            val matching = g.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                if (matching.any { it.promotion != null }) {
                    _activeGame.update { it?.copy(pendingPromotion = selected to square) }
                } else {
                    applyActiveMove(matching.first())
                }
                return
            }
        }

        val piece = g.board.get(square)
        if (piece != null && piece.color == g.board.sideToMove) {
            val rawMoves = g.board.legalMovesFrom(square)
            val moves = if (g.variant == ChessVariant.ANTICHESS) {
                val allMoves = g.board.generateLegalMoves(g.board.sideToMove)
                val forced = AntichessHelper.filterForcedCaptures(g.board, allMoves)
                rawMoves.filter { it in forced }
            } else rawMoves
            _activeGame.update { it?.copy(selectedSquare = square, legalMoves = moves, userArrows = emptyList(), selectedPocketPiece = null) }
        } else {
            _activeGame.update { it?.copy(selectedSquare = null, legalMoves = emptyList(), userArrows = emptyList()) }
        }
    }

    fun movePieceByDrag(from: Square, to: Square) {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null || g.status.isGameOver()) return
        if (g.mode != ActiveGameMode.PASS_AND_PLAY && g.board.sideToMove != g.playerColor) {
            _activeGame.update { it?.copy(selectedSquare = null, premove = from to to) }
            return
        }
        val moves = g.board.legalMovesFrom(from).filter { it.to == to }
        if (moves.isNotEmpty()) {
            if (moves.any { it.promotion != null }) {
                _activeGame.update { it?.copy(pendingPromotion = from to to) }
            } else {
                applyActiveMove(moves.first())
            }
        }
    }

    fun selectPromotion(type: PieceType) {
        val g = _activeGame.value ?: return
        val pending = g.pendingPromotion ?: return
        val move = g.board.findLegalMove(pending.first, pending.second, type) ?: return
        _activeGame.update { it?.copy(pendingPromotion = null) }
        applyActiveMove(move)
    }

    fun dismissPromotion() {
        _activeGame.update { it?.copy(pendingPromotion = null) }
    }

    private fun applyActiveMove(move: ChessMove) {
        val g = _activeGame.value ?: return
        val san = g.board.toSan(move)
        val movedColor = g.board.sideToMove
        val capturedPieceType = when {
            move.isEnPassant -> PieceType.PAWN
            move.isCapture -> g.board.get(move.to)?.type
            else -> null
        }
        var nextBoard = g.board.applyUnchecked(move)
        if (g.variant == ChessVariant.ATOMIC && move.isCapture) {
            nextBoard = VariantHelper.applyAtomicBlast(nextBoard, move.to)
        }
        if (capturedPieceType != null) {
            viewModelScope.launch { preferencesManager.recordCapture() }
        }
        val kothWinner = if (g.variant == ChessVariant.KING_OF_THE_HILL) VariantHelper.kingOfTheHillWinner(nextBoard) else null
        val gaveCheck = nextBoard.isInCheck(nextBoard.sideToMove)
        val newWChecks = if (g.variant == ChessVariant.THREE_CHECK && movedColor == PieceColor.WHITE && gaveCheck) g.whiteChecksGiven + 1 else g.whiteChecksGiven
        val newBChecks = if (g.variant == ChessVariant.THREE_CHECK && movedColor == PieceColor.BLACK && gaveCheck) g.blackChecksGiven + 1 else g.blackChecksGiven
        val threeCheckWinner = when {
            g.variant == ChessVariant.THREE_CHECK && newWChecks >= 3 -> PieceColor.WHITE
            g.variant == ChessVariant.THREE_CHECK && newBChecks >= 3 -> PieceColor.BLACK
            else -> null
        }
        val antichessWinner = if (g.variant == ChessVariant.ANTICHESS) {
            val moverCount = AntichessHelper.pieceCount(nextBoard, movedColor)
            val oppCount = AntichessHelper.pieceCount(nextBoard, movedColor.opposite())
            when {
                moverCount == 0 -> movedColor
                oppCount == 0 -> movedColor.opposite()
                nextBoard.generateLegalMoves(nextBoard.sideToMove).isEmpty() -> nextBoard.sideToMove
                else -> null
            }
        } else null

        val nextStatus = when {
            kothWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            kothWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            threeCheckWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            threeCheckWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            antichessWinner == PieceColor.WHITE -> GameStatus.CHECKMATE_WHITE_WINS
            antichessWinner == PieceColor.BLACK -> GameStatus.CHECKMATE_BLACK_WINS
            g.variant == ChessVariant.ATOMIC && nextBoard.findKing(PieceColor.WHITE) == null -> GameStatus.CHECKMATE_BLACK_WINS
            g.variant == ChessVariant.ATOMIC && nextBoard.findKing(PieceColor.BLACK) == null -> GameStatus.CHECKMATE_WHITE_WINS
            else -> nextBoard.evaluateStatus()
        }
        val inc = g.customIncrementMs ?: g.timeControl.incrementMs
        val newW = if (movedColor == PieceColor.WHITE) g.whiteClockMs + inc else g.whiteClockMs
        val newB = if (movedColor == PieceColor.BLACK) g.blackClockMs + inc else g.blackClockMs

        playSoundForMove(move, nextStatus)

        val record = MoveRecord(san = san, uci = move.toUci(), fenAfter = nextBoard.toFen(), move = move)
        val updatedHistory = g.history + record
        val updatedSnapshots = g.boardSnapshots + nextBoard
        val updatedCapW = if (capturedPieceType != null && movedColor == PieceColor.WHITE) g.capturedByWhite + capturedPieceType else g.capturedByWhite
        val updatedCapB = if (capturedPieceType != null && movedColor == PieceColor.BLACK) g.capturedByBlack + capturedPieceType else g.capturedByBlack
        val updatedPocketW = if (g.variant == ChessVariant.CRAZYHOUSE && capturedPieceType != null && movedColor == PieceColor.WHITE && capturedPieceType != PieceType.KING) g.whitePocket + capturedPieceType else g.whitePocket
        val updatedPocketB = if (g.variant == ChessVariant.CRAZYHOUSE && capturedPieceType != null && movedColor == PieceColor.BLACK && capturedPieceType != PieceType.KING) g.blackPocket + capturedPieceType else g.blackPocket

        val (title, rawReason) = evaluateGameOverBanner(nextStatus, g.mode, g.playerColor)
        val reason = when {
            kothWinner != null -> "King of the Hill!"
            threeCheckWinner != null -> "3-Check Victory!"
            antichessWinner != null -> "Antichess Victory!"
            g.variant == ChessVariant.ATOMIC && nextStatus.isGameOver() && rawReason == "Checkmate" -> "Atomic blast!"
            else -> rawReason
        }

        _activeGame.update {
            it?.copy(
                board = nextBoard,
                status = nextStatus,
                selectedSquare = null,
                selectedPocketPiece = null,
                legalMoves = emptyList(),
                lastMove = move,
                hintMove = null,
                history = updatedHistory,
                boardSnapshots = updatedSnapshots,
                whiteClockMs = newW,
                blackClockMs = newB,
                gameOverTitle = title,
                gameOverReason = reason,
                capturedByWhite = updatedCapW,
                capturedByBlack = updatedCapB,
                whiteChecksGiven = newWChecks,
                blackChecksGiven = newBChecks,
                whitePocket = updatedPocketW,
                blackPocket = updatedPocketB,
                userArrows = emptyList()
            )
        }

        if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
            val winnerStr = when (nextStatus) {
                GameStatus.CHECKMATE_WHITE_WINS -> "WHITE"
                GameStatus.CHECKMATE_BLACK_WINS -> "BLACK"
                GameStatus.STALEMATE,
                GameStatus.DRAW_INSUFFICIENT_MATERIAL,
                GameStatus.DRAW_FIFTY_MOVE,
                GameStatus.DRAW_THREEFOLD_REPETITION -> "DRAW"
                else -> "NONE"
            }
            val onlinePgn = ChessBoard.formatMoveList(updatedHistory.map { it.san })
            viewModelScope.launch {
                repository?.submitOnlineMove(
                    roomCode = g.onlineRoomCode,
                    fen = nextBoard.toFen(),
                    pgn = onlinePgn,
                    nextTurn = nextBoard.sideToMove.name,
                    lastMoveUci = move.toUci(),
                    moveCount = updatedHistory.size.toLong(),
                    whiteClockMs = newW,
                    blackClockMs = newB,
                    status = if (nextStatus.isGameOver()) "FINISHED" else "ACTIVE",
                    winner = winnerStr,
                    resultReason = reason.orEmpty()
                )
            }
        }

        if (nextStatus.isGameOver()) {
            if (nextStatus == GameStatus.CHECKMATE_WHITE_WINS || nextStatus == GameStatus.CHECKMATE_BLACK_WINS) {
                soundManager.playCheckmateEffect(localPrefs.value.checkmateEffect, speak = true)
            } else if (title == "Victory") {
                soundManager.playVictory()
            } else if (title == "Defeat") {
                soundManager.playDefeat()
            }
            val resultStr = when (title) {
                "Victory" -> "WIN"
                "Defeat" -> "LOSS"
                else -> "DRAW"
            }
            if (g.mode != ActiveGameMode.ONLINE) {
                recordMatchOutcome(resultStr, reason ?: "Completed")
            }
            activeTournamentMatchId?.let { matchId ->
                resolveTournamentMatch(matchId, resultStr == "WIN")
            }
            MonarchWidgetProvider.syncStats(
                appContext,
                currentProfile().rating.toInt(),
                if (resultStr == "WIN") localPrefs.value.winStreak + 1 else 0
            )
        } else {
            if (g.showEvalBar) refreshActiveEval()
            // Auto-execute queued premove when it becomes the player's turn after AI reply
            val queued = g.premove
            if (g.mode == ActiveGameMode.AI && nextBoard.sideToMove == g.playerColor && queued != null) {
                val legalPremove = nextBoard.findLegalMove(queued.first, queued.second, PieceType.QUEEN)
                    ?: nextBoard.findLegalMove(queued.first, queued.second, null)
                _activeGame.update { it?.copy(premove = null) }
                if (legalPremove != null) {
                    viewModelScope.launch {
                        delay(110L)
                        applyActiveMove(legalPremove)
                    }
                    return
                }
            }
            if (g.mode == ActiveGameMode.AI) {
                triggerAiMoveIfNeeded()
            }
        }
    }

    private fun triggerAiMoveIfNeeded() {
        val g = _activeGame.value ?: return
        if (g.mode != ActiveGameMode.AI || g.status.isGameOver() || g.gameOverTitle != null) return
        if (g.board.sideToMove == g.playerColor) return

        aiMoveJob?.cancel()
        aiMoveJob = viewModelScope.launch {
            _activeGame.update { it?.copy(thinking = true) }
            val start = System.currentTimeMillis()
            val move = withContext(Dispatchers.Default) {
                ChessAiEngine.chooseAiMove(
                    board = g.board,
                    difficulty = g.difficulty,
                    style = g.bot?.style ?: BotStyle.BALANCED
                )
            }
            val elapsed = System.currentTimeMillis() - start
            if (elapsed < 420L) delay(420L - elapsed)
            _activeGame.update { it?.copy(thinking = false) }
            if (move != null) {
                applyActiveMove(move)
            }
        }
    }

    private fun evaluateGameOverBanner(
        status: GameStatus,
        mode: ActiveGameMode,
        playerColor: PieceColor
    ): Pair<String?, String?> {
        return when (status) {
            GameStatus.CHECKMATE_WHITE_WINS -> {
                val title = when {
                    mode == ActiveGameMode.PASS_AND_PLAY -> "White Wins"
                    playerColor == PieceColor.WHITE -> "Victory"
                    else -> "Defeat"
                }
                title to "Checkmate"
            }
            GameStatus.CHECKMATE_BLACK_WINS -> {
                val title = when {
                    mode == ActiveGameMode.PASS_AND_PLAY -> "Black Wins"
                    playerColor == PieceColor.BLACK -> "Victory"
                    else -> "Defeat"
                }
                title to "Checkmate"
            }
            GameStatus.STALEMATE -> "Draw" to "Stalemate"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Draw" to "Insufficient material"
            GameStatus.DRAW_FIFTY_MOVE -> "Draw" to "50-move rule"
            GameStatus.DRAW_THREEFOLD_REPETITION -> "Draw" to "Threefold repetition"
            else -> null to null
        }
    }

    private fun recordMatchOutcome(result: String, reason: String) {
        val g = _activeGame.value ?: return
        if (g.resultRecorded) return
        val profile = currentProfile()
        val expected = 1.0 / (1.0 + 10.0.pow((g.opponentRating - profile.rating) / 400.0))
        val actual = when (result) {
            "WIN" -> 1.0
            "LOSS" -> 0.0
            else -> 0.5
        }
        val delta = if (g.mode == ActiveGameMode.PASS_AND_PLAY) 0L
        else kotlin.math.round(28.0 * (actual - expected)).toLong().coerceIn(-36L, 36L)

        _activeGame.update { it?.copy(resultRecorded = true, lastRatingDelta = delta) }
        val pgn = g.buildPgn(profile.displayName)
        val estimatedAccuracy = (68L + (g.history.size.coerceAtMost(30) / 2L) + if (result == "WIN") 12L else 0L).coerceIn(50L, 98L)

        // Track local unlock counters, XP, streaks, boss progress & ELO history
        val isCheckmateWin = result == "WIN" && reason.contains("Checkmate", ignoreCase = true)
        val newElo = (profile.rating + delta).toInt()
        viewModelScope.launch {
            preferencesManager.recordGamePlayed(
                won = result == "WIN",
                lost = result == "LOSS",
                asWhite = g.playerColor == PieceColor.WHITE,
                isMate = isCheckmateWin,
                moveCount = (g.history.size + 1) / 2,
                newElo = newElo,
                isBossWin = result == "WIN" && g.bossIndex >= 0,
                bossIndex = g.bossIndex
            )
        }

        val repo = repository ?: return
        viewModelScope.launch {
            repo.recordGameResultAndSave(
                userId = currentUserId,
                currentProfile = profile,
                opponentName = g.opponentName,
                opponentRating = g.opponentRating.toLong(),
                playerColor = g.playerColor.name,
                mode = g.mode.name,
                result = result,
                resultReason = reason,
                timeControl = g.timeControl.label,
                pgn = pgn,
                fen = g.board.toFen(),
                moveCount = g.history.size.toLong(),
                accuracy = estimatedAccuracy,
                ratingDelta = delta
            )
        }
    }

    fun undoMove() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE || g.history.isEmpty() || g.thinking) return
        val pliesBack = if (g.mode == ActiveGameMode.AI && g.history.size >= 2 && g.board.sideToMove == g.playerColor) 2 else 1
        val newLen = (g.history.size - pliesBack).coerceAtLeast(0)
        val newHistory = g.history.take(newLen)
        val newSnaps = g.boardSnapshots.take(newLen + 1)
        val board = newSnaps.last()
        _activeGame.update {
            it?.copy(
                board = board,
                status = board.evaluateStatus(),
                history = newHistory,
                boardSnapshots = newSnaps,
                lastMove = newHistory.lastOrNull()?.move,
                selectedSquare = null,
                legalMoves = emptyList(),
                hintMove = null,
                gameOverTitle = null,
                gameOverReason = null
            )
        }
        if (g.showEvalBar) refreshActiveEval()
    }

    fun flipActiveBoard() {
        _activeGame.update { it?.copy(flipped = !it.flipped) }
    }

    fun toggleEvalBar() {
        val next = !(_activeGame.value?.showEvalBar ?: false)
        _activeGame.update { it?.copy(showEvalBar = next) }
        if (next) refreshActiveEval()
    }

    fun requestActiveHint() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE || g.gameOverTitle != null) return
        viewModelScope.launch {
            val eval = withContext(Dispatchers.Default) {
                ChessAiEngine.analyzePosition(g.board, depth = 2)
            }
            _activeGame.update { it?.copy(hintMove = eval.bestMove, liveEval = eval) }
            if (eval.bestMoveSan.isNotEmpty()) {
                postToast("Suggested: ${eval.bestMoveSan}")
            }
        }
    }

    private fun refreshActiveEval() {
        val g = _activeGame.value ?: return
        viewModelScope.launch {
            val eval = withContext(Dispatchers.Default) {
                ChessAiEngine.analyzePosition(g.board, depth = 2)
            }
            _activeGame.update { it?.copy(liveEval = eval) }
        }
    }

    fun resignActiveGame() {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null) return
        if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
            viewModelScope.launch {
                repository?.resignOnlineMatch(g.onlineRoomCode, g.playerColor.name)
            }
        } else {
            _activeGame.update { it?.copy(gameOverTitle = "Defeat", gameOverReason = "Resignation") }
            soundManager.playDefeat()
            if (!g.resultRecorded) recordMatchOutcome("LOSS", "Resignation")
        }
    }

    fun offerOrAcceptOnlineDraw() {
        val g = _activeGame.value ?: return
        val code = g.onlineRoomCode ?: return
        val repo = repository ?: return
        viewModelScope.launch {
            repo.offerOrAcceptDraw(code, currentUserId, g.onlineDrawOfferedBy)
                .onSuccess {
                    if (g.onlineDrawOfferedBy.isEmpty()) postToast("Draw offer sent.")
                }
        }
    }

    fun rematchActiveGame() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE) return
        if (g.mode == ActiveGameMode.PASS_AND_PLAY) {
            startPassAndPlay(g.timeControl, g.playerColor, g.variant, g.oddsMode)
        } else {
            startAiGame(g.difficulty, g.bot, g.playerColor, g.timeControl, g.variant, g.oddsMode, g.bossIndex)
        }
    }

    fun openActiveGameInAnalysis() {
        val g = _activeGame.value ?: return
        val boards = g.boardSnapshots
        val moves = g.history
        _analysisState.value = AnalysisState(
            boardHistory = boards,
            moves = moves,
            cursorIndex = boards.lastIndex,
            gameLabel = "Review vs ${g.opponentName}",
            flipped = g.playerColor == PieceColor.BLACK,
            reviewSummary = null,
            reviewComputing = boards.size >= 2 && moves.isNotEmpty()
        )
        _aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()

        if (boards.size >= 2 && moves.isNotEmpty()) {
            viewModelScope.launch {
                val summary = withContext(Dispatchers.Default) {
                    GameReviewEngine.analyzeGame(
                        boardSnapshots = boards,
                        playedMoves = moves.map { it.move },
                        playedSans = moves.map { it.san },
                        playerColor = g.playerColor
                    )
                }
                val gradedMoves = moves.mapIndexed { idx, rec ->
                    rec.copy(quality = summary.moveGrades.getOrNull(idx))
                }
                _analysisState.update {
                    it.copy(
                        moves = gradedMoves,
                        reviewSummary = summary,
                        reviewComputing = false
                    )
                }
                // Auto-save mistakes/blunders into spaced-repetition Blunder Deck
                summary.mistakeDrills.take(5).forEach { drill ->
                    val card = BlunderCard(
                        id = "blunder_${System.currentTimeMillis()}_${drill.plyIndex}",
                        fen = drill.boardBefore.toFen(),
                        playedSan = drill.sanPlayed,
                        bestMoveUci = drill.bestMove.toUci(),
                        bestMoveSan = drill.bestMoveSan,
                        motif = guessBlunderMotif(drill.boardBefore, drill.bestMove.toUci()),
                        intervalDays = 1,
                        nextReviewMs = System.currentTimeMillis(),
                        streak = 0
                    )
                    preferencesManager.saveBlunderCard(card)
                }
            }
        }
    }

    fun openSavedGameInAnalysis(saved: SavedGame) {
        val board = ChessBoard.fromFen(saved.fen)
        _analysisState.value = AnalysisState(
            boardHistory = listOf(board),
            moves = emptyList(),
            cursorIndex = 0,
            gameLabel = "${saved.result} vs ${saved.opponentName}",
            linkedGameId = saved.id
        )
        _aiCoachState.value = if (!saved.aiAnalysis.isNullOrBlank()) {
            AiCoachState.Success(saved.aiAnalysis)
        } else {
            AiCoachState.Idle
        }
        runAnalysisEngine()
    }

    // --- Puzzle Trainer & Daily Challenge ---

    fun selectPuzzle(puzzle: ChessPuzzle, category: PuzzleCategory = puzzle.category) {
        rushTimerJob?.cancel()
        val board = ChessBoard.fromFen(puzzle.fen)
        _puzzleCoachState.value = AiCoachState.Idle
        _puzzleState.value = PuzzleSessionState(
            puzzle = puzzle,
            category = category,
            board = board,
            feedbackMessage = "${puzzle.theme} · ${board.sideToMove.name.lowercase().replaceFirstChar { it.uppercase() }} to move"
        )
    }

    fun startTacticalRush() {
        val first = PuzzleLibrary.ALL.shuffled().first()
        val board = ChessBoard.fromFen(first.fen)
        _puzzleCoachState.value = AiCoachState.Idle
        _puzzleState.value = PuzzleSessionState(
            puzzle = first,
            category = PuzzleCategory.TACTICS,
            board = board,
            rushActive = true,
            rushScore = 0,
            rushStrikes = 0,
            rushSecondsLeft = 180,
            feedbackMessage = "Rush! Solve fast before 3 strikes."
        )
        rushTimerJob?.cancel()
        rushTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val p = _puzzleState.value
                if (!p.rushActive) break
                val next = p.rushSecondsLeft - 1
                if (next <= 0) {
                    _puzzleState.update {
                        it.copy(rushActive = false, rushSecondsLeft = 0, feedbackMessage = "Time's up! Rush score: ${it.rushScore}")
                    }
                    break
                } else {
                    _puzzleState.update { it.copy(rushSecondsLeft = next) }
                }
            }
        }
    }

    fun onPuzzleSquareTap(square: Square) {
        val p = _puzzleState.value
        if (p.solved) return
        val selected = p.selectedSquare
        if (selected != null) {
            val matching = p.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                val chosen = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
                checkPuzzleMove(chosen)
                return
            }
        }
        val piece = p.board.get(square)
        if (piece != null && piece.color == p.board.sideToMove) {
            _puzzleState.update { it.copy(selectedSquare = square, legalMoves = p.board.legalMovesFrom(square)) }
        } else {
            _puzzleState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    private fun checkPuzzleMove(move: ChessMove) {
        val p = _puzzleState.value
        val expectedUci = p.puzzle.solutionUci.getOrNull(p.stepIndex) ?: return
        val uci = move.toUci()
        val matches = uci == expectedUci || (expectedUci.length == 4 && uci.startsWith(expectedUci))

        if (matches) {
            val nextBoard = p.board.applyUnchecked(move)
            val nextStep = p.stepIndex + 1
            val isComplete = nextStep >= p.puzzle.solutionUci.size
            if (isComplete) {
                soundManager.playPuzzleSolved()
                viewModelScope.launch { preferencesManager.recordPuzzleSolved() }
                val elapsed = ((System.currentTimeMillis() - p.startedAtMs) / 1000L).coerceAtLeast(1L)
                val profile = currentProfile()
                val isDaily = p.puzzle.id == PuzzleLibrary.dailyPuzzle().id && p.category == PuzzleCategory.DAILY
                val delta = if (p.failedAttempt) 6L else 14L

                repository?.let { repo ->
                    viewModelScope.launch {
                        repo.recordPuzzleSolved(
                            userId = currentUserId,
                            currentProfile = profile,
                            puzzleId = p.puzzle.id,
                            isDaily = isDaily,
                            dateKey = PuzzleLibrary.todayKey(),
                            attempts = (p.attempts + 1).toLong(),
                            elapsedSeconds = elapsed,
                            ratingDelta = delta
                        )
                    }
                }

                if (p.rushActive) {
                    val newScore = p.rushScore + 1
                    _puzzleState.update {
                        it.copy(
                            board = nextBoard,
                            lastMove = move,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            solved = true,
                            rushScore = newScore,
                            feedbackMessage = "Correct! +1 Rush point"
                        )
                    }
                    viewModelScope.launch {
                        delay(700L)
                        if (_puzzleState.value.rushActive) {
                            val nextPuzzle = PuzzleLibrary.ALL.filter { it.id != p.puzzle.id }.random()
                            _puzzleState.update {
                                it.copy(
                                    puzzle = nextPuzzle,
                                    board = ChessBoard.fromFen(nextPuzzle.fen),
                                    selectedSquare = null,
                                    legalMoves = emptyList(),
                                    lastMove = null,
                                    hintArrow = null,
                                    showHintText = false,
                                    stepIndex = 0,
                                    solved = false,
                                    failedAttempt = false,
                                    attempts = 0,
                                    startedAtMs = System.currentTimeMillis(),
                                    feedbackMessage = "${nextPuzzle.theme} · Keep the streak!"
                                )
                            }
                        }
                    }
                } else {
                    _puzzleState.update {
                        it.copy(
                            board = nextBoard,
                            lastMove = move,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            hintArrow = null,
                            solved = true,
                            feedbackMessage = "Solved! +$delta Puzzle Elo · ${p.puzzle.explanation}"
                        )
                    }
                }
            } else {
                soundManager.playMove()
                _puzzleState.update {
                    it.copy(
                        board = nextBoard,
                        lastMove = move,
                        stepIndex = nextStep,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedbackMessage = "Great move! Continue…"
                    )
                }
            }
        } else {
            soundManager.playPuzzleWrong()
            if (p.rushActive) {
                val strikes = p.rushStrikes + 1
                if (strikes >= 3) {
                    rushTimerJob?.cancel()
                    _puzzleState.update {
                        it.copy(
                            rushActive = false,
                            rushStrikes = strikes,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedbackMessage = "3 strikes! Final Rush score: ${it.rushScore}"
                        )
                    }
                    return
                } else {
                    _puzzleState.update {
                        it.copy(
                            rushStrikes = strikes,
                            attempts = it.attempts + 1,
                            failedAttempt = true,
                            selectedSquare = null,
                            legalMoves = emptyList(),
                            feedbackMessage = "Not quite! Strike $strikes/3"
                        )
                    }
                }
            } else {
                _puzzleState.update {
                    it.copy(
                        attempts = it.attempts + 1,
                        failedAttempt = true,
                        selectedSquare = null,
                        legalMoves = emptyList(),
                        feedbackMessage = "Try again — look for a forcing move!"
                    )
                }
            }
        }
    }

    fun showPuzzleHint() {
        val p = _puzzleState.value
        val expected = p.puzzle.solutionUci.getOrNull(p.stepIndex) ?: return
        val arrowMove = p.board.findLegalMoveByUci(expected)
        _puzzleState.update { it.copy(showHintText = true, hintArrow = arrowMove) }
    }

    fun nextPuzzle() {
        val all = PuzzleLibrary.ALL
        val currentIdx = all.indexOfFirst { it.id == _puzzleState.value.puzzle.id }
        val next = all[(currentIdx + 1) % all.size]
        selectPuzzle(next, next.category)
    }

    fun askAiPuzzleExplanation() {
        val p = _puzzleState.value
        val prompt = buildString {
            appendLine("Explain this chess puzzle clearly in 3 short sentences.")
            appendLine("Title: ${p.puzzle.title} (${p.puzzle.theme}, rating ${p.puzzle.rating})")
            appendLine("FEN: ${p.puzzle.fen}")
            appendLine("Winning move (UCI): ${p.puzzle.solutionUci.joinToString(" ")}")
            appendLine("State why the tactic works and what idea the player should remember.")
        }
        val coach = aiCoachRepository ?: run {
            _puzzleCoachState.value = AiCoachState.Error("AI Coach requires google-services.json in this build.")
            return
        }
        viewModelScope.launch {
            coach.streamAnalysis(prompt).collect { state ->
                _puzzleCoachState.value = state
            }
        }
    }

    // --- Free Chess Analysis & AI Coach ---

    fun onAnalysisSquareTap(square: Square) {
        val a = _analysisState.value
        val selected = a.selectedSquare
        if (selected != null) {
            val matching = a.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                val move = matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
                playAnalysisMove(move)
                return
            }
        }
        val piece = a.currentBoard.get(square)
        if (piece != null && piece.color == a.currentBoard.sideToMove) {
            _analysisState.update { it.copy(selectedSquare = square, legalMoves = a.currentBoard.legalMovesFrom(square)) }
        } else {
            _analysisState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    private fun playAnalysisMove(move: ChessMove) {
        val a = _analysisState.value
        val currentBoard = a.currentBoard
        val beforeEval = a.evaluation
        val movedColor = currentBoard.sideToMove
        val san = currentBoard.toSan(move)
        val nextBoard = currentBoard.applyUnchecked(move)
        playSoundForMove(move, nextBoard.evaluateStatus())

        val prefixBoards = a.boardHistory.take(a.cursorIndex + 1)
        val prefixMoves = a.moves.take(a.cursorIndex)
        val record = MoveRecord(san = san, uci = move.toUci(), fenAfter = nextBoard.toFen(), move = move)

        _analysisState.update {
            it.copy(
                boardHistory = prefixBoards + nextBoard,
                moves = prefixMoves + record,
                cursorIndex = prefixBoards.size,
                selectedSquare = null,
                legalMoves = emptyList()
            )
        }

        viewModelScope.launch {
            _analysisState.update { it.copy(analyzing = true) }
            val afterEval = withContext(Dispatchers.Default) {
                ChessAiEngine.analyzePosition(nextBoard, depth = 2)
            }
            val quality = if (beforeEval != null) {
                ChessAiEngine.classifyMove(
                    beforeEvalCp = beforeEval.scoreCentipawns,
                    afterEvalCp = afterEval.scoreCentipawns,
                    movedColor = movedColor,
                    isBestMove = beforeEval.bestMove?.toUci() == move.toUci()
                )
            } else null

            _analysisState.update { state ->
                val updatedMoves = state.moves.toMutableList()
                val idx = state.cursorIndex - 1
                if (idx in updatedMoves.indices) {
                    updatedMoves[idx] = updatedMoves[idx].copy(quality = quality)
                }
                state.copy(moves = updatedMoves, evaluation = afterEval, analyzing = false)
            }
        }
    }

    fun analysisStepTo(index: Int) {
        val a = _analysisState.value
        val target = index.coerceIn(0, a.boardHistory.lastIndex)
        _analysisState.update { it.copy(cursorIndex = target, selectedSquare = null, legalMoves = emptyList()) }
        runAnalysisEngine()
    }

    fun resetAnalysisBoard() {
        _analysisState.value = AnalysisState()
        _aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()
    }

    fun toggleAnalysisArrow() {
        _analysisState.update { it.copy(showBestArrow = !it.showBestArrow) }
    }

    fun flipAnalysisBoard() {
        _analysisState.update { it.copy(flipped = !it.flipped) }
    }

    fun importFenToAnalysis(fen: String) {
        val clean = fen.trim()
        if (clean.split("/").size != 8) {
            postToast("Enter a valid FEN string (8 ranks separated by '/').")
            return
        }
        val board = ChessBoard.fromFen(clean)
        _analysisState.value = AnalysisState(
            boardHistory = listOf(board),
            moves = emptyList(),
            cursorIndex = 0,
            gameLabel = "Imported Position"
        )
        _aiCoachState.value = AiCoachState.Idle
        runAnalysisEngine()
    }

    fun runAnalysisEngine() {
        val board = _analysisState.value.currentBoard
        viewModelScope.launch {
            _analysisState.update { it.copy(analyzing = true) }
            val eval = withContext(Dispatchers.Default) {
                ChessAiEngine.analyzePosition(board, depth = 2)
            }
            _analysisState.update { it.copy(evaluation = eval, analyzing = false) }
        }
    }

    fun askAiCoachForAnalysis() {
        val a = _analysisState.value
        val fen = a.currentBoard.toFen()
        val evalStr = a.evaluation?.formatScore() ?: "0.0"
        val bestStr = a.evaluation?.bestMoveSan.orEmpty()
        val movesStr = ChessBoard.formatMoveList(a.moves.take(a.cursorIndex).map { it.san })
        val prompt = buildString {
            appendLine("Analyze this chess position for an improving player.")
            appendLine("FEN: $fen")
            appendLine("Engine Eval: $evalStr (Positive favors White)")
            if (bestStr.isNotEmpty()) appendLine("Engine Best Move: $bestStr")
            if (movesStr.isNotEmpty()) appendLine("Moves played so far: $movesStr")
            appendLine("Give: (1) Position summary, (2) Key threat or tactical motif, (3) Best plan for the side to move.")
        }
        val coach = aiCoachRepository ?: run {
            _aiCoachState.value = AiCoachState.Error("AI Coach requires google-services.json in this build.")
            return
        }
        viewModelScope.launch {
            coach.streamAnalysis(prompt).collect { state ->
                _aiCoachState.value = state
                if (state is AiCoachState.Success && a.linkedGameId != null) {
                    repository?.saveAiAnalysisForGame(currentUserId, a.linkedGameId, state.text)
                }
            }
        }
    }

    fun analyzeBoardPhoto(bitmap: Bitmap, sideToMove: PieceColor, whiteAtBottom: Boolean) {
        val scanner = boardScannerRepository ?: run {
            _boardScanState.value = BoardScanUiState.Error(
                "Board scanner requires google-services.json (Firebase AI Logic) in this build."
            )
            return
        }
        viewModelScope.launch {
            _boardScanState.value = BoardScanUiState.Analyzing
            scanner.scanBoard(bitmap, sideToMove, whiteAtBottom)
                .onSuccess { result ->
                    _boardScanState.value = BoardScanUiState.Success(result)
                }
                .onFailure { e ->
                    _boardScanState.value = BoardScanUiState.Error(
                        e.localizedMessage ?: "Could not recognize chessboard position."
                    )
                }
        }
    }

    fun resetBoardScan() {
        _boardScanState.value = BoardScanUiState.Idle
    }

    private fun playSoundForMove(move: ChessMove, status: GameStatus) {
        when {
            status == GameStatus.CHECKMATE_WHITE_WINS || status == GameStatus.CHECKMATE_BLACK_WINS ->
                Unit // Checkmate plays dedicated finisher audio + haptic waveform
            status == GameStatus.CHECK ->
                soundManager.playCheck()
            move.isCastlingKingside || move.isCastlingQueenside ->
                soundManager.playCastle()
            move.isCapture ->
                soundManager.playCapture()
            else ->
                soundManager.playMove()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveGameJobs()
        spectatorJob?.cancel()
        rushTimerJob?.cancel()
        ambientAudioManager.release()
        soundManager.release()
    }
}
