package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AdminConfig
import com.example.data.model.LegalConversation
import com.example.data.model.LegalMessage
import com.example.data.model.LegalNote
import com.example.data.model.OfficialNotice
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LegalDataRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireAuthorizedUid(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Debe iniciar sesión con Google para operar en la nube.")
        check(uid == expectedUserId) { "La sesión activa cambió; operación cancelada." }
        return uid
    }

    fun observeConversations(userId: String): Flow<List<LegalConversation>> =
        db.collection("users").document(userId).collection("conversations")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LegalConversation::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeMessages(userId: String, conversationId: String): Flow<List<LegalMessage>> =
        db.collection("users").document(userId)
            .collection("conversations").document(conversationId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LegalMessage::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    fun observeLegalNotes(userId: String): Flow<List<LegalNote>> =
        db.collection("users").document(userId).collection("legalNotes")
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LegalNote::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    suspend fun createConversation(
        userId: String,
        title: String,
        topicTag: String,
        initialPreview: String = ""
    ): Result<String> {
        var path = "users/$userId/conversations"
        return try {
            val uid = requireAuthorizedUid(userId)
            val safeTitle = title.trim().ifBlank { "Consulta jurídica" }.take(160)
            val safeTopic = topicTag.trim().ifBlank { "General" }.take(60)
            val safePreview = initialPreview.trim().take(300)

            val docRef = db.collection("users").document(uid)
                .collection("conversations").document()
            path = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "lastMessagePreview" to safePreview,
                "topicTag" to safeTopic,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateConversationPreview(
        userId: String,
        conversationId: String,
        lastMessagePreview: String,
        title: String? = null
    ): Result<Unit> {
        var path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(conversationId.isNotBlank()) { "conversationId requerido" }
            val docRef = db.collection("users").document(uid)
                .collection("conversations").document(conversationId)
            path = docRef.path

            val updates = mutableMapOf<String, Any>(
                "lastMessagePreview" to lastMessagePreview.trim().take(300),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!title.isNullOrBlank()) {
                updates["title"] = title.trim().take(160)
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun addMessage(
        userId: String,
        conversationId: String,
        role: String,
        content: String,
        portalContextUrl: String? = null
    ): Result<String> {
        var path = "users/$userId/conversations/$conversationId/messages"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(conversationId.isNotBlank()) { "conversationId requerido" }
            val safeRole = if (role == "model") "model" else "user"
            val safeContent = content.trim().ifBlank { "Consulta vacía" }.take(20000)
            val safeContextUrl = portalContextUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500)

            val docRef = db.collection("users").document(uid)
                .collection("conversations").document(conversationId)
                .collection("messages").document()
            path = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "role" to safeRole,
                "content" to safeContent,
                "portalContextUrl" to safeContextUrl,
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteConversation(userId: String, conversationId: String): Result<Unit> {
        var path = "users/$userId/conversations/$conversationId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(conversationId.isNotBlank()) { "conversationId requerido" }
            val convRef = db.collection("users").document(uid)
                .collection("conversations").document(conversationId)
            path = convRef.path

            val messagesSnap = convRef.collection("messages").get().await()
            if (!messagesSnap.isEmpty) {
                val chunks = messagesSnap.documents.chunked(400)
                for (chunk in chunks) {
                    val batch = db.batch()
                    chunk.forEach { batch.delete(it.reference) }
                    batch.commit().await()
                }
            }
            convRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun saveLegalNote(
        userId: String,
        title: String,
        content: String,
        category: String,
        sourceReference: String? = null
    ): Result<String> {
        var path = "users/$userId/legalNotes"
        return try {
            val uid = requireAuthorizedUid(userId)
            val safeTitle = title.trim().ifBlank { "Nota jurídica" }.take(160)
            val safeContent = content.trim().ifBlank { "Sin contenido" }.take(20000)
            val safeCategory = category.trim().ifBlank { "Consulta IA" }.take(60)
            val safeSource = sourceReference?.trim()?.takeIf { it.isNotBlank() }?.take(500)

            val docRef = db.collection("users").document(uid)
                .collection("legalNotes").document()
            path = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "content" to safeContent,
                "category" to safeCategory,
                "sourceReference" to safeSource,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLegalNote(
        userId: String,
        noteId: String,
        title: String,
        content: String,
        category: String
    ): Result<Unit> {
        var path = "users/$userId/legalNotes/$noteId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(noteId.isNotBlank()) { "noteId requerido" }
            val safeTitle = title.trim().ifBlank { "Nota jurídica" }.take(160)
            val safeContent = content.trim().ifBlank { "Sin contenido" }.take(20000)
            val safeCategory = category.trim().ifBlank { "Consulta IA" }.take(60)

            val docRef = db.collection("users").document(uid)
                .collection("legalNotes").document(noteId)
            path = docRef.path

            docRef.update(
                mapOf(
                    "title" to safeTitle,
                    "content" to safeContent,
                    "category" to safeCategory,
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

    suspend fun deleteLegalNote(userId: String, noteId: String): Result<Unit> {
        var path = "users/$userId/legalNotes/$noteId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(noteId.isNotBlank()) { "noteId requerido" }
            val docRef = db.collection("users").document(uid)
                .collection("legalNotes").document(noteId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    fun observeOfficialNotices(isAdmin: Boolean): Flow<List<OfficialNotice>> {
        val query = if (isAdmin) {
            db.collection("officialNotices")
        } else {
            db.collection("officialNotices").whereEqualTo("published", true)
        }
        return query.snapshots().map { snapshot ->
            snapshot.toObjects(
                OfficialNotice::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
        }
    }

    private fun requireVerifiedAdminEmail(): String {
        val user = auth.currentUser
            ?: throw IllegalStateException("Debe iniciar sesión con Google.")
        val email = user.email
        check(
            user.isEmailVerified &&
                email.equals(AdminConfig.ADMIN_EMAIL, ignoreCase = true)
        ) {
            "Acceso restringido al administrador autorizado."
        }
        return email!!
    }

    suspend fun createOfficialNotice(
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ): Result<String> {
        var path = "officialNotices"
        return try {
            val adminEmail = requireVerifiedAdminEmail()
            val safeTitle = title.trim().ifBlank { "Comunicado oficial" }.take(160)
            val safeBody = body.trim().ifBlank { "Sin detalle" }.take(2000)
            val safeSource = sourceLabel.trim().ifBlank { "Administración" }.take(80)
            val safeUrl = targetUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500)

            val docRef = db.collection("officialNotices").document()
            path = docRef.path

            val payload = mapOf(
                "title" to safeTitle,
                "body" to safeBody,
                "sourceLabel" to safeSource,
                "targetUrl" to safeUrl,
                "published" to published,
                "createdByEmail" to adminEmail,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateOfficialNotice(
        noticeId: String,
        title: String,
        body: String,
        sourceLabel: String,
        targetUrl: String?,
        published: Boolean
    ): Result<Unit> {
        var path = "officialNotices/$noticeId"
        return try {
            requireVerifiedAdminEmail()
            require(noticeId.isNotBlank()) { "noticeId requerido" }
            val safeTitle = title.trim().ifBlank { "Comunicado oficial" }.take(160)
            val safeBody = body.trim().ifBlank { "Sin detalle" }.take(2000)
            val safeSource = sourceLabel.trim().ifBlank { "Administración" }.take(80)
            val safeUrl = targetUrl?.trim()?.takeIf { it.isNotBlank() }?.take(500)

            val docRef = db.collection("officialNotices").document(noticeId)
            path = docRef.path

            val updates = mutableMapOf<String, Any>(
                "title" to safeTitle,
                "body" to safeBody,
                "sourceLabel" to safeSource,
                "published" to published,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (safeUrl != null) {
                updates["targetUrl"] = safeUrl
            } else {
                updates["targetUrl"] = FieldValue.delete()
            }
            docRef.update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteOfficialNotice(noticeId: String): Result<Unit> {
        var path = "officialNotices/$noticeId"
        return try {
            requireVerifiedAdminEmail()
            require(noticeId.isNotBlank()) { "noticeId requerido" }
            val docRef = db.collection("officialNotices").document(noticeId)
            path = docRef.path
            docRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}
