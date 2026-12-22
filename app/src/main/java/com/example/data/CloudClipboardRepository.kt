package com.example.data

import android.content.Context
import android.os.Build
import com.example.R
import com.google.firebase.Firebase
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
import java.util.UUID

class CloudClipboardRepository(
    private val db: FirebaseFirestore
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid?.takeIf { it.isNotBlank() }
            ?: throw IllegalStateException("Google Sign-In is required for cloud clipboard sync.")
    }

    fun deviceLabel(): String {
        val raw = "${Build.MANUFACTURER} ${Build.MODEL}".trim()
        return raw.ifBlank { "Android Device" }.take(120)
    }

    fun observeClips(uid: String): Flow<List<ClipboardItem>> = flow {
        require(uid.isNotBlank()) { "Authenticated UID required." }
        val path = "users/$uid/clipboard"
        emitAll(
            db.collection("users").document(uid).collection("clipboard")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        FirestoreClipboardDoc::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .map { it.toUiModel() }
                        .sortedWith(
                            compareByDescending<ClipboardItem> { it.pinned }
                                .thenByDescending { it.updatedAtMs }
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

    suspend fun addClip(text: String, pinned: Boolean = false): Result<Unit> {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return Result.failure(IllegalArgumentException("Clip text cannot be empty."))
        val safeText = trimmed.take(10000)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clipboard"
        return try {
            val uid = requireUserId()
            val clipId = "clip_${UUID.randomUUID().toString().replace("-", "").take(20)}"
            val docRef = db.collection("users").document(uid).collection("clipboard").document(clipId)
            docPath = docRef.path
            val payload = mapOf(
                "userId" to uid,
                "text" to safeText,
                "pinned" to pinned,
                "sourceDevice" to deviceLabel(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun togglePin(clipId: String, pinned: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clipboard/$clipId"
        return try {
            val uid = requireUserId()
            require(clipId.isNotBlank()) { "Clip ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("clipboard").document(clipId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "pinned" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateText(clipId: String, newText: String): Result<Unit> {
        val safeText = newText.trim().take(10000)
        if (safeText.isEmpty()) return Result.failure(IllegalArgumentException("Clip text cannot be empty."))
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clipboard/$clipId"
        return try {
            val uid = requireUserId()
            require(clipId.isNotBlank()) { "Clip ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("clipboard").document(clipId)
            docPath = docRef.path
            docRef.update(
                mapOf(
                    "text" to safeText,
                    "sourceDevice" to deviceLabel(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteClip(clipId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clipboard/$clipId"
        return try {
            val uid = requireUserId()
            require(clipId.isNotBlank()) { "Clip ID must not be blank." }
            val docRef = db.collection("users").document(uid).collection("clipboard").document(clipId)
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

    suspend fun importGuestClips(items: List<GuestClipboardEntity>): Result<Int> {
        if (items.isEmpty()) return Result.success(0)
        var docPath = "users/${auth.currentUser?.uid ?: "unauthenticated"}/clipboard"
        return try {
            val uid = requireUserId()
            val batch = db.batch()
            val col = db.collection("users").document(uid).collection("clipboard")
            var count = 0
            for (item in items.take(40)) {
                val safeText = item.text.trim().take(10000)
                if (safeText.isEmpty()) continue
                val cleanId = item.id.replace(Regex("[^a-zA-Z0-9_-]"), "").take(100)
                    .ifBlank { "imp_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
                val docRef = col.document(cleanId)
                docPath = docRef.path
                val payload = mapOf(
                    "userId" to uid,
                    "text" to safeText,
                    "pinned" to item.pinned,
                    "sourceDevice" to item.sourceDevice.ifBlank { deviceLabel() }.take(120),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(docRef, payload)
                count++
            }
            if (count > 0) batch.commit().await()
            Result.success(count)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }
}
