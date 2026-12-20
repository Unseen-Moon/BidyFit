package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

// ───────────────────────────────────────────────────────────────────────────
// CHEST & TRICEPS VARIANTS (6 visually distinct perspectives & mechanics)
// ───────────────────────────────────────────────────────────────────────────

internal fun DrawScope.drawSlowTempoPushup(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val foot = Offset(w * 0.20f, groundY)
    val hand = Offset(w * 0.74f, groundY)
    val shoulderY = lerpF(groundY - u * 4.3f, groundY - u * 1.45f, p)
    val shoulder = Offset(w * 0.69f, shoulderY)
    val hip = lerpPt(foot, shoulder, 0.52f)
    val knee = lerpPt(foot, hip, 0.52f)
    val head = Offset(shoulder.x + u * 1.45f, shoulder.y - u * 0.4f)
    val elbow = Offset(lerpF(shoulder.x, hand.x, 0.45f) - u * 1.05f * p, lerpF(shoulder.y, hand.y, 0.48f) - u * 0.35f * p)

    drawFloorShadow(w * 0.49f, groundY, w * 0.29f, u * 0.65f, 0.28f)
    // Vertical slow-tempo depth cue arrow
    drawForceArrow(
        start = Offset(shoulder.x + u * 0.25f, groundY - u * 4.9f),
        end = Offset(shoulder.x + u * 0.25f, groundY - u * 1.75f),
        color = muscle,
        stroke = (u * 0.22f).coerceAtLeast(2f),
    )
    drawMusclePulse(Offset(shoulder.x - u * 0.55f, shoulder.y + u * 0.45f), u * 1.75f, muscle, p)

    // Back arm (subtle depth layer)
    drawLimb(shoulder + Offset(u * 0.1f, -u * 0.1f), elbow + Offset(u * 0.22f, -u * 0.12f), u * 0.68f, body, alpha = 0.45f)
    drawLimb(elbow + Offset(u * 0.22f, -u * 0.12f), hand + Offset(u * 0.18f, 0f), u * 0.62f, body, alpha = 0.45f)

    // Legs & sculpted torso
    drawLimb(foot, knee, u * 0.88f, body)
    drawLimb(knee, hip, u * 0.98f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)

    // Front working arm
    drawLimb(shoulder, elbow, u * 0.80f, body)
    drawLimb(elbow, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.95f, body, accent, lookDir = Offset(0.6f, 0.8f))
    drawJointPin(shoulder, u * 0.36f, accent)
    drawJointPin(elbow, u * 0.28f, muscle)
    drawJointPin(hip, u * 0.30f, body)
}

internal fun DrawScope.drawWidePushup(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Front 3/4 view emphasizing WIDE hand spacing & flared outer-chest stretch
    val cx = w * 0.50f
    val feet = Offset(cx, groundY - u * 2.5f)
    val hip = Offset(cx, lerpF(groundY - u * 3.1f, groundY - u * 2.15f, p))
    val shoulderY = lerpF(groundY - u * 4.55f, groundY - u * 1.75f, p)
    val shoulderL = Offset(cx - u * 2.15f, shoulderY)
    val shoulderR = Offset(cx + u * 2.15f, shoulderY)
    val handL = Offset(cx - u * 4.55f, groundY)
    val handR = Offset(cx + u * 4.55f, groundY)
    val elbowL = Offset(lerpF(shoulderL.x, handL.x, 0.55f) - u * 0.4f * p, lerpF(shoulderL.y, handL.y, 0.45f) - u * 0.5f * p)
    val elbowR = Offset(lerpF(shoulderR.x, handR.x, 0.55f) + u * 0.4f * p, lerpF(shoulderR.y, handR.y, 0.45f) - u * 0.5f * p)
    val head = Offset(cx, shoulderY - u * 0.95f)

    drawFloorShadow(cx, groundY, u * 4.2f, u * 0.72f, 0.28f)
    // Pec stretch arrows pointing inward toward sternum
    drawForceArrow(Offset(cx - u * 3.0f, shoulderY + u * 0.2f), Offset(cx - u * 0.9f, shoulderY + u * 0.2f), muscle, 2.5f)
    drawForceArrow(Offset(cx + u * 3.0f, shoulderY + u * 0.2f), Offset(cx + u * 0.9f, shoulderY + u * 0.2f), muscle, 2.5f)

    // Wide muscle glow across both outer pecs
    drawMusclePulse(Offset(cx - u * 1.25f, shoulderY + u * 0.25f), u * 1.5f, muscle, p)
    drawMusclePulse(Offset(cx + u * 1.25f, shoulderY + u * 0.25f), u * 1.5f, muscle, p)

    // Legs in perspective behind torso
    drawLimb(Offset(cx - u * 0.6f, feet.y), Offset(cx - u * 0.7f, hip.y), u * 0.78f, body, alpha = 0.5f)
    drawLimb(Offset(cx + u * 0.6f, feet.y), Offset(cx + u * 0.7f, hip.y), u * 0.78f, body, alpha = 0.5f)

    // Broad shoulders & arms
    drawLimb(shoulderL, elbowL, u * 0.78f, body)
    drawLimb(elbowL, handL, u * 0.70f, body)
    drawLimb(shoulderR, elbowR, u * 0.78f, body)
    drawLimb(elbowR, handR, u * 0.70f, body)
    drawTorso(hip, Offset(cx, shoulderY), u * 4.2f, u * 2.1f, body, accent)
    drawAthleteHead(head, u * 0.96f, body, accent, lookDir = Offset(0f, 1f))
    drawJointPin(handL, u * 0.32f, muscle)
    drawJointPin(handR, u * 0.32f, muscle)
}

