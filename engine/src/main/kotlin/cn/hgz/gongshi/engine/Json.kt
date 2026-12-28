package cn.hgz.gongshi.engine

import java.math.BigDecimal
import java.math.RoundingMode

/** Minimal JSON tree used for backups and migration payloads. */
sealed class JsonValue {
    object Null : JsonValue()
    data class Bool(val value: Boolean) : JsonValue()
    data class Str(val value: String) : JsonValue()
    data class Num(val raw: String, val value: Double) : JsonValue()
    data class Arr(val items: MutableList<JsonValue> = mutableListOf()) : JsonValue()
    data class Obj(val fields: LinkedHashMap<String, JsonValue> = LinkedHashMap()) : JsonValue()
}

fun jsonObj(vararg pairs: Pair<String, JsonValue>): JsonValue.Obj {
    val m = LinkedHashMap<String, JsonValue>()
    for ((k, v) in pairs) m[k] = v
    return JsonValue.Obj(m)
}

fun jsonStr(s: String?): JsonValue = if (s == null) JsonValue.Null else JsonValue.Str(s)
fun jsonBool(b: Boolean?): JsonValue = if (b == null) JsonValue.Null else JsonValue.Bool(b)
fun jsonNum(n: Double?): JsonValue =
    if (n == null || n.isNaN() || n.isInfinite()) JsonValue.Null else JsonValue.Num(formatJsNumber(n), n)

fun jsonInt(n: Int?): JsonValue = if (n == null) JsonValue.Null else JsonValue.Num(n.toString(), n.toDouble())
fun jsonLong(n: Long?): JsonValue = if (n == null) JsonValue.Null else JsonValue.Num(n.toString(), n.toDouble())
fun jsonArr(items: List<JsonValue> = emptyList()): JsonValue.Arr = JsonValue.Arr(items.toMutableList())

object Json {
    fun parse(text: String): JsonValue {
        val p = Parser(text)
        p.skipWs()
        val v = p.value()
        p.skipWs()
        if (!p.eof()) throw IllegalArgumentException("JSON 多余内容 @${p.pos}")
        return v
    }

    fun stringify(value: JsonValue, pretty: Boolean = false): String {
        val sb = StringBuilder()
        write(sb, value, pretty, 0)
        return sb.toString()
    }

    private fun write(sb: StringBuilder, v: JsonValue, pretty: Boolean, depth: Int) {
        when (v) {
            JsonValue.Null -> sb.append("null")
            is JsonValue.Bool -> sb.append(if (v.value) "true" else "false")
            is JsonValue.Num -> sb.append(v.raw)
            is JsonValue.Str -> writeString(sb, v.value)
            is JsonValue.Arr -> {
                if (v.items.isEmpty()) { sb.append("[]"); return }
                sb.append('[')
                if (pretty) sb.append('\n')
                for ((i, item) in v.items.withIndex()) {
                    if (i > 0) sb.append(',')
                    if (pretty) { if (i > 0) sb.append('\n'); indent(sb, depth + 1) }
                    write(sb, item, pretty, depth + 1)
                }
                if (pretty) { sb.append('\n'); indent(sb, depth) }
                sb.append(']')
            }
            is JsonValue.Obj -> {
                if (v.fields.isEmpty()) { sb.append("{}"); return }
                sb.append('{')
                if (pretty) sb.append('\n')
                var i = 0
                for ((k, item) in v.fields) {
                    if (i > 0) sb.append(',')
                    if (pretty) { if (i > 0) sb.append('\n'); indent(sb, depth + 1) }
                    writeString(sb, k)
                    sb.append(if (pretty) ": " else ":")
                    write(sb, item, pretty, depth + 1)
                    i++
                }
                if (pretty) { sb.append('\n'); indent(sb, depth) }
                sb.append('}')
            }
        }
    }

    private fun indent(sb: StringBuilder, n: Int) {
        repeat(n) { sb.append("  ") }
    }

