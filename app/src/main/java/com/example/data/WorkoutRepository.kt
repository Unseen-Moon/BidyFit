package com.example.data

import com.example.core.OperationType
import com.example.core.handleFirestoreError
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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class WorkoutRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth,
) {
    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: error("Please sign in with Google to save your progress.")
        check(uid == expectedUserId) { "Active account changed; refusing cross-user access." }
        return uid
    }

    fun observeProfile(userId: String): Flow<UserProfile?> =
        db.collection("users").document(userId)
            .snapshots()
            .map { snapshot ->
                if (!snapshot.exists()) null
                else snapshot.toObject(
                    UserProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logIfStillSignedIn(error, userId, OperationType.GET, "users/$userId")
                throw error
            }

    fun observeWorkoutLogs(userId: String): Flow<List<WorkoutLog>> =
        db.collection("users").document(userId).collection("workouts")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    WorkoutLog::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logIfStillSignedIn(error, userId, OperationType.LIST, "users/$userId/workouts")
                throw error
            }

    fun observePlans(userId: String): Flow<List<WorkoutPlan>> =
        db.collection("users").document(userId).collection("plans")
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    WorkoutPlan::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
            }
            .catch { error ->
                logIfStillSignedIn(error, userId, OperationType.LIST, "users/$userId/plans")
                throw error
            }

    suspend fun ensureProfileExists(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "fitnessLevel" to FitnessLevel.INTERMEDIATE.key,
                        "primaryGoal" to TrainingGoal.STRENGTH.key,
                        "weeklyGoalDays" to 4L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun updateProfile(
        userId: String,
        displayName: String,
        fitnessLevel: FitnessLevel,
        primaryGoal: TrainingGoal,
        weeklyGoalDays: Int,
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val safeName = displayName.trim().ifBlank { "Athlete" }.take(80)
            val safeDays = weeklyGoalDays.coerceIn(1, 7).toLong()
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            if (!existing.exists()) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to safeName,
                        "fitnessLevel" to fitnessLevel.key,
                        "primaryGoal" to primaryGoal.key,
                        "weeklyGoalDays" to safeDays,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "displayName" to safeName,
                        "fitnessLevel" to fitnessLevel.key,
                        "primaryGoal" to primaryGoal.key,
                        "weeklyGoalDays" to safeDays,
                        "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun logWorkout(
        userId: String,
        title: String,
        focusArea: String,
        durationSeconds: Int,
        exercisesCompleted: Int,
        estimatedCalories: Int,
        effortRating: EffortRating,
        coachNote: String?,
    ): Result<Unit> {
        var docPath = "users/$userId/workouts"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("workouts").document()
            docPath = docRef.path
            val trimmedNote = coachNote?.trim()?.take(500).takeIf { !it.isNullOrBlank() }
            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "title" to title.trim().ifBlank { "Bodyweight Session" }.take(100),
                "focusArea" to focusArea.trim().ifBlank { "Full Body" }.take(40),
                "durationSeconds" to durationSeconds.coerceIn(10, 14400).toLong(),
                "exercisesCompleted" to exercisesCompleted.coerceIn(1, 100).toLong(),
                "estimatedCalories" to estimatedCalories.coerceIn(0, 3000).toLong(),
                "effortRating" to effortRating.key,
                "coachNote" to trimmedNote,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
            ).filterValues { it != null }
            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteWorkoutLog(userId: String, workoutId: String): Result<Unit> {
        val docPath = "users/$userId/workouts/$workoutId"
        return try {
            val uid = requireUserId(userId)
            require(workoutId.isNotBlank()) { "Workout ID cannot be blank" }
            db.collection("users").document(uid).collection("workouts").document(workoutId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun savePlan(
        userId: String,
        blueprint: WorkoutSessionBlueprint,
    ): Result<String> {
        var docPath = "users/$userId/plans"
        return try {
            val uid = requireUserId(userId)
            require(blueprint.exercises.isNotEmpty()) { "Plan must include at least one exercise" }
            val docRef = db.collection("users").document(uid).collection("plans").document()
            docPath = docRef.path
            val exercisesPayload = blueprint.exercises.take(25).map { ex ->
                mapOf(
                    "name" to ex.name.trim().ifBlank { "Exercise" }.take(80),
                    "durationSeconds" to ex.durationSeconds.coerceIn(10, 600).toLong(),
                    "reps" to ex.reps.coerceIn(0, 200).toLong(),
                    "restSeconds" to ex.restSeconds.coerceIn(5, 180).toLong(),
                    "timed" to ex.timed,
                    "formCue" to ex.formCue.trim().take(300),
                    "easierMod" to ex.easierMod.trim().take(240),
                )
            }
            val payload = mapOf(
                "userId" to uid,
                "title" to blueprint.title.trim().ifBlank { "Coach Plan" }.take(100),
                "summary" to blueprint.summary.trim().ifBlank { "Personalized bodyweight session." }.take(300),
                "focusArea" to blueprint.focusArea.trim().ifBlank { "Full Body" }.take(40),
                "level" to blueprint.level.key,
                "estimatedMinutes" to blueprint.estimatedMinutes.coerceIn(3, 120).toLong(),
                "exercises" to exercisesPayload,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp(),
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

    suspend fun deletePlan(userId: String, planId: String): Result<Unit> {
        val docPath = "users/$userId/plans/$planId"
        return try {
            val uid = requireUserId(userId)
            require(planId.isNotBlank()) { "Plan ID cannot be blank" }
            db.collection("users").document(uid).collection("plans").document(planId)
                .delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun logIfStillSignedIn(
        error: Throwable,
        expectedUserId: String,
        operationType: OperationType,
        path: String,
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val toLog = firestoreError ?: (error as? Exception) ?: return
        if (auth.currentUser?.uid == expectedUserId) {
            handleFirestoreError(toLog, operationType, path)
        }
    }
}
