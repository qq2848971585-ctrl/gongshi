package cn.hgz.gongshi.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun GsText(
    text: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 14.sp,
    color: Color = gsColors.fg,
    weight: FontWeight = FontWeight.Normal,
    letterSpacing: TextUnit = TextUnit.Unspecified,
    lineHeight: TextUnit = TextUnit.Unspecified,
    textAlign: TextAlign? = null,
    maxLines: Int = Int.MAX_VALUE,
    overflow: TextOverflow = TextOverflow.Ellipsis,
    num: Boolean = false,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(
            color = color,
            fontSize = size,
            fontWeight = weight,
            letterSpacing = letterSpacing,
            lineHeight = lineHeight,
            textAlign = textAlign ?: TextAlign.Unspecified,
            fontFeatureSettings = if (num) "tnum" else null,
        ),
        maxLines = maxLines,
        overflow = overflow,
    )
}

@Composable
fun GsAnnotatedText(
    text: AnnotatedString,
    modifier: Modifier = Modifier,
    size: TextUnit = 12.sp,
    color: Color = gsColors.fgDim,
    lineHeight: TextUnit = 18.sp,
) {
    BasicText(
        text = text,
        modifier = modifier,
        style = TextStyle(color = color, fontSize = size, lineHeight = lineHeight),
    )
}

/** -1 = waiting behind splash curtain; 1 = splash curtain rising stagger; 2 = normal page entrance. */
val LocalRiseTrigger = compositionLocalOf { 2 }

/** True only when this pager page is the settled/current page; used to restart page-entry chart animations at the right moment. */
val LocalPageActive = compositionLocalOf { true }

@Composable
fun riseModifier(
    index: Int,
    pressScale: State<Float>? = null,
): Modifier {
    if (LocalAnimMode.current == AnimMode.Simple) return Modifier
    val trigger = LocalRiseTrigger.current
    val anim = remember { Animatable(0f) }
    var effective by remember { mutableIntStateOf(if (trigger >= 0) trigger else -2) }
    LaunchedEffect(trigger) {
        if (effective == -2 && trigger >= 0) effective = trigger
    }
    LaunchedEffect(effective, index) {
        when {
            effective == -2 -> anim.snapTo(0f)
            effective == 1 -> {
                anim.snapTo(0f)
                delay((250 + index * 60).coerceAtMost(760).toLong())
                anim.animateTo(
                    1f,
                    tween(460, easing = CubicBezierEasing(0.22f, 0.9f, 0.28f, 1f)),
                )
            }
            else -> {
                anim.snapTo(0f)
                if (index > 0) delay((index * 35).coerceAtMost(140).toLong())
                anim.animateTo(1f, tween(durationMillis = 300, easing = FastOutSlowInEasing))
            }
        }
    }

    val simpleNeedsLayer by remember {
        derivedStateOf { anim.value < 1f || (pressScale?.value ?: 1f) != 1f }
    }
    if (!simpleNeedsLayer) return Modifier
    return Modifier.graphicsLayer {
        val v = anim.value
        alpha = v
        translationY = (1f - v) * 18.dp.toPx()
        val sc = pressScale?.value ?: 1f
        scaleX = sc
        scaleY = sc
    }
}

@Composable
fun GsCard(
    modifier: Modifier = Modifier,
    staggerIndex: Int = 0,
    onClick: (() -> Unit)? = null,
    padding: Dp = 18.dp,
    shape: RoundedCornerShape = RoundedCornerShape(20.dp),
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = gsColors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scaleState = animateFloatAsState(
        targetValue = if (onClick != null && pressed) 0.985f else 1f,
        animationSpec = tween(120),
        label = "cardPress",
    )
    var base: Modifier = modifier
        .fillMaxWidth()
        .padding(bottom = 14.dp)
        .then(riseModifier(staggerIndex, pressScale = scaleState))
        .shadow(
            elevation = if (c.isDark) 4.dp else 8.dp,
            shape = shape,
            clip = false,
            ambientColor = if (c.isDark) Color.Black else Color(0x331C1917),
            spotColor = if (c.isDark) Color.Black else Color(0x331C1917),
        )
        .background(c.surface, shape)
        .border(1.dp, c.cardBorder, shape)
        .clip(shape)
    if (onClick != null) {
        base = base.clickable(
            interactionSource = interaction,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        )
    }
    Column(modifier = base.padding(padding), content = content)
}

