package cn.hgz.gongshi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.dayHasRecord
import java.time.LocalDate
import kotlin.math.round

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalendarScreen(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val c = gsColors
    val ledger = data.ledger
    val y = vm.calYear
    val m = vm.calMonth
    val ms = remember(data, y, m) { Engine.monthStats(ledger, y, m) }
    val now = LocalDate.now()
    val t = remember(now) { Engine.today(now) }
    val calMode = vm.calMode
    val availableYears = remember(data, now.year) { (data.recordYears + now.year).distinct().sorted() }
    val chipYears = remember(availableYears, y) {
        if (y in availableYears) availableYears else (availableYears + y).distinct().sorted()
    }
    val hasYearData = remember(data, y) { y in data.recordYears }

    Box(Modifier.fillMaxSize()) {
        CollapsingPage(
            titleSmall = "工时记录",
            titleBold = if (calMode == "cal") "日历" else "明细",
            onRefresh = {
                vm.refresh()
                vm.showToast("数据已刷新")
            },
            trailing = {
                GsPill {
                    GsText(if (calMode == "cal") "点格子改工时" else "长按可删", size = 12.sp, color = c.fgDim)
                }
            },
        ) {
                ScreenWrap {
                    GsSeg(
                        options = listOf("日历", "明细"),
                        selectedIndex = if (calMode == "cal") 0 else 1,
                        onSelect = { vm.switchCalMode(if (it == 0) "cal" else "list") },
                    )
                    YearChipRow(
                        years = chipYears,
                        availableYears = availableYears,
                        selected = y,
                        onSelect = { vm.switchYear(it) },
                        modifier = Modifier.padding(top = 10.dp, bottom = 12.dp),
                    )
                    if (!hasYearData) {
                        EmptyYearNotice(year = y, modifier = Modifier.padding(bottom = 12.dp))
                    }
                    if (calMode == "cal") {
                        CalendarCard(vm, ledger, y, m, ms, t)
                    } else {
                        DetailListCard(vm, ledger)
                    }
                }
        }
        // 批量选择底部操作条
        AnimatedVisibility(
            visible = vm.calSelecting,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 10.dp, end = 10.dp, bottom = 90.dp),
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            SelectionBar(vm, ledger)
        }
    }
}

@Composable
private fun YearChipRow(
    years: List<Int>,
    availableYears: List<Int>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    Row(
        modifier = modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        years.forEach { year ->
            val active = year == selected
            val isBlankTemp = year !in availableYears
            val shape = RoundedCornerShape(99.dp)
            val bg = if (active) c.accent else if (isBlankTemp) Color.Transparent else c.surface2
            var base = Modifier
                .heightIn(min = 36.dp)
                .clip(shape)
                .background(bg)
            if (isBlankTemp && !active) {
                base = base.drawBehind {
                    drawRoundRect(
                        color = c.fgFaint,
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            } else if (isBlankTemp && active) {
                base = base.drawBehind {
                    drawRoundRect(
                        color = c.onPrimary.copy(alpha = 0.85f),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())),
                        ),
                        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
                    )
                }
            }
            Box(
                modifier = base
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(year) },
                    )
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText(
                    if (isBlankTemp) "$year 年（空）" else "$year 年",
                    size = 12.5.sp,
                    color = if (active) c.onPrimary else if (isBlankTemp) c.fgFaint else c.fg,
                    weight = if (active) FontWeight.SemiBold else FontWeight.Medium,
                    num = true,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun EmptyYearNotice(year: Int, modifier: Modifier = Modifier) {
    val c = gsColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface2)
            .padding(horizontal = 14.dp, vertical = 11.dp),
    ) {
        GsText("$year 年暂无记录", size = 13.5.sp, color = c.fg, weight = FontWeight.SemiBold)
        GsText(
            "保存第一条工时、备注、报销、发薪或扣款后，会出现在年份按钮中。",
            modifier = Modifier.padding(top = 3.dp),
            size = 11.5.sp,
            color = c.fgDim,
            lineHeight = 17.sp,
        )
    }
}

