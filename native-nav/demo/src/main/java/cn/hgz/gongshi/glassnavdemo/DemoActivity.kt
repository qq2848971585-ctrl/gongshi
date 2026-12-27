package cn.hgz.gongshi.glassnavdemo

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.WindowCompat
import cn.hgz.gongshi.glassnav.GlassNav

class DemoActivity : Activity() {
    private lateinit var web: WebView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = Color.TRANSPARENT
        window.navigationBarColor = Color.TRANSPARENT
        window.attributes = window.attributes.apply {
            layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        web = WebView(this)
        web.setBackgroundColor(Color.parseColor("#FBF7F2"))
        web.settings.javaScriptEnabled = true
        web.settings.domStorageEnabled = true
        web.webViewClient = WebViewClient()
        web.setPadding(0, 0, 0, 0)
        setContentView(web)
        GlassNav.install(this, web)
        web.loadDataWithBaseURL("https://demo.local/", HTML, "text/html", "utf-8", null)
        web.visibility = View.VISIBLE
        web.requestApplyInsets()
    }

    companion object {
        private val HTML = """
<!doctype html>
<html lang="zh-CN"><head><meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1,viewport-fit=cover">
<style>
*{box-sizing:border-box}
html,body{margin:0;font-family:system-ui,-apple-system,"Noto Sans SC",sans-serif;background:#FBF7F2;color:#1C1917}
.hero{padding:calc(env(safe-area-inset-top,0px) + 46px) 20px 20px;background:linear-gradient(135deg,#FFE8D2 0%,#FBF7F2 45%,#E9F1FF 100%)}
.hero h1{margin:0 0 6px;font-size:30px;letter-spacing:-.03em}
.hero p{margin:0;color:#6E6862;font-size:14px}
.cards{padding:14px 16px 180px;display:flex;flex-direction:column;gap:12px}
.card{border-radius:20px;padding:18px;color:#fff;box-shadow:0 10px 28px -14px rgba(28,25,23,.28)}
.c1{background:linear-gradient(135deg,#F97316,#FB923C)}
.c2{background:linear-gradient(135deg,#2563EB,#38BDF8)}
.c3{background:linear-gradient(135deg,#059669,#34D399)}
.c4{background:linear-gradient(135deg,#DB2777,#FB7185)}
.card b{display:block;font-size:22px;margin-bottom:4px}
.card span{font-size:13px;opacity:.9}
.tabview{margin:14px 16px 0;border-radius:20px;background:#fff;padding:18px;box-shadow:0 10px 28px -18px rgba(0,0,0,.25);font-size:15px}
</style></head><body>
<div class="hero"><h1 id="title">主页</h1><p id="sub">原生 Compose Liquid Glass 导航栏演示 · 向下滚动看玻璃折射</p></div>
<div class="tabview" id="tabview">当前标签：主页</div>
<div class="cards">
  <div class="card c1"><b>今日工时 8.5 h</b><span>08:30 – 17:30 · 休息 0.5h</span></div>
  <div class="card c2"><b>本月工资 ¥6,420.00</b><span>应发 ¥6,800 · 已发 ¥500</span></div>
  <div class="card c3"><b>本月工时 168.5 h</b><span>目标 174 h · 完成 96.8%</span></div>
  <div class="card c4"><b>断记提醒</b><span>每天 21:00 提醒记录工时</span></div>
  <div class="card c1"><b>按时间段设置时薪</b><span>工作日 ¥38/h · 周末 ¥45/h</span></div>
  <div class="card c2"><b>Excel 导入导出</b><span>兼容原始表格模板</span></div>
  <div class="card c3"><b>桌面小部件</b><span>小 / 中 / 大三种尺寸</span></div>
  <div class="card c4"><b>本地备份</b><span>JSON / CSV 导出与恢复</span></div>
</div>
<script>
var dark = matchMedia('(prefers-color-scheme: dark)').matches;
var LABELS = {today:'主页', cal:'日历', stat:'统计', wage:'工资', me:'我的'};
function apply(tab){
  document.getElementById('title').textContent = LABELS[tab] || tab;
  document.getElementById('tabview').textContent = '当前标签：' + (LABELS[tab] || tab) + '（点击/拖动下方原生玻璃导航试试）';
}
window.__nativeNavSetTab = function(tab){ apply(tab); if (window.NativeNavBridge) NativeNavBridge.onTabChanged(tab); };
document.addEventListener('scroll', function(){ if (window.NativeNavBridge) NativeNavBridge.onContentChanged(); }, {passive:true});
window.addEventListener('load', function(){ if (window.NativeNavBridge) NativeNavBridge.onReady('today', dark); });
if (window.NativeNavBridge) NativeNavBridge.onReady('today', dark);
</script></body></html>
"""
    }
}
