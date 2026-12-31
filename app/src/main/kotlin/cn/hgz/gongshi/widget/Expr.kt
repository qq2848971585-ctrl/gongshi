package cn.hgz.gongshi.widget

import java.util.Locale
import kotlin.math.abs

/** Same small left-to-right +/− evaluator used by the 5.25 widget QuickInput. */
object Expr {
    @JvmStatic
    fun eval(input: String?): Double {
        require(!input.isNullOrEmpty()) { "empty" }
        val num = StringBuilder()
        var sign = 1.0
        var total = 0.0
        for (i in input.indices) {
            val ch = input[i]
            if (ch == '+' || ch == '-') {
                if (num.isEmpty()) {
                    if (ch == '-' && i == 0) sign = -1.0
                    else throw IllegalArgumentException("bad operator")
                } else {
                    total += sign * num.toString().toDouble()
                    num.setLength(0)
                    sign = if (ch == '-') -1.0 else 1.0
                }
            } else if (ch in '0'..'9' || ch == '.') {
                num.append(ch)
            } else {
                throw IllegalArgumentException("bad char")
            }
        }
        if (num.isEmpty()) throw IllegalArgumentException("trailing operator")
        total += sign * num.toString().toDouble()
        if (total.isNaN() || total.isInfinite()) throw IllegalArgumentException("nan")
        return total
    }

    @JvmStatic
    fun trim(v: Double): String {
        return if (abs(v - Math.rint(v)) < 0.05) Math.rint(v).toLong().toString()
        else String.format(Locale.US, "%.1f", v)
    }

    @JvmStatic
    fun valid(v: Double): Boolean = v >= 0.05 && v <= 24.0
}
