package com.example.data

import android.content.Context
import com.example.R
import com.example.chess.BoardTheme
import com.example.chess.ChessBoard
import com.example.chess.TimeControl
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlin.random.Random

class MonarchRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    private fun handleStreamError(error: Throwable, operation: OperationType, path: String, expectedUid: String?) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: error
        if (expectedUid == null || auth.currentUser?.uid == expectedUid) {
            handleFirestoreError(exceptionToLog, operation, path)
        }
    }

    // --- User Profile & Cloud Sync ---

    fun observeProfile(userId: String): Flow<UserProfile?> = flow {
        val path = "users/$userId"
        emitAll(
            db.collection("users").document(userId)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    suspend fun ensureProfileInitialized(
        userId: String,
        displayName: String,
        photoUrl: String?
    ): Result<UserProfile> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val docRef = db.collection("users").document(uid)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                val existing = snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )!!
                // Also ensure leaderboard document exists
                syncLeaderboardFromProfile(existing)
                return Result.success(existing)
            }

            val cleanName = displayName.trim().take(60).ifEmpty { "Player" }
            val cleanPhoto = photoUrl?.take(500)?.takeIf { it.isNotBlank() }
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to cleanName,
                "photoUrl" to cleanPhoto,
                "title" to derivePlayerTitle(1200L),
                "rating" to 1200L,
                "puzzleRating" to 1100L,
                "wins" to 0L,
                "losses" to 0L,
                "draws" to 0L,
                "streak" to 0L,
                "bestStreak" to 0L,
                "puzzlesSolved" to 0L,
                "darkMode" to true,
                "boardTheme" to BoardTheme.EMERALD_GLASS.name,
                "soundEnabled" to true,
                "hapticsEnabled" to true,
                "notificationsEnabled" to true,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()

            val created = UserProfile(
                id = uid,
                userId = uid,
                displayName = cleanName,
                photoUrl = cleanPhoto,
                title = derivePlayerTitle(1200L)
            )
            syncLeaderboardFromProfile(created)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncLeaderboardFromProfile(profile: UserProfile): Result<Unit> {
        val path = "leaderboard/${profile.userId}"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId) { "Signed-in user mismatch" }
            val docRef = db.collection("leaderboard").document(uid)
            val snap = docRef.get().await()
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "displayName" to profile.displayName.trim().take(60).ifEmpty { "Player" },
                "photoUrl" to profile.photoUrl?.take(500)?.takeIf { it.isNotBlank() },
                "title" to derivePlayerTitle(profile.rating),
                "rating" to profile.rating.coerceIn(100L, 4000L),
                "puzzleRating" to profile.puzzleRating.coerceIn(100L, 4000L),
                "wins" to profile.wins.coerceAtLeast(0L),
                "losses" to profile.losses.coerceAtLeast(0L),
                "draws" to profile.draws.coerceAtLeast(0L),
                "streak" to profile.streak.coerceAtLeast(0L),
                "publicProfile" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            if (snap.exists()) {
                val updateMap = payload.toMutableMap().apply { remove("userId") }
                docRef.update(updateMap).await()
            } else {
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        darkMode: Boolean? = null,
        boardTheme: BoardTheme? = null,
        soundEnabled: Boolean? = null,
        hapticsEnabled: Boolean? = null,
        notificationsEnabled: Boolean? = null,
        displayName: String? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val updates = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            darkMode?.let { updates["darkMode"] = it }
            boardTheme?.let { updates["boardTheme"] = it.name }
            soundEnabled?.let { updates["soundEnabled"] = it }
            hapticsEnabled?.let { updates["hapticsEnabled"] = it }
            notificationsEnabled?.let { updates["notificationsEnabled"] = it }
            displayName?.trim()?.take(60)?.takeIf { it.isNotEmpty() }?.let {
                updates["displayName"] = it
            }

            db.collection("users").document(uid).update(updates).await()
            if (updates.containsKey("displayName")) {
                db.collection("leaderboard").document(uid).update(
                    mapOf(
                        "displayName" to updates["displayName"]!!,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun recordGameResultAndSave(
        userId: String,
        currentProfile: UserProfile,
        opponentName: String,
        opponentRating: Long,
        playerColor: String,
        mode: String,
        result: String,
        resultReason: String,
        timeControl: String,
        pgn: String,
        fen: String,
        moveCount: Long,
        accuracy: Long,
        ratingDelta: Long
    ): Result<Unit> {
        val gamePath = "users/$userId/games"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Signed-in user mismatch" }
            val gameRef = db.collection("users").document(uid).collection("games").document()
            val clampedDelta = ratingDelta.coerceIn(-100L, 100L)
            val gamePayload = mapOf(
                "opponentName" to opponentName.trim().take(60).ifEmpty { "Opponent" },
                "opponentRating" to opponentRating.coerceIn(100L, 4000L),
                "playerColor" to if (playerColor == "BLACK") "BLACK" else "WHITE",
                "mode" to mode,
                "result" to result,
                "resultReason" to resultReason.take(64).ifEmpty { "Completed" },
                "timeControl" to timeControl.take(32).ifEmpty { "Casual" },
                "pgn" to pgn.take(16000),
                "fen" to fen.take(160),
                "moveCount" to moveCount.coerceIn(0L, 1000L),
                "accuracy" to accuracy.coerceIn(0L, 100L),
                "ratingDelta" to clampedDelta,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            gameRef.set(gamePayload).await()

            val newRating = (currentProfile.rating + clampedDelta).coerceIn(100L, 4000L)
            val newWins = currentProfile.wins + if (result == "WIN") 1L else 0L
            val newLosses = currentProfile.losses + if (result == "LOSS") 1L else 0L
            val newDraws = currentProfile.draws + if (result == "DRAW") 1L else 0L
            val newTitle = derivePlayerTitle(newRating)

            db.collection("users").document(uid).update(
                mapOf(
                    "rating" to newRating,
                    "title" to newTitle,
                    "wins" to newWins,
                    "losses" to newLosses,
                    "draws" to newDraws,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            syncLeaderboardFromProfile(
                currentProfile.copy(
                    rating = newRating,
                    title = newTitle,
                    wins = newWins,
                    losses = newLosses,
                    draws = newDraws
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, gamePath)
            Result.failure(e)
        }
    }

    suspend fun saveAiAnalysisForGame(userId: String, gameId: String, analysis: String): Result<Unit> {
        val path = "users/$userId/games/$gameId"
        return try {
            val uid = requireUserId()
            check(uid == userId && gameId.isNotBlank())
            db.collection("users").document(uid).collection("games").document(gameId).update(
                mapOf(
                    "aiAnalysis" to analysis.take(4000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Saved Games History ---

    fun observeGames(userId: String): Flow<List<SavedGame>> = flow {
        val path = "users/$userId/games"
        emitAll(
            db.collection("users").document(userId).collection("games")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(SavedGame::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    // --- Daily Challenge & Puzzle Stats ---

    fun observeDailyProgress(userId: String): Flow<List<DailyProgress>> = flow {
        val path = "users/$userId/daily_progress"
        emitAll(
            db.collection("users").document(userId).collection("daily_progress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(DailyProgress::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    suspend fun recordPuzzleSolved(
        userId: String,
        currentProfile: UserProfile,
        puzzleId: String,
        isDaily: Boolean,
        dateKey: String,
        attempts: Long,
        elapsedSeconds: Long,
        ratingDelta: Long
    ): Result<Unit> {
        val path = "users/$userId/daily_progress/$dateKey"
        return try {
            val uid = requireUserId()
            check(uid == userId)
            val newPuzzleRating = (currentProfile.puzzleRating + ratingDelta).coerceIn(100L, 4000L)
            val newSolved = currentProfile.puzzlesSolved + 1L
            val isNewDaily = isDaily && currentProfile.lastDailyDate != dateKey
            val newStreak = if (isNewDaily) currentProfile.streak + 1L else currentProfile.streak
            val newBestStreak = maxOf(currentProfile.bestStreak, newStreak)

            if (isDaily) {
                val docRef = db.collection("users").document(uid).collection("daily_progress").document(dateKey)
                val snap = docRef.get().await()
                if (snap.exists()) {
                    docRef.update(
                        mapOf(
                            "solved" to true,
                            "attempts" to attempts.coerceIn(0L, 500L),
                            "elapsedSeconds" to elapsedSeconds.coerceIn(0L, 86400L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                } else {
                    docRef.set(
                        mapOf(
                            "dateKey" to dateKey,
                            "puzzleId" to puzzleId.take(64),
                            "solved" to true,
                            "attempts" to attempts.coerceIn(0L, 500L),
                            "elapsedSeconds" to elapsedSeconds.coerceIn(0L, 86400L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }

            val profileUpdate = mutableMapOf<String, Any>(
                "puzzleRating" to newPuzzleRating,
                "puzzlesSolved" to newSolved,
                "streak" to newStreak,
                "bestStreak" to newBestStreak,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (isDaily) {
                profileUpdate["lastDailyDate"] = dateKey
            }
            db.collection("users").document(uid).update(profileUpdate).await()

            syncLeaderboardFromProfile(
                currentProfile.copy(
                    puzzleRating = newPuzzleRating,
                    streak = newStreak
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- Public Non-PII Rating Leaderboard ---

    fun observeLeaderboard(currentUserId: String): Flow<List<LeaderboardEntry>> = flow {
        val path = "leaderboard"
        emitAll(
            db.collection("leaderboard")
                .whereEqualTo("publicProfile", true)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(LeaderboardEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.rating }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, currentUserId)
                    throw error
                }
        )
    }

    // --- Online Multiplayer Rooms ---

    fun observeMyMatches(userId: String): Flow<List<OnlineMatch>> = flow {
        val path = "matches"
        emitAll(
            db.collection("matches")
                .whereArrayContains("participantIds", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeOpenLobby(userId: String): Flow<List<OnlineMatch>> = flow {
        val path = "matches"
        emitAll(
            db.collection("matches")
                .whereEqualTo("status", "WAITING")
                .limit(30)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        .filter { it.whiteUserId != userId }
                        .sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    handleStreamError(error, OperationType.LIST, path, userId)
                    throw error
                }
        )
    }

    fun observeMatch(roomCode: String, userId: String): Flow<OnlineMatch?> = flow {
        val cleanCode = roomCode.uppercase()
        val path = "matches/$cleanCode"
        emitAll(
            db.collection("matches").document(cleanCode)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    handleStreamError(error, OperationType.GET, path, userId)
                    throw error
                }
        )
    }

    private fun generateRoomCode(): String {
        val chars = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        return buildString(6) {
            repeat(6) { append(chars[Random.nextInt(chars.length)]) }
        }
    }

    suspend fun createOnlineMatch(
        profile: UserProfile,
        timeControl: TimeControl,
        publicLobby: Boolean
    ): Result<OnlineMatch> {
        val roomCode = generateRoomCode()
        val path = "matches/$roomCode"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            val status = if (publicLobby) "WAITING" else "PRIVATE_WAITING"
            val payload = mapOf(
                "roomCode" to roomCode,
                "whiteUserId" to uid,
                "whiteName" to profile.displayName.trim().take(60).ifEmpty { "Player" },
                "whiteRating" to profile.rating.coerceIn(100L, 4000L),
                "blackUserId" to "",
                "blackName" to "Waiting…",
                "blackRating" to 0L,
                "status" to status,
                "turn" to "WHITE",
                "fen" to ChessBoard.STARTING_FEN,
                "pgn" to "",
                "lastMoveUci" to "",
                "moveCount" to 0L,
                "timeControl" to timeControl.label,
                "whiteClockMs" to timeControl.initialMs,
                "blackClockMs" to timeControl.initialMs,
                "winner" to "NONE",
                "resultReason" to "",
                "drawOfferedBy" to "",
                "participantIds" to listOf(uid),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            db.collection("matches").document(roomCode).set(payload).await()
            Result.success(
                OnlineMatch(
                    id = roomCode,
                    roomCode = roomCode,
                    whiteUserId = uid,
                    whiteName = profile.displayName,
                    whiteRating = profile.rating,
                    status = status,
                    timeControl = timeControl.label,
                    whiteClockMs = timeControl.initialMs,
                    blackClockMs = timeControl.initialMs,
                    participantIds = listOf(uid)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinOnlineMatch(roomCode: String, profile: UserProfile): Result<OnlineMatch> {
        val code = roomCode.trim().uppercase()
        val path = "matches/$code"
        return try {
            val uid = requireUserId()
            check(uid == profile.userId)
            require(code.matches(Regex("^[A-Z0-9]{4,12}$"))) { "Enter a valid room code." }
            val docRef = db.collection("matches").document(code)
            val snap = docRef.get().await()
            if (!snap.exists()) {
                return Result.failure(IllegalArgumentException("No match found with code $code"))
            }
            val match = snap.toObject(OnlineMatch::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Could not read match data"))

            if (uid in match.participantIds) {
                return Result.success(match)
            }
            if (match.status != "WAITING" && match.status != "PRIVATE_WAITING") {
                return Result.failure(IllegalStateException("This match is already full or finished."))
            }

            docRef.update(
                mapOf(
                    "blackUserId" to uid,
                    "blackName" to profile.displayName.trim().take(60).ifEmpty { "Player" },
                    "blackRating" to profile.rating.coerceIn(100L, 4000L),
                    "status" to "ACTIVE",
                    "participantIds" to listOf(match.whiteUserId, uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()

            Result.success(
                match.copy(
                    blackUserId = uid,
                    blackName = profile.displayName,
                    blackRating = profile.rating,
                    status = "ACTIVE",
                    participantIds = listOf(match.whiteUserId, uid)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitOnlineMove(
        roomCode: String,
        fen: String,
        pgn: String,
        nextTurn: String,
        lastMoveUci: String,
        moveCount: Long,
        whiteClockMs: Long,
        blackClockMs: Long,
        status: String = "ACTIVE",
        winner: String = "NONE",
        resultReason: String = ""
    ): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val path = "matches/$code"
        return try {
            requireUserId()
            db.collection("matches").document(code).update(
                mapOf(
                    "fen" to fen.take(160),
                    "pgn" to pgn.take(16000),
                    "turn" to nextTurn,
                    "lastMoveUci" to lastMoveUci.take(10),
                    "moveCount" to moveCount.coerceIn(0L, 1000L),
                    "whiteClockMs" to whiteClockMs.coerceAtLeast(0L),
                    "blackClockMs" to blackClockMs.coerceAtLeast(0L),
                    "status" to status,
                    "winner" to winner,
                    "resultReason" to resultReason.take(64),
                    "drawOfferedBy" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun resignOnlineMatch(roomCode: String, resigningColor: String): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val path = "matches/$code"
        return try {
            requireUserId()
            val winner = if (resigningColor == "WHITE") "BLACK" else "WHITE"
            db.collection("matches").document(code).update(
                mapOf(
                    "status" to "FINISHED",
                    "winner" to winner,
                    "resultReason" to "Resignation",
                    "drawOfferedBy" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun offerOrAcceptDraw(roomCode: String, currentUserId: String, currentOfferBy: String): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val path = "matches/$code"
        return try {
            val uid = requireUserId()
            check(uid == currentUserId)
            val updates = if (currentOfferBy.isNotEmpty() && currentOfferBy != uid) {
                mapOf(
                    "status" to "FINISHED",
                    "winner" to "DRAW",
                    "resultReason" to "Draw agreed",
                    "drawOfferedBy" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            } else {
                mapOf(
                    "drawOfferedBy" to uid,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            }
            db.collection("matches").document(code).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelWaitingMatch(roomCode: String): Result<Unit> {
        val code = roomCode.trim().uppercase()
        val path = "matches/$code"
        return try {
            requireUserId()
            db.collection("matches").document(code).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
