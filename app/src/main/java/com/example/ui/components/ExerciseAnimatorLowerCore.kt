package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.cos
import kotlin.math.sin

// ───────────────────────────────────────────────────────────────────────────
// LEGS (6 distinct biomechanically rich lower-body animations)
// ───────────────────────────────────────────────────────────────────────────

internal fun DrawScope.drawTempoSquat(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val cx = w * 0.50f
    val ankle = Offset(cx, groundY)
    val knee = Offset(cx + u * 1.35f * p, lerpF(groundY - u * 2.55f, groundY - u * 2.15f, p))
    val hip = Offset(cx - u * 1.55f * p, lerpF(groundY - u * 5.05f, groundY - u * 2.25f, p))
    val shoulder = Offset(hip.x + u * 1.45f * p, hip.y - lerpF(u * 2.85f, u * 2.40f, p))
    val head = Offset(shoulder.x + u * 0.25f, shoulder.y - u * 1.25f)
    val armAngle = lerpF(1.32f, 0.0f, p)
    val hand = Offset(shoulder.x + cos(armAngle) * u * 2.85f, shoulder.y + sin(armAngle) * u * 2.85f)

    drawFloorShadow(cx, groundY, u * 2.2f, u * 0.6f, 0.28f)
    // Depth target dashed bar at parallel height
    drawLine(accent.copy(alpha = 0.45f), Offset(cx - u * 3.0f, groundY - u * 2.25f), Offset(cx + u * 3.0f, groundY - u * 2.25f), 2f)
    drawForceArrow(Offset(cx - u * 2.5f, groundY - u * 4.9f), Offset(cx - u * 2.5f, groundY - u * 2.45f), muscle, 2.5f)
    drawMusclePulse(lerpPt(hip, knee, 0.52f), u * 2.0f, muscle, p)

    drawLimb(ankle, knee, u * 0.90f, body)
    drawLimb(knee, hip, u * 1.02f, body)
    drawTorso(hip, shoulder, u * 1.5f, u * 1.1f, body, accent)
    drawLimb(shoulder, hand, u * 0.76f, body)
    drawAthleteHead(head, u * 0.95f, body, accent, lookDir = Offset(1f, 0.1f))
    drawJointPin(hip, u * 0.38f, accent)
    drawJointPin(knee, u * 0.34f, muscle)
}

internal fun DrawScope.drawReverseLunge(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Dynamic BACKWARD stepping motion from standing tall into deep lunge!
    val cx = w * 0.56f
    val frontFoot = Offset(cx + u * 1.35f, groundY)
    val backFoot = Offset(lerpF(cx + u * 0.85f, cx - u * 3.25f, p), groundY - u * 0.15f * p)
    val hipY = lerpF(groundY - u * 4.9f, groundY - u * 2.55f, p)
    val hip = Offset(lerpF(cx + u * 1.1f, cx - u * 0.4f, p), hipY)
    val frontKnee = Offset(cx + u * 1.55f, lerpF(groundY - u * 2.5f, groundY - u * 2.35f, p))
    val backKnee = Offset(lerpF(cx + u * 0.9f, cx - u * 1.35f, p), lerpF(groundY - u * 2.45f, groundY - u * 0.45f, p))
    val shoulder = Offset(hip.x + u * 0.2f, hip.y - u * 2.95f)
    val head = Offset(shoulder.x + u * 0.15f, shoulder.y - u * 1.25f)
    val hand = Offset(shoulder.x + u * 1.45f * p + u * 0.55f, shoulder.y + lerpF(u * 2.1f, u * 0.65f, p))

    drawFloorShadow(lerpF(backFoot.x, frontFoot.x, 0.5f), groundY, lerpF(u * 1.3f, u * 2.8f, p), u * 0.58f, 0.26f)
    // Backward step trail arrow along floor
    drawForceArrow(Offset(cx + u * 0.4f, groundY - u * 0.55f), Offset(cx - u * 2.8f, groundY - u * 0.55f), accent, 2.4f)
    drawMusclePulse(lerpPt(hip, frontKnee, 0.5f), u * 1.85f, muscle, p)

    drawLimb(backFoot, backKnee, u * 0.82f, body, alpha = 0.55f)
    drawLimb(backKnee, hip, u * 0.92f, body, alpha = 0.55f)
    drawLimb(frontFoot, frontKnee, u * 0.90f, body)
    drawLimb(frontKnee, hip, u * 1.0f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)
    drawLimb(shoulder, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(1f, 0f))
}

