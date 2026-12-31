package cn.hgz.gongshi.ui

import android.app.Activity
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.hgz.gongshi.AppViewModel

@Composable
fun PrivacyGate(vm: AppViewModel) {
    val c = gsColors
    val ctx = LocalContext.current
    var rejected by remember { mutableStateOf(false) }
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
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            if (rejected) {
                GsText(
                    "需要您的同意",
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(c.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    size = 11.sp,
                    color = c.accentInk,
                    weight = FontWeight.SemiBold,
                )
                GsText(
                    "未同意隐私政策",
                    modifier = Modifier.padding(top = 10.dp),
                    size = 22.sp,
                    color = c.fg,
                    weight = FontWeight(680),
                )
                GsText(
                    "本应用的工时与工资数据仅保存在您的设备本机。若您不同意《隐私政策》，我们将无法处理这些数据，您将无法使用本应用。",
                    modifier = Modifier.padding(top = 10.dp),
                    size = 13.5.sp,
                    color = c.fgDim,
                    lineHeight = 22.sp,
                )
                Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    GsText("· 我们不会收集或上传您的任何个人信息；", size = 13.sp, color = c.fgDim, lineHeight = 21.sp)
                    GsText("· 您可以退出应用，或再次阅读隐私政策后选择同意。", size = 13.sp, color = c.fgDim, lineHeight = 21.sp)
                }
                Spacer(Modifier.height(20.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    GsButton(
                        "再次阅读",
                        onClick = { rejected = false },
                        modifier = Modifier.weight(1f),
                        style = BtnStyle.Line,
                    )
                    GsButton(
                        "退出应用",
                        onClick = { (ctx as? Activity)?.finish() },
                        modifier = Modifier.weight(1f),
                    )
                }
                GsText(
                    "退出后您可随时重新打开应用并选择同意。",
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                    size = 11.sp,
                    color = c.fgFaint,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            } else {
                GsText(
                    "隐私保护提示",
                    modifier = Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(c.accentSoft)
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    size = 11.sp,
                    color = c.accentInk,
                    weight = FontWeight.SemiBold,
                )
                GsText(
                    "欢迎使用「工时」",
                    modifier = Modifier.padding(top = 10.dp),
                    size = 22.sp,
                    color = c.fg,
                    weight = FontWeight(680),
                )
                GsText(
                    "我们非常重视您的个人信息和隐私保护。在您使用本应用前，请仔细阅读并了解以下内容：",
                    modifier = Modifier.padding(top = 8.dp),
                    size = 13.sp,
                    color = c.fgDim,
                    lineHeight = 20.sp,
                )
                Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    GsText("· 本应用为本地离线工具，不设账号，不接入广告、统计或第三方 SDK；", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
                    GsText("· 您的工时、工资、备注等数据仅保存在本机；", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
                    GsText("· 仅在您主动使用通知、导出等相应功能时申请相应权限。", size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp)
                }
                Column(
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .fillMaxWidth()
                        .height(280.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(c.surface2)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    PrivacyPolicyBody()
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    GsButton(
                        "拒绝",
                        onClick = { rejected = true },
                        modifier = Modifier.weight(1f),
                        style = BtnStyle.Line,
                    )
                    GsButton(
                        "同意并继续",
                        onClick = { vm.acceptPrivacy() },
                        modifier = Modifier.weight(1f),
                    )
                }
                GsText(
                    "点击「同意并继续」即表示您已阅读并同意《隐私政策》",
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    size = 11.sp,
                    color = c.fgFaint,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                )
            }
        }
    }
}

@Composable
fun PrivacyPolicyBody() {
    val c = gsColors
    @Composable
    fun h(text: String) = GsText(
        text,
        modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
        size = 13.5.sp,
        color = c.fg,
        weight = FontWeight(680),
    )
    @Composable
    fun p(text: String) = GsText(
        text,
        modifier = Modifier.padding(bottom = 7.dp),
        size = 12.5.sp,
        color = c.fgDim,
        lineHeight = 20.sp,
    )
    h("更新日期：2026 年 12 月 28 日　生效日期：2026 年 12 月 28 日")
    p("「工时」由个人开发者（以下简称“我们”）开发并运营。本隐私政策适用于「工时」应用（包名：cn.hgz.gongshi）。")
    h("一、我们如何处理您的信息")
    p("本应用是一款本地离线工时记录工具，不设账号体系，不接入广告、统计或第三方 SDK，不会将您的个人信息上传至开发者服务器。您主动录入的工时、时薪、工资、发薪、扣款、备注、成员及工作单位信息，仅保存在您设备上的应用私有数据库（Room）、应用私有配置文件，以及桌面小部件所需的本地缓存中。")
    h("二、设备权限及使用目的")
    p("通知（POST_NOTIFICATIONS）：可选权限。仅在您主动开启“断记提醒”时申请，用于在本地发送提醒通知；拒绝后不影响记账等其他功能。")
    p("开机启动（RECEIVE_BOOT_COMPLETED）：可选权限。用于设备重启后恢复本地断记提醒的调度以及桌面小部件刷新，不读取任何个人信息。")
    p("振动（VIBRATE）：仅用于按键、提醒等操作反馈，不涉及个人信息。")
    p("文件导出/导入：使用 Android 系统文件选择器（SAF）由您主动选择保存位置或文件，本应用不申请存储权限，也不会读取无关文件。")
    p("网络：本应用不申请 INTERNET 权限，不含 WebView、本机回环服务或任何联网 SDK，不会向开发者或第三方传输任何数据。应用内备案查询等外链会交由系统浏览器打开。")
    h("三、信息的共享、转让与公开披露")
    p("我们不会向任何第三方出售、出租、共享、转让或公开披露您的个人信息。您授权文件夹后，完整账本将以明文同步到所选位置，并按设置保存历史备份。手动导出文件也会写入该目录。卸载或清除本机数据不会删除这些文件，请自行管理。选择云盘时，其服务商可能同步这些文件；或法律法规要求、有权机关依法要求提供时除外。")
    p("长按分享至微信时，应用会生成当前年份的 Excel 临时文件并授权微信读取。请在微信中确认收件人及发送内容。")
    h("四、信息的存储与删除")
    p("您的数据存储在设备本机，直至您主动删除。您可以通过「我的 → 数据与备份 → 清空数据」清除当前工时与发薪记录；通过「我的 → 隐私与合规 → 隐私政策 → 清除全部本地数据」清除全部本地数据及隐私同意记录（即撤回同意）；或在系统设置中清除“工时”的应用数据、卸载本应用。")
    p("本应用无账号体系，无需注册或登录，也不保存任何账号信息。")
    h("五、数据安全")
    p("我们已采取合理的安全措施保护您的本地数据，包括关闭系统自动备份（allowBackup=false）、禁止明文 HTTP 网络访问、不申请网络权限、不接入广告/统计/第三方 SDK 等。请您妥善保管设备与锁屏密码。")
    h("六、未成年人保护")
    p("本应用主要面向成年劳动者。若您未满 14 周岁，请在监护人陪同下阅读本政策并在取得监护人同意后使用。")
    h("七、本政策的更新")
    p("我们可能会适时更新本隐私政策。更新后，我们会在应用内以弹窗或显著方式提示您重新阅读并征得您的同意。未经您同意，我们不会削减您依据本政策享有的权利。")
    h("八、联系我们")
    p("如您对本隐私政策或个人信息保护有任何疑问、意见或投诉，请通过以下方式联系我们：\n开发者：个人开发者\n联系邮箱：2856047180@qq.com")
    h("附：备案信息说明")
    p("应用名称：工时　包名：cn.hgz.gongshi\n备案情况：本应用为单机离线应用，无需备案。\n备案查询：https://beian.miit.gov.cn/")
}
