package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class LeaderboardRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
    }

    fun observeGlobalLeaderboard(): Flow<List<LeaderboardEntry>> = flow {
        val uid = requireUserId()
        val path = "leaderboard"
        emitAll(
            db.collection(path)
                .whereEqualTo("visibility", "public")
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        LeaderboardEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeUserMatches(userId: String): Flow<List<UserMatchRecord>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user changed; refusing cross-user query." }
        val path = "users/$userId/matches"
        emitAll(
            db.collection("users")
                .document(userId)
                .collection("matches")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserMatchRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun submitMatchResult(
        playerName: String,
        categoryId: String,
        categoryName: String,
        winningTeam: String,
        winningScore: Int,
        bestRoundScore: Int,
        totalMatchPoints: Int,
        teamSummaries: List<String>,
        roundSeconds: Int,
        totalCorrect: Int,
        totalPassed: Int
    ): Result<Unit> {
        var currentPath = "leaderboard"
        return try {
            val uid = requireUserId()
            val sanitizedPlayerName = playerName.trim().take(30).let {
                if (it.length >= 2) it else "Player"
            }
            val sanitizedTeamName = winningTeam.trim().take(30).let {
                if (it.length >= 2) it else "Team 1"
            }
            val sanitizedCategoryId = categoryId.trim().take(30).let {
                if (it.length >= 2) it else "everyday"
            }
            val sanitizedCategoryName = categoryName.trim().take(40).let {
                if (it.length >= 2) it else "Everyday Life"
            }
            val clampedWinningScore = winningScore.coerceIn(0, 500).toLong()
            val clampedBestRound = bestRoundScore.coerceIn(0, 500).toLong()
            val clampedMatchPoints = totalMatchPoints.coerceIn(0, 5000).toLong()
            val clampedRoundSeconds = roundSeconds.coerceIn(15, 180).toLong()
            val clampedCorrect = totalCorrect.coerceIn(0, 500).toLong()
            val clampedPassed = totalPassed.coerceIn(0, 500).toLong()
            val clampedSummaries = teamSummaries
                .map { it.trim().take(60) }
                .filter { it.isNotEmpty() }
                .take(4)
                .ifEmpty { listOf("$sanitizedTeamName: $clampedWinningScore pts") }

            val leaderboardRef = db.collection("leaderboard").document(uid)
            currentPath = leaderboardRef.path

            db.runTransaction { transaction ->
                val snapshot = transaction.get(leaderboardRef)
                if (!snapshot.exists()) {
                    val createPayload = mapOf(
                        "userId" to uid,
                        "playerName" to sanitizedPlayerName,
                        "teamName" to sanitizedTeamName,
                        "topCategory" to sanitizedCategoryName,
                        "totalPoints" to clampedMatchPoints.coerceIn(0L, 1_000_000L),
                        "bestRoundScore" to clampedBestRound,
                        "gamesPlayed" to 1L,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    transaction.set(leaderboardRef, createPayload)
                } else {
                    val prevTotal = (snapshot.getLong("totalPoints") ?: 0L).coerceAtLeast(0L)
                    val prevBest = (snapshot.getLong("bestRoundScore") ?: 0L).coerceAtLeast(0L)
                    val prevGames = (snapshot.getLong("gamesPlayed") ?: 0L).coerceAtLeast(0L)

                    val updatePayload = mapOf(
                        "playerName" to sanitizedPlayerName,
                        "teamName" to sanitizedTeamName,
                        "topCategory" to sanitizedCategoryName,
                        "totalPoints" to (prevTotal + clampedMatchPoints).coerceIn(0L, 1_000_000L),
                        "bestRoundScore" to maxOf(prevBest, clampedBestRound).coerceIn(0L, 500L),
                        "gamesPlayed" to (prevGames + 1L).coerceIn(1L, 100_000L),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    transaction.update(leaderboardRef, updatePayload)
                }
            }.await()

            val matchId = "match_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val matchRef = db.collection("users").document(uid).collection("matches").document(matchId)
            currentPath = matchRef.path

            val matchPayload = mapOf(
                "userId" to uid,
                "categoryId" to sanitizedCategoryId,
                "categoryName" to sanitizedCategoryName,
                "winningTeam" to sanitizedTeamName,
                "winningScore" to clampedWinningScore,
                "teamSummaries" to clampedSummaries,
                "roundSeconds" to clampedRoundSeconds,
                "totalCorrect" to clampedCorrect,
                "totalPassed" to clampedPassed,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            matchRef.set(matchPayload).await()

            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun updatePlayerNickname(newName: String): Result<Unit> {
        var docPath = "leaderboard"
        return try {
            val uid = requireUserId()
            val sanitized = newName.trim().take(30)
            require(sanitized.length >= 2) { "Player name must be at least 2 characters." }
            val docRef = db.collection("leaderboard").document(uid)
            docPath = docRef.path
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "playerName" to sanitized,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "playerName" to sanitized,
                        "teamName" to "Team 1",
                        "topCategory" to "Everyday Life",
                        "totalPoints" to 0L,
                        "bestRoundScore" to 0L,
                        "gamesPlayed" to 1L,
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }
}
