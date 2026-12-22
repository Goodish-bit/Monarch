package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Extension
import androidx.compose.material.icons.outlined.GroupAdd
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Tune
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.heightIn
import com.example.chess.AiDifficulty
import com.example.chess.ChessBot
import com.example.chess.ChessVariant
import com.example.chess.FamousBots
import com.example.chess.OddsMode
import com.example.chess.PieceColor
import com.example.chess.PieceCustomization
import com.example.chess.TimeControl
import com.example.data.OnlineMatch
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.ui.components.CustomFenStartDialog
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassPillButton
import com.example.ui.components.MinimalBotCard
import com.example.ui.components.MinimalMatchLobbyRow
import com.example.ui.components.PassAndPlaySetupDialog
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
    onPlayPassAndPlay: (TimeControl, PieceColor, ChessVariant, OddsMode, String, String) -> Unit,
    onStartCustomFen: (String, Boolean, AiDifficulty, PieceColor, TimeControl) -> Unit = { _, _, _, _, _ -> },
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
    var showAdvancedSetup by remember { mutableStateOf(false) }
    var roomCodeInput by remember { mutableStateOf("") }
    var showPassAndPlayDialog by remember { mutableStateOf(false) }
    var showCustomFenDialog by remember { mutableStateOf(false) }

    val dailyQuotes = remember {
        listOf(
            "\"Tactics flow from a superior position.\" — Bobby Fischer",
            "\"Every chess master was once a beginner.\" — Irving Chernev",
            "\"When you see a good move, look for a better one.\" — Emanuel Lasker",
            "\"Pawns are the soul of chess.\" — François-André Danican Philidor"
        )
    }
    val quoteOfDay = remember { dailyQuotes[(System.currentTimeMillis() / 86_400_000L).toInt().mod(dailyQuotes.size)] }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Minimal Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Monarch Chess",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = profile?.displayName ?: "Player",
                        style = MaterialTheme.typography.bodySmall,
                        color = glass.subtleText
                    )
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .border(1.dp, glass.borderBottom, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${profile?.rating ?: 1200} ELO",
                        style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        // Primary Match Setup Card (Minimalist, Clean)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("New Match", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                            Text(
                                text = "${selectedTime.label} · ${selectedDifficulty.title} (${selectedDifficulty.rating}) · ${selectedVariant.displayName}",
                                style = MaterialTheme.typography.bodySmall,
                                color = glass.subtleText
                            )
                        }
                        TextButton(
                            onClick = { showAdvancedSetup = !showAdvancedSetup },
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = "Match options", modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = if (showAdvancedSetup) "Hide" else "Options",
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Button(
                        onClick = { onPlayAi(selectedDifficulty, null, selectedColor, selectedTime, selectedVariant, selectedOdds) },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("quick_play_ai_button")
                    ) {
                        Icon(Icons.Outlined.PlayArrow, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Play Computer", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold))
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(
                            onClick = { showPassAndPlayDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("pass_and_play_button")
                        ) {
                            Icon(Icons.Outlined.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Pass & Play", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = onOpenDailyPuzzle,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("daily_puzzle_shortcut")
                        ) {
                            Icon(Icons.Outlined.Extension, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Daily (${profile?.streak ?: 0})", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }

                    AnimatedVisibility(visible = showAdvancedSetup) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Text("Difficulty", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(AiDifficulty.entries) { diff ->
                                    GlassPillButton(text = "${diff.title} · ${diff.rating}", selected = selectedDifficulty == diff, onClick = { selectedDifficulty = diff })
                                }
                            }
                            Text("Time Control", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(TimeControl.entries) { tc ->
                                    GlassPillButton(text = tc.label, selected = selectedTime == tc, onClick = { selectedTime = tc })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GlassPillButton(text = "White", selected = selectedColor == PieceColor.WHITE, onClick = { selectedColor = PieceColor.WHITE }, modifier = Modifier.weight(1f))
                                GlassPillButton(text = "Black", selected = selectedColor == PieceColor.BLACK, onClick = { selectedColor = PieceColor.BLACK }, modifier = Modifier.weight(1f))
                            }
                            Text("Variant & Odds", style = MaterialTheme.typography.labelSmall, color = glass.subtleText)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(ChessVariant.entries) { v ->
                                    GlassPillButton(text = v.displayName, selected = selectedVariant == v, onClick = { selectedVariant = v })
                                }
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(OddsMode.entries) { o ->
                                    GlassPillButton(text = o.displayName, selected = selectedOdds == o, onClick = { selectedOdds = o })
                                }
                            }
                            Button(
                                onClick = { onPlayAi(selectedDifficulty, null, selectedColor, selectedTime, selectedVariant, selectedOdds) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("start_custom_ai_button")
                            ) {
                                Text("Start Custom Match")
                            }
                            OutlinedButton(
                                onClick = { showCustomFenDialog = true },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Start From Custom FEN")
                            }
                        }
                    }
                }
            }
        }

        // Clean Compact 2-Column Tool Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MinimalToolTile(Icons.Outlined.EmojiEvents, "Tournaments", "Solo & Friends Cup", onOpenTournaments, "open_tournaments_card", Modifier.weight(1f))
                    MinimalToolTile(Icons.Outlined.AutoAwesome, "Training Suite", "7 tactical & memory drills", onOpenTraining, "open_training_card", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MinimalToolTile(Icons.Outlined.School, "Openings", "Lines & traps", onOpenOpenings, "open_openings_card", Modifier.weight(1f))
                    MinimalToolTile(Icons.Outlined.School, "Academy", "Lessons & bosses", onOpenAcademy, "open_academy_card", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MinimalToolTile(Icons.Outlined.CameraAlt, "Camera Scan", "Scan physical board", onOpenCameraScanner, "open_camera_scanner_card", Modifier.weight(1f))
                    MinimalToolTile(Icons.Outlined.Bolt, "Checkmate FX", "16 finishers", onOpenSandbox, "open_sandbox_card", Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MinimalToolTile(Icons.Outlined.Timer, "OTB Clock", "Physical timer", onOpenClock, "open_clock_card", Modifier.weight(1f))
                    MinimalToolTile(Icons.Outlined.Public, "Spectate", "Watch room live", onOpenSpectator, "open_spectator_card", Modifier.weight(1f))
                }
            }
        }

        // Minimalist Bots Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Opponents", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onBackground)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(FamousBots.ALL, key = { it.id }) { bot ->
                        MinimalBotCard(
                            bot = bot,
                            onClick = { onPlayAi(bot.difficulty, bot, selectedColor, selectedTime, selectedVariant, selectedOdds) }
                        )
                    }
                }
            }
        }

        // Online Multiplayer Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Online Play", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onCreateOnline(selectedTime, true) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("create_public_match_button")
                        ) {
                            Icon(Icons.Outlined.Public, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Public", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                        OutlinedButton(
                            onClick = { onCreateOnline(selectedTime, false) },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("create_private_match_button")
                        ) {
                            Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Friend Code", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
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
                            placeholder = { Text("Enter room code") },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = glass.borderTop
                            ),
                            modifier = Modifier.weight(1f).testTag("room_code_input")
                        )
                        Button(
                            onClick = {
                                if (roomCodeInput.isNotBlank()) {
                                    onJoinOnline(roomCodeInput)
                                    roomCodeInput = ""
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(52.dp).testTag("join_room_button")
                        ) {
                            Icon(Icons.Outlined.GroupAdd, contentDescription = "Join room", modifier = Modifier.size(20.dp))
                        }
                    }

                    val myMatches = (myMatchesState as? UiState.Success)?.data.orEmpty().filter { it.status != "FINISHED" }
                    if (myMatches.isNotEmpty()) {
                        myMatches.take(4).forEach { match ->
                            MinimalMatchLobbyRow(match, true, currentUserId) { onOpenOnlineMatch(match.roomCode) }
                        }
                    }
                    val openRooms = (openLobbyState as? UiState.Success)?.data.orEmpty()
                    if (openRooms.isNotEmpty()) {
                        openRooms.take(4).forEach { room ->
                            MinimalMatchLobbyRow(room, false, currentUserId) { onJoinOnline(room.roomCode) }
                        }
                    } else if (myMatches.isEmpty()) {
                        Text(
                            text = "Create a Friend Code or join an open challenge above.",
                            style = MaterialTheme.typography.bodySmall,
                            color = glass.subtleText
                        )
                    }
                }
            }
        }

        // Subtle Footer Quote
        item {
            Text(
                text = quoteOfDay,
                style = MaterialTheme.typography.bodySmall,
                color = glass.subtleText,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }
    }

    if (showPassAndPlayDialog) {
        PassAndPlaySetupDialog(
            initialTime = selectedTime,
            initialColor = selectedColor,
            pieceCustomization = pieceCustomization,
            onDismiss = { showPassAndPlayDialog = false },
            onStart = { tc, color, p1, p2 ->
                showPassAndPlayDialog = false
                onPlayPassAndPlay(tc, color, selectedVariant, selectedOdds, p1, p2)
            }
        )
    }

    if (showCustomFenDialog) {
        CustomFenStartDialog(
            initialDifficulty = selectedDifficulty,
            initialColor = selectedColor,
            initialTime = selectedTime,
            onDismiss = { showCustomFenDialog = false },
            onStart = { fen, vsAi, diff, color, tc ->
                showCustomFenDialog = false
                onStartCustomFen(fen, vsAi, diff, color, tc)
            }
        )
    }
}

@Composable
private fun MinimalToolTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val glass = LocalGlassTokens.current
    GlassCard(
        onClick = onClick,
        contentPadding = 12.dp,
        modifier = modifier.testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = glass.subtleText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}
