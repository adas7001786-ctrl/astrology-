package com.example.firebase

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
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

class AstroRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google before accessing cloud records.")
    }

    private fun cleanMap(vararg pairs: Pair<String, Any?>): Map<String, Any> {
        val result = linkedMapOf<String, Any>()
        for ((key, value) in pairs) {
            if (value != null) {
                result[key] = value
            }
        }
        return result
    }

    fun observeUserProfile(): Flow<UserProfile?> = flow {
        val uid = requireUserId()
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snap ->
                    snap.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val exceptionToLog = firestoreError ?: (error as? Exception)
                    if (exceptionToLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(exceptionToLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureUserProfile(defaultZodiac: String = "Aries"): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val snap = docRef.get().await()
            if (!snap.exists()) {
                val safeName = (user?.displayName?.takeIf { it.isNotBlank() } ?: "Cosmic Seeker").take(80)
                val safeEmail = user?.email?.takeIf { it.isNotBlank() }?.take(120)
                val payload = cleanMap(
                    "userId" to uid,
                    "displayName" to safeName,
                    "email" to safeEmail,
                    "zodiacSign" to defaultZodiac.take(30),
                    "dailyHoroscopeEnabled" to true,
                    "retrogradeAlertsEnabled" to true,
                    "moonPhaseAlertsEnabled" to true,
                    "transitAlertsEnabled" to true,
                    "preferredHour" to 7,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProfilePreferences(
        zodiacSign: String? = null,
        moonSign: String? = null,
        activeChartId: String? = null,
        dailyHoroscopeEnabled: Boolean? = null,
        retrogradeAlertsEnabled: Boolean? = null,
        moonPhaseAlertsEnabled: Boolean? = null,
        transitAlertsEnabled: Boolean? = null,
        preferredHour: Int? = null
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val updates = cleanMap(
                "zodiacSign" to zodiacSign?.trim()?.takeIf { it.isNotEmpty() }?.take(30),
                "moonSign" to moonSign?.trim()?.takeIf { it.isNotEmpty() }?.take(30),
                "activeChartId" to activeChartId?.trim()?.takeIf { it.isNotEmpty() }?.take(128),
                "dailyHoroscopeEnabled" to dailyHoroscopeEnabled,
                "retrogradeAlertsEnabled" to retrogradeAlertsEnabled,
                "moonPhaseAlertsEnabled" to moonPhaseAlertsEnabled,
                "transitAlertsEnabled" to transitAlertsEnabled,
                "preferredHour" to preferredHour?.coerceIn(0, 23),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    fun observeCharts(): Flow<List<KundaliChart>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/charts"
        emitAll(
            db.collection("users").document(uid).collection("charts")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(KundaliChart::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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

    suspend fun saveChart(chart: KundaliChart): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/charts"
        return try {
            val uid = requireUserId()
            val safeName = chart.name.trim().ifBlank { "My Kundali" }.take(80)
            val safePlace = chart.birthPlace.trim().ifBlank { "New Delhi, India" }.take(120)
            val safeGender = chart.gender.trim().take(24)
            val safeAyanamsha = chart.ayanamsha.trim().ifBlank { "Lahiri" }.take(40)
            val safeNotes = chart.notes?.trim()?.takeIf { it.isNotEmpty() }?.take(500)

            val collection = db.collection("users").document(uid).collection("charts")
            if (chart.id.isBlank()) {
                val docRef = collection.document()
                docPath = docRef.path
                val payload = cleanMap(
                    "userId" to uid,
                    "name" to safeName,
                    "birthYear" to chart.birthYear.coerceIn(1900L, 2100L).toInt(),
                    "birthMonth" to chart.birthMonth.coerceIn(1L, 12L).toInt(),
                    "birthDay" to chart.birthDay.coerceIn(1L, 31L).toInt(),
                    "birthHour" to chart.birthHour.coerceIn(0L, 23L).toInt(),
                    "birthMinute" to chart.birthMinute.coerceIn(0L, 59L).toInt(),
                    "birthPlace" to safePlace,
                    "latitude" to chart.latitude.coerceIn(-90.0, 90.0),
                    "longitude" to chart.longitude.coerceIn(-180.0, 180.0),
                    "timezoneOffsetHours" to chart.timezoneOffsetHours.coerceIn(-12.0, 14.0),
                    "gender" to safeGender,
                    "ayanamsha" to safeAyanamsha,
                    "notes" to safeNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
                Result.success(docRef.id)
            } else {
                val docRef = collection.document(chart.id)
                docPath = docRef.path
                val updates = cleanMap(
                    "name" to safeName,
                    "birthYear" to chart.birthYear.coerceIn(1900L, 2100L).toInt(),
                    "birthMonth" to chart.birthMonth.coerceIn(1L, 12L).toInt(),
                    "birthDay" to chart.birthDay.coerceIn(1L, 31L).toInt(),
                    "birthHour" to chart.birthHour.coerceIn(0L, 23L).toInt(),
                    "birthMinute" to chart.birthMinute.coerceIn(0L, 59L).toInt(),
                    "birthPlace" to safePlace,
                    "latitude" to chart.latitude.coerceIn(-90.0, 90.0),
                    "longitude" to chart.longitude.coerceIn(-180.0, 180.0),
                    "timezoneOffsetHours" to chart.timezoneOffsetHours.coerceIn(-12.0, 14.0),
                    "gender" to safeGender,
                    "ayanamsha" to safeAyanamsha,
                    "notes" to safeNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.update(updates).await()
                Result.success(chart.id)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteChart(chartId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/charts/$chartId"
        return try {
            val uid = requireUserId()
            require(chartId.isNotBlank()) { "Chart ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("charts").document(chartId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeChatMessages(): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/chats"
        emitAll(
            db.collection("users").document(uid).collection("chats")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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

    suspend fun addChatMessage(
        chartId: String,
        role: String,
        text: String,
        topic: String? = null
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chats"
        return try {
            val uid = requireUserId()
            val safeRole = if (role == "assistant") "assistant" else "user"
            val safeText = text.trim().take(8000)
            require(safeText.isNotEmpty()) { "Message text cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("chats").document()
            docPath = docRef.path
            val payload = cleanMap(
                "userId" to uid,
                "chartId" to chartId.take(128),
                "role" to safeRole,
                "text" to safeText,
                "topic" to topic?.trim()?.takeIf { it.isNotEmpty() }?.take(60),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearChatHistory(messages: List<ChatMessage>): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/chats"
        return try {
            val uid = requireUserId()
            val col = db.collection("users").document(uid).collection("chats")
            docPath = col.path
            for (chunk in messages.chunked(400)) {
                val batch = db.batch()
                for (msg in chunk) {
                    if (msg.id.isNotBlank()) {
                        batch.delete(col.document(msg.id))
                    }
                }
                batch.commit().await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeSavedReadings(): Flow<List<SavedReading>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/readings"
        emitAll(
            db.collection("users").document(uid).collection("readings")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snap ->
                    snap.toObjects(SavedReading::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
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

    suspend fun saveReading(
        kind: String,
        title: String,
        summary: String,
        metaTag: String? = null
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/readings"
        return try {
            val uid = requireUserId()
            val allowedKinds = setOf("tarot", "gemstone", "compatibility", "horoscope", "tool")
            val safeKind = if (kind in allowedKinds) kind else "tool"
            val safeTitle = title.trim().ifBlank { "Astrological Insight" }.take(120)
            val safeSummary = summary.trim().take(6000)
            require(safeSummary.isNotEmpty()) { "Reading summary cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("readings").document()
            docPath = docRef.path
            val payload = cleanMap(
                "userId" to uid,
                "kind" to safeKind,
                "title" to safeTitle,
                "summary" to safeSummary,
                "metaTag" to metaTag?.trim()?.takeIf { it.isNotEmpty() }?.take(120),
                "createdAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteReading(readingId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/readings/$readingId"
        return try {
            val uid = requireUserId()
            require(readingId.isNotBlank()) { "Reading ID cannot be blank." }
            val docRef = db.collection("users").document(uid).collection("readings").document(readingId)
            docPath = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }
}
