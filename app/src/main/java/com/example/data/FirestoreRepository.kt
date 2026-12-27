package com.example.data

import android.content.Context
import com.example.R
import com.example.core.OperationType
import com.example.core.handleFirestoreError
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
import java.util.UUID

class FirestoreRepository(private val db: FirebaseFirestore) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private val auth = Firebase.auth

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    private fun settingsDocRef(uid: String) =
        db.collection("users").document(uid).collection("preferences").document("settings")

    private fun conversationsCol(uid: String) =
        db.collection("users").document(uid).collection("conversations")

    private fun messagesCol(uid: String, conversationId: String) =
        conversationsCol(uid).document(conversationId).collection("messages")

    fun observeSettings(): Flow<UserSettings?> = flow {
        val uid = requireUserId()
        val path = "users/$uid/preferences/settings"
        emitAll(
            settingsDocRef(uid).snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(UserSettings::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    } else null
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    suspend fun saveSettings(settings: UserSettings): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/preferences/settings"
        return try {
            val uid = requireUserId()
            val ref = settingsDocRef(uid)
            docPath = ref.path
            val existing = ref.get().await()
            val cleanBooks = settings.selectedShamelaBooks.distinct().take(30)
            val safeLang = settings.languageCode.ifBlank { "en" }.take(12)
            val safeScale = settings.fontScale.coerceIn(0.85, 1.4)
            val safeRate = settings.speechRate.coerceIn(0.5, 2.0)

            if (existing.exists()) {
                ref.update(
                    mapOf(
                        "languageCode" to safeLang,
                        "themeMode" to settings.themeMode,
                        "accentPalette" to settings.accentPalette,
                        "fontScale" to safeScale,
                        "madhhab" to settings.madhhab,
                        "responseStyle" to settings.responseStyle,
                        "includeArabicSources" to settings.includeArabicSources,
                        "streamingEnabled" to settings.streamingEnabled,
                        "autoSpeakReplies" to settings.autoSpeakReplies,
                        "speechRate" to safeRate,
                        "selectedShamelaBooks" to cleanBooks,
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                ref.set(
                    mapOf(
                        "userId" to uid,
                        "languageCode" to safeLang,
                        "themeMode" to settings.themeMode,
                        "accentPalette" to settings.accentPalette,
                        "fontScale" to safeScale,
                        "madhhab" to settings.madhhab,
                        "responseStyle" to settings.responseStyle,
                        "includeArabicSources" to settings.includeArabicSources,
                        "streamingEnabled" to settings.streamingEnabled,
                        "autoSpeakReplies" to settings.autoSpeakReplies,
                        "speechRate" to safeRate,
                        "selectedShamelaBooks" to cleanBooks,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    fun observeConversations(): Flow<List<Conversation>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/conversations"
        emitAll(
            conversationsCol(uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(100)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMessages(conversationId: String): Flow<List<ChatMessage>> = flow {
        val uid = requireUserId()
        val path = "users/$uid/conversations/$conversationId/messages"
        emitAll(
            messagesCol(uid, conversationId)
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .limit(200)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val fsError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsError == null && error is CancellationException) throw error
                    val toLog = fsError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun createConversation(
        title: String,
        category: String = "General",
        preview: String = ""
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations"
        return try {
            val uid = requireUserId()
            val id = "conv_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = conversationsCol(uid).document(id)
            docPath = ref.path
            val safeTitle = title.trim().ifEmpty { "New Question" }.take(120)
            val safeCat = category.trim().take(40)
            val safePreview = preview.trim().take(240)
            ref.set(
                mapOf(
                    "userId" to uid,
                    "title" to safeTitle,
                    "category" to safeCat,
                    "messageCount" to 0L,
                    "lastMessagePreview" to safePreview,
                    "pinnedFlag" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun addMessage(
        conversationId: String,
        role: MessageRole,
        text: String,
        attachedImageFlag: Boolean = false,
        sources: List<String> = emptyList(),
        modelUsed: String = ""
    ): Result<String> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations/$conversationId/messages"
        return try {
            val uid = requireUserId()
            val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val ref = messagesCol(uid, conversationId).document(msgId)
            docPath = ref.path
            val safeText = text.trim().ifEmpty { " " }.take(24000)
            val safeSources = sources.distinct().take(15).map { it.take(120) }
            val safeModel = modelUsed.take(80)

            ref.set(
                mapOf(
                    "userId" to uid,
                    "conversationId" to conversationId,
                    "role" to role.id,
                    "text" to safeText,
                    "attachedImageFlag" to attachedImageFlag,
                    "sources" to safeSources,
                    "bookmarkedFlag" to false,
                    "modelUsed" to safeModel,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()

            val convRef = conversationsCol(uid).document(conversationId)
            convRef.update(
                mapOf(
                    "messageCount" to FieldValue.increment(1L),
                    "lastMessagePreview" to safeText.replace("\n", " ").take(240),
                    "updatedAt" to FieldValue.serverTimestamp(),
                )
            ).await()
            Result.success(msgId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun toggleMessageBookmark(
        conversationId: String,
        messageId: String,
        bookmarked: Boolean
    ): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations/$conversationId/messages/$messageId"
        return try {
            val uid = requireUserId()
            val ref = messagesCol(uid, conversationId).document(messageId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "bookmarkedFlag" to bookmarked,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun togglePinConversation(conversationId: String, pinned: Boolean): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            val ref = conversationsCol(uid).document(conversationId)
            docPath = ref.path
            ref.update(
                mapOf(
                    "pinnedFlag" to pinned,
                    "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun deleteConversation(conversationId: String): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations/$conversationId"
        return try {
            val uid = requireUserId()
            val msgs = messagesCol(uid, conversationId).get().await()
            val batch = db.batch()
            for (doc in msgs.documents) {
                batch.delete(doc.reference)
            }
            val convRef = conversationsCol(uid).document(conversationId)
            docPath = convRef.path
            batch.delete(convRef)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun clearAllConversations(): Result<Unit> {
        var docPath = "users/${auth.currentUser?.uid ?: "unauth"}/conversations"
        return try {
            val uid = requireUserId()
            val convs = conversationsCol(uid).get().await()
            for (conv in convs.documents) {
                deleteConversation(conv.id)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun fetchBookmarkedMessages(): Result<List<Pair<Conversation, ChatMessage>>> {
        var path = "users/${auth.currentUser?.uid ?: "unauth"}/conversations"
        return try {
            val uid = requireUserId()
            val convsSnap = conversationsCol(uid)
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .await()
            val convs = convsSnap.toObjects(Conversation::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            val result = mutableListOf<Pair<Conversation, ChatMessage>>()
            for (conv in convs) {
                path = "users/$uid/conversations/${conv.id}/messages"
                val msgsSnap = messagesCol(uid, conv.id)
                    .whereEqualTo("bookmarkedFlag", true)
                    .get()
                    .await()
                val msgs = msgsSnap.toObjects(ChatMessage::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                msgs.forEach { msg -> result.add(conv to msg) }
            }
            Result.success(result.sortedByDescending { it.second.createdAt?.seconds ?: 0L })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, path)
            Result.failure(e)
        }
    }
}
