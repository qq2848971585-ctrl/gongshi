package cn.hgz.gongshi.ui

import androidx.compose.animation.AnimatedVisibility
import kotlin.math.roundToInt
import androidx.compose.ui.unit.IntOffset
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.Sheet
import cn.hgz.gongshi.engine.COST_NAMES
import cn.hgz.gongshi.engine.Engine
import cn.hgz.gongshi.engine.JCOLORS
import cn.hgz.gongshi.engine.MCOLORS
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale
import kotlin.math.round

fun sheetKey(s: Sheet): String = when (s) {
    is Sheet.Profile -> "profile"
    Sheet.Members -> "members"
    is Sheet.MemberEdit -> "member-${s.id}"
    Sheet.Jobs -> "jobs"
    is Sheet.JobEdit -> "job-${s.id}"
    Sheet.Goal -> "goal"
    is Sheet.Keypad -> "keypad-${s.date}"
    is Sheet.DayEdit -> "day-${s.date}"
    is Sheet.QuickFill -> "qk-${s.date}"
    Sheet.Rates -> "rates"
    Sheet.Pay -> "pay"
    Sheet.Ded -> "ded"
    Sheet.Privacy -> "privacy"
    Sheet.Permissions -> "permissions"
    Sheet.Filing -> "filing"
    is Sheet.MonthDetail -> "month-${s.month}"
}

@Composable
fun SheetHost(vm: AppViewModel) {
    val current = vm.sheet
    if (current is Sheet.MonthDetail) {
        androidx.activity.compose.BackHandler { vm.closeSheet() }
        MonthDetailSheet(vm, current.month)
        return
    }
    // Keep DayEdit note overlay during its reverse animation too.
    var lastNoteDate by remember { mutableStateOf<String?>(null) }
    if (current is Sheet.DayEdit) lastNoteDate = current.date
    if ((current is Sheet.DayEdit || lastNoteDate != null) && vm.noteMorphRect != null && vm.noteCardRect != null) {
        androidx.activity.compose.BackHandler { vm.closeSheet() }
        NoteCardMorphOverlay(vm, current?.let { (it as? Sheet.DayEdit)?.date } ?: lastNoteDate!!)
        if (current == null) {
            // reverse animation completed callback via LaunchedEffect inside overlay clears lastNoteDate? rely overlay internal; keep simple: after animation ends overlay clears noteMorphRect and SheetHost recomposes with lastNoteDate still set; add LaunchedEffect delay
            LaunchedEffect(Unit) { kotlinx.coroutines.delay(450); if (vm.sheet == null) lastNoteDate = null }
        }
        return
    }
    var held by remember { mutableStateOf<Sheet?>(null) }
    LaunchedEffect(current) {
        if (current != null) held = current
    }
    val visible = current != null
    LaunchedEffect(visible) {
        if (!visible) {
            kotlinx.coroutines.delay(300)
            if (vm.sheet == null) held = null
        }
    }
    val display = current ?: held
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(if (simpleAnim) 100 else 220)),
        exit = fadeOut(tween(if (simpleAnim) 100 else 220)),
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x8514110E))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { vm.closeSheet() },
                )
        )
    }
    val sheetEnter = if (simpleAnim) {
        slideInVertically(tween(170), initialOffsetY = { it }) + fadeIn(tween(110))
    } else {
        slideInVertically(
            animationSpec = spring(dampingRatio = 0.78f, stiffness = 380f),
            initialOffsetY = { it },
        ) + fadeIn(tween(140))
    }
    val sheetExit = if (simpleAnim) {
        slideOutVertically(tween(150)) + fadeOut(tween(110))
    } else {
        slideOutVertically(tween(260)) + fadeOut(tween(200))
    }

    AnimatedVisibility(
        visible = visible,
        enter = sheetEnter,
        exit = sheetExit,
        modifier = Modifier.fillMaxSize(),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            if (display != null) {
                key(sheetKey(display)) {
                    SheetCard(vm, display)
                }
            }
        }
    }
}

@Composable
private fun SheetCard(vm: AppViewModel, sheet: Sheet) {
    val c = gsColors
    val maxH = (LocalConfiguration.current.screenHeightDp * 0.92f).dp
    var dragY by remember { mutableFloatStateOf(0f) }
    var heightPx by remember { mutableIntStateOf(1) }
    val scope = rememberCoroutineScope()
    val threshold = with(androidx.compose.ui.platform.LocalDensity.current) { 96.dp.toPx() }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 520.dp)
            .heightIn(max = maxH)
            .onSizeChanged { heightPx = it.height.coerceAtLeast(1) }
            .graphicsLayer { translationY = dragY }
            .shadow(16.dp, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp), clip = false)
            .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .background(c.surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
    ) {
        // 拖拽区（顶部抓手 + 标题上方空白）
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 10.dp)
                .height(26.dp)
                .pointerInput(sheetKey(sheet)) {
                    detectVerticalDragGestures(
                        onVerticalDrag = { change, dragAmount ->
                            change.consume()
                            val next = dragY + dragAmount
                            dragY = if (next >= 0f) next else next * 0.28f
                        },
                        onDragEnd = {
                            val dy = dragY
                            if (dy > heightPx / 3f || dy > threshold) {
                                dragY = 0f
                                vm.closeSheet()
                            } else {
                                scope.launch {
                                    val a = Animatable(dy)
                                    a.animateTo(0f, spring(dampingRatio = 0.55f, stiffness = 520f)) {
                                        dragY = value
                                    }
                                }
                            }
                        },
                        onDragCancel = {
                            scope.launch {
                                val a = Animatable(dragY)
                                a.animateTo(0f, spring(dampingRatio = 0.6f, stiffness = 520f)) {
                                    dragY = value
                                }
                            }
                        },
                    )
                },
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                Modifier
                    .padding(top = 2.dp)
                    .size(width = 38.dp, height = 4.dp)
                    .clip(RoundedCornerShape(99.dp))
                    .background(c.line)
            )
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .navigationBarsPadding()
                .padding(start = 18.dp, end = 18.dp, bottom = 20.dp),
        ) {
            key(sheetKey(sheet)) {
                SheetContent(vm, sheet)
            }
        }
    }
}

