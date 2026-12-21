package de.parip69.fotoguard

import android.content.ContentResolver
import android.net.Uri
import android.provider.DocumentsContract as Docs
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private data class Directory(val id: String, val name: String)

internal fun directoryKey(tree: Uri, id: String) = Docs.buildDocumentUriUsingTree(tree,id).toString()

private fun readDirectories(resolver: ContentResolver, tree: Uri, parent: String): List<Directory> {
    val children = Docs.buildChildDocumentsUriUsingTree(tree,parent)
    val columns = arrayOf(Docs.Document.COLUMN_DOCUMENT_ID, Docs.Document.COLUMN_DISPLAY_NAME,
        Docs.Document.COLUMN_MIME_TYPE)
    val result = mutableListOf<Directory>()
    val cursor = resolver.query(children,columns,null,null,null) ?: error("Ordner nicht lesbar")
    cursor.use {
        if (it.extras.getBoolean(Docs.EXTRA_LOADING)) error("Ordner wird noch geladen")
        while (it.moveToNext()) {
            if (it.getString(2) == Docs.Document.MIME_TYPE_DIR) {
                val id = it.getString(0) ?: continue
                result.add(Directory(id,it.getString(1) ?: id))
            }
        }
    }
    return result.sortedBy { it.name.lowercase() }
}

@Composable
internal fun SearchLocations(
    sources: List<Source>, disabled: Set<String>, skipped: Set<String>, running: Boolean,
    choose: (String,String) -> Unit, add: () -> Unit, toggleRoot: (String) -> Unit,
    toggleDirectory: (String) -> Unit, manage: () -> Unit
) {
    var expanded by remember { mutableStateOf(sources.isEmpty()) }
    var browsing by remember { mutableStateOf<Source?>(null) }
    val count = sources.count { it.uri !in disabled }
    Column(Modifier.fillMaxWidth()) {
        TextButton(onClick={ expanded = !expanded },modifier=Modifier.fillMaxWidth()) {
            Text("Suchorte · $count aktiv" + if (expanded) "  ▴" else "  ▾")
        }
        if (expanded) {
            defaultLocations.forEach { (label,dir) ->
                if (sources.none { it.slot == label && !it.single }) {
                    OutlinedButton(onClick={ choose(label,dir) },enabled=!running,modifier=Modifier.fillMaxWidth()) {
                        Text("$label freigeben")
                    }
                }
            }
            sources.forEach { source ->
                val enabled = source.uri !in disabled
                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                    Checkbox(enabled,{ toggleRoot(source.uri) },enabled=!running)
                    Text(listOf(source.slot,source.name).filter { it.isNotBlank() }.distinct().joinToString(" · "),
                        Modifier.weight(1f))
                    if (!source.single) TextButton(enabled=!running && enabled,onClick={ browsing=source }) {
                        Text("Unterordner")
                    }
                }
            }
            Text("Neue Unterordner werden automatisch mitgesucht. Abgewählte Ordner werden übersprungen.",
                style=MaterialTheme.typography.bodySmall)
            TextButton(enabled=!running,onClick=add) { Text("+ Ordner hinzufügen") }
            TextButton(onClick=manage) { Text("Freigaben und einzelne Downloads") }
        }
    }
    browsing?.let { source ->
        DirectoryPicker(source,skipped,toggleDirectory) { browsing=null }
    }
}

@Composable
private fun DirectoryPicker(source: Source, skipped: Set<String>, toggle: (String)->Unit, close: ()->Unit) {
    val resolver = LocalContext.current.contentResolver
    val tree = remember(source) { Uri.parse(source.uri) }
    var path by remember(tree) { mutableStateOf(listOf(Directory(Docs.getTreeDocumentId(tree),source.name))) }
    val parent = path.last()
    var folders by remember(parent) { mutableStateOf<List<Directory>?>(null) }
    var error by remember(parent) { mutableStateOf<String?>(null) }
    LaunchedEffect(parent) {
        try {
            folders = withContext(Dispatchers.IO) { readDirectories(resolver,tree,parent.id) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            error = "Unterordner nicht lesbar. Bitte Freigabe prüfen."
        }
    }
    AlertDialog(onDismissRequest=close,title={ Text(path.joinToString("/") { it.name }) },text={
        val entries = folders
        when {
            error != null -> Text(error.orEmpty())
            entries == null -> CircularProgressIndicator()
            entries.isEmpty() -> Text("Keine weiteren Unterordner")
            else -> LazyColumn(Modifier.heightIn(max=360.dp)) {
                items(entries,key={it.id}) { child ->
                    val key = directoryKey(tree,child.id)
                    val included = key !in skipped
                    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
                        Checkbox(included,{ toggle(key) })
                        Text(child.name,Modifier.weight(1f).clickable(enabled=included) { path=path+child }.padding(8.dp))
                        TextButton(enabled=included,onClick={path=path+child}) { Text("Öffnen") }
                    }
                }
            }
        }
    },confirmButton={TextButton(onClick=close) { Text("Fertig") }},
        dismissButton={if(path.size>1) TextButton(onClick={path=path.dropLast(1)}) { Text("Zurück") }})
}