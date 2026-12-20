package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.MonoFontFamily

/**
 * Premium biomechanically articulated exercise demonstrator.
 * Automatically picks one of 32 tailored movement renderers matching the exact exercise name,
 * with glowing target-muscle heat pulses, perspective mat/props, trajectory arcs,
 * and optional live coaching telemetry pills (`showHud = true`).
 */
@Composable
fun ExerciseAnimator(
    exerciseName: String,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    bodyColor: Color = MaterialTheme.colorScheme.onSurface,
    muscleGlowColor: Color = MaterialTheme.colorScheme.tertiary,
    showHud: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val motion = remember(exerciseName) { ExerciseMotion.fromExerciseName(exerciseName) }
    val transition = rememberInfiniteTransition(label = "exerciseAnim_${motion.name}")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = motion.cycleDurationMs,
                easing = FastOutSlowInEasing,
            ),
            repeatMode = if (motion.reverseLoop) RepeatMode.Reverse else RepeatMode.Restart,
        ),
        label = "phase_${motion.name}",
    )

    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val isOverhead = motion == ExerciseMotion.REVERSE_SNOW_ANGEL ||
        motion == ExerciseMotion.PRONE_W_HOLD ||
        motion == ExerciseMotion.PRONE_YTW_RAISE

    val phaseLabel = when {
        progress < 0.34f -> motion.tempoPhases.first
        progress < 0.68f -> motion.tempoPhases.second
        else -> motion.tempoPhases.third
    }

    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val groundY = h * 0.84f
            val u = minOf(w, h) * 0.088f

            drawStudioFloor(w, h, groundY, u, gridColor, accentColor, overheadView = isOverhead)

            when (motion) {
                ExerciseMotion.SLOW_TEMPO_PUSHUP -> drawSlowTempoPushup(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.WIDE_PUSHUP -> drawWidePushup(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.DIAMOND_PUSHUP -> drawDiamondPushup(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.DECLINE_PUSHUP -> drawDeclinePushup(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, gridColor)
                ExerciseMotion.FLOOR_TRICEP_EXTENSION -> drawFloorTricepExtension(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.ARCHER_PUSHUP -> drawArcherPushup(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)

                ExerciseMotion.REVERSE_SNOW_ANGEL -> drawReverseSnowAngel(w, groundY, h, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.SUPERMAN_LAT_PULL -> drawSupermanLatPull(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.PRONE_W_HOLD -> drawProneWHold(w, h, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.SUPINE_ELBOW_ROW -> drawSupineElbowRow(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.BICEP_SELF_RESISTANCE_L -> drawBicepSelfResistance(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, isRightArm = false)
                ExerciseMotion.BICEP_SELF_RESISTANCE_R -> drawBicepSelfResistance(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, isRightArm = true)

                ExerciseMotion.PIKE_SHOULDER_PRESS -> drawPikeShoulderPress(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.HINDU_PUSHUP_WAVE -> drawHinduPushupWave(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.PLANCHE_LEAN_HOLD -> drawPlancheLeanHold(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.PRONE_YTW_RAISE -> drawProneYtwRaise(w, h, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.PIKE_SHOULDER_TAPS -> drawPikeShoulderTaps(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)

                ExerciseMotion.TEMPO_SQUAT -> drawTempoSquat(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.REVERSE_LUNGE -> drawReverseLunge(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.SPLIT_SQUAT_PULSE -> drawSplitSquatPulse(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.SINGLE_LEG_GLUTE_BRIDGE -> drawSingleLegGluteBridge(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.WALL_SIT -> drawWallSit(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, gridColor)
                ExerciseMotion.CALF_RAISE -> drawCalfRaise(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)

                ExerciseMotion.HOLLOW_BODY_HOLD -> drawHollowBodyHold(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.BICYCLE_CRUNCH -> drawBicycleCrunch(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.SIDE_PLANK_DIP_L -> drawSidePlankDip(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, facingLeft = false)
                ExerciseMotion.SIDE_PLANK_DIP_R -> drawSidePlankDip(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor, facingLeft = true)
                ExerciseMotion.REVERSE_CRUNCH -> drawReverseCrunch(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.BEAR_PLANK_HOLD -> drawBearPlankHold(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)

                ExerciseMotion.STANDARD_PLANK -> drawStandardPlank(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.MOUNTAIN_CLIMBER -> drawMountainClimber(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
                ExerciseMotion.MOBILITY_FLOW -> drawMobilityFlow(w, groundY, u, progress, bodyColor, accentColor, muscleGlowColor)
            }
        }

        if (showHud) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = motion.viewLabel,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.18f))
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                ) {
                    Text(
                        text = phaseLabel,
                        fontFamily = MonoFontFamily,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentColor,
                    )
                }
            }
        }
    }
}
