package cn.hgz.gongshi.widget

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.TextView
import cn.hgz.gongshi.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToLong

/** Floating QuickInput card launched from the 4×4 widget's "输入…" pill. */
class QuickInputActivity : Activity(), View.OnClickListener {
    private lateinit var display: TextView
    private lateinit var expr: TextView
    private lateinit var save: TextView
    private var input: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setFinishOnTouchOutside(true)
        setContentView(R.layout.quick_input)
        display = findViewById(R.id.qi_display)
        expr = findViewById(R.id.qi_expr)
        save = findViewById(R.id.qi_save)
        findViewById<TextView>(R.id.qi_title).text = titleText()
        val ids = intArrayOf(
            R.id.qi_k1, R.id.qi_k2, R.id.qi_k3, R.id.qi_k4, R.id.qi_k5, R.id.qi_k6,
            R.id.qi_k7, R.id.qi_k8, R.id.qi_k9, R.id.qi_k0, R.id.qi_kdot, R.id.qi_kdel,
            R.id.qi_kplus, R.id.qi_kminus, R.id.qi_kclear,
            R.id.qi_c0, R.id.qi_c1, R.id.qi_c2, R.id.qi_c3, R.id.qi_c4, R.id.qi_c5,
            R.id.qi_cancel, R.id.qi_save, R.id.qi_note,
        )
        for (id in ids) findViewById<View>(id).setOnClickListener(this)
        update()
    }

    private fun titleText(): String {
        val cal = Calendar.getInstance()
        val wd = arrayOf("日", "一", "二", "三", "四", "五", "六")
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val week = wd[cal.get(Calendar.DAY_OF_WEEK) - 1]
        return "今天 · $month 月 $day 日 周$week"
    }

    override fun onClick(v: View) {
        val id = v.id
        if (id == R.id.qi_cancel || id == R.id.qi_note) {
            finish()
            return
        }
        if (id == R.id.qi_save) {
            commit()
            return
        }
        val text = (v as TextView).text.toString()
        when (id) {
            R.id.qi_kdel -> if (input.isNotEmpty()) input = input.substring(0, input.length - 1)
            R.id.qi_kclear -> input = ""
            R.id.qi_c0, R.id.qi_c1, R.id.qi_c2, R.id.qi_c3, R.id.qi_c4, R.id.qi_c5 -> input = text
            else -> when (text) {
                "+" -> appendOperator("+")
                "−" -> appendOperator("-")
                "." -> {
                    val operand = currentOperand()
                    if (operand.contains('.')) return
                    input += "."
                }
                else -> input += text
            }
        }
        update()
    }

    private fun appendOperator(op: String) {
        if (input.isEmpty()) return
        val last = input.last()
        input = if (last == '+' || last == '-') input.dropLast(1) + op else input + op
    }

    private fun currentOperand(): String {
        val idx = maxOf(input.lastIndexOf('+'), input.lastIndexOf('-'))
        return input.substring(idx + 1)
    }

    private fun update() {
        display.text = if (input.isEmpty()) "0" else input
        var valid = false
        var value = 0.0
        try {
            value = Expr.eval(input)
            valid = value > 0.0 && value <= 24.0
        } catch (_: Exception) {}
        val hasOp = input.indexOf('+') > 0 || input.indexOf('-') > 0
        expr.text = when {
            hasOp && valid -> "= ${Expr.trim(value)} h"
            valid -> ""
            else -> "输入 0–24 之间的小时数"
        }
        expr.setTextColor(if (valid) 0xFF6E6862.toInt() else 0xFFEF4444.toInt())
        save.text = if (valid) "保存 · ${Expr.trim(value)} h" else "保存"
        save.alpha = if (valid) 1f else 0.45f
        save.isEnabled = valid
    }

    private fun commit() {
        val value = try { Expr.eval(input) } catch (_: Exception) { return }
        if (!(value > 0.0 && value <= 24.0)) return
        val v = (value * 10.0).roundToLong() / 10.0
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        WidgetStore.addPending(this, "set", date, v)
        WidgetStore.optimistic(this, "set", date, v)
        WidgetProvider.refreshAll(this)
        finish()
    }
}
