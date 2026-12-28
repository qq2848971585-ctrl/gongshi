package cn.hgz.gongshi.glassnav

import android.app.Activity
import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.widget.FrameLayout
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.kyant.backdrop.Backdrop
import androidx.compose.ui.graphics.GraphicsLayerScope
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.unit.Density
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.roundToInt

/**
 * 原生 Compose 版 Liquid Glass 底部导航栏（基于 io.github.kyant0:backdrop 2.0.2）。
 *
 * 以透明 ComposeView 叠加在已有 WebView 上方，把网页内容快照作为 CanvasBackdrop，
 * 让玻璃胶囊真正折射/模糊网页内容；点击和拖动切换标签，通过 JS 桥与网页同步。
 */
object GlassNav {
    const val BRIDGE_NAME = "NativeNavBridge"
    val TAB_KEYS = listOf("today", "cal", "stat", "wage", "me")
    private val TAB_LABELS = listOf("主页", "日历", "统计", "工资", "我的")

    @JvmStatic
    fun install(activity: Activity, webView: WebView): Boolean {
        return try {
            installInternal(activity, webView)
        } catch (t: Throwable) {
            android.util.Log.w("GlassNav", "install failed, fall back to web nav", t)
            false
        }
    }

    private fun installInternal(activity: Activity, webView: WebView): Boolean {
        if (activity.isFinishing) return false
        val content = activity.findViewById<ViewGroup>(android.R.id.content) ?: return false
        val parent = webView.parent as? ViewGroup ?: return false
        if (activity.window.decorView.findViewWithTag<View>(TAG) != null) return true

        val state = NavState()
        val handler = Handler(Looper.getMainLooper())
        val installed = AtomicBoolean(true)
        val owners = NavOwners(activity)

        val density = activity.resources.displayMetrics.density
        val leftPx = (10f * density).toInt()

        // 捕获网页位于导航栏正后方的区域，作为玻璃折射的背板
        var snapshot: ImageBitmap? = null
        var captureScheduled = false
        var barPos: Offset? = null
        var barSize: IntSize? = null
        var snapBitmap: Bitmap? = null
        var snapCanvas: Canvas? = null
        var webPos = IntArray(2)

        fun captureNow() {
            if (!installed.get() || !state.ready.value || !state.visible.value) return
            if (webView.width <= 0 || webView.height <= 0) return
            val pos = barPos ?: return
            val sz = barSize ?: return
            if (sz.width <= 0 || sz.height <= 0) return
            webView.getLocationInWindow(webPos)
            val bx = (pos.x - webPos[0]).roundToInt()
            val by = (pos.y - webPos[1]).roundToInt()
            try {
                var bmp = snapBitmap
                if (bmp == null || bmp.width != sz.width || bmp.height != sz.height) {
                    bmp = Bitmap.createBitmap(sz.width, sz.height, Bitmap.Config.ARGB_8888)
                    snapBitmap = bmp
                    snapCanvas = Canvas(bmp)
                }
                val canvas = snapCanvas!!
                canvas.save()
                canvas.drawColor(AndroidColor.TRANSPARENT, android.graphics.PorterDuff.Mode.CLEAR)
                canvas.translate(-bx.toFloat(), -by.toFloat())
                webView.draw(canvas)
                canvas.restore()
                val image = bmp.asImageBitmap()
                snapshot = image
                state.snapshot.value = image
            } catch (_: Throwable) {
                // 截图失败时保留上一次快照
            }
        }

        fun scheduleCapture(delayMs: Long = 90L) {
            if (captureScheduled || !installed.get()) return
            captureScheduled = true
            handler.postDelayed({
                captureScheduled = false
                captureNow()
            }, delayMs)
        }

        // 网页每次滚动/渲染后刷新背板（节流）
        var lastScrollCapture = 0L
        val scrollListener = View.OnScrollChangeListener { _, _, _, _, _ ->
            val now = android.os.SystemClock.uptimeMillis()
            if (now - lastScrollCapture > 110L) {
                lastScrollCapture = now
                scheduleCapture(32L)
            }
        }
        if (android.os.Build.VERSION.SDK_INT >= 23) {
            webView.setOnScrollChangeListener(scrollListener)
        }

        val bridge = object {
            @JavascriptInterface
            fun onReady(tab: String, dark: Boolean) {
                handler.post {
                    state.setTab(tab)
                    state.darkOverride.value = dark
                    state.ready.value = true
                    scheduleCapture(60L)
                }
            }

            @JavascriptInterface
            fun onTabChanged(tab: String) {
                handler.post {
                    state.setTab(tab)
                    scheduleCapture(60L)
                }
            }

            @JavascriptInterface
            fun onThemeChanged(dark: Boolean) {
                handler.post {
                    state.darkOverride.value = dark
                    scheduleCapture(60L)
                }
            }

            @JavascriptInterface
            fun onContentChanged() {
                handler.post { scheduleCapture(90L) }
            }

            @JavascriptInterface
            fun setVisible(visible: Boolean) {
                handler.post {
                    state.visible.value = visible
                    if (visible) scheduleCapture(60L)
                }
            }
        }
        webView.addJavascriptInterface(bridge, BRIDGE_NAME)

        val composeView = ComposeView(activity).apply {
            tag = TAG
            setBackgroundColor(AndroidColor.TRANSPARENT)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnDetachedFromWindow)
            setViewTreeLifecycleOwner(owners)
            setViewTreeViewModelStoreOwner(owners)
            setViewTreeSavedStateRegistryOwner(owners)
            isClickable = false
            isFocusable = false
        }

