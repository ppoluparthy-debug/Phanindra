package com.example.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class StudioRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth
) {
    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("Please sign in with Google to sync your engineering workspace.")
        check(uid == expectedUserId) { "Signed-in account changed. Please refresh and try again." }
        return uid
    }

    private fun userDocRef(userId: String) = db.collection("users").document(userId)
    private fun projectsRef(userId: String) = userDocRef(userId).collection("projects")
    private fun progressRef(userId: String) = userDocRef(userId).collection("lesson_progress")

    fun observeProfile(userId: String): Flow<StudentProfile?> =
        userDocRef(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        StudentProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else null
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(fsError ?: error, OperationType.GET, "users/$userId")
                }
                throw error
            }

    fun observeProjects(userId: String): Flow<List<EngineeringProject>> =
        projectsRef(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    EngineeringProject::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(
                        fsError ?: error,
                        OperationType.LIST,
                        "users/$userId/projects"
                    )
                }
                throw error
            }

    fun observeLessonProgress(userId: String): Flow<Map<String, Boolean>> =
        progressRef(userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    LessonProgress::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).associate { it.id to it.completed }
            }
            .catch { error ->
                val fsError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (fsError == null && error is CancellationException) throw error
                if (auth.currentUser?.uid == userId) {
                    handleFirestoreError(
                        fsError ?: error,
                        OperationType.LIST,
                        "users/$userId/lesson_progress"
                    )
                }
                throw error
            }

    suspend fun ensureProfile(userId: String, defaultDisplayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = userDocRef(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to defaultDisplayName.trim().ifBlank { "Engineering Student" }.take(80),
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveProject(
        userId: String,
        existingProjectId: String?,
        draft: ProjectDraft
    ): Result<String> {
        var path = "users/$userId/projects"
        return try {
            val uid = requireUserId(userId)
            val cleanTitle = draft.title.trim().ifBlank { "Untitled project" }.take(120)
            val cleanVehicle = if (draft.vehicle in EngineeringData.vehicleNames) {
                draft.vehicle
            } else {
                EngineeringData.DEFAULT_VEHICLE
            }
            val cleanPart = draft.part.trim().ifBlank {
                EngineeringData.partsFor(cleanVehicle).first()
            }.take(80)
            val cleanMaterial = draft.material.trim().take(120)
            val cleanDimensions = draft.dimensions.trim().take(120)
            val cleanNotes = draft.notes.trim().take(4000)
            val cleanChecklist = draft.checklistCompleted.coerceIn(0, 7)
            val cleanProcess = draft.manufacturingProcess.trim().ifBlank { ManufacturingData.DEFAULT_PROCESS }.take(80)
            val cleanTolerance = draft.toleranceGrade.trim().ifBlank { ManufacturingData.DEFAULT_TOLERANCE }.take(40)
            val cleanFinish = draft.surfaceFinish.trim().ifBlank { ManufacturingData.DEFAULT_FINISH }.take(60)
            val cleanProfile = draft.partProfile.trim().ifBlank { ManufacturingData.DEFAULT_PROFILE }.take(40)
            val cleanBatch = draft.batchQuantity.coerceIn(1, 100000)

            if (existingProjectId.isNullOrBlank()) {
                val docRef = projectsRef(uid).document()
                path = docRef.path
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "title" to cleanTitle,
                        "vehicle" to cleanVehicle,
                        "part" to cleanPart,
                        "material" to cleanMaterial,
                        "dimensions" to cleanDimensions,
                        "notes" to cleanNotes,
                        "checklistCompleted" to cleanChecklist,
                        "manufacturingProcess" to cleanProcess,
                        "toleranceGrade" to cleanTolerance,
                        "surfaceFinish" to cleanFinish,
                        "partProfile" to cleanProfile,
                        "batchQuantity" to cleanBatch,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(docRef.id)
            } else {
                val docRef = projectsRef(uid).document(existingProjectId)
                path = docRef.path
                docRef.update(
                    mapOf(
                        "title" to cleanTitle,
                        "vehicle" to cleanVehicle,
                        "part" to cleanPart,
                        "material" to cleanMaterial,
                        "dimensions" to cleanDimensions,
                        "notes" to cleanNotes,
                        "checklistCompleted" to cleanChecklist,
                        "manufacturingProcess" to cleanProcess,
                        "toleranceGrade" to cleanTolerance,
                        "surfaceFinish" to cleanFinish,
                        "partProfile" to cleanProfile,
                        "batchQuantity" to cleanBatch,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                Result.success(existingProjectId)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteProject(userId: String, projectId: String): Result<Unit> {
        val path = "users/$userId/projects/$projectId"
        return try {
            val uid = requireUserId(userId)
            require(projectId.isNotBlank()) { "Project ID cannot be blank." }
            projectsRef(uid).document(projectId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    suspend fun setLessonCompleted(
        userId: String,
        lessonId: String,
        completed: Boolean
    ): Result<Unit> {
        val path = "users/$userId/lesson_progress/$lessonId"
        return try {
            val uid = requireUserId(userId)
            require(lessonId.isNotBlank()) { "Lesson ID cannot be blank." }
            val docRef = progressRef(uid).document(lessonId)
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "completed" to completed,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }
}