@Composable
fun GsPill(modifier: Modifier = Modifier, content: @Composable RowScope.() -> Unit) {
    val c = gsColors
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(c.surface)
            .border(1.dp, c.line, RoundedCornerShape(999.dp))
            .padding(horizontal = 13.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        content = content,
    )
}

@Composable
fun TopBar(
    titleSmall: String,
    titleBold: String,
    modifier: Modifier = Modifier,
    editBadge: String? = null,
    onTitleClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = gsColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .padding(top = 6.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .then(
                    if (onTitleClick != null) {
                        Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTitleClick,
                        )
                    } else Modifier
                ),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                GsText(titleSmall, size = 13.sp, color = c.fgDim, letterSpacing = 0.2.sp, maxLines = 1)
                if (editBadge != null) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(99.dp))
                            .background(c.accentSoft)
                            .padding(horizontal = 6.dp, vertical = 1.dp)
                    ) {
                        GsText(editBadge, size = 10.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                    }
                }
            }
            GsText(
                titleBold,
                size = 19.sp,
                color = c.fg,
                weight = FontWeight.SemiBold,
                letterSpacing = (-0.2).sp,
                maxLines = 1,
                modifier = Modifier.padding(top = 1.dp),
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
    }
}

@Composable
fun CardHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val c = gsColors
    Row(
        modifier = modifier.fillMaxWidth().padding(bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        GsText(title, size = 13.sp, color = c.fgDim, weight = FontWeight.SemiBold, letterSpacing = 0.8.sp)
        Spacer(Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, content = trailing)
    }
}

@Composable
fun LinkText(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    GsText(
        text,
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 2.dp, vertical = 6.dp),
        size = 12.5.sp,
        color = c.accentInk,
        weight = FontWeight.SemiBold,
    )
}

@Composable
fun PillButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val c = gsColors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.93f else 1f, tween(120), label = "pillbtn")
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .heightIn(min = 40.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(c.accentSoft)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        GsText(text, size = 12.5.sp, color = c.accentInk, weight = FontWeight.SemiBold)
    }
}

@Composable
fun IconButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, size: Dp = 42.dp) {
    val c = gsColors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.9f else 1f, tween(100), label = "iconbtn")
    Box(
        modifier = modifier
            .size(size)
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .clickable(
                interactionSource = interaction,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        GsText(text, size = 15.sp, color = c.fgDim)
    }
}

enum class BtnStyle { Primary, Soft, Ghost, Line, Danger }

@Composable
fun GsButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: BtnStyle = BtnStyle.Primary,
    small: Boolean = false,
    enabled: Boolean = true,
) {
    val c = gsColors
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed && enabled) 0.975f else 1f, tween(120), label = "btn")
    val shape = RoundedCornerShape(if (small) 12.dp else 14.dp)
    val minH = if (small) 44.dp else 48.dp
    val bgModifier = when (style) {
        BtnStyle.Primary -> Modifier.background(
            Brush.linearGradient(listOf(c.accent2, c.accentBtn)),
            shape,
        )
        BtnStyle.Soft -> Modifier.background(c.accentSoft, shape)
        BtnStyle.Ghost -> Modifier.background(c.surface2, shape)
        BtnStyle.Line -> Modifier.background(Color.Transparent, shape).border(1.dp, c.line, shape)
        BtnStyle.Danger -> Modifier.background(c.warn.copy(alpha = 0.10f), shape)
    }
    val textColor = when (style) {
        BtnStyle.Primary -> c.onPrimary
        BtnStyle.Soft -> c.accentInk
        BtnStyle.Ghost -> c.fg
        BtnStyle.Line -> c.fgDim
        BtnStyle.Danger -> c.warn
    }
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale; alpha = if (enabled) 1f else 0.45f }
            .fillMaxWidth()
            .heightIn(min = minH)
            .clip(shape)
            .then(bgModifier)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        GsText(
            text,
            size = if (small) 14.sp else 15.5.sp,
            color = textColor,
            weight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
            maxLines = 1,
        )
    }
}