@Composable
private fun CalendarCard(
    vm: AppViewModel,
    ledger: cn.hgz.gongshi.engine.Ledger,
    y: Int,
    m: Int,
    ms: cn.hgz.gongshi.engine.MonthStats,
    t: String,
) {
    val c = gsColors
    val first = LocalDate.of(y, m, 1)
    val lead = first.dayOfWeek.value - 1
    val n = Engine.daysInMonth(y, m)
    val totalCells = ((lead + n + 6) / 7) * 7
    GsCard(staggerIndex = 1, padding = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GsText(
                "$y 年 $m 月",
                modifier = Modifier.weight(1f),
                size = 16.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                num = true,
                letterSpacing = (-0.3).sp,
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 38.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(if (vm.calSelecting) c.accent else c.surface2)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { vm.toggleSelecting() },
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GsText(
                        if (vm.calSelecting) "完成" else "批量",
                        size = 12.sp,
                        color = if (vm.calSelecting) c.onPrimary else c.fgDim,
                        weight = FontWeight.SemiBold,
                    )
                }
                IconButton("‹", onClick = { vm.calPrev() }, size = 38.dp)
                IconButton("›", onClick = { vm.calNext() }, size = 38.dp)
            }
        }
        Row(Modifier.fillMaxWidth().padding(bottom = 6.dp)) {
            listOf("一", "二", "三", "四", "五", "六", "日").forEach { d ->
                GsText(
                    d,
                    modifier = Modifier.weight(1f),
                    size = 11.sp,
                    color = c.fgFaint,
                    textAlign = TextAlign.Center,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            var idx = 0
            while (idx < totalCells) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    for (col in 0 until 7) {
                        val pos = idx + col
                        val dayNum = pos - lead + 1
                        if (pos < lead || dayNum > n) {
                            Box(Modifier.weight(1f).aspectRatio(1f / 1.06f))
                        } else {
                            val k = Engine.ds(y, m, dayNum)
                            val rec = ledger.days[k]
                            val h = Engine.hoursOf(ledger, k)
                            val note = rec?.note ?: ""
                            val picked = vm.calSelecting && k in vm.selectedDates
                            val isToday = k == t
                            val future = k > t
                            val over = h > 8
                            val bg = when {
                                picked -> c.accent
                                over -> c.accentSoft
                                else -> c.surface2
                            }
                            val dimAlpha = when {
                                picked -> 1f
                                future && vm.calSelecting -> 0.75f
                                future -> 0.5f
                                else -> 1f
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f / 1.06f)
                                    .alpha(dimAlpha)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .then(
                                        if (isToday && !picked) Modifier.border(2.dp, c.accent, RoundedCornerShape(12.dp))
                                        else Modifier
                                    )
                                    .combinedClickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = {
                                            if (vm.calSelecting) vm.togglePick(k)
                                            else vm.sheet = Sheet.DayEdit(k)
                                        },
                                        onLongClick = {
                                            if (!vm.calSelecting) vm.sheet = Sheet.QuickFill(k)
                                        },
                                    )
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 3.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    GsText(
                                        dayNum.toString(),
                                        modifier = Modifier.fillMaxWidth().padding(top = 6.dp, start = 6.dp),
                                        size = 10.5.sp,
                                        color = if (picked) Color.White else c.fgFaint,
                                        maxLines = 1,
                                    )
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth(),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        GsText(
                                            if (h > 0) Engine.hoursShort(h) else "·",
                                            size = if (h > 0) 13.5.sp else 12.sp,
                                            color = when {
                                                picked -> Color.White
                                                over -> c.accentInk
                                                h > 0 -> c.fg
                                                else -> c.fgFaint
                                            },
                                            weight = if (h > 0) FontWeight.SemiBold else FontWeight.Normal,
                                            num = true,
                                            maxLines = 1,
                                        )
                                    }
                                    if (note.isNotEmpty() || !rec?.costs.isNullOrEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .padding(bottom = 5.dp)
                                                .size(4.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(if (picked) Color.White else c.accent)
                                        )
                                    } else {
                                        Spacer(Modifier.height(9.dp))
                                    }
                                }
                                if (picked) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(5.dp)
                                            .size(12.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(Color.White)
                                            .border(3.dp, c.accent, RoundedCornerShape(50))
                                    )
                                }
                            }
                        }
                    }
                }
                idx += 7
            }
        }
        GsDivider(modifier = Modifier.padding(top = 14.dp), dashed = true)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            GsText(
                Engine.hours(ms.hours),
                size = 22.sp,
                color = c.fg,
                weight = FontWeight(680),
                letterSpacing = (-0.6).sp,
                num = true,
            )
            GsText(
                "小时 · ${ms.days} 天 · 日均 ${if (ms.days > 0) Engine.hours(ms.avg) else "—"}",
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp).weight(1f),
                size = 12.5.sp,
                color = c.fgDim,
            )
            GsText(
                Engine.money(ms.cents),
                modifier = Modifier.padding(bottom = 1.dp),
                size = 16.sp,
                color = c.accentInk,
                weight = FontWeight.SemiBold,
                num = true,
            )
        }
    }
}

