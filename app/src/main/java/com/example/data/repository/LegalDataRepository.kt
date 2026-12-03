package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.AdminConfig
import com.example.data.model.AppGlobalConfig
import com.example.data.model.AppRole
import com.example.data.model.BacnFavorite
import com.example.data.model.CaseRecord
import com.example.data.model.CaseStatus
import com.example.data.model.DeadlineRecord
import com.example.data.model.LawArticle
import com.example.data.model.LegalConversation
import com.example.data.model.LegalField
import com.example.data.model.LegalMarco
import com.example.data.model.LegalMessage
import com.example.data.model.LegalNote
import com.example.data.model.OfficialNotice
import com.example.data.model.UserAccountProfile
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

    suspend fun fetchMessagesOnce(userId: String, conversationId: String): List<LegalMessage> {
        val path = "users/$userId/conversations/$conversationId/messages"
        return try {
            val uid = requireAuthorizedUid(userId)
            if (conversationId.isBlank()) return emptyList()
            val snapshot = db.collection("users").document(uid)
                .collection("conversations").document(conversationId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .get()
                .await()
            snapshot.toObjects(
                LegalMessage::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            emptyList()
        }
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

    // --- Expedientes Judiciales & Plazos Procesales (Cloud Sync) ---

    suspend fun seedInitialWorkspaceIfNeeded(userId: String) {
        val settingPath = "users/$userId/settings/workspace"
        try {
            val uid = requireAuthorizedUid(userId)
            val settingRef = db.collection("users").document(uid)
                .collection("settings").document("workspace")
            val snap = settingRef.get().await()
            if (snap.exists()) return

            val batch = db.batch()
            batch.set(
                settingRef,
                mapOf(
                    "userId" to uid,
                    "demoSeeded" to true,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )

            ParaguayanLawData.sampleInitialCases(uid).forEach { c ->
                val caseRef = db.collection("users").document(uid)
                    .collection("cases").document(c.id)
                batch.set(
                    caseRef,
                    mapOf(
                        "userId" to uid,
                        "caseNumber" to c.caseNumber.take(80),
                        "title" to c.title.take(240),
                        "court" to c.court.take(160),
                        "secretary" to c.secretary.take(120),
                        "judge" to c.judge.take(120),
                        "clientName" to c.clientName.take(160),
                        "counterpartyName" to c.counterpartyName.take(160),
                        "legalField" to c.legalField.take(60),
                        "status" to c.status.take(60),
                        "encrypted" to c.encrypted,
                        "encryptionHash" to c.encryptionHash.take(128),
                        "notes" to c.notes.take(4000),
                        "documentsCount" to c.documentsCount,
                        "lastUpdatedMillis" to c.lastUpdatedMillis,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            ParaguayanLawData.sampleInitialDeadlines(uid).forEach { d ->
                val dlRef = db.collection("users").document(uid)
                    .collection("deadlines").document(d.id)
                batch.set(
                    dlRef,
                    mapOf(
                        "userId" to uid,
                        "caseId" to d.caseId.take(128),
                        "caseTitle" to d.caseTitle.take(240),
                        "title" to d.title.take(200),
                        "description" to d.description.take(2000),
                        "dueDateMillis" to d.dueDateMillis,
                        "businessDaysRemaining" to d.businessDaysRemaining,
                        "fatal" to d.fatal,
                        "completed" to d.completed,
                        "reminderHour" to d.reminderHour,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, settingPath)
        }
    }

    fun observeCases(userId: String): Flow<List<CaseRecord>> =
        db.collection("users").document(userId).collection("cases")
            .orderBy("lastUpdatedMillis", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    CaseRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    suspend fun createCase(
        userId: String,
        caseNumber: String,
        title: String,
        court: String,
        secretary: String,
        judge: String,
        clientName: String,
        counterpartyName: String,
        legalField: LegalField,
        status: CaseStatus,
        encryptionHash: String,
        notes: String
    ): Result<String> {
        var path = "users/$userId/cases"
        return try {
            val uid = requireAuthorizedUid(userId)
            val docRef = db.collection("users").document(uid).collection("cases").document()
            path = docRef.path

            val now = System.currentTimeMillis()
            val payload = mapOf(
                "userId" to uid,
                "caseNumber" to caseNumber.trim().ifBlank { "N° 1/2026" }.take(80),
                "title" to title.trim().ifBlank { "Expediente sin carátula" }.take(240),
                "court" to court.trim().ifBlank { "Juzgado de Primera Instancia - Capital" }.take(160),
                "secretary" to secretary.trim().ifBlank { "Secretaría N° 1" }.take(120),
                "judge" to judge.trim().ifBlank { "Dr. Juez Letrado" }.take(120),
                "clientName" to clientName.trim().ifBlank { "Cliente" }.take(160),
                "counterpartyName" to counterpartyName.trim().ifBlank { "A Determinar" }.take(160),
                "legalField" to legalField.name,
                "status" to status.name,
                "encrypted" to true,
                "encryptionHash" to encryptionHash.take(128),
                "notes" to notes.trim().take(4000),
                "documentsCount" to 1,
                "lastUpdatedMillis" to now,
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

    suspend fun deleteCase(userId: String, caseId: String): Result<Unit> {
        var path = "users/$userId/cases/$caseId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(caseId.isNotBlank()) { "caseId requerido" }
            val docRef = db.collection("users").document(uid).collection("cases").document(caseId)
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

    fun observeDeadlines(userId: String): Flow<List<DeadlineRecord>> =
        db.collection("users").document(userId).collection("deadlines")
            .orderBy("dueDateMillis", Query.Direction.ASCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DeadlineRecord::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    suspend fun createDeadline(
        userId: String,
        caseId: String,
        caseTitle: String,
        title: String,
        description: String,
        dueDateMillis: Long,
        businessDaysRemaining: Int,
        fatal: Boolean
    ): Result<String> {
        var path = "users/$userId/deadlines"
        return try {
            val uid = requireAuthorizedUid(userId)
            val docRef = db.collection("users").document(uid).collection("deadlines").document()
            path = docRef.path

            val safeDays = businessDaysRemaining.coerceIn(0, 3650)
            val payload = mapOf(
                "userId" to uid,
                "caseId" to caseId.ifBlank { "custom-case" }.take(128),
                "caseTitle" to caseTitle.trim().ifBlank { "Expediente General" }.take(240),
                "title" to title.trim().ifBlank { "Actuación Judicial" }.take(200),
                "description" to description.trim().take(2000),
                "dueDateMillis" to dueDateMillis.coerceAtLeast(0L),
                "businessDaysRemaining" to safeDays,
                "fatal" to fatal,
                "completed" to false,
                "reminderHour" to 9,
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

    suspend fun toggleDeadlineCompleted(userId: String, deadline: DeadlineRecord): Result<Unit> {
        var path = "users/$userId/deadlines/${deadline.id}"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(deadline.id.isNotBlank()) { "deadlineId requerido" }
            val docRef = db.collection("users").document(uid).collection("deadlines").document(deadline.id)
            path = docRef.path
            docRef.update(
                mapOf(
                    "completed" to !deadline.completed,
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

    suspend fun deleteDeadline(userId: String, deadlineId: String): Result<Unit> {
        var path = "users/$userId/deadlines/$deadlineId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(deadlineId.isNotBlank()) { "deadlineId requerido" }
            val docRef = db.collection("users").document(uid).collection("deadlines").document(deadlineId)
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

    fun getAllLaws(): List<LawArticle> = ParaguayanLawData.paraguayanLaws

    fun searchLaws(query: String, field: LegalField?): List<LawArticle> {
        return ParaguayanLawData.paraguayanLaws.filter { law ->
            val matchesField = field == null || law.field == field
            val matchesQuery = if (query.isBlank()) {
                true
            } else {
                law.title.contains(query, ignoreCase = true) ||
                    law.articleNumber.contains(query, ignoreCase = true) ||
                    law.codeName.contains(query, ignoreCase = true) ||
                    law.content.contains(query, ignoreCase = true) ||
                    (law.jurisprudenceQuote?.contains(query, ignoreCase = true) == true)
            }
            matchesField && matchesQuery
        }
    }

    // --- BACN Favorites (User Profile Bookmarks) ---

    fun observeBacnFavorites(userId: String): Flow<List<BacnFavorite>> =
        db.collection("users").document(userId)
            .collection("bacnFavorites")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    BacnFavorite::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }

    suspend fun addBacnFavorite(
        userId: String,
        title: String,
        url: String,
        lawCodeOrArticle: String,
        category: String
    ): Result<String> {
        var path = "users/$userId/bacnFavorites"
        return try {
            val uid = requireAuthorizedUid(userId)
            val safeUrl = url.trim().take(500)
            require(safeUrl.startsWith("http://") || safeUrl.startsWith("https://")) {
                "El enlace debe comenzar con http:// o https://"
            }
            val safeTitle = title.trim().ifBlank { "Ley BACN" }.take(200)
            val safeCode = lawCodeOrArticle.trim().take(80)
            val safeCategory = category.trim().ifBlank { "BACN" }.take(60)

            val docRef = db.collection("users").document(uid)
                .collection("bacnFavorites").document()
            path = docRef.path

            val payload = mapOf(
                "userId" to uid,
                "title" to safeTitle,
                "url" to safeUrl,
                "lawCodeOrArticle" to safeCode,
                "category" to safeCategory,
                "createdAt" to FieldValue.serverTimestamp()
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

    suspend fun removeBacnFavorite(userId: String, favoriteId: String): Result<Unit> {
        var path = "users/$userId/bacnFavorites/$favoriteId"
        return try {
            val uid = requireAuthorizedUid(userId)
            require(favoriteId.isNotBlank()) { "favoriteId requerido" }
            val docRef = db.collection("users").document(uid)
                .collection("bacnFavorites").document(favoriteId)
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

    // --- User Accounts, Roles & Admin Global Configuration ---

    suspend fun syncUserAccountOnSignIn(
        userId: String,
        email: String,
        displayName: String,
        isVerifiedAdmin: Boolean
    ) {
        val path = "userAccounts/$userId"
        try {
            val uid = requireAuthorizedUid(userId)
            val docRef = db.collection("userAccounts").document(uid)
            val snap = docRef.get().await()
            val safeEmail = email.trim().take(200)
            val safeName = displayName.trim().ifBlank {
                if (isVerifiedAdmin) AdminConfig.ADMIN_NAME else "Profesional"
            }.take(160)

            if (!snap.exists()) {
                val initialRole = if (isVerifiedAdmin) AppRole.ADMIN.name else AppRole.ABOGADO.name
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "email" to safeEmail,
                        "displayName" to safeName,
                        "role" to initialRole,
                        "active" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val updates = if (isVerifiedAdmin) {
                    mapOf(
                        "displayName" to safeName,
                        "role" to AppRole.ADMIN.name,
                        "active" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                } else {
                    mapOf(
                        "displayName" to safeName,
                        "email" to safeEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                }
                docRef.update(updates).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
        }
    }

    fun observeAllUserAccounts(): Flow<List<UserAccountProfile>> =
        db.collection("userAccounts")
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    UserAccountProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }

    suspend fun updateUserAccount(
        targetUserId: String,
        displayName: String,
        role: AppRole,
        active: Boolean
    ): Result<Unit> {
        var path = "userAccounts/$targetUserId"
        return try {
            requireVerifiedAdminEmail()
            require(targetUserId.isNotBlank()) { "targetUserId requerido" }
            val docRef = db.collection("userAccounts").document(targetUserId)
            path = docRef.path
            docRef.update(
                mapOf(
                    "displayName" to displayName.trim().ifBlank { "Usuario" }.take(160),
                    "role" to role.name,
                    "active" to active,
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

    fun observeAppGlobalConfig(): Flow<AppGlobalConfig> =
        db.collection("appConfig").document("general")
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) {
                    AppGlobalConfig()
                } else {
                    snapshot.toObject(
                        AppGlobalConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: AppGlobalConfig()
                }
            }

    suspend fun saveAppGlobalConfig(
        welcomeHeadline: String,
        bacnBaseUrl: String,
        supportEmail: String,
        maintenanceNotice: String
    ): Result<Unit> {
        val path = "appConfig/general"
        return try {
            val adminEmail = requireVerifiedAdminEmail()
            val safeHeadline = welcomeHeadline.trim()
                .ifBlank { "Asistente Jurídico Especializado en Normativa Paraguaya" }
                .take(240)
            val safeBacnUrl = bacnBaseUrl.trim()
                .ifBlank { "https://www.bacn.gov.py/leyes-paraguayas" }
                .take(500)
            val safeSupport = supportEmail.trim()
                .ifBlank { LegalMarco.CONTACT_EMAIL }
                .take(160)
            val safeNotice = maintenanceNotice.trim().take(500)

            db.collection("appConfig").document("general")
                .set(
                    mapOf(
                        "welcomeHeadline" to safeHeadline,
                        "bacnBaseUrl" to safeBacnUrl,
                        "supportEmail" to safeSupport,
                        "maintenanceNotice" to safeNotice,
                        "updatedByEmail" to adminEmail,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
