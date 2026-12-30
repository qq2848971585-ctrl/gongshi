package cn.hgz.gongshi.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Sticky-header month detail page:
 * - Header image parallax at 0.5x while scrolling up and darkens gradually.
 * - Large title shrinks and flies into the top app bar; app bar background turns to frosted glass.
 * - Overscroll pull-down scales the header image up.
 * - Releasing around half-way always settles to collapsed or expanded by velocity/direction (never half-way).
 */
@Composable
fun MonthDetailSheet(vm: AppViewModel, month: Int) {
    val c = gsColors
    val data = vm.data
    val y = data.work.profile.year
    val ledger = remember(data) { Engine.viewOf(data.work) }
    val ms = remember(data, y, month) { Engine.monthStats(ledger, y, month) }
    val density = LocalDensity.current
    val headerH = with(density) { 260.dp.toPx() }
    val expandedThreshold = headerH * 0.55f
    val collapsedScroll = headerH * 0.72f
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var pullDown by remember { mutableFloatStateOf(0f) }
    var collapsing by remember { mutableStateOf(false) }
    var viewportH by remember { mutableFloatStateOf(1f) }
    val settle = remember { Animatable(0f) }

    // scroll offset in px (0 = expanded, collapsedScroll = collapsed header).
    val scrollPx = scrollState.value.toFloat()
    val t = (scrollPx / collapsedScroll).coerceIn(0f, 1f)
    val titleAbsorb = t
    val headerAlpha = t

    // Overscroll pull-down: scale header image.
    val overscrollScale = 1f + (pullDown / headerH).coerceIn(0f, 0.25f) * 0.18f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .onSizeChanged { viewportH = it.height.toFloat().coerceAtLeast(1f) }
            .pointerInput(viewportH) {
                detectVerticalDragGestures(
                    onDragStart = { collapsing = true },
                    onVerticalDrag = { change, drag ->
                        change.consume()
                        val atTop = scrollState.value <= 1
                        if (atTop && drag > 0f) {
                            pullDown = (pullDown + drag * 0.9f).coerceAtMost(headerH * 0.5f)
                        } else if (atTop && drag < 0f) {
                            val dy = -drag
                            scrollState.dispatchRawDelta(dy)
                        } else {
                            pullDown = 0f
                            scrollState.dispatchRawDelta(-drag)
                        }
                    },
                    onDragEnd = {
                        collapsing = false
                        if (pullDown > headerH * 0.18f) {
                            scope.launch {
                                settle.snapTo(pullDown)
                                settle.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 520f)) {
                                    pullDown = value
                                }
                            }
                        } else pullDown = 0f
                        // Snap header to collapsed or expanded based on scroll position/direction; never stop half-way.
                        val cur = scrollState.value.toFloat()
                        val target = if (cur >= collapsedScroll * 0.5f) collapsedScroll.roundToInt() else 0
                        scope.launch {
                            val a = Animatable(cur)
                            a.animateTo(target.toFloat(), spring(dampingRatio = 0.82f, stiffness = 360f)) {
                                scrollState.dispatchRawDelta(value - scrollState.value)
                            }
                        }
                    },
                    onDragCancel = {
                        collapsing = false
                        pullDown = 0f
                    },
                )
            }
    ) {
        // Scrollable content provides the scroll range; header is drawn separately with parallax.
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(bottom = 32.dp),
        ) {
            // Placeholder spacer matching header height so content starts below the image.
            Spacer(Modifier.height(260.dp))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                GsCard(staggerIndex = 0) {
                    CardHeader("${y} 年 ${ms.m} 月 · 本月概况")
                    Row2 {
                        StatTile("本月工时", Engine.hours(ms.hours), modifier = Modifier.weight(1f), unit = "h", highlight = true)
                        StatTile("出勤天数", ms.days.toString(), modifier = Modifier.weight(1f), unit = "天")
                    }
                    Spacer(Modifier.height(10.dp))
                    Row2 {
                        StatTile("日均工时", if (ms.days > 0) Engine.hours(ms.avg) else "—", modifier = Modifier.weight(1f), unit = if (ms.days > 0) "h" else null)
                        MoneyTile("本月应得", ms.cents, modifier = Modifier.weight(1f))
                    }
                }
                GsCard(staggerIndex = 1) {
                    CardHeader("当月记录预览")
                    GsText(
                        "共 ${ms.days} 天有工时记录，月工资 ${Engine.money(ms.cents)}；完整逐日编辑请返回日历页。",
                        size = 12.5.sp,
                        color = c.fgDim,
                        lineHeight = 20.sp,
                    )
                }
            }
        }

        // Header image with 0.5x parallax + darkening overlay + pull-down zoom.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(RoundedCornerShape(bottomStart = (18f - 8f * headerAlpha).dp, bottomEnd = (18f - 8f * headerAlpha).dp))
                .graphicsLayer {
                    val parallax = scrollPx * 0.5f
                    translationY = parallax + pullDown * 0.6f
                    scaleX = overscrollScale
                    scaleY = overscrollScale
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 0f)
                }
                .drawWithContent {
                    val p = headerAlpha
                    val shift = (scrollPx * 0.5f) / headerH
                    // Gradient "header image" (no bitmap asset), moves at 0.5x via parallax offset.
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(c.accent, c.accent2, c.surface),
                            start = Offset(size.width * 0.2f, size.height * (0.4f - shift)),
                            end = Offset(size.width * 0.8f, size.height * (1.1f - shift)),
                        )
                    )
                    // Decorative ring/circle motif shifting with parallax.
                    drawCircle(
                        color = Color.White.copy(alpha = 0.14f),
                        radius = size.minDimension * 0.36f,
                        center = Offset(size.width * 0.78f, size.height * (0.34f - shift)),
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.10f),
                        radius = size.minDimension * 0.20f,
                        center = Offset(size.width * 0.25f, size.height * (0.62f - shift)),
                    )
                    drawContent()
                    // Darkening overlay grows as header collapses.
                    drawRect(color = Color.Black.copy(alpha = 0.42f * headerAlpha))
                    drawRect(color = c.bg.copy(alpha = 0.22f * headerAlpha))
                }
        )

        // Collapsing large title: shrinks + flies up into app bar.
        val density = LocalDensity.current
        val bigSize = with(density) { (30f - 16f * titleAbsorb).sp.value }
        Box(
            modifier = Modifier
                .statusBarsPadding()
                .padding(top = (210.dp - 196.dp * titleAbsorb).coerceAtLeast(4.dp))
                .padding(start = 20.dp, end = 20.dp)
                .graphicsLayer {
                    val sc = 1f - 0.28f * titleAbsorb
                    scaleX = sc
                    scaleY = sc
                    transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0f, 0.5f)
                }
        ) {
            Column {
                GsText(
                    "${y} 年",
                    size = (13f - 4f * titleAbsorb).sp,
                    color = if (titleAbsorb > 0.5f) c.fgDim else Color.White.copy(alpha = 0.85f),
                    weight = FontWeight.Medium,
                )
                GsText(
                    "${ms.m} 月明细",
                    size = bigSize.sp,
                    color = if (titleAbsorb > 0.62f) c.fg else Color.White,
                    weight = FontWeight.Bold,
                    letterSpacing = (-0.5f + 0.3f * titleAbsorb).sp,
                )
            }
        }

        // Top navigation bar: background fades to frosted glass; back + compact title fade in.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .background(
                    Color.Transparent
                )
                .drawWithContent {
                    val glass = titleAbsorb.coerceIn(0f, 1f)
                    if (glass > 0.001f) {
                        drawRect(
                            color = (if (c.isDark) Color(0xFF1F1814) else Color(0xFFFBF7F2))
                                .copy(alpha = 0.78f * glass)
                        )
                        drawLine(
                            color = c.line.copy(alpha = 0.5f * glass),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.dp.toPx(),
                        )
                    }
                    drawContent()
                },
            contentAlignment = Alignment.CenterStart,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(Color.Black.copy(alpha = 0.22f * (1f - titleAbsorb)))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { vm.closeSheet() },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    GsText("‹", size = 22.sp, color = if (titleAbsorb > 0.55f) c.fg else Color.White, weight = FontWeight.Medium)
                }
                if (titleAbsorb > 0.55f) {
                    val a = ((titleAbsorb - 0.55f) / 0.45f).coerceIn(0f, 1f)
                    GsText(
                        "${ms.m} 月明细",
                        modifier = Modifier.graphicsLayer { alpha = a },
                        size = 17.sp,
                        color = c.fg,
                        weight = FontWeight.SemiBold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}
