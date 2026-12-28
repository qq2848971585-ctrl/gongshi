package cn.hgz.gongshi.ui

import android.app.Activity
import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.view.WindowCompat
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.ToastMsg
import cn.hgz.gongshi.glassnav.GongshiTabIcons
import cn.hgz.gongshi.glassnav.LiquidBottomTab
import cn.hgz.gongshi.glassnav.LiquidBottomTabs
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.hypot

private const val SPLASH_BG = 0xFF141010
private const val SPLASH_GLOW = 0xFFF97316

@Composable
fun AppRoot(vm: AppViewModel) {
    val systemDark = isSystemInDarkTheme()
    val dark = when (vm.themePref) {
        "dark" -> true
        "light" -> false
        else -> systemDark
    }
    val view = LocalView.current
    SideEffect {
        val act = view.context as? Activity
        val window = act?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    val splashStart = remember { SystemClock.uptimeMillis() }
    var splashVisible by remember { mutableStateOf(true) }
    var splashOpening by remember { mutableStateOf(false) }

    val mainReady = vm.loaded && vm.privacyAccepted && !vm.migrationRequired
    BackHandler(enabled = mainReady && vm.sheet != null) { vm.closeSheet() }

    GsThemeProvider(dark = dark, accent = vm.accent) {
        val c = gsColors
        Box(Modifier.fillMaxSize().background(c.bg)) {
            if (!vm.privacyAccepted) {
                PrivacyGate(vm)
            } else if (vm.loaded) {
                if (vm.migrationRequired) {
                    MigrationWizard(vm)
                } else {
                    MainScaffold(vm, dark)
                    SheetHost(vm)
                    RippleOverlay(vm)
                    ConfirmHost(vm)
                }
            }
            ToastHost(vm)
            if (splashVisible && mainReady) {
                SplashOverlay(
                    opening = splashOpening,
                    onFinished = { splashVisible = false },
                )
            }
        }

        LaunchedEffect(mainReady) {
            if (!mainReady) return@LaunchedEffect
            val elapsed = SystemClock.uptimeMillis() - splashStart
            val remain = (560L - elapsed).coerceAtLeast(0L)
            if (remain > 0) delay(remain)
            splashOpening = true
            delay(620)
            splashVisible = false
        }
        LaunchedEffect(mainReady, splashVisible, vm.pendingRoute) {
            if (mainReady && !splashVisible && vm.pendingRoute != null) {
                vm.consumePendingRoute()
            }
        }
    }
}

@Composable
private fun MainScaffold(vm: AppViewModel, dark: Boolean) {
    val c = gsColors
    val backdrop = rememberLayerBackdrop()
    val pagerState = rememberPagerState(initialPage = vm.page, pageCount = { 5 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }.collectLatest { p ->
            if (vm.page != p) vm.page = p
        }
    }
    LaunchedEffect(vm.page) {
        if (pagerState.currentPage != vm.page) {
            pagerState.scrollToPage(vm.page)
        }
    }

    val pushed = vm.sheet != null
    val contentScale by animateFloatAsState(
        targetValue = if (pushed) 0.92f else 1f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "pushScale",
    )
    val contentRadius by animateDpAsState(
        targetValue = if (pushed) 20.dp else 0.dp,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "pushRadius",
    )

    Box(Modifier.fillMaxSize().background(c.bg)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .layerBackdrop(backdrop)
                .graphicsLayer {
                    scaleX = contentScale
                    scaleY = contentScale
                    shape = RoundedCornerShape(contentRadius)
                    clip = true
                }
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !pushed,
                beyondViewportPageCount = 1,
            ) { page ->
                when (page) {
                    0 -> HomeScreen(vm)
                    1 -> CalendarScreen(vm)
                    2 -> StatsScreen(vm)
                    3 -> WageScreen(vm)
                    else -> MeScreen(vm)
                }
            }
        }

        // 玻璃胶囊导航
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 10.dp)
                .align(Alignment.BottomCenter),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp)
            ) {
                val contentColor = if (!dark) Color(0xFF0A0A0A) else Color(0xFFF6F6F6)
                val labels = listOf("主页", "日历", "统计", "工资", "我的")
                val icons = GongshiTabIcons
                LiquidBottomTabs(
                    selectedTabIndex = { vm.page },
                    onTabSelected = { idx ->
                        if (vm.page != idx) {
                            vm.page = idx
                        }
                    },
                    backdrop = backdrop,
                    tabsCount = 5,
                    modifier = Modifier.fillMaxWidth(),
                    isLightTheme = !dark,
                ) {
                    for (i in 0..4) {
                        LiquidBottomTab(onClick = {
                            if (vm.page != i) {
                                vm.page = i
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(i)
                                }
                            }
                        }) {
                            Image(
                                painter = rememberVectorPainter(icons[i]),
                                contentDescription = labels[i],
                                colorFilter = ColorFilter.tint(contentColor),
                                modifier = Modifier.size(24.dp),
                            )
                            BasicText(
                                text = labels[i],
                                style = TextStyle(
                                    color = contentColor,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight(560),
                                    lineHeight = 13.sp,
                                    textAlign = TextAlign.Center,
                                ),
                            )
                        }
                    }
                }
            }
        }

        // 全局主题切换悬浮按钮（右下，玻璃导航上方；抽屉打开时隐藏）
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .padding(end = 16.dp, bottom = 98.dp),
            contentAlignment = Alignment.BottomEnd,
        ) {
            AnimatedVisibility(
                visible = !pushed,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140)),
            ) {
                FloatingThemeButton(vm = vm, dark = dark)
            }
        }
    }
}

