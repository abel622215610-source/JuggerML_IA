package ui.Data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import ui.Data.Match
import ui.Data.Team
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

/**
 * Requiere: org.jetbrains.kotlinx:kotlinx-coroutines-play-services
 * Estructura: matches/{matchId} -> { teamA, teamB, status, createdAt }
 */
class MatchRepository(
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
) {
    private val matches get() = db.collection("matches")

    /** Crea el partido y devuelve el id del documento generado. */
    suspend fun createMatch(teamA: Team, teamB: Team): Result<String> = try {
        val ref = matches.document()               // id autogenerado
        ref.set(Match(teamA = teamA, teamB = teamB)).await()
        Result.success(ref.id)
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    fun observeMatches(): Flow<Result<List<Match>>> = callbackFlow {
        val registration = matches
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Result.failure(error))
                    return@addSnapshotListener
                }
                val list = snapshot?.toObjects(Match::class.java).orEmpty()
                trySend(Result.success(list))
            }

        awaitClose { registration.remove() }
    }
}