@Composable
fun GsSeg(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    small: Boolean = false,
) {
    val c = gsColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(c.surface2)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        options.forEachIndexed { i, label ->
            val on = i == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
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
                        role = Role.Tab,
                        onClick = { onSelect(i) },
                    )
                    .padding(horizontal = 4.dp, vertical = if (small) 8.dp else 11.dp),
                contentAlignment = Alignment.Center,
            ) {
                GsText(
                    label,
                    size = if (small) 12.5.sp else 13.5.sp,
                    color = if (on) c.fg else c.fgDim,
                    weight = if (on) FontWeight.SemiBold else FontWeight.Medium,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun GsField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    numeric: Boolean = false,
    decimal: Boolean = true,
    singleLine: Boolean = true,
    minHeight: Dp = 46.dp,
) {
    val c = gsColors
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    Column(modifier = modifier.fillMaxWidth().padding(bottom = 14.dp)) {
        GsText(label, size = 11.5.sp, color = c.fgDim, letterSpacing = 0.4.sp, modifier = Modifier.padding(bottom = 6.dp))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(RoundedCornerShape(12.dp))
                .background(c.surface2)
                .border(1.dp, if (focused) c.accent else Color.Transparent, RoundedCornerShape(12.dp)),
            textStyle = TextStyle(color = c.fg, fontSize = 15.sp),
            singleLine = singleLine,
            cursorBrush = SolidColor(c.accent),
            interactionSource = interaction,
            keyboardOptions = KeyboardOptions(
                keyboardType = when {
                    numeric && decimal -> KeyboardType.Decimal
                    numeric -> KeyboardType.Number
                    else -> KeyboardType.Text
                },
            ),
            decorationBox = { inner ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 13.dp, vertical = 12.dp),
                    contentAlignment = if (singleLine) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty()) {
                        GsText(
                            placeholder,
                            size = 15.sp,
                            color = c.fgFaint,
                            maxLines = if (singleLine) 1 else 2,
                        )
                    }
                    inner()
                }
            },
        )
    }
}

@Composable
fun GsKV(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    highlight: Boolean = false,
    valueColor: Color = if (highlight) gsColors.accentInk else gsColors.fg,
) {
    val c = gsColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlight) c.accentSoft else c.surface2)
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        GsText(label, size = 11.5.sp, color = c.fgDim, letterSpacing = 0.4.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 3.dp)) {
            GsText(
                value,
                size = 21.sp,
                color = valueColor,
                weight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
                num = true,
                maxLines = 1,
            )
            if (unit != null) {
                GsText(unit, size = 12.sp, color = c.fgDim, weight = FontWeight.Medium, modifier = Modifier.padding(start = 2.dp, bottom = 1.dp))
            }
        }
    }
}

@Composable
fun GsDivider(modifier: Modifier = Modifier, dashed: Boolean = false) {
    val c = gsColors
    if (dashed) {
        Row(modifier = modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            repeat(60) {
                Box(Modifier.weight(1f).height(1.dp).background(c.line))
            }
        }
    } else {
        Box(modifier = modifier.fillMaxWidth().height(1.dp).background(c.line))
    }
}

