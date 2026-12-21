package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.BoardAtmosphere
import com.example.chess.BoardTexture
import com.example.chess.BoardTheme
import com.example.chess.BoardVisualSettings
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.PieceCustomization
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import com.example.chess.ProfileFrame
import com.example.chess.PuzzleLibrary
import com.example.chess.SoundPack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.monarchDataStore by preferencesDataStore(name = "monarch_prefs")

data class LocalPrefs(
    val darkMode: Boolean = true,
    val boardTheme: BoardTheme = BoardTheme.EMERALD_GLASS,
    val pieceCustomization: PieceCustomization = PieceCustomization(),
    val checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    val captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    val soundPack: SoundPack = SoundPack.WOOD,
    val atmosphere: BoardAtmosphere = BoardAtmosphere.NONE,
    val boardTexture: BoardTexture = BoardTexture.NONE,
    val profileFrame: ProfileFrame = ProfileFrame.NONE,
    val visualSettings: BoardVisualSettings = BoardVisualSettings(),
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val localGamesPlayed: Int = 0,
    val localWins: Int = 0,
    val localPuzzlesSolved: Int = 0,
    val localOpeningsCompleted: Int = 0,
    val xp: Int = 0,
    val bossStage: Int = 0,
    val lessonsCompleted: Int = 0,
    val endgamesCompleted: Int = 0,
    val capturesTotal: Int = 0,
    val winStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val fastestMateMoves: Int = 0,
    val gamesToday: Int = 0,
    val puzzlesToday: Int = 0,
    val capturesToday: Int = 0,
    val whiteWins: Int = 0,
    val whiteGames: Int = 0,
    val blackWins: Int = 0,
    val blackGames: Int = 0,
    val h2hWins: Int = 0,
    val h2hLosses: Int = 0,
    val eloHistory: List<Int> = listOf(1200),
    val customPuzzles: List<String> = emptyList()
)

class PreferencesManager(private val context: Context) {
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyBoardTheme = stringPreferencesKey("board_theme")
    private val keyPieceStyle = stringPreferencesKey("piece_style")
    private val keyLightPieceTint = stringPreferencesKey("light_piece_tint")
    private val keyDarkPieceTint = stringPreferencesKey("dark_piece_tint")
    private val keyCheckmateEffect = stringPreferencesKey("checkmate_effect")
    private val keyCaptureEffect = stringPreferencesKey("capture_effect")
    private val keySoundPack = stringPreferencesKey("sound_pack")
    private val keyAtmosphere = stringPreferencesKey("board_atmosphere")
    private val keyBoardTexture = stringPreferencesKey("board_texture")
    private val keyProfileFrame = stringPreferencesKey("profile_frame")
    private val keyShowCoords = booleanPreferencesKey("show_coords")
    private val keyShowLegalDots = booleanPreferencesKey("show_legal_dots")
    private val keyShowLastMove = booleanPreferencesKey("show_last_move")
    private val keyDragToMove = booleanPreferencesKey("drag_to_move")
    private val keyBlindfold = booleanPreferencesKey("blindfold_mode")
    private val keyThreatVision = booleanPreferencesKey("threat_vision")
    private val keyVoiceCallouts = booleanPreferencesKey("voice_callouts")
    private val keySound = booleanPreferencesKey("sound_enabled")
    private val keyHaptics = booleanPreferencesKey("haptics_enabled")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")
    private val keyLocalGamesPlayed = intPreferencesKey("local_games_played")
    private val keyLocalWins = intPreferencesKey("local_wins")
    private val keyLocalPuzzlesSolved = intPreferencesKey("local_puzzles_solved")
    private val keyLocalOpeningsCompleted = intPreferencesKey("local_openings_completed")
    private val keyXp = intPreferencesKey("player_xp")
    private val keyBossStage = intPreferencesKey("boss_stage")
    private val keyLessonsCompleted = intPreferencesKey("lessons_completed")
    private val keyEndgamesCompleted = intPreferencesKey("endgames_completed")
    private val keyCapturesTotal = intPreferencesKey("captures_total")
    private val keyWinStreak = intPreferencesKey("win_streak")
    private val keyBestWinStreak = intPreferencesKey("best_win_streak")
    private val keyFastestMate = intPreferencesKey("fastest_mate")
    private val keyQuestDate = stringPreferencesKey("quest_date")
    private val keyGamesToday = intPreferencesKey("games_today")
    private val keyPuzzlesToday = intPreferencesKey("puzzles_today")
    private val keyCapturesToday = intPreferencesKey("captures_today")
    private val keyWhiteWins = intPreferencesKey("white_wins")
    private val keyWhiteGames = intPreferencesKey("white_games")
    private val keyBlackWins = intPreferencesKey("black_wins")
    private val keyBlackGames = intPreferencesKey("black_games")
    private val keyH2hWins = intPreferencesKey("h2h_wins")
    private val keyH2hLosses = intPreferencesKey("h2h_losses")
    private val keyEloHistory = stringPreferencesKey("elo_history_csv")
    private val keyCustomPuzzles = stringPreferencesKey("custom_puzzles_list")

