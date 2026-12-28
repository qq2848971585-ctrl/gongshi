package cn.hgz.gongshi.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.BuildConfig
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.Member

@Composable
fun MeScreen(vm: AppViewModel) {
    val w = vm.work
    val c = gsColors
    val y = w.profile.year
    val member = w.activeMember()
    val members = w.members
    val jobs = Engine.jobs(w)
    val myName = member?.name?.ifBlank { "未命名" } ?: "未命名"
    val initial = myName.trim().take(1).ifEmpty { "我" }
    val ins = Engine.insights(Engine.viewOf(w), y)
    val rem = w.meta.remind
    val remOn = rem?.enabled != false
    val remDays = (rem?.gapDays ?: 3).let { if (it == 3 || it == 5 || it == 7) it else 3 }
    val goal = member?.goal

    PullRefreshBox(onRefresh = {
        vm.refresh()
        vm.showToast("数据已刷新")
    }) {
        PageColumn {
            TopBar(
                titleSmall = "设置",
                titleBold = myName,
                trailing = {
                    GsPill { GsText("$y 年", size = 12.sp, color = c.fgDim, weight = FontWeight.Medium) }
                },
            )
            ScreenWrap {
                // 个人资料 + 成员
                GsCard(staggerIndex = 1, padding = 18.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(RoundedCornerShape(15.dp))
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            GsText(initial, size = 19.sp, color = c.accentInk, weight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f)) {
                            GsText(myName, size = 18.sp, color = c.fg, weight = FontWeight(660), letterSpacing = (-0.3).sp, maxLines = 1)
                            GsText(
                                "$y 年 · ${members.size} 个成员 · ${jobs.size} 个工作单位",
                                modifier = Modifier.padding(top = 3.dp),
                                size = 11.5.sp,
                                color = c.fgDim,
                                maxLines = 1,
                            )
                        }
                        PillButton("编辑", onClick = { vm.sheet = Sheet.Profile() })
                    }
                    Box(Modifier.padding(top = 12.dp).fillMaxWidth().height(1.dp).background(c.line))
                    ListRow(
                        title = "成员",
                        subtitle = if (members.size > 1) "共 ${members.size} 个成员 · 点这里切换或管理" else "一台手机可以记几个人",
                        trailing = {
                            GsText(
                                if (members.size > 1) "切换 ›" else "管理 ›",
                                size = 12.5.sp,
                                color = c.accentInk,
                                weight = FontWeight.SemiBold,
                            )
                        },
                        divider = false,
                        onClick = { vm.sheet = Sheet.Members },
                    )
                }

                // 工作与目标
                GsCard(staggerIndex = 2) {
                    CardHeader("工作与目标")
                    val jobName = if (w.isAllJobs()) "全部" else (Engine.activeJob(w)?.name ?: jobs.firstOrNull()?.name ?: "工作")
                    ListRow(
                        title = "工作单位",
                        subtitle = jobName + (if (w.isAllJobs()) "（只读）" else "") +
                            " · ${jobs.size} 个单位" + (if (jobs.size > 1) "" else " · 点这里可以再建一个"),
                        trailing = {
                            GsText(
                                if (jobs.size > 1) "切换 ›" else "管理 ›",
                                size = 12.5.sp,
                                color = c.accentInk,
                                weight = FontWeight.SemiBold,
                            )
                        },
                        onClick = { vm.sheet = Sheet.Jobs },
                    )
                    ListRow(
                        title = "月目标",
                        subtitle = goalText(goal),
                        trailing = {
                            GsText("设置 ›", size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                        },
                        divider = false,
                        onClick = { vm.sheet = Sheet.Goal },
                    )
                }

                // 外观与提醒
                GsCard(staggerIndex = 3) {
                    CardHeader("外观与提醒")
                    GsText("主题", size = 11.5.sp, color = c.fgDim, letterSpacing = 0.4.sp, modifier = Modifier.padding(bottom = 6.dp))
                    ThemeSeg(vm)
                    GsText(
                        "主题色",
                        size = 11.5.sp,
                        color = c.fgDim,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                    )
                    AccentRow(vm)
                    GsDivider(modifier = Modifier.padding(top = 12.dp, bottom = 12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Column(Modifier.weight(1f)) {
                            GsText("断记提醒", size = 14.sp, color = c.fg, weight = FontWeight.SemiBold)
                            GsText(
                                if (remOn) "连续 $remDays 天没记就提醒" else "已关闭",
                                modifier = Modifier.padding(top = 2.dp),
                                size = 11.5.sp,
                                color = c.fgDim,
                                maxLines = 1,
                            )
                        }
                        RemindSeg(
                            remOn = remOn,
                            remDays = remDays,
                            onPick = { g ->
                                if (g == 0) vm.setRemind(false, 3) else vm.setRemind(true, g)
                            },
                        )
                    }
                    ListRow(
                        title = "通知设置",
                        subtitle = "收不到提醒时，在这里打开系统通知权限与「断记提醒」渠道",
                        trailing = {
                            GsText("去设置 ›", size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                        },
                        divider = false,
                        modifier = Modifier.padding(top = 6.dp),
                        onClick = { vm.notYet("通知设置将在 M3 版本接入") },
                    )
                }

                // 数据与备份
                GsCard(staggerIndex = 4) {
                    CardHeader("数据与备份")
                    Row2(gap = 8.dp) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surface2)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            GsText("记录天数", size = 11.sp, color = c.fgDim, letterSpacing = 0.4.sp)
                            Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 2.dp)) {
                                GsText(ins.workDays.toString(), size = 19.sp, color = c.fg, weight = FontWeight(660), num = true)
                                GsText(" 天", size = 11.5.sp, color = c.fgDim, modifier = Modifier.padding(bottom = 1.dp))
                            }
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(c.surface2)
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            GsText("时间跨度", size = 11.sp, color = c.fgDim, letterSpacing = 0.4.sp)
                            GsText(
                                (ins.first?.substring(5) ?: "—") + " → " + (ins.last?.substring(5) ?: "—"),
                                modifier = Modifier.padding(top = 2.dp),
                                size = 15.5.sp,
                                color = c.fg,
                                weight = FontWeight(660),
                                num = true,
                                maxLines = 1,
                            )
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surface2)
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GsText("存储位置", size = 11.sp, color = c.fgDim, letterSpacing = 0.4.sp)
                        Spacer(Modifier.weight(1f))
                        GsText("本机私有数据库", size = 13.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
                    }
                    Column(
                        modifier = Modifier.padding(top = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GsButton(
                            "导出 Excel（原表格格式）",
                            onClick = { vm.notYet("导出 Excel 将在 M3 版本接入") },
                        )
                        Row2 {
                            GsButton(
                                "导出 JSON",
                                onClick = { vm.notYet("导出 JSON 将在 M3 版本接入") },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                            GsButton(
                                "导出 CSV",
                                onClick = { vm.notYet("导出 CSV 将在 M3 版本接入") },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                        }
                        Row2 {
                            GsButton(
                                "导入 JSON",
                                onClick = { vm.notYet("导入 JSON 将在 M3 版本接入") },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Soft,
                                small = true,
                            )
                            GsButton(
                                "打印 / PDF",
                                onClick = { vm.notYet("打印 / PDF 将在 M3 版本接入") },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                        }
                        GsButton(
                            "固定到桌面（小部件）",
                            onClick = { vm.notYet("桌面小部件将在 M3 版本接入") },
                            style = BtnStyle.Soft,
                            small = true,
                        )
                    }
                    GsDivider(modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
                    Row2 {
                        GsButton(
                            "恢复上次备份",
                            onClick = { vm.notYet("恢复上次备份将在 M3 版本接入") },
                            modifier = Modifier.weight(1f),
                            style = BtnStyle.Ghost,
                            small = true,
                        )
                        GsButton(
                            "清空数据",
                            onClick = {
                                vm.askConfirm(
                                    title = "清空数据",
                                    message = "清空全部工时与发薪记录？（个人信息保留）",
                                    confirmText = "继续",
                                    danger = true,
                                ) {
                                    vm.askConfirm(
                                        title = "再次确认",
                                        message = "真的清空？此操作不可撤销，建议先导出 JSON 备份",
                                        confirmText = "清空",
                                        danger = true,
                                    ) {
                                        vm.resetData()
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            style = BtnStyle.Danger,
                            small = true,
                        )
                    }
                    Hint("「打印」输出 A4 横向全年 12 个月 × 31 天的网格，与原表排版同构。")
                }

                // 隐私与合规
                GsCard(staggerIndex = 5) {
                    CardHeader("隐私与合规")
                    ListRow(
                        title = "隐私政策",
                        subtitle = "了解我们如何处理您的数据与权限",
                        trailing = { MoreArrow("查看 ›") },
                        onClick = { vm.notYet("隐私政策将在 M3 版本接入") },
                    )
                    ListRow(
                        title = "权限说明",
                        subtitle = "查看本应用申请的权限及用途",
                        trailing = { MoreArrow("查看 ›") },
                        onClick = { vm.notYet("权限说明将在 M3 版本接入") },
                    )
                    ListRow(
                        title = "备案信息",
                        subtitle = "本应用为单机离线应用，无需备案",
                        trailing = { MoreArrow("查询 ›") },
                        divider = false,
                        onClick = { vm.notYet("备案查询将在 M3 版本接入") },
                    )
                    GsText(
                        "开发者：个人开发者 · 联系邮箱：2856047180@qq.com · 版本 ${BuildConfig.VERSION_NAME}",
                        modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp, bottom = 2.dp),
                        size = 11.5.sp,
                        color = c.fgFaint,
                        lineHeight = 18.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun MoreArrow(text: String) {
    GsText(text, size = 12.5.sp, color = gsColors.accentInk, weight = FontWeight.SemiBold, maxLines = 1)
}

private fun goalText(goal: Goal?): String {
    if (goal == null || !(goal.value > 0)) return "未设置"
    val base = (if (goal.type == "money") "¥${plainNum(goal.value)}" else "${plainNum(goal.value)} 小时")
    return base + if (goal.month.isNotEmpty()) " · 仅 ${goal.month.substring(5).toIntOrNull() ?: goal.month} 月" else " · 每月"
}

@Composable
private fun ThemeSeg(vm: AppViewModel) {
    val c = gsColors
    val view = LocalView.current
    val coords = remember { mutableStateMapOf<Int, Offset>() }
    val options = listOf("light" to "浅色", "dark" to "深色", "auto" to "跟随系统")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, (pref, label) ->
            val on = vm.themePref == pref
            Box(
                modifier = Modifier
                    .weight(1f)
                    .onGloballyPositioned { coords[i] = it.positionInWindow() + Offset(it.size.width / 2f, it.size.height / 2f) }
                    .then(
                        if (on) Modifier
                            .shadow(1.dp, RoundedCornerShape(10.dp), clip = false)
                            .background(c.surface, RoundedCornerShape(10.dp))
                        else Modifier
                    )
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        val p = coords[i] ?: Offset(view.width / 2f, view.height / 2f)
                        vm.setThemePref(
                            pref,
                            (p.x / view.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                            (p.y / view.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                        )
                    }
                    .padding(vertical = 11.dp, horizontal = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText(
                    label,
                    size = 13.5.sp,
                    color = if (on) c.fg else c.fgDim,
                    weight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun AccentRow(vm: AppViewModel) {
    val c = gsColors
    val view = LocalView.current
    val density = LocalDensity.current
    val coords = remember { mutableStateMapOf<String, Offset>() }
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        ACCENT_SPECS.forEach { spec ->
            val on = vm.accent == spec.id
            val scale by animateFloatAsState(if (on) 1.06f else 1f, tween(160), label = "accentScale")
            Column(
                modifier = Modifier
                    .onGloballyPositioned {
                        coords[spec.id] = it.positionInWindow() + Offset(it.size.width / 2f, with(density) { 20.dp.toPx() })
                    }
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) {
                        val p = coords[spec.id] ?: Offset(view.width / 2f, view.height / 2f)
                        vm.setAccent(
                            spec.id,
                            (p.x / view.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                            (p.y / view.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                        )
                    }
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(50))
                        .background(spec.lightColor)
                        .border(2.5.dp, if (on) c.fg else Color.Transparent, RoundedCornerShape(50)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (on) {
                        GsText("✓", size = 17.sp, color = Color.White, weight = FontWeight.Bold)
                    }
                }
                GsText(
                    spec.name,
                    modifier = Modifier.padding(top = 5.dp),
                    size = 10.5.sp,
                    color = c.fgDim,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun RemindSeg(remOn: Boolean, remDays: Int, onPick: (Int) -> Unit) {
    val c = gsColors
    val opts = listOf(3 to "3 天", 5 to "5 天", 7 to "7 天", 0 to "关")
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.surface2)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        opts.forEach { (g, label) ->
            val on = if (g == 0) !remOn else (remOn && remDays == g)
            Box(
                modifier = Modifier
                    .then(
                        if (on) Modifier
                            .shadow(1.dp, RoundedCornerShape(8.dp), clip = false)
                            .background(c.surface, RoundedCornerShape(8.dp))
                        else Modifier
                    )
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onPick(g) },
                    )
                    .padding(horizontal = 7.dp, vertical = 7.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText(
                    label,
                    size = 12.sp,
                    color = if (on) c.fg else c.fgDim,
                    weight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}