@Composable
private fun FloatingThemeButton(vm: AppViewModel, dark: Boolean) {
    val c = gsColors
    val view = LocalView.current
    var center by remember { mutableStateOf(Offset.Zero) }
    var placed by remember { mutableStateOf(false) }
    val spin by animateFloatAsState(
        targetValue = if (dark) 180f else 0f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "themeBtnSpin",
    )
    val sunAlpha by animateFloatAsState(if (dark) 0f else 1f, tween(320), label = "sunAlpha")
    val moonAlpha by animateFloatAsState(if (dark) 1f else 0f, tween(320), label = "moonAlpha")
    val sunRot by animateFloatAsState(if (dark) 140f else 0f, tween(550, easing = FastOutSlowInEasing), label = "sunRot")
    val moonRot by animateFloatAsState(if (dark) 0f else -140f, tween(550, easing = FastOutSlowInEasing), label = "moonRot")
    val sunScale by animateFloatAsState(if (dark) 0.55f else 1f, tween(550, easing = FastOutSlowInEasing), label = "sunScale")
    val moonScale by animateFloatAsState(if (dark) 1f else 0.55f, tween(550, easing = FastOutSlowInEasing), label = "moonScale")

    val sunPath = remember {
        PathParser().parsePathString(
            "M12 2.4v2.4M12 19.2v2.4M2.4 12h2.4M19.2 12h2.4M5.1 5.1l1.7 1.7M17.2 17.2l1.7 1.7M18.9 5.1l-1.7 1.7M6.8 17.2l-1.7 1.7"
        ).toPath()
    }
    val moonPath = remember {
        PathParser().parsePathString(
            "M20.4 14.3A8.7 8.7 0 1 1 9.7 3.6a6.9 6.9 0 0 0 10.7 10.7z"
        ).toPath()
    }

    Box(
        modifier = Modifier
            .onGloballyPositioned {
                center = it.positionInWindow() + Offset(it.size.width / 2f, it.size.height / 2f)
                placed = true
            }
            .size(46.dp)
            .graphicsLayer { rotationZ = spin }
            .shadow(6.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(50))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
            ) {
                val nextDark = !dark
                val p = if (placed) center else Offset(view.width / 2f, view.height / 2f)
                vm.setThemePref(
                    if (nextDark) "dark" else "light",
                    (p.x / view.width.coerceAtLeast(1)).coerceIn(0f, 1f),
                    (p.y / view.height.coerceAtLeast(1)).coerceIn(0f, 1f),
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(
            Modifier
                .size(22.dp)
                .graphicsLayer {
                    alpha = sunAlpha
                    rotationZ = sunRot
                    scaleX = sunScale
                    scaleY = sunScale
                }
        ) {
            val s = size.width / 24f
            withTransform({ scale(s, s, pivot = Offset.Zero) }) {
                drawCircle(
                    color = c.accentInk,
                    radius = 4.2f,
                    center = Offset(12f, 12f),
                    style = Stroke(width = 1.9f),
                )
                drawPath(
                    path = sunPath,
                    color = c.accentInk,
                    style = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
        Canvas(
            Modifier
                .size(22.dp)
                .graphicsLayer {
                    alpha = moonAlpha
                    rotationZ = moonRot
                    scaleX = moonScale
                    scaleY = moonScale
                }
        ) {
            val s = size.width / 24f
            withTransform({ scale(s, s, pivot = Offset.Zero) }) {
                drawPath(
                    path = moonPath,
                    color = c.accentInk,
                    style = Stroke(width = 1.9f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }
        }
    }
}

@Composable
private fun RippleOverlay(vm: AppViewModel) {
    val r = vm.ripple ?: return
    val anim = remember { Animatable(0f) }
    LaunchedEffect(r.id) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(320, easing = FastOutSlowInEasing))
    }
    Canvas(Modifier.fillMaxSize()) {
        val ox = r.x.coerceIn(0f, 1f) * size.width
        val oy = r.y.coerceIn(0f, 1f) * size.height
        val maxR = hypot(
            maxOf(ox, size.width - ox).toDouble(),
            maxOf(oy, size.height - oy).toDouble(),
        ).toFloat() + 8f
        drawCircle(
            color = r.color,
            radius = maxR * anim.value,
            center = Offset(ox, oy),
        )
    }
}

@Composable
private fun ToastHost(vm: AppViewModel) {
    val msg = vm.toast
    val c = gsColors
    var held by remember { mutableStateOf<ToastMsg?>(null) }
    if (msg != null) held = msg
    AnimatedVisibility(
        visible = msg != null,
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(bottom = 96.dp),
        enter = fadeIn(tween(180)) + scaleIn(tween(200), initialScale = 0.94f),
        exit = fadeOut(tween(220)) + scaleOut(tween(220), targetScale = 0.96f),
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
            val text = (msg ?: held)?.text ?: ""
            BasicText(
                text = text,
                modifier = Modifier
                    .padding(horizontal = 30.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (c.isDark) Color(0xE62A211B) else Color(0xE61C1917))
                    .border(1.dp, Color(0x24FFFFFF), RoundedCornerShape(999.dp))
                    .padding(horizontal = 18.dp, vertical = 11.dp),
                style = TextStyle(
                    color = Color(0xFFF7F1EA),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 2,
            )
        }
    }
}

@Composable
private fun ConfirmHost(vm: AppViewModel) {
    val req = vm.confirm ?: return
    val c = gsColors
    Dialog(onDismissRequest = { vm.confirm = null }) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(c.surface)
                .border(1.dp, c.cardBorder, RoundedCornerShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 18.dp),
        ) {
            GsText(req.title, size = 17.sp, color = c.fg, weight = FontWeight(660), letterSpacing = (-0.2).sp)
            GsText(
                req.message,
                modifier = Modifier.padding(top = 8.dp, bottom = 18.dp),
                size = 13.5.sp,
                color = c.fgDim,
                lineHeight = 20.sp,
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GsButton(
                    "取消",
                    onClick = { vm.confirm = null },
                    modifier = Modifier.weight(1f),
                    style = BtnStyle.Line,
                    small = true,
                )
                GsButton(
                    req.confirmText,
                    onClick = {
                        vm.confirm = null
                        req.onConfirm()
                    },
                    modifier = Modifier.weight(1f),
                    style = if (req.danger) BtnStyle.Danger else BtnStyle.Primary,
                    small = true,
                )
            }
        }
    }
}

@Composable
private fun SplashOverlay(opening: Boolean, onFinished: () -> Unit) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(opening) {
        if (opening) {
            reveal.animateTo(1f, tween(560, easing = FastOutSlowInEasing))
        }
    }
    // Logo breathing
    val breath = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        breath.animateTo(1f, keyframes {
            durationMillis = 620
            0f at 0
            1f at 180
            1.065f at 380
            1f at 620
        })
    }
    val coreScale by animateFloatAsState(
        targetValue = if (opening) 2.35f else 1f,
        animationSpec = tween(600, easing = FastOutSlowInEasing),
        label = "spCoreScale",
    )
    val coreAlpha by animateFloatAsState(
        targetValue = if (opening) 0f else 1f,
        animationSpec = tween(if (opening) 480 else 320),
        label = "spCoreAlpha",
    )
    val glowAlpha by animateFloatAsState(
        targetValue = if (opening) 0f else 1f,
        animationSpec = tween(if (opening) 420 else 720),
        label = "spGlow",
    )

    Box(Modifier.fillMaxSize()) {
        // 幕布：中心透明洞随 opening 扩大
        Canvas(Modifier.fillMaxSize()) {
            val maxR = hypot(size.width.toDouble(), size.height.toDouble()).toFloat() + 10f
            val r = maxR * reveal.value
            val cx = size.width * 0.5f
            val cy = size.height * 0.38f
            if (r <= 1f) {
                drawRect(color = Color(SPLASH_BG))
            } else {
                val rel = (r / maxR).coerceIn(0f, 0.999f)
                val brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to Color.Transparent,
                        (rel * 0.985f) to Color.Transparent,
                        rel to Color(0xFF1B1512),
                        1f to Color(0xFF0C0908),
                    ),
                    center = Offset(cx, cy),
                    radius = maxR,
                )
                drawRect(brush = brush)
            }
        }

        // 中心内容
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = coreScale
                    scaleY = coreScale
                    alpha = coreAlpha
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        translationY = -size.height * 0.07f
                    },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // 光晕
                    Canvas(Modifier.size(300.dp).graphicsLayer { alpha = glowAlpha * (if (breath.value > 0f) 1f else 0f) }) {
                        val radius = size.minDimension * 0.52f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x4DF97316),
                                    Color(0x1AF97316),
                                    Color(0x00F97316),
                                ),
                                center = center,
                                radius = radius,
                            ),
                            radius = radius,
                            center = center,
                        )
                    }
                    // Logo：圆环 + 时钟指针
                    val logoSize = 96.dp
                    Canvas(
                        Modifier
                            .size(logoSize)
                            .graphicsLayer {
                                val b = breath.value
                                val s = if (b == 0f) 0.92f else b
                                scaleX = s
                                scaleY = s
                                alpha = (breath.value * 4f).coerceIn(0f, 1f)
                            }
                    ) {
                        val w = size.width
                        val cx = w / 2f
                        val cy = w / 2f
                        val r = w * (58f / 192f)
                        val stroke = w * (15f / 192f)
                        drawCircle(
                            color = Color(0x1AFFFFFF),
                            radius = r,
                            center = Offset(cx, cy),
                            style = Stroke(width = stroke),
                        )
                        val grad = Brush.linearGradient(
                            colors = listOf(Color(0xFFFDA96B), Color(0xFFF97316), Color(0xFFEA580C)),
                            start = Offset(0f, 0f),
                            end = Offset(w, w),
                        )
                        // 228 度彩色弧（dasharray 228 136，周长约 364.4）
                        drawArc(
                            brush = grad,
                            startAngle = -90f,
                            sweepAngle = 228f / 364.4f * 360f,
                            useCenter = false,
                            topLeft = Offset(cx - r, cy - r),
                            size = Size(r * 2f, r * 2f),
                            style = Stroke(width = stroke, cap = StrokeCap.Round),
                        )
                        val handColor = Color(0xFFFFE8D6)
                        val hw = w * (9f / 192f)
                        // 分针：向上 32/192，然后向右下 24/192、下 14/192
                        val sx = w * (96f / 192f)
                        val sy = w * (96f / 192f)
                        drawLine(
                            color = handColor,
                            start = Offset(sx, sy - w * (32f / 192f)),
                            end = Offset(sx, sy),
                            strokeWidth = hw,
                            cap = StrokeCap.Round,
                        )
                        drawLine(
                            color = handColor,
                            start = Offset(sx, sy),
                            end = Offset(sx + w * (24f / 192f), sy + w * (14f / 192f)),
                            strokeWidth = hw,
                            cap = StrokeCap.Round,
                        )
                        drawCircle(color = handColor, radius = w * (6.5f / 192f), center = Offset(sx, sy))
                    }
                }
                BasicText(
                    text = "工 时",
                    modifier = Modifier.padding(top = 14.dp),
                    style = TextStyle(
                        color = Color(0xFFF7F1EA),
                        fontSize = 17.sp,
                        fontWeight = FontWeight(650),
                        letterSpacing = 17.sp * 0.34f,
                    ),
                )
                BasicText(
                    text = "把每天干了几小时记下来",
                    modifier = Modifier.padding(top = 10.dp),
                    style = TextStyle(
                        color = Color(0x66F7F1EA),
                        fontSize = 11.5.sp,
                        letterSpacing = 11.5.sp * 0.10f,
                    ),
                )
            }
        }
    }
}
