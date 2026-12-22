package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.chess.BoardTheme
import com.example.chess.PuzzleCategory
import com.example.chess.PuzzleLibrary
import com.example.data.AiCoachRepository
import com.example.data.BoardScannerRepository
import com.example.data.MonarchRepository
import com.example.data.PreferencesManager
import com.example.data.UiState
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.signOutUser
import com.example.ui.components.LiquidAuroraBackground
import com.example.ui.screens.AcademyHubScreen
import com.example.ui.screens.AnalysisScreen
import com.example.ui.screens.CameraScannerScreen
import com.example.ui.screens.CheckmateSandboxScreen
import com.example.ui.screens.ChessClockScreen
import com.example.ui.screens.CompeteScreen
import com.example.ui.screens.GameScreen
import com.example.ui.screens.PlayHubScreen
import com.example.ui.screens.PuzzlesScreen
import com.example.ui.screens.SpectatorScreen
import com.example.ui.screens.TournamentScreen
import com.example.ui.screens.TrainingSuiteScreen
import com.example.ui.theme.LocalGlassTokens
import com.example.ui.theme.MonarchTheme
import com.example.util.MoveNotificationManager
import com.example.util.configureAppCheck
import com.example.viewmodel.MonarchViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

private enum class MonarchTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
) {
    PLAY("Play", Icons.Filled.SportsEsports, Icons.Outlined.SportsEsports, "nav_play"),
    PUZZLES("Puzzles", Icons.Filled.Extension, Icons.Outlined.Extension, "nav_puzzles"),
    ANALYZE("Analyze", Icons.Filled.Analytics, Icons.Outlined.Analytics, "nav_analyze"),
    COMPETE("Compete", Icons.Filled.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_compete")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Mandatory Step 1: Configure Firebase App Check with launch intent before any UI or ViewModels
        configureAppCheck(this, intent)
        MoveNotificationManager.ensureChannel(this)

        enableEdgeToEdge()
        setContent {
            MonarchAppRoot()
        }
    }
}

@Composable
private fun MonarchAppRoot() {
    val context = LocalContext.current
    val isFirebaseConfigured = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty()
    }
    if (!isFirebaseConfigured) {
        AuthenticatedMonarchApp(
            currentUserId = "offline_player",
            displayName = "Offline Player",
            photoUrl = null,
            offlineMode = true,
            onSignedOut = {}
        )
        return
    }

    var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    val user = currentUser
    if (user == null) {
        MonarchTheme(darkTheme = true) {
            AuthScreen(onAuthSuccess = { currentUser = Firebase.auth.currentUser })
        }
    } else {
        key(user.uid) {
            AuthenticatedMonarchApp(
                currentUserId = user.uid,
                displayName = user.displayName ?: "Player",
                photoUrl = user.photoUrl?.toString(),
                offlineMode = false,
                onSignedOut = { currentUser = null }
            )
        }
    }
}