internal fun DrawScope.drawDiamondPushup(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Front 3/4 view with glowing diamond hand placement under sternum
    val cx = w * 0.50f
    val feet = Offset(cx, groundY - u * 2.4f)
    val hip = Offset(cx, lerpF(groundY - u * 3.0f, groundY - u * 2.1f, p))
    val shoulderY = lerpF(groundY - u * 4.55f, groundY - u * 1.85f, p)
    val shoulderL = Offset(cx - u * 1.9f, shoulderY)
    val shoulderR = Offset(cx + u * 1.9f, shoulderY)
    val handCenter = Offset(cx, groundY)
    val elbowL = Offset(lerpF(shoulderL.x, cx, 0.25f) - u * 0.55f * p, lerpF(shoulderL.y, groundY, 0.52f) - u * 0.45f * p)
    val elbowR = Offset(lerpF(shoulderR.x, cx, 0.25f) + u * 0.55f * p, lerpF(shoulderR.y, groundY, 0.52f) - u * 0.45f * p)
    val head = Offset(cx, shoulderY - u * 0.95f)

    drawFloorShadow(cx, groundY, u * 2.8f, u * 0.7f, 0.28f)
    // Glowing diamond emblem directly on mat beneath hands
    val dSize = u * 0.78f
    drawLine(muscle, Offset(cx, groundY - dSize * 0.65f), Offset(cx + dSize, groundY), 3f, StrokeCap.Round)
    drawLine(muscle, Offset(cx + dSize, groundY), Offset(cx, groundY + dSize * 0.65f), 3f, StrokeCap.Round)
    drawLine(muscle, Offset(cx, groundY + dSize * 0.65f), Offset(cx - dSize, groundY), 3f, StrokeCap.Round)
    drawLine(muscle, Offset(cx - dSize, groundY), Offset(cx, groundY - dSize * 0.65f), 3f, StrokeCap.Round)

    drawMusclePulse(elbowL, u * 1.25f, muscle, p)
    drawMusclePulse(elbowR, u * 1.25f, muscle, p)

    drawLimb(Offset(cx - u * 0.55f, feet.y), Offset(cx - u * 0.6f, hip.y), u * 0.74f, body, alpha = 0.48f)
    drawLimb(Offset(cx + u * 0.55f, feet.y), Offset(cx + u * 0.6f, hip.y), u * 0.74f, body, alpha = 0.48f)
    drawTorso(hip, Offset(cx, shoulderY), u * 3.7f, u * 1.9f, body, accent)

    drawLimb(shoulderL, elbowL, u * 0.78f, muscle)
    drawLimb(elbowL, handCenter + Offset(-u * 0.35f, 0f), u * 0.70f, body)
    drawLimb(shoulderR, elbowR, u * 0.78f, muscle)
    drawLimb(elbowR, handCenter + Offset(u * 0.35f, 0f), u * 0.70f, body)
    drawAthleteHead(head, u * 0.94f, body, accent, lookDir = Offset(0f, 1f))
}