@Composable
fun LinkRow(
    title: String,
    subtitle: String,
    trailing: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    divider: Boolean = true,
    trailingColor: Color = gsColors.accentInk,
) {
    val c = gsColors
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onClick,
                )
                .padding(vertical = 12.dp, horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                GsText(title, size = 14.sp, color = c.fg, weight = FontWeight.SemiBold)
                GsText(
                    subtitle,
                    size = 11.5.sp,
                    color = c.fgDim,
                    maxLines = 1,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
            GsText(trailing, size = 12.5.sp, color = trailingColor, weight = FontWeight.SemiBold, maxLines = 1)
        }
        if (divider) GsDivider()
    }
}

@Composable
fun EmptyState(text: String, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 40.dp), contentAlignment = Alignment.Center) {
        GsText(text, size = 13.5.sp, color = gsColors.fgDim, textAlign = TextAlign.Center)
    }
}

private class PullState {
    var pull by mutableFloatStateOf(0f)
    var refreshing by mutableStateOf(false)
}

@Composable
fun PullRefreshBox(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    val c = gsColors
    val state = remember { PullState() }
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    val threshold = with(density) { 60.dp.toPx() }
    val maxPull = with(density) { 120.dp.toPx() }
    val connection = remember(onRefresh, threshold, maxPull) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y < 0f && state.pull > 0f) {
                    val consume = available.y.coerceAtLeast(-state.pull)
                    state.pull += consume
                    return Offset(0f, consume)
                }
                return Offset.Zero
            }

            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && !state.refreshing && source == NestedScrollSource.Drag) {
                    state.pull = (state.pull + available.y * 0.5f).coerceAtMost(maxPull)
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (state.pull > threshold && !state.refreshing) {
                    state.refreshing = true
                    state.pull = 0f
                    scope.launch {
                        onRefresh()
                        delay(420)
                        state.refreshing = false
                    }
                    return Velocity(0f, available.y)
                }
                if (state.pull > 0f) state.pull = 0f
                return Velocity.Zero
            }
        }
    }
    val progressState = remember(threshold) {
        derivedStateOf { (state.pull / threshold).coerceIn(0f, 1f) }
    }
    val readyState = remember(threshold) {
        derivedStateOf { state.pull >= threshold }
    }
    val visibleState = remember {
        derivedStateOf { state.pull > 1f || state.refreshing }
    }
    val spin = remember { Animatable(0f) }
    LaunchedEffect(state.refreshing) {
        if (state.refreshing) {
            while (true) {
                spin.snapTo(0f)
                spin.animateTo(360f, tween(750, easing = LinearEasing))
            }
        } else {
            spin.snapTo(0f)
        }
    }
    Box(modifier = modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().nestedScroll(connection)) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(0, state.pull.roundToInt()) }
            ) {
                content()
            }
        }
        AnimatedVisibility(
            visible = visibleState.value,
            modifier = Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(top = 4.dp),
            enter = fadeIn(tween(120)),
            exit = fadeOut(tween(180)),
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(c.surface)
                    .border(1.dp, c.line, RoundedCornerShape(999.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                GsText(
                    "↻",
                    size = 15.sp,
                    color = c.accentInk,
                    modifier = Modifier.graphicsLayer {
                        rotationZ = if (state.refreshing) spin.value else progressState.value * 220f
                    },
                )
                GsText(
                    if (state.refreshing) "刷新中…" else if (readyState.value) "松开刷新" else "下拉刷新",
                    size = 12.sp,
                    color = c.fgDim,
                    weight = FontWeight.Medium,
                )
            }
        }
    }
}

/** Standard scrollable page column used by all five tabs. */
@Composable
fun PageColumn(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(top = 10.dp)
                .padding(bottom = 146.dp)
                .navigationBarsPadding(),
            content = content,
        )
    }
}

@Composable
fun ScreenWrap(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth().padding(horizontal = 16.dp), content = content)
}

@Composable
fun Hint(text: String, modifier: Modifier = Modifier) {
    GsText(
        text,
        modifier = modifier.padding(top = 8.dp),
        size = 11.5.sp,
        color = gsColors.fgFaint,
        lineHeight = 18.sp,
    )
}

