package cn.hgz.gongshi.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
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
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.platform.LocalDensity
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
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.pow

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

    var splashVisible by remember { mutableStateOf(true) }
    var splashOpening by remember { mutableStateOf(false) }

    val mainReady = vm.loaded && vm.privacyAccepted && !vm.migrationRequired
    BackHandler(enabled = mainReady && vm.sheet != null) { vm.closeSheet() }

    val riseTrigger = when {
        !mainReady -> 2
        splashVisible && !splashOpening -> -1
        splashVisible && splashOpening -> 1
        else -> 2
    }
    val animMode = if (vm.animMode == "simple") AnimMode.Simple else AnimMode.Full

    GsThemeProvider(dark = dark, accent = vm.accent) {
      CompositionLocalProvider(LocalAnimMode provides animMode) {
        val c = gsColors
        Box(Modifier.fillMaxSize().background(c.bg)) {
            if (!vm.privacyAccepted) {
                PrivacyGate(vm)
            } else if (vm.loaded) {
                if (vm.migrationRequired) {
                    MigrationWizard(vm)
                } else {
                    CompositionLocalProvider(LocalRiseTrigger provides riseTrigger) {
                        MainScaffold(vm, dark)
                    }
                    SheetHost(vm)
                    RippleOverlay(vm)
                    ConfirmHost(vm)
                    GoalConfettiHost(vm)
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
            if (animMode == AnimMode.Simple) {
                delay(100L)
                splashOpening = true
                delay(180L)
                splashVisible = false
            } else {
                // Let the 600ms logo breath play completely before opening the curtain.
                delay(600L)
                splashOpening = true
                delay(780L)
                splashVisible = false
            }
        }
        LaunchedEffect(mainReady, splashVisible, vm.pendingRoute) {
            if (mainReady && !splashVisible && vm.pendingRoute != null) {
                vm.consumePendingRoute()
            }
        }
      }
    }
}

@Composable
private fun MainScaffold(vm: AppViewModel, dark: Boolean) {
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val backdrop = rememberLayerBackdrop()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { 5 })
    val scope = rememberCoroutineScope()

    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.settledPage }.collectLatest { p ->
            if (vm.page != p) vm.page = p
        }
    }
    val pageEase = remember { CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f) }
    val farAnim = remember { Animatable(1f) }
    var farDir by remember { mutableIntStateOf(0) }
    // Observe tab changes in a coroutine instead of reading vm.page in composition, so mid-swipe page
    // updates don't recompose the whole scaffold and compete with pager frames.
    LaunchedEffect(pagerState) {
        snapshotFlow { vm.page }.collectLatest { target ->
            val cur = pagerState.currentPage
            if (target != cur) {
                val dist = abs(target - cur)
                if (dist <= 1) {
                    pagerState.animateScrollToPage(
                        target,
                        animationSpec = tween(320, easing = pageEase),
                    )
                } else {
                    val dir = if (target > cur) 1 else -1
                    farDir = dir
                    pagerState.scrollToPage(target)
                    farAnim.snapTo(0f)
                    farAnim.animateTo(1f, tween(300, easing = pageEase))
                    farDir = 0
                }
            }
        }
    }
    val pagerFling = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(1),
        snapAnimationSpec = tween(300, easing = pageEase),
        snapPositionalThreshold = 0.28f,
    )

    val pushed = vm.sheet != null
    val pushAnimate = pushed && !simpleAnim
    val contentScaleState = animateFloatAsState(
        targetValue = if (pushAnimate) 0.92f else 1f,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "pushScale",
    )
    val contentRadiusState = animateDpAsState(
        targetValue = if (pushAnimate) 20.dp else 0.dp,
        animationSpec = tween(260, easing = FastOutSlowInEasing),
        label = "pushRadius",
    )
    val needsPushLayer by remember(pushed, simpleAnim) {
        derivedStateOf {
            (!simpleAnim && pushed) || contentScaleState.value != 1f || contentRadiusState.value != 0.dp
        }
    }

    Box(Modifier.fillMaxSize().background(c.bg)) {
        val contentBase = if (simpleAnim) {
            Modifier.fillMaxSize()
        } else {
            Modifier.fillMaxSize().layerBackdrop(backdrop)
        }
        val contentModifier = if (needsPushLayer) {
            contentBase.graphicsLayer {
                scaleX = contentScaleState.value
                scaleY = contentScaleState.value
                shape = RoundedCornerShape(contentRadiusState.value)
                clip = true
            }
        } else {
            contentBase
        }
        Box(modifier = contentModifier) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                userScrollEnabled = !pushed,
                beyondViewportPageCount = 2,
                flingBehavior = pagerFling,
            ) { page ->
                val pageActive by remember(page, pagerState) {
                    derivedStateOf { pagerState.settledPage == page }
                }
                CompositionLocalProvider(LocalPageActive provides pageActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            val off = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction)
                                .let { if (it.isNaN()) 0f else it }
                            val a = abs(off).coerceIn(0f, 1f)
                            val s = 1f - 0.03f * a
                            val jumpAlpha = if (farDir != 0) 0.45f + 0.55f * farAnim.value else 1f
                            alpha = (1f - 0.12f * a) * jumpAlpha
                            scaleX = s
                            scaleY = s
                            translationX = if (farDir != 0 && page == pagerState.currentPage) {
                                farDir * size.width * 0.18f * (1f - farAnim.value)
                            } else 0f
                        }
                ) {
                    when (page) {
                        0 -> HomeScreen(vm)
                        1 -> CalendarScreen(vm)
                        2 -> StatsScreen(vm)
                        3 -> WageScreen(vm)
                        else -> MeScreen(vm)
                    }
                }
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
                    pagePositionProvider = {
                        pagerState.currentPage + pagerState.currentPageOffsetFraction
                    },
                    freezeGlassProvider = { simpleAnim || pagerState.isScrollInProgress },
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
            FloatingThemeButton(vm = vm, dark = dark, visible = !pushed)
        }
    }
}