internal fun DrawScope.drawDeclinePushup(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color, boxColor: Color,
) {
    // Elevated step/bench prop on the left for feet-elevated upper-chest decline angle
    val boxTopY = groundY - u * 2.55f
    drawRoundRect(
        color = boxColor.copy(alpha = 0.45f),
        topLeft = Offset(w * 0.12f, boxTopY),
        size = Size(w * 0.18f, u * 2.65f),
        cornerRadius = CornerRadius(u * 0.35f, u * 0.35f),
    )
    drawRoundRect(
        color = accent.copy(alpha = 0.4f),
        topLeft = Offset(w * 0.12f, boxTopY),
        size = Size(w * 0.18f, u * 2.65f),
        cornerRadius = CornerRadius(u * 0.35f, u * 0.35f),
        style = Stroke(width = 1.6f),
    )

    val foot = Offset(w * 0.25f, boxTopY)
    val hand = Offset(w * 0.75f, groundY)
    val shoulderY = lerpF(groundY - u * 4.15f, groundY - u * 1.40f, p)
    val shoulder = Offset(w * 0.71f, shoulderY)
    val hip = lerpPt(foot, shoulder, 0.54f)
    val head = Offset(shoulder.x + u * 1.35f, shoulder.y + u * 0.08f)
    val elbow = Offset(lerpF(shoulder.x, hand.x, 0.42f) - u * 0.95f * p, lerpF(shoulder.y, hand.y, 0.50f) - u * 0.25f * p)

    drawFloorShadow(w * 0.54f, groundY, w * 0.24f, u * 0.6f, 0.26f)
    drawMusclePulse(Offset(shoulder.x - u * 0.5f, shoulder.y + u * 0.4f), u * 1.85f, muscle, p)
    drawForceArrow(Offset(shoulder.x + u * 0.5f, groundY - u * 4.8f), Offset(shoulder.x + u * 0.5f, groundY - u * 1.9f), muscle, 2.5f)

    drawLimb(foot, hip, u * 0.92f, body)
    drawTorso(hip, shoulder, u * 1.50f, u * 1.05f, body, accent)
    drawLimb(shoulder, elbow, u * 0.80f, body)
    drawLimb(elbow, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.5f, 0.85f))
    drawJointPin(foot, u * 0.28f, accent)
    drawJointPin(shoulder, u * 0.36f, muscle)
}

internal fun DrawScope.drawFloorTricepExtension(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // From forearm plank (elbows planted on mat) pressing up strictly through triceps to locked arms!
    val foot = Offset(w * 0.20f, groundY)
    val hand = Offset(w * 0.79f, groundY)
    val elbow = Offset(lerpF(w * 0.65f, w * 0.74f, p), lerpF(groundY, groundY - u * 2.1f, p))
    val shoulder = Offset(lerpF(w * 0.60f, w * 0.69f, p), lerpF(groundY - u * 2.1f, groundY - u * 4.15f, p))
    val hip = lerpPt(foot, shoulder, 0.52f)
    val head = Offset(shoulder.x + u * 1.35f, shoulder.y - u * 0.2f)

    drawFloorShadow(w * 0.50f, groundY, w * 0.30f, u * 0.6f, 0.26f)
    // Curved arc showing elbow lifting off mat into full lockout
    drawMotionArc(Offset(w * 0.65f, groundY - u * 0.1f), Offset(w * 0.66f, groundY - u * 1.8f), Offset(w * 0.74f, groundY - u * 2.1f), muscle, 2.4f)
    drawMusclePulse(elbow, u * 1.5f, muscle, p)

    drawLimb(foot, hip, u * 0.92f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)
    drawLimb(shoulder, elbow, u * 0.85f, muscle)
    drawLimb(elbow, hand, u * 0.74f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.5f, 0.85f))
    drawJointPin(elbow, u * 0.34f, muscle)
}

internal fun DrawScope.drawArcherPushup(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Full-cycle left -> center -> right lateral shift with one arm straight, one bending!
    val shift = sin(p * twoPiFloat()) // -1f (left) .. 0f (center) .. +1f (right)
    val cx = w * 0.50f
    val torsoX = cx + shift * u * 2.35f
    val depth = abs(shift)
    val shoulderY = lerpF(groundY - u * 4.25f, groundY - u * 1.75f, depth)

    val handL = Offset(cx - u * 4.65f, groundY)
    val handR = Offset(cx + u * 4.65f, groundY)
    val shoulderL = Offset(torsoX - u * 1.55f, shoulderY)
    val shoulderR = Offset(torsoX + u * 1.55f, shoulderY)
    val hip = Offset(cx + shift * u * 1.15f, groundY - u * 2.2f)
    val head = Offset(torsoX, shoulderY - u * 0.95f)

    // Working arm bends; straight opposite arm locks out horizontally
    val bendL = (-shift).coerceAtLeast(0f)
    val bendR = shift.coerceAtLeast(0f)
    val elbowL = Offset(lerpF(shoulderL.x, handL.x, 0.5f) - u * 0.3f * bendL, lerpF(shoulderL.y, handL.y, 0.5f) - u * 1.25f * bendL)
    val elbowR = Offset(lerpF(shoulderR.x, handR.x, 0.5f) + u * 0.3f * bendR, lerpF(shoulderR.y, handR.y, 0.5f) - u * 1.25f * bendR)

    drawFloorShadow(torsoX, groundY, u * 3.6f, u * 0.65f, 0.28f)
    drawMotionArc(Offset(cx - u * 2.6f, groundY - u * 4.8f), Offset(cx, groundY - u * 5.2f), Offset(cx + u * 2.6f, groundY - u * 4.8f), accent, 2.4f)
    if (shift < -0.15f) drawMusclePulse(Offset(shoulderL.x + u * 0.4f, shoulderL.y + u * 0.3f), u * 1.65f, muscle, bendL)
    if (shift > 0.15f) drawMusclePulse(Offset(shoulderR.x - u * 0.4f, shoulderR.y + u * 0.3f), u * 1.65f, muscle, bendR)

    drawLimb(Offset(cx - u * 0.5f, groundY - u * 2.6f), hip, u * 0.72f, body, alpha = 0.45f)
    drawLimb(Offset(cx + u * 0.5f, groundY - u * 2.6f), hip, u * 0.72f, body, alpha = 0.45f)
    drawLimb(shoulderL, elbowL, u * 0.76f, if (bendL > 0.2f) muscle else body)
    drawLimb(elbowL, handL, u * 0.68f, body)
    drawLimb(shoulderR, elbowR, u * 0.76f, if (bendR > 0.2f) muscle else body)
    drawLimb(elbowR, handR, u * 0.68f, body)
    drawTorso(hip, Offset(torsoX, shoulderY), u * 3.1f, u * 1.75f, body, accent)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(shift * 0.7f, 0.7f))
}

