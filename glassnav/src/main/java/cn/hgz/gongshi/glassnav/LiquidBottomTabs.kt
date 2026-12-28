package cn.hgz.gongshi.glassnav

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastCoerceIn
import androidx.compose.ui.util.fastRoundToInt
import androidx.compose.ui.util.lerp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import cn.hgz.gongshi.glassnav.DampedDragAnimation
import cn.hgz.gongshi.glassnav.InteractiveHighlight
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import com.kyant.backdrop.shadow.InnerShadow
import com.kyant.backdrop.shadow.Shadow
import com.kyant.shapes.Capsule
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sign

@Composable
fun LiquidBottomTabs(
    selectedTabIndex: () -> Int,
    onTabSelected: (index: Int) -> Unit,
    backdrop: Backdrop,
    tabsCount: Int,
    modifier: Modifier = Modifier,
    isLightTheme: Boolean = !isSystemInDarkTheme(),
    /** Optional continuous pager position (e.g. currentPage + currentPageOffsetFraction) so the pill follows swipes. */
    pagePositionProvider: (() -> Float)? = null,
    /** Pause live blur/lens resampling while the host pager is actively dragging/snapping. */
    freezeGlassProvider: (() -> Boolean)? = null,
    content: @Composable RowScope.() -> Unit
) {
    val accentColor =
        if (isLightTheme) Color(0xFF0088FF)
        else Color(0xFF0091FF)
    val containerColor =
        if (isLightTheme) Color(0xFFFAFAFA).copy(0.4f)
        else Color(0xFF121212).copy(0.4f)

    val tabsBackdrop = rememberLayerBackdrop()

    BoxWithConstraints(
        modifier,
        contentAlignment = Alignment.CenterStart
    ) {
        val density = LocalDensity.current
        val tabWidth = with(density) {
            (constraints.maxWidth.toFloat() - 8f.dp.toPx()) / tabsCount
        }

        val offsetAnimation = remember { Animatable(0f) }
        val panelOffset by remember(density) {
            derivedStateOf {
                val fraction = (offsetAnimation.value / constraints.maxWidth).fastCoerceIn(-1f, 1f)
                with(density) {
                    4f.dp.toPx() * fraction.sign * EaseOut.transform(abs(fraction))
                }
            }
        }

        val isLtr = LocalLayoutDirection.current == LayoutDirection.Ltr
        val animationScope = rememberCoroutineScope()
        val hasExternalPosition = pagePositionProvider != null
        var navOverride by remember { mutableStateOf(false) }
        var jumpFrom by remember { mutableStateOf<Float?>(null) }
        var jumpTo by remember { mutableStateOf<Float?>(null) }
        val jumpAnim = remember { Animatable(0f) }
        val jumpEase = remember { CubicBezierEasing(0.22f, 0.61f, 0.36f, 1f) }
        var currentIndex by remember {
            mutableIntStateOf(selectedTabIndex())
        }
        val dampedDragAnimation = remember(animationScope) {
            DampedDragAnimation(
                animationScope = animationScope,
                initialValue = selectedTabIndex().toFloat(),
                valueRange = 0f..(tabsCount - 1).toFloat(),
                visibilityThreshold = 0.001f,
                initialScale = 1f,
                pressedScale = 78f / 56f,
                onDragStarted = { navOverride = true },
                onDragStopped = {
                    val self = this
                    val targetIndex = targetValue.fastRoundToInt().fastCoerceIn(0, tabsCount - 1)
                    currentIndex = targetIndex
                    animateToValue(targetIndex.toFloat())
                    animationScope.launch {
                        offsetAnimation.animateTo(
                            0f,
                            spring(1f, 300f, 0.5f)
                        )
                    }
                    if (hasExternalPosition) {
                        val targetF = targetIndex.toFloat()
                        onTabSelected(targetIndex)
                        animationScope.launch {
                            snapshotFlow {
                                val ext = pagePositionProvider?.invoke()
                                val extDone = ext == null || ext.isNaN() || abs(ext - targetF) < 0.002f
                                extDone && abs(self.value - targetF) < 0.005f
                            }.filter { it }.first()
                            navOverride = false
                        }
                    }
                },
                onDrag = { _, dragAmount ->
                    updateValue(
                        (targetValue + dragAmount.x / tabWidth * if (isLtr) 1f else -1f)
                            .fastCoerceIn(0f, (tabsCount - 1).toFloat())
                    )
                    animationScope.launch {
                        offsetAnimation.snapTo(offsetAnimation.value + dragAmount.x)
                    }
                }
            )
        }
        LaunchedEffect(Unit) {
            snapshotFlow { selectedTabIndex() }
                .collectLatest { index ->
                    val previous = currentIndex
                    if (hasExternalPosition && !navOverride && abs(index - previous) > 1) {
                        // Multi-page tab jumps move the pager instantly (slide-in animation); glide the pill in sync.
                        jumpFrom = previous.toFloat()
                        jumpTo = index.toFloat()
                        animationScope.launch {
                            jumpAnim.snapTo(0f)
                            jumpAnim.animateTo(1f, tween(300, easing = jumpEase))
                            jumpFrom = null
                            jumpTo = null
                        }
                    }
                    currentIndex = index
                }
        }
        LaunchedEffect(dampedDragAnimation) {
            snapshotFlow { currentIndex }
                .drop(1)
                .collectLatest { index ->
                    if (hasExternalPosition) {
                        if (!navOverride) dampedDragAnimation.snapToValue(index.toFloat())
                    } else {
                        dampedDragAnimation.animateToValue(index.toFloat())
                        onTabSelected(index)
                    }
                }
        }

        // Reads only inside graphics/draw lambdas, never during composition.
        val displayPosition: () -> Float = {
            if (hasExternalPosition && !navOverride) {
                val jf = jumpFrom
                val jt = jumpTo
                if (jf != null && jt != null) {
                    jf + (jt - jf) * jumpAnim.value
                } else {
                    val p = pagePositionProvider?.invoke()
                    if (p == null || p.isNaN()) currentIndex.toFloat()
                    else p.fastCoerceIn(0f, (tabsCount - 1).toFloat())
                }
            } else {
                dampedDragAnimation.value
            }
        }

        val interactiveHighlight = remember(animationScope) {
            InteractiveHighlight(
                animationScope = animationScope,
                position = { size, offset ->
                    Offset(
                        if (isLtr) (displayPosition() + 0.5f) * tabWidth + panelOffset
                        else size.width - (displayPosition() + 0.5f) * tabWidth + panelOffset,
                        size.height / 2f
                    )
                }
            )
        }

        val mainBase = Modifier
            .graphicsLayer {
                translationX = panelOffset
            }
        val mainGlass = Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { Capsule() },
            effects = {
                vibrancy()
                blur(8f.dp.toPx())
                lens(24f.dp.toPx(), 24f.dp.toPx())
            },
            layerBlock = {
                val progress = dampedDragAnimation.pressProgress
                val scale = lerp(1f, 1f + 16f.dp.toPx() / size.width, progress)
                scaleX = scale
                scaleY = scale
            },
            onDrawSurface = { drawRect(containerColor) }
        )
        val mainFrozen = Modifier
            .clip(Capsule())
            .background(containerColor)
            .border(
                width = 1.dp,
                color = if (isLightTheme) Color.White.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.10f),
                shape = Capsule()
            )
        val mainTrailing = Modifier
            .then(interactiveHighlight.modifier)
            .height(64f.dp)
            .fillMaxWidth()
            .padding(4f.dp)
        FrozenSwitchingRow(
            baseModifier = mainBase,
            glassModifier = mainGlass,
            frozenModifier = mainFrozen,
            trailingModifier = mainTrailing,
            freezeGlassProvider = freezeGlassProvider,
            content = content
        )

        CompositionLocalProvider(
            LocalLiquidBottomTabScale provides {
                lerp(1f, 1.2f, dampedDragAnimation.pressProgress)
            }
        ) {
            val hiddenBase = Modifier
                .clearAndSetSemantics {}
                .alpha(0f)
            val hiddenGlass = Modifier
                .layerBackdrop(tabsBackdrop)
                .graphicsLayer {
                    translationX = panelOffset
                }
                .drawBackdrop(
                    backdrop = backdrop,
                    shape = { Capsule() },
                    effects = {
                        val progress = dampedDragAnimation.pressProgress
                        vibrancy()
                        blur(8f.dp.toPx())
                        lens(
                            24f.dp.toPx() * progress,
                            24f.dp.toPx() * progress
                        )
                    },
                    highlight = {
                        val progress = dampedDragAnimation.pressProgress
                        Highlight.Default.copy(alpha = progress)
                    },
                    onDrawSurface = { drawRect(containerColor) }
                )
            val hiddenFrozen = Modifier.graphicsLayer {
                translationX = panelOffset
            }
            val hiddenTrailing = Modifier
                .then(interactiveHighlight.modifier)
                .height(56f.dp)
                .fillMaxWidth()
                .padding(horizontal = 4f.dp)
                .graphicsLayer(colorFilter = ColorFilter.tint(accentColor))
            FrozenSwitchingRow(
                baseModifier = hiddenBase,
                glassModifier = hiddenGlass,
                frozenModifier = hiddenFrozen,
                trailingModifier = hiddenTrailing,
                freezeGlassProvider = freezeGlassProvider,
                content = content
            )
        }

        val pillBase = Modifier
            .padding(horizontal = 4f.dp)
            .graphicsLayer {
                val pos = displayPosition()
                translationX =
                    if (isLtr) pos * tabWidth + panelOffset
                    else size.width - (pos + 1f) * tabWidth + panelOffset
            }
            .then(interactiveHighlight.gestureModifier)
            .then(dampedDragAnimation.modifier)
        val pillGlass = Modifier.drawBackdrop(
            backdrop = rememberCombinedBackdrop(backdrop, tabsBackdrop),
            shape = { Capsule() },
            effects = {
                val progress = dampedDragAnimation.pressProgress
                lens(
                    10f.dp.toPx() * progress,
                    14f.dp.toPx() * progress,
                    chromaticAberration = true
                )
            },
            highlight = {
                val progress = dampedDragAnimation.pressProgress
                Highlight.Default.copy(alpha = progress)
            },
            shadow = {
                val progress = dampedDragAnimation.pressProgress
                Shadow(alpha = progress)
            },
            innerShadow = {
                val progress = dampedDragAnimation.pressProgress
                InnerShadow(
                    radius = 8f.dp * progress,
                    alpha = progress
                )
            },
            layerBlock = {
                scaleX = dampedDragAnimation.scaleX
                scaleY = dampedDragAnimation.scaleY
                val velocity = dampedDragAnimation.velocity / 10f
                scaleX /= 1f - (velocity * 0.75f).fastCoerceIn(-0.2f, 0.2f)
                scaleY *= 1f - (velocity * 0.25f).fastCoerceIn(-0.2f, 0.2f)
            },
            onDrawSurface = {
                val progress = dampedDragAnimation.pressProgress
                drawRect(
                    if (isLightTheme) Color.Black.copy(0.1f)
                    else Color.White.copy(0.1f),
                    alpha = 1f - progress
                )
                drawRect(Color.Black.copy(alpha = 0.03f * progress))
            }
        )
        val pillFrozen = Modifier
            .clip(Capsule())
            .background(
                if (isLightTheme) Color.Black.copy(alpha = 0.10f)
                else Color.White.copy(alpha = 0.10f)
            )
        val pillTrailing = Modifier
            .height(56f.dp)
            .fillMaxWidth(1f / tabsCount)
        FrozenSwitchingBox(
            baseModifier = pillBase,
            glassModifier = pillGlass,
            frozenModifier = pillFrozen,
            trailingModifier = pillTrailing,
            freezeGlassProvider = freezeGlassProvider
        )
    }
}


@Composable
private fun rememberFrozenGlass(provider: (() -> Boolean)?): Boolean {
    val frozen by remember(provider) {
        derivedStateOf { provider?.invoke() == true }
    }
    return frozen
}

@Composable
private fun FrozenSwitchingRow(
    baseModifier: Modifier,
    glassModifier: Modifier,
    frozenModifier: Modifier,
    trailingModifier: Modifier,
    freezeGlassProvider: (() -> Boolean)?,
    content: @Composable RowScope.() -> Unit,
) {
    val frozen = rememberFrozenGlass(freezeGlassProvider)
    Row(
        modifier = baseModifier
            .then(if (frozen) frozenModifier else glassModifier)
            .then(trailingModifier),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
private fun FrozenSwitchingBox(
    baseModifier: Modifier,
    glassModifier: Modifier,
    frozenModifier: Modifier,
    trailingModifier: Modifier,
    freezeGlassProvider: (() -> Boolean)?,
) {
    val frozen = rememberFrozenGlass(freezeGlassProvider)
    Box(
        modifier = baseModifier
            .then(if (frozen) frozenModifier else glassModifier)
            .then(trailingModifier)
    )
}
