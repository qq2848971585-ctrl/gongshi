package cn.hgz.gongshi.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Deduction
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Ledger
import cn.hgz.gongshi.engine.Payout
import cn.hgz.gongshi.engine.Rate
import java.time.LocalDate
import java.util.Locale
import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

@Composable
fun WageScreen(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val c = gsColors
    val member = w.activeMember()
    val y = w.profile.year
    val ledger = remember(data) { Engine.viewOf(w) }
    val ys = remember(data, y) { Engine.yearStats(ledger, y) }
    val segs = remember(data, y) { Engine.segments(ledger, y) }
    val today = LocalDate.now()
    val cur = remember(data, today) { Engine.rateFor(ledger, Engine.today(now = today)) }
    val f = remember(data, today) { forecastFor(ledger, today) }

    val rateKey = remember(
        w.meta.activeMember, w.meta.activeJob, y,
        ledger.rates.joinToString("|") { "${it.effectiveFrom}:${it.rate}" },
    ) { ledger.rates.joinToString("|") { "${it.effectiveFrom}:${it.rate}" } }
    val sortedRates = remember(rateKey) { ledger.rates.sortedBy { it.effectiveFrom } }
    val initBase = sortedRates.firstOrNull()?.let { String.format(Locale.US, "%.2f", it.rate) } ?: ""
    val initNew = if (sortedRates.size > 1) String.format(Locale.US, "%.2f", sortedRates.last().rate) else ""
    val initDate = if (sortedRates.size > 1) sortedRates.last().effectiveFrom else ""
    var base by remember(rateKey) { mutableStateOf(initBase) }
    var newRate by remember(rateKey) { mutableStateOf(initNew) }
    var date by remember(rateKey) { mutableStateOf(initDate) }

    PullRefreshBox(onRefresh = {
        vm.refresh()
        vm.showToast("数据已刷新")
    }) {
        PageColumn {
            TopBar(
                titleSmall = "工资",
                titleBold = "待发 ${Engine.money(ys.pendingCents)}",
                trailing = {
                    GsPill {
                        GsText("现时薪", size = 12.sp, color = c.fgDim)
                        GsText(
                            Engine.moneyPlain(round(cur * 100)),
                            size = 14.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                    }
                },
            )
            ScreenWrap {
                // Hero
                HeroCard(ys, f, member, vm)

                // 4 格
                GsCard(staggerIndex = 1) {
                    Row2 {
                        MoneyTile(
                            label = "应得合计",
                            cents = ys.payCents,
                            modifier = Modifier.weight(1f),
                        )
                        MoneyTile(
                            label = "已发",
                            cents = ys.paidCents,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row2 {
                        MoneyTile(
                            label = "扣款",
                            cents = ys.deductCents,
                            modifier = Modifier.weight(1f),
                            valueColor = if (ys.deductCents > 0) c.warn else c.fg,
                        )
                        MoneyTile(
                            label = "待发",
                            cents = ys.pendingCents,
                            modifier = Modifier.weight(1f),
                            valueColor = c.accentInk,
                        )
                    }
                }

                // 时薪与调薪
                GsCard(staggerIndex = 2) {
                    CardHeader("时薪与调薪") {
                        LinkText("多档编辑 ›", onClick = { vm.sheet = Sheet.Rates })
                    }
                    GsField(
                        label = "原时薪（元 / 小时）",
                        value = base,
                        onValueChange = { base = decimalFilter(it) },
                        placeholder = "18.75",
                        numeric = true,
                    )
                    Row2 {
                        GsField(
                            label = "调薪后时薪",
                            value = newRate,
                            onValueChange = { newRate = decimalFilter(it) },
                            modifier = Modifier.weight(1f),
                            placeholder = "不涨就留空",
                            numeric = true,
                        )
                        DateInputField(
                            label = "调薪日",
                            value = date,
                            onChange = { date = it },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    GsButton(
                        "保存并重算",
                        onClick = {
                            vm.saveRateForm(
                                base = base.trim().toDoubleOrNull(),
                                nw = newRate.trim().toDoubleOrNull(),
                                dt = date.trim(),
                            )
                        },
                    )
                    Hint("从调薪日当天起整天按新时薪计算，之前的日子仍按原时薪；留空表示这一年不涨薪。")
                    if (segs.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        segs.forEachIndexed { i, s ->
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Column(Modifier.width(56.dp)) {
                                    GsText(
                                        Engine.moneyPlain(round(s.rate * 100)),
                                        size = 14.5.sp,
                                        color = c.fg,
                                        weight = FontWeight.SemiBold,
                                        num = true,
                                    )
                                    GsText("${s.from.substring(5)}起", size = 11.sp, color = c.fgFaint)
                                }
                                Column(Modifier.weight(1f)) {
                                    GsText(
                                        "${Engine.hours(s.hours)} h",
                                        size = 14.sp,
                                        color = c.fg,
                                        weight = FontWeight.SemiBold,
                                        num = true,
                                    )
                                    GsText(
                                        "${s.days} 天 · 至 ${s.to.substring(5)}",
                                        size = 11.5.sp,
                                        color = c.fgDim,
                                    )
                                }
                                GsText(
                                    Engine.money(s.cents),
                                    size = 15.sp,
                                    color = c.fg,
                                    weight = FontWeight.SemiBold,
                                    num = true,
                                )
                            }
                            if (i != segs.lastIndex) GsDivider()
                        }
                    }
                }

                // 发薪记录
                GsCard(staggerIndex = 3) {
                    CardHeader("发薪记录") {
                        LinkText("+ 记一笔", onClick = { vm.sheet = Sheet.Pay })
                    }
                    val pays = ledger.payouts.sortedByDescending { it.date }
                    if (pays.isEmpty()) {
                        EmptyState("还没有发薪记录")
                    } else {
                        pays.forEachIndexed { i, p ->
                            PayoutRow(p, onDelete = { vm.confirmDeletePayout(p) })
                            if (i != pays.lastIndex) GsDivider()
                        }
                    }
                }

                // 扣款项
                GsCard(staggerIndex = 4) {
                    CardHeader("扣款项") {
                        LinkText("+ 记一笔", onClick = { vm.sheet = Sheet.Ded })
                    }
                    val deds = ledger.deductions.sortedByDescending { it.date }
                    if (deds.isEmpty()) {
                        EmptyState("还没有扣款记录，借支、餐费、社保记这里")
                    } else {
                        deds.forEachIndexed { i, p ->
                            DeductionRow(p, onDelete = { vm.confirmDeleteDeduction(p) })
                            if (i != deds.lastIndex) GsDivider()
                        }
                    }
                    if (ys.deductCents > 0) {
                        GsDivider(modifier = Modifier.padding(top = 10.dp))
                        Row(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalAlignment = Alignment.Bottom,
                        ) {
                            GsText("本年扣款合计", size = 12.5.sp, color = c.fgDim)
                            GsText(
                                Engine.money(ys.deductCents),
                                modifier = Modifier.padding(start = 4.dp),
                                size = 15.5.sp,
                                color = c.fg,
                                weight = FontWeight.SemiBold,
                                num = true,
                            )
                            GsText(" · 已从待发里扣掉", size = 12.5.sp, color = c.fgDim)
                        }
                    }
                }

                // 月度工资条
                GsCard(staggerIndex = 5) {
                    CardHeader("月度工资条") {
                        GsText("12 个月", size = 12.5.sp, color = c.fgDim)
                    }
                    ys.months.forEachIndexed { i, s ->
                        val has = s.hours > 0.0
                        val pct = if (ys.hours > 0) String.format(Locale.US, "%.1f", s.hours / ys.hours * 100) else "0.0"
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Column(Modifier.width(52.dp)) {
                                GsText("${s.m} 月", size = 14.5.sp, color = c.fg, weight = FontWeight.SemiBold)
                                GsText("${s.days} 天", size = 11.sp, color = c.fgFaint)
                            }
                            Column(Modifier.weight(1f)) {
                                GsText(
                                    "${Engine.hours(s.hours)} h",
                                    size = 14.sp,
                                    color = c.fg,
                                    weight = FontWeight.SemiBold,
                                    num = true,
                                )
                                GsText("占全年 $pct%", size = 11.5.sp, color = c.fgDim)
                            }
                            GsText(
                                Engine.money(s.cents),
                                size = 15.sp,
                                color = if (has) c.fg else c.fgFaint,
                                weight = if (has) FontWeight.SemiBold else FontWeight.Normal,
                                num = true,
                            )
                        }
                        if (i != ys.months.lastIndex) GsDivider()
                    }
                }
            }
        }
    }
}

private fun decimalFilter(s: String): String =
    s.filter { it.isDigit() || it == '.' }.take(9)

@Composable
private fun HeroCard(
    ys: cn.hgz.gongshi.engine.YearStats,
    f: Forecast,
    member: cn.hgz.gongshi.engine.Member?,
    vm: AppViewModel,
) {
    val c = gsColors
    val shape = RoundedCornerShape(20.dp)
    val paidPct = if (ys.payCents > 0) (ys.paidCents / ys.payCents * 100).coerceIn(0.0, 100.0) else 0.0
    val dedPct = if (ys.payCents > 0) (ys.deductCents / ys.payCents * 100).coerceIn(0.0, 100.0) else 0.0
    val pendingPct = if (ys.payCents > 0) (ys.pendingCents / ys.payCents * 100).coerceIn(0.0, 100.0) else 0.0
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 14.dp)
            .then(riseModifier(0, tilt = true, maxDeg = 5f))
            .shadow(
                elevation = if (c.isDark) 4.dp else 8.dp,
                shape = shape,
                clip = false,
                ambientColor = if (c.isDark) Color.Black else Color(0x331C1917),
                spotColor = if (c.isDark) Color.Black else Color(0x331C1917),
            )
            .clip(shape)
            .background(Brush.linearGradient(listOf(c.accentSoft, c.surface)))
            .border(1.dp, c.accent.copy(alpha = 0.18f), shape)
            .padding(start = 18.dp, end = 18.dp, top = 20.dp, bottom = 16.dp)
    ) {
        GsText(
            "待发工资",
            size = 12.sp,
            color = c.accentInk,
            weight = FontWeight.SemiBold,
            letterSpacing = 1.2.sp,
        )
        AnimatedMoney(
            cents = ys.pendingCents,
            modifier = Modifier.padding(top = 8.dp),
            size = 42.sp,
            color = c.fg,
            weight = FontWeight.Bold,
        )
        GsText(
            "应得 ${Engine.money(ys.payCents)} − 已发 ${Engine.money(ys.paidCents)}" +
                (if (ys.deductCents > 0) " − 扣款 ${Engine.money(ys.deductCents)}" else ""),
            modifier = Modifier.padding(top = 9.dp),
            size = 12.sp,
            color = c.fgDim,
            letterSpacing = 0.1.sp,
        )
        HeroProgressBar(
            fraction = if (ys.payCents > 0) (ys.paidCents / ys.payCents).toFloat().coerceIn(0f, 1f) else 0f,
            modifier = Modifier.padding(top = 15.dp),
        )
        GsText(
            if (f.ok) forecastLine(f, member) else "本月还没记录，先记一笔再看预测",
            modifier = Modifier.padding(top = 12.dp),
            size = 12.sp,
            color = c.fgDim,
            lineHeight = 18.sp,
        )
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            GsText(
                "已发 " + String.format(Locale.US, "%.1f", paidPct) + "%",
                size = 11.sp,
                color = c.fgDim,
            )
            if (ys.deductCents > 0) {
                GsText(
                    "扣款 " + String.format(Locale.US, "%.1f", dedPct) + "%",
                    size = 11.sp,
                    color = c.fgDim,
                )
            }
            GsText(
                "待发 " + String.format(Locale.US, "%.1f", pendingPct) + "%",
                size = 11.sp,
                color = c.fgDim,
            )
        }
    }
}