// ───────────────────────────────────────────────────────────────────────────
// BACK & BICEPS (6 distinct views including OVERHEAD top-down mat renders!)
// ───────────────────────────────────────────────────────────────────────────

internal fun DrawScope.drawReverseSnowAngel(
    w: Float, groundY: Float, h: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // OVERHEAD top-down perspective showing sweeping full-arc arms!
    val cx = w * 0.50f
    val shoulderY = h * 0.36f
    val hipY = h * 0.58f
    val head = Offset(cx, h * 0.23f)
    val shoulderL = Offset(cx - u * 1.65f, shoulderY)
    val shoulderR = Offset(cx + u * 1.65f, shoulderY)

    // Arms sweep wide from overhead (angle -1.15 rad) down to hips (+1.25 rad)
    val angle = lerpF(-1.15f, 1.25f, p)
    val armLen = u * 3.1f
    val handL = Offset(shoulderL.x - cos(angle) * armLen, shoulderL.y + sin(angle) * armLen)
    val handR = Offset(shoulderR.x + cos(angle) * armLen, shoulderR.y + sin(angle) * armLen)
    val elbowL = lerpPt(shoulderL, handL, 0.52f)
    val elbowR = lerpPt(shoulderR, handR, 0.52f)

    // Snow-angel trail arcs
    drawMotionArc(
        Offset(shoulderL.x - u * 1.3f, shoulderL.y - u * 2.8f),
        Offset(shoulderL.x - u * 3.9f, shoulderL.y),
        Offset(shoulderL.x - u * 1.0f, shoulderL.y + u * 2.9f),
        muscle,
        2.6f,
    )
    drawMotionArc(
        Offset(shoulderR.x + u * 1.3f, shoulderR.y - u * 2.8f),
        Offset(shoulderR.x + u * 3.9f, shoulderR.y),
        Offset(shoulderR.x + u * 1.0f, shoulderR.y + u * 2.9f),
        muscle,
        2.6f,
    )
    drawMusclePulse(Offset(cx, shoulderY + u * 0.85f), u * 1.85f, muscle, p)

    drawLimb(Offset(cx - u * 0.85f, hipY), Offset(cx - u * 0.95f, h * 0.82f), u * 0.88f, body)
    drawLimb(Offset(cx + u * 0.85f, hipY), Offset(cx + u * 0.95f, h * 0.82f), u * 0.88f, body)
    drawTorso(Offset(cx, hipY), Offset(cx, shoulderY), u * 3.2f, u * 2.1f, body, accent)
    drawLimb(shoulderL, elbowL, u * 0.72f, body)
    drawLimb(elbowL, handL, u * 0.62f, accent)
    drawLimb(shoulderR, elbowR, u * 0.72f, body)
    drawLimb(elbowR, handR, u * 0.62f, accent)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0f, -1f))
    drawJointPin(handL, u * 0.28f, muscle)
    drawJointPin(handR, u * 0.28f, muscle)
}

internal fun DrawScope.drawSupermanLatPull(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Prone side profile lifting chest & thighs and driving elbows fiercely down toward ribs
    val hip = Offset(w * 0.47f, groundY - u * 0.35f)
    val foot = Offset(w * 0.16f, lerpF(groundY - u * 0.15f, groundY - u * 1.65f, p))
    val knee = lerpPt(foot, hip, 0.52f)
    val shoulder = Offset(w * 0.68f, lerpF(groundY - u * 0.45f, groundY - u * 2.15f, p))
    val head = Offset(shoulder.x + u * 1.25f, shoulder.y - u * 0.55f)
    val elbow = Offset(
        x = lerpF(shoulder.x + u * 1.6f, shoulder.x - u * 1.35f, p),
        y = lerpF(groundY - u * 0.45f, shoulder.y - u * 0.75f, p),
    )
    val hand = Offset(elbow.x + u * 1.3f, elbow.y - u * 0.25f * p)

    drawFloorShadow(w * 0.48f, groundY, w * 0.26f, u * 0.52f, 0.24f)
    drawForceArrow(Offset(shoulder.x + u * 2.1f, shoulder.y - u * 0.8f), Offset(shoulder.x - u * 0.8f, shoulder.y - u * 0.8f), muscle, 2.6f)
    drawMusclePulse(Offset(shoulder.x - u * 0.85f, shoulder.y + u * 0.15f), u * 1.8f, muscle, p)

    drawLimb(foot, knee, u * 0.84f, body)
    drawLimb(knee, hip, u * 0.94f, body)
    drawTorso(hip, shoulder, u * 1.4f, u * 1.0f, body, accent)
    drawLimb(shoulder, elbow, u * 0.78f, muscle)
    drawLimb(elbow, hand, u * 0.66f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.95f, -0.25f))
    drawJointPin(elbow, u * 0.34f, muscle)
}

