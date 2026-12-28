package cn.hgz.gongshi.ui

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.BuildConfig
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Exporter
import cn.hgz.gongshi.engine.ImportMode
import cn.hgz.gongshi.engine.Goal
import cn.hgz.gongshi.engine.Member
import cn.hgz.gongshi.widget.RemindService
import cn.hgz.gongshi.widget.WidgetLarge
import cn.hgz.gongshi.widget.WidgetMedium
import cn.hgz.gongshi.widget.WidgetTall
import cn.hgz.gongshi.widget.WidgetSmall

@Composable
fun MeScreen(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val c = gsColors
    val y = w.profile.year
    val member = w.activeMember()
    val members = w.members
    val jobs = remember(data) { Engine.jobs(w) }
    val myName = member?.name?.ifBlank { "未命名" } ?: "未命名"
    val initial = myName.trim().take(1).ifEmpty { "我" }
    val insights = remember(data, y) { Engine.insights(Engine.viewOf(w), y) }
    val ins = insights
    val rem = w.meta.remind
    val remOn = rem?.enabled != false
    val remDays = (rem?.gapDays ?: 3).let { if (it == 3 || it == 5 || it == 7) it else 3 }
    val goal = member?.goal
    val ctx = LocalContext.current
    val activity = ctx as? Activity
    var showImportDialog by remember { mutableStateOf(false) }
    var importMode by remember { mutableStateOf(ImportMode.MERGE) }
    var showPinDialog by remember { mutableStateOf(false) }

    val xlsxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri -> if (uri != null) vm.exportXlsxTo(uri) }
    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) vm.exportJsonTo(uri) }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) vm.exportCsvTo(uri) }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) vm.importFromUri(uri, importMode) }
    val notifyPermLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> if (!granted) vm.showToast("未授予通知权限，可稍后在“通知设置”中开启") }

    fun xlsxFileName(): String {
        val w = vm.work
        val y = w.profile.year
        val memberCount = w.members.size
        val jobCount = w.activeMember()?.jobs?.size ?: 1
        val jobName = if (w.isAllJobs()) "全部" else (w.activeJob()?.name ?: "")
        return "工时记录_$y" +
            (if (memberCount > 1) "_${w.activeMemberName()}" else "") +
            (if (jobCount > 1) "_$jobName" else "") + ".xlsx"
    }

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
                    GsText(
                        "动画模式",
                        size = 11.5.sp,
                        color = c.fgDim,
                        letterSpacing = 0.4.sp,
                        modifier = Modifier.padding(top = 16.dp, bottom = 6.dp),
                    )
                    GsSeg(
                        options = listOf("完整动画", "简洁动画"),
                        selectedIndex = if (vm.animMode == "simple") 1 else 0,
                        onSelect = { idx -> vm.updateAnimMode(if (idx == 1) "simple" else "full") },
                    )
                    GsText(
                        if (vm.animMode == "simple") {
                            "半透明导航，减少卡片、开屏、主题切换等占用性能的动画；左右切页效果不变"
                        } else {
                            "保留全部动效与实时玻璃导航效果"
                        },
                        modifier = Modifier.padding(top = 7.dp),
                        size = 11.5.sp,
                        color = c.fgFaint,
                        lineHeight = 18.sp,
                    )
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
                                if (g != 0) {
                                    if (activity != null) {
                                        RemindService.askNotifyPermission(activity) { perm -> notifyPermLauncher.launch(perm) }
                                    } else {
                                        RemindService.ensureChannel(ctx)
                                    }
                                }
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
                        onClick = {
                            RemindService.ensureChannel(ctx)
                            PlatformActions.openNotifySettings(ctx)
                        },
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
                            onClick = { xlsxLauncher.launch(xlsxFileName()) },
                        )
                        Row2 {
                            GsButton(
                                "导出 JSON",
                                onClick = { jsonExportLauncher.launch("工时备份_${Engine.today()}.json") },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                            GsButton(
                                "导出 CSV",
                                onClick = { csvLauncher.launch(Exporter.csvFileName(vm.work)) },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                        }
                        Row2 {
                            GsButton(
                                "导入 JSON",
                                onClick = { showImportDialog = true },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Soft,
                                small = true,
                            )
                            GsButton(
                                "打印 / PDF",
                                onClick = {
                                    val err = PlatformActions.printYear(ctx, vm.work)
                                    if (err != null) vm.showToast(err)
                                },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                        }
                        GsButton(
                            "固定到桌面（小部件）",
                            onClick = { showPinDialog = true },
                            style = BtnStyle.Soft,
                            small = true,
                        )
                    }
                    GsDivider(modifier = Modifier.padding(top = 14.dp, bottom = 12.dp))
                    Row2 {
                        GsButton(
                            "恢复上次备份",
                            onClick = { vm.restoreLastBackup() },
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
                        onClick = { vm.sheet = Sheet.Privacy },
                    )
                    ListRow(
                        title = "权限说明",
                        subtitle = "查看本应用申请的权限及用途",
                        trailing = { MoreArrow("查看 ›") },
                        onClick = { vm.sheet = Sheet.Permissions },
                    )
                    ListRow(
                        title = "备案信息",
                        subtitle = "本应用为单机离线应用，无需备案",
                        trailing = { MoreArrow("查询 ›") },
                        divider = false,
                        onClick = { vm.sheet = Sheet.Filing },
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
    if (showImportDialog) {
        Dialog(onDismissRequest = { showImportDialog = false }) {
            val c2 = gsColors
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c2.surface)
                    .border(1.dp, c2.cardBorder, RoundedCornerShape(22.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                GsText("导入数据", size = 17.sp, color = c2.fg, weight = FontWeight(660))
                GsText(
                    "支持 JSON 备份，也能直接读回你那张《工作计时》Excel",
                    modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                    size = 12.5.sp,
                    color = c2.fgDim,
                )
                GsText("方式", size = 11.5.sp, color = c2.fgDim, modifier = Modifier.padding(bottom = 6.dp))
                GsSeg(
                    options = listOf("合并", "覆盖"),
                    selectedIndex = if (importMode == ImportMode.MERGE) 0 else 1,
                    onSelect = { importMode = if (it == 0) ImportMode.MERGE else ImportMode.REPLACE },
                    modifier = Modifier.padding(bottom = 12.dp),
                )
                GsText(
                    "合并：同一天以导入文件为准，发薪记录按「日期+金额」去重；覆盖：清空现有数据后整份替换（个人信息保留）。",
                    size = 11.5.sp,
                    color = c2.fgFaint,
                    lineHeight = 18.sp,
                )
                Column(Modifier.padding(top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GsButton(
                        "选择 JSON / Excel 文件…",
                        onClick = {
                            showImportDialog = false
                            importLauncher.launch(arrayOf(
                                "application/json",
                                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                "application/octet-stream",
                                "text/plain",
                                "*/*",
                            ))
                        },
                    )
                    GsButton(
                        "取消",
                        onClick = { showImportDialog = false },
                        style = BtnStyle.Line,
                    )
                }
            }
        }
    }

    if (showPinDialog) {
        Dialog(onDismissRequest = { showPinDialog = false }) {
            val c2 = gsColors
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c2.surface)
                    .border(1.dp, c2.cardBorder, RoundedCornerShape(22.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                GsText("固定到桌面（小部件）", size = 17.sp, color = c2.fg, weight = FontWeight(660))
                GsText(
                    "选择小部件尺寸，系统会弹出添加确认；若设备不支持，可长按桌面 → 小部件 → 工时。",
                    modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
                    size = 12.5.sp,
                    color = c2.fgDim,
                    lineHeight = 19.sp,
                )
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        Triple("2×2 小部件", WidgetSmall::class.java, "今日工时 + 8 / 11 快捷"),
                        Triple("4×2 小部件", WidgetMedium::class.java, "今日工时 + 月度进度 + 6 个快捷小时"),
                        Triple("4×3 小部件", WidgetTall::class.java, "今日工时 + 全年环形 + 月度进度 + 输入…"),
                        Triple("4×4 小部件", WidgetLarge::class.java, "全年环形图 + 输入… + 6 个快捷小时"),
                    ).forEach { (label, cls, desc) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(c2.surface2)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    showPinDialog = false
                                    val err = if (activity != null) PlatformActions.requestPinWidget(activity, cls) else "请长按桌面手动添加小部件"
                                    vm.showToast(err ?: "请按系统提示添加小部件")
                                }
                                .padding(horizontal = 14.dp, vertical = 11.dp),
                        ) {
                            GsText(label, size = 14.sp, color = c2.fg, weight = FontWeight.SemiBold)
                            GsText(desc, modifier = Modifier.padding(top = 2.dp), size = 11.5.sp, color = c2.fgDim)
                        }
                    }
                    GsButton("取消", onClick = { showPinDialog = false }, style = BtnStyle.Line, small = true)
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
        val simpleAnim = LocalAnimMode.current == AnimMode.Simple
        ACCENT_SPECS.forEach { spec ->
            val on = vm.accent == spec.id
            val scale by animateFloatAsState(
                if (on && !simpleAnim) 1.06f else 1f,
                tween(if (simpleAnim) 0 else 160),
                label = "accentScale",
            )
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
