package cn.hgz.gongshi.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.*
import android.net.Uri
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.toArgb
import kotlin.math.*
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import cn.hgz.gongshi.AppViewModel
import cn.hgz.gongshi.engine.Exporter
import cn.hgz.gongshi.engine.WorkState
import cn.hgz.gongshi.engine.deepCopy
import kotlinx.coroutines.*
import java.io.File
import java.util.UUID

internal const val HOLD_MS = 900
internal fun weChatIntent(uri: Uri) = Intent(Intent.ACTION_SEND).apply {
    setPackage("com.tencent.mm")
    type = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
    putExtra(Intent.EXTRA_STREAM, uri)
    clipData = ClipData.newRawUri("Excel", uri)
    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
}

private fun excelBytes(context: Context, state: WorkState): ByteArray {
    val template = context.assets.open("template.xlsx").use { it.readBytes() }
    return Exporter.buildTemplateXlsx(state, template)
}

internal fun shareReport(context: Context, state: WorkState, name: String): Uri =
    cacheReport(context, excelBytes(context, state), name)

private fun cacheReport(context: Context, bytes: ByteArray, name: String): Uri {
    val base = File(context.cacheDir, "excel-share")
    val cutoff = System.currentTimeMillis() - 86_400_000L
    base.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.deleteRecursively() }
    val dir = File(base, UUID.randomUUID().toString())
    check(dir.mkdirs())
    val file = File(dir, name.replace(Regex("""[\\/:*?"<>|\p{Cntrl}]"""), "_"))
    file.writeBytes(bytes)
    return FileProvider.getUriForFile(context, "${context.packageName}.excelshare", file)
}

@Composable
internal fun WeChatShareButton(vm: AppViewModel, name: String) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val morph = remember { Animatable(0f) }
    val turn = remember { Animatable(0f) }
    var busy by remember { mutableStateOf(false) }
    var holding by remember { mutableStateOf(false) }
    val active = LocalPageActive.current
    val visible by rememberUpdatedState(active)
    val revision = vm.data.rev
    val c = gsColors
    // Warm only the current revision in memory. No file or URI grant before confirmation.
    val prepared = remember(revision, name, active) {
        lazy {
            val state = vm.work.deepCopy()
            scope.async(Dispatchers.Default) { runCatching { excelBytes(ctx, state) } }
        }
    }
    DisposableEffect(prepared) {
        onDispose { if (prepared.isInitialized()) prepared.value.cancel() }
    }
    LaunchedEffect(prepared) { if (active) prepared.value.await() }
    LaunchedEffect(holding || busy) {
        if (holding || busy) {
            turn.snapTo(0f)
            while (true) {
                turn.animateTo(360f, tween(680, easing = LinearEasing))
                turn.snapTo(0f)
            }
        }
    }
    fun share() {
        if (busy || !visible) return
        busy = true
        scope.launch {
            try {
                progress.snapTo(1f)
                val bytes = prepared.value.await().getOrElse { withContext(Dispatchers.Default) { excelBytes(ctx, vm.work.deepCopy()) } }
                val uri = withContext(Dispatchers.IO) { cacheReport(ctx, bytes, name) }
                morph.animateTo(1f, tween(280))
                if (visible && revision == vm.data.rev && (ctx as? android.app.Activity)?.hasWindowFocus() != false) {
                    ctx.startActivity(weChatIntent(uri))
                    delay(250)
                } else vm.showToast("分享已取消，请回到设置页重试")
            } catch (e: CancellationException) { throw e }
            catch (_: ActivityNotFoundException) { vm.showToast("未找到可接收 Excel 的微信，请检查微信是否已安装") }
            catch (_: Exception) { vm.showToast("无法生成或分享 Excel，请重试") }
            finally {
                withContext(NonCancellable) { morph.snapTo(0f); progress.snapTo(0f) }
                busy = false
            }
        }
    }
    Box(Modifier.fillMaxWidth().height(50.dp)
        .drawWithCache {
            val inset = 1.5.dp.toPx()
            val radius = 14.dp.toPx()
            val w = size.width
            val h = size.height
            val path = Path().apply {
                moveTo(w/2, inset)
                arcTo(w-2*radius, inset, w-inset, 2*radius, -90f, 90f, false)
                arcTo(w-2*radius, h-2*radius, w-inset, h-inset, 0f, 90f, false)
                arcTo(inset, h-2*radius, 2*radius, h-inset, 90f, 90f, false)
                arcTo(inset, inset, 2*radius, 2*radius, 180f, 90f, false)
                close()
            }
            val measure = PathMeasure(path, true)
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = 3.dp.toPx()
            }
            val segment = Path()
            val green = Color(0xff078746)
            val r = 10.dp.toPx()
            onDrawBehind {
                val canvas = drawContext.canvas.nativeCanvas
                val t = progress.value
                val f = morph.value
                paint.style = Paint.Style.FILL
                paint.color = lerp(c.accentSoft, green, t*t*(3f-2f*t)).toArgb()
                canvas.drawRoundRect(0f, 0f, w, h, radius, radius, paint)
                if (holding || busy) {
                    paint.style = Paint.Style.STROKE
                    paint.color = lerp(Color(0xff07c160), green, f).toArgb()
                    segment.rewind()
                    measure.getSegment(0f, measure.length*t, segment, true)
                    canvas.drawPath(segment, paint)
                    paint.color = lerp(c.accentInk, Color.White, (t*2).coerceAtMost(1f)).toArgb()
                    segment.rewind()
                    // Interpolate the same continuous stroke from a spinning arc to two check legs.
                    for (i in 0..48) {
                        val u = i / 48f
                        val angle = (turn.value - 90f - 270f*u) * PI / 180.0
                        val x = if (i <= 18) -1f + .72f*i/18 else -.28f + 1.38f*(i-18)/30
                        val y = if (i <= 18) .72f*i/18 else .72f - 1.5f*(i-18)/30
                        val px = w/2 + r*((1-f)*cos(angle).toFloat() + f*x)
                        val py = h/2 + r*((1-f)*sin(angle).toFloat() + f*y)
                        if (i == 0) segment.moveTo(px,py) else segment.lineTo(px,py)
                    }
                    canvas.drawPath(segment, paint)
                }
            }
        }
        .semantics { role = Role.Button; onLongClick("分享 Excel 至微信") { share(); true } }
        .pointerInput(prepared) {
            detectTapGestures(onPress = {
                if (!busy && active) coroutineScope {
                    holding = true
                    val light = launch { progress.animateTo(1f, tween(HOLD_MS, easing = LinearEasing)) }
                    try {
                        val released = withTimeoutOrNull(HOLD_MS.toLong()) { tryAwaitRelease() }
                        if (released == null) share()
                        else if (released) vm.showToast("请长按 0.9 秒分享 Excel")
                    } finally {
                        light.cancel()
                        holding = false
                        if (!busy) withContext(NonCancellable) { progress.snapTo(0f) }
                    }
                }
            })
        }, contentAlignment = Alignment.Center) {
        if (!holding && !busy) GsText("长按分享至微信", size = 15.sp, weight = FontWeight.SemiBold, color = c.accentInk)
    }
}