internal fun DrawScope.drawProneWHold(
    w: Float, h: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // OVERHEAD top-down crisp "W" arm shape pulsing scapular retraction!
    val cx = w * 0.50f
    val shoulderY = h * 0.38f
    val hipY = h * 0.60f
    val squeeze = u * 0.42f * p
    val head = Offset(cx, h * 0.24f)
    val shoulderL = Offset(cx - u * 1.65f, shoulderY)
    val shoulderR = Offset(cx + u * 1.65f, shoulderY)
    val elbowL = Offset(cx - u * 2.65f + squeeze, shoulderY + u * 1.45f)
    val elbowR = Offset(cx + u * 2.65f - squeeze, shoulderY + u * 1.45f)
    val handL = Offset(cx - u * 3.55f + squeeze, shoulderY - u * 0.85f)
    val handR = Offset(cx + u * 3.55f - squeeze, shoulderY - u * 0.85f)

    // Pinch arrows toward spine
    drawForceArrow(Offset(cx - u * 2.3f, shoulderY + u * 0.5f), Offset(cx - u * 0.6f, shoulderY + u * 0.5f), muscle, 2.5f)
    drawForceArrow(Offset(cx + u * 2.3f, shoulderY + u * 0.5f), Offset(cx + u * 0.6f, shoulderY + u * 0.5f), muscle, 2.5f)
    drawMusclePulse(Offset(cx, shoulderY + u * 0.65f), u * 1.85f, muscle, p)

    drawLimb(Offset(cx - u * 0.85f, hipY), Offset(cx - u * 0.9f, h * 0.82f), u * 0.86f, body)
    drawLimb(Offset(cx + u * 0.85f, hipY), Offset(cx + u * 0.9f, h * 0.82f), u * 0.86f, body)
    drawTorso(Offset(cx, hipY), Offset(cx, shoulderY), u * 3.2f, u * 2.1f, body, accent)
    drawLimb(shoulderL, elbowL, u * 0.74f, muscle)
    drawLimb(elbowL, handL, u * 0.64f, accent)
    drawLimb(shoulderR, elbowR, u * 0.74f, muscle)
    drawLimb(elbowR, handR, u * 0.64f, accent)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0f, -1f))
}

internal fun DrawScope.drawSupineElbowRow(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Lying face-up with bent knees, digging elbows into floor and driving chest UP!
    val hip = Offset(w * 0.50f, groundY - u * 0.35f)
    val knee = Offset(w * 0.67f, groundY - u * 2.35f)
    val foot = Offset(w * 0.79f, groundY)
    val shoulder = Offset(w * 0.28f, lerpF(groundY - u * 0.45f, groundY - u * 2.15f, p))
    val head = Offset(shoulder.x - u * 1.2f, shoulder.y - u * 0.65f)
    val elbow = Offset(w * 0.30f, groundY - u * 0.1f)
    val hand = Offset(elbow.x + u * 0.85f, elbow.y - u * 1.35f)

    drawFloorShadow(w * 0.48f, groundY, w * 0.30f, u * 0.55f, 0.25f)
    drawForceArrow(Offset(shoulder.x, groundY - u * 0.7f), Offset(shoulder.x, groundY - u * 2.75f), muscle, 2.5f)
    drawMusclePulse(Offset(shoulder.x + u * 0.35f, shoulder.y + u * 0.45f), u * 1.6f, muscle, p)

    drawLimb(hip, knee, u * 0.96f, body)
    drawLimb(knee, foot, u * 0.86f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)
    drawLimb(shoulder, elbow, u * 0.78f, muscle)
    drawLimb(elbow, hand, u * 0.66f, body)
    drawAthleteHead(head, u * 0.90f, body, accent, lookDir = Offset(0.25f, -0.95f))
    drawJointPin(elbow, u * 0.32f, muscle)
}

