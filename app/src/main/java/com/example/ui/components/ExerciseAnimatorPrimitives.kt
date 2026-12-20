package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

internal fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

internal fun lerpPt(a: Offset, b: Offset, t: Float): Offset =
    Offset(lerpF(a.x, b.x, t), lerpF(a.y, b.y, t))

internal fun DrawScope.drawStudioFloor(
    w: Float,
    h: Float,
    groundY: Float,
    u: Float,
    gridColor: Color,
    accent: Color,
    overheadView: Boolean = false,
) {
    if (overheadView) {
        // Clean overhead yoga/bodyweight training mat with center spine guide
        val matLeft = w * 0.14f
        val matTop = h * 0.12f
        val matW = w * 0.72f
        val matH = h * 0.76f
        drawRoundRect(
            color = gridColor.copy(alpha = 0.22f),
            topLeft = Offset(matLeft, matTop),
            size = Size(matW, matH),
            cornerRadius = CornerRadius(u * 1.1f, u * 1.1f),
        )
        drawRoundRect(
            color = accent.copy(alpha = 0.28f),
            topLeft = Offset(matLeft, matTop),
            size = Size(matW, matH),
            cornerRadius = CornerRadius(u * 1.1f, u * 1.1f),
            style = Stroke(width = 1.5f),
        )
        drawLine(
            color = gridColor.copy(alpha = 0.35f),
            start = Offset(w * 0.5f, matTop + u * 0.6f),
            end = Offset(w * 0.5f, matTop + matH - u * 0.6f),
            strokeWidth = 1.5f,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 8f)),
        )
        return
    }

    // Perspective studio floor plane with subtle horizon lines
    drawRect(
        brush = Brush.verticalGradient(
            colors = listOf(Color.Transparent, gridColor.copy(alpha = 0.18f)),
            startY = groundY - u * 0.6f,
            endY = h,
        ),
        topLeft = Offset(0f, groundY - u * 0.4f),
        size = Size(w, h - groundY + u * 0.4f),
    )

    // Exercise mat bar
    drawRoundRect(
        color = accent.copy(alpha = 0.28f),
        topLeft = Offset(w * 0.10f, groundY + u * 0.08f),
        size = Size(w * 0.80f, (u * 0.44f).coerceAtLeast(3f)),
        cornerRadius = CornerRadius(u * 0.22f, u * 0.22f),
    )
    drawLine(
        color = gridColor.copy(alpha = 0.65f),
        start = Offset(w * 0.08f, groundY + u * 0.52f),
        end = Offset(w * 0.92f, groundY + u * 0.52f),
        strokeWidth = 1.5f,
        cap = StrokeCap.Round,
    )
}

internal fun DrawScope.drawFloorShadow(
    cx: Float,
    groundY: Float,
    halfWidth: Float,
    height: Float,
    alpha: Float = 0.26f,
) {
    drawOval(
        color = Color.Black.copy(alpha = alpha),
        topLeft = Offset(cx - halfWidth, groundY - height * 0.35f),
        size = Size(halfWidth * 2f, height),
    )
}

/**
 * Multi-layered anatomical capsule limb with outer muscle contour and inner specular sheen
 * so every arm and leg reads clearly with realistic depth.
 */
internal fun DrawScope.drawLimb(
    a: Offset,
    b: Offset,
    stroke: Float,
    color: Color,
    highlight: Color = Color.White,
    alpha: Float = 1f,
) {
    val c = color.copy(alpha = color.alpha * alpha)
    // Soft rim edge for 3D silhouette separation
    drawLine(
        color = Color.Black.copy(alpha = 0.22f * alpha),
        start = Offset(a.x, a.y + stroke * 0.09f),
        end = Offset(b.x, b.y + stroke * 0.09f),
        strokeWidth = stroke * 1.12f,
        cap = StrokeCap.Round,
    )
    drawLine(color = c, start = a, end = b, strokeWidth = stroke, cap = StrokeCap.Round)
    // Subtle specular highlight ridge along limb
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len * stroke * 0.18f
    val ny = dx / len * stroke * 0.18f
    drawLine(
        color = highlight.copy(alpha = 0.24f * alpha),
        start = Offset(a.x + nx, a.y + ny),
        end = Offset(b.x + nx, b.y + ny),
        strokeWidth = stroke * 0.24f,
        cap = StrokeCap.Round,
    )
}

/**
 * Sculpted anatomical torso connecting hip center to shoulder center with tapered chest width.
 */
internal fun DrawScope.drawTorso(
    hip: Offset,
    shoulder: Offset,
    shoulderWidth: Float,
    waistWidth: Float,
    color: Color,
    accent: Color,
    alpha: Float = 1f,
) {
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len

    val sL = Offset(shoulder.x + nx * shoulderWidth * 0.5f, shoulder.y + ny * shoulderWidth * 0.5f)
    val sR = Offset(shoulder.x - nx * shoulderWidth * 0.5f, shoulder.y - ny * shoulderWidth * 0.5f)
    val hL = Offset(hip.x + nx * waistWidth * 0.5f, hip.y + ny * waistWidth * 0.5f)
    val hR = Offset(hip.x - nx * waistWidth * 0.5f, hip.y - ny * waistWidth * 0.5f)

    val path = Path().apply {
        moveTo(sL.x, sL.y)
        lineTo(sR.x, sR.y)
        lineTo(hR.x, hR.y)
        lineTo(hL.x, hL.y)
        close()
    }
    drawPath(
        path = path,
        brush = Brush.linearGradient(
            colors = listOf(accent.copy(alpha = 0.96f * alpha), color.copy(alpha = 0.92f * alpha)),
            start = shoulder,
            end = hip,
        ),
    )
    drawPath(
        path = path,
        color = Color.White.copy(alpha = 0.26f * alpha),
        style = Stroke(width = 1.6f, join = StrokeJoin.Round),
    )
    // Core line seam
    drawLine(
        color = Color.White.copy(alpha = 0.22f * alpha),
        start = lerpPt(hip, shoulder, 0.18f),
        end = lerpPt(hip, shoulder, 0.85f),
        strokeWidth = 1.8f,
        cap = StrokeCap.Round,
    )
}