    val prefsFlow: Flow<LocalPrefs> = context.monarchDataStore.data.map { prefs ->
        val today = PuzzleLibrary.todayKey()
        val sameDay = prefs[keyQuestDate] == today
        val eloList = prefs[keyEloHistory]
            ?.split(",")
            ?.mapNotNull { it.trim().toIntOrNull() }
            ?.takeIf { it.isNotEmpty() }
            ?: listOf(1200)
        val savedPuzzles = prefs[keyCustomPuzzles]
            ?.split("||")
            ?.filter { it.isNotBlank() }
            ?: emptyList()

        LocalPrefs(
            darkMode = prefs[keyDarkMode] ?: true,
            boardTheme = BoardTheme.fromNameSafe(prefs[keyBoardTheme] ?: BoardTheme.EMERALD_GLASS.name),
            pieceCustomization = PieceCustomization(
                style = PieceStyle.fromNameSafe(prefs[keyPieceStyle] ?: PieceStyle.CLASSIC_INK.name),
                lightTint = PieceTint.fromNameSafe(prefs[keyLightPieceTint] ?: PieceTint.PURE_WHITE.name, PieceTint.PURE_WHITE),
                darkTint = PieceTint.fromNameSafe(prefs[keyDarkPieceTint] ?: PieceTint.SLATE_INK.name, PieceTint.SLATE_INK)
            ),
            checkmateEffect = CheckmateEffect.fromNameSafe(prefs[keyCheckmateEffect] ?: CheckmateEffect.SLOW_TIME.name),
            captureEffect = CaptureEffect.fromNameSafe(prefs[keyCaptureEffect] ?: CaptureEffect.SPARKS.name),
            soundPack = SoundPack.fromNameSafe(prefs[keySoundPack] ?: SoundPack.WOOD.name),
            atmosphere = BoardAtmosphere.fromNameSafe(prefs[keyAtmosphere] ?: BoardAtmosphere.NONE.name),
            boardTexture = BoardTexture.fromNameSafe(prefs[keyBoardTexture] ?: BoardTexture.NONE.name),
            profileFrame = ProfileFrame.fromNameSafe(prefs[keyProfileFrame] ?: ProfileFrame.NONE.name),
            visualSettings = BoardVisualSettings(
                showCoordinates = prefs[keyShowCoords] ?: true,
                showLegalDots = prefs[keyShowLegalDots] ?: true,
                showLastMove = prefs[keyShowLastMove] ?: true,
                dragToMove = prefs[keyDragToMove] ?: true,
                blindfoldMode = prefs[keyBlindfold] ?: false,
                threatVision = prefs[keyThreatVision] ?: false,
                voiceCallouts = prefs[keyVoiceCallouts] ?: false
            ),
            soundEnabled = prefs[keySound] ?: true,
            hapticsEnabled = prefs[keyHaptics] ?: true,
            notificationsEnabled = prefs[keyNotifications] ?: true,
            localGamesPlayed = prefs[keyLocalGamesPlayed] ?: 0,
            localWins = prefs[keyLocalWins] ?: 0,
            localPuzzlesSolved = prefs[keyLocalPuzzlesSolved] ?: 0,
            localOpeningsCompleted = prefs[keyLocalOpeningsCompleted] ?: 0,
            xp = prefs[keyXp] ?: 0,
            bossStage = prefs[keyBossStage] ?: 0,
            lessonsCompleted = prefs[keyLessonsCompleted] ?: 0,
            endgamesCompleted = prefs[keyEndgamesCompleted] ?: 0,
            capturesTotal = prefs[keyCapturesTotal] ?: 0,
            winStreak = prefs[keyWinStreak] ?: 0,
            bestWinStreak = prefs[keyBestWinStreak] ?: 0,
            fastestMateMoves = prefs[keyFastestMate] ?: 0,
            gamesToday = if (sameDay) prefs[keyGamesToday] ?: 0 else 0,
            puzzlesToday = if (sameDay) prefs[keyPuzzlesToday] ?: 0 else 0,
            capturesToday = if (sameDay) prefs[keyCapturesToday] ?: 0 else 0,
            whiteWins = prefs[keyWhiteWins] ?: 0,
            whiteGames = prefs[keyWhiteGames] ?: 0,
            blackWins = prefs[keyBlackWins] ?: 0,
            blackGames = prefs[keyBlackGames] ?: 0,
            h2hWins = prefs[keyH2hWins] ?: 0,
            h2hLosses = prefs[keyH2hLosses] ?: 0,
            eloHistory = eloList,
            customPuzzles = savedPuzzles
        )
    }

