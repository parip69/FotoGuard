package de.parip69.fotoguard

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract as Docs
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.*
import java.io.IOException

enum class Rule(val label: String) {
    PROTECT("Immer schützen"), DUPLICATES("Duplikate vorauswählen"),
    REVIEW("Manuell prüfen"), EXCLUDE("Suche ausschließen")
}
data class Source(val uri: String, val name: String, val rule: Rule = Rule.REVIEW, val slot: String = "", val single: Boolean = false)
data class FileItem(val uri: Uri, val source: String, val path: String, val folder: String, val name: String, val size: Long, val modified: Long)
data class DuplicateGroup(val hash: String, val files: List<FileItem>)
data class Report(val count: Int = 0, val bytes: Long = 0, val groups: List<DuplicateGroup> = emptyList(), val errors: List<String> = emptyList())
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
class Scanner(private val context: Context) {
    suspend fun scan(sources: List<Source>, rules: Map<String, Rule>, types: Set<String>, checkpoint: suspend () -> Unit, progress: suspend (String) -> Unit): Report = withContext(Dispatchers.IO) {
        val found = linkedMapOf<String, FileItem>()
        val errors = mutableListOf<String>()
        val seenDirs = mutableSetOf<String>()
        for (src in sources.filter { it.rule != Rule.EXCLUDE }) {
            currentCoroutineContext().ensureActive()
            checkpoint()
            val tree = Uri.parse(src.uri)
            if (src.single) {
                val doc = DocumentFile.fromSingleUri(context, tree)
                if (doc == null || !doc.canRead()) {
                    errors.add("${src.name}: kein Zugriff")
                    continue
                }
                val item = FileItem(tree,src.uri,src.name,src.uri+"|"+src.name,src.name,doc.length(),doc.lastModified())
                if (types.isNotEmpty() && item.category !in types) continue
                if (found.putIfAbsent(item.identity,item) != null) errors.add("Mehrfach erfasst: ${src.name}")
                continue
            }
            val stack = ArrayDeque<Pair<String,String>>()
            stack.add(Docs.getTreeDocumentId(tree) to src.name)
            val columns = arrayOf(Docs.Document.COLUMN_DOCUMENT_ID, Docs.Document.COLUMN_DISPLAY_NAME,
                Docs.Document.COLUMN_MIME_TYPE, Docs.Document.COLUMN_SIZE, Docs.Document.COLUMN_LAST_MODIFIED)
            while (stack.isNotEmpty()) {
                currentCoroutineContext().ensureActive()
                checkpoint()
                val (id,path) = stack.removeLast()
                val folderKey = src.uri + "|" + path
                val matching = rules.filterKeys { folderKey == it || folderKey.startsWith("$it/") }.values
                if (Rule.EXCLUDE in matching && Rule.PROTECT !in matching && src.rule != Rule.PROTECT) continue
                if (!seenDirs.add("${tree.authority}:$id")) {
                    errors.add("$path: überlappende Freigaben")
                    continue
                }
                progress("Suche: $path • ${found.size} Dateien")
                try {
                    val children = Docs.buildChildDocumentsUriUsingTree(tree,id)
                    val cursor = context.contentResolver.query(children,columns,null,null,null)
                        ?: throw IOException("Ordner nicht lesbar")
                    cursor.use {
                        if (it.extras.getBoolean(Docs.EXTRA_LOADING)) errors.add("$path: unvollständige Liste")
                        while (it.moveToNext()) {
                            currentCoroutineContext().ensureActive()
                            checkpoint()
                            val child = it.getString(0) ?: throw IOException("Dokument-ID fehlt")
                            val name = it.getString(1) ?: child
                            if (it.getString(2) == Docs.Document.MIME_TYPE_DIR) {
                                stack.add(child to "$path/$name")
                            } else {
                                val uri = Docs.buildDocumentUriUsingTree(tree,child)
                                val item = FileItem(uri,src.uri,"$path/$name",folderKey,name,it.getLong(3),it.getLong(4))
                                if (it.isNull(3)) errors.add("$name: Größe unbekannt")
                                if (types.isNotEmpty() && item.category !in types) continue
                                if (found.putIfAbsent(item.identity,item) != null) errors.add("$name: mehrfach erfasst")
                            }
                        }
                    }
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { errors.add("$path: ${e.message}") }
            }
        }
        // Physical aliasing can remain with different providers; preview is intentionally disabled on scan errors.
        val hashes = linkedMapOf<String, MutableList<FileItem>>()
        var checked = 0
        for (list in found.values.groupBy { it.size }.values.filter { it.size > 1 }) {
            for (file in list) {
                currentCoroutineContext().ensureActive()
                checkpoint()
                checked++
                if (checked == 1 || checked % 20 == 0) progress("SHA-256: ${checked} • ${file.name}")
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
            checkpoint()
            val reference = set.first()
            val matches = mutableListOf(reference)
            for (file in set.drop(1)) {
                currentCoroutineContext().ensureActive()
                checkpoint()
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
        Report(found.size,found.values.sumOf { it.size },groups,errors)
    }
}


