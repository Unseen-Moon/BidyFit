package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class FitnessLevel(val key: String, val label: String) {
    BEGINNER("beginner", "Beginner"),
    INTERMEDIATE("intermediate", "Intermediate"),
    ADVANCED("advanced", "Advanced");

    companion object {
        fun fromKey(raw: String?): FitnessLevel =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: INTERMEDIATE
    }
}

enum class TrainingGoal(val key: String, val label: String) {
    STRENGTH("strength", "Strength"),
    ENDURANCE("endurance", "Endurance"),
    MOBILITY("mobility", "Mobility"),
    FAT_BURN("fat_burn", "Fat Burn"),
    CORE("core", "Core");

    companion object {
        fun fromKey(raw: String?): TrainingGoal =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: STRENGTH
    }
}

enum class EffortRating(val key: String, val label: String) {
    EASY("easy", "Easy"),
    SOLID("solid", "Solid"),
    TOUGH("tough", "Tough"),
    BRUTAL("brutal", "Brutal");

    companion object {
        fun fromKey(raw: String?): EffortRating =
            entries.firstOrNull { it.key.equals(raw, ignoreCase = true) } ?: SOLID
    }
}

@Keep
@IgnoreExtraProperties
data class ExerciseItem(
    val name: String = "",
    val durationSeconds: Int = 40,
    val reps: Int = 0,
    val restSeconds: Int = 15,
    val timed: Boolean = true,
    val formCue: String = "",
    val easierMod: String = "",
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Athlete",
    val fitnessLevel: String = FitnessLevel.INTERMEDIATE.key,
    val primaryGoal: String = TrainingGoal.STRENGTH.key,
    val weeklyGoalDays: Long = 4L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WorkoutLog(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val focusArea: String = "Full Body",
    val durationSeconds: Long = 0L,
    val exercisesCompleted: Long = 0L,
    val estimatedCalories: Long = 0L,
    val effortRating: String = EffortRating.SOLID.key,
    val coachNote: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class WorkoutPlan(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val summary: String = "",
    val focusArea: String = "Full Body",
    val level: String = FitnessLevel.INTERMEDIATE.key,
    val estimatedMinutes: Long = 20L,
    val exercises: List<ExerciseItem> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
)

data class WorkoutSessionBlueprint(
    val id: String,
    val title: String,
    val summary: String,
    val focusArea: String,
    val level: FitnessLevel,
    val estimatedMinutes: Int,
    val exercises: List<ExerciseItem>,
    val fromSavedPlan: Boolean = false,
)

object WorkoutLibrary {
    val all: List<WorkoutSessionBlueprint> = listOf(
        WorkoutSessionBlueprint(
            id = "chest_triceps_mass",
            title = "Chest & Triceps Mass",
            summary = "Build upper-body thickness and triceps lockout strength using pure bodyweight leverage, slow eccentrics, and paused reps.",
            focusArea = "Chest & Arms",
            level = FitnessLevel.INTERMEDIATE,
            estimatedMinutes = 22,
            exercises = listOf(
                ExerciseItem(
                    name = "Slow Tempo Push-Ups",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Take 3 full seconds lowering chest to the floor, pause 1 second at the bottom, and squeeze pecs hard to lock out.",
                    easierMod = "Perform on knees while keeping a rigid torso line.",
                ),
                ExerciseItem(
                    name = "Wide Chest Push-Ups",
                    durationSeconds = 40,
                    reps = 12,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Place hands outside shoulder width and drive palms inward against the floor to maximize pec contraction.",
                    easierMod = "Drop knees softly and keep the 3-second lowering tempo.",
                ),
                ExerciseItem(
                    name = "Diamond Push-Ups",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Touch thumbs and index fingers beneath your sternum, tuck elbows close, and press cleanly through the triceps.",
                    easierMod = "Widen hands slightly to shoulder width with elbows tucked tight.",
                ),
                ExerciseItem(
                    name = "Decline Push-Ups",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Elevate feet on a step or sofa edge, brace glutes, and target the upper chest shelf with controlled depth.",
                    easierMod = "Keep feet flat on the floor and hold a 2-second bottom pause.",
                ),
                ExerciseItem(
                    name = "Floor Tricep Extensions",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Start in a narrow forearm plank, press straight up to locked arms using only triceps, then lower elbows softly.",
                    easierMod = "Perform from knees to reduce triceps load.",
                ),
                ExerciseItem(
                    name = "Archer Push-Up Shifts",
                    durationSeconds = 45,
                    reps = 8,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Shift chest over one working arm while keeping the opposite arm straight to overload each pec unilaterally.",
                    easierMod = "Hold a slow eccentric push-up leaning slightly left then right.",
                ),
            ),
        ),
        WorkoutSessionBlueprint(
            id = "back_biceps_sculpt",
            title = "Back & Biceps Sculpt",
            summary = "Carve lats, rhomboids, rear delts, and biceps peaks with zero instruments using prone holds, floor rows, and isometric self-resistance.",
            focusArea = "Back & Arms",
            level = FitnessLevel.INTERMEDIATE,
            estimatedMinutes = 20,
            exercises = listOf(
                ExerciseItem(
                    name = "Reverse Snow Angels",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Lie face down, hover hands above the mat, and sweep wide arcs squeezing shoulder blades tightly behind you.",
                    easierMod = "Rest feet gently on the floor and pause at the bottom squeeze.",
                ),
                ExerciseItem(
                    name = "Superman Lat Pull-Ins",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Lift chest off the mat, drive elbows fiercely down toward your back pockets, and hold a 2-second lat contraction.",
                    easierMod = "Keep legs resting down while focusing purely on upper-back pull tension.",
                ),
                ExerciseItem(
                    name = "Prone W-Hold Squeeze",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Form a W with thumbs up, retract scapula together hard, and keep neck completely relaxed.",
                    easierMod = "Pulse for 5 seconds on, 2 seconds resting forehead on a towel.",
                ),
                ExerciseItem(
                    name = "Supine Elbow Floor Rows",
                    durationSeconds = 40,
                    reps = 12,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Lie on your back with bent knees, dig elbows straight into the floor, and lift upper back strictly with lats.",
                    easierMod = "Hold the peak squeeze for 20 seconds without pulsing.",
                ),
                ExerciseItem(
                    name = "Isometric Bicep Self-Resistance Curl (L)",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 30,
                    timed = true,
                    formCue = "Press your right palm down against your left wrist while curling up with max safe tension for a deep bicep burn.",
                    easierMod = "Use moderate resistance (60% effort) and exhale smoothly.",
                ),
                ExerciseItem(
                    name = "Isometric Bicep Self-Resistance Curl (R)",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Pin elbow tightly to your ribcage and resist both the upward curl and slow 3-second lowering phase.",
                    easierMod = "Dial back downward hand pressure to keep joints comfortable.",
                ),
            ),
        ),
        WorkoutSessionBlueprint(
            id = "boulder_shoulders",
            title = "Boulder Shoulders",
            summary = "Build capped deltoids and sturdy shoulder stability through overhead pike pressing, lean holds, and scapular raises — no weights needed.",
            focusArea = "Shoulders",
            level = FitnessLevel.INTERMEDIATE,
            estimatedMinutes = 19,
            exercises = listOf(
                ExerciseItem(
                    name = "Pike Shoulder Press",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Hinge hips high into an inverted V, aim the top of your head forward of hands, and drive straight up through delts.",
                    easierMod = "Bend knees softly to lighten overhead press angle.",
                ),
                ExerciseItem(
                    name = "Hindu Push-Up Wave",
                    durationSeconds = 45,
                    reps = 10,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Dive smoothly from high pike across the mat into an upward press, hitting front delts through a full arc.",
                    easierMod = "Drop gently to knees during the transition through the bottom.",
                ),
                ExerciseItem(
                    name = "Planche Lean Hold",
                    durationSeconds = 35,
                    reps = 0,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Lock elbows straight in a high plank, shift shoulders forward past wrists, and protract upper back strongly.",
                    easierMod = "Lean forward only slightly with knees stacked neatly below hips.",
                ),
                ExerciseItem(
                    name = "Prone Y-T-W Scap Raises",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Cycle slowly through Y, T, and W arms with thumbs pointing skyward to carve rear delts and lower traps.",
                    easierMod = "Rest 3 seconds flat on the mat between each Y-T-W sequence.",
                ),
                ExerciseItem(
                    name = "Pike Shoulder Taps",
                    durationSeconds = 40,
                    reps = 14,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Hold hips high and shift smoothly onto one loaded shoulder while tapping the opposite delt with zero wobble.",
                    easierMod = "Hold a static steady pike press top position.",
                ),
            ),
        ),
        WorkoutSessionBlueprint(
            id = "leg_hypertrophy",
            title = "Leg Hypertrophy",
            summary = "Pack strength and size onto quads, glutes, hamstrings, and calves using slow tempo squats, unilateral lunges, and isometric wall sits.",
            focusArea = "Legs",
            level = FitnessLevel.INTERMEDIATE,
            estimatedMinutes = 22,
            exercises = listOf(
                ExerciseItem(
                    name = "Tempo Pause Air Squats",
                    durationSeconds = 45,
                    reps = 14,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Lower in 3 slow seconds, freeze 2 full seconds below parallel, then explode up driving through the whole foot.",
                    easierMod = "Pause 1 second at comfortable chair height.",
                ),
                ExerciseItem(
                    name = "Reverse Lunge (Tempo)",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Step straight back keeping front shin tall; lower back knee nearly to the floor for maximum quad stretch.",
                    easierMod = "Shorten stride slightly and keep a finger on a wall for balance.",
                ),
                ExerciseItem(
                    name = "Split Squat Pulse Hold",
                    durationSeconds = 40,
                    reps = 12,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Switch sides halfway. Stay hovering in the bottom third of the lunge to build relentless time under tension.",
                    easierMod = "Stand up tall for 2 seconds between every 4 pulses.",
                ),
                ExerciseItem(
                    name = "Single-Leg Glute Bridge",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Switch halfway. Drive heel hard down, lock hips completely level, and hold peak glute squeeze for 2 seconds.",
                    easierMod = "Plant both feet solidly and squeeze knees gently outward.",
                ),
                ExerciseItem(
                    name = "Isometric Wall Sit",
                    durationSeconds = 45,
                    reps = 0,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Press entire lower back flat against the wall with thighs strictly parallel to the floor. Breathe calmly.",
                    easierMod = "Slide hips slightly higher above 90 degrees if needed.",
                ),
                ExerciseItem(
                    name = "Tempo Calf Raise Pauses",
                    durationSeconds = 45,
                    reps = 18,
                    restSeconds = 30,
                    timed = true,
                    formCue = "Drive straight onto big toes, hold peak flex for 2 full seconds, and take 3 seconds lowering heels softly.",
                    easierMod = "Hold a countertop softly for steady vertical balance.",
                ),
            ),
        ),
        WorkoutSessionBlueprint(
            id = "v_taper_core",
            title = "V-Taper Core Armor",
            summary = "Carve dense abs and obliques with strict spinal control, hollow holds, and anti-rotation tension.",
            focusArea = "Core",
            level = FitnessLevel.INTERMEDIATE,
            estimatedMinutes = 17,
            exercises = listOf(
                ExerciseItem(
                    name = "Hollow Body Hold",
                    durationSeconds = 40,
                    reps = 0,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Glue lower back tightly into the floor, lift shoulder blades slightly, and point toes forward under tension.",
                    easierMod = "Tuck one or both knees closer toward your chest.",
                ),
                ExerciseItem(
                    name = "Slow Bicycle Crunch Squeeze",
                    durationSeconds = 45,
                    reps = 16,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Take 2 seconds per twist bringing ribcage to opposite hip — never yank on your neck.",
                    easierMod = "Keep heels slightly higher to protect lumbar spine.",
                ),
                ExerciseItem(
                    name = "Side Plank Hip Dips (L)",
                    durationSeconds = 35,
                    reps = 12,
                    restSeconds = 30,
                    timed = true,
                    formCue = "Tap bottom hip lightly toward the mat and drive ribs straight back up through the oblique wall.",
                    easierMod = "Bend the bottom knee back at 90 degrees for leverage.",
                ),
                ExerciseItem(
                    name = "Side Plank Hip Dips (R)",
                    durationSeconds = 35,
                    reps = 12,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Stack shoulders over elbow cleanly and keep torso in one crisp lateral plane.",
                    easierMod = "Hold a clean static side plank with slow exhales.",
                ),
                ExerciseItem(
                    name = "Reverse Crunch Eccentric",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Curl hips gently off the mat toward your ribs, then take 3 full seconds uncurling vertebra by vertebra.",
                    easierMod = "Keep knees tightly tucked and shorten the lowering range.",
                ),
                ExerciseItem(
                    name = "Bear Plank Hold",
                    durationSeconds = 40,
                    reps = 0,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Hover knees 2 inches off the floor, drive palms down, and brace abs tightly as if bracing for impact.",
                    easierMod = "Hold 10 seconds on, tap knees for 2 seconds, repeat.",
                ),
            ),
        ),
        WorkoutSessionBlueprint(
            id = "full_body_pump",
            title = "Full-Body Pump",
            summary = "Complete head-to-toe bodybuilding circuit pairing push, posterior pull, legs, and core with hypertrophy rest windows.",
            focusArea = "Full Body",
            level = FitnessLevel.BEGINNER,
            estimatedMinutes = 20,
            exercises = listOf(
                ExerciseItem(
                    name = "Tempo Push-Ups",
                    durationSeconds = 40,
                    reps = 10,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Smooth 3-second lowering, tight glutes, elbows tucked at 45 degrees from your ribs.",
                    easierMod = "Drop knees softly or place hands on a sturdy raised edge.",
                ),
                ExerciseItem(
                    name = "Tempo Air Squats",
                    durationSeconds = 45,
                    reps = 14,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Drive knees out over toes, pause at depth, and stand tall flexing quads and glutes.",
                    easierMod = "Tap gently onto a chair seat at bottom.",
                ),
                ExerciseItem(
                    name = "Superman Lat Pull-Ins",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Squeeze shoulder blades hard pulling elbows back to sculpt thickness across the upper back.",
                    easierMod = "Keep legs resting down while lifting upper chest.",
                ),
                ExerciseItem(
                    name = "Pike Shoulder Press",
                    durationSeconds = 40,
                    reps = 8,
                    restSeconds = 45,
                    timed = true,
                    formCue = "Hips high, lower crown forward with controlled elbows, push overhead through front delts.",
                    easierMod = "Hold a steady pike plank focusing on shoulder loading.",
                ),
                ExerciseItem(
                    name = "Single-Leg Glute Bridge",
                    durationSeconds = 45,
                    reps = 12,
                    restSeconds = 40,
                    timed = true,
                    formCue = "Switch legs halfway. Push straight through heel and squeeze glutes hard at lockout.",
                    easierMod = "Keep both feet planted on the mat.",
                ),
                ExerciseItem(
                    name = "Hollow Body Hold",
                    durationSeconds = 35,
                    reps = 0,
                    restSeconds = 35,
                    timed = true,
                    formCue = "Press lumbar spine solidly into the mat while extending tension cleanly through fingers and toes.",
                    easierMod = "Keep knees bent at 90 degrees with arms forward.",
                ),
            ),
        ),
    )

    fun fromPlan(plan: WorkoutPlan): WorkoutSessionBlueprint = WorkoutSessionBlueprint(
        id = plan.id,
        title = plan.title,
        summary = plan.summary,
        focusArea = plan.focusArea,
        level = FitnessLevel.fromKey(plan.level),
        estimatedMinutes = plan.estimatedMinutes.toInt().coerceAtLeast(3),
        exercises = plan.exercises,
        fromSavedPlan = true,
    )
}