@Composable
fun SheetHeader(title: String, sub: String? = null) {
    val c = gsColors
    Column(Modifier.fillMaxWidth()) {
        GsText(title, size = 17.sp, color = c.fg, weight = FontWeight.SemiBold, letterSpacing = (-0.1).sp)
        if (!sub.isNullOrBlank()) {
            GsText(sub, size = 12.5.sp, color = c.fgDim, lineHeight = 19.sp, modifier = Modifier.padding(top = 4.dp, bottom = 16.dp))
        } else {
            Spacer(Modifier.height(14.dp))
        }
    }
}

@Composable
fun SheetBodyScroll(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .imePadding()
            .navigationBarsPadding()
            .padding(bottom = 10.dp),
        content = content,
    )
}

@Composable
private fun Modifier.imeBottomPadding(): Modifier =
    this.navigationBarsPadding().padding(bottom = 10.dp)

@Composable
fun SheetActions(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(top = 18.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    unit: String? = null,
    suffix: String? = null,
    highlight: Boolean = false,
    valueColor: Color = if (highlight) gsColors.accentInk else gsColors.fg,
) {
    val c = gsColors
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (highlight) c.accentSoft else c.surface2)
            .padding(horizontal = 13.dp, vertical = 12.dp)
    ) {
        GsText(label, size = 11.5.sp, color = c.fgDim, letterSpacing = 0.4.sp, maxLines = 1)
        Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 3.dp)) {
            GsText(
                value,
                size = 21.sp,
                color = valueColor,
                weight = FontWeight.SemiBold,
                letterSpacing = (-0.4).sp,
                num = true,
                maxLines = 1,
            )
            if (unit != null) {
                GsText(
                    unit,
                    size = 12.sp,
                    color = c.fgDim,
                    weight = FontWeight.Medium,
                    modifier = Modifier.padding(start = 2.dp, bottom = 1.dp),
                )
            }
            if (suffix != null) {
                GsText(
                    suffix,
                    size = 10.5.sp,
                    color = c.fgDim,
                    modifier = Modifier.padding(start = 3.dp, bottom = 1.dp),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun Row2(
    modifier: Modifier = Modifier,
    gap: Dp = 10.dp,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap),
        verticalAlignment = Alignment.CenterVertically,
        content = content,
    )
}

@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    divider: Boolean = true,
    titleSize: TextUnit = 14.sp,
    titleWeight: FontWeight = FontWeight.SemiBold,
    onClick: (() -> Unit)? = null,
) {
    val c = gsColors
    Column(modifier = modifier.fillMaxWidth()) {
        var rowMod: Modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp, horizontal = 2.dp)
        if (onClick != null) {
            rowMod = rowMod.clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
        }
        Row(
            modifier = rowMod,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            if (leading != null) leading()
            Column(Modifier.weight(1f)) {
                GsText(title, size = titleSize, color = c.fg, weight = titleWeight, maxLines = 1)
                if (!subtitle.isNullOrEmpty()) {
                    GsText(
                        subtitle,
                        size = 11.5.sp,
                        color = c.fgDim,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
            if (trailing != null) trailing()
        }
        if (divider) GsDivider()
    }
}

@Composable
fun ColorDot(color: Color, size: Dp = 9.dp, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(size).clip(RoundedCornerShape(50)).background(color))
}

@Composable
fun JobRow(
    color: Color,
    title: String,
    subtitle: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
) {
    val c = gsColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .background(if (selected) c.accentSoft else Color.Transparent)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 10.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        ColorDot(color)
        Column(Modifier.weight(1f)) {
            GsText(title, size = 14.5.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
            GsText(subtitle, size = 12.sp, color = c.fgDim, maxLines = 1, modifier = Modifier.padding(top = 2.dp))
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(99.dp))
                    .background(c.surface)
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                GsText("当前", size = 11.sp, color = c.accentInk, weight = FontWeight.SemiBold)
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun ColorPickerRow(
    colors: List<String>,
    selected: String,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = gsColors
    Row(
        modifier = modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        colors.forEach { hex ->
            val col = parseHexColor(hex)
            val on = hex.equals(selected, ignoreCase = true)
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(50))
                    .background(col)
                    .border(if (on) 2.5.dp else 2.5.dp, if (on) c.fg else Color.Transparent, RoundedCornerShape(50))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSelect(hex) },
                    )
            )
        }
    }
}

