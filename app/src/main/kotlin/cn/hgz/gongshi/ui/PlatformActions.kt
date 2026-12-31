package cn.hgz.gongshi.ui

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.print.PrintAttributes
import android.print.PrintManager
import cn.hgz.gongshi.engine.PrintSpecBuilder
import cn.hgz.gongshi.engine.WorkState
import cn.hgz.gongshi.print.PrintPdfRenderer

object PlatformActions {
    const val UPDATE_URL = "https://github.com/qq2848971585-ctrl/gongshi"

    /** Opens the Android print framework; the system dialog can print or save as PDF. */
    fun printYear(context: Context, state: WorkState): String? {
        val pm = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            ?: return "无法调用系统打印服务"
        return try {
            val spec = PrintSpecBuilder.build(state)
            val attrs = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()
            pm.print("工时记录", PrintPdfRenderer.Adapter(spec), attrs)
            null
        } catch (e: Exception) {
            "打印失败：${e.message ?: ""}"
        }
    }

    fun requestPinWidget(activity: Activity, cls: Class<*>): String? {
        if (Build.VERSION.SDK_INT < 26) return "系统版本过低，请在桌面长按添加小部件"
        return try {
            val mgr = AppWidgetManager.getInstance(activity)
            if (!mgr.isRequestPinAppWidgetSupported) return "长按桌面 → 小部件 → 工时"
            val ok = mgr.requestPinAppWidget(ComponentName(activity, cls), null, null)
            if (ok) null else "长按桌面 → 小部件 → 工时"
        } catch (e: Exception) {
            "无法自动添加，请长按桌面手动添加"
        }
    }

    fun openNotifySettings(context: Context) {
        cn.hgz.gongshi.widget.RemindService.openNotifySettings(context)
    }

    fun openAppSettings(context: Context) {
        try {
            val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.parse("package:${context.packageName}")
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (_: Exception) {}
    }

    fun openExternalUrl(context: Context, url: String): String? {
        return try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url)).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            null
        } catch (e: Exception) {
            "无法打开浏览器"
        }
    }
}