@Composable
private fun SheetContent(vm: AppViewModel, sheet: Sheet) {
    when (sheet) {
        is Sheet.Profile -> ProfileSheet(vm)
        Sheet.Members -> MembersSheet(vm)
        is Sheet.MemberEdit -> MemberEditSheet(vm, sheet.id)
        Sheet.Jobs -> JobsSheet(vm)
        is Sheet.JobEdit -> JobEditSheet(vm, sheet.id)
        Sheet.Goal -> GoalSheet(vm)
        is Sheet.Keypad -> KeypadSheet(vm, sheet.date)
        is Sheet.DayEdit -> DayEditSheet(vm, sheet.date)
        is Sheet.QuickFill -> QuickFillSheet(vm, sheet.date)
        Sheet.Rates -> RatesSheet(vm)
        Sheet.Pay -> PaySheet(vm)
        Sheet.Ded -> DedSheet(vm)
        Sheet.Privacy -> PrivacySheet(vm)
        Sheet.Permissions -> PermissionsSheet(vm)
        Sheet.Filing -> FilingSheet(vm)
        is Sheet.MonthDetail -> MonthDetailSheet(vm, sheet.month)
    }
}

@Composable
private fun SheetTitle(title: String, sub: String? = null) {
    val c = gsColors
    Column(Modifier.fillMaxWidth()) {
        GsText(title, size = 17.sp, color = c.fg, weight = FontWeight(660), letterSpacing = (-0.2).sp)
        if (!sub.isNullOrBlank()) {
            GsText(
                sub,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                size = 12.5.sp,
                color = c.fgDim,
                lineHeight = 19.sp,
            )
        } else {
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
private fun FieldLabel(text: String, modifier: Modifier = Modifier) {
    GsText(
        text,
        modifier = modifier.padding(bottom = 6.dp),
        size = 11.5.sp,
        color = gsColors.fgDim,
        letterSpacing = 0.4.sp,
    )
}

@Composable
private fun PrivacySheet(vm: AppViewModel) {
    SheetTitle("隐私政策", "更新日期：2026 年 12 月 28 日 · 生效日期：2026 年 12 月 28 日")
    PrivacyPolicyBody()
    SheetActions {
        GsButton(
            "清除全部本地数据",
            onClick = {
                vm.askConfirm(
                    title = "清除全部本地数据",
                    message = "清除全部本地数据？\n包括工时记录、成员信息及隐私同意记录，此操作不可撤销。",
                    confirmText = "继续",
                    danger = true,
                ) {
                    vm.askConfirm(
                        title = "再次确认",
                        message = "再确认一次：全部数据将被永久删除，建议先导出备份。",
                        confirmText = "永久删除",
                        danger = true,
                    ) {
                        vm.wipeAllLocalData()
                    }
                }
            },
            modifier = Modifier.weight(1f),
            style = BtnStyle.Danger,
            small = true,
        )
        GsButton("我知道了", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), small = true)
    }
}

@Composable
private fun PermissionsSheet(vm: AppViewModel) {
    val c = gsColors
    val ctx = LocalContext.current
    SheetTitle("权限说明", "本应用仅申请实现对应功能所必需的权限，拒绝不影响基础记账")
    Column(Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PermissionRow("通知", "仅在您主动开启“断记提醒”时申请，用于发送本地提醒通知", "否")
        PermissionRow("开机启动", "重启后恢复本地断记提醒调度与小部件刷新", "否")
        PermissionRow("振动", "按键、提醒等操作反馈", "否")
        PermissionRow("文件导出 / 导入", "通过 Android 系统文件选择器（SAF）由您主动选择文件，不申请存储权限", "否")
        PermissionRow("网络", "6.0 不申请 INTERNET 权限，不含 WebView、本机回环服务或联网 SDK", "不申请")
    }
    GsText(
        "以上权限均不会用于收集、上传与功能无关的个人信息。您可以在系统设置中随时管理权限；拒绝通知等权限后，仍可正常使用记账、日历、统计、导出等基础功能。",
        modifier = Modifier.padding(bottom = 6.dp),
        size = 12.sp,
        color = c.fgDim,
        lineHeight = 19.sp,
    )
    SheetActions {
        GsButton(
            "系统设置",
            onClick = { PlatformActions.openAppSettings(ctx) },
            modifier = Modifier.weight(1f),
            style = BtnStyle.Line,
            small = true,
        )
        GsButton("我知道了", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), small = true)
    }
}

@Composable
private fun PermissionRow(name: String, use: String, required: String) {
    val c = gsColors
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .padding(horizontal = 12.dp, vertical = 10.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            GsText(name, size = 13.5.sp, color = c.fg, weight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            GsText("必需：$required", size = 11.sp, color = c.accentInk, weight = FontWeight.SemiBold)
        }
        GsText(use, modifier = Modifier.padding(top = 3.dp), size = 12.sp, color = c.fgDim, lineHeight = 18.sp)
    }
}

@Composable
private fun FilingSheet(vm: AppViewModel) {
    val c = gsColors
    val ctx = LocalContext.current
    SheetTitle("备案信息", "应用名称：工时　包名：cn.hgz.gongshi")
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface2)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        GsText("本应用为单机离线应用，无需备案。", size = 14.sp, color = c.fg, weight = FontWeight.SemiBold)
        GsText("备案查询：https://beian.miit.gov.cn/", size = 12.5.sp, color = c.fgDim)
    }
    SheetActions {
        GsButton(
            "查询",
            onClick = {
                val err = PlatformActions.openExternalUrl(ctx, "https://beian.miit.gov.cn/")
                if (err != null) vm.showToast(err)
            },
            modifier = Modifier.weight(1f),
            style = BtnStyle.Line,
            small = true,
        )
        GsButton("我知道了", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), small = true)
    }
}

