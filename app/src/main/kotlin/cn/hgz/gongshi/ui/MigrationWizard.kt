package cn.hgz.gongshi.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import cn.hgz.gongshi.AppViewModel

@Composable
fun MigrationWizard(vm: AppViewModel) {
    val c = gsColors
    var confirmEmpty by remember { mutableStateOf(false) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) vm.migrationImportUri(uri)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(c.bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(c.surface)
                .border(1.dp, c.cardBorder, RoundedCornerShape(24.dp))
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            GsText(
                "6.0 数据迁移",
                size = 22.sp,
                color = c.fg,
                weight = FontWeight(680),
            )
            GsText(
                "检测到旧版（5.25）的数据。6.0 不会自动读取旧版 WebView 中的数据，请按下面方式迁移：",
                modifier = Modifier.padding(top = 10.dp),
                size = 13.5.sp,
                color = c.fgDim,
                lineHeight = 21.sp,
            )
            Column(
                modifier = Modifier
                    .padding(top = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(c.surface2)
                    .padding(horizontal = 13.dp, vertical = 11.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp),
            ) {
                GsText("如何回到 5.25 导出：", size = 13.sp, color = c.fg, weight = FontWeight.SemiBold)
                GsText("1. 先不要卸载 5.25，打开旧版「工时」；", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
                GsText("2. 进入「我的 → 数据与备份 → 导出 JSON」保存备份文件；", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
                GsText("3. 回到 6.0，点击下方按钮选择该 JSON 文件导入。", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
            }
            GsText(
                "导入成功后将同时迁移主题色、深浅模式和断记提醒设置；旧版 WebView 数据会先标记为待删除，并在下一次冷启动时清理。",
                modifier = Modifier.padding(top = 12.dp),
                size = 12.sp,
                color = c.fgFaint,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(10.dp))
            GsButton(
                "选择 5.25 导出的 JSON 导入",
                onClick = { picker.launch(arrayOf("application/json", "application/octet-stream", "text/plain", "*/*")) },
                modifier = Modifier.padding(top = 10.dp),
            )
            GsButton(
                "以空数据开始",
                onClick = { confirmEmpty = true },
                modifier = Modifier.padding(top = 10.dp),
                style = BtnStyle.Line,
            )
            GsText(
                "「以空数据开始」将放弃迁移旧记录，且旧版 WebView 中的记录无法被 6.0 读取。",
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                size = 11.sp,
                color = c.fgFaint,
                lineHeight = 17.sp,
            )
        }
    }

    if (confirmEmpty) {
        Dialog(onDismissRequest = { confirmEmpty = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(c.surface)
                    .border(1.dp, c.cardBorder, RoundedCornerShape(22.dp))
                    .padding(horizontal = 20.dp, vertical = 18.dp),
            ) {
                GsText("以空数据开始？", size = 17.sp, color = c.fg, weight = FontWeight(660))
                GsText(
                    "旧版 5.25 的工时记录不会被迁移，之后无法在 6.0 中恢复；建议先返回并导入 5.25 导出的 JSON。",
                    modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
                    size = 13.5.sp,
                    color = c.fgDim,
                    lineHeight = 20.sp,
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GsButton("取消", onClick = { confirmEmpty = false }, modifier = Modifier.weight(1f), style = BtnStyle.Line, small = true)
                    GsButton(
                        "确认以空数据开始",
                        onClick = {
                            confirmEmpty = false
                            vm.completeMigrationEmpty()
                        },
                        modifier = Modifier.weight(1f),
                        style = BtnStyle.Danger,
                        small = true,
                    )
                }
            }
        }
    }
}