        composeView.setContent {
            val dark = state.darkOverride.value ?: isSystemInDarkTheme()
            val light = !dark
            if (!state.ready.value || !state.visible.value) return@setContent
            val backdrop = remember { WebViewBackdrop(state) }
            val contentColor = if (light) Color(0xFF0A0A0A) else Color(0xFFF6F6F6)
            val painters = TabIcons.all.map { rememberVectorPainter(it) }

            fun notifyWebTab(idx: Int) {
                val key = TAB_KEYS.getOrNull(idx) ?: return
                webView.evaluateJavascript(
                    "window.__nativeNavSetTab && window.__nativeNavSetTab('$key')",
                    null
                )
                scheduleCapture(160L)
                handler.postDelayed({ scheduleCapture(0L) }, 360L)
            }

            Box(
                Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 10.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Box(
                    Modifier
                        .widthIn(max = 520.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp)
                        .onGloballyPositioned { coords ->
                            val newPos = coords.positionInWindow()
                            val newSize = coords.size
                            if (barPos != newPos || barSize != newSize) {
                                barPos = newPos
                                barSize = newSize
                                scheduleCapture(50L)
                            }
                        }
                ) {
                    LiquidBottomTabs(
                        selectedTabIndex = { state.index.value },
                        onTabSelected = { idx ->
                            if (state.index.value != idx) {
                                state.index.value = idx
                                notifyWebTab(idx)
                            }
                        },
                        backdrop = backdrop,
                        tabsCount = TAB_KEYS.size,
                        modifier = Modifier.fillMaxWidth(),
                        isLightTheme = light
                    ) {
                        for (i in TAB_KEYS.indices) {
                            LiquidBottomTab(onClick = {
                                if (state.index.value != i) {
                                    state.index.value = i
                                    notifyWebTab(i)
                                }
                            }) {
                                TabIcon(painters[i], contentColor)
                                BasicText(
                                    text = TAB_LABELS[i],
                                    style = TextStyle(
                                        color = contentColor,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight(560),
                                        lineHeight = 13.sp
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 组装视图：原 content 里的 WebView 移入容器，ComposeView 贴底叠加
        parent.removeView(webView)
        val root = FrameLayout(activity)
        // WindowRecomposer 从 rootView / decorView 上查找 ViewTree owner，必须同样挂上
        root.setViewTreeLifecycleOwner(owners)
        root.setViewTreeViewModelStoreOwner(owners)
        root.setViewTreeSavedStateRegistryOwner(owners)
        activity.window.decorView.setViewTreeLifecycleOwner(owners)
        activity.window.decorView.setViewTreeViewModelStoreOwner(owners)
        activity.window.decorView.setViewTreeSavedStateRegistryOwner(owners)
        root.addView(webView, FrameLayout.LayoutParams(MATCH, MATCH))
        val overlayLp = FrameLayout.LayoutParams(MATCH, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.BOTTOM)
        root.addView(composeView, overlayLp)
        content.removeAllViews()
        content.addView(root, ViewGroup.LayoutParams(MATCH, MATCH))
        webView.requestApplyInsets()

        // 清理
        val cleanup = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {}
            override fun onActivityResumed(activity: Activity) {}
            override fun onActivityPaused(activity: Activity) {}
            override fun onActivityStopped(activity: Activity) {}
            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(a: Activity) {
                if (a === activity) {
                    installed.set(false)
                    handler.removeCallbacksAndMessages(null)
                    a.application.unregisterActivityLifecycleCallbacks(this)
                    try {
                        if (android.os.Build.VERSION.SDK_INT >= 23) webView.setOnScrollChangeListener(null)
                        webView.removeJavascriptInterface(BRIDGE_NAME)
                    } catch (_: Throwable) {
                    }
                    snapBitmap?.recycle()
                    snapBitmap = null
                    owners.dispose()
                }
            }
        }
        activity.application.registerActivityLifecycleCallbacks(cleanup)
        return true
    }

    private const val MATCH = ViewGroup.LayoutParams.MATCH_PARENT
    private const val TAG = "gongshi_glass_nav"

    @Composable
    private fun TabIcon(painter: Painter, tint: Color) {
        androidx.compose.foundation.Image(
            painter = painter,
            contentDescription = null,
            modifier = Modifier.size(28.dp),
            colorFilter = ColorFilter.tint(tint)
        )
    }

    private class WebViewBackdrop(private val state: NavState) : Backdrop {
        override val isCoordinatesDependent: Boolean = false

        override fun DrawScope.drawBackdrop(
            density: Density,
            coordinates: LayoutCoordinates?,
            layerBlock: (GraphicsLayerScope.() -> Unit)?
        ) {
            val img = state.snapshot.value
            val dark = state.darkOverride.value ?: false
            if (img != null) {
                drawImage(
                    image = img,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(img.width, img.height),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(size.width.roundToInt().coerceAtLeast(1), size.height.roundToInt().coerceAtLeast(1)),
                    filterQuality = FilterQuality.Low
                )
            } else {
                drawRect(if (dark) Color(0xFF16120F) else Color(0xFFFBF7F2))
            }
        }
    }

    private class NavState {
        val index = mutableStateOf(0)
        val ready = mutableStateOf(false)
        val visible = mutableStateOf(true)
        val darkOverride = mutableStateOf<Boolean?>(null)
        val snapshot = mutableStateOf<ImageBitmap?>(null)

        fun setTab(tab: String) {
            val i = TAB_KEYS.indexOf(tab)
            if (i >= 0) index.value = i
        }
    }

    /** 给普通 android.app.Activity 里的 ComposeView 提供 ViewTree 所需的 owner。 */
    private class NavOwners(private val activity: Activity) :
        LifecycleOwner, ViewModelStoreOwner, SavedStateRegistryOwner {

        private val registry = LifecycleRegistry(this)
        private val store = ViewModelStore()
        private val savedStateController = SavedStateRegistryController.create(this)
        private var disposed = false

        override val lifecycle: Lifecycle get() = registry
        override val viewModelStore: ViewModelStore get() = store
        override val savedStateRegistry: SavedStateRegistry get() = savedStateController.savedStateRegistry

        private val callbacks = object : Application.ActivityLifecycleCallbacks {
            override fun onActivityCreated(a: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(a: Activity) {}
            override fun onActivityResumed(a: Activity) {
                if (a === activity && !disposed) registry.currentState = Lifecycle.State.RESUMED
            }
            override fun onActivityPaused(a: Activity) {
                if (a === activity && !disposed) registry.currentState = Lifecycle.State.STARTED
            }
            override fun onActivityStopped(a: Activity) {
                if (a === activity && !disposed) registry.currentState = Lifecycle.State.CREATED
            }
            override fun onActivitySaveInstanceState(a: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(a: Activity) {
                if (a === activity) dispose()
            }
        }

        init {
            savedStateController.performAttach()
            savedStateController.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
            activity.application.registerActivityLifecycleCallbacks(callbacks)
        }

        fun dispose() {
            if (disposed) return
            disposed = true
            activity.application.unregisterActivityLifecycleCallbacks(callbacks)
            registry.currentState = Lifecycle.State.DESTROYED
            store.clear()
        }
    }
}
