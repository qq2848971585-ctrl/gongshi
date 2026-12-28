package cn.hgz.gongshi

import android.content.Context
import android.content.res.Configuration
import cn.hgz.gongshi.engine.ACCENT_IDS
import cn.hgz.gongshi.engine.Remind
import org.json.JSONObject
import java.io.File

/** 5.25 → 6.0 upgrade helpers: old WebView detection, pending-delete marker, settings migration. */
object LegacyMigration {
    const val PREFS = "gongshi_settings"
    const val KEY_PRIVACY = "privacy_consent"
    const val KEY_MIGRATION_DONE = "migration_done_v1"
    const val KEY_PENDING_DELETE = "legacy_webview_pending_delete"

    data class Settings(
        val accent: String,
        val themePref: String,
        val remind: Remind,
    )

    fun legacyWebViewDir(context: Context): File =
        File(context.applicationInfo.dataDir, "app_webview")

    fun hasLegacyData(context: Context): Boolean {
        val dir = legacyWebViewDir(context)
        if (!dir.exists() || !dir.isDirectory) return false
        return dir.walkTopDown().any { it.isFile }
    }

    fun isPendingDelete(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_PENDING_DELETE, false)

    fun markPendingDelete(context: Context) {
        if (!hasLegacyData(context)) return
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_PENDING_DELETE, true).apply()
    }

    /** Called from Application.onCreate (each cold process start), never during the same session. */
    fun cleanupIfPending(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (!prefs.getBoolean(KEY_PENDING_DELETE, false)) return
        val dir = legacyWebViewDir(context)
        try {
            if (dir.exists()) dir.deleteRecursively()
        } catch (_: Exception) {}
        prefs.edit().putBoolean(KEY_PENDING_DELETE, false).apply()
    }

    fun migrationDone(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getBoolean(KEY_MIGRATION_DONE, false)

    fun needsMigration(context: Context): Boolean =
        !migrationDone(context) && !isPendingDelete(context) && hasLegacyData(context)

    fun markMigrationDone(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit().putBoolean(KEY_MIGRATION_DONE, true).apply()
    }

    fun readWidgetSnapshot(context: Context): JSONObject? {
        val raw = context.getSharedPreferences("gongshi_widget", Context.MODE_PRIVATE)
            .getString("snapshot", null) ?: return null
        return try { JSONObject(raw) } catch (_: Exception) { null }
    }

    private fun normalizeGap(v: Int): Int = if (v == 3 || v == 5 || v == 7) v else 3

    fun resolveSettings(context: Context, importedJson: String?): Settings {
        var jsonAccent: String? = null
        var jsonRemind: Remind? = null
        if (!importedJson.isNullOrBlank()) {
            try {
                val root = JSONObject(importedJson)
                val meta = root.optJSONObject("meta")
                if (meta != null) {
                    val a = meta.optString("accent", "")
                    if (a in ACCENT_IDS) jsonAccent = a
                    val r = meta.optJSONObject("remind")
                    if (r != null) {
                        val en = r.optBoolean("enabled", true)
                        val gap = r.optInt("gapDays", r.optInt("gap", 3))
                        jsonRemind = Remind(enabled = en, gapDays = normalizeGap(gap))
                    }
                }
            } catch (_: Exception) {}
        }

        val snap = readWidgetSnapshot(context)
        var snapAccent: String? = null
        var snapRemind: Remind? = null
        var snapDark: Boolean? = null
        if (snap != null) {
            val a = snap.optString("accent", "")
            if (a in ACCENT_IDS) snapAccent = a
            val r = snap.optJSONObject("remind")
            if (r != null) {
                snapRemind = Remind(
                    enabled = r.optBoolean("enabled", true),
                    gapDays = normalizeGap(r.optInt("gap", 3)),
                )
            }
            if (snap.has("dark") && !snap.isNull("dark")) {
                snapDark = snap.optBoolean("dark", false)
            }
        }

        val accent = jsonAccent ?: snapAccent ?: "amber"
        val remind = jsonRemind ?: snapRemind ?: Remind(enabled = true, gapDays = 3)
        val themePref = if (snapDark == null) "auto" else {
            val sysDark = context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK ==
                Configuration.UI_MODE_NIGHT_YES
            if (snapDark == sysDark) "auto" else if (snapDark) "dark" else "light"
        }
        return Settings(accent = accent, themePref = themePref, remind = remind)
    }
}
