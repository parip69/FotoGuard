package de.parip69.fotoguard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DuplicateMenu(file: FileItem, group: DuplicateGroup, protection: Protection, analysis: Analysis,
                  change: (Protection)->Unit, folder: ()->Unit, dismiss: ()->Unit) {
    var name by remember(file) { mutableStateOf(protection.sender(file)) }
    val sender = protection.sender(file)
    ModalBottomSheet(onDismissRequest=dismiss, sheetState=rememberModalBottomSheetState(skipPartiallyExpanded=true)) {
        Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal=20.dp).padding(bottom=24.dp)) {
            Text(file.name,style=MaterialTheme.typography.titleLarge)
            Text(file.path)
            Text("Kategorie · ${file.category}")
            analysis.reasons[file]?.let { Text("Geschützt durch $it",color=MaterialTheme.colorScheme.secondary) }
            val keys = linkedMapOf("Datei|${file.identity}" to "Diese Datei", "Kategorie|${file.category}" to "Alle · ${file.category}")
            if (sender.isNotEmpty()) keys["Absender|$sender"] = "Absender · $sender"
            keys.forEach { (key,title) ->
                val locked = key in protection.locks
                OutlinedButton(onClick={change(protection.toggle(key))},modifier=Modifier.fillMaxWidth()) {
                    Text(title + if (locked) " · Schutz entfernen" else " schützen")
                }
            }
            HorizontalDivider()
            Text("Von der Auswahl ausschließen",style=MaterialTheme.typography.titleMedium)
            Text("Alle Treffer bleiben sichtbar. Ausgeschlossene Kopien zählen nicht als Sicherung.")
            file.messenger?.let { keys["Messenger|$it"] = "Ordner von $it" }
            keys.forEach { (key,title) ->
                Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
                    Checkbox(key in protection.exclusions, { change(protection.toggleExclusion(key)) })
                    Text(title)
                }
            }
            TextButton(onClick=folder) { Text("Ordner ausschließen oder schützen") }
            OutlinedTextField(name,{name=it},singleLine=true,label={Text("Absender manuell zuordnen")},modifier=Modifier.fillMaxWidth())
            TextButton(enabled=name.trim()!=sender && "Absender|$sender" !in protection.locks,onClick={
                val mapping = if (name.isBlank()) protection.senders-file.identity else protection.senders+(file.identity to name.trim())
                change(protection.copy(senders=mapping))
            }) { Text(if(name.isBlank()) "Zuordnung entfernen" else "Zuordnung speichern") }
            if ("Absender|$sender" in protection.locks) Text("Zum Ändern der Zuordnung zuerst den Absenderschutz entfernen.")
            if (file in analysis.allowed) {
                val checked = file in analysis.chosen
                Button(onClick={change(protection.select(setOf(file.identity),!checked))}) {
                    Text(if (checked) "Vormerkung entfernen" else "Zur Löschprüfung vormerken")
                }
            } else if (file in analysis.excluded) Text("Ausgeschlossen · ${analysis.excluded[file]}")
            else if (file !in analysis.reasons) Text("Gesperrt · Geschützte Vergleichskopie, Suchfehler und Messenger-Regeln prüfen.")
            val ids = group.files.filter { it in analysis.allowed }.map { it.identity }.toSet()
            if (ids.isNotEmpty()) TextButton(onClick={change(protection.select(ids,true))}) { Text("Zulässige Kopien dieser Gruppe vormerken") }
            Text("Alle Fundorte",style=MaterialTheme.typography.titleMedium)
            group.files.forEach { Text(it.path) }
            TextButton(onClick=dismiss) { Text("Fertig") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewSheet(report: Report, analysis: Analysis, dismiss: ()->Unit) {
    ModalBottomSheet(onDismissRequest=dismiss) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
            Text("Löschvorschau",style=MaterialTheme.typography.headlineSmall)
            Text("${analysis.chosen.size} Dateien · ${bytes(analysis.chosen.sumOf { it.size })}")
            Text("Analysemodus · Die endgültige Löschung ist gesperrt.")
            for (group in report.groups) {
                val selected = group.files.filter { it in analysis.chosen }
                if (selected.isEmpty()) continue
                HorizontalDivider(Modifier.padding(vertical=10.dp))
                selected.forEach { Text("Vorgemerkt · ${it.category} · ${it.path}") }
                group.files.filter { it in analysis.reasons && it !in analysis.excluded }.forEach { Text("Geschützt · ${it.path}",color=MaterialTheme.colorScheme.secondary) }
            }
            Button(onClick=dismiss) { Text("Auswahl überprüfen") }
        }
    }
}
