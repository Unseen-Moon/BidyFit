package com.example.data

import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.UUID

private const val TAG = "CoachAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private val COACH_SYSTEM_INSTRUCTION = content {
    text(
        """
        You are BodyFit, a sharp, biomechanics-savvy bodyweight bodybuilding coach.
        CRITICAL RULE: Recommend STRICTLY zero-equipment bodyweight exercises only. NEVER suggest dumbbells, barbells, kettlebells, resistance bands, cables, pull-up bars, or gym machines.
        Focus on hypertrophy principles without instruments: slow eccentric tempos (3-4s down), bottom pauses, unilateral leverage progressions (archer/decline/pike/single-leg), isometric self-resistance, mind-muscle connection, and proper 30-60s rest timers between sets.
        Keep answers crisp and scannable (3-6 tight bullet points or 2 short paragraphs). Never give medical diagnoses; advise consulting a professional for sharp pain.
        """.trimIndent()
    )
}

class CoachAiRepository {
    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = COACH_SYSTEM_INSTRUCTION,
        )

    private val primaryChatModel by lazy {
        createChatModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val planSchema = Schema.obj(
        properties = mapOf(
            "title" to Schema.string(description = "Punchy workout title under 50 characters"),
            "summary" to Schema.string(description = "One concise coaching summary sentence under 200 characters"),
            "focusArea" to Schema.string(description = "One of: Chest & Arms, Back & Arms, Shoulders, Legs, Core, Full Body"),
            "estimatedMinutes" to Schema.integer(description = "Estimated workout length in minutes (10-60)"),
            "exercises" to Schema.array(
                description = "Ordered zero-equipment bodyweight bodybuilding exercises with clear cues",
                items = Schema.obj(
                    properties = mapOf(
                        "name" to Schema.string(description = "Exercise name (strictly no equipment)"),
                        "durationSeconds" to Schema.integer(description = "Work duration in seconds (30-60)"),
                        "reps" to Schema.integer(description = "Suggested target reps (0 if pure isometric hold)"),
                        "restSeconds" to Schema.integer(description = "Hypertrophy rest timer seconds before next exercise (30-60)"),
                        "timed" to Schema.boolean(description = "True for timed interval exercises"),
                        "formCue" to Schema.string(description = "One crisp tempo/mind-muscle cue"),
                        "easierMod" to Schema.string(description = "Simple lower-leverage regression"),
                    ),
                ),
            ),
        ),
    )

    private fun createPlanConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = planSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = createPlanConfig(ThinkingLevel.LOW),
            systemInstruction = COACH_SYSTEM_INSTRUCTION,
        )
    }

    private val fallbackPlanModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = createPlanConfig(ThinkingLevel.MINIMAL),
            systemInstruction = COACH_SYSTEM_INSTRUCTION,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase()
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model transient error; failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun sendChatMessageStream(
        history: List<Content>,
        userMessage: String,
        onPartialText: (String) -> Unit,
    ): String {
        val fullText = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = history)
            val buffer = StringBuilder()
            chat.sendMessageStream(userMessage).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
        if (fullText.isBlank()) {
            throw IllegalStateException("Coach returned an empty response. Please try again.")
        }
        return fullText
    }

    suspend fun generateQuickFormCue(
        exerciseName: String,
        currentCue: String,
        goal: String,
    ): String {
        val prompt = """
            I'm mid-workout doing "$exerciseName" (goal: $goal).
            Standard cue: "$currentCue".
            Give me ONE fresh, ultra-actionable form adjustment or breathing cue in max 2 short sentences. No preamble.
        """.trimIndent()
        val reply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
        if (reply.isBlank()) {
            throw IllegalStateException("Could not fetch a live coaching tip right now.")
        }
        return reply
    }

    suspend fun generateWorkoutDebrief(
        title: String,
        focusArea: String,
        durationSeconds: Int,
        exercisesCompleted: Int,
        effort: EffortRating,
    ): String {
        val mins = (durationSeconds / 60).coerceAtLeast(1)
        val prompt = """
            I just finished "$title" ($focusArea), $mins minutes, $exercisesCompleted exercises, perceived effort: ${effort.label}.
            Give me a punchy 2-sentence post-workout coach debrief: celebrate one win and suggest one simple recovery or next-session move.
        """.trimIndent()
        val reply = runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) buffer.append(delta)
            }
            buffer.toString().trim()
        }
        if (reply.isBlank()) {
            throw IllegalStateException("Debrief returned empty.")
        }
        return reply
    }

    suspend fun generateWorkoutPlan(
        goal: TrainingGoal,
        level: FitnessLevel,
        durationMinutes: Int,
        notes: String,
    ): WorkoutSessionBlueprint {
        val exerciseCount = when {
            durationMinutes <= 12 -> 5
            durationMinutes <= 22 -> 7
            durationMinutes <= 32 -> 9
            else -> 11
        }
        val extraConstraint = notes.trim().take(200).ifBlank { "Strictly no instruments, dumbbells, bands, or machines — body weight only." }
        val prompt = """
            Create a safe, cohesive zero-equipment bodyweight bodybuilding (hypertrophy) workout plan:
            - Primary goal: ${goal.label}
            - Level: ${level.label}
            - Target duration: $durationMinutes minutes
            - Exercises: exactly $exerciseCount exercises using ONLY the user's body weight (NO dumbbells, barbells, bands, pull-up bars, or gym equipment)
            - Include a 30-50 second restSeconds timer before moving to the next exercise for muscle recovery
            - Constraints/notes: $extraConstraint
            Make every formCue focus on slow eccentric tempo and mind-muscle tension, and every easierMod a simpler bodyweight leverage option.
        """.trimIndent()

        val jsonText = runWithFallback(primaryPlanModel, fallbackPlanModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        if (jsonText.isBlank()) {
            throw IllegalStateException("Coach returned an empty workout plan.")
        }
        return parsePlanJson(jsonText, level, goal, durationMinutes)
    }

    private fun parsePlanJson(
        jsonString: String,
        level: FitnessLevel,
        goal: TrainingGoal,
        targetMinutes: Int,
    ): WorkoutSessionBlueprint {
        val json = JSONObject(jsonString)
        val title = json.optString("title", "${goal.label} Session").trim().take(100)
        val summary = json.optString(
            "summary",
            "Custom bodyweight workout tailored for ${level.label.lowercase()} training."
        ).trim().take(300)
        val focusArea = json.optString("focusArea", goal.label).trim().take(40)
        val estimatedMinutes = json.optInt("estimatedMinutes", targetMinutes).coerceIn(5, 120)
        val arr = json.getJSONArray("exercises")
        val exercises = buildList {
            for (i in 0 until arr.length().coerceAtMost(20)) {
                val obj = arr.getJSONObject(i)
                add(
                    ExerciseItem(
                        name = obj.optString("name", "Bodyweight Move").trim().take(80),
                        durationSeconds = obj.optInt("durationSeconds", 40).coerceIn(15, 120),
                        reps = obj.optInt("reps", 0).coerceIn(0, 100),
                        restSeconds = obj.optInt("restSeconds", 15).coerceIn(5, 90),
                        timed = obj.optBoolean("timed", true),
                        formCue = obj.optString("formCue", "Keep core braced and breathe steadily.").trim().take(300),
                        easierMod = obj.optString("easierMod", "Slow the tempo and shorten range of motion.").trim().take(240),
                    )
                )
            }
        }
        if (exercises.isEmpty()) {
            throw IllegalStateException("Generated plan contained no exercises.")
        }
        return WorkoutSessionBlueprint(
            id = "ai_${UUID.randomUUID()}",
            title = title,
            summary = summary,
            focusArea = focusArea,
            level = level,
            estimatedMinutes = estimatedMinutes,
            exercises = exercises,
            fromSavedPlan = false,
        )
    }
}