internal fun DrawScope.drawBicepSelfResistance(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color, isRightArm: Boolean,
) {
    // Front standing close-up showing active curling arm resisted by opposite palm!
    val dir = if (isRightArm) 1f else -1f
    val cx = w * 0.50f
    val footL = Offset(cx - u * 1.25f, groundY)
    val footR = Offset(cx + u * 1.25f, groundY)
    val hip = Offset(cx, groundY - u * 3.1f)
    val shoulderY = groundY - u * 6.0f
    val head = Offset(cx, shoulderY - u * 1.35f)

    val workShoulder = Offset(cx + dir * u * 1.65f, shoulderY)
    val workElbow = Offset(cx + dir * u * 1.85f, shoulderY + u * 1.95f)
    val workHand = Offset(
        x = workElbow.x + dir * u * lerpF(0.65f, -0.45f, p),
        y = workElbow.y + u * lerpF(1.35f, -1.35f, p),
    )

    // Opposite resisting hand pushes DOWN directly against the curling wrist!
    val resShoulder = Offset(cx - dir * u * 1.65f, shoulderY)
    val resElbow = Offset(cx - dir * u * 1.35f, workHand.y - u * 0.65f)
    val resHand = workHand + Offset(0f, -u * 0.3f)

    drawFloorShadow(cx, groundY, u * 2.2f, u * 0.55f, 0.25f)
    drawMusclePulse(Offset(workElbow.x, workElbow.y - u * 0.75f), u * 1.55f, muscle, p)
    // Opposing resistance arrows
    drawForceArrow(workHand + Offset(dir * u * 0.85f, u * 0.7f), workHand + Offset(dir * u * 0.85f, -u * 1.0f), accent, 2.4f)
    drawForceArrow(resHand + Offset(-dir * u * 0.55f, -u * 1.2f), resHand + Offset(-dir * u * 0.55f, u * 0.3f), muscle, 2.4f)

    drawLimb(footL, Offset(cx - u * 0.85f, hip.y), u * 0.92f, body)
    drawLimb(footR, Offset(cx + u * 0.85f, hip.y), u * 0.92f, body)
    drawTorso(hip, Offset(cx, shoulderY), u * 3.1f, u * 2.0f, body, accent)

    // Working arm + resisting arm
    drawLimb(workShoulder, workElbow, u * 0.82f, body)
    drawLimb(workElbow, workHand, u * 0.78f, muscle)
    drawLimb(resShoulder, resElbow, u * 0.72f, body, alpha = 0.75f)
    drawLimb(resElbow, resHand, u * 0.68f, accent, alpha = 0.9f)
    drawAthleteHead(head, u * 0.98f, body, accent, lookDir = Offset(dir * 0.45f, 0.85f))
    drawJointPin(workHand, u * 0.34f, muscle)
}

// ───────────────────────────────────────────────────────────────────────────
// SHOULDERS (5 distinct pike / wave / lean / Y-T-W / taps animations)
// ───────────────────────────────────────────────────────────────────────────

internal fun DrawScope.drawPikeShoulderPress(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    val foot = Offset(w * 0.22f, groundY)
    val hand = Offset(w * 0.74f, groundY)
    val hip = Offset(w * 0.47f, groundY - u * 5.85f + u * 0.4f * p)
    val shoulder = Offset(lerpF(w * 0.65f, w * 0.76f, p), lerpF(groundY - u * 3.3f, groundY - u * 1.45f, p))
    val elbow = Offset(shoulder.x - u * 1.0f * p, lerpF(shoulder.y, hand.y, 0.46f) - u * 0.35f * p)
    val head = Offset(shoulder.x + u * 0.92f, shoulder.y + u * 1.0f)

    drawFloorShadow(w * 0.50f, groundY, w * 0.28f, u * 0.6f, 0.26f)
    drawForceArrow(Offset(shoulder.x + u * 1.15f, groundY - u * 3.6f), Offset(shoulder.x + u * 1.45f, groundY - u * 1.35f), muscle, 2.5f)
    drawMusclePulse(shoulder, u * 1.85f, muscle, p)

    drawLimb(foot, hip, u * 0.95f, body)
    drawTorso(hip, shoulder, u * 1.5f, u * 1.05f, body, accent)
    drawLimb(shoulder, elbow, u * 0.80f, muscle)
    drawLimb(elbow, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.3f, 0.95f))
    drawJointPin(shoulder, u * 0.42f, muscle)
    drawJointPin(hip, u * 0.34f, accent)
}