internal fun DrawScope.drawSplitSquatPulse(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Stays in deep bottom-third split stance doing tight rhythmic burn pulses!
    val cx = w * 0.52f
    val frontFoot = Offset(cx + u * 2.0f, groundY)
    val backFoot = Offset(cx - u * 2.65f, groundY - u * 0.2f)
    val hipY = lerpF(groundY - u * 2.95f, groundY - u * 2.15f, p)
    val hip = Offset(cx - u * 0.15f, hipY)
    val frontKnee = Offset(cx + u * 2.1f, hipY + u * 0.12f)
    val backKnee = Offset(cx - u * 1.1f, lerpF(groundY - u * 1.15f, groundY - u * 0.35f, p))
    val shoulder = Offset(hip.x + u * 0.3f, hip.y - u * 2.9f)
    val head = Offset(shoulder.x + u * 0.1f, shoulder.y - u * 1.25f)

    drawFloorShadow(cx - u * 0.2f, groundY, u * 2.9f, u * 0.6f, 0.28f)
    // Short double-ended pulse indicator next to hips
    drawForceArrow(Offset(cx - u * 1.8f, groundY - u * 3.15f), Offset(cx - u * 1.8f, groundY - u * 1.9f), muscle, 2.6f)
    drawMusclePulse(lerpPt(hip, frontKnee, 0.5f), u * 2.1f, muscle, 0.45f + 0.55f * p)

    drawLimb(backFoot, backKnee, u * 0.82f, body, alpha = 0.52f)
    drawLimb(backKnee, hip, u * 0.92f, body, alpha = 0.52f)
    drawLimb(frontFoot, frontKnee, u * 0.90f, body)
    drawLimb(frontKnee, hip, u * 1.02f, muscle)
    drawTorso(hip, shoulder, u * 1.48f, u * 1.05f, body, accent)
    drawLimb(shoulder, Offset(shoulder.x + u * 0.85f, hip.y), u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(1f, 0f))
}

internal fun DrawScope.drawSingleLegGluteBridge(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // One heel planted, OPPOSITE leg extended straight up skyward!
    val shoulder = Offset(w * 0.25f, groundY - u * 0.35f)
    val head = Offset(shoulder.x - u * 1.35f, groundY - u * 0.55f)
    val plantedFoot = Offset(w * 0.76f, groundY)
    val plantedKnee = Offset(w * 0.65f, groundY - u * 2.45f)
    val hip = Offset(w * 0.48f, lerpF(groundY - u * 0.25f, groundY - u * 2.55f, p))
    val raisedFoot = Offset(hip.x + u * 2.25f, hip.y - u * 3.85f)

    drawFloorShadow(w * 0.48f, groundY, w * 0.28f, u * 0.5f, 0.24f)
    drawForceArrow(Offset(hip.x, groundY - u * 0.4f), Offset(hip.x, groundY - u * 3.1f), muscle, 2.5f)
    drawMusclePulse(hip, u * 1.85f, muscle, p)

    drawTorso(hip, shoulder, u * 1.45f, u * 1.1f, body, accent)
    // Planted driving leg
    drawLimb(hip, plantedKnee, u * 0.98f, body)
    drawLimb(plantedKnee, plantedFoot, u * 0.88f, body)
    // Extended straight elevated leg (unmistakable single-leg silhouette!)
    drawLimb(hip, raisedFoot, u * 0.88f, accent)
    drawLimb(shoulder, Offset(w * 0.48f, groundY - u * 0.1f), u * 0.60f, body, alpha = 0.65f)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.2f, -0.95f))
    drawJointPin(hip, u * 0.42f, muscle)
}

