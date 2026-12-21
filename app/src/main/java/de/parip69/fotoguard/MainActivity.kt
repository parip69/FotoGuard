package de.parip69.fotoguard

import android.os.Bundle
import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject

private val midnight = Color(0xFF091526)
private val navy = Color(0xFF10243C)
private val steel = Color(0xFF1C3654)
private val sky = Color(0xFF83C9F0)
private val mint = Color(0xFFA7E6CE)
private val clay = Color(0xFFE3A094)
private val red = Color(0xFFFF5364)
private val ice = Color(0xFFB5E4F9)
private val light = Color(0xFFF2F5FA)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState:Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { FotoGuard() }
    }
}
private fun readSources(c:Context):List<Source> = runCatching {
    val a = JSONArray(c.getSharedPreferences("fotoguard",0).getString("sources","[]"))
    (0 until a.length()).map { i -> a.getJSONObject(i).let { Source(it.getString("uri"),it.getString("name"),Rule.valueOf(it.getString("rule"))) } }
}.getOrDefault(emptyList())
private fun readRules(c:Context):Map<String,Rule> = runCatching {
    val j = JSONObject(c.getSharedPreferences("fotoguard",0).getString("rules","{}"))
    j.keys().asSequence().associateWith { Rule.valueOf(j.getString(it)) }
}.getOrDefault(emptyMap())
private fun save(c:Context,s:List<Source>,r:Map<String,Rule>){
    val a = JSONArray()
    s.forEach { a.put(JSONObject().put("uri",it.uri).put("name",it.name).put("rule",it.rule.name)) }
    val j = JSONObject()
    r.forEach { (k,v) -> j.put(k,v.name) }
    c.getSharedPreferences("fotoguard",0).edit().putString("sources",a.toString()).putString("rules",j.toString()).apply()
}
private fun bytes(n:Long):String = if(n>=1073741824) "%.2f GB".format(n/1073741824.0) else if(n>=1048576) "%.1f MB".format(n/1048576.0) else "$n B"
@OptIn(ExperimentalMaterial3Api::class,ExperimentalFoundationApi::class)
@Composable
fun FotoGuard(){
    val c = LocalContext.current
    val pref = remember { c.getSharedPreferences("fotoguard",0) }
    var mode by remember { mutableStateOf(pref.getString("theme","System") ?: "System") }
    val dark = when(mode) { "Dunkel" -> true; "Hell" -> false; else -> isSystemInDarkTheme() }
    val scheme = if(dark) darkColorScheme(primary=sky,onPrimary=midnight,background=midnight,surface=navy,surfaceVariant=steel,onSurface=Color(0xFFE7F2FF),onBackground=Color(0xFFE7F2FF),secondary=mint,tertiary=clay,error=red)
        else lightColorScheme(primary=Color(0xFF315B8D),onPrimary=Color.White,background=light,surface=Color.White,surfaceVariant=Color(0xFFDCEBF7),onSurface=midnight,onBackground=midnight,secondary=Color(0xFF376E60),tertiary=Color(0xFFA94E49))
    var sources by remember { mutableStateOf(readSources(c)) }
    var rules by remember { mutableStateOf(readRules(c)) }
    var report by remember { mutableStateOf<Report?>(null) }
    var screen by remember { mutableStateOf("Start") }
    var status by remember { mutableStateOf("Bereit zur Analyse") }
    var running by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var ruleTarget by remember { mutableStateOf<FileItem?>(null) }
    var filter by remember { mutableStateOf("Alle") }
    var search by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){ uri ->
        if(uri != null) {
            try {
                c.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)
                val name = DocumentFile.fromTreeUri(c,uri)?.name ?: uri.lastPathSegment ?: "Ordner"
                if(sources.none{it.uri==uri.toString()}) {
                    sources = sources + Source(uri.toString(),name)
                    report=null
                    save(c,sources,rules)
                }
                status="Ordner hinzugefügt"
            } catch(e:Exception){ status="Zugriff fehlgeschlagen: ${e.message}" }
        }
    }
    val r = report
    val canPreview = r != null && r.errors.isEmpty()
    val selected = if(canPreview) r!!.groups.flatMap{candidates(it,sources,rules)} else emptyList()
    MaterialTheme(colorScheme=scheme){
        Scaffold(
            topBar = { TopAppBar(title={ Row(verticalAlignment=Alignment.CenterVertically){ Text("◈",color=scheme.primary,fontSize=28.sp); Spacer(Modifier.width(10.dp)); Text("DupliManager",fontWeight=FontWeight.Bold); Text("  •",color=red) } },actions={TextButton(onClick={screen="Einstellungen"}){Text("⚙")}}) },
            bottomBar = { NavigationBar { listOf("Start" to "⌂","Ergebnisse" to "▤","Ordner" to "□","Einstellungen" to "⚙").forEach { (label,icon) -> NavigationBarItem(selected=screen==label,onClick={screen=label},icon={Text(icon,fontSize=23.sp)},label={Text(label,fontSize=11.sp)}) } } }
        ){ inner ->
            LazyColumn(Modifier.fillMaxSize().padding(inner).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(vertical=12.dp)){
                when(screen){
                    "Start" -> {
                        item {
                            Card(Modifier.fillMaxWidth()){
                                Row(Modifier.padding(20.dp),verticalAlignment=Alignment.CenterVertically){
                                    Box(Modifier.size(112.dp),contentAlignment=Alignment.Center){
                                        CircularProgressIndicator(progress={ if(r==null||r.count==0) 0f else selected.size.toFloat()/r.count },modifier=Modifier.fillMaxSize(),strokeWidth=10.dp,trackColor=scheme.surfaceVariant)
                                        Column(horizontalAlignment=Alignment.CenterHorizontally){ Text(bytes(selected.sumOf{it.size}),fontWeight=FontWeight.Bold); Text("Potenzial",fontSize=12.sp) }
                                    }
                                    Spacer(Modifier.width(18.dp))
                                    Column { Text("Speicherübersicht",fontWeight=FontWeight.Bold); Text("${r?.count ?: 0} Dateien"); Text("Nur Analyse • keine Löschung",fontSize=12.sp) }
                                }
                            }
                        }
                        item {
                            Button(onClick={
                                if(sources.isEmpty()){screen="Ordner";open.launch(null)}
                                else {
                                    running=true; report=null; status="Scanne…"
                                    val snapshot=sources; val ruleSnapshot=rules
                                    job=scope.launch {
                                        try { report=Scanner(c).scan(snapshot,ruleSnapshot){status=it};status="Suche abgeschlossen" }
                                        catch(e:CancellationException){status="Suche abgebrochen";throw e}
                                        catch(e:Exception){status="Fehler: ${e.message}"}
                                        finally {running=false}
                                    }
                                }
                            },enabled=!running,modifier=Modifier.fillMaxWidth().height(54.dp),shape=RoundedCornerShape(14.dp)){Text("⌕   Suche starten",fontSize=18.sp,fontWeight=FontWeight.Bold)}
                        }
                        item { Text(status,fontSize=13.sp); if(running){LinearProgressIndicator(Modifier.fillMaxWidth());TextButton(onClick={job?.cancel()}){Text("Abbrechen")}} }
                        item {
                            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                Tile("Duplikate",r?.groups?.size?.toString()?:"0",Modifier.weight(1f)){screen="Ergebnisse"}
                                Tile("Ähnliche Bilder","Geplant",Modifier.weight(1f)){screen="Ergebnisse"}
                            }
                        }
                        item {
                            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                Tile("KI-Vorschläge","Geplant",Modifier.weight(1f)){screen="Einstellungen"}
                                Tile("Geschützte Ordner",(sources.count{it.rule==Rule.PROTECT}+rules.count{it.value==Rule.PROTECT}).toString(),Modifier.weight(1f)){screen="Ordner"}
                            }
                        }
                        item { Text("Ordnerregeln",style=MaterialTheme.typography.titleLarge) }
                        items(sources){s -> Card(Modifier.fillMaxWidth().clickable{screen="Ordner"}){Column(Modifier.padding(16.dp)){Text(s.name,fontWeight=FontWeight.Bold);Text(s.rule.label)}}}
                    }
                    "Ordner" -> {
                        item { Text("Ordnerregeln",style=MaterialTheme.typography.headlineSmall);Text("Wähle die freigegebenen Ordner. Alle Zugriffe sind lesend.") }
                        item { Button(onClick={open.launch(null)},enabled=!running,modifier=Modifier.fillMaxWidth()){Text("+ Ordner hinzufügen")} }
                        items(sources){s ->
                            Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text(s.name,fontWeight=FontWeight.Bold);Text(s.uri,fontSize=12.sp)
                                RulePicker(s.rule,enabled=!running){new->sources=sources.map{if(it.uri==s.uri)it.copy(rule=new)else it};save(c,sources,rules)}
                                TextButton(enabled=!running,onClick={sources=sources.filterNot{it.uri==s.uri};rules=rules.filterKeys{!it.startsWith(s.uri+"|")};report=null;save(c,sources,rules)}){Text("Aus Liste entfernen")}
                            }}
                        }
                        items(rules.entries.toList()){entry -> Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){Text(entry.key.substringAfter("|"));Text(entry.value.label);TextButton(enabled=!running,onClick={rules=rules-entry.key;save(c,sources,rules)}){Text("Regel entfernen")}}} }
                    }
                    "Ergebnisse" -> {
                        item { Text("Exakte Duplikate",style=MaterialTheme.typography.headlineSmall);Text("Nur bestätigte SHA-256- und Byte-Treffer. Löschung ist deaktiviert.") }
                        item { OutlinedTextField(search,{search=it},label={Text("Dateiname oder Pfad")},modifier=Modifier.fillMaxWidth(),singleLine=true) }
                        item { Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Alle","Vorauswahl","Geschützt").forEach{f->FilterChip(selected=filter==f,onClick={filter=f},label={Text(f,fontSize=11.sp)})}} }
                        item { Text("${selected.size} vorausgewählte Dateien • ${bytes(selected.sumOf{it.size})}") }
                        if(r==null) item {Text("Noch kein Suchergebnis. Starte zuerst einen Scan.")}
                        if(r!=null && r.errors.isNotEmpty()) item { Card{Column(Modifier.padding(12.dp)){Text("Scan unvollständig – Vorauswahl gesperrt",color=scheme.error);r.errors.take(10).forEach{Text(it,fontSize=12.sp)}}} }
                        items(r?.groups ?: emptyList()){ group ->
                            val subset=group.files.filter{f-> f.path.contains(search,true)&&(when(filter){"Vorauswahl"->f in selected;"Geschützt"->ruleFor(f,sources,rules)==Rule.PROTECT;else->true})}
                            if(subset.isNotEmpty()) Card(Modifier.fillMaxWidth()){
                                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                                    Text("${group.files.size} bestätigte Dateien",fontWeight=FontWeight.Bold);Text("SHA-256: ${group.hash.take(16)}…",fontSize=11.sp)
                                    subset.forEach{f->
                                        HorizontalDivider()
                                        Text(f.name,fontWeight=FontWeight.Medium)
                                        Text(f.path,modifier=Modifier.fillMaxWidth().combinedClickable(onClick={ruleTarget=f},onLongClick={ruleTarget=f}),color=scheme.primary,fontSize=13.sp)
                                        Text(bytes(f.size),fontSize=12.sp)
                                        val state=ruleFor(f,sources,rules)
                                        Text(if(f in selected)"Vorauswahl (nur Analyse)" else state.label,color=if(state==Rule.PROTECT) scheme.secondary else if(f in selected)scheme.tertiary else scheme.onSurface)
                                        TextButton(onClick={ruleTarget=f}){Text("Ordnerregel")}
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        item { Text("Einstellungen",style=MaterialTheme.typography.headlineSmall) }
                        item { Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("Erscheinungsbild",fontWeight=FontWeight.Bold); listOf("System","Dunkel","Hell").forEach{ m -> Row(verticalAlignment=Alignment.CenterVertically){RadioButton(mode==m,{mode=m;pref.edit().putString("theme",m).apply()});Text(m)} } }} }
                        item { Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("Sicherheit",fontWeight=FontWeight.Bold);Text("Analysemodus • Keine Löschfunktion");Text("Version ${c.packageManager.getPackageInfo(c.packageName, 0).versionName}")}} }
                        item { UpdateCard() }
                        item { Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text("Weitere Entwicklungsphasen",fontWeight=FontWeight.Bold);Text("Lokale KI, OCR, Audio-Player, Ähnlichkeitssuche, Chat-Import und Absenderregeln sind geplant, noch nicht implementiert.")}} }
                    }
                }
            }
        }
        ruleTarget?.let{ f ->
            ModalBottomSheet(onDismissRequest={ruleTarget=null}){
                Column(Modifier.padding(20.dp).padding(bottom=24.dp)){
                    Text("Ordnerregel",style=MaterialTheme.typography.titleLarge)
                    Text(f.path.substringBeforeLast("/"))
                    Text("Gilt für diesen Ordner samt Unterordnern.",fontSize=12.sp)
                    RulePicker(ruleFor(f,sources,rules),enabled=!running){new -> rules=rules+(f.folder to new);save(c,sources,rules);ruleTarget=null}
                }
            }
        }
    }
}
@Composable private fun Tile(title:String,value:String,modifier:Modifier,onClick:()->Unit){
    Card(modifier.clickable(onClick=onClick)){Column(Modifier.padding(16.dp)){Text(title,fontSize=13.sp);Text(value,fontWeight=FontWeight.Bold,fontSize=22.sp)}}
}
@Composable private fun RulePicker(rule:Rule,enabled:Boolean,onChange:(Rule)->Unit){
    Column { Rule.entries.forEach{option ->
        Row(verticalAlignment=Alignment.CenterVertically,modifier=Modifier.fillMaxWidth().clickable(enabled=enabled){onChange(option)}){
            RadioButton(selected=rule==option,onClick={onChange(option)},enabled=enabled);Text(option.label,fontSize=14.sp)
        }
    } }
}