internal fun DrawScope.drawHinduPushupWave(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // 3-phase swooping arc: high pike (0) -> low nose skim (0.5) -> upward cobra press (1)
    val phase = p * 2f
    val foot = Offset(w * 0.18f, groundY)
    val hand = Offset(w * 0.76f, groundY)

    val hipY: Float
    val shoulderY: Float
    val shoulderX: Float
    val headOffset: Offset
    if (phase < 1f) {
        hipY = lerpF(groundY - u * 5.7f, groundY - u * 1.45f, phase)
        shoulderY = lerpF(groundY - u * 3.3f, groundY - u * 1.25f, phase)
        shoulderX = lerpF(w * 0.64f, w * 0.71f, phase)
        headOffset = Offset(u * 1.15f, lerpF(u * 0.85f, -u * 0.25f, phase))
    } else {
        val t = phase - 1f
        hipY = lerpF(groundY - u * 1.45f, groundY - u * 0.65f, t)
        shoulderY = lerpF(groundY - u * 1.25f, groundY - u * 4.15f, t)
        shoulderX = lerpF(w * 0.71f, w * 0.74f, t)
        headOffset = Offset(u * 0.95f, lerpF(-u * 0.25f, -u * 1.2f, t))
    }

    val hip = Offset(lerpF(w * 0.45f, w * 0.48f, p), hipY)
    val shoulder = Offset(shoulderX, shoulderY)
    val head = shoulder + headOffset
    val elbow = lerpPt(shoulder, hand, 0.5f) + Offset(-u * 0.75f * sin(p * Math.PI.toFloat()), 0f)

    // Iconic curved swoop motion trail
    drawMotionArc(
        Offset(w * 0.62f, groundY - u * 3.4f),
        Offset(w * 0.72f, groundY - u * 0.5f),
        Offset(w * 0.76f, groundY - u * 4.4f),
        muscle,
        2.6f,
    )
    drawFloorShadow(w * 0.48f, groundY, w * 0.30f, u * 0.55f, 0.26f)
    drawMusclePulse(shoulder, u * 1.75f, muscle, sin(p * Math.PI.toFloat()))

    drawLimb(foot, hip, u * 0.94f, body)
    drawTorso(hip, shoulder, u * 1.45f, u * 1.05f, body, accent)
    drawLimb(shoulder, elbow, u * 0.78f, body)
    drawLimb(elbow, hand, u * 0.72f, body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.8f, if (p > 0.55f) -0.6f else 0.4f))
}

internal fun DrawScope.drawPlancheLeanHold(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Locked straight arms leaning shoulders dramatically PAST the wrists!
    val wristX = w * 0.62f
    val lean = lerpF(u * 0.55f, u * 2.15f, p)
    val hand = Offset(wristX, groundY)
    val shoulder = Offset(wristX + lean, groundY - u * 3.85f)
    val foot = Offset(shoulder.x - u * 6.5f, groundY - u * 0.1f)
    val hip = lerpPt(foot, shoulder, 0.54f) + Offset(0f, -u * 0.25f)
    val head = Offset(shoulder.x + u * 1.25f, shoulder.y - u * 0.35f)

    drawFloorShadow(lerpF(foot.x, shoulder.x, 0.55f), groundY, w * 0.28f, u * 0.55f, 0.26f)
    // Vertical reference line through wrists showing dramatic forward lean angle
    drawLine(accent.copy(alpha = 0.55f), Offset(wristX, groundY), Offset(wristX, groundY - u * 5.0f), 2f)
    drawForceArrow(Offset(wristX, groundY - u * 4.5f), Offset(shoulder.x + u * 0.6f, groundY - u * 4.5f), muscle, 2.5f)
    drawMusclePulse(shoulder, u * 1.85f, muscle, p)

    drawLimb(foot, hip, u * 0.92f, body)
    drawTorso(hip, shoulder, u * 1.50f, u * 1.05f, body, accent)
    // Straight locked arm angled forward
    drawLimb(shoulder, hand, u * 0.80f, muscle)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0.8f, 0.55f))
    drawJointPin(shoulder, u * 0.42f, muscle)
    drawJointPin(hand, u * 0.32f, accent)
}

