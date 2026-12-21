package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Draw
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Handshake
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.ChessVariant
import com.example.chess.GameStatus
import com.example.chess.CheckmateEffect
import com.example.chess.OddsMode
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PiecePreset
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.PieceType
import com.example.chess.SoundPack
import com.example.chess.Square
import com.example.chess.UnlockStats
import com.example.ui.components.CheckmateEffectCustomizerContent
import com.example.ui.components.ChessBoardView
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HorizontalEvalBar
import com.example.ui.components.LiquidAuroraBackground
import com.example.ui.components.PieceCustomizerContent
import com.example.ui.components.drawChessPiece
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.chess.BoardHexUtils
import com.example.chess.FogOfWarHelper
import com.example.util.AnimatedGifExporter
import com.example.util.PgnExporter
import com.example.util.VictoryCardSharer
import com.example.viewmodel.ActiveGameMode
import com.example.viewmodel.ActiveGameState
import java.util.Locale
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameScreen(
    game: ActiveGameState,
    playerName: String,
    playerRating: Long,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    soundPack: SoundPack = SoundPack.WOOD,
    atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    boardTexture: BoardTexture = BoardTexture.NONE,
    visualSettings: BoardVisualSettings = BoardVisualSettings(),
    h2hWins: Int = 0,
    h2hLosses: Int = 0,
    unlockStats: UnlockStats = UnlockStats(),
    soundEnabled: Boolean,
    onSquareTap: (Square) -> Unit,
    onDragMove: (Square, Square) -> Unit = { _, _ -> },
    onDrawArrow: (Square, Square) -> Unit = { _, _ -> },
    onQuickReaction: (String) -> Unit = {},
    onSelectPromotion: (PieceType) -> Unit,
    onDismissPromotion: () -> Unit,
    onUndo: () -> Unit,
    onFlip: () -> Unit,
    onToggleEval: () -> Unit,
    onHint: () -> Unit,
    onResign: () -> Unit,
    onDrawOffer: () -> Unit,
    onToggleSound: () -> Unit,
    onSetBoardTheme: (BoardTheme) -> Unit = {},
    onSelectPiecePreset: (PiecePreset) -> Unit = {},
    onSelectPieceStyle: (PieceStyle) -> Unit = {},
    onSelectLightTint: (PieceTint) -> Unit = {},
    onSelectDarkTint: (PieceTint) -> Unit = {},
    onSelectCheckmateEffect: (CheckmateEffect) -> Unit = {},
    onSelectCaptureEffect: (CaptureEffect) -> Unit = {},
    onSelectSoundPack: (SoundPack) -> Unit = {},
    onSelectAtmosphere: (BoardAtmosphere) -> Unit = {},
    onSelectBoardTexture: (BoardTexture) -> Unit = {},
    onUpdateVisualSettings: ((BoardVisualSettings) -> BoardVisualSettings) -> Unit = {},
    onPreviewCheckmateSound: (CheckmateEffect) -> Unit = {},
    onRematch: () -> Unit,
    onAnalyze: () -> Unit,
    onBack: () -> Unit,
    onNotify: (String) -> Unit,
    moveTrailsEnabled: Boolean = true,
    pieceGlowAuras: Boolean = true,
    customHexEnabled: Boolean = false,
    customLightHex: String = "#E2E8F0",
    customDarkHex: String = "#1E293B",
    onSelectPocketPiece: (PieceType?) -> Unit = {}
) {
    BackHandler { onBack() }

    val context = LocalContext.current
    val glass = LocalGlassTokens.current
    var showResignDialog by remember { mutableStateOf(false) }
    var showStyleSheet by remember { mutableStateOf(false) }
    var arrowDrawMode by remember { mutableStateOf(false) }

    val topColor = if (game.flipped) PieceColor.WHITE else PieceColor.BLACK
    val bottomColor = topColor.opposite()

    val topIsMe = game.mode != ActiveGameMode.PASS_AND_PLAY && topColor == game.playerColor
    val topName = if (topIsMe) playerName else if (game.mode == ActiveGameMode.PASS_AND_PLAY && topColor == PieceColor.WHITE) "Player 1" else game.opponentName
    val bottomName = if (!topIsMe && game.mode != ActiveGameMode.PASS_AND_PLAY) playerName else if (game.mode == ActiveGameMode.PASS_AND_PLAY && bottomColor == PieceColor.WHITE) "Player 1" else game.opponentName
    val topRating = if (topIsMe) playerRating.toInt() else game.opponentRating
    val bottomRating = if (!topIsMe && game.mode != ActiveGameMode.PASS_AND_PLAY) playerRating.toInt() else game.opponentRating
    val topClock = if (topColor == PieceColor.WHITE) game.whiteClockMs else game.blackClockMs
    val bottomClock = if (bottomColor == PieceColor.WHITE) game.whiteClockMs else game.blackClockMs
    val topActive = game.board.sideToMove == topColor && game.gameOverTitle == null
    val bottomActive = game.board.sideToMove == bottomColor && game.gameOverTitle == null

    val materialDiff = remember(game.board) { game.board.materialBalance() }

    LiquidAuroraBackground {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("game_back_button")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back to Play Hub")
                        }
                        Column {
                            Text(
                                text = when (game.mode) {
                                    ActiveGameMode.ONLINE -> "Room ${game.onlineRoomCode.orEmpty()}"
                                    ActiveGameMode.PASS_AND_PLAY -> "Pass & Play"
                                    ActiveGameMode.AI -> game.bot?.name ?: "${game.difficulty.title} AI"
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = buildString {
                                    append(if (game.thinking) "Thinking…" else game.timeControl.label)
                                    if (game.variant != ChessVariant.STANDARD) append(" · ${game.variant.badge}")
                                    if (game.oddsMode != OddsMode.STANDARD) append(" · ${game.oddsMode.displayName}")
                                    if (game.mode != ActiveGameMode.ONLINE) append(" · H2H $h2hWins-$h2hLosses")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (game.thinking) MaterialTheme.colorScheme.primary else glass.subtleText
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { showStyleSheet = true }, modifier = Modifier.testTag("game_customize_button")) {
                            Icon(Icons.Outlined.Palette, contentDescription = "Customize board and pieces")
                        }
                        IconButton(onClick = onToggleSound, modifier = Modifier.testTag("game_sound_toggle")) {
                            Icon(
                                imageVector = if (soundEnabled) Icons.Outlined.VolumeUp else Icons.Outlined.VolumeOff,
                                contentDescription = if (soundEnabled) "Mute sound" else "Enable sound"
                            )
                        }
                        IconButton(onClick = onFlip, modifier = Modifier.testTag("game_flip_button")) {
                            Icon(Icons.Outlined.FlipCameraAndroid, contentDescription = "Flip board")
                        }
                    }
                }

                // Online Waiting Banner
                if (game.mode == ActiveGameMode.ONLINE &&
                    (game.onlineStatus == "WAITING" || game.onlineStatus == "PRIVATE_WAITING")
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Waiting for opponent…", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Share code ${game.onlineRoomCode} to play!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = glass.subtleText
                                )
                            }
                            CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        }
                    }
                }

                // Opponent Draw Offer Banner
                if (game.mode == ActiveGameMode.ONLINE &&
                    game.onlineDrawOfferedBy.isNotEmpty() &&
                    game.gameOverTitle == null
                ) {
                    GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 10.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Draw offer active", style = MaterialTheme.typography.labelLarge)
                            TextButton(onClick = onDrawOffer) {
                                Text("Accept / Ping")
                            }
                        }
                    }
                }

                // Top Player Bar + Optional Eval Bar
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PlayerClockHeader(
                        name = topName,
                        rating = topRating,
                        clockMs = topClock,
                        active = topActive,
                        thinking = game.thinking && !topIsMe,
                        materialAdvantage = if (topColor == PieceColor.WHITE) materialDiff else -materialDiff,
                        capturedPieces = if (topColor == PieceColor.WHITE) game.capturedByWhite else game.capturedByBlack,
                        capturedPieceColor = topColor.opposite(),
                        pieceCustomization = pieceCustomization,
                        showClock = game.timeControl.initialMs < 86_000_000L
                    )

                    AnimatedVisibility(visible = game.showEvalBar) {
                        HorizontalEvalBar(evaluation = game.liveEval)
                    }
                }

                // Quick Reaction Floating Pill
                AnimatedVisibility(visible = game.reactionMessage != null) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        GlassBadge(
                            text = game.reactionMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }
                }

                // 3-Check live counters
                if (game.variant == ChessVariant.THREE_CHECK) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        GlassBadge(text = "W Checks: ${game.whiteChecksGiven}/3", color = Color(0xFF38BDF8))
                        GlassBadge(text = "B Checks: ${game.blackChecksGiven}/3", color = Color(0xFFF87171))
                    }
                }

                // Crazyhouse Pocket Hand Tray
                if (game.variant == ChessVariant.CRAZYHOUSE) {
                    val pocket = if (game.board.sideToMove == PieceColor.WHITE) game.whitePocket else game.blackPocket
                    if (pocket.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            itemsIndexed(pocket.distinct()) { _, pType ->
                                val count = pocket.count { it == pType }
                                val active = game.selectedPocketPiece == pType
                                Box(
                                    modifier = Modifier
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surfaceVariant)
                                        .border(1.dp, if (active) MaterialTheme.colorScheme.primary else glass.borderTop, RoundedCornerShape(10.dp))
                                        .clickable { onSelectPocketPiece(pType) }
                                        .padding(horizontal = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${pType.sanSymbol.ifEmpty { "P" }}×$count", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Interactive Chessboard + Animated Emoji Burst Overlay
                val fogMask = remember(game.board, game.variant, game.playerColor, game.mode) {
                    if (game.variant == ChessVariant.FOG_OF_WAR && game.gameOverTitle == null) {
                        val viewer = if (game.mode == ActiveGameMode.PASS_AND_PLAY) game.board.sideToMove else game.playerColor
                        FogOfWarHelper.visibleSquares(game.board, viewer)
                    } else null
                }
                val burstScale = remember { Animatable(0f) }
                LaunchedEffect(game.burstSeq) {
                    if (game.burstSeq > 0) {
                        burstScale.snapTo(0.2f)
                        burstScale.animateTo(1.35f, spring(dampingRatio = Spring.DampingRatioMediumBouncy))
                        delay(700L)
                        burstScale.animateTo(0f)
                    }
                }

                Box(modifier = Modifier.fillMaxWidth()) {
                    ChessBoardView(
                        board = game.board,
                        theme = boardTheme,
                        pieceCustomization = pieceCustomization,
                        checkmateEffect = checkmateEffect,
                        captureEffect = captureEffect,
                        atmosphere = atmosphere,
                        boardTexture = boardTexture,
                        visualSettings = visualSettings,
                        premove = game.premove,
                        selectedSquare = game.selectedSquare,
                        legalMoves = game.legalMoves,
                        lastMove = game.lastMove,
                        hintMoveArrow = game.hintMove,
                        userArrows = game.userArrows,
                        flipped = game.flipped,
                        interactive = game.gameOverTitle == null,
                        onSquareTap = onSquareTap,
                        onDragMove = onDragMove,
                        onDrawArrow = onDrawArrow,
                        arrowDrawMode = arrowDrawMode,
                        moveTrailsEnabled = moveTrailsEnabled,
                        pieceGlowAuras = pieceGlowAuras,
                        fogVisibleSquares = fogMask,
                        customLightSquare = if (customHexEnabled) BoardHexUtils.parseHexColor(customLightHex, boardTheme.lightSquare) else null,
                        customDarkSquare = if (customHexEnabled) BoardHexUtils.parseHexColor(customDarkHex, boardTheme.darkSquare) else null,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (burstScale.value > 0.05f && game.burstEmoji != null) {
                        Text(
                            text = game.burstEmoji,
                            style = MaterialTheme.typography.displayLarge,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .scale(burstScale.value)
                        )
                    }
                }
                if (game.premove != null) {
                    GlassBadge(
                        text = "PREMOVE: ${game.premove.first.toAlgebraic()}→${game.premove.second.toAlgebraic()} (TAP BOARD TO CANCEL)",
                        color = Color(0xFFA78BFA)
                    )
                }

                // Bottom Player Bar
                PlayerClockHeader(
                    name = bottomName,
                    rating = bottomRating,
                    clockMs = bottomClock,
                    active = bottomActive,
                    thinking = false,
                    materialAdvantage = if (bottomColor == PieceColor.WHITE) materialDiff else -materialDiff,
                    capturedPieces = if (bottomColor == PieceColor.WHITE) game.capturedByWhite else game.capturedByBlack,
                    capturedPieceColor = bottomColor.opposite(),
                    pieceCustomization = pieceCustomization,
                    showClock = game.timeControl.initialMs < 86_000_000L
                )

                // Quick Reaction Chips
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val reactions = listOf("GG!", "Nice move!", "Oops!", "Well played!")
                    itemsIndexed(reactions) { _, msg ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF141417))
                                .border(1.dp, Color(0xFF27272A), RoundedCornerShape(10.dp))
                                .clickable { onQuickReaction(msg) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(msg, style = MaterialTheme.typography.labelSmall, color = Color(0xFFE4E4E7))
                        }
                    }
                }

                // SAN Move Ticker Strip
                if (game.history.isNotEmpty()) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, glass.borderBottom, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(game.history) { idx, rec ->
                            val prefix = if (idx % 2 == 0) "${idx / 2 + 1}. " else ""
                            Text(
                                text = "$prefix${rec.san}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                color = if (idx == game.history.lastIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                // Bottom Action Toolbar
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = 6.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (game.mode != ActiveGameMode.ONLINE) {
                            ToolbarAction(Icons.AutoMirrored.Outlined.Undo, "Undo", onUndo, "game_undo_button")
                            ToolbarAction(Icons.Outlined.Lightbulb, "Hint", onHint, "game_hint_button")
                            ToolbarAction(Icons.Outlined.Analytics, "Eval", onToggleEval, "game_eval_button")
                        } else {
                            ToolbarAction(Icons.Outlined.Handshake, "Draw", onDrawOffer, "game_draw_button")
                            ToolbarAction(Icons.Outlined.ContentCopy, "Copy", {
                                val pgn = game.buildPgn(playerName)
                                PgnExporter.copyToClipboard(context, "Monarch PGN", pgn)
                                onNotify("PGN copied to clipboard.")
                            }, "game_copy_pgn_button")
                        }
                        ToolbarAction(
                            icon = Icons.Outlined.Draw,
                            label = if (arrowDrawMode) "Arrow ON" else "Arrow",
                            onClick = { arrowDrawMode = !arrowDrawMode },
                            tag = "game_arrow_toggle",
                            tint = if (arrowDrawMode) Color(0xFFFBBF24) else MaterialTheme.colorScheme.onSurface
                        )
                        ToolbarAction(Icons.Outlined.Share, "PGN", {
                            val pgn = game.buildPgn(playerName)
                            PgnExporter.sharePgn(context, "Monarch Chess PGN", pgn)
                        }, "game_share_pgn_button")
                        ToolbarAction(Icons.Outlined.Flag, "Resign", { showResignDialog = true }, "game_resign_button", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    // Minimalist Custom-Piece Promotion Picker
    if (game.pendingPromotion != null) {
        val promotingColor = game.board.sideToMove
        val promoScale = remember { Animatable(0.88f) }
        LaunchedEffect(game.pendingPromotion) {
            promoScale.snapTo(0.88f)
            promoScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.70f, stiffness = Spring.StiffnessMedium)
            )
        }
        Dialog(onDismissRequest = onDismissPromotion) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .scale(promoScale.value)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    GlassBadge(text = "PROMOTION", color = MaterialTheme.colorScheme.secondary)
                    Text(
                        text = "Select Piece",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        PieceType.QUEEN to "Queen",
                        PieceType.ROOK to "Rook",
                        PieceType.BISHOP to "Bishop",
                        PieceType.KNIGHT to "Knight"
                    ).forEach { (type, label) ->
                        val isPrimary = type == PieceType.QUEEN
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isPrimary) MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (isPrimary) 1.5.dp else 1.dp,
                                    color = if (isPrimary) MaterialTheme.colorScheme.primary else glass.borderBottom,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { onSelectPromotion(type) }
                                .padding(vertical = 12.dp)
                                .testTag("promote_${label.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Canvas(modifier = Modifier.size(48.dp)) {
                                drawChessPiece(
                                    piece = Piece(type, promotingColor),
                                    s = size.minDimension,
                                    customization = pieceCustomization
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isPrimary) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                TextButton(
                    onClick = onDismissPromotion,
                    modifier = Modifier.height(48.dp)
                ) {
                    Text("Cancel", color = glass.subtleText)
                }
            }
        }
    }

    // Resign confirmation
    if (showResignDialog) {
        AlertDialog(
            onDismissRequest = { showResignDialog = false },
            title = { Text("Resign Match?") },
            text = { Text("Are you sure you want to resign this game?") },
            confirmButton = {
                Button(onClick = {
                    showResignDialog = false
                    onResign()
                }) { Text("Resign") }
            },
            dismissButton = {
                TextButton(onClick = { showResignDialog = false }) { Text("Cancel") }
            }
        )
    }

    // In-game Piece & Board Customizer Bottom Sheet
    if (showStyleSheet) {
        ModalBottomSheet(
            onDismissRequest = { showStyleSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Customize Board & Pieces", style = MaterialTheme.typography.titleLarge)
                PieceCustomizerContent(
                    boardTheme = boardTheme,
                    customization = pieceCustomization,
                    onSelectPreset = onSelectPiecePreset,
                    onSelectStyle = onSelectPieceStyle,
                    onSelectLightTint = onSelectLightTint,
                    onSelectDarkTint = onSelectDarkTint,
                    showBoardThemes = true,
                    onSelectBoardTheme = onSetBoardTheme
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "CHECKMATE EFFECT",
                    style = MaterialTheme.typography.labelSmall,
                    color = glass.subtleText
                )
                CheckmateEffectCustomizerContent(
                    boardTheme = boardTheme,
                    pieceCustomization = pieceCustomization,
                    selectedEffect = checkmateEffect,
                    captureEffect = captureEffect,
                    soundPack = soundPack,
                    atmosphere = atmosphere,
                    boardTexture = boardTexture,
                    visualSettings = visualSettings,
                    unlockStats = unlockStats,
                    onSelectEffect = onSelectCheckmateEffect,
                    onSelectCaptureEffect = onSelectCaptureEffect,
                    onSelectSoundPack = onSelectSoundPack,
                    onSelectAtmosphere = onSelectAtmosphere,
                    onSelectBoardTexture = onSelectBoardTexture,
                    onUpdateVisualSettings = onUpdateVisualSettings,
                    showExtendedControls = true,
                    onPreviewSound = onPreviewCheckmateSound
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }

    // Minimalist Game Over / Checkmate Result Card (delayed on checkmate so selected effect plays unobstructed)
    if (game.gameOverTitle != null) {
        val status = remember(game.board) { game.board.evaluateStatus() }
        val isCheckmateEnd = status == GameStatus.CHECKMATE_WHITE_WINS ||
            status == GameStatus.CHECKMATE_BLACK_WINS ||
            game.gameOverReason?.contains("Checkmate", ignoreCase = true) == true
        var showResultDialog by remember(game.gameOverTitle, isCheckmateEnd) {
            mutableStateOf(!isCheckmateEnd)
        }
        LaunchedEffect(game.gameOverTitle, isCheckmateEnd, checkmateEffect) {
            if (isCheckmateEnd) {
                delay(checkmateEffect.dialogDelayMs)
                showResultDialog = true
            } else {
                showResultDialog = true
            }
        }
        val accentColor = when {
            game.gameOverTitle.contains("Victory", ignoreCase = true) ||
                game.gameOverTitle.contains("Wins", ignoreCase = true) -> MaterialTheme.colorScheme.primary
            game.gameOverTitle.contains("Defeat", ignoreCase = true) -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.secondary
        }
        val winnerColor = when (status) {
            GameStatus.CHECKMATE_WHITE_WINS -> PieceColor.WHITE
            GameStatus.CHECKMATE_BLACK_WINS -> PieceColor.BLACK
            else -> game.playerColor
        }
        if (showResultDialog) {
            Dialog(onDismissRequest = onBack) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
            ) {
                // Crisp top accent bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .background(accentColor)
                )
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isCheckmateEnd) {
                        GlassBadge(text = "CHECKMATE", color = accentColor)
                        Canvas(modifier = Modifier.size(56.dp)) {
                            drawChessPiece(
                                piece = Piece(PieceType.KING, winnerColor),
                                s = size.minDimension,
                                customization = pieceCustomization
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = game.gameOverTitle,
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = game.gameOverReason ?: "Completed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                    }

                    if (game.mode != ActiveGameMode.PASS_AND_PLAY) {
                        val deltaStr = if (game.lastRatingDelta >= 0) "+${game.lastRatingDelta}" else "${game.lastRatingDelta}"
                        GlassBadge(
                            text = "RATING $deltaStr",
                            color = if (game.lastRatingDelta >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = {
                                val pgn = game.buildPgn(playerName)
                                PgnExporter.copyToClipboard(context, "Monarch PGN", pgn)
                                onNotify("PGN copied to clipboard.")
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Copy PGN")
                        }
                        OutlinedButton(
                            onClick = {
                                val pgn = game.buildPgn(playerName)
                                PgnExporter.sharePgn(context, "Monarch Game PGN", pgn)
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Export")
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                VictoryCardSharer.shareVictoryCard(
                                    context = context,
                                    board = game.board,
                                    boardTheme = boardTheme,
                                    finisher = checkmateEffect,
                                    title = game.gameOverTitle,
                                    subtitle = game.gameOverReason ?: "Completed",
                                    moveCount = (game.history.size + 1) / 2
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Share Card", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = {
                                AnimatedGifExporter.shareCheckmateGif(
                                    context = context,
                                    title = game.gameOverTitle,
                                    subtitle = game.gameOverReason ?: "Completed",
                                    effect = checkmateEffect,
                                    moveCount = game.history.size
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("share_replay_gif_btn")
                        ) {
                            Text("Replay GIF", maxLines = 1)
                        }
                    }

                    Button(
                        onClick = onAnalyze,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text("Review & Accuracy")
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        if (game.mode != ActiveGameMode.ONLINE) {
                            TextButton(onClick = onRematch, modifier = Modifier.height(48.dp)) {
                                Text("Rematch")
                            }
                        }
                        TextButton(onClick = onBack, modifier = Modifier.height(48.dp)) {
                            Text("Done", color = glass.subtleText)
                        }
                    }
                }
            }
        }
        }
    }
}

@Composable
private fun PlayerClockHeader(
    name: String,
    rating: Int,
    clockMs: Long,
    active: Boolean,
    thinking: Boolean,
    materialAdvantage: Int,
    capturedPieces: List<PieceType> = emptyList(),
    capturedPieceColor: PieceColor = PieceColor.BLACK,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    showClock: Boolean
) {
    val glass = LocalGlassTokens.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f) else glass.panelBottom)
            .border(
                width = 1.dp,
                color = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.5f) else glass.borderBottom,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = name.take(1).uppercase(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = name, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    if (materialAdvantage > 0) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "+$materialAdvantage",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                if (capturedPieces.isNotEmpty()) {
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp), verticalAlignment = Alignment.CenterVertically) {
                        capturedPieces.sortedByDescending { it.value }.take(12).forEach { pt ->
                            Canvas(modifier = Modifier.size(14.dp)) {
                                drawChessPiece(Piece(pt, capturedPieceColor), size.minDimension, pieceCustomization)
                            }
                        }
                    }
                } else {
                    Text(
                        text = if (thinking) "Calculating move…" else "$rating Elo",
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                        color = if (thinking) MaterialTheme.colorScheme.primary else glass.subtleText
                    )
                }
            }
        }

        if (showClock) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (active) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = formatClock(clockMs),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold
                    ),
                    color = if (active) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ToolbarAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit,
    tag: String,
    tint: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag(tag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = tint)
    }
}

private fun formatClock(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val mins = totalSeconds / 60L
    val secs = totalSeconds % 60L
    return String.format(Locale.US, "%d:%02d", mins, secs)
}