internal fun DrawScope.drawWallSit(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color, wallColor: Color,
) {
    val wallX = w * 0.31f
    // Solid architectural wall column behind back
    drawRect(
        color = wallColor.copy(alpha = 0.36f),
        topLeft = Offset(wallX - u * 1.4f, groundY - u * 7.8f),
        size = androidx.compose.ui.geometry.Size(u * 1.1f, u * 8.1f),
    )
    drawLine(accent.copy(alpha = 0.65f), Offset(wallX - u * 0.3f, groundY - u * 7.8f), Offset(wallX - u * 0.3f, groundY + u * 0.25f), 3f)

    val hip = Offset(wallX + u * 0.35f, groundY - u * 2.55f)
    val shoulder = Offset(wallX + u * 0.35f, groundY - u * 5.45f)
    val head = Offset(wallX + u * 0.6f, shoulder.y - u * 1.25f)
    val knee = Offset(hip.x + u * 2.65f, hip.y + u * 0.04f)
    val foot = Offset(knee.x, groundY)
    val hand = Offset(shoulder.x + u * 2.15f, shoulder.y + u * 0.3f)

    // 90° isometric angle badge at knee
    drawRightAngleBadge(Offset(knee.x - u * 0.85f, knee.y + u * 0.1f), u * 0.72f, accent)
    drawMusclePulse(lerpPt(hip, knee, 0.52f), u * 2.1f, muscle, 0.45f + 0.55f * p)

    drawLimb(foot, knee, u * 0.90f, body)
    drawLimb(knee, hip, u * 1.04f, muscle)
    drawTorso(hip, shoulder, u * 1.5f, u * 1.08f, body, accent)
    drawLimb(shoulder, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(1f, 0f))
}

internal fun DrawScope.drawCalfRaise(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val cx = w * 0.50f
    val lift = u * 1.15f * p
    val toe = Offset(cx + u * 0.45f, groundY)
    val heel = Offset(cx - u * 0.45f, groundY - lift)
    val ankle = Offset(cx, groundY - lift)
    val knee = Offset(cx, ankle.y - u * 2.45f)
    val hip = Offset(cx, knee.y - u * 2.5f)
    val shoulder = Offset(cx, hip.y - u * 2.55f)
    val head = Offset(cx, shoulder.y - u * 1.2f)

    drawFloorShadow(cx, groundY, u * 1.5f, u * 0.48f, 0.25f)
    drawForceArrow(Offset(cx - u * 1.55f, groundY - u * 0.35f), Offset(cx - u * 1.55f, groundY - u * 2.35f), muscle, 2.5f)
    drawMusclePulse(Offset(cx - u * 0.2f, ankle.y - u * 1.25f), u * 1.75f, muscle, p)

    drawLine(muscle, toe, heel, u * 0.65f, StrokeCap.Round)
    drawLimb(ankle, knee, u * 0.88f, body)
    drawLimb(knee, hip, u * 0.98f, body)
    drawTorso(hip, shoulder, u * 1.48f, u * 1.06f, body, accent)
    drawLimb(shoulder, Offset(cx + u * 0.7f, hip.y + u * 0.2f), u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(1f, 0f))
}

// ───────────────────────────────────────────────────────────────────────────
// CORE (6 distinct high-detail abs & oblique demonstrations)
// ───────────────────────────────────────────────────────────────────────────