    private fun writeString(sb: StringBuilder, s: String) {
        sb.append('"')
        for (ch in s) {
            when (ch) {
                '"' -> sb.append("\\\"")
                '\\' -> sb.append("\\\\")
                '\b' -> sb.append("\\b")
                '\u000C' -> sb.append("\\f")
                '\n' -> sb.append("\\n")
                '\r' -> sb.append("\\r")
                '\t' -> sb.append("\\t")
                else -> if (ch < ' ') sb.append("\\u").append(String.format("%04x", ch.code)) else sb.append(ch)
            }
        }
        sb.append('"')
    }

    private class Parser(private val s: String) {
        var pos = 0
        fun eof() = pos >= s.length
        fun skipWs() {
            while (pos < s.length && (s[pos] == ' ' || s[pos] == '\n' || s[pos] == '\r' || s[pos] == '\t')) pos++
        }
        fun value(): JsonValue {
            skipWs()
            if (eof()) throw IllegalArgumentException("JSON 意外结束")
            return when (s[pos]) {
                '{' -> obj()
                '[' -> arr()
                '"' -> JsonValue.Str(str())
                't' -> { expect("true"); JsonValue.Bool(true) }
                'f' -> { expect("false"); JsonValue.Bool(false) }
                'n' -> { expect("null"); JsonValue.Null }
                '-', in '0'..'9' -> num()
                else -> throw IllegalArgumentException("JSON 意外字符 '${s[pos]}' @$pos")
            }
        }
        private fun expect(lit: String) {
            if (!s.startsWith(lit, pos)) throw IllegalArgumentException("JSON 意外内容 @$pos")
            pos += lit.length
        }
        private fun obj(): JsonValue.Obj {
            pos++
            val m = LinkedHashMap<String, JsonValue>()
            skipWs()
            if (!eof() && s[pos] == '}') { pos++; return JsonValue.Obj(m) }
            while (true) {
                skipWs()
                if (eof() || s[pos] != '"') throw IllegalArgumentException("JSON 对象键错误 @$pos")
                val k = str()
                skipWs()
                if (eof() || s[pos] != ':') throw IllegalArgumentException("JSON 缺少冒号 @$pos")
                pos++
                m[k] = value()
                skipWs()
                if (eof()) throw IllegalArgumentException("JSON 对象未结束")
                when (s[pos]) {
                    ',' -> pos++
                    '}' -> { pos++; return JsonValue.Obj(m) }
                    else -> throw IllegalArgumentException("JSON 对象分隔错误 @$pos")
                }
            }
        }
        private fun arr(): JsonValue.Arr {
            pos++
            val list = mutableListOf<JsonValue>()
            skipWs()
            if (!eof() && s[pos] == ']') { pos++; return JsonValue.Arr(list) }
            while (true) {
                list.add(value())
                skipWs()
                if (eof()) throw IllegalArgumentException("JSON 数组未结束")
                when (s[pos]) {
                    ',' -> pos++
                    ']' -> { pos++; return JsonValue.Arr(list) }
                    else -> throw IllegalArgumentException("JSON 数组分隔错误 @$pos")
                }
            }
        }
        private fun str(): String {
            pos++
            val sb = StringBuilder()
            while (true) {
                if (eof()) throw IllegalArgumentException("JSON 字符串未结束")
                val c = s[pos++]
                when (c) {
                    '"' -> return sb.toString()
                    '\\' -> {
                        if (eof()) throw IllegalArgumentException("JSON 转义未结束")
                        when (val e = s[pos++]) {
                            '"' -> sb.append('"')
                            '\\' -> sb.append('\\')
                            '/' -> sb.append('/')
                            'b' -> sb.append('\b')
                            'f' -> sb.append('\u000C')
                            'n' -> sb.append('\n')
                            'r' -> sb.append('\r')
                            't' -> sb.append('\t')
                            'u' -> {
                                if (pos + 4 > s.length) throw IllegalArgumentException("JSON unicode 转义错误")
                                val hex = s.substring(pos, pos + 4)
                                pos += 4
                                sb.append(hex.toInt(16).toChar())
                            }
                            else -> throw IllegalArgumentException("JSON 非法转义 \\$e")
                        }
                    }
                    else -> sb.append(c)
                }
            }
        }
        private fun num(): JsonValue.Num {
            val start = pos
            if (s[pos] == '-') pos++
            if (pos >= s.length) throw IllegalArgumentException("JSON 数字错误 @$start")
            if (s[pos] == '0') pos++ else {
                if (s[pos] !in '1'..'9') throw IllegalArgumentException("JSON 数字错误 @$start")
                while (pos < s.length && s[pos] in '0'..'9') pos++
            }
            if (pos < s.length && s[pos] == '.') {
                pos++
                if (pos >= s.length || s[pos] !in '0'..'9') throw IllegalArgumentException("JSON 数字小数错误 @$start")
                while (pos < s.length && s[pos] in '0'..'9') pos++
            }
            if (pos < s.length && (s[pos] == 'e' || s[pos] == 'E')) {
                pos++
                if (pos < s.length && (s[pos] == '+' || s[pos] == '-')) pos++
                if (pos >= s.length || s[pos] !in '0'..'9') throw IllegalArgumentException("JSON 数字指数错误 @$start")
                while (pos < s.length && s[pos] in '0'..'9') pos++
            }
            val raw = s.substring(start, pos)
            val d = raw.toDoubleOrNull() ?: throw IllegalArgumentException("JSON 数字无效: $raw")
            return JsonValue.Num(raw, d)
        }
    }
}