// ======================= 姓名与年份 =======================

@Composable
private fun ProfileSheet(vm: AppViewModel) {
    val w = vm.work
    val member = w.activeMember()
    var name by remember { mutableStateOf(member?.name ?: "") }
    var year by remember { mutableStateOf(w.profile.year.toString()) }
    SheetTitle("姓名与年份", "年份决定首页、日历、统计显示哪一年的记录")
    GsField("姓名", name, { name = it.take(20) }, placeholder = "你的名字")
    GsField("年份", year, { year = it.filter { ch -> ch.isDigit() }.take(4) }, placeholder = "2026", numeric = true)
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton("保存", onClick = { vm.updateProfile(name, year) }, modifier = Modifier.weight(1f))
    }
    Hint("也可以直接点首页顶部的姓名区域修改。")
    Hint("保存后所有页面的年份与姓名立刻生效；已录入的数据都按日期保存，不会丢。")
}

// ======================= 成员 =======================

@Composable
private fun MembersSheet(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val y = w.profile.year
    val activeId = w.activeMember()?.id
    val stats = remember(data, y) {
        w.members.associate { m ->
            var h = 0.0
            var n = 0
            m.jobs.forEach { j ->
                h += Engine.yearStats(j, y).hours
                n += j.days.size
            }
            m.id to (h to n)
        }
    }
    SheetTitle("成员", "一台手机记几个人的账，各人的单位、时薪、目标都分开")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        w.members.forEach { m ->
            val (h, n) = stats[m.id] ?: (0.0 to 0)
            JobRow(
                color = parseHexColor(m.color),
                title = m.name,
                subtitle = "${Engine.hours(h)} h · $n 天 · ${m.jobs.size} 个单位",
                selected = m.id == activeId,
                onClick = { vm.pickMember(m.id) },
                trailing = {
                    IconButton("✎", onClick = { vm.sheet = Sheet.MemberEdit(m.id) }, size = 36.dp)
                },
            )
        }
    }
    GsButton(
        "+ 添加成员",
        onClick = {
            val id = vm.addMember()
            vm.sheet = Sheet.MemberEdit(id)
        },
        modifier = Modifier.padding(top = 14.dp),
        style = BtnStyle.Line,
    )
    SheetActions {
        GsButton("完成", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun MemberEditSheet(vm: AppViewModel, id: String) {
    val m = vm.work.members.firstOrNull { it.id == id } ?: return
    var name by remember { mutableStateOf(m.name) }
    var color by remember { mutableStateOf(m.color) }
    SheetTitle("编辑成员")
    GsField("称呼", name, { name = it.take(20) }, placeholder = "贺智杰 / 李四")
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        FieldLabel("颜色")
        ColorPickerRow(MCOLORS, color, onSelect = { c ->
            color = c
            vm.updateMemberColor(id, c)
        })
    }
    SheetActions {
        if (vm.work.members.size > 1) {
            GsButton(
                "删除",
                onClick = { vm.confirmDeleteMember(id) },
                modifier = Modifier.weight(1f),
                style = BtnStyle.Danger,
            )
        }
        GsButton(
            "保存",
            onClick = { vm.saveMember(id, name, color) },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 工作单位 =======================

@Composable
private fun JobsSheet(vm: AppViewModel) {
    val data = vm.data
    val w = data.work
    val y = w.profile.year
    val list = remember(data) { Engine.jobs(w) }
    val stats = remember(data, y) { list.associate { it.id to Engine.yearStats(it, y) } }
    val active = w.meta.activeJob ?: list.firstOrNull()?.id
    SheetTitle("工作单位", "每个单位各自记工时、各自算时薪，互不影响")
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        list.forEach { j ->
            val ys = stats[j.id] ?: Engine.yearStats(j, y)
            JobRow(
                color = parseHexColor(j.color),
                title = j.name,
                subtitle = "${Engine.hours(ys.hours)} h · ${Engine.money(ys.payCents)}",
                selected = j.id == active,
                onClick = { vm.pickJob(j.id) },
                trailing = {
                    IconButton("✎", onClick = { vm.sheet = Sheet.JobEdit(j.id) }, size = 36.dp)
                },
            )
        }
        if (list.size > 1) {
            JobRow(
                color = Color(0xFF8B5CF6),
                title = "全部",
                subtitle = "工时相加、金额相加，只看不改",
                selected = active == "all",
                onClick = { vm.pickJob("all") },
            )
        }
    }
    GsButton(
        "+ 新建单位",
        onClick = {
            val id = vm.addJob()
            vm.sheet = Sheet.JobEdit(id)
        },
        modifier = Modifier.padding(top = 14.dp),
        style = BtnStyle.Line,
    )
    SheetActions {
        GsButton("完成", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun JobEditSheet(vm: AppViewModel, id: String) {
    val w = vm.work
    val j = Engine.jobs(w).firstOrNull { it.id == id } ?: return
    var name by remember { mutableStateOf(j.name) }
    var color by remember { mutableStateOf(j.color) }
    SheetTitle("编辑单位")
    GsField("名称", name, { name = it.take(20) }, placeholder = "工厂 / B 店 / 工地")
    Column(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
        FieldLabel("颜色")
        ColorPickerRow(JCOLORS, color, onSelect = { c ->
            color = c
            vm.updateJobColor(id, c)
        })
    }
    SheetActions {
        if (Engine.jobs(w).size > 1) {
            GsButton(
                "删除",
                onClick = { vm.confirmDeleteJob(id) },
                modifier = Modifier.weight(1f),
                style = BtnStyle.Danger,
            )
        }
        GsButton(
            "保存",
            onClick = { vm.saveJob(id, name, color) },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 月目标 =======================

@Composable
private fun GoalSheet(vm: AppViewModel) {
    val member = vm.work.activeMember()
    val existing = member?.goal
    var type by remember { mutableStateOf(if (existing?.type == "money") "money" else "hours") }
    var value by remember {
        mutableStateOf(if (existing != null && existing.value > 0) plainNum(existing.value) else "")
    }
    var onlyThis by remember { mutableStateOf(existing?.month?.isNotEmpty() == true) }
    val isMoney = type == "money"
    val now = LocalDate.now()
    SheetTitle("月目标", "设了目标，主页环形会显示进度，达标变绿")
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        FieldLabel("类型")
        GsSeg(
            options = listOf("工时", "收入"),
            selectedIndex = if (isMoney) 1 else 0,
            onSelect = { type = if (it == 1) "money" else "hours" },
        )
    }
    GsField(
        label = if (isMoney) "目标金额（元）" else "目标工时（小时）",
        value = value,
        onValueChange = { value = it.filter { ch -> ch.isDigit() || ch == '.' }.take(9) },
        placeholder = if (isMoney) "8000" else "200",
        numeric = true,
    )
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        FieldLabel("生效范围")
        GsSeg(
            options = listOf("每月", "仅 ${now.monthValue} 月"),
            selectedIndex = if (onlyThis) 1 else 0,
            onSelect = { onlyThis = it == 1 },
        )
    }
    SheetActions {
        GsButton("清除目标", onClick = { vm.clearGoal() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = {
                val v = value.trim().toDoubleOrNull()
                if (v == null || !(v > 0)) vm.showToast("填一个大于 0 的数")
                else vm.saveGoal(type, v, onlyThis)
            },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 数字键盘 =======================

@Composable
private fun KeypadDisplay(raw: String) {
    val c = gsColors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface2)
            .padding(horizontal = 18.dp, vertical = 20.dp),
        contentAlignment = Alignment.Center,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            GsText(
                raw.ifEmpty { "0" },
                size = 44.sp,
                color = if (raw.isEmpty()) c.fgFaint else c.fg,
                weight = FontWeight(680),
                letterSpacing = (-1.4).sp,
                num = true,
                lineHeight = 46.sp,
            )
            GsText(
                "h",
                modifier = Modifier.padding(start = 5.dp, bottom = 5.dp),
                size = 15.sp,
                color = c.fgDim,
                weight = FontWeight.Medium,
            )
        }
    }
}

private fun keypadPress(raw: String, key: String): String {
    if (key == "⌫") return raw.dropLast(1)
    if (key == "." && raw.contains(".")) return raw
    if (key != "." && raw.length >= 4) return raw
    val base = if (raw == "0" && key != ".") "" else raw
    return base + key
}

@Composable
private fun NumberPad(
    onKey: (String) -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
) {
    val c = gsColors
    val keys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "0", "⌫")
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)) {
        keys.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 9.dp)) {
                row.forEach { k ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(if (compact) 42.dp else 56.dp)
                            .clip(RoundedCornerShape(if (compact) 11.dp else 14.dp))
                            .background(c.surface2)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onKey(k) },
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        GsText(
                            k,
                            size = if (compact) 17.sp else 23.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            num = true,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KeypadSheet(vm: AppViewModel, date: String) {
    val data = vm.data
    val ledger = remember(data) { Engine.viewOf(vm.work) }
    val cur = remember(data, date) { Engine.hoursOf(ledger, date) }
    var kd by remember { mutableStateOf(if (cur > 0) Engine.hoursShort(cur) else "") }
    val d = remember(date) { Engine.ymd(date) }
    SheetTitle("${d.second} 月 ${d.third} 日 · ${Engine.weekdayCN(date)}", "今天干了几小时？直接输数字")
    KeypadDisplay(kd)
    Spacer(Modifier.height(12.dp))
    NumberPad(onKey = { kd = keypadPress(kd, it) })
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "完成",
            onClick = { vm.setTodayFromKeypad(kd.ifEmpty { "0" }) },
            modifier = Modifier.weight(1f),
        )
    }
    Hint("输 8 就是 8 小时，输 7.5 就是七个半小时；上限 24 小时。")
}

@Composable
private fun QuickFillSheet(vm: AppViewModel, date: String) {
    val data = vm.data
    val ledger = remember(data) { Engine.viewOf(vm.work) }
    val cur = remember(data, date) { Engine.hoursOf(ledger, date) }
    var kd by remember { mutableStateOf(if (cur > 0) Engine.hoursShort(cur) else "") }
    var fresh by remember { mutableStateOf(cur > 0) }
    val d = remember(date) { Engine.ymd(date) }
    SheetTitle("${d.second}/${d.third} ${Engine.weekdayCN(date)} · 快填")
    KeypadDisplay(kd)
    Spacer(Modifier.height(10.dp))
    NumberPad(
        onKey = { k ->
            if (fresh) {
                kd = ""
                fresh = false
            }
            if (k == "⌫") fresh = false
            kd = keypadPress(kd, k)
        },
        modifier = Modifier.widthIn(max = 320.dp),
        compact = true,
    )
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = { vm.quickFill(date, kd.ifEmpty { "0" }) },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 日编辑 =======================

@Composable
private fun DayEditSheet(vm: AppViewModel, date: String) {
    DayEditCardContent(vm, date)
}

@Composable
private fun DayEditCardContent(vm: AppViewModel, date: String) {
    val c = gsColors
    val data = vm.data
    val ledger = remember(data) { Engine.viewOf(vm.work) }
    val rec = remember(data, date) { ledger.days[date] }
    var hours by remember { mutableStateOf(Engine.sanitize(Engine.hoursOf(ledger, date))) }
    var note by remember { mutableStateOf(rec?.note ?: "") }
    val costs = remember(data, date) {
        mutableStateMapOf<String, String>().also { map ->
            val src = Engine.costOf(ledger, date)
            COST_NAMES.forEach { tag ->
                val v = src[tag] ?: 0.0
                map[tag] = if (v > 0) formatCost(v) else ""
            }
        }
    }
    val d = remember(date) { Engine.ymd(date) }
    val rate = remember(data, date) { Engine.rateFor(ledger, date) }
    val cen = round(hours * 2) * round(rate * 100) / 2

    Column(Modifier.fillMaxWidth()) {
        GsText(
            "${d.second} 月 ${d.third} 日 · ${Engine.weekdayCN(date)}",
            size = 17.sp,
            color = c.fg,
            weight = FontWeight(660),
            letterSpacing = (-0.2).sp,
        )
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)) {
            GsText("时薪 ${Engine.moneyPlain(round(rate * 100))} · 当日工资 ", size = 12.5.sp, color = c.fgDim)
            GsText(Engine.money(cen), size = 12.5.sp, color = c.fg, weight = FontWeight.SemiBold, num = true)
        }
    }
    // Stepper
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(c.surface2)
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        StepButton("−") { hours = Engine.sanitize(hours - 0.5) }
        Row(
            modifier = Modifier.widthIn(min = 124.dp).padding(horizontal = 10.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.Center,
        ) {
            GsText(
                Engine.hoursShort(hours),
                size = 34.sp,
                color = c.fg,
                weight = FontWeight(680),
                letterSpacing = (-0.9).sp,
                num = true,
            )
            GsText(
                " h",
                modifier = Modifier.padding(bottom = 3.dp),
                size = 14.sp,
                color = c.fgDim,
                weight = FontWeight.Medium,
            )
        }
        StepButton("+") { hours = Engine.sanitize(hours + 0.5) }
    }
    // Quicks
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(7.dp),
    ) {
        listOf(8, 9, 10, 11, 12).forEach { h ->
            val on = kotlin.math.abs(hours - h) < 1e-9
            Box(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(if (on) c.accentSoft else c.surface2)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { hours = h.toDouble() },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                GsText(
                    h.toString(),
                    size = 13.5.sp,
                    color = if (on) c.accentInk else c.fgDim,
                    weight = FontWeight.SemiBold,
                    num = true,
                )
            }
        }
    }
    // 报销项目
    Column(Modifier.fillMaxWidth().padding(top = 16.dp, bottom = 14.dp)) {
        FieldLabel("报销项目（元）")
        Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
            COST_NAMES.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    pair.forEach { tag ->
                        CostCell(tag, costs[tag] ?: "", { costs[tag] = it }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Hint("只填数字，单位元；留空表示这天没有这项")
    }
    GsField(
        label = "备注",
        value = note,
        onValueChange = { note = it.take(200) },
        placeholder = "写点当天的情况，可留空",
        singleLine = false,
        minHeight = 64.dp,
    )
    SheetActions {
        GsButton("删除", onClick = { vm.deleteDay(date) }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = {
                val parsed = HashMap<String, Double>()
                for (tag in COST_NAMES) {
                    val v = costs[tag]?.trim()?.toDoubleOrNull() ?: 0.0
                    if (v.isFinite() && v > 0) parsed[tag] = v
                }
                vm.saveDay(date, hours, note, parsed)
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun StepButton(text: String, onClick: () -> Unit) {
    val c = gsColors
    Box(
        modifier = Modifier
            .size(52.dp)
            .shadow(1.dp, RoundedCornerShape(14.dp), clip = false)
            .clip(RoundedCornerShape(14.dp))
            .background(c.surface)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        GsText(text, size = 24.sp, color = c.accentInk, weight = FontWeight.SemiBold)
    }
}

@Composable
private fun CostCell(tag: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .padding(horizontal = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        GsText(tag, size = 13.sp, color = c.fgDim, weight = FontWeight.SemiBold, maxLines = 1)
        BasicTextField(
            value = value,
            onValueChange = { raw ->
                onChange(raw.filter { it.isDigit() || it == '.' }.take(9))
            },
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(
                color = c.fg,
                fontSize = 15.sp,
                fontWeight = FontWeight(620),
                textAlign = TextAlign.End,
            ),
            singleLine = true,
            cursorBrush = SolidColor(c.accent),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) {
                        GsText("0.00", size = 13.sp, color = c.fgFaint, weight = FontWeight.Medium)
                    }
                    inner()
                }
            },
        )
    }
}

private fun formatCost(v: Double): String {
    val rounded = floor2(v)
    return if (kotlin.math.abs(rounded - kotlin.math.round(rounded)) < 1e-9) {
        kotlin.math.round(rounded).toLong().toString()
    } else {
        String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
    }
}

private fun floor2(v: Double): Double = kotlin.math.floor(v * 100.0 + 0.5) / 100.0

// ======================= 时薪多档 =======================

@Composable
private fun RatesSheet(vm: AppViewModel) {
    val data = vm.data
    val ledger = remember(data) { Engine.viewOf(vm.work) }
    val rows = remember {
        mutableStateListOf<Pair<String, String>>().also { list ->
            ledger.rates.forEach { r -> list.add(r.effectiveFrom to plainNum(r.rate)) }
        }
    }
    SheetTitle("时薪设置", "每档从「生效日期」当天整日起生效，可加多档")
    rows.forEachIndexed { i, row ->
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CompactDateInput(
                value = row.first,
                onChange = { rows[i] = it to rows[i].second },
                modifier = Modifier.weight(1.2f),
            )
            CompactNumberInput(
                value = row.second,
                onChange = { rows[i] = rows[i].first to it },
                modifier = Modifier.weight(0.8f),
            )
        }
    }
    GsButton(
        "+ 增加一档",
        onClick = { rows.add(todayStr() to "0") },
        style = BtnStyle.Line,
        small = true,
    )
    Hint("改完点保存，全年与历史金额会立即重算。")
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = {
                val clean = rows.mapNotNull { (d, r) ->
                    val v = r.trim().toDoubleOrNull()
                    if (d.isNotBlank() && v != null && v > 0) d.trim() to v else null
                }.sortedBy { it.first }
                vm.saveRates(clean)
            },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 发薪 / 扣款 =======================

@Composable
private fun PaySheet(vm: AppViewModel) {
    var date by remember { mutableStateOf(todayStr()) }
    var amount by remember { mutableStateOf("") }
    val methods = listOf("微信", "支付宝", "银行卡", "现金")
    var methodIdx by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("") }
    SheetTitle("记一笔发薪", "日期填实际到账日")
    DateInputField("到账日期", date, { date = it })
    GsField(
        "金额（元）", amount,
        { amount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
        placeholder = "5000", numeric = true,
    )
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        FieldLabel("方式")
        GsSeg(methods, methodIdx, { methodIdx = it }, small = true)
    }
    GsField("说明", note, { note = it.take(60) }, placeholder = "8 月工资")
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = {
                val amt = amount.trim().toDoubleOrNull()
                if (date.isBlank() || amt == null || !(amt > 0)) {
                    vm.showToast("日期和金额要填")
                } else {
                    vm.addPayout(date.trim(), amt, methods[methodIdx], note.trim())
                }
            },
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun DedSheet(vm: AppViewModel) {
    val kinds = listOf("借支", "餐费", "社保", "其它")
    var date by remember { mutableStateOf(todayStr()) }
    var amount by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("借支") }
    var note by remember { mutableStateOf("") }
    SheetTitle("记一笔扣款", "从待发工资里减掉的部分")
    DateInputField("日期", date, { date = it })
    GsField(
        "金额（元）", amount,
        { amount = it.filter { ch -> ch.isDigit() || ch == '.' }.take(10) },
        placeholder = "500", numeric = true,
    )
    Column(Modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        FieldLabel("类型")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            kinds.forEach { k ->
                val on = kind == k
                val c = gsColors
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (on) c.accentSoft else c.surface2)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { kind = k },
                        )
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    GsText(
                        k,
                        size = 13.sp,
                        color = if (on) c.accentInk else c.fgDim,
                        weight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
    GsField("备注", note, { note = it.take(60) }, placeholder = "8 月借支")
    SheetActions {
        GsButton("取消", onClick = { vm.closeSheet() }, modifier = Modifier.weight(1f), style = BtnStyle.Line)
        GsButton(
            "保存",
            onClick = {
                val amt = amount.trim().toDoubleOrNull()
                if (date.isBlank() || amt == null || !(amt > 0)) {
                    vm.showToast("日期和金额要填")
                } else {
                    vm.addDeduction(date.trim(), amt, kind, note.trim())
                }
            },
            modifier = Modifier.weight(1f),
        )
    }
}

// ======================= 日期输入与日期选择 =======================

@Composable
fun DateInputField(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        FieldLabel(label)
        DateBox(value, onChange, Modifier.fillMaxWidth())
    }
}

@Composable
private fun CompactDateInput(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    DateBox(value, onChange, modifier)
}

@Composable
private fun DateBox(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    var open by remember { mutableStateOf(false) }
    Row(
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { open = true },
            )
            .padding(horizontal = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GsText(
            value.ifBlank { "选择日期" },
            modifier = Modifier.weight(1f),
            size = 15.sp,
            color = if (value.isBlank()) c.fgFaint else c.fg,
            num = true,
            maxLines = 1,
        )
        GsText("▾", size = 13.sp, color = c.fgDim)
    }
    if (open) {
        GsDatePickerDialog(
            initial = value,
            onDismiss = { open = false },
            onPick = {
                onChange(it)
                open = false
            },
        )
    }
}

@Composable
private fun GsDatePickerDialog(
    initial: String,
    onDismiss: () -> Unit,
    onPick: (String) -> Unit,
) {
    val c = gsColors
    val initDate = runCatching { LocalDate.parse(initial) }.getOrNull() ?: LocalDate.now()
    var year by remember { mutableIntStateOf(initDate.year) }
    var month by remember { mutableIntStateOf(initDate.monthValue) }
    Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton("‹", onClick = {
                    if (month <= 1) { month = 12; year -= 1 } else month -= 1
                }, size = 38.dp)
                GsText(
                    "$year 年 $month 月",
                    modifier = Modifier.weight(1f),
                    size = 16.sp,
                    color = c.fg,
                    weight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center,
                    num = true,
                )
                IconButton("›", onClick = {
                    if (month >= 12) { month = 1; year += 1 } else month += 1
                }, size = 38.dp)
            }
            Row(Modifier.fillMaxWidth().padding(bottom = 4.dp)) {
                listOf("一", "二", "三", "四", "五", "六", "日").forEach { d ->
                    GsText(d, modifier = Modifier.weight(1f), size = 11.sp, color = c.fgFaint, textAlign = TextAlign.Center)
                }
            }
            val first = LocalDate.of(year, month, 1)
            val lead = first.dayOfWeek.value - 1
            val n = Engine.daysInMonth(year, month)
            val total = ((lead + n + 6) / 7) * 7
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                var idx = 0
                while (idx < total) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (col in 0 until 7) {
                            val pos = idx + col
                            val day = pos - lead + 1
                            if (pos < lead || day > n) {
                                Spacer(Modifier.weight(1f).aspectRatio(1f))
                            } else {
                                val ds = Engine.ds(year, month, day)
                                val selected = ds == initial
                                val today = ds == todayStr()
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .aspectRatio(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) c.accent else Color.Transparent)
                                        .then(if (today && !selected) Modifier.border(1.5.dp, c.accent, RoundedCornerShape(10.dp)) else Modifier)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null,
                                            onClick = { onPick(ds) },
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    GsText(
                                        day.toString(),
                                        size = 13.5.sp,
                                        color = if (selected) c.onPrimary else c.fg,
                                        weight = if (selected || today) FontWeight.SemiBold else FontWeight.Normal,
                                        num = true,
                                    )
                                }
                            }
                        }
                    }
                    idx += 7
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GsButton(
                    "今天",
                    onClick = { onPick(todayStr()) },
                    modifier = Modifier.weight(1f),
                    style = BtnStyle.Soft,
                    small = true,
                )
                GsButton(
                    "取消",
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f),
                    style = BtnStyle.Line,
                    small = true,
                )
            }
        }
    }
}