internal fun DrawScope.drawHollowBodyHold(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Classic gymnastics banana curve rocking subtly on glued lumbar spine!
    val rock = (p - 0.5f) * 0.14f
    val hip = Offset(w * 0.48f, groundY - u * 0.28f)
    val shoulder = Offset(w * 0.29f, groundY - u * (1.75f + rock * 3.5f))
    val head = Offset(shoulder.x - u * 0.85f, shoulder.y - u * 0.7f)
    val hand = Offset(shoulder.x - u * 2.25f, shoulder.y - u * 1.55f)
    val knee = Offset(w * 0.67f, groundY - u * (1.25f - rock * 3.5f))
    val foot = Offset(w * 0.83f, groundY - u * (2.25f - rock * 5.0f))

    drawFloorShadow(w * 0.48f, groundY, w * 0.18f, u * 0.48f, 0.28f)
    drawMusclePulse(Offset(hip.x - u * 0.5f, hip.y - u * 0.65f), u * 1.9f, muscle, 0.5f + 0.5f * p)
    drawMotionArc(Offset(w * 0.18f, groundY - u * 2.5f), Offset(w * 0.48f, groundY - u * 0.35f), Offset(w * 0.83f, groundY - u * 2.4f), accent, 2.2f)

    drawTorso(hip, shoulder, u * 1.35f, u * 1.05f, body, accent)
    drawLimb(shoulder, hand, u * 0.72f, body)
    drawLimb(hip, knee, u * 0.94f, body)
    drawLimb(knee, foot, u * 0.82f, accent)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.75f, -0.65f))
    drawJointPin(hip, u * 0.35f, muscle)
}

internal fun DrawScope.drawBicycleCrunch(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Full alternating pedaling cycle + elbow-to-opposite-knee twist!
    val wave = sin(p * twoPiFloat())
    val tL = ((wave + 1f) * 0.5f)
    val tR = 1f - tL

    val hip = Offset(w * 0.48f, groundY - u * 0.28f)
    val shoulder = Offset(w * 0.30f + u * 0.45f * kotlin.math.abs(wave), groundY - u * 1.75f)
    val head = Offset(shoulder.x - u * 0.85f, shoulder.y - u * 0.85f)

    val kneeL = lerpPt(Offset(w * 0.54f, groundY - u * 2.85f), Offset(w * 0.69f, groundY - u * 1.55f), tR)
    val footL = lerpPt(Offset(w * 0.62f, groundY - u * 1.85f), Offset(w * 0.86f, groundY - u * 1.25f), tR)
    val kneeR = lerpPt(Offset(w * 0.54f, groundY - u * 2.85f), Offset(w * 0.69f, groundY - u * 1.55f), tL)
    val footR = lerpPt(Offset(w * 0.62f, groundY - u * 1.85f), Offset(w * 0.86f, groundY - u * 1.25f), tL)
    val elbow = lerpPt(Offset(shoulder.x + u * 0.7f, shoulder.y - u * 0.85f), if (tL > tR) kneeL else kneeR, kotlin.math.abs(wave))

    drawFloorShadow(w * 0.48f, groundY, w * 0.22f, u * 0.5f, 0.26f)
    drawMusclePulse(Offset(hip.x - u * 0.55f, hip.y - u * 0.85f), u * 1.85f, muscle, kotlin.math.abs(wave))

    // Back leg
    drawLimb(hip, kneeR, u * 0.88f, body, alpha = 0.5f)
    drawLimb(kneeR, footR, u * 0.78f, body, alpha = 0.5f)
    drawTorso(hip, shoulder, u * 1.4f, u * 1.05f, body, accent)
    // Front leg
    drawLimb(hip, kneeL, u * 0.92f, body)
    drawLimb(kneeL, footL, u * 0.82f, body)
    drawLimb(shoulder, elbow, u * 0.74f, muscle)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.9f, -0.35f))
}

