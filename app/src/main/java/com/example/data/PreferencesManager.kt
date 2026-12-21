package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.chess.BoardTheme
import com.example.chess.CaptureEffect
import com.example.chess.CheckmateEffect
import com.example.chess.PieceCustomization
import com.example.chess.PieceStyle
import com.example.chess.PieceTint
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.monarchDataStore by preferencesDataStore(name = "monarch_prefs")

data class LocalPrefs(
    val darkMode: Boolean = true,
    val boardTheme: BoardTheme = BoardTheme.EMERALD_GLASS,
    val pieceCustomization: PieceCustomization = PieceCustomization(),
    val checkmateEffect: CheckmateEffect = CheckmateEffect.SLOW_TIME,
    val captureEffect: CaptureEffect = CaptureEffect.SPARKS,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val localGamesPlayed: Int = 0,
    val localWins: Int = 0,
    val localPuzzlesSolved: Int = 0,
    val localOpeningsCompleted: Int = 0
)

class PreferencesManager(private val context: Context) {
    private val keyDarkMode = booleanPreferencesKey("dark_mode")
    private val keyBoardTheme = stringPreferencesKey("board_theme")
    private val keyPieceStyle = stringPreferencesKey("piece_style")
    private val keyLightPieceTint = stringPreferencesKey("light_piece_tint")
    private val keyDarkPieceTint = stringPreferencesKey("dark_piece_tint")
    private val keyCheckmateEffect = stringPreferencesKey("checkmate_effect")
    private val keyCaptureEffect = stringPreferencesKey("capture_effect")
    private val keySound = booleanPreferencesKey("sound_enabled")
    private val keyHaptics = booleanPreferencesKey("haptics_enabled")
    private val keyNotifications = booleanPreferencesKey("notifications_enabled")
    private val keyLocalGamesPlayed = intPreferencesKey("local_games_played")
    private val keyLocalWins = intPreferencesKey("local_wins")
    private val keyLocalPuzzlesSolved = intPreferencesKey("local_puzzles_solved")
    private val keyLocalOpeningsCompleted = intPreferencesKey("local_openings_completed")

    val prefsFlow: Flow<LocalPrefs> = context.monarchDataStore.data.map { prefs ->
        LocalPrefs(
            darkMode = prefs[keyDarkMode] ?: true,
            boardTheme = BoardTheme.fromNameSafe(prefs[keyBoardTheme] ?: BoardTheme.EMERALD_GLASS.name),
            pieceCustomization = PieceCustomization(
                style = PieceStyle.fromNameSafe(prefs[keyPieceStyle] ?: PieceStyle.CLASSIC_INK.name),
                lightTint = PieceTint.fromNameSafe(prefs[keyLightPieceTint] ?: PieceTint.PURE_WHITE.name, PieceTint.PURE_WHITE),
                darkTint = PieceTint.fromNameSafe(prefs[keyDarkPieceTint] ?: PieceTint.SLATE_INK.name, PieceTint.SLATE_INK)
            ),
            checkmateEffect = CheckmateEffect.fromNameSafe(
                prefs[keyCheckmateEffect] ?: CheckmateEffect.SLOW_TIME.name
            ),
            captureEffect = CaptureEffect.fromNameSafe(
                prefs[keyCaptureEffect] ?: CaptureEffect.SPARKS.name
            ),
            soundEnabled = prefs[keySound] ?: true,
            hapticsEnabled = prefs[keyHaptics] ?: true,
            notificationsEnabled = prefs[keyNotifications] ?: true,
            localGamesPlayed = prefs[keyLocalGamesPlayed] ?: 0,
            localWins = prefs[keyLocalWins] ?: 0,
            localPuzzlesSolved = prefs[keyLocalPuzzlesSolved] ?: 0,
            localOpeningsCompleted = prefs[keyLocalOpeningsCompleted] ?: 0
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
            soundEnabled?.let { prefs[keySound] = it }
            hapticsEnabled?.let { prefs[keyHaptics] = it }
            notificationsEnabled?.let { prefs[keyNotifications] = it }
        }
    }

    suspend fun recordGamePlayed(won: Boolean) {
        context.monarchDataStore.edit { prefs ->
            prefs[keyLocalGamesPlayed] = (prefs[keyLocalGamesPlayed] ?: 0) + 1
            if (won) prefs[keyLocalWins] = (prefs[keyLocalWins] ?: 0) + 1
        }
    }

    suspend fun recordPuzzleSolved() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyLocalPuzzlesSolved] = (prefs[keyLocalPuzzlesSolved] ?: 0) + 1
        }
    }

    suspend fun recordOpeningCompleted() {
        context.monarchDataStore.edit { prefs ->
            prefs[keyLocalOpeningsCompleted] = (prefs[keyLocalOpeningsCompleted] ?: 0) + 1
        }
    }
}
