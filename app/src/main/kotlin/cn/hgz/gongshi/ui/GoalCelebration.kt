package cn.hgz.gongshi.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

/** One canvas-drawn confetti piece with analytic air drag, sway and self-tumbling around its horizontal axis. */
private class ConfettiPiece(
    val x0: Float,
    val y0: Float,
    val vx: Float,
    val vy: Float,
    val drag: Float,
    val swayAmp: Float,
    val swayFreq: Float,
    val phase: Float,
    val rotation0: Float,
    val spin: Float,
    val flipAngle: Float,
    val flipSpeed: Float,
    val shape: Int,
    val color: Color,
    val size: Float,
    val aspect: Float,
    val fadeStart: Float,
    val fadeDur: Float,
) {
    /** Analytic drag: v(t) = v0 * exp(-k t); position = v0/k * (1 - exp(-k t)). */
    fun position(t: Float): Offset {
        val ek = exp(-drag * t)
        val x = x0 + vx / drag * (1f - ek) + swayAmp * (1f - ek) * sin(swayFreq * t + phase)
        val y = y0 + vy / drag * (1f - ek)
        return Offset(x, y)
    }

    fun flipCos(t: Float): Float = cos(flipAngle + flipSpeed * t)
}

private fun DrawScope.drawConfettiPiece(p: ConfettiPiece, t: Float, screenH: Float) {
    val life = p.fadeStart + p.fadeDur
    if (t > life) return
    val fade = if (t <= p.fadeStart) 1f else (1f - (t - p.fadeStart) / p.fadeDur).coerceIn(0f, 1f)
    if (fade <= 0.002f) return
    val pos = p.position(t)
    if (pos.y < -80f || pos.y > screenH + 80f) return
    val flip = p.flipCos(t)
    // Back side becomes darker when the piece flips over; edge-on squashes to a thin line.
    val backShade = if (flip < 0f) 1f - 0.45f * abs(flip) else 1f
    val col = Color(
        red = p.color.red * backShade,
        green = p.color.green * backShade,
        blue = p.color.blue * backShade,
        alpha = p.color.alpha * fade,
    )
    val rotDeg = (p.rotation0 + p.spin * t) * 180f / PI.toFloat()
    val flipScale = abs(flip).coerceAtLeast(0.06f)
    withTransform({
        translate(pos.x, pos.y)
        rotate(degrees = rotDeg, pivot = Offset.Zero)
        scale(scaleX = 1f, scaleY = flipScale, pivot = Offset.Zero)
    }) {
        when (p.shape) {
            0 -> { // long strip
                val w = p.size * 1.15f
                val h = p.size * 0.42f
                drawRoundRect(
                    color = col,
                    topLeft = Offset(-w * 0.5f, -h * 0.5f),
                    size = Size(w, h),
                    cornerRadius = CornerRadius(h * 0.22f),
                )
            }
            1 -> { // circle
                drawCircle(color = col, radius = p.size * 0.36f, center = Offset.Zero)
            }
            else -> { // small square
                val s = p.size * p.aspect * 0.72f
                drawRoundRect(
                    color = col,
                    topLeft = Offset(-s * 0.5f, -s * 0.5f),
                    size = Size(s, s),
                    cornerRadius = CornerRadius(s * 0.12f),
                )
            }
        }
    }
}

/**
 * Canvas confetti overlay for month-goal completion: 100 pieces, 3 shapes, 5 theme colors,
 * sway + self-flip with darkened back side, air-drag slowdown, staggered fade after ~2.5s.
 */
@Composable
fun GoalConfettiOverlay(
    triggerId: Int,
    active: Boolean,
    accentSpec: AccentSpec,
    modifier: Modifier = Modifier,
) {
    var pieces by remember { mutableStateOf<List<ConfettiPiece>?>(null) }
    var startedFor by remember { mutableStateOf(0) }
    val progress = remember { Animatable(0f) }
    val maxLife = 4.5f
    LaunchedEffect(triggerId, active) {
        if (!active) {
            // Do not start while the host page/screen is hidden; a pending trigger waits for visibility.
            return@LaunchedEffect
        }
        if (triggerId <= 0 || startedFor == triggerId) return@LaunchedEffect
        startedFor = triggerId
        val rnd = Random(System.nanoTime())
        val palette = listOf(
            accentSpec.lightColor,
            accentSpec.light2,
            Color(0xFFF59E0B),
            Color(0xFF10B981),
            Color(0xFF3B82F6),
        )
        val count = 100
        pieces = List(count) { i ->
            val x0 = rnd.nextFloat() * 1440f
            val y0 = -rnd.nextFloat() * 200f - 30f
            val vy = 220f + rnd.nextFloat() * 260f
            val vx = (rnd.nextFloat() - 0.5f) * 400f
            val drag = 0.50f + rnd.nextFloat() * 0.35f
            ConfettiPiece(
                x0 = x0,
                y0 = y0,
                vx = vx,
                vy = vy,
                drag = drag,
                swayAmp = 18f + rnd.nextFloat() * 44f,
                swayFreq = 2.2f + rnd.nextFloat() * 2.8f,
                phase = rnd.nextFloat() * 6.283f,
                rotation0 = rnd.nextFloat() * 6.283f,
                spin = (rnd.nextFloat() - 0.5f) * 5.2f,
                flipAngle = rnd.nextFloat() * 6.283f,
                flipSpeed = 3.5f + rnd.nextFloat() * 5.0f,
                shape = i % 3,
                color = palette[i % palette.size],
                size = 18f + rnd.nextFloat() * 18f,
                aspect = 0.8f + rnd.nextFloat() * 0.5f,
                fadeStart = 2.45f + rnd.nextFloat() * 0.55f,
                fadeDur = 0.95f + rnd.nextFloat() * 1.35f,
            )
        }
        progress.snapTo(0f)
        try {
            progress.animateTo(maxLife, tween((maxLife * 1000).toInt(), easing = LinearEasing))
        } finally {
            pieces = null
        }
    }
    val list = pieces
    // Keep drawing while the burst is alive even if the user pages away mid-flight; no expensive work at rest.
    if (list == null || triggerId <= 0) return
    Canvas(modifier.fillMaxSize()) {
        val t = progress.value
        val sx = size.width / 1440f
        val sy = size.height / 3200f
        for (p in list) {
            // Map the 1440x3200 design viewport to the actual screen so physics feel consistent on any size.
            drawConfettiPiece(p.scaled(sx, sy), t, size.height)
        }
    }
}

private fun ConfettiPiece.scaled(sx: Float, sy: Float): ConfettiPiece = ConfettiPiece(
    x0 = x0 * sx,
    y0 = y0 * sy,
    vx = vx * sx,
    vy = vy * sy,
    drag = drag,
    swayAmp = swayAmp * sx,
    swayFreq = swayFreq,
    phase = phase,
    rotation0 = rotation0,
    spin = spin,
    flipAngle = flipAngle,
    flipSpeed = flipSpeed,
    shape = shape,
    color = color,
    size = size * sx.coerceIn(0.7f, 1.6f),
    aspect = aspect,
    fadeStart = fadeStart,
    fadeDur = fadeDur,
)