internal fun DrawScope.drawSidePlankDip(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color, facingLeft: Boolean,
) {
    val mirror = if (facingLeft) -1f else 1f
    val cx = w * 0.50f
    val foot = Offset(cx - mirror * u * 3.1f, groundY)
    val elbow = Offset(cx + mirror * u * 2.25f, groundY)
    val shoulder = Offset(cx + mirror * u * 2.15f, groundY - u * 2.8f)
    val hip = Offset(cx - mirror * u * 0.2f, lerpF(groundY - u * 1.15f, groundY - u * 2.55f, p))
    val head = Offset(shoulder.x + mirror * u * 1.05f, shoulder.y - u * 0.75f)
    val topHand = Offset(shoulder.x, shoulder.y - u * 2.35f)

    drawFloorShadow(cx, groundY, w * 0.28f, u * 0.52f, 0.24f)
    drawForceArrow(Offset(hip.x, groundY - u * 0.75f), Offset(hip.x, groundY - u * 3.0f), muscle, 2.5f)
    drawMusclePulse(hip, u * 1.85f, muscle, p)

    drawLimb(foot, hip, u * 0.92f, body)
    drawTorso(hip, shoulder, u * 1.48f, u * 1.08f, body, accent)
    drawLimb(shoulder, elbow, u * 0.80f, body)
    drawLimb(shoulder, topHand, u * 0.68f, accent)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(mirror * 0.85f, 0.1f))
    drawJointPin(hip, u * 0.40f, muscle)
}

internal fun DrawScope.drawReverseCrunch(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val shoulder = Offset(w * 0.25f, groundY - u * 0.35f)
    val head = Offset(shoulder.x - u * 1.25f, groundY - u * 0.55f)
    val hip = Offset(w * 0.50f - u * 0.55f * p, lerpF(groundY - u * 0.3f, groundY - u * 1.75f, p))
    val knee = Offset(lerpF(w * 0.68f, w * 0.44f, p), lerpF(groundY - u * 2.0f, groundY - u * 3.25f, p))
    val foot = Offset(lerpF(w * 0.80f, w * 0.56f, p), lerpF(groundY - u * 1.15f, groundY - u * 2.55f, p))

    drawFloorShadow(w * 0.45f, groundY, w * 0.22f, u * 0.48f, 0.24f)
    drawMotionArc(Offset(w * 0.68f, groundY - u * 2.1f), Offset(w * 0.54f, groundY - u * 3.85f), Offset(w * 0.44f, groundY - u * 3.25f), muscle, 2.5f)
    drawMusclePulse(hip, u * 1.75f, muscle, p)

    drawTorso(hip, shoulder, u * 1.42f, u * 1.05f, body, accent)
    drawLimb(hip, knee, u * 0.94f, body)
    drawLimb(knee, foot, u * 0.82f, accent)
    drawLimb(shoulder, Offset(w * 0.42f, groundY - u * 0.08f), u * 0.62f, body, alpha = 0.62f)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.3f, -0.9f))
}

internal fun DrawScope.drawBearPlankHold(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // All-fours tabletop back with knees hovering 2 inches off mat!
    val hover = u * (0.48f + 0.14f * p)
    val toe = Offset(w * 0.25f, groundY)
    val knee = Offset(w * 0.36f, groundY - hover)
    val hip = Offset(w * 0.36f, groundY - u * 3.15f)
    val shoulder = Offset(w * 0.67f, groundY - u * 3.15f)
    val hand = Offset(w * 0.69f, groundY)
    val head = Offset(shoulder.x + u * 1.25f, shoulder.y - u * 0.2f)

    drawFloorShadow(w * 0.50f, groundY, w * 0.24f, u * 0.5f, 0.24f)
    // Highlighted 2-inch hover arrow below knees
    drawForceArrow(Offset(knee.x - u * 0.8f, groundY), Offset(knee.x - u * 0.8f, knee.y - u * 0.15f), muscle, 2.4f)
    drawMusclePulse(Offset(w * 0.52f, groundY - u * 2.95f), u * 1.85f, muscle, 0.45f + 0.55f * p)

    drawLimb(toe, knee, u * 0.82f, body)
    drawLimb(knee, hip, u * 0.94f, body)
    drawTorso(hip, shoulder, u * 1.48f, u * 1.08f, body, accent)
    drawLimb(shoulder, hand, u * 0.78f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.65f, 0.75f))
    drawJointPin(knee, u * 0.34f, muscle)
}

