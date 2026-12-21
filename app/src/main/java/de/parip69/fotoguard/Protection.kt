package de.parip69.fotoguard

import android.content.SharedPreferences
import android.provider.DocumentsContract
import android.webkit.MimeTypeMap
import org.json.JSONObject

val defaultLocations = linkedMapOf("Downloads" to "Download", "Fotos" to "DCIM", "Dokumente" to "Documents")

val FileItem.identity: String
    get() = runCatching { "${uri.authority}:${DocumentsContract.getDocumentId(uri)}" }.getOrDefault(uri.toString())

val FileItem.category: String
    get() {
        val ext = name.substringAfterLast('.', "").lowercase()
        val type = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext).orEmpty()
        return when {
            ext in listOf("zip","rar","7z","tar","gz","bz2","xz") -> "Archive"
            type.startsWith("image/") || ext in listOf("heic","heif","dng","avif") -> "Fotos"
            type.startsWith("video/") -> "Videos"
            type.startsWith("audio/") || ext in listOf("opus","ogg","amr") -> "Audio"
            type.startsWith("text/") || ext in listOf("pdf","doc","docx","xls","xlsx","ppt","pptx","odt","ods","rtf") -> "Dokumente"
            else -> "Sonstige"
        }
    }

data class Protection(
    val locks: Set<String>,
    val senders: Map<String,String>,
    val marked: Set<String>,
    val skipped: Set<String>
) {
    fun sender(file: FileItem) = senders[file.identity].orEmpty()
    fun reason(file: FileItem, rule: Rule): String? = when {
        rule == Rule.PROTECT -> "Ordner"
        "Datei|${file.identity}" in locks -> "Datei"
        "Kategorie|${file.category}" in locks -> file.category
        sender(file).isNotBlank() && "Absender|${sender(file)}" in locks -> sender(file)
        else -> null
    }

    fun toggle(key: String) = copy(locks = if (key in locks) locks-key else locks+key)
    fun select(ids: Set<String>, checked: Boolean) =
        if (checked) copy(marked=marked+ids, skipped=skipped-ids)
        else copy(marked=marked-ids, skipped=skipped+ids)

    fun saveTo(pref: SharedPreferences) {
        pref.edit().putStringSet("locks",locks).putString("senders",JSONObject(senders).toString())
            .putStringSet("reviewOnly",skipped).putStringSet("marked",marked).apply()
    }

    companion object {
        fun read(pref: SharedPreferences): Protection {
            val names = JSONObject(pref.getString("senders","{}") ?: "{}")
            fun values(key: String) = pref.getStringSet(key,emptySet()).orEmpty().toSet()
            return Protection(values("locks"),names.keys().asSequence().associateWith { names.getString(it) },
                values("marked"),values("reviewOnly"))
        }
    }
}

data class Analysis(val reasons: Map<FileItem,String>, val allowed: Set<FileItem>, val chosen: Set<FileItem>)

fun analyze(report: Report?, sources: List<Source>, rules: Map<String,Rule>, protection: Protection): Analysis {
    val reasons = mutableMapOf<FileItem,String>()
    val allowed = mutableSetOf<FileItem>()
    val chosen = mutableSetOf<FileItem>()
    for (group in report?.groups.orEmpty()) {
        val states = group.files.associateWith { ruleFor(it,sources,rules) }
        for ((file,state) in states) protection.reason(file,state)?.let { reasons[file] = it }
        if (report == null || report.errors.isNotEmpty() || group.files.none { it in reasons }) continue
        for ((file,state) in states) {
            if (file in reasons || state == Rule.EXCLUDE || file.path.contains("WhatsApp",true) ||
                file.path.contains("Telegram",true)) continue
            allowed.add(file)
            if (file.identity !in protection.skipped && (state == Rule.DUPLICATES || file.identity in protection.marked))
                chosen.add(file)
        }
    }
    return Analysis(reasons,allowed,chosen)
}