internal fun DrawScope.drawProneYtwRaise(
    w: Float, h: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // OVERHEAD view visibly cycling smoothly through Y (0..0.33), T (0.33..0.66), W (0.66..1.0)!
    val cx = w * 0.50f
    val shoulderY = h * 0.42f
    val hipY = h * 0.64f
    val head = Offset(cx, h * 0.27f)
    val shoulderL = Offset(cx - u * 1.6f, shoulderY)
    val shoulderR = Offset(cx + u * 1.6f, shoulderY)

    val (elbowL, handL, elbowR, handR) = if (p < 0.33f) {
        val t = p / 0.33f
        val yEL = Offset(cx - u * 2.5f, shoulderY - u * 1.35f)
        val yHL = Offset(cx - u * 3.3f, shoulderY - u * 2.5f)
        val tEL = Offset(cx - u * 2.85f, shoulderY)
        val tHL = Offset(cx - u * 4.15f, shoulderY)
        QuadPts(
            lerpPt(yEL, tEL, t),
            lerpPt(yHL, tHL, t),
            lerpPt(Offset(cx + u * 2.5f, shoulderY - u * 1.35f), Offset(cx + u * 2.85f, shoulderY), t),
            lerpPt(Offset(cx + u * 3.3f, shoulderY - u * 2.5f), Offset(cx + u * 4.15f, shoulderY), t),
        )
    } else if (p < 0.66f) {
        val t = (p - 0.33f) / 0.33f
        val tEL = Offset(cx - u * 2.85f, shoulderY)
        val tHL = Offset(cx - u * 4.15f, shoulderY)
        val wEL = Offset(cx - u * 2.45f, shoulderY + u * 1.3f)
        val wHL = Offset(cx - u * 3.35f, shoulderY - u * 0.9f)
        QuadPts(
            lerpPt(tEL, wEL, t),
            lerpPt(tHL, wHL, t),
            lerpPt(Offset(cx + u * 2.85f, shoulderY), Offset(cx + u * 2.45f, shoulderY + u * 1.3f), t),
            lerpPt(Offset(cx + u * 4.15f, shoulderY), Offset(cx + u * 3.35f, shoulderY - u * 0.9f), t),
        )
    } else {
        val t = (p - 0.66f) / 0.34f
        val wEL = Offset(cx - u * 2.45f, shoulderY + u * 1.3f)
        val wHL = Offset(cx - u * 3.35f, shoulderY - u * 0.9f)
        val yEL = Offset(cx - u * 2.5f, shoulderY - u * 1.35f)
        val yHL = Offset(cx - u * 3.3f, shoulderY - u * 2.5f)
        QuadPts(
            lerpPt(wEL, yEL, t),
            lerpPt(wHL, yHL, t),
            lerpPt(Offset(cx + u * 2.45f, shoulderY + u * 1.3f), Offset(cx + u * 2.5f, shoulderY - u * 1.35f), t),
            lerpPt(Offset(cx + u * 3.35f, shoulderY - u * 0.9f), Offset(cx + u * 3.3f, shoulderY - u * 2.5f), t),
        )
    }

    drawMusclePulse(Offset(cx, shoulderY + u * 0.55f), u * 1.85f, muscle, 0.7f)
    drawLimb(Offset(cx - u * 0.85f, hipY), Offset(cx - u * 0.9f, h * 0.84f), u * 0.86f, body)
    drawLimb(Offset(cx + u * 0.85f, hipY), Offset(cx + u * 0.9f, h * 0.84f), u * 0.86f, body)
    drawTorso(Offset(cx, hipY), Offset(cx, shoulderY), u * 3.1f, u * 2.0f, body, accent)
    drawLimb(shoulderL, elbowL, u * 0.74f, muscle)
    drawLimb(elbowL, handL, u * 0.64f, accent)
    drawLimb(shoulderR, elbowR, u * 0.74f, muscle)
    drawLimb(elbowR, handR, u * 0.64f, accent)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0f, -1f))
}

private data class QuadPts(val eL: Offset, val hL: Offset, val eR: Offset, val hR: Offset)

internal fun DrawScope.drawPikeShoulderTaps(
    w: Float, groundY: Float, u: Float, p: Float, body: Color, accent: Color, muscle: Color,
) {
    // Front high-pike view shifting onto one arm while lifting opposite hand to tap shoulder!
    val wave = sin(p * twoPiFloat())
    val tapL = (-wave).coerceAtLeast(0f)
    val tapR = wave.coerceAtLeast(0f)
    val cx = w * 0.50f
    val hip = Offset(cx + wave * u * 0.35f, groundY - u * 5.65f)
    val shoulderL = Offset(cx - u * 1.75f, groundY - u * 3.05f)
    val shoulderR = Offset(cx + u * 1.75f, groundY - u * 3.05f)
    val head = Offset(cx, groundY - u * 2.25f)

    val handL = lerpPt(Offset(cx - u * 1.9f, groundY), shoulderR, tapL)
    val handR = lerpPt(Offset(cx + u * 1.9f, groundY), shoulderL, tapR)

    drawFloorShadow(cx, groundY, u * 2.8f, u * 0.62f, 0.25f)
    if (tapL > 0.2f) drawMusclePulse(shoulderR, u * 1.55f, muscle, tapL)
    if (tapR > 0.2f) drawMusclePulse(shoulderL, u * 1.55f, muscle, tapR)

    drawLimb(Offset(cx - u * 0.9f, groundY - u * 3.2f), hip, u * 0.78f, body, alpha = 0.48f)
    drawLimb(Offset(cx + u * 0.9f, groundY - u * 3.2f), hip, u * 0.78f, body, alpha = 0.48f)
    drawTorso(hip, Offset(cx, groundY - u * 3.05f), u * 3.5f, u * 1.9f, body, accent)
    drawLimb(shoulderL, handL, u * 0.76f, if (tapL > 0.2f) muscle else body)
    drawLimb(shoulderR, handR, u * 0.76f, if (tapR > 0.2f) muscle else body)
    drawAthleteHead(head, u * 0.92f, body, accent, lookDir = Offset(0f, 1f))
}
