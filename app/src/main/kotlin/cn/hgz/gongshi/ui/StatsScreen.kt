package cn.hgz.gongshi.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.engine.COST_NAMES
import cn.hgz.gongshi.engine.Engine
import java.time.LocalDate
import kotlin.math.round

@Composable
fun StatsScreen(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val c = gsColors
    val y = w.profile.year
    val ledger = remember(data) { Engine.viewOf(w) }
    val ys = remember(data, y) { Engine.yearStats(ledger, y) }
    val ins = remember(data, y) { Engine.insights(ledger, y, 8.0) }
    val now = LocalDate.now()
    val curM = if (now.year == y) now.monthValue else 0
    val wd = remember(data, y) { Engine.weekdayDist(ledger, y) }
    val cs = remember(data, y) { Engine.costStats(ledger, y, COST_NAMES) }
    val sw = remember(data, y) { rateSwitchInYear(ledger, y) }

    PullRefreshBox(onRefresh = {
        vm.refresh()
        vm.showToast("数据已刷新")
    }) {
        PageColumn {
            TopBar(
                titleSmall = "全年分析",
                titleBold = "$y 年",
                trailing = {
                    GsPill {
                        GsText("折算", size = 12.sp, color = c.fgDim)
                        GsText(
                            round(ys.conv).toInt().toString(),
                            size = 14.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                        GsText("个 8h 工作日", size = 12.sp, color = c.fgDim)
                    }
                },
            )
            ScreenWrap {
                // 1. 4 格概览
                GsCard(staggerIndex = 1) {
                    Row2 {
                        StatTile(
                            "全年工时",
                            Engine.hours(ys.hours),
                            modifier = Modifier.weight(1f),
                            unit = "h",
                            highlight = true,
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
                        StatTile(
                            "日均工时",
                            Engine.hours(ys.avg),
                            modifier = Modifier.weight(1f),
                            unit = "h",
                        )
                        MoneyTile(
                            label = "应得合计",
                            cents = ys.payCents,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                // 2. 月度工时柱状
                GsCard(staggerIndex = 2) {
                    CardHeader("月度工时") {
                        LinkText("本月明细 ›", onClick = { vm.sheet = cn.hgz.gongshi.Sheet.MonthDetail(curM.coerceIn(1, 12)) })
                    }
                    MonthlyBars(
                        ye = ys,
                        currentMonth = curM,
                        switchPct = sw?.second,
                    )
                    if (sw != null) {
                        Hint("虚线为调薪日 ${sw.first} 起按新时薪计")
                    }
                }

                // 3. 星期分布
                GsCard(staggerIndex = 3) {
                    CardHeader("星期分布") {
                        GsText("哪几天最忙", size = 12.5.sp, color = c.fgDim)
                    }
                    WeekdayBars(wd)
                }

                // 4. 报销项目
                GsCard(staggerIndex = 4) {
                    CardHeader("报销项目") {
                        GsText("本年合计", size = 12.5.sp, color = c.fgDim)
                    }
                    TagStats(cs, curM)
                    GsDivider(modifier = Modifier.padding(top = 15.dp))
                    Row(
                        modifier = Modifier.padding(top = 12.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        GsText("本年合计", size = 12.5.sp, color = c.fgDim)
                        Spacer(Modifier.padding(start = 4.dp))
                        GsText(
                            Engine.money(cs.cents),
                            modifier = Modifier.padding(start = 4.dp),
                            size = 15.5.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                        if (cs.days > 0) {
                            GsText(
                                " · ${cs.days} 天有报销",
                                size = 12.5.sp,
                                color = c.fgDim,
                            )
                        }
                    }
                }

                // 5. 这一年
                GsCard(staggerIndex = 5) {
                    CardHeader("这一年")
                    val rows = listOf(
                        "最长的一天" to (ins.maxDay?.let { "${it.date.substring(5)} · ${Engine.hours(it.hours)} h" } ?: "—"),
                        "最短的一天" to (ins.minDay?.let { "${it.date.substring(5)} · ${Engine.hours(it.hours)} h" } ?: "—"),
                        "超过 8 小时" to "${ins.over8} 天",
                        "周末出勤" to "${ins.weekend} 天",
                        "最长连续出勤" to "${ins.bestStreak} 天",
                        "本年扣款合计" to (if (ys.deductCents > 0) "${Engine.money(ys.deductCents)} · ${ys.deductCount} 笔" else "—"),
                        "第一笔记录" to (ins.first ?: "—"),
                        "最后一笔记录" to (ins.last ?: "—"),
                    )
                    rows.forEachIndexed { i, row ->
                        ListRow(
                            title = row.first,
                            divider = i != rows.lastIndex,
                            titleWeight = FontWeight.Medium,
                            trailing = {
                                GsText(
                                    row.second,
                                    size = 14.sp,
                                    color = c.fg,
                                    weight = FontWeight.Medium,
                                    num = true,
                                    maxLines = 1,
                                )
                            },
                        )
                    }
                }
            }
        }
    }
}