internal fun DrawScope.drawAthleteHead(
    center: Offset,
    radius: Float,
    color: Color,
    accent: Color,
    lookDir: Offset = Offset(1f, 0f),
) {
    // Head base
    drawCircle(color = color, radius = radius, center = center)
    // Athletic visor / gaze stripe indicating facing direction
    val n = hypot(lookDir.x, lookDir.y).coerceAtLeast(1f)
    val ux = lookDir.x / n
    val uy = lookDir.y / n
    val visorStart = Offset(center.x + ux * radius * 0.25f - uy * radius * 0.35f, center.y + uy * radius * 0.25f + ux * radius * 0.35f)
    val visorEnd = Offset(center.x + ux * radius * 0.65f + uy * radius * 0.22f, center.y + uy * radius * 0.65f - ux * radius * 0.22f)
    drawLine(
        color = accent,
        start = visorStart,
        end = visorEnd,
        strokeWidth = radius * 0.42f,
        cap = StrokeCap.Round,
    )
    // Hair/crown sheen
    drawCircle(
        color = Color.White.copy(alpha = 0.28f),
        radius = radius * 0.30f,
        center = Offset(center.x - radius * 0.22f, center.y - radius * 0.32f),
    )
}

internal fun DrawScope.drawJointPin(center: Offset, radius: Float, color: Color) {
    drawCircle(color = Color.Black.copy(alpha = 0.28f), radius = radius * 1.15f, center = center)
    drawCircle(color = color, radius = radius, center = center)
    drawCircle(color = Color.White.copy(alpha = 0.65f), radius = radius * 0.36f, center = center)
}

/**
 * Glowing heat-map pulse highlighting the active target muscle group during peak contraction.
 */
internal fun DrawScope.drawMusclePulse(
    center: Offset,
    radius: Float,
    color: Color,
    intensity: Float,
) {
    val t = intensity.coerceIn(0f, 1f)
    val r = radius * (1.0f + 0.45f * t)
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = 0.48f * t + 0.14f),
                color.copy(alpha = 0.14f * t),
                Color.Transparent,
            ),
            center = center,
            radius = r,
        ),
        center = center,
        radius = r,
    )
    drawCircle(
        color = color.copy(alpha = 0.35f + 0.35f * t),
        radius = radius * (0.55f + 0.25f * t),
        center = center,
        style = Stroke(width = 1.6f),
    )
}

/**
 * Dashed directional movement cue arrow showing exact force or trajectory path.
 */
internal fun DrawScope.drawForceArrow(
    start: Offset,
    end: Offset,
    color: Color,
    stroke: Float = 2.6f,
) {
    drawLine(
        color = color.copy(alpha = 0.82f),
        start = start,
        end = end,
        strokeWidth = stroke,
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 5f)),
    )
    val angle = atan2(end.y - start.y, end.x - start.x)
    val headLen = stroke * 3.8f
    val p1 = Offset(end.x - headLen * cos(angle - 0.55f), end.y - headLen * sin(angle - 0.55f))
    val p2 = Offset(end.x - headLen * cos(angle + 0.55f), end.y - headLen * sin(angle + 0.55f))
    drawLine(color = color, start = end, end = p1, strokeWidth = stroke, cap = StrokeCap.Round)
    drawLine(color = color, start = end, end = p2, strokeWidth = stroke, cap = StrokeCap.Round)
}

/**
 * Smooth quadratic curve motion trail (used for snow angels, Hindu wave, archer shift, etc.).
 */
internal fun DrawScope.drawMotionArc(
    p0: Offset,
    control: Offset,
    p1: Offset,
    color: Color,
    stroke: Float = 2.6f,
) {
    val path = Path().apply {
        moveTo(p0.x, p0.y)
        quadraticTo(control.x, control.y, p1.x, p1.y)
    }
    drawPath(
        path = path,
        color = color.copy(alpha = 0.65f),
        style = Stroke(
            width = stroke,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 6f)),
        ),
    )
}

internal fun DrawScope.drawRightAngleBadge(corner: Offset, sizePx: Float, color: Color) {
    val path = Path().apply {
        moveTo(corner.x + sizePx, corner.y)
        lineTo(corner.x + sizePx, corner.y + sizePx)
        lineTo(corner.x, corner.y + sizePx)
    }
    drawPath(path = path, color = color.copy(alpha = 0.85f), style = Stroke(width = 2.4f))
}

internal fun twoPiFloat(): Float = (PI * 2.0).toFloat()