@Composable
private fun DetailListCard(vm: AppViewModel, ledger: cn.hgz.gongshi.engine.Ledger) {
    val c = gsColors
    val filters = listOf("all" to "全部", "month" to "本月", "over8" to "超8h", "note" to "有备注")
    val filterIdx = filters.indexOfFirst { it.first == vm.filter }.coerceAtLeast(0)
    val year = vm.calYear
    val prefix = year.toString() + "-" + Engine.pad(vm.calMonth)
    val keys = ledger.days.keys.filter { k ->
        if (!k.startsWith("$year-")) return@filter false
        val e = ledger.days[k]
        val h = Engine.hoursOf(ledger, k)
        val n = e?.note ?: ""
        if (e == null || !dayHasRecord(e)) return@filter false
        when (vm.filter) {
            "over8" -> h > 8
            "note" -> n.isNotEmpty()
            "month" -> k.startsWith(prefix)
            else -> true
        }
    }.sortedDescending()
    val totalHours = keys.sumOf { Engine.hoursOf(ledger, it) }
    val totalCents = keys.sumOf { Engine.dayCents(ledger, it) }

    GsCard(staggerIndex = 1) {
        GsSeg(
            options = filters.map { it.second },
            selectedIndex = filterIdx,
            onSelect = { vm.switchFilter(filters[it].first) },
            small = true,
            modifier = Modifier.padding(bottom = 14.dp),
        )
        if (keys.isEmpty()) {
            EmptyState("这个筛选下还没有记录")
        } else {
            keys.forEachIndexed { i, k ->
                val e = ledger.days[k]
                val h = Engine.hoursOf(ledger, k)
                val rate = Engine.rateFor(ledger, k)
                val d = Engine.ymd(k)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { vm.sheet = Sheet.DayEdit(k) },
                        )
                        .padding(vertical = 12.dp, horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(Modifier.width(52.dp)) {
                        GsText(
                            "${d.second}/${d.third}",
                            size = 14.5.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                        GsText(Engine.weekdayCN(k), size = 11.sp, color = c.fgFaint)
                    }
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            GsText(
                                if (h > 0) "${Engine.hours(h)} h" else "0 h",
                                size = 14.sp,
                                color = c.fg,
                                weight = FontWeight.SemiBold,
                                num = true,
                            )
                            if (h > 8) {
                                Box(
                                    modifier = Modifier
                                        .padding(start = 6.dp)
                                        .clip(RoundedCornerShape(99.dp))
                                        .background(c.accentSoft)
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                ) {
                                    GsText("超 8h", size = 10.5.sp, color = c.accentInk, weight = FontWeight.Medium)
                                }
                            }
                        }
                        GsText(
                            e?.note?.takeIf { it.isNotEmpty() } ?: if (!e?.costs.isNullOrEmpty()) "报销 ${Engine.money(Engine.dayCostCents(ledger, k))}" else ("时薪 " + Engine.moneyPlain(round(rate * 100))),
                            modifier = Modifier.padding(top = 1.dp),
                            size = 11.5.sp,
                            color = c.fgDim,
                            maxLines = 1,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        GsText(
                            Engine.money(Engine.dayCents(ledger, k)),
                            size = 15.sp,
                            color = if (h > 0) c.fg else c.fgFaint,
                            weight = if (h > 0) FontWeight.SemiBold else FontWeight.Normal,
                            num = true,
                        )
                        GsText(
                            "@" + Engine.moneyPlain(round(rate * 100)),
                            modifier = Modifier.padding(top = 1.dp),
                            size = 11.5.sp,
                            color = c.accentInk,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                    }
                }
                if (i != keys.lastIndex) GsDivider()
            }
        }
        Spacer(Modifier.height(12.dp))
        GsDivider(dashed = true)
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            GsText(
                Engine.hours(totalHours),
                size = 22.sp,
                color = c.fg,
                weight = FontWeight(680),
                letterSpacing = (-0.6).sp,
                num = true,
            )
            GsText(
                "小时 · ${keys.size} 条",
                modifier = Modifier.padding(start = 8.dp, bottom = 2.dp).weight(1f),
                size = 12.5.sp,
                color = c.fgDim,
            )
            GsText(
                Engine.money(totalCents),
                modifier = Modifier.padding(bottom = 1.dp),
                size = 16.sp,
                color = c.accentInk,
                weight = FontWeight.SemiBold,
                num = true,
            )
        }
    }
}