@Composable
private fun CompactNumberInput(value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    BasicTextField(
        value = value,
        onValueChange = { raw -> onChange(raw.filter { it.isDigit() || it == '.' }.take(9)) },
        modifier = modifier
            .height(46.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2),
        textStyle = TextStyle(color = c.fg, fontSize = 15.sp),
        singleLine = true,
        cursorBrush = SolidColor(c.accent),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = KeyboardType.Decimal),
        decorationBox = { inner ->
            Box(
                modifier = Modifier.fillMaxSize().padding(horizontal = 13.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (value.isEmpty()) GsText("时薪", size = 15.sp, color = c.fgFaint)
                inner()
            }
        },
    )
}


@Composable
private fun NoteCardMorphOverlay(vm: AppViewModel, date: String) {
    val c = gsColors
    val density = LocalDensity.current
    val src = vm.noteMorphRect!!
    val dst = vm.noteCardRect!!
    val visible = vm.sheet is Sheet.DayEdit
    val progress = remember { Animatable(if (visible) 0f else 1f) }
    var openedOnce by remember { mutableStateOf(false) }
    LaunchedEffect(visible) {
        if (visible) {
            openedOnce = true
            progress.animateTo(
                1f,
                spring(dampingRatio = 0.80f, stiffness = 320f, visibilityThreshold = 0.001f),
            )
        } else {
            progress.animateTo(
                0f,
                spring(dampingRatio = 0.82f, stiffness = 340f, visibilityThreshold = 0.001f),
            )
            if (vm.sheet == null) {
                vm.noteMorphRect = null
            }
        }
    }
    val p = progress.value.coerceIn(0f, 1f)
    // Fluid flow: horizontal first then full rect; size/pos/radius interpolate.
    // Start from capsule (src), expand to cover the whole Today card (dst).
    val curLeft = src.left + (dst.left - src.left) * p
    val curTop = src.top + (dst.top - src.top) * p
    val curRight = src.right + (dst.right - src.right) * p
    val curBottom = src.bottom + (dst.bottom - src.bottom) * p
    val curW = curRight - curLeft
    val curH = curBottom - curTop
    val capsuleR = src.height * 0.5f
    val cardR = with(density) { 20.dp.toPx() }
    val curR = capsuleR + (cardR - capsuleR) * p

    Box(Modifier.fillMaxSize()) {
        // Subtle scrim only on the area outside expanded card.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { alpha = p * 0.55f }
                .background(Color(0x3314110E))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = { if (p > 0.5f) vm.closeSheet() },
                )
        )
        val curWDp = with(density) { curW.coerceAtLeast(1f).toDp() }
        val curHDp = with(density) { curH.coerceAtLeast(1f).toDp() }
        val curRDp = with(density) { curR.coerceAtLeast(0f).toDp() }
        Box(
            modifier = Modifier
                .offset { IntOffset(curLeft.roundToInt(), curTop.roundToInt()) }
                .size(curWDp, curHDp)
                .shadow(18.dp, RoundedCornerShape(curRDp), clip = false)
                .clip(RoundedCornerShape(curRDp))
                .background(c.surface)
                .border(1.dp, c.cardBorder, RoundedCornerShape(curRDp))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {},
                )
        ) {
            val contentAlpha = if (p > 0.6f) ((p - 0.6f) / 0.4f).coerceIn(0f, 1f) else 0f
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { alpha = contentAlpha }
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 14.dp, end = 14.dp, top = 8.dp, bottom = 8.dp),
            ) {
                CompactNoteCardContent(vm, date)
            }
        }
    }
    if (!visible && !openedOnce) {
        // no-op
    }
}