    suspend fun save(
        darkMode: Boolean? = null,
        boardTheme: BoardTheme? = null,
        pieceStyle: PieceStyle? = null,
        lightPieceTint: PieceTint? = null,
        darkPieceTint: PieceTint? = null,
        checkmateEffect: CheckmateEffect? = null,
        captureEffect: CaptureEffect? = null,
        soundPack: SoundPack? = null,
        atmosphere: BoardAtmosphere? = null,
        boardTexture: BoardTexture? = null,
        profileFrame: ProfileFrame? = null,
        showCoordinates: Boolean? = null,
        showLegalDots: Boolean? = null,
        showLastMove: Boolean? = null,
        dragToMove: Boolean? = null,
        blindfoldMode: Boolean? = null,
        threatVision: Boolean? = null,
        voiceCallouts: Boolean? = null,
        soundEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null
    ) {
        context.monarchDataStore.edit { prefs ->
            darkMode?.let { prefs[keyDarkMode] = it }
            boardTheme?.let { prefs[keyBoardTheme] = it.name }
            pieceStyle?.let { prefs[keyPieceStyle] = it.name }
            lightPieceTint?.let { prefs[keyLightPieceTint] = it.name }
            darkPieceTint?.let { prefs[keyDarkPieceTint] = it.name }
            checkmateEffect?.let { prefs[keyCheckmateEffect] = it.name }
            captureEffect?.let { prefs[keyCaptureEffect] = it.name }
            soundPack?.let { prefs[keySoundPack] = it.name }
            atmosphere?.let { prefs[keyAtmosphere] = it.name }
            boardTexture?.let { prefs[keyBoardTexture] = it.name }
            profileFrame?.let { prefs[keyProfileFrame] = it.name }
            showCoordinates?.let { prefs[keyShowCoords] = it }
            showLegalDots?.let { prefs[keyShowLegalDots] = it }
            showLastMove?.let { prefs[keyShowLastMove] = it }
            dragToMove?.let { prefs[keyDragToMove] = it }
            blindfoldMode?.let { prefs[keyBlindfold] = it }
            threatVision?.let { prefs[keyThreatVision] = it }
            voiceCallouts?.let { prefs[keyVoiceCallouts] = it }
            soundEnabled?.let { prefs[keySound] = it }
            hapticsEnabled?.let { prefs[keyHaptics] = it }
            notificationsEnabled?.let { prefs[keyNotifications] = it }
        }
    }

