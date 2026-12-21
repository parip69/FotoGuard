package de.parip69.fotoguard

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.*
import java.io.IOException

enum class Rule(val label: String) {
    PROTECT("Immer schützen"), DUPLICATES("Duplikate vorauswählen"),
    REVIEW("Manuell prüfen"), EXCLUDE("Suche ausschließen")
}
data class Source(val uri: String, val name: String, val rule: Rule = Rule.REVIEW)
data class FileItem(val uri: Uri, val source: String, val path: String, val folder: String, val name: String, val size: Long, val modified: Long)
data class DuplicateGroup(val hash: String, val files: List<FileItem>)
data class Report(val count: Int = 0, val groups: List<DuplicateGroup> = emptyList(), val errors: List<String> = emptyList())
fun ruleFor(file: FileItem, sources: List<Source>, rules: Map<String, Rule>): Rule {
    val root = sources.firstOrNull { it.uri == file.source }?.rule ?: Rule.REVIEW
    val matches = rules.filterKeys { file.folder == it || file.folder.startsWith("$it/") }.values
    return when {
        root == Rule.PROTECT || Rule.PROTECT in matches -> Rule.PROTECT
        root == Rule.EXCLUDE || Rule.EXCLUDE in matches -> Rule.EXCLUDE
        root == Rule.REVIEW && matches.isEmpty() -> Rule.REVIEW
        else -> rules.entries.filter { file.folder == it.key || file.folder.startsWith("${it.key}/") }
            .maxByOrNull { it.key.length }?.value ?: root
    }
}
// Preview only; a candidate requires a verified protected copy. Never deletes.
fun candidates(group: DuplicateGroup, sources: List<Source>, rules: Map<String, Rule>): List<FileItem> {
    if (group.files.none { ruleFor(it,sources,rules) == Rule.PROTECT }) return emptyList()
    return group.files.filter { ruleFor(it,sources,rules) == Rule.DUPLICATES }
}
class Scanner(private val context: Context) {
    suspend fun scan(sources: List<Source>, rules: Map<String, Rule>, progress: suspend (String) -> Unit): Report = withContext(Dispatchers.IO) {
        val found = linkedMapOf<String, FileItem>()
        val errors = mutableListOf<String>()
        val seenDirs = mutableSetOf<String>()
        for (src in sources.filter { it.rule != Rule.EXCLUDE }) {
            currentCoroutineContext().ensureActive()
            val root = DocumentFile.fromTreeUri(context, Uri.parse(src.uri))
            if (root == null || !root.canRead()) { errors.add("${src.name}: nicht zugänglich"); continue }
            val stack = ArrayDeque<Pair<DocumentFile,String>>()
            stack.add(root to src.name)
            while(stack.isNotEmpty()){
                currentCoroutineContext().ensureActive()
                val (dir,path) = stack.removeLast()
                // Folder identity includes the selected source. URI de-duplication avoids repeated selections.
                val folderKey = src.uri + "|" + path
                val matching = rules.filterKeys { folderKey == it || folderKey.startsWith("$it/") }.values
                if (Rule.EXCLUDE in matching && Rule.PROTECT !in matching && src.rule != Rule.PROTECT) continue
                if(!seenDirs.add(dir.uri.toString())) {
                    errors.add("$path: überlappender Ordner; nur erste Erfassung")
                    continue
                }
                progress("Suche: $path • ${found.size} Dateien")
                try {
                    for (doc in dir.listFiles()) {
                        currentCoroutineContext().ensureActive()
                        val name = doc.name ?: continue
                        if (doc.isDirectory) stack.add(doc to "$path/$name")
                        else if (doc.isFile && doc.canRead()) {
                            val item = FileItem(doc.uri,src.uri,"$path/$name",folderKey,name,doc.length(),doc.lastModified())
                            if (found.putIfAbsent(doc.uri.toString(),item) != null)
                                errors.add("$path/$name: mehrfach erfasst")
                        }
                    }
                } catch(e: CancellationException){ throw e } catch(e: Exception){ errors.add("$path: ${e.message}") }
            }
        }
        // Physical aliasing can remain with different providers; preview is intentionally disabled on scan errors.
        val hashes = linkedMapOf<String, MutableList<FileItem>>()
        var checked = 0
        for (list in found.values.groupBy { it.size }.values.filter { it.size > 1 }) {
            for (file in list) {
                currentCoroutineContext().ensureActive()
                progress("SHA-256: ${++checked} • ${file.name}")
                try {
                    val hash = runInterruptible {
                        context.contentResolver.openInputStream(file.uri)?.use { ExactContent.sha256(it) } ?: throw IOException("Kein Stream")
                    }
                    hashes.getOrPut(hash) { mutableListOf() }.add(file)
                } catch(e: CancellationException){throw e} catch(e:Exception){ errors.add("${file.path}: ${e.message}") }
            }
        }
        val groups = mutableListOf<DuplicateGroup>()
        for ((hash, set) in hashes.filterValues { it.size > 1 }) {
            currentCoroutineContext().ensureActive()
            val reference = set.first()
            val matches = mutableListOf(reference)
            for (file in set.drop(1)) {
                currentCoroutineContext().ensureActive()
                try {
                    val same = runInterruptible {
                        context.contentResolver.openInputStream(reference.uri)?.use { a ->
                            context.contentResolver.openInputStream(file.uri)?.use { b -> ExactContent.equal(a,b) }
                        } ?: false
                    }
                    if(same) matches.add(file) else errors.add("${file.path}: Bytevergleich nicht bestätigt")
                } catch(e: CancellationException){throw e} catch(e:Exception){ errors.add("${file.path}: ${e.message}") }
            }
            if(matches.size>1) groups.add(DuplicateGroup(hash,matches))
        }
        Report(found.size,groups,errors)
    }
}
