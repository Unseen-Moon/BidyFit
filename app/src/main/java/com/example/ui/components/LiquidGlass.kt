package com.example.ui.components

import android.os.Build
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

enum class GlassFinish(val label: String, val fillAlpha: Float, val borderAlpha: Float) {
    SUBTLE("Subtle", 0.52f, 0.34f),
    FROSTED("Frosted", 0.34f, 0.48f),
    CRYSTAL("Crystal", 0.20f, 0.62f),
}

val LocalGlassFinish = compositionLocalOf { GlassFinish.FROSTED }

@Composable
fun ProvideGlassFinish(
    finish: GlassFinish,
    content: @Composable () -> Unit,
) {
    CompositionLocalProvider(LocalGlassFinish provides finish, content = content)
}

/**
 * Ambient liquid light mesh drifting smoothly behind every translucent glass surface.
 * Uses hardware blur when supported (API 31+) and soft multi-stop radial caustics on older APIs.
 */
@Composable
fun LiquidGlassBackdrop(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    val infiniteTransition = rememberInfiniteTransition(label = "liquidMesh")
    val phase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2.0).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "meshPhase",
    )

    val limeOrb = colorScheme.primary.copy(alpha = if (isDark) 0.22f else 0.18f)
    val tealOrb = colorScheme.secondary.copy(alpha = if (isDark) 0.22f else 0.16f)
    val emberOrb = colorScheme.tertiary.copy(alpha = if (isDark) 0.14f else 0.12f)
    val baseColor = colorScheme.background

    val orbModifier = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier
            .fillMaxSize()
            .blur(48.dp, BlurredEdgeTreatment.Unbounded)
    } else {
        Modifier.fillMaxSize()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseColor),
    ) {
        Canvas(modifier = orbModifier) {
            val w = size.width
            val h = size.height

            val limeCenter = Offset(
                x = w * (0.20f + 0.16f * sin(phase)),
                y = h * (0.14f + 0.08f * cos(phase * 0.8f)),
            )
            val tealCenter = Offset(
                x = w * (0.86f + 0.10f * cos(phase)),
                y = h * (0.46f + 0.12f * sin(phase * 1.1f)),
            )
            val emberCenter = Offset(
                x = w * (0.34f + 0.18f * cos(phase * 0.7f)),
                y = h * (0.84f + 0.08f * sin(phase)),
            )

            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(limeOrb, Color.Transparent),
                    center = limeCenter,
                    radius = w * 0.78f,
                ),
                center = limeCenter,
                radius = w * 0.78f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(tealOrb, Color.Transparent),
                    center = tealCenter,
                    radius = w * 0.74f,
                ),
                center = tealCenter,
                radius = w * 0.74f,
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(emberOrb, Color.Transparent),
                    center = emberCenter,
                    radius = w * 0.68f,
                ),
                center = emberCenter,
                radius = w * 0.68f,
            )
        }
        content()
    }
}

/**
 * Translucent Liquid Glass container with layered optical sheen, specular inner rim highlight,
 * and subtle colored edge refraction.
 */
@Composable
fun LiquidGlassSurface(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    cornerRadius: Dp = 22.dp,
    tintColor: Color? = null,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val finish = LocalGlassFinish.current
    val colorScheme = MaterialTheme.colorScheme
    val isDark = colorScheme.background.luminance() < 0.5f

    val baseTint = tintColor ?: if (isDark) colorScheme.surfaceContainer else colorScheme.surface
    val glassFillTop = baseTint.copy(alpha = (finish.fillAlpha + (if (isDark) 0.18f else 0.34f)).coerceAtMost(0.92f))
    val glassFillBottom = baseTint.copy(alpha = (finish.fillAlpha + (if (isDark) 0.05f else 0.16f)).coerceAtMost(0.84f))

    val specularTopLeft = if (isDark) Color.White.copy(alpha = finish.borderAlpha * 0.90f)
    else Color.White.copy(alpha = 0.95f)
    val rimAccent = (accentBorder ?: colorScheme.secondary).copy(
        alpha = if (accentBorder != null) (finish.borderAlpha * 1.15f).coerceAtMost(0.85f)
        else finish.borderAlpha * 0.42f
    )
    val specularBottomRight = if (isDark) Color.White.copy(alpha = finish.borderAlpha * 0.18f)
    else colorScheme.outline.copy(alpha = 0.24f)

    val sheenHighlight = if (isDark) Color.White.copy(alpha = 0.08f) else Color.White.copy(alpha = 0.45f)

    val clickMod = if (onClick != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = ripple(color = colorScheme.primary),
            onClick = onClick,
        )
    } else Modifier

    Box(
        modifier = modifier
            .clip(shape)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val cr = CornerRadius(radiusPx, radiusPx)
                val fillBrush = Brush.linearGradient(
                    colors = listOf(glassFillTop, glassFillBottom),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
                val sheenBrush = Brush.linearGradient(
                    colors = listOf(sheenHighlight, Color.Transparent, Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.85f, size.height * 0.55f),
                )
                val borderBrush = Brush.linearGradient(
                    colorStops = arrayOf(
                        0.0f to specularTopLeft,
                        0.45f to rimAccent,
                        1.0f to specularBottomRight,
                    ),
                    start = Offset.Zero,
                    end = Offset(size.width, size.height),
                )
                onDrawBehind {
                    drawRoundRect(brush = fillBrush, cornerRadius = cr)
                    drawRoundRect(brush = sheenBrush, cornerRadius = cr)
                    drawRoundRect(
                        brush = borderBrush,
                        cornerRadius = cr,
                        style = Stroke(width = 1.25.dp.toPx()),
                    )
                }
            }
            .then(clickMod),
        content = content,
    )
}