    suspend fun recordGamePlayed(
        won: Boolean,
        lost: Boolean = false,
        asWhite: Boolean = true,
        isMate: Boolean = false,
        moveCount: Int = 0,
        newElo: Int? = null,
        isBossWin: Boolean = false,
        bossIndex: Int = -1
    ) {
        val today = PuzzleLibrary.todayKey()
        context.monarchDataStore.edit { prefs ->
            val sameDay = prefs[keyQuestDate] == today
            prefs[keyQuestDate] = today
            prefs[keyGamesToday] = (if (sameDay) prefs[keyGamesToday] ?: 0 else 0) + 1
            if (!sameDay) {
                prefs[keyPuzzlesToday] = 0
                prefs[keyCapturesToday] = 0
            }
            prefs[keyLocalGamesPlayed] = (prefs[keyLocalGamesPlayed] ?: 0) + 1
            if (asWhite) {
                prefs[keyWhiteGames] = (prefs[keyWhiteGames] ?: 0) + 1
                if (won) prefs[keyWhiteWins] = (prefs[keyWhiteWins] ?: 0) + 1
            } else {
                prefs[keyBlackGames] = (prefs[keyBlackGames] ?: 0) + 1
                if (won) prefs[keyBlackWins] = (prefs[keyBlackWins] ?: 0) + 1
            }
            if (won) {
                prefs[keyLocalWins] = (prefs[keyLocalWins] ?: 0) + 1
                prefs[keyH2hWins] = (prefs[keyH2hWins] ?: 0) + 1
                val streak = (prefs[keyWinStreak] ?: 0) + 1
                prefs[keyWinStreak] = streak
                if (streak > (prefs[keyBestWinStreak] ?: 0)) prefs[keyBestWinStreak] = streak
                prefs[keyXp] = (prefs[keyXp] ?: 0) + 120
                if (isMate && moveCount > 0) {
                    val prev = prefs[keyFastestMate] ?: 0
                    if (prev == 0 || moveCount < prev) prefs[keyFastestMate] = moveCount
                }
                if (isBossWin && bossIndex >= (prefs[keyBossStage] ?: 0)) {
                    prefs[keyBossStage] = bossIndex + 1
                }
            } else {
                if (lost) prefs[keyH2hLosses] = (prefs[keyH2hLosses] ?: 0) + 1
                prefs[keyWinStreak] = 0
                prefs[keyXp] = (prefs[keyXp] ?: 0) + 45
            }
            if (newElo != null) {
                val existing = prefs[keyEloHistory]
                    ?.split(",")
                    ?.mapNotNull { it.trim().toIntOrNull() }
                    ?.toMutableList()
                    ?: mutableListOf(1200)
                existing.add(newElo)
                prefs[keyEloHistory] = existing.takeLast(18).joinToString(",")
            }
        }
    }

    suspend fun recordCapture() {
        val today = PuzzleLibrary.todayKey()
        context.monarchDataStore.edit { prefs ->
            val sameDay = prefs[keyQuestDate] == today
            prefs[keyQuestDate] = today
            prefs[keyCapturesToday] = (if (sameDay) prefs[keyCapturesToday] ?: 0 else 0) + 1
            prefs[keyCapturesTotal] = (prefs[keyCapturesTotal] ?: 0) + 1
        }
    }

    suspend fun recordPuzzleSolved() {
        val today = PuzzleLibrary.todayKey()
        context.monarchDataStore.edit { prefs ->
            val sameDay = prefs[keyQuestDate] == today
            prefs[keyQuestDate] = today
            prefs[keyPuzzlesToday] = (if (sameDay) prefs[keyPuzzlesToday] ?: 0 else 0) + 1
            prefs[keyLocalPuzzlesSolved] = (prefs[keyLocalPuzzlesSolved] ?: 0) + 1
            prefs[keyXp] = (prefs[keyXp] ?: 0) + 55
        }
    }

    suspend fun recordOpeningCompleted() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyLocalOpeningsCompleted] = (prefs[keyLocalOpeningsCompleted] ?: 0) + 1
            prefs[keyXp] = (prefs[keyXp] ?: 0) + 80
        }
    }

    suspend fun recordLessonCompleted() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyLessonsCompleted] = (prefs[keyLessonsCompleted] ?: 0) + 1
            prefs[keyXp] = (prefs[keyXp] ?: 0) + 70
        }
    }

    suspend fun recordEndgameCompleted() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyEndgamesCompleted] = (prefs[keyEndgamesCompleted] ?: 0) + 1
            prefs[keyXp] = (prefs[keyXp] ?: 0) + 75
        }
    }

    suspend fun saveCustomPuzzle(entry: String) {
        context.monarchDataStore.edit { prefs ->
            val current = prefs[keyCustomPuzzles]?.split("||")?.filter { it.isNotBlank() }?.toMutableList() ?: mutableListOf()
            current.add(0, entry)
            prefs[keyCustomPuzzles] = current.take(12).joinToString("||")
        }
    }

    suspend fun resetH2hScore() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyH2hWins] = 0
            prefs[keyH2hLosses] = 0
        }
    }
}