internal fun DrawScope.drawStandardPlank(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val foot = Offset(w * 0.20f, groundY)
    val elbow = Offset(w * 0.69f, groundY)
    val hand = Offset(w * 0.79f, groundY)
    val shoulder = Offset(w * 0.68f, groundY - u * 2.25f + u * 0.1f * p)
    val hip = lerpPt(foot, shoulder, 0.52f)
    val head = Offset(shoulder.x + u * 1.25f, shoulder.y - u * 0.25f)

    drawFloorShadow(w * 0.48f, groundY, w * 0.28f, u * 0.5f, 0.25f)
    drawMusclePulse(hip, u * 1.9f, muscle, 0.4f + 0.6f * p)

    drawLimb(foot, hip, u * 0.92f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.06f, body, accent)
    drawLimb(shoulder, elbow, u * 0.80f, body)
    drawLimb(elbow, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.6f, 0.8f))
}

internal fun DrawScope.drawMountainClimber(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val wave = sin(p * twoPiFloat())
    val tL = (wave + 1f) * 0.5f
    val tR = 1f - tL
    val hand = Offset(w * 0.74f, groundY)
    val shoulder = Offset(w * 0.71f, groundY - u * 3.85f)
    val hip = Offset(w * 0.42f, groundY - u * 2.65f)
    val head = Offset(shoulder.x + u * 1.25f, shoulder.y - u * 0.35f)

    val kneeL = lerpPt(Offset(w * 0.28f, groundY - u * 1.15f), Offset(w * 0.59f, groundY - u * 1.55f), tL)
    val footL = lerpPt(Offset(w * 0.16f, groundY), Offset(w * 0.52f, groundY - u * 0.85f), tL)
    val kneeR = lerpPt(Offset(w * 0.28f, groundY - u * 1.15f), Offset(w * 0.59f, groundY - u * 1.55f), tR)
    val footR = lerpPt(Offset(w * 0.16f, groundY), Offset(w * 0.52f, groundY - u * 0.85f), tR)

    drawFloorShadow(w * 0.46f, groundY, w * 0.28f, u * 0.52f, 0.25f)
    drawMusclePulse(hip, u * 1.75f, muscle, kotlin.math.abs(wave))

    drawLimb(hip, kneeR, u * 0.86f, body, alpha = 0.52f)
    drawLimb(kneeR, footR, u * 0.78f, body, alpha = 0.52f)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)
    drawLimb(hip, kneeL, u * 0.90f, body)
    drawLimb(kneeL, footL, u * 0.82f, accent)
    drawLimb(shoulder, hand, u * 0.78f, body)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.55f, 0.85f))
}

internal fun DrawScope.drawMobilityFlow(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val cx = w * 0.50f
    val sway = (p - 0.5f) * u * 1.3f
    val hip = Offset(cx, groundY - u * 4.4f)
    val shoulder = Offset(cx + sway, hip.y - u * 2.55f)
    val head = Offset(shoulder.x + sway * 0.25f, shoulder.y - u * 1.25f)
    val handL = Offset(shoulder.x - u * 1.75f, shoulder.y - u * 2.0f * p)
    val handR = Offset(shoulder.x + u * 1.75f, shoulder.y - u * 2.0f * p)

    drawFloorShadow(cx, groundY, u * 2.2f, u * 0.5f, 0.24f)
    drawMusclePulse(shoulder, u * 1.65f, muscle, p)

    drawLimb(Offset(cx - u * 1.4f, groundY), hip, u * 0.9f, body)
    drawLimb(Offset(cx + u * 1.4f, groundY), hip, u * 0.9f, body)
    drawTorso(hip, shoulder, u * 2.9f, u * 1.9f, body, accent)
    drawLimb(Offset(shoulder.x - u * 1.4f, shoulder.y), handL, u * 0.72f, accent)
    drawLimb(Offset(shoulder.x + u * 1.4f, shoulder.y), handR, u * 0.72f, accent)
    drawAthleteHead(head, u * 0.94f, body, accent, lookDir = Offset(0f, 1f))
}
