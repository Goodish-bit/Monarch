package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.chess.AiDifficulty
import com.example.chess.ChessBot
import com.example.chess.ChessVariant
import com.example.chess.FamousBots
import com.example.chess.OddsMode
import com.example.chess.Piece
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.PieceType
import com.example.chess.TimeControl
import com.example.data.OnlineMatch
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillButton
import com.example.ui.components.drawChessPiece
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens

@Composable
fun PlayHubScreen(
    profile: UserProfile?,
    currentUserId: String,
    myMatchesState: UiState<List<OnlineMatch>>,
    openLobbyState: UiState<List<OnlineMatch>>,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    onPlayAi: (AiDifficulty, ChessBot?, PieceColor, TimeControl, ChessVariant, OddsMode) -> Unit,
    onPlayPassAndPlay: (TimeControl, PieceColor, ChessVariant, OddsMode) -> Unit,
    onCreateOnline: (TimeControl, Boolean) -> Unit,
    onJoinOnline: (String) -> Unit,
    onOpenOnlineMatch: (String) -> Unit,
    onOpenDailyPuzzle: () -> Unit,
    onOpenCameraScanner: () -> Unit = {},
    onOpenOpenings: () -> Unit = {},
    onOpenAcademy: () -> Unit = {},
    onOpenSandbox: () -> Unit = {},
    onOpenClock: () -> Unit = {},
    onOpenTraining: () -> Unit = {},
    onOpenTournaments: () -> Unit = {},
    onOpenSpectator: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassTokens.current
    var selectedDifficulty by remember { mutableStateOf(AiDifficulty.INTERMEDIATE) }
    var selectedColor by remember { mutableStateOf(PieceColor.WHITE) }
    var selectedTime by remember { mutableStateOf(TimeControl.BLITZ_5_0) }
    var selectedVariant by remember { mutableStateOf(ChessVariant.STANDARD) }
    var selectedOdds by remember { mutableStateOf(OddsMode.STANDARD) }
    var roomCodeInput by remember { mutableStateOf("") }
    var showPassAndPlayDialog by remember { mutableStateOf(false) }
    var passAndPlayColor by remember { mutableStateOf(PieceColor.WHITE) }
    var passAndPlayTime by remember { mutableStateOf(TimeControl.BLITZ_5_0) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Header brand bar + Rating pill
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "MONARCH",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Welcome back, ${profile?.displayName ?: "Player"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText
                    )
                }
                GlassCard(
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = 0.dp,
                    modifier = Modifier
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Bolt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${profile?.rating ?: 1200}",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = JetBrainsMonoFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        // Hero Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.dp, glass.borderTop, RoundedCornerShape(18.dp))
                    .clickable {
                        onPlayAi(selectedDifficulty, null, selectedColor, selectedTime, selectedVariant, selectedOdds)
                    }
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_chess_1797831827497),
                    contentDescription = "Quick match hero chessboard",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xEE000000), Color(0x88000000), Color.Transparent)
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.72f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GlassBadge(text = "QUICK MATCH", color = MaterialTheme.colorScheme.primary)
                    Text(
                        text = "Challenge the Board",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${selectedDifficulty.title} (${selectedDifficulty.rating}) · ${selectedTime.label}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    Button(
                        onClick = { onPlayAi(selectedDifficulty, null, selectedColor, selectedTime, selectedVariant, selectedOdds) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quick_play_ai_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Now", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Daily Challenge & Pass-and-Play shortcuts
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassCard(
                    onClick = onOpenDailyPuzzle,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("daily_puzzle_shortcut")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        GlassBadge(text = "STREAK ${profile?.streak ?: 0}", color = MaterialTheme.colorScheme.secondary)
                        Text("Daily Challenge", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Solve today's tactic", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                    }
                }
                GlassCard(
                    onClick = {
                        passAndPlayTime = selectedTime
                        showPassAndPlayDialog = true
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("pass_and_play_button")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(22.dp))
                        Text("Pass & Play", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                        Text("Two players, 1 device", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                    }
                }
            }
        }

        // Real-Life Chessboard Camera Scanner shortcut
        item {
            GlassCard(
                onClick = onOpenCameraScanner,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_camera_scanner_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.CameraAlt,
                                contentDescription = "Scan real-life chessboard",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Scan Real Board",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Camera finds your best move",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                    GlassBadge(text = "CAMERA", color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Opening Trainer shortcut card
        item {
            GlassCard(
                onClick = onOpenOpenings,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("open_openings_card")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.14f))
                                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = "Opening Trainer",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Opening Trainer",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Drill London, Sicilian, Caro-Kann & more",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                    GlassBadge(text = "7 LINES", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }

        // Monarch 2.0 Trio: Academy Hub, Checkmate Sandbox & OTB Clock
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    onClick = onOpenAcademy,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_academy_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.School, contentDescription = null, tint = Color(0xFFFBBF24), modifier = Modifier.size(22.dp))
                        Text("Academy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Bosses & drills", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
                GlassCard(
                    onClick = onOpenSandbox,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_sandbox_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Bolt, contentDescription = null, tint = Color(0xFFF43F5E), modifier = Modifier.size(22.dp))
                        Text("Sandbox", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("16 finishers", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
                GlassCard(
                    onClick = onOpenClock,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_clock_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Timer, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(22.dp))
                        Text("Clock", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Board timer", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
            }
        }

        // Monarch 3.0 Trio: Training Suite, Knockout Cups & Live Spectator
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassCard(
                    onClick = onOpenTraining,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_training_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(22.dp))
                        Text("Training", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Survival & drills", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
                GlassCard(
                    onClick = onOpenTournaments,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_tournaments_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Groups, contentDescription = null, tint = Color(0xFFA78BFA), modifier = Modifier.size(22.dp))
                        Text("Cups", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("4/8-player", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
                GlassCard(
                    onClick = onOpenSpectator,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("open_spectator_card"),
                    contentPadding = 12.dp
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Outlined.Public, contentDescription = null, tint = Color(0xFFFB923C), modifier = Modifier.size(22.dp))
                        Text("Spectate", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Watch live", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                    }
                }
            }
        }

        // Famous Chess Bots Carousel
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Famous Chess Bots",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    GlassBadge(text = "${FamousBots.ALL.size} BOTS", color = MaterialTheme.colorScheme.tertiary)
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 8.dp)
                ) {
                    items(FamousBots.ALL, key = { it.id }) { bot ->
                        BotCard(
                            bot = bot,
                            onClick = { onPlayAi(bot.difficulty, bot, selectedColor, selectedTime, selectedVariant, selectedOdds) }
                        )
                    }
                }
            }
        }

        // Custom Offline AI Setup Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.SmartToy, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Offline AI Studio", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    }

                    Text("Difficulty (Beginner → Grandmaster)", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(AiDifficulty.entries) { diff ->
                            GlassPillButton(
                                text = "${diff.title} · ${diff.rating}",
                                selected = selectedDifficulty == diff,
                                onClick = { selectedDifficulty = diff }
                            )
                        }
                    }

                    Text("Time Control", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TimeControl.entries) { tc ->
                            GlassPillButton(
                                text = tc.label,
                                selected = selectedTime == tc,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = { selectedTime = tc }
                            )
                        }
                    }

                    Text("Play As", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        GlassPillButton(
                            text = "White",
                            selected = selectedColor == PieceColor.WHITE,
                            onClick = { selectedColor = PieceColor.WHITE },
                            modifier = Modifier.weight(1f)
                        )
                        GlassPillButton(
                            text = "Black",
                            selected = selectedColor == PieceColor.BLACK,
                            onClick = { selectedColor = PieceColor.BLACK },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("Variant", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ChessVariant.entries) { v ->
                            GlassPillButton(
                                text = v.displayName,
                                selected = selectedVariant == v,
                                accentColor = Color(0xFF38BDF8),
                                onClick = { selectedVariant = v }
                            )
                        }
                    }

                    Text("Handicap / Odds", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(OddsMode.entries) { o ->
                            GlassPillButton(
                                text = o.displayName,
                                selected = selectedOdds == o,
                                accentColor = Color(0xFFFB923C),
                                onClick = { selectedOdds = o }
                            )
                        }
                    }

                    Button(
                        onClick = { onPlayAi(selectedDifficulty, null, selectedColor, selectedTime, selectedVariant, selectedOdds) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("start_custom_ai_button")
                    ) {
                        Text("Start ${selectedVariant.displayName} vs ${selectedDifficulty.title}")
                    }
                }
            }
        }

        // Online Multiplayer Lobby Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Groups, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Online Multiplayer", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                        }
                        GlassBadge(text = "LIVE SYNC", color = MaterialTheme.colorScheme.primary)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = { onCreateOnline(selectedTime, true) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_public_match_button")
                        ) {
                            Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Public", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { onCreateOnline(selectedTime, false) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("create_private_match_button")
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Private", maxLines = 1)
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = roomCodeInput,
                            onValueChange = { roomCodeInput = it.uppercase().take(8) },
                            placeholder = { Text("Room code (e.g. K7M9P2)") },
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = glass.borderTop
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("room_code_input")
                        )
                        Button(
                            onClick = {
                                if (roomCodeInput.isNotBlank()) {
                                    onJoinOnline(roomCodeInput)
                                    roomCodeInput = ""
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("join_room_button")
                        ) {
                            Icon(Icons.Outlined.GroupAdd, contentDescription = "Join room", modifier = Modifier.size(20.dp))
                        }
                    }

                    // Active / Recent Online Matches
                    val myMatches = (myMatchesState as? UiState.Success)?.data.orEmpty()
                        .filter { it.status != "FINISHED" }
                    if (myMatches.isNotEmpty()) {
                        Text("Your Active Matches", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                        myMatches.take(5).forEach { match ->
                            MatchLobbyRow(
                                match = match,
                                isMine = true,
                                currentUserId = currentUserId,
                                onClick = { onOpenOnlineMatch(match.roomCode) }
                            )
                        }
                    }

                    // Open Public Lobby Rooms
                    val openRooms = (openLobbyState as? UiState.Success)?.data.orEmpty()
                    Text("Open Lobby Challenges", style = MaterialTheme.typography.labelMedium, color = glass.subtleText)
                    if (openRooms.isEmpty()) {
                        Text(
                            text = "No open rooms right now. Create a Public room or share a Private code with a friend!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = glass.subtleText
                        )
                    } else {
                        openRooms.take(6).forEach { room ->
                            MatchLobbyRow(
                                match = room,
                                isMine = false,
                                currentUserId = currentUserId,
                                onClick = { onJoinOnline(room.roomCode) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showPassAndPlayDialog) {
        Dialog(onDismissRequest = { showPassAndPlayDialog = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(1.dp, glass.borderTop, RoundedCornerShape(16.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GlassBadge(text = "PASS & PLAY", color = MaterialTheme.colorScheme.tertiary)
                    Text(
                        text = "Choose Your Side",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Player 1 plays first on the bottom of the board.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = glass.subtleText
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    listOf(
                        PieceColor.WHITE to "White",
                        PieceColor.BLACK to "Black"
                    ).forEach { (color, label) ->
                        val selected = passAndPlayColor == color
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .border(
                                    width = if (selected) 1.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else glass.borderBottom,
                                    shape = RoundedCornerShape(12.dp)
                                )
                                .clickable { passAndPlayColor = color }
                                .padding(vertical = 14.dp)
                                .testTag("pass_play_color_${label.lowercase()}"),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Canvas(modifier = Modifier.size(48.dp)) {
                                drawChessPiece(
                                    piece = Piece(PieceType.KING, color),
                                    s = size.minDimension,
                                    customization = pieceCustomization
                                )
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Time Control",
                        style = MaterialTheme.typography.labelMedium,
                        color = glass.subtleText
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(TimeControl.entries) { tc ->
                            GlassPillButton(
                                text = tc.label,
                                selected = passAndPlayTime == tc,
                                accentColor = MaterialTheme.colorScheme.secondary,
                                onClick = { passAndPlayTime = tc }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = { showPassAndPlayDialog = false },
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            showPassAndPlayDialog = false
                            onPlayPassAndPlay(passAndPlayTime, passAndPlayColor, selectedVariant, selectedOdds)
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("start_pass_and_play_button")
                    ) {
                        Text("Start Match")
                    }
                }
            }
        }
    }
}

@Composable
private fun BotCard(bot: ChessBot, onClick: () -> Unit) {
    val glass = LocalGlassTokens.current
    GlassCard(
        onClick = onClick,
        modifier = Modifier
            .width(158.dp)
            .testTag("bot_card_${bot.id}")
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(bot.accentColor.copy(alpha = 0.22f))
                        .border(1.5.dp, bot.accentColor.copy(alpha = 0.65f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    when {
                        bot.usesGrandmasterPortrait -> Image(
                            painter = painterResource(id = R.drawable.img_bot_grandmaster_1797831827775),
                            contentDescription = "${bot.name} portrait",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        bot.usesTacticianPortrait -> Image(
                            painter = painterResource(id = R.drawable.img_bot_tactician_1797831828007),
                            contentDescription = "${bot.name} portrait",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                        else -> Text(
                            text = bot.initials,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = bot.accentColor
                        )
                    }
                }
                GlassBadge(text = bot.title, color = bot.accentColor)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = bot.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${bot.rating} Elo · ${bot.style.label}",
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                    color = bot.accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = bot.tagline,
                style = MaterialTheme.typography.bodyMedium,
                color = glass.subtleText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MatchLobbyRow(
    match: OnlineMatch,
    isMine: Boolean,
    currentUserId: String,
    onClick: () -> Unit
) {
    val glass = LocalGlassTokens.current
    val opponent = if (isMine) {
        if (match.whiteUserId == currentUserId) match.blackName else match.whiteName
    } else match.whiteName
    val badgeText = when {
        match.status == "WAITING" || match.status == "PRIVATE_WAITING" -> if (isMine) "WAIT · ${match.roomCode}" else "JOIN"
        else -> {
            val myColor = if (match.whiteUserId == currentUserId) "WHITE" else "BLACK"
            if (match.turn == myColor) "YOUR TURN" else "OPPONENT"
        }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .border(1.dp, glass.borderBottom, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = "vs $opponent",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${match.timeControl} · Code ${match.roomCode}",
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                color = glass.subtleText
            )
        }
        GlassBadge(
            text = badgeText,
            color = if (badgeText == "YOUR TURN" || badgeText == "JOIN") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
    }
}
