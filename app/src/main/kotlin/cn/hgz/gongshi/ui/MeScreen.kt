package cn.hgz.gongshi.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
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
import cn.hgz.gongshi.backupIntervals
import android.content.Intent
import android.provider.DocumentsContract
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.Exporter
import cn.hgz.gongshi.engine.ImportMode
import cn.hgz.gongshi.engine.Goal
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
    val insights = data.insights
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

    val choose = folderPicker(vm)
    val pdfLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) {
        if (it != null) vm.exportFile("pdf", "", it)
    }
    fun export(kind: String, name: String, fallback: (String) -> Unit) {
        if (vm.folder == null) fallback(name) else vm.exportFile(kind, name)
    }
    val xlsxLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet")
    ) { uri -> if (uri != null) vm.exportFile("xlsx", "", uri) }
    val jsonExportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) vm.exportFile("json", "", uri) }
    val csvLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) vm.exportFile("csv", "", uri) }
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

    CollapsingPage(
        titleSmall = "设置",
        titleBold = "设置",
        onRefresh = {
            vm.refresh()
            vm.showToast("数据已刷新")
        },
        trailing = {
            GsPill { GsText("$y 年", size = 12.sp, color = c.fgDim, weight = FontWeight.Medium) }
        },
    ) {
            ScreenWrap {
                // 个人资料 + 成员
                GsCard(staggerIndex = 1) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(c.accentSoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            GsText(initial, size = 21.sp, color = c.accentInk, weight = FontWeight.Bold)
                        }
                        Column(Modifier.weight(1f)) {
                            GsText(myName, size = 20.sp, color = c.fg, weight = FontWeight(660), letterSpacing = (-0.3).sp, maxLines = 1)
                            GsText(
                                "$y 年 · ${members.size} 个成员 · ${jobs.size} 个工作单位",
                                modifier = Modifier.padding(top = 4.dp),
                                size = 12.sp,
                                color = c.fgDim,
                                maxLines = 2,
                            )
                        }
                        MeActionPill("编辑", onClick = { vm.sheet = Sheet.Profile() })
                    }
                    Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(1.dp).background(c.line))
                    MeListRow(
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
                    MeSectionHeader("工作与目标")
                    val jobName = if (w.isAllJobs()) "全部" else (Engine.activeJob(w)?.name ?: jobs.firstOrNull()?.name ?: "工作")
                    MeListRow(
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
                    MeListRow(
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
                    MeSectionHeader("外观与提醒")
                    MeFieldLabel("主题", modifier = Modifier.padding(bottom = GsSpace.xs))
                    ThemeSeg(vm)
                    MeFieldLabel(
                        "主题色",
                        modifier = Modifier.padding(top = 18.dp, bottom = GsSpace.xs),
                    )
                    AccentRow(vm)
                    MeFieldLabel(
                        "动画模式",
                        modifier = Modifier.padding(top = 18.dp, bottom = GsSpace.xs),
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
                        modifier = Modifier.padding(top = GsSpace.sm),
                        size = GsType.label,
                        color = c.fgFaint,
                        lineHeight = 19.sp,
                    )
                    GsDivider(modifier = Modifier.padding(top = 14.dp, bottom = 14.dp))
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            GsText("断记提醒", size = 14.sp, color = c.fg, weight = FontWeight.SemiBold)
                            Spacer(Modifier.weight(1f))
                            GsText(
                                if (remOn) "连续 $remDays 天" else "已关闭",
                                size = 12.sp,
                                color = if (remOn) c.accentInk else c.fgDim,
                                weight = FontWeight.Medium,
                            )
                        }
                        RemindSeg(
                            remOn = remOn,
                            remDays = remDays,
                            modifier = Modifier.fillMaxWidth().padding(top = GsSpace.sm),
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
                    MeListRow(
                        title = "通知设置",
                        subtitle = "收不到提醒时，在这里打开系统通知权限与「断记提醒」渠道",
                        trailing = {
                            GsText("去设置 ›", size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                        },
                        divider = false,
                        modifier = Modifier.padding(top = GsSpace.sm),
                        onClick = {
                            RemindService.ensureChannel(ctx)
                            PlatformActions.openNotifySettings(ctx)
                        },
                    )
                }

                // 数据与备份
                GsCard(staggerIndex = 4) {
                    MeSectionHeader("数据与备份")
                    Row2(gap = 10.dp) {
                        MeInfoTile(
                            "记录天数",
                            ins.workDays.toString(),
                            Modifier.weight(1f),
                            suffix = "天",
                        )
                        MeInfoTile(
                            "时间跨度",
                            (ins.first?.substring(5) ?: "—") + " → " + (ins.last?.substring(5) ?: "—"),
                            Modifier.weight(1f),
                            valueSize = 15.5.sp,
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(GsRadius.field))
                            .background(c.surface2)
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        MeFieldLabel("存储位置")
                        Spacer(Modifier.weight(1f))
                        GsText(if (vm.folder == null) "本机私有数据库" else "本机数据库 + 工时文件夹", size = 13.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
                    }
                    MeListRow(
                        title = if (vm.folder == null) "选择工时文件夹" else "重新授权或更换目录",
                        subtitle = vm.folder?.let { DocumentsContract.getDocumentId(it) } ?: "授权后同步全部年份，导出文件自动分类保存",
                        trailing = { MoreArrow("选择 ›") }, onClick = choose,
                    )
                    vm.folder?.let { folder ->
                        MeListRow("停止文件夹同步", subtitle = "保留已有文件，恢复系统另存为", trailing = { MoreArrow("断开 ›") }, onClick = vm::disconnectFolder)
                        MeListRow("打开工时文件夹", subtitle = vm.folderStatus, trailing = { MoreArrow("打开 ›") }, onClick = {
                            runCatching { ctx.startActivity(Intent(Intent.ACTION_VIEW).setDataAndType(folder, DocumentsContract.Document.MIME_TYPE_DIR)
                                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)) }.onFailure { vm.showToast("请使用系统文件管理器打开工时目录") }
                        })
                    }
                    MeFieldLabel("自动备份间隔", Modifier.padding(vertical = 10.dp))
                    GsSeg(listOf("3 天", "7 天", "15 天", "30 天", "关闭"), backupIntervals.indexOf(vm.backupDays), { vm.changeBackupDays(backupIntervals[it]) }, small = true)
                    Hint(if (vm.backupDays == 0) "不自动备份。已授权的账本仍会同步。" else "授权后每 ${vm.backupDays} 天备份一次，保留最近 30 天。")
                    MeFieldLabel(
                        "导出与分享",
                        modifier = Modifier.padding(top = 16.dp, bottom = GsSpace.sm),
                    )
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        GsButton(
                            "导出 Excel（原表格格式）",
                            onClick = { export("xlsx", xlsxFileName()) { xlsxLauncher.launch(it) } },
                        )
                        WeChatShareButton(vm, xlsxFileName())
                        Row2 {
                            GsButton(
                                "导出 JSON",
                                onClick = { export("json", "工时备份_${Engine.today()}.json") { jsonExportLauncher.launch(it) } },
                                modifier = Modifier.weight(1f),
                                style = BtnStyle.Ghost,
                                small = true,
                            )
                            GsButton(
                                "导出 CSV",
                                onClick = { export("csv", "工时明细_$y.csv") { csvLauncher.launch(it) } },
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
                        GsButton("导出 PDF", onClick = { export("pdf", "工时记录_$y.pdf") { pdfLauncher.launch(it) } }, style = BtnStyle.Ghost, small = true)
                        GsButton(
                            "固定到桌面（小部件）",
                            onClick = { showPinDialog = true },
                            style = BtnStyle.Ghost,
                            small = true,
                        )
                    }
                    GsDivider(modifier = Modifier.padding(top = 16.dp, bottom = 14.dp))
                    MeFieldLabel(
                        "维护",
                        modifier = Modifier.padding(bottom = GsSpace.sm),
                    )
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

                // 版本与更新
                GsCard(staggerIndex = 5) {
                    MeSectionHeader("版本与更新")
                    MeListRow(
                        title = "检查更新",
                        subtitle = PlatformActions.UPDATE_URL,
                        trailing = { MoreArrow("打开 ›") },
                        divider = false,
                        onClick = {
                            val err = PlatformActions.openExternalUrl(ctx, PlatformActions.UPDATE_URL)
                            if (err != null) vm.showToast(err)
                        },
                    )
                    Hint("将打开系统浏览器前往 GitHub 仓库查看最新版本；应用本身不申请网络权限。")
                }

                // 隐私与合规
                GsCard(staggerIndex = 6) {
                    MeSectionHeader("隐私与合规")
                    MeListRow(
                        title = "隐私政策",
                        subtitle = "了解我们如何处理您的数据与权限",
                        trailing = { MoreArrow("查看 ›") },
                        onClick = { vm.sheet = Sheet.Privacy },
                    )
                    MeListRow(
                        title = "权限说明",
                        subtitle = "查看本应用申请的权限及用途",
                        trailing = { MoreArrow("查看 ›") },
                        onClick = { vm.sheet = Sheet.Permissions },
                    )
                    MeListRow(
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
    if (showImportDialog) {
        Dialog(onDismissRequest = { showImportDialog = false }) {
            val c2 = gsColors
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(GsRadius.sheet))
                    .background(c2.surface)
                    .border(1.dp, c2.cardBorder, RoundedCornerShape(GsRadius.sheet))
                    .padding(horizontal = GsSpace.xl, vertical = GsSpace.lg),
            ) {
                GsText("导入数据", size = 17.sp, color = c2.fg, weight = FontWeight(660))
                GsText(
                    "支持 JSON 备份，也能直接读回你那张《工作计时》Excel",
                    modifier = Modifier.padding(top = GsSpace.xs, bottom = GsSpace.lg),
                    size = 12.5.sp,
                    color = c2.fgDim,
                )
                MeFieldLabel("方式", modifier = Modifier.padding(bottom = GsSpace.xs))
                GsSeg(
                    options = listOf("合并", "覆盖"),
                    selectedIndex = if (importMode == ImportMode.MERGE) 0 else 1,
                    onSelect = { importMode = if (it == 0) ImportMode.MERGE else ImportMode.REPLACE },
                    modifier = Modifier.padding(bottom = GsSpace.md),
                )
                GsText(
                    "合并：同一天以导入文件为准，发薪记录按「日期+金额」去重；覆盖：清空现有数据后整份替换（个人信息保留）。",
                    size = 11.5.sp,
                    color = c2.fgFaint,
                    lineHeight = 18.sp,
                )
                Column(Modifier.padding(top = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                    .clip(RoundedCornerShape(GsRadius.sheet))
                    .background(c2.surface)
                    .border(1.dp, c2.cardBorder, RoundedCornerShape(GsRadius.sheet))
                    .padding(horizontal = GsSpace.xl, vertical = GsSpace.lg),
            ) {
                GsText("固定到桌面（小部件）", size = 17.sp, color = c2.fg, weight = FontWeight(660))
                GsText(
                    "选择小部件尺寸，系统会弹出添加确认；若设备不支持，可长按桌面 → 小部件 → 工时。",
                    modifier = Modifier.padding(top = GsSpace.xs, bottom = GsSpace.md),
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
                                .heightIn(min = 64.dp)
                                .clip(RoundedCornerShape(GsRadius.tile))
                                .background(c2.surface2)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                ) {
                                    showPinDialog = false
                                    val err = if (activity != null) PlatformActions.requestPinWidget(activity, cls) else "请长按桌面手动添加小部件"
                                    vm.showToast(err ?: "请按系统提示添加小部件")
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                        ) {
                            GsText(label, size = 14.sp, color = c2.fg, weight = FontWeight.SemiBold)
                            GsText(desc, modifier = Modifier.padding(top = 3.dp), size = GsType.label, color = c2.fgDim, maxLines = 2)
                        }
                    }
                    GsButton("取消", onClick = { showPinDialog = false }, style = BtnStyle.Line, small = true)
                }
            }
        }
    }
}

@Composable
private fun MeSectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
) {
    val c = gsColors
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = GsSpace.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GsText(
            title,
            size = 13.5.sp,
            color = c.fg,
            weight = FontWeight.SemiBold,
            letterSpacing = 0.4.sp,
        )
        Spacer(Modifier.weight(1f))
        if (trailing != null) trailing()
    }
}

@Composable
private fun MeListRow(
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    divider: Boolean = true,
    onClick: (() -> Unit)? = null,
) {
    ListRow(
        title = title,
        subtitle = subtitle,
        modifier = modifier,
        trailing = trailing,
        divider = divider,
        titleSize = 14.5.sp,
        minHeight = 56.dp,
        subtitleMaxLines = 2,
        onClick = onClick,
    )
}

@Composable
private fun MeFieldLabel(text: String, modifier: Modifier = Modifier) {
    GsText(
        text,
        modifier = modifier,
        size = GsType.label,
        color = gsColors.fgDim,
        letterSpacing = 0.4.sp,
    )
}

@Composable
private fun MeInfoTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    suffix: String? = null,
    valueSize: androidx.compose.ui.unit.TextUnit = 19.sp,
) {
    val c = gsColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(GsRadius.tile))
            .background(c.surface2)
            .padding(horizontal = 14.dp, vertical = 12.dp)
    ) {
        MeFieldLabel(label)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 4.dp)) {
            GsText(
                value,
                size = valueSize,
                color = c.fg,
                weight = FontWeight(660),
                num = true,
                maxLines = 1,
            )
            if (suffix != null) {
                GsText(
                    suffix,
                    size = GsType.label,
                    color = c.fgDim,
                    modifier = Modifier.padding(start = 4.dp, bottom = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun MeActionPill(text: String, onClick: () -> Unit) {
    val c = gsColors
    Box(
        modifier = Modifier
            .heightIn(min = GsSize.minTouch)
            .clip(RoundedCornerShape(GsRadius.pill))
            .background(c.accentSoft)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        GsText(text, size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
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
                    .heightIn(min = GsSize.minTouch)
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
                    .padding(horizontal = 4.dp),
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
                        .size(44.dp)
                        .graphicsLayer { scaleX = scale; scaleY = scale }
                        .clip(RoundedCornerShape(50))
                        .background(if (c.isDark) spec.darkColor else spec.lightColor)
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
private fun RemindSeg(
    remOn: Boolean,
    remDays: Int,
    modifier: Modifier = Modifier,
    onPick: (Int) -> Unit,
) {
    val c = gsColors
    val opts = listOf(3 to "3 天", 5 to "5 天", 7 to "7 天", 0 to "关")
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(c.surface2)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        opts.forEach { (g, label) ->
            val on = if (g == 0) !remOn else (remOn && remDays == g)
            Box(
                modifier = Modifier
                    .weight(1f)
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
                    .heightIn(min = 38.dp)
                    .padding(horizontal = 6.dp, vertical = 8.dp),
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

@Composable
private fun folderPicker(vm: AppViewModel): () -> Unit {
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        vm.dismissFolderOffer()
        if (tree != null) vm.chooseFolder(tree)
    }
    return { picker.launch(null) }
}

@Composable
fun FolderOffer(vm: AppViewModel) {
    val choose = folderPicker(vm)
    Dialog(onDismissRequest = vm::dismissFolderOffer) {
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(gsColors.surface).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            GsText("设置工时文件夹", size = 18.sp, weight = FontWeight.SemiBold)
            GsText("请选择本机 Documents 或已有的「工时」文件夹。授权后会同步所有成员、年份的完整账本，并分类保存导出文件。默认每 7 天备份一次，可在「我的」调整。", lineHeight = 21.sp)
            Hint("文件以明文保存，卸载后仍保留。请选择私密目录。跳过不影响本机记账。")
            GsButton("选择文件夹", onClick = choose)
            GsButton("暂时跳过", onClick = vm::dismissFolderOffer, style = BtnStyle.Line)
        }
    }
}
