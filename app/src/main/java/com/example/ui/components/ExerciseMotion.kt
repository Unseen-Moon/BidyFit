package com.example.ui.components

/**
 * Distinct biomechanical animation profiles covering every bodyweight bodybuilding
 * movement and common AI-generated Coach exercises, with camera perspective and tempo labels.
 */
enum class ExerciseMotion(
    val muscleLabel: String,
    val viewLabel: String,
    val tempoPhases: Triple<String, String, String>,
    val cycleDurationMs: Int = 2400,
    val reverseLoop: Boolean = true,
    val unilateral: Boolean = false,
) {
    // Chest & Triceps
    SLOW_TEMPO_PUSHUP("Pecs · Triceps", "SIDE VIEW", Triple("LOWER 3s", "PAUSE 1s", "PRESS UP"), 3000),
    WIDE_PUSHUP("Outer Chest", "FRONT 3/4", Triple("WIDE DROP", "HOLD STRETCH", "SQUEEZE IN"), 2400),
    DIAMOND_PUSHUP("Inner Chest · Triceps", "FRONT 3/4", Triple("TUCK DOWN", "STERNUM HOVER", "LOCK OUT"), 2200),
    DECLINE_PUSHUP("Upper Chest Shelf", "SIDE · ELEVATED", Triple("TILT DOWN", "PAUSE LOW", "DRIVE UP"), 2400),
    FLOOR_TRICEP_EXTENSION("Triceps Long Head", "SIDE VIEW", Triple("ELBOWS DOWN", "HOLD LOW", "PRESS LOCK"), 2200),
    ARCHER_PUSHUP("Unilateral Chest", "FRONT WIDE", Triple("SHIFT LEFT", "CENTER PASS", "SHIFT RIGHT"), 3200, reverseLoop = false, unilateral = true),

    // Back & Biceps
    REVERSE_SNOW_ANGEL("Upper Back · Lats", "OVERHEAD", Triple("SWEEP OUT", "PINCH BLADES", "RETURN UP"), 2600),
    SUPERMAN_LAT_PULL("Lats · Rear Delts", "SIDE PRONE", Triple("REACH LONG", "PULL ELBOWS", "SQUEEZE 2s"), 2600),
    PRONE_W_HOLD("Mid Traps · Rhomboids", "OVERHEAD", Triple("SET W SHAPE", "RETRACT HARD", "PULSE HOLD"), 2400),
    SUPINE_ELBOW_ROW("Lats · Upper Back", "SIDE SUPINE", Triple("DIG ELBOWS", "ARCH CHEST", "PEAK SQUEEZE"), 2400),
    BICEP_SELF_RESISTANCE_L("Left Bicep Peak", "FRONT FOCUS", Triple("RESIST DOWN", "MID TENSION", "FLEX PEAK"), 2200),
    BICEP_SELF_RESISTANCE_R("Right Bicep Peak", "FRONT FOCUS", Triple("RESIST DOWN", "MID TENSION", "FLEX PEAK"), 2200),

    // Shoulders
    PIKE_SHOULDER_PRESS("Front · Side Delts", "SIDE · PIKE", Triple("DIP FORWARD", "HEAD HOVER", "PRESS TALL"), 2400),
    HINDU_PUSHUP_WAVE("Full Delt Arc", "SIDE WAVE", Triple("HIGH PIKE", "SWOOP LOW", "COBRA PRESS"), 3200, reverseLoop = false),
    PLANCHE_LEAN_HOLD("Anterior Delts", "SIDE HOLD", Triple("LOCK ARMS", "LEAN FORWARD", "PROTRACT"), 2400),
    PRONE_YTW_RAISE("Rear Delts · Traps", "OVERHEAD", Triple("Y RAISE", "T SQUEEZE", "W LOCK"), 3600, reverseLoop = false),
    PIKE_SHOULDER_TAPS("Shoulder Stability", "FRONT PIKE", Triple("TAP LEFT", "PIKE CENTER", "TAP RIGHT"), 2800, reverseLoop = false),

    // Legs
    TEMPO_SQUAT("Quads · Glutes", "SIDE VIEW", Triple("LOWER 3s", "PAUSE 2s", "DRIVE UP"), 3000),
    REVERSE_LUNGE("Quads · Glutes", "SIDE STEP", Triple("STAND TALL", "STEP BACK", "DROP KNEE"), 2600),
    SPLIT_SQUAT_PULSE("Quad Burn", "SIDE SPLIT", Triple("LOW HOVER", "PULSE MID", "STAY DEEP"), 1500),
    SINGLE_LEG_GLUTE_BRIDGE("Glutes · Hamstrings", "SIDE · 1-LEG", Triple("HIPS LOW", "DRIVE HEEL", "LOCK LEVEL"), 2200, unilateral = true),
    WALL_SIT("Quads Isometric", "SIDE · WALL", Triple("BRACE BACK", "90° HOLD", "BREATHE"), 2200),
    CALF_RAISE("Calves · Soleus", "SIDE ANKLE", Triple("HEELS LOW", "RISE TALL", "FLEX 2s"), 2200),

    // Core
    HOLLOW_BODY_HOLD("Deep Abs", "SIDE ROCK", Triple("GLUE SPINE", "TENSION", "ROCK HOLD"), 2400),
    BICYCLE_CRUNCH("Abs · Obliques", "SIDE 3/4", Triple("LEFT TWIST", "CENTER PASS", "RIGHT TWIST"), 2600, reverseLoop = false),
    SIDE_PLANK_DIP_L("Left Obliques", "SIDE · L", Triple("HIP DIP", "OBLIQUE DRIVE", "HIGH LINE"), 2000),
    SIDE_PLANK_DIP_R("Right Obliques", "SIDE · R", Triple("HIP DIP", "OBLIQUE DRIVE", "HIGH LINE"), 2000),
    REVERSE_CRUNCH("Lower Abs", "SIDE CURL", Triple("LEGS HIGH", "CURL PELVIS", "UNROLL 3s"), 2500),
    BEAR_PLANK_HOLD("Anti-Extension Core", "SIDE HOVER", Triple("BRACE ABS", "2-IN HOVER", "STEADY"), 2200),

    // Generic / AI Plan Extras
    STANDARD_PLANK("Core Stability", "SIDE HOLD", Triple("BRACE", "LOCK LINE", "BREATHE"), 2200),
    MOUNTAIN_CLIMBER("Core · Conditioning", "SIDE DRIVE", Triple("KNEE LEFT", "SWITCH", "KNEE RIGHT"), 1800, reverseLoop = false),
    MOBILITY_FLOW("Full Body Flow", "FRONT VIEW", Triple("INHALE UP", "OPEN CHEST", "EXHALE"), 2800);

    companion object {
        fun fromExerciseName(name: String): ExerciseMotion {
            val n = name.lowercase()
            return when {
                // Specific chest / triceps push-up variants
                "archer" in n -> ARCHER_PUSHUP
                "diamond" in n || "close-grip" in n || "close grip" in n -> DIAMOND_PUSHUP
                "decline" in n || "feet elevated" in n || "elevated" in n -> DECLINE_PUSHUP
                "wide" in n && ("push" in n || "chest" in n) -> WIDE_PUSHUP
                "tricep extension" in n || "skull" in n || "forearm press" in n || "dip" in n -> FLOOR_TRICEP_EXTENSION
                "hindu" in n || "dive" in n || "wave" in n -> HINDU_PUSHUP_WAVE
                "planche" in n || "lean hold" in n -> PLANCHE_LEAN_HOLD
                "pike" in n && "tap" in n -> PIKE_SHOULDER_TAPS
                "pike" in n || "handstand" in n || "shoulder press" in n -> PIKE_SHOULDER_PRESS
                "push-up" in n || "pushup" in n || "chest" in n -> SLOW_TEMPO_PUSHUP

                // Specific back & biceps moves
                "snow angel" in n -> REVERSE_SNOW_ANGEL
                "y-t-w" in n || "ytw" in n || "scap raise" in n -> PRONE_YTW_RAISE
                "w-hold" in n || "w hold" in n || "prone w" in n -> PRONE_W_HOLD
                "supine" in n || "floor row" in n || "elbow row" in n -> SUPINE_ELBOW_ROW
                "bicep" in n || "curl" in n || "self-resistance" in n -> {
                    if ("(r)" in n || "right" in n) BICEP_SELF_RESISTANCE_R else BICEP_SELF_RESISTANCE_L
                }
                "superman" in n || "lat pull" in n || "pull-in" in n || "row" in n || "rear-delt" in n || "rear delt" in n -> SUPERMAN_LAT_PULL

                // Specific legs moves
                "wall sit" in n -> WALL_SIT
                "pulse" in n && ("split" in n || "lunge" in n) -> SPLIT_SQUAT_PULSE
                "lunge" in n || "split squat" in n || "step" in n -> REVERSE_LUNGE
                "bridge" in n || "hip thrust" in n -> SINGLE_LEG_GLUTE_BRIDGE
                "calf" in n -> CALF_RAISE
                "squat" in n || "pistol" in n || "cossack" in n -> TEMPO_SQUAT

                // Specific core moves
                "side plank" in n -> {
                    if ("(r)" in n || "right" in n) SIDE_PLANK_DIP_R else SIDE_PLANK_DIP_L
                }
                "hollow" in n -> HOLLOW_BODY_HOLD
                "bicycle" in n -> BICYCLE_CRUNCH
                "reverse crunch" in n || "leg raise" in n || "v-up" in n -> REVERSE_CRUNCH
                "bear" in n -> BEAR_PLANK_HOLD
                "climber" in n || "mountain" in n -> MOUNTAIN_CLIMBER
                "crunch" in n || "dead bug" in n -> REVERSE_CRUNCH
                "plank" in n || "burpee" in n -> STANDARD_PLANK

                else -> MOBILITY_FLOW
            }
        }
    }
}
