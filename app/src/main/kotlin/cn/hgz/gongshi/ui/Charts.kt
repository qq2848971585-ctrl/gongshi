package cn.hgz.gongshi.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.engine.CostStats
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.MonthStats
import cn.hgz.gongshi.engine.YearStats
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun rememberGrowAnim(key: Any?, durationMillis: Int = 650): Animatable<Float, AnimationVector1D> {
    if (LocalAnimMode.current == AnimMode.Simple) {
        val static = remember { Animatable(1f) }
        return static
    }
    val pageActive = LocalPageActive.current
    val rise = LocalRiseTrigger.current
    // Wait until the splash curtain has fully lifted; offscreen pages show final state while swiping and replay once settled.
    val ready = pageActive && rise == 2
    val token: Any? = if (ready) key else null
    val anim = remember(token) { Animatable(if (ready) 0f else 1f) }
    LaunchedEffect(token) {
        if (ready) {
            anim.snapTo(0f)
            anim.animateTo(1f, tween(durationMillis, easing = FastOutSlowInEasing))
        }
    }
    return anim
}

@Composable
fun AnimatedMoney(
    cents: Double,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.TextUnit = 21.sp,
    color: Color = gsColors.fg,
    weight: FontWeight = FontWeight.SemiBold,
    countUp: Boolean = true,
) {
    val pageActive = LocalPageActive.current
    val rise = LocalRiseTrigger.current
    val ready = countUp && pageActive && rise == 2
    val token: Any? = if (ready) cents else null
    val anim = remember(token) { Animatable(if (ready) 0f else cents.toFloat()) }
    LaunchedEffect(token) {
        if (ready) {
            anim.snapTo(0f)
            anim.animateTo(
                cents.toFloat(),
                tween(980, easing = CubicBezierEasing(0.215f, 0.61f, 0.355f, 1f)),
            )
        } else {
            anim.snapTo(cents.toFloat())
        }
    }
    GsText(
        Engine.money(if (ready) anim.value.toDouble() else cents),
        modifier = modifier,
        size = size,
        color = color,
        weight = weight,
        letterSpacing = (-0.4).sp,
        num = true,
        maxLines = 1,
    )
}

@Composable
fun AnimatedNumber(
    value: Double,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.TextUnit = 21.sp,
    color: Color = gsColors.fg,
    weight: FontWeight = FontWeight.SemiBold,
) {
    val pageActive = LocalPageActive.current
    val rise = LocalRiseTrigger.current
    val ready = pageActive && rise == 2
    val token: Any? = if (ready) value else null
    val anim = remember(token) { Animatable(if (ready) 0f else value.toFloat()) }
    LaunchedEffect(token) {
        if (ready) {
            anim.snapTo(0f)
            anim.animateTo(value.toFloat(), tween(620, easing = FastOutSlowInEasing))
        }
    }
    val shown = anim.value
    GsText(
        if (!ready || shown == anim.targetValue) value.toString() else shown.toString(),
        modifier = modifier,
        size = size,
        color = color,
        weight = weight,
        num = true,
    )
}

/**
 * 12-month ring: each month is an arc whose length is proportional to its hours.
 * Center content is supplied by the caller (year total or monthly goal progress).
 */
@Composable
fun MonthRing(
    ye: YearStats,
    inYear: Boolean,
    currentMonth: Int,
    modifier: Modifier = Modifier,
    ringSize: Dp = 212.dp,
    done: Boolean = false,
    content: @Composable () -> Unit,
) {
    val c = gsColors
    val progressState = rememberGrowAnim(ye.year to ye.hours, 750)
    Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val progress = progressState.value
            val stroke = 14.dp.toPx()
            val inset = stroke / 2f + 1.dp.toPx()
            val diameter = size.minDimension - inset * 2f
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)
            val total = ye.hours
            if (total > 0.0) {
                val maxH = ye.months.maxOfOrNull { it.hours } ?: 0.0
                val gapDeg = 3.114f
                val usable = 360f - 12f * gapDeg
                var acc = 0f
                ye.months.forEachIndexed { i, ms ->
                    if (ms.hours > 0.0) {
                        val sweep = (ms.hours / total * usable).toFloat() * progress
                        val isNow = inYear && (i + 1) == currentMonth
                        val alpha = (0.34f + 0.66f * (ms.hours / maxH).toFloat())
                        drawArc(
                            color = (if (done) c.ok else if (isNow) c.arc2 else c.arc1).copy(alpha = alpha.coerceIn(0f, 1f)),
                            startAngle = -90f + acc,
                            sweepAngle = sweep,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt),
                        )
                        acc += (ms.hours / total * usable).toFloat() + gapDeg
                    }
                }
            }
        }
        content()
    }
}