@Composable
private fun SelectionBar(vm: AppViewModel, ledger: cn.hgz.gongshi.engine.Ledger) {
    val c = gsColors
    val n = vm.selectedDates.size
    val over = vm.selectedDates.count { k ->
        val e = ledger.days[k]
        e != null && (e.hours > 0 || e.note.isNotEmpty())
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(20.dp), clip = false)
            .clip(RoundedCornerShape(20.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Column(Modifier.weight(1f)) {
            GsText("已选 $n 天", size = 13.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
            if (over > 0) {
                GsText("将覆盖 $over 天", size = 10.5.sp, color = c.fgDim, maxLines = 1)
            }
        }
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(12.dp))
                .background(c.surface2)
                .padding(horizontal = 7.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BasicTextField(
                value = vm.selVal,
                onValueChange = { raw ->
                    vm.selVal = raw.filter { it.isDigit() || it == '.' }.take(5)
                },
                modifier = Modifier.width(46.dp),
                textStyle = TextStyle(color = c.fg, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.Center),
                singleLine = true,
                cursorBrush = SolidColor(c.accent),
                decorationBox = { inner ->
                    Box(contentAlignment = Alignment.Center) {
                        if (vm.selVal.isEmpty()) GsText("8", size = 15.sp, color = c.fgFaint)
                        inner()
                    }
                },
            )
            GsText("h", size = 12.sp, color = c.fgDim, modifier = Modifier.padding(start = 2.dp))
        }
        BarButton("全月", ghost = true, onClick = { vm.selectAllMonth() })
        BarButton("填入", primary = true, enabled = n > 0, onClick = { vm.batchFill() })
        BarButton("取消", ghost = true, onClick = { vm.cancelSelect() })
    }
}

@Composable
private fun BarButton(
    text: String,
    onClick: () -> Unit,
    primary: Boolean = false,
    ghost: Boolean = false,
    enabled: Boolean = true,
) {
    val c = gsColors
    Box(
        modifier = Modifier
            .graphicsLayer { alpha = if (enabled) 1f else 0.45f }
            .clip(RoundedCornerShape(12.dp))
            .background(if (primary) c.accent else if (ghost) Color.Transparent else c.surface2)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = if (ghost) 7.dp else 12.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        GsText(
            text,
            size = 13.sp,
            color = if (primary) c.onPrimary else if (ghost) c.fgDim else c.fg,
            weight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}
