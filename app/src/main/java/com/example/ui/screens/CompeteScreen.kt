package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.PieceCustomization
import com.example.chess.PiecePreset
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.ProfileFrame
import com.example.chess.SoundPack
import com.example.data.LeaderboardEntry
import com.example.data.SavedGame
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.chess.CheckmateEffect
import com.example.chess.GmTriviaLibrary
import com.example.chess.OpeningStat
import com.example.chess.RivalryRecord
import com.example.chess.SkillRadarMetrics
import com.example.ui.components.AvatarWithFrame
import com.example.ui.components.BotRivalryCard
import com.example.ui.components.CheckmateEffectCustomizerCard
import com.example.ui.components.DailyTriviaCard
import com.example.ui.components.GlassBadge
import com.example.ui.components.GlassCard
import com.example.ui.components.HexColorStudioCard
import com.example.ui.components.PersonalStatsCard
import com.example.ui.components.PieceCustomizerCard
import com.example.ui.components.ProfileFramePicker
import com.example.ui.components.SkillRadarCard
import com.example.ui.components.TrophyCaseCard
import com.example.ui.components.XpAndQuestsCard
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.LocalGlassTokens
import com.example.util.MoveNotificationManager
import com.example.util.PgnExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CompeteScreen(
    profile: UserProfile?,
    leaderboardState: UiState<List<LeaderboardEntry>>,
    gamesState: UiState<List<SavedGame>>,
    darkMode: Boolean,
    boardTheme: BoardTheme,
    pieceCustomization: PieceCustomization = PieceCustomization(),
    checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    captureEffect: com.example.chess.CaptureEffect = com.example.chess.CaptureEffect.SPARKS,
    promotionEffect: com.example.chess.PromotionEffect = com.example.chess.PromotionEffect.ASCENSION_HALO,
    soundPack: SoundPack = SoundPack.WOOD,
    atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    boardTexture: BoardTexture = BoardTexture.NONE,
    profileFrame: ProfileFrame = ProfileFrame.NONE,
    visualSettings: BoardVisualSettings = BoardVisualSettings(),
    gamesToday: Int = 0,
    puzzlesToday: Int = 0,
    capturesToday: Int = 0,
    eloHistory: List<Int> = listOf(1200),
    whiteWins: Int = 0,
    whiteGames: Int = 0,
    blackWins: Int = 0,
    blackGames: Int = 0,
    unlockStats: com.example.chess.UnlockStats = com.example.chess.UnlockStats(),
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    notificationsEnabled: Boolean,
    onSetDarkMode: (Boolean) -> Unit,
    onSetBoardTheme: (BoardTheme) -> Unit,
    onSelectPiecePreset: (PiecePreset) -> Unit = {},
    onSelectPieceStyle: (PieceStyle) -> Unit = {},
    onSelectLightTint: (PieceTint) -> Unit = {},
    onSelectDarkTint: (PieceTint) -> Unit = {},
    onSelectCheckmateEffect: (CheckmateEffect) -> Unit = {},
    onSelectCaptureEffect: (com.example.chess.CaptureEffect) -> Unit = {},
    onSelectPromotionEffect: (com.example.chess.PromotionEffect) -> Unit = {},
    onSelectSoundPack: (SoundPack) -> Unit = {},
    onSelectAtmosphere: (BoardAtmosphere) -> Unit = {},
    onSelectBoardTexture: (BoardTexture) -> Unit = {},
    onSelectProfileFrame: (ProfileFrame) -> Unit = {},
    onUpdateVisualSettings: ((BoardVisualSettings) -> BoardVisualSettings) -> Unit = {},
    onPreviewCheckmateSound: (CheckmateEffect) -> Unit = {},
    onPreviewPromotionSound: (com.example.chess.PromotionEffect) -> Unit = {},
    onSetSound: (Boolean) -> Unit,
    onSetHaptics: (Boolean) -> Unit,
    onSetNotifications: (Boolean) -> Unit,
    onUpdateDisplayName: (String) -> Unit,
    onAnalyzeSavedGame: (SavedGame) -> Unit,
    onSignOut: () -> Unit,
    onNotify: (String) -> Unit,
    moveTrailsEnabled: Boolean = true,
    pieceGlowAuras: Boolean = true,
    customHexEnabled: Boolean = false,
    customLightHex: String = "#E2E8F0",
    customDarkHex: String = "#1E293B",
    openingStats: List<OpeningStat> = emptyList(),
    streakFreezes: Int = 1,
    botRivalries: Map<String, RivalryRecord> = emptyMap(),
    dailyTriviaCompleted: Boolean = false,
    onCompleteDailyTrivia: () -> Unit = {},
    onToggleMoveTrails: (Boolean) -> Unit = {},
    onTogglePieceGlows: (Boolean) -> Unit = {},
    onToggleCustomHex: (Boolean) -> Unit = {},
    onUpdateCustomHex: (String, String) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val glass = LocalGlassTokens.current
    var showRenameDialog by remember { mutableStateOf(false) }
    var renameText by remember(profile?.displayName) { mutableStateOf(profile?.displayName ?: "") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onSetNotifications(granted)
        if (!granted) {
            onNotify("Enable notification permission in Settings for move alerts.")
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Compete & Profile", style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.onBackground)
                IconButton(onClick = onSignOut, modifier = Modifier.testTag("sign_out_button")) {
                    Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Sign out", tint = MaterialTheme.colorScheme.error)
                }
            }
        }

        // User Profile Card
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        AvatarWithFrame(
                            initials = (profile?.displayName ?: "P").take(2),
                            frame = profileFrame,
                            size = 60.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = profile?.displayName ?: "Player",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                IconButton(onClick = { showRenameDialog = true }) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit display name", modifier = Modifier.size(18.dp))
                                }
                            }
                            GlassBadge(text = profile?.title ?: "Apprentice", color = MaterialTheme.colorScheme.secondary)
                        }
                    }

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatChip("ELO", "${profile?.rating ?: 1200}", MaterialTheme.colorScheme.primary)
                        StatChip("PUZZLE", "${profile?.puzzleRating ?: 1100}", MaterialTheme.colorScheme.secondary)
                        StatChip("W/L/D", "${profile?.wins ?: 0}/${profile?.losses ?: 0}/${profile?.draws ?: 0}", MaterialTheme.colorScheme.tertiary)
                        StatChip("LVL", "${unlockStats.level}", Color(0xFFFBBF24))
                    }
                }
            }
        }

        // Monarch Chess XP, Daily Quests, Profile Frame, Trophy Case, Radar & Analytics
        item {
            XpAndQuestsCard(
                stats = unlockStats,
                gamesToday = gamesToday,
                puzzlesToday = puzzlesToday,
                capturesToday = capturesToday,
                streakFreezes = streakFreezes
            )
        }
        item {
            val todayKey = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()) }
            DailyTriviaCard(
                question = GmTriviaLibrary.todayQuestion(todayKey),
                completedToday = dailyTriviaCompleted,
                onCompleted = onCompleteDailyTrivia
            )
        }
        item {
            ProfileFramePicker(
                selectedFrame = profileFrame,
                playerLevel = unlockStats.level,
                onSelectFrame = onSelectProfileFrame
            )
        }
        item {
            TrophyCaseCard(
                stats = unlockStats,
                rating = (profile?.rating ?: 1200L).toInt()
            )
        }
        item {
            SkillRadarCard(
                metrics = SkillRadarMetrics.compute(unlockStats, openingStats.size)
            )
        }
        item {
            PersonalStatsCard(
                eloHistory = eloHistory,
                whiteWins = whiteWins,
                whiteGames = whiteGames,
                blackWins = blackWins,
                blackGames = blackGames,
                stats = unlockStats
            )
        }
        item {
            BotRivalryCard(rivalries = botRivalries)
        }

        // Board Theme Customizer
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Palette, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Board Themes", style = MaterialTheme.typography.titleLarge)
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(BoardTheme.entries) { theme ->
                            ThemePreviewTile(
                                theme = theme,
                                selected = theme == boardTheme,
                                onClick = { onSetBoardTheme(theme) }
                            )
                        }
                    }
                }
            }
        }

        // Chess Pieces Customizer
        item {
            PieceCustomizerCard(
                boardTheme = boardTheme,
                customization = pieceCustomization,
                onSelectPreset = onSelectPiecePreset,
                onSelectStyle = onSelectPieceStyle,
                onSelectLightTint = onSelectLightTint,
                onSelectDarkTint = onSelectDarkTint
            )
        }

        // Checkmate & Capture FX Customizer (live animated + sound preview)
        item {
            CheckmateEffectCustomizerCard(
                boardTheme = boardTheme,
                pieceCustomization = pieceCustomization,
                selectedEffect = checkmateEffect,
                captureEffect = captureEffect,
                promotionEffect = promotionEffect,
                soundPack = soundPack,
                atmosphere = atmosphere,
                boardTexture = boardTexture,
                visualSettings = visualSettings,
                unlockStats = unlockStats,
                onSelectEffect = onSelectCheckmateEffect,
                onSelectCaptureEffect = onSelectCaptureEffect,
                onSelectPromotionEffect = onSelectPromotionEffect,
                onSelectSoundPack = onSelectSoundPack,
                onSelectAtmosphere = onSelectAtmosphere,
                onSelectBoardTexture = onSelectBoardTexture,
                onUpdateVisualSettings = onUpdateVisualSettings,
                moveTrailsEnabled = moveTrailsEnabled,
                pieceGlowAuras = pieceGlowAuras,
                onToggleMoveTrails = onToggleMoveTrails,
                onTogglePieceGlows = onTogglePieceGlows,
                onPreviewSound = onPreviewCheckmateSound,
                onPreviewPromotionSound = onPreviewPromotionSound
            )
        }

        // Custom Hex Board Studio
        item {
            HexColorStudioCard(
                enabled = customHexEnabled,
                lightHex = customLightHex,
                darkHex = customDarkHex,
                onToggleEnabled = onToggleCustomHex,
                onUpdateColors = onUpdateCustomHex
            )
        }

        // Opening Win/Loss Stats
        if (openingStats.isNotEmpty()) {
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Opening Stats", style = MaterialTheme.typography.titleLarge)
                        openingStats.take(6).forEach { stat ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(stat.name, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(
                                    text = "${stat.wins}W ${stat.draws}D ${stat.losses}L · ${stat.winRatePct}%",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                    color = if (stat.winRatePct >= 50) Color(0xFF34D399) else glass.subtleText
                                )
                            }
                        }
                    }
                }
            }
        }

        // Preferences (Dark Mode, Sound, Haptics, Notifications)
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    PreferenceToggle(Icons.Outlined.DarkMode, "AMOLED Dark Mode", "Pure #000000 black or crisp matte light", darkMode, onSetDarkMode, "toggle_dark_mode")
                    PreferenceToggle(Icons.Outlined.VolumeUp, "Sound Effects", "Move, capture, check & victory tones", soundEnabled, onSetSound, "toggle_sound")
                    PreferenceToggle(Icons.Outlined.Vibration, "Haptic Feedback", "Subtle tactile feel on board taps", hapticsEnabled, onSetHaptics, "toggle_haptics")
                    PreferenceToggle(
                        icon = Icons.Outlined.Notifications,
                        title = "Move Alerts",
                        subtitle = "Local alerts when opponents move online",
                        checked = notificationsEnabled,
                        onCheckedChange = { enable ->
                            if (enable && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                !MoveNotificationManager.hasNotificationPermission(context)
                            ) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSetNotifications(enable)
                            }
                        },
                        tag = "toggle_notifications"
                    )
                }
            }
        }

        // Rating Leaderboard
        item {
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.EmojiEvents, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Rating Leaderboard", style = MaterialTheme.typography.titleLarge)
                        }
                        GlassBadge(text = "CLOUD SYNC", color = MaterialTheme.colorScheme.primary)
                    }

                    when (leaderboardState) {
                        is UiState.Loading -> CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        is UiState.Error -> Text(leaderboardState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                        is UiState.Success -> {
                            if (leaderboardState.data.isEmpty()) {
                                Text("Play a game to appear on the leaderboard!", style = MaterialTheme.typography.bodyMedium, color = glass.subtleText)
                            } else {
                                leaderboardState.data.take(15).forEachIndexed { idx, entry ->
                                    val isMe = entry.userId == profile?.userId
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(
                                                if (isMe) MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                            )
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "#${idx + 1}",
                                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                                color = if (idx < 3) MaterialTheme.colorScheme.secondary else glass.subtleText,
                                                modifier = Modifier.width(32.dp)
                                            )
                                            Column {
                                                Text(
                                                    text = entry.displayName + if (isMe) " (You)" else "",
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${entry.title} · ${entry.wins}W ${entry.losses}L",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = glass.subtleText
                                                )
                                            }
                                        }
                                        Text(
                                            text = "${entry.rating}",
                                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Cloud-Synced Match History & PGN Export
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.History, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Game History & PGN", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onBackground)
            }
        }

        when (gamesState) {
            is UiState.Loading -> item { CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp) }
            is UiState.Error -> item { Text(gamesState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (gamesState.data.isEmpty()) {
                    item {
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Text(
                                "Your completed games will automatically sync here with full PGN export and AI analysis.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = glass.subtleText
                            )
                        }
                    }
                } else {
                    itemsIndexed(gamesState.data.take(20), key = { _, g -> g.id.ifEmpty { g.hashCode().toString() } }) { _, game ->
                        val resultColor = when (game.result) {
                            "WIN" -> MaterialTheme.colorScheme.primary
                            "LOSS" -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.secondary
                        }
                        GlassCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "vs ${game.opponentName} (${game.opponentRating})",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = "${game.timeControl} · ${game.moveCount} plies · ${game.accuracy}% acc",
                                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFamily),
                                            color = glass.subtleText
                                        )
                                    }
                                    GlassBadge(
                                        text = "${game.result} ${if (game.ratingDelta >= 0) "+${game.ratingDelta}" else game.ratingDelta}",
                                        color = resultColor
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onAnalyzeSavedGame(game) },
                                        shape = CircleShape,
                                        modifier = Modifier.weight(1f).height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Analytics, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Review", maxLines = 1)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            PgnExporter.copyToClipboard(context, "Monarch Chess PGN", game.pgn)
                                            onNotify("PGN copied to clipboard.")
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy PGN", modifier = Modifier.size(16.dp))
                                    }
                                    OutlinedButton(
                                        onClick = { PgnExporter.sharePgn(context, "Monarch Chess vs ${game.opponentName}", game.pgn) },
                                        shape = CircleShape,
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Outlined.Share, contentDescription = "Export PGN", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showRenameDialog) {
        AlertDialog(
            onDismissRequest = { showRenameDialog = false },
            title = { Text("Update Display Name") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it.take(40) },
                    singleLine = true,
                    label = { Text("Player Name") }
                )
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateDisplayName(renameText)
                    showRenameDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showRenameDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun StatChip(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMonoFamily, fontWeight = FontWeight.Bold),
            color = color
        )
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = LocalGlassTokens.current.subtleText)
    }
}

@Composable
private fun ThemePreviewTile(theme: BoardTheme, selected: Boolean, onClick: () -> Unit) {
    Column(
        modifier = Modifier
            .width(88.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) theme.accent.copy(alpha = 0.20f) else Color.Transparent)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) theme.accent else LocalGlassTokens.current.borderBottom,
                shape = RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(8.dp)
            .testTag("theme_${theme.name.lowercase()}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Canvas(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(10.dp))
        ) {
            val half = size.width / 2f
            drawRect(theme.lightSquare, Offset(0f, 0f), Size(half, half))
            drawRect(theme.darkSquare, Offset(half, 0f), Size(half, half))
            drawRect(theme.darkSquare, Offset(0f, half), Size(half, half))
            drawRect(theme.lightSquare, Offset(half, half), Size(half, half))
        }
        Text(
            text = theme.displayName.substringBefore(" "),
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) theme.accent else MaterialTheme.colorScheme.onSurface,
            maxLines = 1
        )
    }
}

@Composable
private fun PreferenceToggle(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = LocalGlassTokens.current.subtleText)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(tag)
        )
    }
}