@Composable
fun MonthBarRows(
    months: List<MonthStats>,
    inYear: Boolean,
    currentMonth: Int,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    val maxH = (months.maxOfOrNull { it.hours } ?: 0.0).coerceAtLeast(1.0)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(7.dp)) {
        months.forEachIndexed { i, ms ->
            val isNow = inYear && (i + 1) == currentMonth
            val reveal = remember { Animatable(0f) }
            LaunchedEffect(months) {
                reveal.snapTo(0f)
                delay(140L + i * 55L)
                reveal.animateTo(1f, tween(620, easing = FastOutSlowInEasing))
            }
            val fracFinal = (ms.hours / maxH).toFloat().coerceIn(0f, 1f)
            val rowAlpha = if (isNow) c.accentInk else c.fgDim
            val hourColor = if (isNow) c.accentInk else c.fg
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val p = reveal.value
                        alpha = (p * 3f).coerceIn(0f, 1f)
                        translationY = (1f - p) * 7.dp.toPx()
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                GsText(
                    "${i + 1} 月",
                    modifier = Modifier
                        .width(34.dp)
                        .drawWithContent {
                            val p = reveal.value.coerceIn(0f, 1f)
                            clipRect(right = size.width * p) {
                                this@drawWithContent.drawContent()
                            }
                        },
                    size = 12.sp,
                    color = rowAlpha,
                    weight = FontWeight.SemiBold,
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (isNow) c.accentSoft else c.surface2)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(fracFinal)
                            .graphicsLayer {
                                scaleX = reveal.value
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(99.dp))
                            .background(Brush.horizontalGradient(listOf(c.accent2, c.accent)))
                    )
                }
                CountUpHoursText(
                    target = ms.hours,
                    anim = reveal,
                    color = hourColor,
                    modifier = Modifier.width(50.dp).height(18.dp),
                )
                GsText(
                    Engine.money(ms.cents),
                    modifier = Modifier.width(66.dp),
                    size = 11.sp,
                    color = c.fgDim,
                    textAlign = TextAlign.End,
                    num = true,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun CountUpHoursText(
    target: Double,
    anim: Animatable<Float, AnimationVector1D>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    val paint = remember {
        android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
            typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
            textAlign = android.graphics.Paint.Align.RIGHT
        }
    }
    Canvas(modifier) {
        val p = anim.value
        paint.textSize = 12.sp.toPx()
        paint.color = color.toArgb()
        val txt = Engine.hours(target * p) + " h"
        val fm = paint.fontMetrics
        val baseline = size.height / 2f - (fm.ascent + fm.descent) / 2f
        drawContext.canvas.nativeCanvas.drawText(txt, size.width - 1.dp.toPx(), baseline, paint)
    }
}