fun parseHexColor(hex: String): Color {
    val s = hex.trim().removePrefix("#")
    return try {
        when (s.length) {
            6 -> Color(0xFF000000L or s.toLong(16))
            8 -> Color(s.toLong(16))
            else -> Color(0xFFF97316)
        }
    } catch (e: Exception) {
        Color(0xFFF97316)
    }
}


@Composable
fun FluidMorphNoteButtonV2(
    expanded: Boolean,
    onBounds: (androidx.compose.ui.geometry.Rect) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val c = gsColors
    val simpleAnim = LocalAnimMode.current == AnimMode.Simple
    val shapeProgress = remember { Animatable(if (expanded) 1f else 0f) }
    LaunchedEffect(expanded) {
        if (simpleAnim) shapeProgress.snapTo(if (expanded) 1f else 0f)
        else shapeProgress.animateTo(
            if (expanded) 1f else 0f,
            spring(dampingRatio = 0.62f, stiffness = 520f, visibilityThreshold = 0.001f),
        )
    }
    val p = shapeProgress.value
    val corner = (28f + (18f - 28f) * p).coerceAtLeast(18f)
    Box(
        modifier = modifier
            .onGloballyPositioned { coords ->
                onBounds(coords.boundsInWindow())
            }
            .clip(RoundedCornerShape(corner.dp))
            .background(c.accentSoft)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 16.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}


/**
 * Sticky collapsing large-title page scaffold used by all five main tabs (no hero image per product decision):
 * - scrolling up shrinks the large title into the top navigation bar, whose background fades to frosted glass;
 * - pulling down at top scales the title area slightly then springs back (pull-to-refresh still fires past threshold);
 * - releasing mid-way snaps fully collapsed or expanded by velocity/position, never half-way.
 */
@Composable
fun CollapsingPage(
    titleSmall: String,
    titleBold: String,
    modifier: Modifier = Modifier,
    editBadge: String? = null,
    onTitleClick: (() -> Unit)? = null,
    trailing: @Composable RowScope.() -> Unit = {},
    onRefresh: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val c = gsColors
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val thresholdPx = with(density) { 48.dp.toPx() }
    var pullDown by remember { mutableFloatStateOf(0f) }
    val springSpec = remember {
        spring<Float>(dampingRatio = 0.78f, stiffness = 380f, visibilityThreshold = 0.001f)
    }
    val nested = remember(thresholdPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && pullDown > 0f) {
                    val consume = available.y.coerceAtMost(pullDown)
                    pullDown -= consume
                    return Offset(0f, consume)
                }
                return Offset.Zero
            }
            override fun onPostScroll(consumed: Offset, available: Offset, source: NestedScrollSource): Offset {
                if (available.y > 0f && scrollState.value == 0 && source == NestedScrollSource.Drag) {
                    pullDown = (pullDown + available.y).coerceAtMost(thresholdPx * 2f)
                }
                return Offset.Zero
            }
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (pullDown > thresholdPx && onRefresh != null) {
                    val p = pullDown
                    pullDown = 0f
                    scope.launch {
                        val a = Animatable(p)
                        a.animateTo(0f, springSpec) { pullDown = value }
                        onRefresh()
                    }
                    return Velocity(0f, available.y)
                }
                if (pullDown > 0f) {
                    val p = pullDown
                    pullDown = 0f
                    scope.launch {
                        val a = Animatable(p)
                        a.animateTo(0f, springSpec) { pullDown = value }
                    }
                    return Velocity(0f, available.y)
                }
                return Velocity.Zero
            }
        }
    }
    val scroll = scrollState.value.toFloat()
    val t = (scroll / thresholdPx).coerceIn(0f, 1f)
    val pullFrac = (pullDown / thresholdPx).coerceIn(0f, 1f)
    val pullScale = 1f + pullFrac * 0.06f

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nested)
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .fillMaxSize()
                .align(Alignment.TopCenter)
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(top = 62.dp)
                .padding(bottom = 146.dp)
                .navigationBarsPadding(),
            content = content,
        )

        // Expanded title area; scrolls up & scales into collapsed state.
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .graphicsLayer {
                    val sc = (1f - 0.34f * t) * pullScale
                    scaleX = sc
                    scaleY = sc
                    transformOrigin = TransformOrigin(0f, 0f)
                    alpha = (1f - t).coerceIn(0f, 1f)
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .padding(top = 6.dp, bottom = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f).then(
                        if (onTitleClick != null) Modifier.clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onTitleClick,
                        ) else Modifier
                    ),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(modifier = Modifier.graphicsLayer { alpha = (1f - (pullDown / thresholdPx).coerceIn(0f, 1f)).coerceIn(0f, 1f) }) {
                            GsText(
                                titleSmall,
                                size = 13.sp,
                                color = c.fgDim,
                                letterSpacing = 0.2.sp,
                                maxLines = 1,
                            )
                        }
                        if (editBadge != null) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(99.dp))
                                    .background(c.accentSoft)
                                    .padding(horizontal = 6.dp, vertical = 1.dp)
                            ) {
                                GsText(editBadge, size = 10.sp, color = c.accentInk, weight = FontWeight.SemiBold)
                            }
                        }
                    }
                    GsText(
                        titleBold,
                        size = 19.sp,
                        color = c.fg,
                        weight = FontWeight.SemiBold,
                        letterSpacing = (-0.2).sp,
                        maxLines = 1,
                        modifier = Modifier.padding(top = 1.dp),
                    )
                }
                Row(
                    modifier = Modifier.graphicsLayer { alpha = (1f - t * 1.6f).coerceIn(0f, 1f) },
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }

        // Pull-down centered growing title: starts as the small title position and glides to centre.
        Box(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 6.dp + 4.dp * pullFrac),
            contentAlignment = Alignment.Center,
        ) {
            val f = (pullDown / thresholdPx).coerceIn(0f, 1f)
            if (f > 0.001f) {
                Box(
                    modifier = Modifier.graphicsLayer {
                        scaleX = 1f + f * 0.95f
                        scaleY = 1f + f * 0.95f
                        alpha = f.coerceIn(0f, 1f)
                    }
                ) {
                    GsText(titleSmall, size = 13.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
                }
            }
        }


        // Sticky frosted navigation bar (fades from transparent to glass).
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .graphicsLayer {
                    alpha = t
                    translationY = (1f - t) * -10.dp.toPx()
                }
                .background(
                    if (c.isDark) Color(0xFF1B1512).copy(alpha = 0.72f)
                    else Color(0xFFFBF7F2).copy(alpha = 0.78f)
                )
                .statusBarsPadding()
                .height(52.dp),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                modifier = Modifier.widthIn(max = 520.dp).fillMaxWidth().padding(horizontal = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    if (onTitleClick != null) {
                        GsText(
                            titleBold,
                            modifier = Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onTitleClick,
                            ),
                            size = 17.sp,
                            color = c.fg,
                            weight = FontWeight.SemiBold,
                            maxLines = 1,
                        )
                    } else {
                        GsText(titleBold, size = 17.sp, color = c.fg, weight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
                Row(
                    modifier = Modifier.graphicsLayer { alpha = t },
                    verticalAlignment = Alignment.CenterVertically,
                    content = trailing,
                )
            }
        }
    }
}