/** Compact note-card content shown inside the fluid-morphed Today card: back, 6 expense cells, note box, save. */
@Composable
private fun CompactNoteCardContent(vm: AppViewModel, date: String) {
    val c = gsColors
    val data = vm.data
    val ledger = remember(data) { Engine.viewOf(vm.work) }
    val rec = remember(data, date) { ledger.days[date] }
    var note by remember(data, date) { mutableStateOf(rec?.note ?: "") }
    val costs = remember(data, date) {
        mutableStateMapOf<String, String>().also { map ->
            val src = Engine.costOf(ledger, date)
            COST_NAMES.forEach { tag ->
                val v = src[tag] ?: 0.0
                map[tag] = if (v > 0) formatCost(v) else ""
            }
        }
    }
    val hours = remember(data, date) { Engine.sanitize(Engine.hoursOf(ledger, date)) }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(30.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(c.surface2)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { vm.closeSheet() },
                    )
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText("‹ 返回", size = 11.5.sp, color = c.fgDim, weight = FontWeight.SemiBold)
            }
            GsText("备注", size = 13.5.sp, color = c.fg, weight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            GsText(date.substring(5), size = 11.sp, color = c.fgDim, num = true)
        }
        Spacer(Modifier.height(6.dp))
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            COST_NAMES.chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    pair.forEach { tag ->
                        CompactCostCell(tag, costs[tag] ?: "", { costs[tag] = it }, Modifier.weight(1f))
                    }
                    if (pair.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        BasicTextField(
            value = note,
            onValueChange = { note = it.take(200) },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(c.surface2)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            textStyle = TextStyle(color = c.fg, fontSize = 13.sp),
            cursorBrush = SolidColor(c.accent),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterStart) {
                    if (note.isEmpty()) {
                        GsText("备注（可留空）", size = 12.5.sp, color = c.fgFaint)
                    }
                    inner()
                }
            },
        )
        Spacer(Modifier.height(7.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GsText("只改备注与报销，工时保持不变", size = 10.5.sp, color = c.fgFaint, modifier = Modifier.weight(1f), maxLines = 1)
            Box(
                modifier = Modifier
                    .height(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Brush.linearGradient(listOf(c.accent2, c.accentBtn)))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            val parsed = HashMap<String, Double>()
                            for (tag in COST_NAMES) {
                                val v = costs[tag]?.trim()?.toDoubleOrNull() ?: 0.0
                                if (v.isFinite() && v > 0) parsed[tag] = v
                            }
                            vm.saveDay(date, hours, note, parsed)
                        },
                    )
                    .padding(horizontal = 14.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText("保存", size = 12.5.sp, color = c.onPrimary, weight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
private fun CompactCostCell(tag: String, value: String, onChange: (String) -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    Row(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(c.surface2)
            .padding(horizontal = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        GsText(tag, size = 12.sp, color = c.fgDim, weight = FontWeight.SemiBold, maxLines = 1)
        BasicTextField(
            value = value,
            onValueChange = { raw -> onChange(raw.filter { it.isDigit() || it == '.' }.take(9)) },
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(
                color = c.fg,
                fontSize = 13.5.sp,
                fontWeight = FontWeight(620),
                textAlign = TextAlign.End,
            ),
            singleLine = true,
            cursorBrush = SolidColor(c.accent),
            decorationBox = { inner ->
                Box(contentAlignment = Alignment.CenterEnd) {
                    if (value.isEmpty()) GsText("0.00", size = 11.5.sp, color = c.fgFaint)
                    inner()
                }
            },
        )
    }
}
