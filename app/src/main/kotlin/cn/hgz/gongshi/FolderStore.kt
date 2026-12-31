package cn.hgz.gongshi

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract as Docs
import android.provider.DocumentsContract.Document as Doc
import java.time.LocalDate
import java.util.UUID

internal val backupIntervals = listOf(3, 7, 15, 30, 0)
internal fun due(last: String?, days: Int, today: LocalDate): Boolean {
    if (days <= 0) return false
    val date = runCatching { LocalDate.parse(last) }.getOrNull() ?: return true
    return date > today || !today.isBefore(date.plusDays(days.toLong()))
}

internal class FolderStore(context: Context) {
    private val resolver = context.contentResolver
    private val prefs = context.getSharedPreferences("gongshi_settings", Context.MODE_PRIVATE)
    val root get() = prefs.getString("folder", null)?.let(Uri::parse)
    val interval get() = prefs.getInt("interval", 7)
    private val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
    private val main = "工时数据.json"
    private val previous = "工时数据.previous.json"
    companion object { private val lock = Any() }

    private fun children(dir: Uri): Map<String, Uri> {
        val uri = Docs.buildChildDocumentsUriUsingTree(dir, Docs.getDocumentId(dir))
        return checkNotNull(resolver.query(uri, arrayOf(Doc.COLUMN_DISPLAY_NAME, Doc.COLUMN_DOCUMENT_ID), null, null, null)).use { cursor ->
            buildMap {
                while (cursor.moveToNext()) put(cursor.getString(0), Docs.buildDocumentUriUsingTree(dir, cursor.getString(1)))
            }
        }
    }
    private fun create(parent: Uri, name: String, type: String) = checkNotNull(Docs.createDocument(resolver, parent, type, name))
    private fun dir(parent: Uri, name: String) = children(parent)[name] ?: create(parent, name, Doc.MIME_TYPE_DIR)
    private fun read(uri: Uri) = checkNotNull(resolver.openInputStream(uri)).use { it.readBytes() }
    private fun write(parent: Uri, name: String, type: String, bytes: ByteArray): Uri {
        val file = create(parent, name, type)
        try {
            checkNotNull(resolver.openOutputStream(file, "w")).use { it.write(bytes) }
            check(read(file).contentEquals(bytes))
            return file
        } catch (e: Exception) {
            runCatching { Docs.deleteDocument(resolver, file) }
            throw e
        }
    }
    fun prepare(tree: Uri): Pair<Uri, String?> = synchronized(lock) {
        val parent = Docs.buildDocumentUriUsingTree(tree, Docs.getTreeDocumentId(tree))
        val name = resolver.query(parent, arrayOf(Doc.COLUMN_DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
        val base = if (name == "工时") parent else dir(parent, "工时")
        listOf("Excel", "CSV", "手动备份", "PDF", "自动备份").forEach { dir(base, it) }
        val files = children(dir(base, "数据"))
        val old = files[main] ?: files[previous]
        base to old?.let { read(it).decodeToString() }
    }
    fun connect(base: Uri) = synchronized(lock) {
        val tree = Docs.buildTreeDocumentUri(base.authority!!, Docs.getTreeDocumentId(base))
        resolver.takePersistableUriPermission(tree, flags)
        val old = root
        prefs.edit().putString("folder", base.toString()).remove("lastBackup").commit()
        if (old != null) {
            val prior = Docs.buildTreeDocumentUri(old.authority!!, Docs.getTreeDocumentId(old))
            if (prior != tree) runCatching { resolver.releasePersistableUriPermission(prior, flags) }
        }
    }
    fun disconnect() = synchronized(lock) {
        val old = root ?: return@synchronized
        prefs.edit().remove("folder").remove("lastBackup").commit()
        runCatching { resolver.releasePersistableUriPermission(Docs.buildTreeDocumentUri(old.authority!!, Docs.getTreeDocumentId(old)), flags) }
    }
    fun export(base: Uri, category: String, name: String, type: String, data: ByteArray) = synchronized(lock) {
        check(base == root)
        val parent = dir(base, category)
        val unique = if (name in children(parent)) name.substringBeforeLast('.') + "_${System.currentTimeMillis()}." + name.substringAfterLast('.') else name
        write(parent, unique, type, data)
    }
    fun needsBackup() = root != null && due(prefs.getString("lastBackup", null), interval, LocalDate.now())

    // Serialize foreground sync and the periodic job; read Room only after acquiring the lock.
    fun sync(load: () -> String?, backupOnly: Boolean = false) = synchronized(lock) {
        val base = root ?: return@synchronized
        if (backupOnly && !needsBackup()) return@synchronized
        val bytes = load()?.encodeToByteArray() ?: return@synchronized
        val type = "application/json"
        if (!backupOnly) {
            val data = dir(base, "数据")
            val files = children(data)
            val old = files[main]
            if (old == null || !read(old).contentEquals(bytes)) {
                val staged = write(data, "同步_${UUID.randomUUID()}.json", type, bytes)
                if (old != null) {
                    files[previous]?.let { check(Docs.deleteDocument(resolver, it)) }
                    checkNotNull(Docs.renameDocument(resolver, old, previous))
                }
                checkNotNull(Docs.renameDocument(resolver, staged, main))
                children(data)[previous]?.let { runCatching { Docs.deleteDocument(resolver, it) } }
            }
        }
        if (!needsBackup()) return@synchronized
        val today = LocalDate.now()
        val folder = dir(base, "自动备份")
        val prefix = "工时备份_"
        val files = children(folder)
        val filename = "$prefix$today.json"
        val prior = files[filename]
        if (prior == null) write(folder, filename, type, bytes)
        else if (!read(prior).contentEquals(bytes)) write(folder, "${prefix}${today}_${System.currentTimeMillis()}.json", type, bytes)
        prefs.edit().putString("lastBackup", today.toString()).apply()
        for ((name, uri) in files) {
            if (!name.matches(Regex("""工时备份_\d{4}-\d{2}-\d{2}(_\d{13})?\.json"""))) continue
            val date = runCatching { LocalDate.parse(name.removePrefix(prefix).removeSuffix(".json").substringBefore('_')) }.getOrNull() ?: continue
            if (date < today.minusDays(30)) runCatching { Docs.deleteDocument(resolver, uri) }
        }
    }
}
