package cn.hgz.gongshi.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import java.time.LocalDate
import kotlin.math.round

@Composable
fun HomeScreen(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val c = gsColors
    val member = w.activeMember()
    val y = w.profile.year
    val now = LocalDate.now()
    val m = now.monthValue
    val inYear = now.year == y
    val ym = if (inYear) m else 12
    val ledger = data.ledger
    val ms = data.annual.months[ym - 1]
    val ys = data.annual
    val t = remember(now) { Engine.today(now) }
    val th = remember(data, t) { Engine.hoursOf(ledger, t) }
    val rate = remember(data, t) { Engine.rateFor(ledger, t) }
    val wage = remember(th, rate) { round(th * 2) * round(rate * 100) / 2 }
    val d = Engine.ymd(t)
    val all = w.isAllJobs()
    val goal = goalOf(member, y, ym)
    val gp = goalProgress(goal, ms.hours, ms.cents)
    val f = remember(data, now) { forecastFor(ledger, now) }
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val goalDone = gp?.done == true
    val pageActive = LocalPageActive.current
    val editingNote = vm.homeNoteDraft?.date == t
    val noteSwitchDuration = if (simpleAnim) 120 else 260
    BackHandler(enabled = editingNote && pageActive) { vm.discardHomeNoteDraft() }
    val riseTrigger = LocalRiseTrigger.current
    val goalReady = goalDone && pageActive && riseTrigger == 2 && !simpleAnim
    val ringPulse = remember { Animatable(1f) }
    LaunchedEffect(goalReady, data, gp?.raw) {
        if (goalReady) {
            ringPulse.snapTo(1f)
            ringPulse.animateTo(1.06f, tween(400, easing = FastOutSlowInEasing))
            ringPulse.animateTo(1f, tween(500, easing = FastOutSlowInEasing))
        } else if (!goalDone) {
            ringPulse.snapTo(1f)
        }
    }
    // Whatever the animation mode, reaching a new goal on the visible home page must always celebrate.
    LaunchedEffect(goalDone, pageActive, riseTrigger, data, gp?.raw) {
        if (goalDone && pageActive && riseTrigger == 2) {
            vm.consumeGoalCelebration()
        }
    }
    val stageScale by animateFloatAsState(
        targetValue = if (vm.chartOpen && !simpleAnim) 1.055f else 1f,
        animationSpec = tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing),
        label = "mstageScale",
    )

    CollapsingPage(
        titleSmall = "${member?.name ?: "我"} · $y 年",
        titleBold = "${if (inYear) m else ym} 月工时",
        editBadge = "改",
        onTitleClick = { vm.sheet = Sheet.Profile() },
        onRefresh = {
            vm.refresh()
            vm.showToast("数据已刷新")
        },
        trailing = {
            GsPill {
                GsText(if (all) "全部 ·" else "本月", size = 12.sp, color = c.fgDim, weight = FontWeight.Medium)
                GsText(
                    Engine.hours(ms.hours),
                    size = 15.sp,
                    color = c.accentInk,
                    weight = FontWeight.SemiBold,
                    num = true,
                )
                GsText("h", size = 12.sp, color = c.fgDim, weight = FontWeight.Medium)
            }
        },
    ) {
        ScreenWrap {
                if (all) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(Color(0x1A8B5CF6))
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        GsText(
                            "正在看全部单位合计，记工时前会先切回单个单位",
                            size = 12.sp,
                            color = if (c.isDark) Color(0xFFC4B5FD) else Color(0xFF7C3AED),
                            lineHeight = 18.sp,
                        )
                    }
                }

                // ---- 每月工时环形 + 展开 12 月 ----
                GsCard(staggerIndex = 1, onClick = { vm.chartOpen = !vm.chartOpen }) {
                    CardHeader("每月工时")
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                scaleX = stageScale * ringPulse.value
                                scaleY = stageScale * ringPulse.value
                                translationY = if (vm.chartOpen) (-2).dp.toPx() else 0f
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        MonthRing(
                            ye = ys,
                            inYear = inYear,
                            currentMonth = m,
                            modifier = Modifier.padding(top = 2.dp, bottom = 4.dp),
                            done = goalDone,
                        ) {
                            if (gp == null) {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    GsText(
                                        Engine.hours(ys.hours).removeSuffix(".0"),
                                        size = 44.sp,
                                        color = c.fg,
                                        weight = FontWeight(680),
                                        letterSpacing = (-1.4).sp,
                                        lineHeight = 46.sp,
                                        num = true,
                                        maxLines = 1,
                                    )
                                    GsText(
                                        "h",
                                        modifier = Modifier.padding(start = 2.dp, bottom = 7.dp),
                                        size = 19.sp,
                                        color = c.fgDim,
                                        weight = FontWeight.SemiBold,
                                    )
                                }
                            } else {
                                val curText = if (goal?.type == "money") {
                                    Engine.money(gp.cur * 100).removePrefix("¥")
                                } else {
                                    Engine.hours(gp.cur).removeSuffix(".0")
                                }
                                val targetText = if (goal?.type == "money") "¥${thousands(gp.target)}" else "${plainNum(gp.target)} h"
                                Column(
                                    modifier = Modifier.widthIn(max = 150.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    GsText(
                                        curText,
                                        size = 32.sp,
                                        color = if (gp.done) c.ok else c.fg,
                                        weight = FontWeight(700),
                                        letterSpacing = (-1).sp,
                                        num = true,
                                        maxLines = 1,
                                    )
                                    GsText(
                                        "目标 $targetText · ${Math.round(gp.raw * 100)}%",
                                        modifier = Modifier.padding(top = 3.dp),
                                        size = 10.5.sp,
                                        color = c.fgDim,
                                        maxLines = 1,
                                    )
                                    Box(
                                        modifier = Modifier
                                            .padding(top = 7.dp)
                                            .width(104.dp)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(99.dp))
                                            .background(c.track)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(gp.pct)
                                                .clip(RoundedCornerShape(99.dp))
                                                .background(if (gp.done) c.ok else c.accent)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    AnimatedVisibility(
                        visible = vm.chartOpen,
                        enter = if (simpleAnim) fadeIn(tween(100)) else fadeIn() + expandVertically(),
                        exit = if (simpleAnim) fadeOut(tween(100)) else fadeOut() + shrinkVertically(),
                    ) {
                        MonthBarRows(
                            months = ys.months,
                            inYear = inYear,
                            currentMonth = m,
                            modifier = Modifier.padding(top = 14.dp),
                        )
                    }
                    if (f.ok && inYear) {
                        GsText(
                            "按当前节奏，月底约 ${Engine.hours(f.attendH)} h",
                            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                            size = 11.5.sp,
                            color = c.fgFaint,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                if (inYear) {
                    // ---- 今天 ----
                    GsCard(staggerIndex = 2) {
                        AnimatedContent(
                            targetState = editingNote,
                            modifier = Modifier
                                .fillMaxWidth()
                                .animateContentSize(tween(noteSwitchDuration, easing = FastOutSlowInEasing)),
                            transitionSpec = {
                                fadeIn(tween(noteSwitchDuration, easing = FastOutSlowInEasing)) togetherWith
                                    fadeOut(tween(if (simpleAnim) 80 else 160, easing = FastOutSlowInEasing))
                            },
                            contentAlignment = Alignment.TopStart,
                            label = "todayNoteCard",
                        ) { editing ->
                            if (editing) {
                                InlineDayNoteEditor(vm, t)
                            } else {
                                Column(Modifier.fillMaxWidth()) {
                                    CardHeader("今天 · ${d.second} 月 ${d.third} 日 ${Engine.weekdayCN(t)}") {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .background(c.accentSoft)
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = null,
                                                    onClick = { vm.beginHomeNoteDraft(t) },
                                                )
                                                .padding(horizontal = 14.dp, vertical = 7.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            GsText("备注", size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 88.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(c.surface2)
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null,
                                                onClick = { vm.sheet = Sheet.Keypad(t) },
                                            )
                                    ) {
                                        Row(
                                            modifier = Modifier.align(Alignment.Center),
                                            verticalAlignment = Alignment.Bottom,
                                        ) {
                                            if (th > 0) {
                                                GsText(
                                                    Engine.hoursShort(th),
                                                    size = 48.sp,
                                                    color = c.fg,
                                                    weight = FontWeight(690),
                                                    letterSpacing = (-1.8).sp,
                                                    lineHeight = 50.sp,
                                                    num = true,
                                                )
                                                GsText(
                                                    "h",
                                                    modifier = Modifier.padding(start = 6.dp, bottom = 10.dp),
                                                    size = 17.sp,
                                                    color = c.fgDim,
                                                    weight = FontWeight.SemiBold,
                                                )
                                            } else {
                                                GsText(
                                                    "输入工时",
                                                    size = 22.sp,
                                                    color = c.fgFaint,
                                                    weight = FontWeight.Medium,
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(12.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(c.accentSoft)
                                                .padding(horizontal = 7.dp, vertical = 3.dp)
                                        ) {
                                            GsText(
                                                if (th > 0) "改" else "输入",
                                                size = 11.sp,
                                                color = c.accentInk,
                                                weight = FontWeight.SemiBold,
                                            )
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                    ) {
                                        listOf(7, 8, 9, 10, 11, 12).forEach { q ->
                                            val on = kotlin.math.abs(th - q) < 1e-9
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 42.dp)
                                                    .clip(RoundedCornerShape(11.dp))
                                                    .background(if (on) c.accentSoft else c.surface2)
                                                    .clickable(
                                                        interactionSource = remember { MutableInteractionSource() },
                                                        indication = null,
                                                        onClick = { vm.setTodayHours(q.toDouble()) },
                                                    ),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                GsText(
                                                    q.toString(),
                                                    size = 13.5.sp,
                                                    color = if (on) c.accentInk else c.fgDim,
                                                    weight = FontWeight.SemiBold,
                                                    num = true,
                                                )
                                            }
                                        }
                                    }
                                    Hint("可带小数（如 7.5），改完立刻入账")
                                    Row2(modifier = Modifier.padding(top = 14.dp)) {
                                        Column(Modifier.weight(1f)) {
                                            MoneyTile(
                                                label = "今日工资",
                                                cents = wage,
                                                suffix = "@" + Engine.moneyPlain(round(rate * 100)),
                                                highlight = true,
                                            )
                                        }
                                        Column(Modifier.weight(1f)) {
                                            MoneyTile(label = "本月应得", cents = ms.cents)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    // ---- 最近 7 天 ----
                    GsCard(staggerIndex = 3) {
                        CardHeader("最近 7 天")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            for (i in 6 downTo 0) {
                                val dd = now.minusDays(i.toLong())
                                val k = Engine.ds(dd.year, dd.monthValue, dd.dayOfMonth)
                                val h = Engine.hoursOf(ledger, k)
                                val wd = "日一二三四五六"[dd.dayOfWeek.value % 7].toString()
                                val on = h > 0
                                val isToday = k == t
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .background(if (on) c.accentSoft else c.surface2)
                                        .then(if (isToday) Modifier.border(2.dp, c.accent, RoundedCornerShape(11.dp)) else Modifier)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { vm.sheet = Sheet.DayEdit(k) },
                                        )
                                        .padding(top = 9.dp, bottom = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    GsText(wd, size = 10.5.sp, color = c.fgFaint)
                                    GsText(
                                        dd.dayOfMonth.toString(),
                                        modifier = Modifier.padding(top = 1.dp),
                                        size = 11.5.sp,
                                        color = c.fgDim,
                                    )
                                    GsText(
                                        if (on) Engine.hoursShort(h) else "·",
                                        modifier = Modifier.padding(top = 3.dp),
                                        size = 13.sp,
                                        color = if (on) c.accentInk else c.fg,
                                        weight = FontWeight.SemiBold,
                                        num = true,
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // 查看历史年份时隐藏今天与最近 7 天，避免跨年误记
                    GsCard(staggerIndex = 2) {
                        CardHeader("正在查看 $y 年")
                        GsText(
                            "历史年份不显示今天和最近 7 天，避免把当前日期的记录和这一年混在一起。",
                            size = 12.5.sp,
                            color = c.fgDim,
                            lineHeight = 19.sp,
                        )
                        GsButton(
                            "回到 ${now.year} 年",
                            onClick = { vm.switchYear(now.year) },
                            modifier = Modifier.padding(top = 14.dp),
                        )
                    }
                }
                // ---- 年度概览 ----
                GsCard(staggerIndex = 4) {
                    CardHeader("年度概览")
                    Row2 {
                        StatTile(
                            "全年工时",
                            Engine.hours(ys.hours),
                            modifier = Modifier.weight(1f),
                            unit = "h",
                        )
                        StatTile(
                            "出勤天数",
                            ys.days.toString(),
                            modifier = Modifier.weight(1f),
                            unit = "天",
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row2 {
                        MoneyTile(
                            label = "应得合计",
                            cents = ys.payCents,
                            modifier = Modifier.weight(1f),
                        )
                        MoneyTile(
                            label = "待发工资",
                            cents = ys.pendingCents,
                            modifier = Modifier.weight(1f),
                            valueColor = c.accentInk,
                        )
                    }
                }
            }
        }
}

@Composable
fun MoneyTile(
    label: String,
    cents: Double,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    highlight: Boolean = false,
    valueColor: Color = if (highlight) gsColors.accentInk else gsColors.fg,
) {
    val c = gsColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlight) c.accentSoft else c.surface2)
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        GsText(label, size = 11.5.sp, color = c.fgDim, letterSpacing = 0.4.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 3.dp)) {
            GsText(
                Engine.money(cents),
                size = 21.sp,
                color = valueColor,
                weight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
                num = true,
                maxLines = 1,
            )
            if (suffix != null) {
                GsText(
                    suffix,
                    modifier = Modifier.padding(start = 4.dp, bottom = 1.dp),
                    size = 10.5.sp,
                    color = c.fgDim,
                    maxLines = 1,
                )
            }
        }
    }
}