/** Number formatting compatible with JS JSON.stringify for normal app values. */
fun formatJsNumber(d: Double): String {
    if (d.isNaN() || d.isInfinite()) return "null"
    if (d == 0.0) return "0"
    if (d == Math.floor(d) && Math.abs(d) < 1e21) {
        return d.toLong().toString()
    }
    val s = d.toString()
    if (s.contains('E') || s.contains('e')) {
        val plain = BigDecimal(s).stripTrailingZeros().toPlainString()
        return plain
    }
    return s
}

fun jsRound(x: Double): Double {
    if (x.isNaN() || x.isInfinite()) return x
    return Math.floor(x + 0.5)
}

fun jsRoundLong(x: Double): Long = jsRound(x).toLong()

/** Mimics Number.prototype.toFixed for finite values. */
fun jsToFixed(x: Double, digits: Int): String {
    if (x.isNaN()) return "NaN"
    if (x.isInfinite()) return if (x > 0) "Infinity" else "-Infinity"
    return BigDecimal(x.toString()).setScale(digits, RoundingMode.HALF_UP).toPlainString()
}

// -------- Tree helpers --------
fun JsonValue?.asObj(): JsonValue.Obj? = this as? JsonValue.Obj
fun JsonValue?.asArr(): JsonValue.Arr? = this as? JsonValue.Arr
fun JsonValue?.asStr(): String? = (this as? JsonValue.Str)?.value
fun JsonValue?.asNum(): Double? = when (this) {
    is JsonValue.Num -> value
    is JsonValue.Str -> value.toDoubleOrNull()
    else -> null
}
fun JsonValue?.asBool(): Boolean? = when (this) {
    is JsonValue.Bool -> value
    is JsonValue.Str -> value == "true"
    is JsonValue.Num -> value != 0.0
    else -> null
}
fun JsonValue.Obj.str(key: String, def: String = ""): String = fields[key].asStr() ?: def
fun JsonValue.Obj.num(key: String, def: Double = 0.0): Double = fields[key].asNum() ?: def
fun JsonValue.Obj.int(key: String, def: Int = 0): Int = (fields[key].asNum() ?: def.toDouble()).toInt()
fun JsonValue.Obj.bool(key: String, def: Boolean = false): Boolean = fields[key].asBool() ?: def
