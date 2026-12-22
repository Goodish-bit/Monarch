package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.chess.AiDifficulty
import com.example.chess.AntichessHelper
import com.example.chess.BlunderCard
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.BotStyle
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.PromotionEffect
import com.example.chess.ChessAiEngine
import com.example.chess.ChessBoard
import com.example.chess.ChessBot
import com.example.chess.ChessMove
import com.example.chess.ChessPgnTools
import com.example.chess.ChessPuzzle
import com.example.chess.ChessVariant
import com.example.chess.CrazyhouseHelper
import com.example.chess.FriendsTournamentHelper
import com.example.chess.GameStatus
import com.example.chess.OddsMode
import com.example.chess.OpeningEcoDetector
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PiecePreset
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.PieceType
import com.example.chess.ProfileFrame
import com.example.chess.PuzzleCategory
import com.example.chess.RepertoireNode
import com.example.chess.SoundPack
import com.example.chess.Square
import com.example.chess.TimeControl
import com.example.chess.TournamentBracket
import com.example.chess.TournamentMatch
import com.example.chess.VariantHelper
import com.example.chess.isGameOver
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
import com.example.widget.MonarchWidgetProvider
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
            profile?.let { soundManager.enabled = it.soundEnabled }
            UiState.Success(profile)
        }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load profile."))) }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<UserProfile?>>(UiState.Success(null)).asStateFlow()

    val leaderboardState: StateFlow<UiState<List<LeaderboardEntry>>> = repository?.observeLeaderboard(currentUserId)
        ?.map<List<LeaderboardEntry>, UiState<List<LeaderboardEntry>>> { UiState.Success(it) }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load leaderboard."))) }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<LeaderboardEntry>>>(UiState.Success(emptyList())).asStateFlow()

    val gamesHistoryState: StateFlow<UiState<List<SavedGame>>> = repository?.observeGames(currentUserId)
        ?.map<List<SavedGame>, UiState<List<SavedGame>>> { UiState.Success(it) }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load game history."))) }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<SavedGame>>>(UiState.Success(emptyList())).asStateFlow()

    val dailyProgressState: StateFlow<UiState<List<DailyProgress>>> = repository?.observeDailyProgress(currentUserId)
        ?.map<List<DailyProgress>, UiState<List<DailyProgress>>> { UiState.Success(it) }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load daily progress."))) }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<DailyProgress>>>(UiState.Success(emptyList())).asStateFlow()

    val myMatchesState: StateFlow<UiState<List<OnlineMatch>>> = repository?.observeMyMatches(currentUserId)
        ?.map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load matches."))) }
        ?.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        ?: MutableStateFlow<UiState<List<OnlineMatch>>>(UiState.Success(emptyList())).asStateFlow()

    val openLobbyState: StateFlow<UiState<List<OnlineMatch>>> = repository?.observeOpenLobby(currentUserId)
        ?.map<List<OnlineMatch>, UiState<List<OnlineMatch>>> { UiState.Success(it) }
        ?.catch { error -> emit(UiState.Error(unwrapFirestoreError(error, "Failed to load open lobby."))) }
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
    private val lastObservedMoveCounts = mutableMapOf<String, Long>()
    private val recordedOnlineRooms = mutableSetOf<String>()
    private var lowTimeAlertFired = false

    private val studyDelegate = MonarchStudyDelegate(
        scope = viewModelScope,
        repository = repository,
        aiCoachRepository = aiCoachRepository,
        preferencesManager = preferencesManager,
        soundManager = soundManager,
        currentUserId = currentUserId,
        profileProvider = { currentProfile() },
        puzzleState = _puzzleState,
        analysisState = _analysisState,
        aiCoachState = _aiCoachState,
        puzzleCoachState = _puzzleCoachState,
        onToast = { postToast(it) }
    )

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
        repository?.let { repo ->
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
        studyDelegate.runAnalysisEngine()
    }

    private fun unwrapFirestoreError(error: Throwable, fallback: String): String {
        val f = generateSequence(error) { it.cause }.filterIsInstance<FirebaseFirestoreException>().firstOrNull()
        if (f == null && error is CancellationException) throw error
        return (f ?: error).message ?: fallback
    }

    private fun currentProfile(): UserProfile =
        (profileState.value as? UiState.Success)?.data ?: UserProfile(
            id = currentUserId, userId = currentUserId, displayName = initialDisplayName, photoUrl = initialPhotoUrl
        )

    private fun observeMoveAlerts() {
        val repo = repository ?: return
        viewModelScope.launch {
            repo.observeMyMatches(currentUserId).catch { }.collect { matches ->
                if (!currentProfile().notificationsEnabled) return@collect
                for (match in matches) {
                    val prevCount = lastObservedMoveCounts[match.roomCode]
                    lastObservedMoveCounts[match.roomCode] = match.moveCount
                    if (prevCount != null && match.moveCount > prevCount && match.status == "ACTIVE") {
                        val myColor = if (match.whiteUserId == currentUserId) "WHITE" else "BLACK"
                        if (match.turn == myColor) {
                            val opponent = if (myColor == "WHITE") match.blackName else match.whiteName
                            MoveNotificationManager.sendMoveAlert(
                                appContext,
                                "Your turn vs $opponent",
                                "Match ${match.roomCode}: opponent played their move.",
                                match.roomCode.hashCode()
                            )
                        }
                    }
                }
            }
        }
    }

    fun clearToast() { _toastMessage.value = null }
    private fun postToast(message: String) { _toastMessage.value = message }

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

    fun setPieceStyle(style: PieceStyle) { viewModelScope.launch { preferencesManager.save(pieceStyle = style) } }
    fun setLightPieceTint(tint: PieceTint) { viewModelScope.launch { preferencesManager.save(lightPieceTint = tint) } }
    fun setDarkPieceTint(tint: PieceTint) { viewModelScope.launch { preferencesManager.save(darkPieceTint = tint) } }

    fun applyPiecePreset(preset: PiecePreset) {
        viewModelScope.launch {
            preferencesManager.save(pieceStyle = preset.style, lightPieceTint = preset.lightTint, darkPieceTint = preset.darkTint)
        }
    }

    fun setCheckmateEffect(effect: CheckmateEffect) { viewModelScope.launch { preferencesManager.save(checkmateEffect = effect) } }
    fun setCaptureEffect(effect: CaptureEffect) { viewModelScope.launch { preferencesManager.save(captureEffect = effect) } }
    fun setPromotionEffect(effect: PromotionEffect) { viewModelScope.launch { preferencesManager.save(promotionEffect = effect) } }
    fun previewCheckmateSound(effect: CheckmateEffect) { soundManager.playCheckmateEffect(effect) }
    fun previewPromotionSound(effect: PromotionEffect) { soundManager.playPromotion(effect) }

    fun setSoundPack(pack: SoundPack) {
        soundManager.soundPack = pack
        soundManager.playMove()
        viewModelScope.launch { preferencesManager.save(soundPack = pack) }
    }

    fun setAtmosphere(atmosphere: BoardAtmosphere) { viewModelScope.launch { preferencesManager.save(atmosphere = atmosphere) } }
    fun setBoardTexture(texture: BoardTexture) { viewModelScope.launch { preferencesManager.save(boardTexture = texture) } }
    fun setProfileFrame(frame: ProfileFrame) { viewModelScope.launch { preferencesManager.save(profileFrame = frame) } }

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
                voiceCallouts = next.voiceCallouts,
                autoQueen = next.autoQueen,
                confirmMove = next.confirmMove,
                berserkDefault = next.berserkDefault,
                autoFlipPassPlay = next.autoFlipPassPlay,
                zenModeDefault = next.zenModeDefault,
                showMaterialDiffOnly = next.showMaterialDiffOnly,
                showAttackHeatmap = next.showAttackHeatmap,
                boardCornerRadiusDp = next.boardCornerRadiusDp,
                boardFrameStyle = next.boardFrameStyle,
                pieceScalePct = next.pieceScalePct,
                animSpeedPct = next.animSpeedPct
            )
        }
    }

    fun recordOpeningCompleted() { viewModelScope.launch { preferencesManager.recordOpeningCompleted() } }
    fun recordLessonCompleted() { viewModelScope.launch { preferencesManager.recordLessonCompleted(); postToast("Lesson mastered! +70 XP") } }
    fun recordEndgameCompleted() { viewModelScope.launch { preferencesManager.recordEndgameCompleted(); postToast("Endgame drilled! +75 XP") } }
    fun saveCustomPuzzle(entry: String) { viewModelScope.launch { preferencesManager.saveCustomPuzzle(entry) } }
    fun resetH2hScore() { viewModelScope.launch { preferencesManager.resetH2hScore(); postToast("Head-to-head score reset.") } }
    fun completeDailyTrivia(dateKey: String) { viewModelScope.launch { preferencesManager.markTriviaCompleted(dateKey, true); postToast("Daily Trivia solved! +40 XP") } }
    fun saveActiveGameNote(tag: String, note: String) {
        val g = _activeGame.value ?: return
        val key = "${g.opponentName}_${g.history.size}"
        viewModelScope.launch { preferencesManager.saveGameNote(key, tag, note); postToast("Match note saved.") }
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

    fun setMoveTrailsEnabled(enabled: Boolean) { viewModelScope.launch { preferencesManager.save(moveTrailsEnabled = enabled) } }
    fun setPieceGlowAuras(enabled: Boolean) { viewModelScope.launch { preferencesManager.save(pieceGlowAuras = enabled) } }
    fun setCustomHexEnabled(enabled: Boolean) { viewModelScope.launch { preferencesManager.save(customHexEnabled = enabled) } }
    fun updateCustomHexColors(lightHex: String, darkHex: String) { viewModelScope.launch { preferencesManager.save(customLightHex = lightHex, customDarkHex = darkHex) } }
    fun saveSurvivalBest(score: Int) { viewModelScope.launch { preferencesManager.recordSurvivalBest(score) } }
    fun saveCoordBest(score: Int) { viewModelScope.launch { preferencesManager.recordCoordBest(score) } }
    fun updateBlunderDeck(cards: List<BlunderCard>) { viewModelScope.launch { preferencesManager.saveBlunderDeck(cards) } }
    fun saveRepertoire(nodes: List<RepertoireNode>) { viewModelScope.launch { preferencesManager.saveRepertoire(nodes) } }

    fun startEndgameSparring(fen: String, label: String) {
        stopActiveGameJobs()
        activeTournamentMatchId = null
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
            flipped = board.sideToMove == PieceColor.BLACK
        )
    }

    // --- Tournaments (Solo + Friends Pass & Play + Online Friend Cup) ---

    fun createTournament(size: Int) {
        val p = currentProfile()
        _tournamentBracket.value = TournamentBracket.create(p.displayName, p.rating.toInt(), size)
    }

    fun startFriendsTournament(title: String, friendNames: List<String>, fillWithBots: Boolean) {
        _tournamentBracket.value = FriendsTournamentHelper.createFriendsBracket(
            title = title,
            participantNames = friendNames,
            fillWithBots = fillWithBots,
            playerRating = currentProfile().rating.toInt()
        )
    }

    fun createOnlineFriendCup(timeControl: TimeControl) {
        createOnlineGame(timeControl, publicLobby = false)
    }

    fun playTournamentMatch(match: TournamentMatch) {
        val p1 = match.p1 ?: return
        val p2 = match.p2 ?: return
        activeTournamentMatchId = match.id
        if (p1.isHuman && p2.isHuman) {
            startPassAndPlay(
                timeControl = TimeControl.BLITZ_5_0,
                player1Color = PieceColor.WHITE,
                p1Name = p1.name,
                p2Name = p2.name,
                tournamentP1Id = p1.id,
                tournamentP2Id = p2.id
            )
            return
        }
        val opp = if (p1.isHuman) p2 else p1
        val bot = opp.bot ?: return
        startAiGame(difficulty = bot.difficulty, bot = bot, fromTournament = true)
    }

    fun resolveTournamentMatch(matchId: String, p1Won: Boolean) {
        val cur = _tournamentBracket.value ?: return
        val match = cur.matches.firstOrNull { it.id == matchId } ?: return
        val winnerId = if (match.p1?.isHuman == true && match.p2?.isHuman == true) {
            if (p1Won) match.p1.id else match.p2.id
        } else {
            val humanId = if (match.p1?.isHuman == true) match.p1.id else match.p2?.id
            val botId = if (match.p1?.isHuman == true) match.p2?.id else match.p1?.id
            (if (p1Won) humanId else botId) ?: return
        }
        _tournamentBracket.value = cur.advanceWinner(matchId, winnerId).simulateBotMatches()
        if (activeTournamentMatchId == matchId) activeTournamentMatchId = null
    }

    fun observeSpectatorRoom(roomCode: String) {
        val repo = repository ?: run { _spectatorError.value = "Spectator mode requires Firebase online sync."; return }
        spectatorJob?.cancel()
        _spectatorError.value = null
        spectatorJob = viewModelScope.launch {
            repo.observeMatch(roomCode.uppercase(), currentUserId)
                .catch { e -> _spectatorError.value = e.localizedMessage ?: "Room unavailable." }
                .collect { match ->
                    if (match == null) _spectatorError.value = "Room $roomCode not found."
                    else { _spectatorError.value = null; _spectatedMatch.value = match }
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
        if (clean.length < 2) { postToast("Name must be at least 2 characters."); return }
        val repo = repository ?: run { postToast("Offline mode: profile sync requires Firebase setup."); return }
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
        customIncrementSec: Int = 0,
        fromTournament: Boolean = false
    ) {
        if (!fromTournament) activeTournamentMatchId = null
        stopActiveGameJobs()
        lowTimeAlertFired = false
        val freshBoard = VariantHelper.startingBoardFor(variant, oddsMode, playerColor)
        val initialClockMs = if (customMinutes != null) customMinutes.coerceIn(1, 30) * 60_000L else timeControl.initialMs
        val incMs = if (customMinutes != null) customIncrementSec.coerceIn(0, 30) * 1_000L else null
        _activeGame.value = ActiveGameState(
            mode = ActiveGameMode.AI,
            board = freshBoard,
            boardSnapshots = listOf(freshBoard),
            status = GameStatus.IN_PROGRESS,
            playerColor = playerColor,
            player1Name = currentProfile().displayName,
            opponentName = bot?.name ?: "${difficulty.title} AI",
            opponentRating = bot?.rating ?: difficulty.rating,
            bot = bot,
            difficulty = bot?.difficulty ?: difficulty,
            timeControl = timeControl,
            whiteClockMs = initialClockMs,
            blackClockMs = initialClockMs,
            flipped = playerColor == PieceColor.BLACK,
            variant = variant,
            oddsMode = oddsMode,
            bossIndex = bossIndex,
            customIncrementMs = incMs
        )
        startClockLoop()
        if (playerColor == PieceColor.BLACK) triggerAiMoveIfNeeded()
    }

    fun startFromCustomFen(
        fen: String,
        vsAi: Boolean,
        difficulty: AiDifficulty = AiDifficulty.INTERMEDIATE,
        playerColor: PieceColor = PieceColor.WHITE,
        timeControl: TimeControl = TimeControl.BLITZ_5_0
    ) {
        activeTournamentMatchId = null
        stopActiveGameJobs()
        lowTimeAlertFired = false
        val board = ChessBoard.fromFen(fen.trim())
        _activeGame.value = ActiveGameState(
            mode = if (vsAi) ActiveGameMode.AI else ActiveGameMode.PASS_AND_PLAY,
            board = board,
            boardSnapshots = listOf(board),
            status = board.evaluateStatus(),
            playerColor = playerColor,
            player1Name = if (vsAi) currentProfile().displayName else "Player 1",
            opponentName = if (vsAi) "${difficulty.title} AI" else "Player 2",
            opponentRating = if (vsAi) difficulty.rating else currentProfile().rating.toInt(),
            difficulty = difficulty,
            timeControl = timeControl,
            whiteClockMs = timeControl.initialMs,
            blackClockMs = timeControl.initialMs,
            flipped = playerColor == PieceColor.BLACK
        )
        startClockLoop()
        if (vsAi && board.sideToMove != playerColor) triggerAiMoveIfNeeded()
    }

    fun startPassAndPlay(
        timeControl: TimeControl = TimeControl.BLITZ_5_0,
        player1Color: PieceColor = PieceColor.WHITE,
        variant: ChessVariant = ChessVariant.STANDARD,
        oddsMode: OddsMode = OddsMode.STANDARD,
        p1Name: String = "Player 1",
        p2Name: String = "Player 2",
        tournamentP1Id: String? = null,
        tournamentP2Id: String? = null
    ) {
        if (tournamentP1Id == null) activeTournamentMatchId = null
        stopActiveGameJobs()
        lowTimeAlertFired = false
        val freshBoard = VariantHelper.startingBoardFor(variant, oddsMode, player1Color)
        _activeGame.value = ActiveGameState(
            mode = ActiveGameMode.PASS_AND_PLAY,
            board = freshBoard,
            boardSnapshots = listOf(freshBoard),
            status = GameStatus.IN_PROGRESS,
            playerColor = player1Color,
            player1Name = p1Name.ifBlank { "Player 1" },
            opponentName = p2Name.ifBlank { "Player 2" },
            opponentRating = currentProfile().rating.toInt(),
            timeControl = timeControl,
            whiteClockMs = timeControl.initialMs,
            blackClockMs = timeControl.initialMs,
            flipped = player1Color == PieceColor.BLACK,
            variant = variant,
            oddsMode = oddsMode,
            tournamentP1Id = tournamentP1Id,
            tournamentP2Id = tournamentP2Id
        )
        startClockLoop()
    }

    fun createOnlineGame(timeControl: TimeControl, publicLobby: Boolean) {
        val repo = repository ?: run { postToast("Online multiplayer requires Firebase setup in this build."); return }
        viewModelScope.launch {
            repo.createOnlineMatch(currentProfile(), timeControl, publicLobby)
                .onSuccess { match ->
                    postToast(if (publicLobby) "Lobby room ${match.roomCode} created!" else "Friend room code: ${match.roomCode}")
                    openOnlineMatch(match.roomCode)
                }
                .onFailure { e -> postToast(e.localizedMessage ?: "Failed to create room.") }
        }
    }

    fun joinOnlineGame(roomCode: String) {
        val repo = repository ?: run { postToast("Online multiplayer requires Firebase setup in this build."); return }
        viewModelScope.launch {
            repo.joinOnlineMatch(roomCode, currentProfile())
                .onSuccess { match -> openOnlineMatch(match.roomCode) }
                .onFailure { e -> postToast(e.localizedMessage ?: "Could not join room.") }
        }
    }

    fun openOnlineMatch(roomCode: String) {
        val repo = repository ?: run { postToast("Online multiplayer requires Firebase setup in this build."); return }
        activeTournamentMatchId = null
        stopActiveGameJobs()
        lowTimeAlertFired = false
        val code = roomCode.uppercase()
        onlineMatchJob = viewModelScope.launch {
            repo.observeMatch(code, currentUserId)
                .catch { e -> postToast("Lost match sync: ${e.localizedMessage}") }
                .collect { match ->
                    if (match == null) return@collect
                    val isWhite = match.whiteUserId == currentUserId
                    val myColor = if (isWhite) PieceColor.WHITE else PieceColor.BLACK
                    val oppName = if (isWhite) match.blackName else match.whiteName
                    val oppRating = (if (isWhite) match.blackRating else match.whiteRating).let { if (it > 0) it.toInt() else 1200 }
                    val (replayedSnaps, replayedMoves) = if (match.pgn.isNotBlank()) {
                        ChessPgnTools.replayPgn(match.pgn)
                    } else {
                        listOf(ChessBoard.fromFen(match.fen)) to emptyList()
                    }
                    val board = replayedSnaps.lastOrNull()?.takeIf { replayedMoves.size.toLong() == match.moveCount }
                        ?: ChessBoard.fromFen(match.fen)
                    val historyRecords = replayedMoves.mapIndexed { idx, (mv, san) ->
                        MoveRecord(san, mv.toUci(), replayedSnaps.getOrNull(idx + 1)?.toFen() ?: match.fen, mv)
                    }
                    val (capW, capB) = GameSessionHelpers.recomputeCaptures(replayedSnaps, historyRecords)
                    val lastMove = historyRecords.lastOrNull()?.move ?: match.lastMoveUci.takeIf { it.length >= 4 }?.let {
                        ChessMove.parseUci(it)?.let { (pair, promo) -> ChessMove(pair.first, pair.second, promotion = promo) }
                    }
                    val status = board.evaluateStatus()
                    val finished = match.status == "FINISHED"
                    val title = if (finished) when (match.winner) {
                        "DRAW" -> "Draw"
                        "WHITE" -> if (myColor == PieceColor.WHITE) "Victory" else "Defeat"
                        "BLACK" -> if (myColor == PieceColor.BLACK) "Victory" else "Defeat"
                        else -> "Game Over"
                    } else null

                    val prev = _activeGame.value
                    if (prev != null && prev.onlineRoomCode == code && match.moveCount > prev.history.size.toLong() && !finished) {
                        soundManager.playMove()
                    }

                    val tc = TimeControl.entries.firstOrNull { it.label == match.timeControl } ?: TimeControl.BLITZ_5_0
                    _activeGame.value = ActiveGameState(
                        mode = ActiveGameMode.ONLINE,
                        board = board,
                        boardSnapshots = if (replayedSnaps.isNotEmpty()) replayedSnaps else listOf(board),
                        status = status,
                        playerColor = myColor,
                        player1Name = currentProfile().displayName,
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
                        resultRecorded = prev?.resultRecorded ?: recordedOnlineRooms.contains(code),
                        lastRatingDelta = prev?.lastRatingDelta ?: 0L,
                        premove = if (board.sideToMove == myColor) null else prev?.premove,
                        premoveQueue = if (board.sideToMove == myColor) emptyList() else prev?.premoveQueue.orEmpty(),
                        capturedByWhite = capW,
                        capturedByBlack = capB,
                        history = historyRecords
                    )

                    val queuedOnline = prev?.premoveQueue?.firstOrNull() ?: prev?.premove
                    if (!finished && board.sideToMove == myColor && queuedOnline != null) {
                        val pm = board.findLegalMove(queuedOnline.first, queuedOnline.second, PieceType.QUEEN)
                            ?: board.findLegalMove(queuedOnline.first, queuedOnline.second, null)
                        if (pm != null) {
                            viewModelScope.launch { delay(90L); applyActiveMove(pm) }
                        }
                    }

                    if (finished && !recordedOnlineRooms.contains(code)) {
                        recordedOnlineRooms.add(code)
                        if (status == GameStatus.CHECKMATE_WHITE_WINS || status == GameStatus.CHECKMATE_BLACK_WINS) {
                            soundManager.playCheckmateEffect(localPrefs.value.checkmateEffect, speak = true)
                        } else if (title == "Victory") soundManager.playVictory() else if (title == "Defeat") soundManager.playDefeat()
                        val resultStr = when (title) { "Victory" -> "WIN"; "Defeat" -> "LOSS"; else -> "DRAW" }
                        recordMatchOutcome(resultStr, match.resultReason.ifEmpty { "Completed" })
                    }
                }
        }
        startClockLoop()
    }

    fun closeActiveGame() {
        stopActiveGameJobs()
        activeTournamentMatchId = null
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
                val activeClock = if (isWhiteTurn) newW else newB
                if (!lowTimeAlertFired && activeClock in 1L..9999L && (g.mode == ActiveGameMode.PASS_AND_PLAY || g.board.sideToMove == g.playerColor)) {
                    lowTimeAlertFired = true
                    soundManager.playLowTimePulse()
                }

                if (newW == 0L || newB == 0L) {
                    val timeoutWinner = if (newW == 0L) PieceColor.BLACK else PieceColor.WHITE
                    val title = when {
                        g.mode == ActiveGameMode.PASS_AND_PLAY -> {
                            if (timeoutWinner == PieceColor.WHITE) "${g.player1Name} Wins" else "${g.opponentName} Wins"
                        }
                        timeoutWinner == g.playerColor -> "Victory"
                        else -> "Defeat"
                    }
                    _activeGame.update { it?.copy(whiteClockMs = newW, blackClockMs = newB, gameOverTitle = title, gameOverReason = "Time expired") }
                    soundManager.playDefeat()
                    if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
                        repository?.submitOnlineMove(
                            g.onlineRoomCode, g.board.toFen(), g.buildPgn(currentProfile().displayName),
                            g.board.sideToMove.name, g.lastMove?.toUci().orEmpty(), g.history.size.toLong(),
                            newW, newB, "FINISHED", timeoutWinner.name, "Time expired"
                        )
                    } else if (!g.resultRecorded) {
                        recordMatchOutcome(if (timeoutWinner == g.playerColor) "WIN" else "LOSS", "Time expired")
                    }
                    activeTournamentMatchId?.let { resolveTournamentMatch(it, timeoutWinner == PieceColor.WHITE) }
                    break
                } else {
                    _activeGame.update { it?.copy(whiteClockMs = newW, blackClockMs = newB) }
                }
            }
        }
    }

    // --- Board Interaction ---

    fun triggerBerserk() {
        val g = _activeGame.value ?: return
        if (g.history.size >= 2 || g.berserkActive || g.timeControl == TimeControl.UNLIMITED) return
        val newW = if (g.playerColor == PieceColor.WHITE) (g.whiteClockMs / 2L).coerceAtLeast(15_000L) else g.whiteClockMs
        val newB = if (g.playerColor == PieceColor.BLACK) (g.blackClockMs / 2L).coerceAtLeast(15_000L) else g.blackClockMs
        _activeGame.update { it?.copy(whiteClockMs = newW, blackClockMs = newB, customIncrementMs = 0L, berserkActive = true) }
        postToast("Berserk activated! Half clock, 0 increment.")
    }

    fun applySanInput(rawSan: String): Boolean {
        val g = _activeGame.value ?: return false
        if (g.gameOverTitle != null || g.status.isGameOver() || g.thinking) return false
        if (g.mode != ActiveGameMode.PASS_AND_PLAY && g.board.sideToMove != g.playerColor) return false
        val move = ChessPgnTools.matchSanOrUci(g.board, rawSan) ?: return false
        applyActiveMove(move)
        return true
    }

    fun confirmPendingMove() {
        val move = _activeGame.value?.pendingConfirmMove ?: return
        _activeGame.update { it?.copy(pendingConfirmMove = null) }
        applyActiveMove(move)
    }

    fun cancelPendingMove() {
        _activeGame.update { it?.copy(pendingConfirmMove = null, selectedSquare = null, legalMoves = emptyList()) }
    }

    fun onActiveSquareTap(square: Square) {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null || g.status.isGameOver()) return
        if (g.mode == ActiveGameMode.ONLINE && g.onlineStatus != "ACTIVE") return

        if (g.mode != ActiveGameMode.PASS_AND_PLAY && g.board.sideToMove != g.playerColor) {
            val clickedPiece = g.board.get(square)
            val sel = g.selectedSquare
            if (sel != null) {
                if (sel == square) {
                    _activeGame.update { it?.copy(selectedSquare = null, premove = null, premoveQueue = emptyList()) }
                } else {
                    val nextQ = (g.premoveQueue + (sel to square)).takeLast(3)
                    _activeGame.update { it?.copy(selectedSquare = null, premove = nextQ.firstOrNull(), premoveQueue = nextQ) }
                }
            } else if (clickedPiece != null && clickedPiece.color == g.playerColor) {
                _activeGame.update { it?.copy(selectedSquare = square, legalMoves = emptyList()) }
            } else if (g.premove != null || g.premoveQueue.isNotEmpty()) {
                _activeGame.update { it?.copy(premove = null, premoveQueue = emptyList(), selectedSquare = null) }
            }
            return
        }

        if (g.thinking) return

        val dropType = g.selectedPocketPiece
        if (g.variant == ChessVariant.CRAZYHOUSE && dropType != null) {
            val mover = g.board.sideToMove
            if (CrazyhouseHelper.isLegalDrop(g.board, Piece(dropType, mover), square)) {
                handleCrazyhouseDrop(g, dropType, mover, square)
                return
            } else {
                _activeGame.update { it?.copy(selectedPocketPiece = null) }
            }
        }

        val selected = g.selectedSquare
        if (selected != null) {
            val matching = g.legalMoves.filter { it.to == square }
            if (matching.isNotEmpty()) {
                handleChosenLegalMove(matching, selected, square)
                return
            }
        }

        val piece = g.board.get(square)
        if (piece != null && piece.color == g.board.sideToMove) {
            val rawMoves = g.board.legalMovesFrom(square)
            val moves = if (g.variant == ChessVariant.ANTICHESS) {
                val forced = AntichessHelper.filterForcedCaptures(g.board, g.board.generateLegalMoves(g.board.sideToMove))
                rawMoves.filter { it in forced }
            } else rawMoves
            _activeGame.update { it?.copy(selectedSquare = square, legalMoves = moves, userArrows = emptyList(), selectedPocketPiece = null, pendingConfirmMove = null) }
        } else {
            _activeGame.update { it?.copy(selectedSquare = null, legalMoves = emptyList(), userArrows = emptyList(), pendingConfirmMove = null) }
        }
    }

    fun movePieceByDrag(from: Square, to: Square) {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null || g.status.isGameOver() || g.thinking) return
        if (g.mode == ActiveGameMode.ONLINE && g.onlineStatus != "ACTIVE") return
        if (g.mode != ActiveGameMode.PASS_AND_PLAY && g.board.sideToMove != g.playerColor) {
            val nextQ = (g.premoveQueue + (from to to)).takeLast(3)
            _activeGame.update { it?.copy(selectedSquare = null, premove = nextQ.firstOrNull(), premoveQueue = nextQ) }
            return
        }
        val rawMoves = g.board.legalMovesFrom(from).filter { it.to == to }
        val moves = if (g.variant == ChessVariant.ANTICHESS) {
            val forced = AntichessHelper.filterForcedCaptures(g.board, g.board.generateLegalMoves(g.board.sideToMove))
            rawMoves.filter { it in forced }
        } else rawMoves
        if (moves.isNotEmpty()) handleChosenLegalMove(moves, from, to)
    }

    private fun handleChosenLegalMove(matching: List<ChessMove>, from: Square, to: Square) {
        val settings = localPrefs.value.visualSettings
        val chosen = if (matching.any { it.promotion != null }) {
            if (settings.autoQueen) {
                matching.firstOrNull { it.promotion == PieceType.QUEEN } ?: matching.first()
            } else {
                _activeGame.update { it?.copy(pendingPromotion = from to to) }
                return
            }
        } else matching.first()

        if (settings.confirmMove && _activeGame.value?.mode != ActiveGameMode.PASS_AND_PLAY) {
            _activeGame.update { it?.copy(pendingConfirmMove = chosen, selectedSquare = null, legalMoves = emptyList()) }
        } else {
            applyActiveMove(chosen)
        }
    }

    private fun handleCrazyhouseDrop(g: ActiveGameState, dropType: PieceType, mover: PieceColor, square: Square) {
        val nextBoard = CrazyhouseHelper.dropPiece(g.board, Piece(dropType, mover), square)
        val nextWPocket = if (mover == PieceColor.WHITE) g.whitePocket.toMutableList().apply { remove(dropType) } else g.whitePocket
        val nextBPocket = if (mover == PieceColor.BLACK) g.blackPocket.toMutableList().apply { remove(dropType) } else g.blackPocket
        val nextStatus = nextBoard.evaluateStatus()
        val rec = MoveRecord("${dropType.sanSymbol}@${square.toAlgebraic()}", "${dropType.fenChar}@${square.toAlgebraic()}", nextBoard.toFen(), ChessMove(square, square))
        val (title, reason) = GameSessionHelpers.evaluateGameOverBanner(nextStatus, g.mode, g.playerColor, g.player1Name, g.opponentName)
        if (nextStatus.isGameOver()) {
            if (nextStatus == GameStatus.CHECKMATE_WHITE_WINS || nextStatus == GameStatus.CHECKMATE_BLACK_WINS) {
                soundManager.playCheckmateEffect(localPrefs.value.checkmateEffect, speak = true)
            } else soundManager.playVictory()
        } else soundManager.playMove()

        _activeGame.update {
            it?.copy(
                board = nextBoard,
                status = nextStatus,
                selectedSquare = null,
                legalMoves = emptyList(),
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
        if (nextStatus.isGameOver()) {
            val res = when (title) { "Victory" -> "WIN"; "Defeat" -> "LOSS"; else -> "DRAW" }
            recordMatchOutcome(res, reason ?: "Completed")
            activeTournamentMatchId?.let { resolveTournamentMatch(it, res == "WIN") }
        } else if (g.mode == ActiveGameMode.AI) triggerAiMoveIfNeeded()
    }

    fun selectPromotion(type: PieceType) {
        val g = _activeGame.value ?: return
        val pending = g.pendingPromotion ?: return
        val move = g.board.findLegalMove(pending.first, pending.second, type) ?: return
        _activeGame.update { it?.copy(pendingPromotion = null) }
        applyActiveMove(move)
    }

    fun dismissPromotion() { _activeGame.update { it?.copy(pendingPromotion = null) } }

    private fun applyActiveMove(move: ChessMove) {
        val g = _activeGame.value ?: return
        val san = g.board.toSan(move)
        val movedColor = g.board.sideToMove
        val tr = GameSessionHelpers.computeVariantTransition(g, move)
        if (tr.capturedPieceType != null) viewModelScope.launch { preferencesManager.recordCapture() }

        val inc = g.customIncrementMs ?: g.timeControl.incrementMs
        val newW = if (movedColor == PieceColor.WHITE) g.whiteClockMs + inc else g.whiteClockMs
        val newB = if (movedColor == PieceColor.BLACK) g.blackClockMs + inc else g.blackClockMs
        playSoundForMove(move, tr.nextStatus)

        val record = MoveRecord(san, move.toUci(), tr.nextBoard.toFen(), move)
        val updatedHistory = g.history + record
        val updatedSnapshots = g.boardSnapshots + tr.nextBoard
        val updatedCapW = if (tr.capturedPieceType != null && movedColor == PieceColor.WHITE) g.capturedByWhite + tr.capturedPieceType else g.capturedByWhite
        val updatedCapB = if (tr.capturedPieceType != null && movedColor == PieceColor.BLACK) g.capturedByBlack + tr.capturedPieceType else g.capturedByBlack
        val updatedPocketW = if (g.variant == ChessVariant.CRAZYHOUSE && tr.capturedPieceType != null && movedColor == PieceColor.WHITE && tr.capturedPieceType != PieceType.KING) g.whitePocket + tr.capturedPieceType else g.whitePocket
        val updatedPocketB = if (g.variant == ChessVariant.CRAZYHOUSE && tr.capturedPieceType != null && movedColor == PieceColor.BLACK && tr.capturedPieceType != PieceType.KING) g.blackPocket + tr.capturedPieceType else g.blackPocket
        val shouldAutoFlip = g.mode == ActiveGameMode.PASS_AND_PLAY && localPrefs.value.visualSettings.autoFlipPassPlay

        _activeGame.update {
            it?.copy(
                board = tr.nextBoard,
                status = tr.nextStatus,
                selectedSquare = null,
                selectedPocketPiece = null,
                legalMoves = emptyList(),
                pendingConfirmMove = null,
                lastMove = move,
                hintMove = null,
                history = updatedHistory,
                boardSnapshots = updatedSnapshots,
                whiteClockMs = newW,
                blackClockMs = newB,
                flipped = if (shouldAutoFlip) tr.nextBoard.sideToMove == PieceColor.BLACK else it.flipped,
                gameOverTitle = tr.bannerTitle,
                gameOverReason = tr.bannerReason,
                capturedByWhite = updatedCapW,
                capturedByBlack = updatedCapB,
                whiteChecksGiven = tr.whiteChecksGiven,
                blackChecksGiven = tr.blackChecksGiven,
                whitePocket = updatedPocketW,
                blackPocket = updatedPocketB,
                userArrows = emptyList()
            )
        }

        if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
            val winnerStr = when (tr.nextStatus) {
                GameStatus.CHECKMATE_WHITE_WINS -> "WHITE"
                GameStatus.CHECKMATE_BLACK_WINS -> "BLACK"
                GameStatus.STALEMATE, GameStatus.DRAW_INSUFFICIENT_MATERIAL, GameStatus.DRAW_FIFTY_MOVE, GameStatus.DRAW_THREEFOLD_REPETITION -> "DRAW"
                else -> "NONE"
            }
            viewModelScope.launch {
                repository?.submitOnlineMove(
                    g.onlineRoomCode, tr.nextBoard.toFen(), ChessBoard.formatMoveList(updatedHistory.map { it.san }),
                    tr.nextBoard.sideToMove.name, move.toUci(), updatedHistory.size.toLong(), newW, newB,
                    if (tr.nextStatus.isGameOver()) "FINISHED" else "ACTIVE", winnerStr, tr.bannerReason.orEmpty()
                )
            }
        }

        if (tr.nextStatus.isGameOver()) {
            val title = tr.bannerTitle
            if (tr.nextStatus == GameStatus.CHECKMATE_WHITE_WINS || tr.nextStatus == GameStatus.CHECKMATE_BLACK_WINS) {
                soundManager.playCheckmateEffect(localPrefs.value.checkmateEffect, speak = true)
            } else if (title == "Victory" || title?.endsWith("Wins") == true) {
                soundManager.playVictory()
            } else if (title == "Defeat") {
                soundManager.playDefeat()
            }
            val resultStr = when (title) { "Victory" -> "WIN"; "Defeat" -> "LOSS"; else -> "DRAW" }
            if (g.mode != ActiveGameMode.ONLINE) recordMatchOutcome(resultStr, tr.bannerReason ?: "Completed")
            activeTournamentMatchId?.let { matchId ->
                val p1Won = if (g.tournamentP1Id != null) tr.nextStatus == GameStatus.CHECKMATE_WHITE_WINS else resultStr == "WIN"
                resolveTournamentMatch(matchId, p1Won)
            }
            MonarchWidgetProvider.syncStats(appContext, currentProfile().rating.toInt(), if (resultStr == "WIN") localPrefs.value.winStreak + 1 else 0)
        } else {
            if (g.showEvalBar) refreshActiveEval()
            val queued = g.premoveQueue.firstOrNull() ?: g.premove
            if (g.mode == ActiveGameMode.AI && tr.nextBoard.sideToMove == g.playerColor && queued != null) {
                val legalPremove = tr.nextBoard.findLegalMove(queued.first, queued.second, PieceType.QUEEN)
                    ?: tr.nextBoard.findLegalMove(queued.first, queued.second, null)
                val remainingQ = if (g.premoveQueue.isNotEmpty()) g.premoveQueue.drop(1) else emptyList()
                _activeGame.update { it?.copy(premove = remainingQ.firstOrNull(), premoveQueue = remainingQ) }
                if (legalPremove != null) {
                    viewModelScope.launch { delay(110L); applyActiveMove(legalPremove) }
                    return
                }
            }
            if (g.mode == ActiveGameMode.AI) triggerAiMoveIfNeeded()
        }
    }

    private fun triggerAiMoveIfNeeded() {
        val g = _activeGame.value ?: return
        if (g.mode != ActiveGameMode.AI || g.status.isGameOver() || g.gameOverTitle != null || g.board.sideToMove == g.playerColor) return
        aiMoveJob?.cancel()
        aiMoveJob = viewModelScope.launch {
            _activeGame.update { it?.copy(thinking = true) }
            val start = System.currentTimeMillis()
            val move = withContext(Dispatchers.Default) {
                ChessAiEngine.chooseAiMove(g.board, g.difficulty, g.bot?.style ?: BotStyle.BALANCED)
            }
            val elapsed = System.currentTimeMillis() - start
            if (elapsed < 380L) delay(380L - elapsed)
            _activeGame.update { it?.copy(thinking = false) }
            if (move != null) applyActiveMove(move)
        }
    }

    private fun recordMatchOutcome(result: String, reason: String) {
        val g = _activeGame.value ?: return
        if (g.resultRecorded) return
        val profile = currentProfile()
        val expected = 1.0 / (1.0 + 10.0.pow((g.opponentRating - profile.rating) / 400.0))
        val actual = when (result) { "WIN" -> 1.0; "LOSS" -> 0.0; else -> 0.5 }
        val delta = if (g.mode == ActiveGameMode.PASS_AND_PLAY) 0L else kotlin.math.round(28.0 * (actual - expected)).toLong().coerceIn(-36L, 36L)
        _activeGame.update { it?.copy(resultRecorded = true, lastRatingDelta = delta) }
        val pgn = g.buildPgn(profile.displayName)
        val estAcc = (68L + (g.history.size.coerceAtMost(30) / 2L) + if (result == "WIN") 12L else 0L).coerceIn(50L, 98L)
        val isMate = result == "WIN" && reason.contains("Checkmate", ignoreCase = true)

        viewModelScope.launch {
            preferencesManager.recordGamePlayed(
                won = result == "WIN", lost = result == "LOSS", asWhite = g.playerColor == PieceColor.WHITE,
                isMate = isMate, moveCount = (g.history.size + 1) / 2, newElo = (profile.rating + delta).toInt(),
                isBossWin = result == "WIN" && g.bossIndex >= 0, bossIndex = g.bossIndex
            )
            g.bot?.let { bot ->
                val outcome = when (result) { "WIN" -> 1; "LOSS" -> -1; else -> 0 }
                preferencesManager.recordBotRivalry(bot.id, outcome)
            }
            OpeningEcoDetector.detect(g.history.map { it.san })?.let { eco ->
                val outcome = when (result) { "WIN" -> 1; "LOSS" -> -1; else -> 0 }
                preferencesManager.recordOpeningResult(eco.name, outcome)
            }
        }
        val repo = repository ?: return
        viewModelScope.launch {
            repo.recordGameResultAndSave(
                currentUserId, profile, g.opponentName, g.opponentRating.toLong(), g.playerColor.name,
                g.mode.name, result, reason, g.timeControl.label, pgn, g.board.toFen(),
                g.history.size.toLong(), estAcc, delta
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
        val (capW, capB) = GameSessionHelpers.recomputeCaptures(newSnaps, newHistory)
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
                pendingPromotion = null,
                pendingConfirmMove = null,
                selectedPocketPiece = null,
                premove = null,
                premoveQueue = emptyList(),
                capturedByWhite = capW,
                capturedByBlack = capB,
                gameOverTitle = null,
                gameOverReason = null
            )
        }
        if (g.showEvalBar) refreshActiveEval()
    }

    fun flipActiveBoard() { _activeGame.update { it?.copy(flipped = !it.flipped) } }

    fun toggleEvalBar() {
        val next = !(_activeGame.value?.showEvalBar ?: false)
        _activeGame.update { it?.copy(showEvalBar = next) }
        if (next) refreshActiveEval()
    }

    fun requestActiveHint() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE || g.gameOverTitle != null) return
        viewModelScope.launch {
            val eval = withContext(Dispatchers.Default) { ChessAiEngine.analyzePosition(g.board, depth = 2) }
            _activeGame.update { it?.copy(hintMove = eval.bestMove, liveEval = eval) }
            if (eval.bestMoveSan.isNotEmpty()) postToast("Suggested: ${eval.bestMoveSan}")
        }
    }

    private fun refreshActiveEval() {
        val g = _activeGame.value ?: return
        viewModelScope.launch {
            val eval = withContext(Dispatchers.Default) { ChessAiEngine.analyzePosition(g.board, depth = 2) }
            _activeGame.update { it?.copy(liveEval = eval) }
        }
    }

    fun resignActiveGame() {
        val g = _activeGame.value ?: return
        if (g.gameOverTitle != null) return
        if (g.mode == ActiveGameMode.ONLINE && g.onlineRoomCode != null) {
            viewModelScope.launch { repository?.resignOnlineMatch(g.onlineRoomCode, g.playerColor.name) }
        } else if (g.mode == ActiveGameMode.PASS_AND_PLAY) {
            val whiteWins = g.board.sideToMove == PieceColor.BLACK
            val winnerName = if (whiteWins) g.player1Name else g.opponentName
            _activeGame.update { it?.copy(gameOverTitle = "$winnerName Wins", gameOverReason = "Resignation") }
            soundManager.playVictory()
            activeTournamentMatchId?.let { resolveTournamentMatch(it, whiteWins) }
        } else {
            _activeGame.update { it?.copy(gameOverTitle = "Defeat", gameOverReason = "Resignation") }
            soundManager.playDefeat()
            if (!g.resultRecorded) recordMatchOutcome("LOSS", "Resignation")
            activeTournamentMatchId?.let { resolveTournamentMatch(it, false) }
        }
    }

    fun offerOrAcceptOnlineDraw() {
        val g = _activeGame.value ?: return
        val code = g.onlineRoomCode ?: return
        viewModelScope.launch {
            repository?.offerOrAcceptDraw(code, currentUserId, g.onlineDrawOfferedBy)
                ?.onSuccess { if (g.onlineDrawOfferedBy.isEmpty()) postToast("Draw offer sent.") }
        }
    }

    fun rematchActiveGame() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE) return
        if (g.mode == ActiveGameMode.PASS_AND_PLAY) startPassAndPlay(g.timeControl, g.playerColor, g.variant, g.oddsMode, g.player1Name, g.opponentName)
        else startAiGame(g.difficulty, g.bot, g.playerColor, g.timeControl, g.variant, g.oddsMode, g.bossIndex)
    }

    fun swapColorsRematch() {
        val g = _activeGame.value ?: return
        if (g.mode == ActiveGameMode.ONLINE) return
        if (g.mode == ActiveGameMode.PASS_AND_PLAY) {
            startPassAndPlay(g.timeControl, g.playerColor, g.variant, g.oddsMode, g.opponentName, g.player1Name)
        } else {
            startAiGame(g.difficulty, g.bot, g.playerColor.opposite(), g.timeControl, g.variant, g.oddsMode, g.bossIndex)
        }
    }

    // --- Delegated Puzzle, Analysis & Scanner ---

    fun openActiveGameInAnalysis() { _activeGame.value?.let { studyDelegate.openActiveGameInAnalysis(it) } }
    fun openSavedGameInAnalysis(saved: SavedGame) = studyDelegate.openSavedGameInAnalysis(saved)
    fun selectPuzzle(puzzle: ChessPuzzle, category: PuzzleCategory = puzzle.category) = studyDelegate.selectPuzzle(puzzle, category)
    fun startTacticalRush() = studyDelegate.startTacticalRush()
    fun onPuzzleSquareTap(square: Square) = studyDelegate.onPuzzleSquareTap(square)
    fun showPuzzleHint() = studyDelegate.showPuzzleHint()
    fun nextPuzzle() = studyDelegate.nextPuzzle()
    fun askAiPuzzleExplanation() = studyDelegate.askAiPuzzleExplanation()
    fun onAnalysisSquareTap(square: Square) = studyDelegate.onAnalysisSquareTap(square)
    fun analysisStepTo(index: Int) = studyDelegate.analysisStepTo(index)
    fun resetAnalysisBoard() = studyDelegate.resetAnalysisBoard()
    fun toggleAnalysisArrow() { _analysisState.update { it.copy(showBestArrow = !it.showBestArrow) } }
    fun flipAnalysisBoard() { _analysisState.update { it.copy(flipped = !it.flipped) } }
    fun importFenToAnalysis(fen: String) = studyDelegate.importFenOrPgnToAnalysis(fen)
    fun importPgnToAnalysis(pgn: String) = studyDelegate.importFenOrPgnToAnalysis(pgn)
    fun runAnalysisEngine() = studyDelegate.runAnalysisEngine()
    fun askAiCoachForAnalysis() = studyDelegate.askAiCoachForAnalysis()

    fun analyzeBoardPhoto(bitmap: Bitmap, sideToMove: PieceColor, whiteAtBottom: Boolean) {
        val scanner = boardScannerRepository ?: run {
            _boardScanState.value = BoardScanUiState.Error("Board scanner requires Firebase AI Logic in this build.")
            return
        }
        viewModelScope.launch {
            _boardScanState.value = BoardScanUiState.Analyzing
            scanner.scanBoard(bitmap, sideToMove, whiteAtBottom)
                .onSuccess { _boardScanState.value = BoardScanUiState.Success(it) }
                .onFailure { _boardScanState.value = BoardScanUiState.Error(it.localizedMessage ?: "Could not recognize chessboard.") }
        }
    }

    fun resetBoardScan() { _boardScanState.value = BoardScanUiState.Idle }

    private fun playSoundForMove(move: ChessMove, status: GameStatus) {
        when {
            status == GameStatus.CHECKMATE_WHITE_WINS || status == GameStatus.CHECKMATE_BLACK_WINS -> Unit
            move.promotion != null -> soundManager.playPromotion(localPrefs.value.promotionEffect)
            status == GameStatus.CHECK -> soundManager.playCheck()
            move.isCastlingKingside || move.isCastlingQueenside -> soundManager.playCastle()
            move.isCapture -> soundManager.playCapture()
            else -> soundManager.playMove()
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveGameJobs()
        studyDelegate.release()
        spectatorJob?.cancel()
        soundManager.release()
    }
}