@Composable
private fun FloatingThemeButton(vm: AppViewModel, dark: Boolean, visible: Boolean) {
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val view = LocalView.current
    var center by remember { mutableStateOf(Offset.Zero) }
    var placed by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        if (pressed && !simpleAnim) 0.90f else 1f,
        tween(if (simpleAnim) 0 else 120), label = "themeBtnPress"
    )
    val visAlpha by animateFloatAsState(
        if (visible) 1f else 0f,
        tween(if (simpleAnim) 0 else if (visible) 180 else 140), label = "themeBtnAlpha"
    )
    val visScale by animateFloatAsState(
        if (simpleAnim || visible) 1f else 0.86f,
        tween(if (simpleAnim) 0 else if (visible) 200 else 140, easing = FastOutSlowInEasing), label = "themeBtnVisScale"
    )
    val spin by animateFloatAsState(
        targetValue = if (dark) 180f else 0f,
        animationSpec = tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing),
        label = "themeBtnSpin",
    )
    val sunAlpha by animateFloatAsState(if (dark) 0f else 1f, tween(if (simpleAnim) 0 else 320), label = "sunAlpha")
    val moonAlpha by animateFloatAsState(if (dark) 1f else 0f, tween(if (simpleAnim) 0 else 320), label = "moonAlpha")
    val sunRot by animateFloatAsState(if (dark) 140f else 0f, tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing), label = "sunRot")
    val moonRot by animateFloatAsState(if (dark) 0f else -140f, tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing), label = "moonRot")
    val sunScale by animateFloatAsState(if (dark) 0.55f else 1f, tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing), label = "sunScale")
    val moonScale by animateFloatAsState(if (dark) 1f else 0.55f, tween(if (simpleAnim) 0 else 550, easing = FastOutSlowInEasing), label = "moonScale")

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
            .graphicsLayer {
                rotationZ = spin
                val sc = pressScale * visScale
                scaleX = sc
                scaleY = sc
                alpha = visAlpha
            }
            .shadow(6.dp, RoundedCornerShape(50), clip = false)
            .clip(RoundedCornerShape(50))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(50))
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = visible,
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
    if (LocalAnimMode.current == AnimMode.Simple) return
    val r = vm.ripple ?: return
    val anim = remember { Animatable(0f) }
    LaunchedEffect(r.id) {
        anim.snapTo(0f)
        anim.animateTo(1f, tween(700, easing = LinearEasing))
    }
    Canvas(Modifier.fillMaxSize()) {
        val ox = r.x.coerceIn(0f, 1f) * size.width
        val oy = r.y.coerceIn(0f, 1f) * size.height
        val maxR = hypot(
            maxOf(ox, size.width - ox).toDouble(),
            maxOf(oy, size.height - oy).toDouble(),
        ).toFloat() + 8f
        val p = anim.value
        // 0..57% grow quickly, hold while theme swaps at 400ms, then fade out like 5.25 rippleReveal.
        val grow = (p / 0.57f).coerceIn(0f, 1f)
        val eased = 1f - (1f - grow) * (1f - grow) * (1f - grow)
        val fade = if (p > 0.84f) (1f - (p - 0.84f) / 0.16f).coerceIn(0f, 1f) else 1f
        val radius = maxR * 1.12f * eased
        if (radius > 0.5f) {
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0f to r.color.copy(alpha = fade),
                        0.90f to r.color.copy(alpha = fade),
                        1f to r.color.copy(alpha = 0f),
                    ),
                    center = Offset(ox, oy),
                    radius = radius,
                ),
                radius = radius,
                center = Offset(ox, oy),
            )
        }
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
    if (LocalAnimMode.current == AnimMode.Simple) {
        SimpleSplashOverlay(opening)
        return
    }
    val density = LocalDensity.current
    // Curtain: 700ms p^1.9 expansion from the logo center (matches 5.25 runSplash).
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(opening) {
        if (opening) {
            reveal.snapTo(0f)
            reveal.animateTo(1f, tween(700, easing = LinearEasing))
        }
    }
    // Logo breathing: 600ms scale/opacity keyframes (spBreath).
    val breath = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        breath.animateTo(1f, keyframes {
            durationMillis = 600
            0f at 0
            1f at 160
            1.065f at 372
            1f at 600
        })
    }
    // Glow: opacity/scale in 900ms after 100ms (spGlow).
    val glowIn = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(100)
        glowIn.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
    }
    // Name/tip staggered float-up (spUp .52s at .16s / .30s).
    val nameAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(160)
        nameAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }
    val tipAnim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(300)
        tipAnim.animateTo(1f, tween(520, easing = FastOutSlowInEasing))
    }

    val coreScale by animateFloatAsState(
        targetValue = if (opening) 2.25f else 1f,
        animationSpec = tween(620, easing = CubicBezierEasing(0.36f, 0f, 0.24f, 1f)),
        label = "spCoreScale",
    )
    val coreAlpha by animateFloatAsState(
        targetValue = if (opening) 0f else 1f,
        animationSpec = tween(if (opening) 500 else 320, easing = LinearEasing),
        label = "spCoreAlpha",
    )
    val glowFade by animateFloatAsState(
        targetValue = if (opening) 0f else 1f,
        animationSpec = tween(if (opening) 450 else 300, easing = LinearEasing),
        label = "spGlowFade",
    )

    Box(Modifier.fillMaxSize()) {
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.47f
            val maxR = hypot(
                maxOf(cx, size.width - cx).toDouble(),
                maxOf(cy, size.height - cy).toDouble(),
            ).toFloat() + 6.dp.toPx()
            val p = reveal.value
            val rad = maxR * p.pow(1.9f)
            if (rad <= 0.5f) {
                drawRect(Color(SPLASH_BG))
            } else {
                val rel = (rad / maxR).coerceIn(0f, 0.9995f)
                drawRect(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0f to Color.Transparent,
                            (rel * 0.985f).coerceAtLeast(0f) to Color.Transparent,
                            rel to Color(0xFF1B1512),
                            1f to Color(0xFF0C0908),
                        ),
                        center = Offset(cx, cy),
                        radius = maxR,
                    )
                )
            }
        }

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
                    .graphicsLayer { translationY = -size.height * 0.03f },
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    // Warm halo (340px glow, blur-like layered radial gradient)
                    Canvas(
                        Modifier
                            .size(340.dp)
                            .graphicsLayer {
                                val gi = glowIn.value
                                val sc = 0.86f + 0.14f * gi
                                scaleX = sc
                                scaleY = sc
                                alpha = gi * glowFade
                            }
                    ) {
                        val radius = size.minDimension * 0.5f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x4DF97316),
                                    Color(0x1AF97316),
                                    Color(0x00F97316),
                                ),
                                center = center,
                                radius = radius * 0.70f,
                            ),
                            radius = radius,
                            center = center,
                        )
                    }
                    // Soft drop shadow under the logo
                    Canvas(
                        Modifier
                            .size(96.dp)
                            .graphicsLayer {
                                val b = breath.value
                                alpha = (b / 0.9f).coerceIn(0f, 1f)
                            }
                    ) {
                        val c0 = Offset(size.width / 2f, size.height * 0.56f)
                        val rr = size.width * 0.72f
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0x55F97316),
                                    Color(0x22F97316),
                                    Color(0x00F97316),
                                ),
                                center = c0,
                                radius = rr,
                            ),
                            radius = rr,
                            center = c0,
                        )
                    }
                    // Logo: ring + clock hands (same 192 viewBox as 5.25)
                    val logoSize = 96.dp
                    Canvas(
                        Modifier
                            .size(logoSize)
                            .graphicsLayer {
                                val b = breath.value
                                scaleX = if (b == 0f) 0.92f else b
                                scaleY = if (b == 0f) 0.92f else b
                                alpha = (b / 0.9f).coerceIn(0f, 1f)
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
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .graphicsLayer {
                            val a = nameAnim.value
                            alpha = a
                            translationY = (1f - a) * 8.dp.toPx()
                        },
                    style = TextStyle(
                        color = Color(0xFFF7F1EA),
                        fontSize = 17.sp,
                        fontWeight = FontWeight(650),
                        letterSpacing = 17.sp * 0.34f,
                    ),
                )
                BasicText(
                    text = "把每天干了几小时记下来",
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .graphicsLayer {
                            val a = tipAnim.value
                            alpha = a * 0.40f
                            translationY = (1f - a) * 6.dp.toPx()
                        },
                    style = TextStyle(
                        color = Color(0xFFF7F1EA),
                        fontSize = 11.5.sp,
                        letterSpacing = 11.5.sp * 0.10f,
                    ),
                )
            }
        }
    }
}


