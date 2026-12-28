package cn.hgz.gongshi.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.engine.CostStats
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.MonthStats
import cn.hgz.gongshi.engine.YearStats
import kotlinx.coroutines.delay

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
) {
    val c = gsColors
    val maxH = (ye.months.maxOfOrNull { it.hours } ?: 0.0).coerceAtLeast(1.0)
    val peakM = run {
        var idx = 0
        ye.months.forEachIndexed { i, s -> if (s.hours >= (ye.months[idx].hours)) idx = i }
        idx
    }
    val growAnim = rememberGrowAnim(ye.year to ye.hours, 720)
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(152.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 18.dp, bottom = 1.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                ye.months.forEachIndexed { i, s ->
                    val mm = i + 1
                    val isNow = mm == currentMonth
                    val isPeak = i == peakM && s.hours > 0.0
                    val raw = s.hours / maxH
                    Column(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Bottom,
                    ) {
                        GsText(
                            if (s.hours > 0) Engine.hoursShort(s.hours) else "",
                            modifier = Modifier.height(14.dp),
                            size = 9.5.sp,
                            color = if (isNow || isPeak) c.accentInk else c.fgDim,
                            weight = FontWeight.SemiBold,
                            num = true,
                            maxLines = 1,
                        )
                        Spacer(Modifier.height(4.dp))
                        val finalFrac = (if (s.hours > 0) raw.coerceAtLeast(0.04) else 0.012).toFloat()
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(112.dp * finalFrac)
                                .graphicsLayer {
                                    scaleY = growAnim.value
                                    transformOrigin = TransformOrigin(0.5f, 1f)
                                }
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 3.dp, bottomEnd = 3.dp))
                                .background(
                                    when {
                                        isNow -> Brush.verticalGradient(listOf(c.accent, c.accent2))
                                        isPeak -> Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.82f), c.accent.copy(alpha = 0.55f)))
                                        s.hours > 0 -> Brush.verticalGradient(listOf(c.accent.copy(alpha = 0.48f), c.accent.copy(alpha = 0.30f)))
                                        else -> Brush.verticalGradient(listOf(c.bar0, c.bar0))
                                    }
                                )
                        )
                    }
                }
            }
            if (switchPct != null) {
                Canvas(Modifier.fillMaxSize()) {
                    val x = size.width * switchPct.coerceIn(0f, 1f)
                    drawLine(
                        color = c.accent.copy(alpha = 0.6f),
                        start = Offset(x, 16.dp.toPx()),
                        end = Offset(x, size.height),
                        strokeWidth = 1.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 4.dp.toPx()), 0f),
                    )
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
                    color = c.fgDim,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun WeekdayBars(
    wd: DoubleArray,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    val maxV = (wd.maxOrNull() ?: 0.0).coerceAtLeast(1.0)
    val growAnim = rememberGrowAnim(wd.sum(), 700)
    val names = listOf("一", "二", "三", "四", "五", "六", "日")
    Column(modifier = modifier.fillMaxWidth()) {
        names.forEachIndexed { i, n ->
            val v = wd.getOrElse(i) { 0.0 }
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                GsText(n, modifier = Modifier.width(24.dp), size = 12.sp, color = c.fgDim)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(9.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(c.surface2)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .fillMaxWidth((v / maxV).toFloat().coerceIn(0f, 1f))
                            .graphicsLayer {
                                scaleX = growAnim.value
                                transformOrigin = TransformOrigin(0f, 0.5f)
                            }
                            .clip(RoundedCornerShape(99.dp))
                            .background(Brush.horizontalGradient(listOf(c.accent2, c.accent)))
                    )
                }
                GsText(
                    Engine.hours(v) + "h",
                    modifier = Modifier.width(52.dp),
                    size = 12.sp,
                    color = c.fgDim,
                    weight = FontWeight.SemiBold,
                    textAlign = TextAlign.End,
                    num = true,
                    maxLines = 1,
                )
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
