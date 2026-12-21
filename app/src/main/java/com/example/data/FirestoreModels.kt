package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface AiCoachState {
    data object Idle : AiCoachState
    data object Loading : AiCoachState
    data class Streaming(val text: String) : AiCoachState
    data class Success(val text: String) : AiCoachState
    data class Error(val message: String) : AiCoachState
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val photoUrl: String? = null,
    val title: String = "Apprentice",
    val rating: Long = 1200L,
    val puzzleRating: Long = 1100L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val streak: Long = 0L,
    val bestStreak: Long = 0L,
    val puzzlesSolved: Long = 0L,
    val lastDailyDate: String? = null,
    val darkMode: Boolean = true,
    val boardTheme: String = "EMERALD_GLASS",
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class LeaderboardEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Player",
    val photoUrl: String? = null,
    val title: String = "Apprentice",
    val rating: Long = 1200L,
    val puzzleRating: Long = 1100L,
    val wins: Long = 0L,
    val losses: Long = 0L,
    val draws: Long = 0L,
    val streak: Long = 0L,
    val publicProfile: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class SavedGame(
    @DocumentId val id: String = "",
    val opponentName: String = "",
    val opponentRating: Long = 1200L,
    val playerColor: String = "WHITE",
    val mode: String = "AI",
    val result: String = "DRAW",
    val resultReason: String = "Completed",
    val timeControl: String = "5+0 Blitz",
    val pgn: String = "",
    val fen: String = "",
    val moveCount: Long = 0L,
    val accuracy: Long = 80L,
    val ratingDelta: Long = 0L,
    val aiAnalysis: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class DailyProgress(
    @DocumentId val id: String = "",
    val dateKey: String = "",
    val puzzleId: String = "",
    val solved: Boolean = false,
    val attempts: Long = 0L,
    val elapsedSeconds: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OnlineMatch(
    @DocumentId val id: String = "",
    val roomCode: String = "",
    val whiteUserId: String = "",
    val whiteName: String = "White",
    val whiteRating: Long = 1200L,
    val blackUserId: String = "",
    val blackName: String = "Waiting…",
    val blackRating: Long = 0L,
    val status: String = "WAITING", // WAITING, PRIVATE_WAITING, ACTIVE, FINISHED
    val turn: String = "WHITE", // WHITE, BLACK
    val fen: String = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
    val pgn: String = "",
    val lastMoveUci: String = "",
    val moveCount: Long = 0L,
    val timeControl: String = "5+0 Blitz",
    val whiteClockMs: Long = 300_000L,
    val blackClockMs: Long = 300_000L,
    val winner: String = "NONE", // NONE, WHITE, BLACK, DRAW
    val resultReason: String = "",
    val drawOfferedBy: String = "",
    val participantIds: List<String> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun derivePlayerTitle(rating: Long): String = when {
    rating >= 2200 -> "Grandmaster"
    rating >= 1800 -> "Master"
    rating >= 1500 -> "Tactician"
    rating >= 1200 -> "Club"
    else -> "Apprentice"
}