@Composable
private fun PayoutRow(p: Payout, onDelete: () -> Unit) {
    val c = gsColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.width(52.dp)) {
            GsText(
                if (p.date.length >= 5) p.date.substring(5) else p.date,
                size = 14.5.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                num = true,
            )
            GsText(p.method.ifBlank { "发薪" }, size = 11.sp, color = c.fgFaint, maxLines = 1)
        }
        Column(Modifier.weight(1f)) {
            GsText(
                Engine.money(round(p.amount * 100)),
                size = 14.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                num = true,
            )
            GsText(p.note.ifBlank { "已到账" }, size = 11.5.sp, color = c.fgDim, maxLines = 1)
        }
        IconButton("✕", onClick = onDelete, size = 36.dp)
    }
}

@Composable
private fun DeductionRow(p: Deduction, onDelete: () -> Unit) {
    val c = gsColors
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.width(52.dp)) {
            GsText(
                if (p.date.length >= 5) p.date.substring(5) else p.date,
                size = 14.5.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                num = true,
            )
            GsText(p.kind.ifBlank { "其它" }, size = 11.sp, color = c.fgFaint, maxLines = 1)
        }
        Column(Modifier.weight(1f)) {
            GsText(
                "−" + Engine.money(round(p.amount * 100)),
                size = 14.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                num = true,
            )
            GsText(p.note.ifBlank { "已扣除" }, size = 11.5.sp, color = c.fgDim, maxLines = 1)
        }
        IconButton("✕", onClick = onDelete, size = 36.dp)
    }
}
