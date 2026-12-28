package cn.hgz.gongshi.glassnav

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/** 与 assets/index.html 中 ICON 的 SVG 路径一一对应，保持原生导航与网页图标一致。 */
internal object TabIcons {
    val today: ImageVector by lazy {
        vector("today") {
            stroke("M3.6 12a8.4 8.4 0 1 0 16.8 0a8.4 8.4 0 1 0 -16.8 0")
            fill("M9.4 12a2.6 2.6 0 1 0 5.2 0a2.6 2.6 0 1 0 -5.2 0")
        }
    }
    val cal: ImageVector by lazy {
        vector("cal") {
            stroke("M6.7 5H17.3A3.2 3.2 0 0 1 20.5 8.2V17.3A3.2 3.2 0 0 1 17.3 20.5H6.7A3.2 3.2 0 0 1 3.5 17.3V8.2A3.2 3.2 0 0 1 6.7 5Z")
            stroke("M3.5 10h17M8 3.4v3.2M16 3.4v3.2")
        }
    }
    val stat: ImageVector by lazy {
        vector("stat") {
            stroke("M5 19.5V11.5M12 19.5V4.5M19 19.5v-5.5")
        }
    }
    val wage: ImageVector by lazy {
        vector("wage") {
            stroke("M6.2 6.4H17.8A3.2 3.2 0 0 1 21 9.6V14.4A3.2 3.2 0 0 1 17.8 17.6H6.2A3.2 3.2 0 0 1 3 14.4V9.6A3.2 3.2 0 0 1 6.2 6.4Z")
            stroke("M9.7 12a2.3 2.3 0 1 0 4.6 0a2.3 2.3 0 1 0 -4.6 0")
        }
    }
    val me: ImageVector by lazy {
        vector("me") {
            stroke("M8.4 8.4a3.6 3.6 0 1 0 7.2 0a3.6 3.6 0 1 0 -7.2 0")
            stroke("M4.9 20c1-4.1 4-5.7 7.1-5.7s6.1 1.6 7.1 5.7")
        }
    }

    val all: List<ImageVector> get() = listOf(today, cal, stat, wage, me)

    private class BuilderScope(val builder: ImageVector.Builder) {
        fun stroke(path: String) {
            builder.addPath(
                pathData = addPathNodes(path),
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.6f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            )
        }
        fun fill(path: String) {
            builder.addPath(
                pathData = addPathNodes(path),
                fill = SolidColor(Color.Black)
            )
        }
    }

    private fun vector(name: String, block: BuilderScope.() -> Unit): ImageVector {
        val b = ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        )
        BuilderScope(b).block()
        return b.build()
    }
}

/** Public access for the native 6.0 Compose UI. */
val GongshiTabIcons: List<ImageVector> get() = TabIcons.all