@Composable
private fun SimpleSplashOverlay(opening: Boolean) {
    val alpha by animateFloatAsState(
        targetValue = if (opening) 0f else 1f,
        animationSpec = tween(160),
        label = "simpleSplashFade",
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer { this.alpha = alpha }
            .background(Color(SPLASH_BG)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Canvas(Modifier.size(84.dp)) {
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
                drawArc(
                    color = Color(0xFFF97316),
                    startAngle = -90f,
                    sweepAngle = 228f / 364.4f * 360f,
                    useCenter = false,
                    topLeft = Offset(cx - r, cy - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                val hand = Color(0xFFFFE8D6)
                val hw = w * (9f / 192f)
                drawLine(hand, Offset(cx, cy - w * (32f / 192f)), Offset(cx, cy), hw, StrokeCap.Round)
                drawLine(hand, Offset(cx, cy), Offset(cx + w * (24f / 192f), cy + w * (14f / 192f)), hw, StrokeCap.Round)
                drawCircle(hand, w * (6.5f / 192f), Offset(cx, cy))
            }
            BasicText(
                "工 时",
                modifier = Modifier.padding(top = 14.dp),
                style = TextStyle(
                    color = Color(0xFFF7F1EA),
                    fontSize = 17.sp,
                    fontWeight = FontWeight(650),
                    letterSpacing = 17.sp * 0.34f,
                ),
            )
            BasicText(
                "把每天干了几小时记下来",
                modifier = Modifier.padding(top = 14.dp),
                style = TextStyle(
                    color = Color(0xFFF7F1EA).copy(alpha = 0.40f),
                    fontSize = 11.5.sp,
                    letterSpacing = 11.5.sp * 0.10f,
                ),
            )
        }
    }
}


@Composable
private fun GoalConfettiHost(vm: AppViewModel) {
    val ready = vm.hasGoalCelebrationReady
    val active = vm.page == 0 && ready && vm.goalCelebrateId > 0
    if (active) {
        key(vm.goalCelebrateId) {
            GoalConfettiOverlay(
                triggerId = vm.goalCelebrateId,
                active = true,
                accentSpec = accentSpec(vm.accent),
                modifier = Modifier.fillMaxSize(),
            )
        }
    }
}