@Composable
fun MonthlyBars(
    ye: YearStats,
    currentMonth: Int,
    switchPct: Float?,
    modifier: Modifier = Modifier,
    onMonthDetail: ((Int) -> Unit)? = null,
) {
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val pageActive = LocalPageActive.current
    val rise = LocalRiseTrigger.current
    // Wait until the stats page is settled and splash curtain is gone before playing the stagger.
    val active = pageActive && rise == 2
    val playKey: Any? = if (active) (ye.year to ye.hours) else null

    val maxH = (ye.months.maxOfOrNull { it.hours } ?: 0.0).coerceAtLeast(1.0)
    val peakM = run {
        var idx = 0
        ye.months.forEachIndexed { i, s -> if (s.hours >= (ye.months[idx].hours)) idx = i }
        idx
    }

    // Whole-chart timeline in seconds: 0.5s scale fade, then 12 bars every 80ms, each ~0.62s with spring overshoot.
    val timeline = remember(playKey) { Animatable(if (playKey == null || simpleAnim) 10f else 0f) }
    LaunchedEffect(playKey) {
        if (playKey == null) return@LaunchedEffect
        if (simpleAnim) {
            timeline.snapTo(10f)
        } else {
            timeline.snapTo(0f)
            timeline.animateTo(4f, tween(4000, easing = LinearEasing))
        }
    }

    var selected by remember(playKey) { mutableStateOf<Int?>(null) }
    val pressAnim = remember(playKey) { Animatable(1f) }
    val pressScope = rememberCoroutineScope()
    var barWidthPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current

    fun selectBar(i: Int) {
        selected = i
        pressScope.launch {
            pressAnim.snapTo(0.86f)
            pressAnim.animateTo(
                1f,
                spring(dampingRatio = 0.42f, stiffness = 420f, visibilityThreshold = 0.002f),
            )
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(168.dp)
                .onSizeChanged { barWidthPx = it.width.toFloat() }
        ) {
            // 1) Scales/grid lines fade in first (0..0.5s) — drawn behind the bars.
            Canvas(Modifier.fillMaxSize()) {
                val t = timeline.value
                val fadeIn = if (simpleAnim) 1f else (t / 0.5f).coerceIn(0f, 1f)
                val scaleAlpha = fadeIn * 0.85f
                val top = 30.dp.toPx()
                val bottom = size.height - 1.dp.toPx()
                val lineCol = c.line.copy(alpha = c.line.alpha * scaleAlpha)
                val step = maxH / 3.0
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 9.sp.toPx()
                    textAlign = android.graphics.Paint.Align.LEFT
                }
                for (i in 0..3) {
                    val v = step * i
                    val y = bottom - (bottom - top) * (v / maxH).toFloat()
                    drawLine(color = lineCol, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = 1.dp.toPx())
                    paint.color = c.fgFaint.copy(alpha = c.fgFaint.alpha * scaleAlpha).toArgb()
                    val txt = if (kotlin.math.abs(v - Math.floor(v)) < 0.01) v.toInt().toString() else Engine.hoursShort(v)
                    drawContext.canvas.nativeCanvas.drawText(txt, 0f, (y - 2.dp.toPx()).coerceAtLeast(10.sp.toPx()), paint)
                }
                if (switchPct != null) {
                    val x = size.width * switchPct.coerceIn(0f, 1f)
                    drawLine(
                        color = c.accent.copy(alpha = 0.6f * fadeIn),
                        start = Offset(x, top - 2.dp.toPx()),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f),
                    )
                }
            }

            // 2) Bars + count-up numbers, drawn on a single Canvas to avoid per-frame recomposition.
            Canvas(Modifier.fillMaxSize()) {
                val t = timeline.value
                val top = 30.dp.toPx() // room for bubble / top value labels
                val bottom = size.height - 1.dp.toPx()
                val chartH = bottom - top
                val count = ye.months.size
                val gap = 5.dp.toPx()
                val barW = if (count > 0) (size.width - gap * (count - 1)) / count else 0f
                val labelPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 9.5.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                }
                ye.months.forEachIndexed { i, s ->
                    val isPeak = i == peakM && s.hours > 0.0
                    val raw = (s.hours / maxH).toFloat()
                    val finalFrac = if (s.hours > 0) raw.coerceAtLeast(0.04f) else 0.012f
                    val barH = chartH * finalFrac
                    val left = i * (barW + gap)
                    val cx = left + barW * 0.5f

                    val delaySec = 0.5f + i * 0.08f
                    val dur = 0.62f
                    val p = if (simpleAnim) 1f else ((t - delaySec) / dur).coerceIn(0f, 1f)
                    val eased = if (simpleAnim) 1f else springEaseOvershoot6(p)
                    val grow = if (p <= 0f) 0f else eased.coerceAtLeast(0f)
                    val h = barH * grow

                    val isSelected = selected == i
                    // Highest bar in accent; other bars in a muted low-saturation tint.
                    val baseCol = if (isPeak) {
                        c.accent
                    } else {
                        Color(
                            red = c.accent.red * 0.38f + c.fgDim.red * 0.34f,
                            green = c.accent.green * 0.38f + c.fgDim.green * 0.34f,
                            blue = c.accent.blue * 0.38f + c.fgDim.blue * 0.34f,
                            alpha = 1f,
                        )
                    }
                    val barCol = when {
                        isPeak -> baseCol
                        s.hours > 0 -> baseCol.copy(alpha = if (c.isDark) 0.74f else 0.68f)
                        else -> c.bar0
                    }
                    if (grow > 0.001f) {
                        val press = if (isSelected) pressAnim.value else 1f
                        val drawH = h * press
                        val drawTop = bottom - drawH
                        val sx = 1f + (press - 1f) * 0.4f
                        if (isSelected) {
                            drawRoundRect(
                                color = c.accent.copy(alpha = 0.22f),
                                topLeft = Offset(cx - barW * 0.5f * sx - 1.5.dp.toPx(), drawTop - 1.5.dp.toPx()),
                                size = Size(barW * sx + 3.dp.toPx(), drawH + 3.dp.toPx()),
                                cornerRadius = CornerRadius(8.dp.toPx()),
                            )
                        }
                        drawRoundRect(
                            color = barCol,
                            topLeft = Offset(cx - barW * 0.5f * sx, drawTop),
                            size = Size(barW * sx, drawH),
                            cornerRadius = CornerRadius(6.dp.toPx()),
                        )
                        if (!isSelected) {
                            val shownHours = if (p <= 0f) 0.0 else s.hours * eased.coerceIn(0f, 1.1f)
                            val txt = if (s.hours > 0) Engine.hoursShort(shownHours) else ""
                            if (txt.isNotEmpty()) {
                                labelPaint.color = (if (isPeak) c.accentInk else c.fgDim).copy(alpha = 0.92f).toArgb()
                                drawContext.canvas.nativeCanvas.drawText(
                                    txt,
                                    cx,
                                    (drawTop - 5.dp.toPx()).coerceAtLeast(11.sp.toPx()),
                                    labelPaint,
                                )
                            }
                        }
                    }
                }
            }

            // 3) Tap targets: full-height columns.
            Row(
                modifier = Modifier.fillMaxSize().padding(top = 30.dp, bottom = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                ye.months.forEachIndexed { i, _ ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { selectBar(i) }
                    )
                }
            }

            // 4) Month detail bubble: floats above the selected bar.
            val sel = selected
            if (sel != null) {
                val ms = ye.months.getOrNull(sel)
                if (ms != null) {
                    val gap = with(density) { 5.dp.toPx() }
                    val barW = ((barWidthPx - gap * 11) / 12f).coerceAtLeast(1f)
                    val anchorX = sel * (barW + gap) + barW * 0.5f
                    val bubbleW = with(density) { 108.dp.toPx() }
                    val minX = with(density) { 2.dp.toPx() }
                    val bx = (anchorX - bubbleW * 0.5f)
                        .coerceIn(minX, (barWidthPx - bubbleW - minX).coerceAtLeast(minX))
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(bx.roundToInt(), 0) }
                            .padding(top = 1.dp)
                            .width(108.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (c.isDark) Color(0xFF2E241D) else Color(0xFFFFFFFF))
                            .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                            GsText("${ms.m} 月", size = 9.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                            GsText("${Engine.hours(ms.hours)} h · ${ms.days} 天", size = 9.5.sp, color = c.fg, weight = FontWeight.SemiBold, num = true, maxLines = 1)
                            GsText(Engine.money(ms.cents), size = 9.5.sp, color = c.fgDim, num = true, maxLines = 1)
                        }
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.line))
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            ye.months.forEachIndexed { i, _ ->
                GsText(
                    "${i + 1}",
                    modifier = Modifier.weight(1f),
                    size = 10.sp,
                    color = if (selected == i) c.accentInk else c.fgDim,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * Damped-spring easing: rises from 0, peaks around +6.8%, then settles to 1.0 by t=1.
 */
internal fun springEaseOvershoot6(t: Float): Float {
    if (t <= 0f) return 0f
    if (t >= 1f) return 1f
    val zeta = 0.65f
    val omega = 10f
    val wd = omega * kotlin.math.sqrt(1f - zeta * zeta)
    val fade = kotlin.math.exp(-zeta * omega * t)
    val pos = 1f - fade * (kotlin.math.cos(wd * t) + (zeta / kotlin.math.sqrt(1f - zeta * zeta)) * kotlin.math.sin(wd * t))
    return pos.coerceIn(0f, 1.12f)
}

/**
 * Weekday distribution with the same spring motion as MonthlyBars: weekday rows sequentially grow
 * from the left with overshoot, top value counts up, tap press/pop and a detail bubble.
 */
@Composable
fun WeekdayBars(
    wd: DoubleArray,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val pageActive = LocalPageActive.current
    val rise = LocalRiseTrigger.current
    val active = pageActive && rise == 2
    val playKey: Any? = if (active) wd.sum() else null
    val maxV = (wd.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    val names = listOf("一", "二", "三", "四", "五", "六", "日")

    // Whole-chart timeline in seconds: 0.5s scale fade, then 7 rows every 80ms, each ~0.62s with spring overshoot.
    val timeline = remember(playKey) { Animatable(if (playKey == null || simpleAnim) 10f else 0f) }
    LaunchedEffect(playKey) {
        if (playKey == null) return@LaunchedEffect
        if (simpleAnim) timeline.snapTo(10f) else {
            timeline.snapTo(0f)
            timeline.animateTo(3.6f, tween(3600, easing = LinearEasing))
        }
    }
    var selected by remember(playKey) { mutableStateOf<Int?>(null) }
    val pressAnim = remember(playKey) { Animatable(1f) }
    val pressScope = rememberCoroutineScope()
    var rowWidthPx by remember { mutableFloatStateOf(0f) }
    val density = LocalDensity.current
    val labelW = with(density) { 24.dp.toPx() }
    val valueW = with(density) { 52.dp.toPx() }
    val gap = with(density) { 10.dp.toPx() }

    fun selectRow(i: Int) {
        selected = i
        pressScope.launch {
            pressAnim.snapTo(0.86f)
            pressAnim.animateTo(1f, spring(dampingRatio = 0.42f, stiffness = 420f, visibilityThreshold = 0.002f))
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(238.dp)
                .onSizeChanged { rowWidthPx = it.width.toFloat() }
        ) {
            // 1) Scale ticks fade in first (0..0.5s).
            Canvas(Modifier.fillMaxSize()) {
                val t = timeline.value
                val fadeIn = if (simpleAnim) 1f else (t / 0.5f).coerceIn(0f, 1f)
                val scaleAlpha = fadeIn * 0.85f
                val trackStart = labelW + gap
                val trackW = (size.width - labelW - valueW - gap * 2f).coerceAtLeast(1f)
                val lineCol = c.line.copy(alpha = c.line.alpha * scaleAlpha)
                val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 9.sp.toPx()
                    textAlign = android.graphics.Paint.Align.CENTER
                }
                for (i in 0..3) {
                    val x = trackStart + trackW * i / 3f
                    drawLine(lineCol, Offset(x, 4.dp.toPx()), Offset(x, size.height - 4.dp.toPx()), 1.dp.toPx())
                    paint.color = c.fgFaint.copy(alpha = c.fgFaint.alpha * scaleAlpha).toArgb()
                    val v = maxV * i / 3.0
                    val txt = if (kotlin.math.abs(v - Math.floor(v)) < 0.01) v.toInt().toString() else Engine.hoursShort(v)
                    drawContext.canvas.nativeCanvas.drawText(txt, x, size.height - 8.dp.toPx(), paint)
                }
            }

            // 2) Bars + count-up numbers on a single Canvas (draw invalidation only, no per-frame recomposition).
            Canvas(Modifier.fillMaxSize()) {
                val t = timeline.value
                val trackStart = labelW + gap
                val trackW = (size.width - labelW - valueW - gap * 2f).coerceAtLeast(1f)
                val rowH = size.height / 7f
                val namePaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 12.sp.toPx()
                    textAlign = android.graphics.Paint.Align.LEFT
                }
                val valPaint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 12.sp.toPx()
                    textAlign = android.graphics.Paint.Align.RIGHT
                    typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                }
                val peakIdx = wd.indices.maxByOrNull { wd[it] } ?: -1
                names.forEachIndexed { i, n ->
                    val v = wd.getOrElse(i) { 0.0 }
                    val isPeak = i == peakIdx && v > 0.0
                    val delaySec = 0.5f + i * 0.08f
                    val p = if (simpleAnim) 1f else ((t - delaySec) / 0.62f).coerceIn(0f, 1f)
                    val eased = if (simpleAnim) 1f else springEaseOvershoot6(p)
                    val cy = rowH * i + rowH * 0.5f
                    val trackH = 9.dp.toPx()
                    val trackTop = cy - trackH * 0.5f

                    // Background track.
                    drawRoundRect(
                        color = c.surface2,
                        topLeft = Offset(trackStart, trackTop),
                        size = Size(trackW, trackH),
                        cornerRadius = CornerRadius(trackH * 0.5f),
                    )
                    val frac = ((v / maxV).toFloat().coerceIn(0f, 1f))
                    val grow = if (p <= 0f) 0f else eased.coerceAtLeast(0f)
                    val isSelected = selected == i
                    val fillW = trackW * frac * grow
                    val baseCol = if (isPeak) c.accent else Color(
                        red = c.accent.red * 0.38f + c.fgDim.red * 0.34f,
                        green = c.accent.green * 0.38f + c.fgDim.green * 0.34f,
                        blue = c.accent.blue * 0.38f + c.fgDim.blue * 0.34f,
                        alpha = 1f,
                    )
                    val fillCol = if (isPeak) baseCol else baseCol.copy(alpha = if (c.isDark) 0.74f else 0.68f)
                    if (grow > 0.001f && v > 0.0) {
                        val press = if (isSelected) pressAnim.value else 1f
                        val sw = 1f + (press - 1f) * 0.35f
                        val sh = 1f + (press - 1f) * 0.6f
                        val drawH = trackH * sh
                        val drawTop = cy - drawH * 0.5f
                        val drawW = (trackW * frac * grow * (1f + (press - 1f) * 0.2f)).coerceAtLeast(trackH * 0.6f)
                        if (isSelected) {
                            drawRoundRect(
                                color = c.accent.copy(alpha = 0.22f),
                                topLeft = Offset(trackStart - 1.5.dp.toPx(), drawTop - 1.5.dp.toPx()),
                                size = Size(drawW * sw + 3.dp.toPx(), drawH + 3.dp.toPx()),
                                cornerRadius = CornerRadius(drawH),
                            )
                        }
                        drawRoundRect(
                            color = fillCol,
                            topLeft = Offset(trackStart, drawTop),
                            size = Size(drawW * sw, drawH),
                            cornerRadius = CornerRadius(drawH),
                        )
                    }

                    // Weekday name.
                    namePaint.color = (if (isSelected || isPeak) c.accentInk else c.fgDim).toArgb()
                    val baseline = cy - (namePaint.fontMetrics.ascent + namePaint.fontMetrics.descent) * 0.5f
                    drawContext.canvas.nativeCanvas.drawText(n, 0f, baseline, namePaint)

                    // Count-up value at right, follows the exact spring progress.
                    if (!isSelected) {
                        val shown = if (p <= 0f) 0.0 else v * eased.coerceIn(0f, 1.1f)
                        val txt = if (v > 0.0) Engine.hours(shown) + "h" else "0h"
                        valPaint.color = (if (isPeak) c.accentInk else c.fgDim).copy(alpha = 0.95f).toArgb()
                        drawContext.canvas.nativeCanvas.drawText(txt, size.width - 1.dp.toPx(), baseline, valPaint)
                    }
                }
            }

            // 3) Tap targets.
            Column(Modifier.fillMaxSize()) {
                for (i in 0 until 7) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { selectRow(i) }
                    )
                }
            }

            // 4) Detail bubble above the selected row.
            val sel = selected
            if (sel != null) {
                val v = wd.getOrElse(sel) { 0.0 }
                val rowH = with(density) { 34.dp.toPx() }
                val bubbleH = rowH
                val by = (rowH * sel - bubbleH - with(density) { 2.dp.toPx() }).coerceAtLeast(0f)
                val bubbleW = with(density) { 92.dp.toPx() }
                val bx = ((rowWidthPx - bubbleW) * 0.5f).coerceAtLeast(0f)
                Box(
                    modifier = Modifier
                        .offset { IntOffset(bx.roundToInt(), by.roundToInt()) }
                        .width(92.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (c.isDark) Color(0xFF2E241D) else Color(0xFFFFFFFF))
                        .border(1.dp, c.accent.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        GsText("周${names[sel]}", size = 9.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                        GsText("${Engine.hours(v)} h", size = 10.5.sp, color = c.fg, weight = FontWeight.SemiBold, num = true, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun TagStats(
    cs: CostStats,
    curM: Int,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    val maxV = cs.names.maxOfOrNull { cs.total[it] ?: 0.0 } ?: 0.0
    val nowC = cs.months.getOrNull((curM - 1).coerceIn(0, 11))
    val growAnim = rememberGrowAnim(cs.year to cs.cents, 700)
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(13.dp)) {
        cs.names.forEach { tag ->
            val cents = cs.total[tag] ?: 0.0
            val widthFrac = if (maxV > 0) (if (cents > 0) (cents / maxV).coerceAtLeast(0.04) else 0.0) else 0.0
            Column(Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), verticalAlignment = Alignment.Bottom) {
                    GsText(tag, size = 13.5.sp, color = c.fgDim)
                    Spacer(Modifier.weight(1f))
                    GsText(
                        Engine.money(cents),
                        size = 16.sp,
                        color = c.fg,
                        weight = FontWeight.SemiBold,
                        num = true,
                    )
                }
                Box(
                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(99.dp)).background(c.track)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(widthFrac.toFloat())
                            .graphicsLayer {
                                scaleX = growAnim.value
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(99.dp))
                            .background(Brush.horizontalGradient(listOf(c.accent2, c.accent)))
                    )
                }
                GsText(
                    "本月 " + Engine.money(if (curM > 0 && nowC != null) (nowC.values[tag] ?: 0.0) else 0.0),
                    modifier = Modifier.padding(top = 5.dp),
                    size = 11.5.sp,
                    color = c.fgFaint,
                )
            }
        }
    }
}

@Composable
fun HeroProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    val growAnim = rememberGrowAnim(fraction, 800)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(8.dp)
            .clip(RoundedCornerShape(99.dp))
            .background(if (c.isDark) Color.White.copy(alpha = 0.12f) else Color(0xFF1C1917).copy(alpha = 0.09f))
    ) {
        val displayFraction = if (fraction > 0f) fraction.coerceIn(0f, 1f).coerceAtLeast(0.02f) else 0f
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(displayFraction)
                .graphicsLayer {
                    scaleX = growAnim.value
                    transformOrigin = TransformOrigin(0f, 0.5f)
                }
                .clip(RoundedCornerShape(99.dp))
                .background(Brush.horizontalGradient(listOf(c.accent2, c.accent)))
        )
    }
}

@Composable
fun TypeLine(text: String, modifier: Modifier = Modifier) {
    GsText(text, modifier = modifier, size = 11.5.sp, color = gsColors.fgFaint, lineHeight = 18.sp)
}