@Composable
private fun AuthenticatedMonarchApp(
    currentUserId: String,
    displayName: String,
    photoUrl: String?,
    offlineMode: Boolean,
    onSignedOut: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val viewModel: MonarchViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val repo = if (offlineMode) null else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    MonarchRepository(FirebaseFirestore.getInstance(databaseId))
                }
                val coachRepo = if (offlineMode) null else AiCoachRepository()
                val scannerRepo = if (offlineMode) null else BoardScannerRepository()
                MonarchViewModel(
                    repository = repo,
                    aiCoachRepository = coachRepo,
                    preferencesManager = PreferencesManager(app.applicationContext),
                    appContext = app.applicationContext,
                    currentUserId = currentUserId,
                    initialDisplayName = displayName,
                    initialPhotoUrl = photoUrl,
                    boardScannerRepository = scannerRepo
                )
            }
        }
    )

    val localPrefs by viewModel.localPrefs.collectAsStateWithLifecycle()
    val profileState by viewModel.profileState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val gamesState by viewModel.gamesHistoryState.collectAsStateWithLifecycle()
    val myMatchesState by viewModel.myMatchesState.collectAsStateWithLifecycle()
    val openLobbyState by viewModel.openLobbyState.collectAsStateWithLifecycle()
    val activeGame by viewModel.activeGame.collectAsStateWithLifecycle()
    val puzzleState by viewModel.puzzleState.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val aiCoachState by viewModel.aiCoachState.collectAsStateWithLifecycle()
    val puzzleCoachState by viewModel.puzzleCoachState.collectAsStateWithLifecycle()
    val boardScanState by viewModel.boardScanState.collectAsStateWithLifecycle()
    val tournamentBracket by viewModel.tournamentBracket.collectAsStateWithLifecycle()
    val spectatedMatch by viewModel.spectatedMatch.collectAsStateWithLifecycle()
    val spectatorError by viewModel.spectatorError.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val profile = (profileState as? UiState.Success)?.data
    val darkMode = profile?.darkMode ?: localPrefs.darkMode
    val boardTheme = profile?.boardTheme?.let { BoardTheme.fromNameSafe(it) } ?: localPrefs.boardTheme
    val pieceCustomization = localPrefs.pieceCustomization
    val checkmateEffect = localPrefs.checkmateEffect
    val captureEffect = localPrefs.captureEffect
    val promotionEffect = localPrefs.promotionEffect
    val unlockStats = com.example.chess.UnlockStats(
        gamesPlayed = maxOf(localPrefs.localGamesPlayed, ((profile?.wins ?: 0) + (profile?.losses ?: 0) + (profile?.draws ?: 0)).toInt()),
        wins = maxOf(localPrefs.localWins, (profile?.wins ?: 0).toInt()),
        puzzlesSolved = maxOf(localPrefs.localPuzzlesSolved, (profile?.puzzlesSolved ?: 0).toInt()),
        openingsCompleted = localPrefs.localOpeningsCompleted,
        xp = localPrefs.xp,
        bossStage = localPrefs.bossStage,
        lessonsCompleted = localPrefs.lessonsCompleted,
        endgamesCompleted = localPrefs.endgamesCompleted,
        capturesTotal = localPrefs.capturesTotal,
        winStreak = localPrefs.winStreak,
        bestWinStreak = localPrefs.bestWinStreak,
        fastestMateMoves = localPrefs.fastestMateMoves
    )
    val soundEnabled = profile?.soundEnabled ?: localPrefs.soundEnabled
    val hapticsEnabled = profile?.hapticsEnabled ?: localPrefs.hapticsEnabled
    val notificationsEnabled = profile?.notificationsEnabled ?: localPrefs.notificationsEnabled

    var currentTab by remember { mutableStateOf(MonarchTab.PLAY) }
    var showCameraScanner by remember { mutableStateOf(false) }
    var showOpenings by remember { mutableStateOf(false) }
    var showClock by remember { mutableStateOf(false) }
    var showSandbox by remember { mutableStateOf(false) }
    var showAcademy by remember { mutableStateOf(false) }
    var showTraining by remember { mutableStateOf(false) }
    var showTournaments by remember { mutableStateOf(false) }
    var showSpectator by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    MonarchTheme(darkTheme = darkMode) {
        Box(modifier = Modifier.fillMaxSize()) {
            val overlayMode = when {
                showCameraScanner -> "camera"
                showOpenings -> "openings"
                showClock -> "clock"
                showSandbox -> "sandbox"
                showAcademy -> "academy"
                showTraining -> "training"
                showTournaments -> "tournament"
                showSpectator -> "spectate"
                activeGame != null -> "game"
                else -> "hub"
            }
            AnimatedContent(
                targetState = overlayMode,
                transitionSpec = {
                    if (targetState != "hub") {
                        (slideInVertically(spring(dampingRatio = 0.85f, stiffness = Spring.StiffnessMediumLow)) { it / 4 } + fadeIn(tween(220))) togetherWith
                            fadeOut(tween(180))
                    } else {
                        fadeIn(tween(180)) togetherWith
                            (slideOutVertically(tween(200)) { it / 4 } + fadeOut(tween(180)))
                    }
                },
                label = "overlayTransition"
            ) { mode ->
                val game = activeGame
                if (mode == "camera") {
                    CameraScannerScreen(
                        scanState = boardScanState,
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        offlineMode = offlineMode,
                        onAnalyzePhoto = viewModel::analyzeBoardPhoto,
                        onResetScan = viewModel::resetBoardScan,
                        onOpenInAnalysis = { fen ->
                            viewModel.importFenToAnalysis(fen)
                            showCameraScanner = false
                            currentTab = MonarchTab.ANALYZE
                        },
                        onBack = {
                            viewModel.resetBoardScan()
                            showCameraScanner = false
                        },
                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } }
                    )
                } else if (mode == "openings") {
                    com.example.ui.screens.OpeningTrainerScreen(
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        checkmateEffect = checkmateEffect,
                        captureEffect = captureEffect,
                        onOpeningCompleted = {
                            viewModel.recordOpeningCompleted()
                            scope.launch { snackbarHostState.showSnackbar("Opening complete! Black Hole finisher unlocked.") }
                        },
                        onMoveSound = { isCap -> if (isCap) viewModel.soundManager.playCapture() else viewModel.soundManager.playMove() },
                        onWrongSound = { viewModel.soundManager.playPuzzleWrong() },
                        onSolvedSound = { viewModel.soundManager.playPuzzleSolved() },
                        onBack = { showOpenings = false }
                    )
                } else if (mode == "clock") {
                    ChessClockScreen(
                        onTickSound = { viewModel.soundManager.playClockTick() },
                        onBack = { showClock = false }
                    )
                } else if (mode == "sandbox") {
                    CheckmateSandboxScreen(
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        equippedEffect = checkmateEffect,
                        captureEffect = captureEffect,
                        atmosphere = localPrefs.atmosphere,
                        boardTexture = localPrefs.boardTexture,
                        visualSettings = localPrefs.visualSettings,
                        unlockStats = unlockStats,
                        onSelectEffect = viewModel::setCheckmateEffect,
                        onPreviewSound = viewModel::previewCheckmateSound,
                        onBack = { showSandbox = false }
                    )
                } else if (mode == "academy") {
                    AcademyHubScreen(
                        bossStage = localPrefs.bossStage,
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        checkmateEffect = checkmateEffect,
                        captureEffect = captureEffect,
                        atmosphere = localPrefs.atmosphere,
                        boardTexture = localPrefs.boardTexture,
                        visualSettings = localPrefs.visualSettings,
                        customPuzzles = localPrefs.customPuzzles,
                        onPlayBoss = { bot, idx ->
                            showAcademy = false
                            viewModel.startAiGame(
                                difficulty = bot.difficulty,
                                bot = bot,
                                bossIndex = idx
                            )
                        },
                        onLessonCompleted = viewModel::recordLessonCompleted,
                        onEndgameCompleted = viewModel::recordEndgameCompleted,
                        onSaveCustomPuzzle = viewModel::saveCustomPuzzle,
                        onStartSparring = { fen, label ->
                            showAcademy = false
                            viewModel.startEndgameSparring(fen, label)
                        },
                        onBack = { showAcademy = false }
                    )
                } else if (mode == "training") {
                    TrainingSuiteScreen(
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        survivalBestScore = localPrefs.survivalBestScore,
                        coordBestScore = localPrefs.coordBestScore,
                        blunderDeck = localPrefs.blunderDeck,
                        repertoire = localPrefs.repertoire,
                        onSaveSurvivalBest = viewModel::saveSurvivalBest,
                        onSaveCoordBest = viewModel::saveCoordBest,
                        onUpdateBlunderDeck = viewModel::updateBlunderDeck,
                        onSaveRepertoire = viewModel::saveRepertoire,
                        onSoundMove = { ok -> if (ok) viewModel.soundManager.playPuzzleSolved() else viewModel.soundManager.playPuzzleWrong() },
                        onBack = { showTraining = false }
                    )
                } else if (mode == "tournament") {
                    TournamentScreen(
                        bracket = tournamentBracket,
                        onCreateCup = viewModel::createTournament,
                        onStartFriendsTournament = viewModel::startFriendsTournament,
                        onCreateOnlineFriendCup = { tc ->
                            showTournaments = false
                            viewModel.createOnlineFriendCup(tc)
                        },
                        onJoinOnlineByCode = { code ->
                            showTournaments = false
                            viewModel.joinOnlineGame(code)
                        },
                        onPlayMatch = { match ->
                            showTournaments = false
                            viewModel.playTournamentMatch(match)
                        },
                        onSimulateMyMatch = { match, won ->
                            viewModel.resolveTournamentMatch(match.id, won)
                        },
                        onBack = { showTournaments = false }
                    )
                } else if (mode == "spectate") {
                    SpectatorScreen(
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        match = spectatedMatch,
                        errorMessage = spectatorError,
                        onJoinSpectate = viewModel::observeSpectatorRoom,
                        onStopSpectate = viewModel::stopSpectating,
                        onBack = { showSpectator = false }
                    )
                } else if (mode == "game" && game != null) {
                    GameScreen(
                        game = game,
                        playerName = profile?.displayName ?: displayName,
                        playerRating = profile?.rating ?: 1200L,
                        boardTheme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        checkmateEffect = checkmateEffect,
                        captureEffect = captureEffect,
                        promotionEffect = promotionEffect,
                        soundPack = localPrefs.soundPack,
                        atmosphere = localPrefs.atmosphere,
                        boardTexture = localPrefs.boardTexture,
                        visualSettings = localPrefs.visualSettings,
                        h2hWins = localPrefs.h2hWins,
                        h2hLosses = localPrefs.h2hLosses,
                        unlockStats = unlockStats,
                        soundEnabled = soundEnabled,
                        onSquareTap = viewModel::onActiveSquareTap,
                        onDragMove = viewModel::movePieceByDrag,
                        onDrawArrow = viewModel::toggleUserArrow,
                        onQuickReaction = viewModel::sendQuickReaction,
                        onSelectPromotion = viewModel::selectPromotion,
                        onDismissPromotion = viewModel::dismissPromotion,
                        onConfirmMove = viewModel::confirmPendingMove,
                        onCancelConfirmMove = viewModel::cancelPendingMove,
                        onBerserk = viewModel::triggerBerserk,
                        onApplySanInput = viewModel::applySanInput,
                        onSaveNote = viewModel::saveActiveGameNote,
                        onSwapColorsRematch = viewModel::swapColorsRematch,
                        onUndo = viewModel::undoMove,
                        onFlip = viewModel::flipActiveBoard,
                        onToggleEval = viewModel::toggleEvalBar,
                        onHint = viewModel::requestActiveHint,
                        onResign = viewModel::resignActiveGame,
                        onDrawOffer = viewModel::offerOrAcceptOnlineDraw,
                        onToggleSound = { viewModel.setSoundEnabled(!soundEnabled) },
                        onSetBoardTheme = viewModel::setBoardTheme,
                        onSelectPiecePreset = viewModel::applyPiecePreset,
                        onSelectPieceStyle = viewModel::setPieceStyle,
                        onSelectLightTint = viewModel::setLightPieceTint,
                        onSelectDarkTint = viewModel::setDarkPieceTint,
                        onSelectCheckmateEffect = viewModel::setCheckmateEffect,
                        onSelectCaptureEffect = viewModel::setCaptureEffect,
                        onSelectPromotionEffect = viewModel::setPromotionEffect,
                        onSelectSoundPack = viewModel::setSoundPack,
                        onSelectAtmosphere = viewModel::setAtmosphere,
                        onSelectBoardTexture = viewModel::setBoardTexture,
                        onUpdateVisualSettings = viewModel::updateVisualSettings,
                        onPreviewCheckmateSound = viewModel::previewCheckmateSound,
                        onPreviewPromotionSound = viewModel::previewPromotionSound,
                        onRematch = viewModel::rematchActiveGame,
                        onAnalyze = {
                            viewModel.openActiveGameInAnalysis()
                            viewModel.closeActiveGame()
                            currentTab = MonarchTab.ANALYZE
                        },
                        onBack = viewModel::closeActiveGame,
                        onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                        moveTrailsEnabled = localPrefs.moveTrailsEnabled,
                        pieceGlowAuras = localPrefs.pieceGlowAuras,
                        customHexEnabled = localPrefs.customHexEnabled,
                        customLightHex = localPrefs.customLightHex,
                        customDarkHex = localPrefs.customDarkHex,
                        onSelectPocketPiece = viewModel::selectPocketPiece
                    )
                } else {
                    LiquidAuroraBackground {
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                        ) {
                            val isWide = maxWidth >= 700.dp
                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isWide) {
                                    NavigationRail(
                                        containerColor = Color.Transparent,
                                        modifier = Modifier.fillMaxHeight()
                                    ) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        MonarchTab.entries.forEach { tab ->
                                            NavigationRailItem(
                                                selected = currentTab == tab,
                                                onClick = { currentTab = tab },
                                                icon = {
                                                    Icon(
                                                        imageVector = if (currentTab == tab) tab.selectedIcon else tab.unselectedIcon,
                                                        contentDescription = tab.label
                                                    )
                                                },
                                                label = { Text(tab.label) },
                                                modifier = Modifier.testTag(tab.tag)
                                            )
                                        }
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight(),
                                    contentAlignment = Alignment.TopCenter
                                ) {
                                    AnimatedContent(
                                        targetState = currentTab,
                                        transitionSpec = {
                                            fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                                        },
                                        modifier = Modifier
                                            .widthIn(max = 640.dp)
                                            .fillMaxSize(),
                                        label = "tabTransition"
                                    ) { tab ->
                                        when (tab) {
                                            MonarchTab.PLAY -> PlayHubScreen(
                                                profile = profile,
                                                currentUserId = currentUserId,
                                                myMatchesState = myMatchesState,
                                                openLobbyState = openLobbyState,
                                                pieceCustomization = pieceCustomization,
                                                onPlayAi = { diff, bot, color, tc, variant, odds ->
                                                    viewModel.startAiGame(diff, bot, color, tc, variant, odds)
                                                },
                                                onPlayPassAndPlay = { tc, color, variant, odds, p1, p2 ->
                                                    viewModel.startPassAndPlay(tc, color, variant, odds, p1, p2)
                                                },
                                                onStartCustomFen = { fen, vsAi, diff, color, tc ->
                                                    viewModel.startFromCustomFen(fen, vsAi, diff, color, tc)
                                                },
                                                onCreateOnline = viewModel::createOnlineGame,
                                                onJoinOnline = viewModel::joinOnlineGame,
                                                onOpenOnlineMatch = viewModel::openOnlineMatch,
                                                onOpenDailyPuzzle = {
                                                    viewModel.selectPuzzle(PuzzleLibrary.dailyPuzzle(), PuzzleCategory.DAILY)
                                                    currentTab = MonarchTab.PUZZLES
                                                },
                                                onOpenCameraScanner = {
                                                    viewModel.resetBoardScan()
                                                    showCameraScanner = true
                                                },
                                                onOpenOpenings = {
                                                    showOpenings = true
                                                },
                                                onOpenAcademy = {
                                                    showAcademy = true
                                                },
                                                onOpenSandbox = {
                                                    showSandbox = true
                                                },
                                                onOpenClock = {
                                                    showClock = true
                                                },
                                                onOpenTraining = {
                                                    showTraining = true
                                                },
                                                onOpenTournaments = {
                                                    showTournaments = true
                                                },
                                                onOpenSpectator = {
                                                    showSpectator = true
                                                }
                                            )

                                            MonarchTab.PUZZLES -> PuzzlesScreen(
                                                puzzleState = puzzleState,
                                                coachState = puzzleCoachState,
                                                profile = profile,
                                                boardTheme = boardTheme,
                                                pieceCustomization = pieceCustomization,
                                                checkmateEffect = checkmateEffect,
                                                captureEffect = captureEffect,
                                                onSelectPuzzle = viewModel::selectPuzzle,
                                                onStartRush = viewModel::startTacticalRush,
                                                onSquareTap = viewModel::onPuzzleSquareTap,
                                                onHint = viewModel::showPuzzleHint,
                                                onNext = viewModel::nextPuzzle,
                                                onAskCoach = viewModel::askAiPuzzleExplanation
                                            )

                                            MonarchTab.ANALYZE -> AnalysisScreen(
                                                state = analysisState,
                                                coachState = aiCoachState,
                                                boardTheme = boardTheme,
                                                pieceCustomization = pieceCustomization,
                                                checkmateEffect = checkmateEffect,
                                                captureEffect = captureEffect,
                                                onMoveSound = { isCap -> if (isCap) viewModel.soundManager.playCapture() else viewModel.soundManager.playMove() },
                                                onWrongSound = { viewModel.soundManager.playPuzzleWrong() },
                                                onSquareTap = viewModel::onAnalysisSquareTap,
                                                onStepTo = viewModel::analysisStepTo,
                                                onToggleArrow = viewModel::toggleAnalysisArrow,
                                                onFlip = viewModel::flipAnalysisBoard,
                                                onReset = viewModel::resetAnalysisBoard,
                                                onImportFen = viewModel::importFenToAnalysis,
                                                onPlayFromPosition = { fen ->
                                                    viewModel.startFromCustomFen(fen, vsAi = true)
                                                },
                                                onAskAiCoach = viewModel::askAiCoachForAnalysis,
                                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                                onOpenCameraScanner = {
                                                    viewModel.resetBoardScan()
                                                    showCameraScanner = true
                                                }
                                            )

                                            MonarchTab.COMPETE -> CompeteScreen(
                                                profile = profile,
                                                leaderboardState = leaderboardState,
                                                gamesState = gamesState,
                                                darkMode = darkMode,
                                                boardTheme = boardTheme,
                                                pieceCustomization = pieceCustomization,
                                                checkmateEffect = checkmateEffect,
                                                captureEffect = captureEffect,
                                                promotionEffect = promotionEffect,
                                                soundPack = localPrefs.soundPack,
                                                atmosphere = localPrefs.atmosphere,
                                                boardTexture = localPrefs.boardTexture,
                                                profileFrame = localPrefs.profileFrame,
                                                visualSettings = localPrefs.visualSettings,
                                                gamesToday = localPrefs.gamesToday,
                                                puzzlesToday = localPrefs.puzzlesToday,
                                                capturesToday = localPrefs.capturesToday,
                                                eloHistory = localPrefs.eloHistory,
                                                whiteWins = localPrefs.whiteWins,
                                                whiteGames = localPrefs.whiteGames,
                                                blackWins = localPrefs.blackWins,
                                                blackGames = localPrefs.blackGames,
                                                unlockStats = unlockStats,
                                                soundEnabled = soundEnabled,
                                                hapticsEnabled = hapticsEnabled,
                                                notificationsEnabled = notificationsEnabled,
                                                onSetDarkMode = viewModel::setDarkMode,
                                                onSetBoardTheme = viewModel::setBoardTheme,
                                                onSelectPiecePreset = viewModel::applyPiecePreset,
                                                onSelectPieceStyle = viewModel::setPieceStyle,
                                                onSelectLightTint = viewModel::setLightPieceTint,
                                                onSelectDarkTint = viewModel::setDarkPieceTint,
                                                onSelectCheckmateEffect = viewModel::setCheckmateEffect,
                                                onSelectCaptureEffect = viewModel::setCaptureEffect,
                                                onSelectPromotionEffect = viewModel::setPromotionEffect,
                                                onSelectSoundPack = viewModel::setSoundPack,
                                                onSelectAtmosphere = viewModel::setAtmosphere,
                                                onSelectBoardTexture = viewModel::setBoardTexture,
                                                onSelectProfileFrame = viewModel::setProfileFrame,
                                                onUpdateVisualSettings = viewModel::updateVisualSettings,
                                                onPreviewCheckmateSound = viewModel::previewCheckmateSound,
                                                onPreviewPromotionSound = viewModel::previewPromotionSound,
                                                onSetSound = viewModel::setSoundEnabled,
                                                onSetHaptics = viewModel::setHapticsEnabled,
                                                onSetNotifications = viewModel::setNotificationsEnabled,
                                                onUpdateDisplayName = viewModel::updateDisplayName,
                                                onAnalyzeSavedGame = { saved ->
                                                    viewModel.openSavedGameInAnalysis(saved)
                                                    currentTab = MonarchTab.ANALYZE
                                                },
                                                onSignOut = {
                                                    if (offlineMode) {
                                                        scope.launch { snackbarHostState.showSnackbar("Running in offline mode (add google-services.json for sign-in).") }
                                                    } else {
                                                        signOutUser(credentialManager, scope, onSignedOut)
                                                    }
                                                },
                                                onNotify = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
                                                moveTrailsEnabled = localPrefs.moveTrailsEnabled,
                                                pieceGlowAuras = localPrefs.pieceGlowAuras,
                                                customHexEnabled = localPrefs.customHexEnabled,
                                                customLightHex = localPrefs.customLightHex,
                                                customDarkHex = localPrefs.customDarkHex,
                                                openingStats = localPrefs.openingStats,
                                                streakFreezes = localPrefs.streakFreezes,
                                                botRivalries = localPrefs.botRivalries,
                                                dailyTriviaCompleted = localPrefs.dailyTriviaDate == PuzzleLibrary.todayKey(),
                                                onCompleteDailyTrivia = { viewModel.completeDailyTrivia(PuzzleLibrary.todayKey()) },
                                                onToggleMoveTrails = viewModel::setMoveTrailsEnabled,
                                                onTogglePieceGlows = viewModel::setPieceGlowAuras,
                                                onToggleCustomHex = viewModel::setCustomHexEnabled,
                                                onUpdateCustomHex = viewModel::updateCustomHexColors
                                            )
                                        }
                                    }

                                    // Crisp docked pure-AMOLED Bottom Navigation Bar on phones
                                    if (!isWide) {
                                        GlassBottomNav(
                                            currentTab = currentTab,
                                            onSelectTab = { currentTab = it },
                                            modifier = Modifier.align(Alignment.BottomCenter)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(if (showCameraScanner) Alignment.TopCenter else Alignment.BottomCenter)
                    .then(
                        if (showCameraScanner) {
                            Modifier
                                .statusBarsPadding()
                                .padding(top = 64.dp, start = 16.dp, end = 16.dp)
                        } else {
                            Modifier
                                .navigationBarsPadding()
                                .padding(bottom = if (activeGame == null) 76.dp else 16.dp, start = 16.dp, end = 16.dp)
                        }
                    )
            )
        }
    }
}

@Composable
private fun GlassBottomNav(
    currentTab: MonarchTab,
    onSelectTab: (MonarchTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalGlassTokens.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(tokens.panelTop)
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(tokens.borderTop)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            MonarchTab.entries.forEach { tab ->
                val selected = tab == currentTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                            else Color.Transparent
                        )
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 8.dp)
                        .testTag(tab.tag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = tab.label,
                        tint = if (selected) MaterialTheme.colorScheme.primary else tokens.subtleText,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = if (selected) MaterialTheme.colorScheme.primary else tokens.subtleText,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
