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
import androidx.compose.ui.res.painterResource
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
    (0 until a.length()).map { i -> a.getJSONObject(i).let { Source(it.getString("uri"),it.getString("name"),Rule.valueOf(it.getString("rule")),it.optString("slot"),it.optBoolean("single")) } }
}.getOrDefault(emptyList())
private fun readRules(c:Context):Map<String,Rule> = runCatching {
    val j = JSONObject(c.getSharedPreferences("fotoguard",0).getString("rules","{}") ?: "{}")
    j.keys().asSequence().associateWith { Rule.valueOf(j.getString(it)) }
}.getOrDefault(emptyMap())
private fun save(c:Context,s:List<Source>,r:Map<String,Rule>){
    val a = JSONArray()
    s.forEach { a.put(JSONObject().put("uri",it.uri).put("name",it.name).put("rule",it.rule.name).put("slot",it.slot).put("single",it.single)) }
    val j = JSONObject()
    r.forEach { (k,v) -> j.put(k,v.name) }
    c.getSharedPreferences("fotoguard",0).edit().putString("sources",a.toString()).putString("rules",j.toString()).apply()
}
internal fun bytes(n:Long):String = if(n>=1073741824) "%.2f GB".format(n/1073741824.0) else if(n>=1048576) "%.1f MB".format(n/1048576.0) else "$n B"
@OptIn(ExperimentalMaterial3Api::class,ExperimentalFoundationApi::class)
@Composable
fun FotoGuard(){
    val c = LocalContext.current
    val pref = remember { c.getSharedPreferences("fotoguard",0) }
    var mode by remember { mutableStateOf(pref.getString("theme","System") ?: "System") }
    val dark = when(mode) { "Dunkel" -> true; "Hell" -> false; else -> isSystemInDarkTheme() }
    val accentBlue = if(dark) sky else Color(0xFF007EAE)
    val scheme = if(dark) darkColorScheme(primary=sky,onPrimary=midnight,background=Color(0xFF031522),surface=Color(0xFF08283C),surfaceVariant=steel,onSurface=Color(0xFFE7F2FF),onBackground=Color(0xFFE7F2FF),secondary=mint,tertiary=clay,error=red)
        else lightColorScheme(primary=Color(0xFF315B8D),onPrimary=Color.White,background=Color(0xFFE2F3FD),surface=Color(0xFFD6EBFA),surfaceVariant=Color(0xFFC8E3F4),onSurface=midnight,onBackground=midnight,secondary=Color(0xFF376E60),tertiary=Color(0xFFA94E49))
    var sources by remember { mutableStateOf(readSources(c)) }
    var rules by remember { mutableStateOf(readRules(c)) }
    var report by remember { mutableStateOf<Report?>(null) }
    var screen by remember { mutableStateOf("Start") }
    var status by remember { mutableStateOf("Bereit zur Analyse") }
    var running by remember { mutableStateOf(false) }
    var lastScan by remember { mutableLongStateOf(pref.getLong("lastScan",0L)) }
    var job by remember { mutableStateOf<Job?>(null) }
    var ruleTarget by remember { mutableStateOf<FileItem?>(null) }
    var filter by remember { mutableStateOf("Alle") }
    var search by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    var slot by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf("") }
    var menu by remember { mutableStateOf<FileItem?>(null) }
    var paused by remember { mutableStateOf(false) }
    var review by remember { mutableStateOf(false) }
    var protection by remember { mutableStateOf(Protection.read(pref)) }
    fun change(value: Protection) {
        protection = value
        value.saveTo(pref)
    }
    var disabled by remember { mutableStateOf(pref.getStringSet("disabledLocations",emptySet()).orEmpty()) }
    var skipped by remember { mutableStateOf(pref.getStringSet("skippedDirectories",emptySet()).orEmpty()) }
    val active = sources.filterNot { it.uri in disabled }
    fun setScope(off: Set<String>, ignored: Set<String>) {
        disabled = off
        skipped = ignored
        pref.edit().putStringSet("disabledLocations",off).putStringSet("skippedDirectories",ignored).apply()
        report = null
        status = "Suchorte geändert"
    }
    fun grant(uri: Uri, single: Boolean) {
        c.contentResolver.takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION)
        if (sources.any { it.uri == uri.toString() }) {
            setScope(disabled-uri.toString(), skipped)
            return
        }
        if (uri.toString() in disabled) setScope(disabled-uri.toString(), skipped)
        val doc = if (single) DocumentFile.fromSingleUri(c,uri) else DocumentFile.fromTreeUri(c,uri)
        val name = doc?.name ?: uri.lastPathSegment ?: "Ordner"
        val id = if (single) "" else android.provider.DocumentsContract.getTreeDocumentId(uri).substringAfter(':')
        val location = when (id) {
            "DCIM","Pictures" -> "Fotos"
            "Download" -> "Downloads"
            "Documents" -> "Dokumente"
            else -> slot
        }
        sources = sources + Source(uri.toString(),name,slot=location,single=single)
        report = null
        save(c,sources,rules)
        status = "Freigabe hinzugefügt"
    }
    val files = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        try { uris.forEach { grant(it,true) } }
        catch(e:Exception) { status="Zugriff fehlgeschlagen: ${e.message}" }
    }
    val open = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()){ uri ->
        if(uri != null) {
            try {
                grant(uri,false)
            } catch(e:Exception){ status="Zugriff fehlgeschlagen: ${e.message}" }
        }
    }
    var category by remember { mutableStateOf("") }
    var senderFilter by remember { mutableStateOf("") }
    fun startSearch(automatic: Boolean = false) {
        if (running || active.isEmpty()) return
        running=true
        paused=false
        report=null
        status="Scanne…"
        val ignored = skipped
        job=scope.launch {
            try {
                report=Scanner(c).scan(active,ignored,{while(paused) delay(150)}) { status=it }
                if (!automatic && screen != "Einstellungen") screen="Ergebnisse"
                filter="Alle"
                search=""
                category=""
                senderFilter=""
                status="Suche abgeschlossen"
                lastScan=System.currentTimeMillis()
                pref.edit().putLong("lastScan",lastScan).apply()
            } catch(e:CancellationException) {
                status="Suche abgebrochen"
                throw e
            } catch(e:Exception) {
                status="Fehler: ${e.message}"
            } finally { running=false }
        }
    }
    LaunchedEffect(Unit) {
        if (active.isNotEmpty()) startSearch(automatic=true)
    }
    val r = report
    fun choose(label: String, directory: String) {
        slot = label
        val initial = android.provider.DocumentsContract.buildDocumentUri("com.android.externalstorage.documents","primary:$directory")
        open.launch(initial)
    }
    val analysis = remember(r,sources,rules,protection) { analyze(r,sources,rules,protection) }
    val selected = analysis.chosen
    val potential = remember(selected) { selected.sumOf { it.size } }
    val all = remember(r) { r?.groups.orEmpty().flatMap { it.files } }
    val visible = remember(all,filter,search,analysis,category,senderFilter,protection) {
        all.filter { f ->
            f.path.contains(search,true) && (category.isEmpty() || category==f.category) &&
            (senderFilter.isEmpty() || protection.sender(f)==senderFilter) &&
            when(filter) {
                "Vorauswahl" -> f in selected
                "Geschützt" -> f in analysis.reasons
                "Ausgeschlossen" -> f in analysis.excluded
                "Zulässig" -> f in analysis.allowed
                "Offen" -> f !in analysis.excluded && f !in selected && f !in analysis.reasons
                else -> true
            }
        }.toSet()
    }
    SideEffect {
        (c as? android.app.Activity)?.window?.let { window ->
            androidx.core.view.WindowCompat.getInsetsController(window,window.decorView).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    MaterialTheme(colorScheme=scheme){
        Scaffold(
            topBar = { TopAppBar(colors=TopAppBarDefaults.topAppBarColors(containerColor=scheme.background), title={ Row(verticalAlignment=Alignment.CenterVertically){ if(screen=="Ergebnisse") { TextButton(onClick={screen="Start"}){Text("←",fontSize=24.sp)}; Text("Duplikate",fontWeight=FontWeight.Bold) } else { Image(painterResource(R.drawable.dupli_foreground),null,Modifier.size(42.dp)); Text(if(screen=="Start") "DupliManager" else screen,fontWeight=FontWeight.Bold) } } },actions={IconButton(onClick={screen="Einstellungen"}){MasterGlyph("settings",scheme.onSurface)}}) },
            bottomBar = { NavigationBar(containerColor=scheme.surface) { listOf("Start" to "home","Ergebnisse" to "search","Ordner" to "folder","Einstellungen" to "settings").forEach { (label,icon) -> NavigationBarItem(selected=screen==label,onClick={screen=label},icon={MasterGlyph(icon,if(screen==label) midnight else scheme.onSurface)},label={Text(label,fontSize=11.sp)},colors=NavigationBarItemDefaults.colors(indicatorColor=sky)) } } }
        ){ inner ->
            LazyColumn(Modifier.fillMaxSize().padding(inner).padding(horizontal=16.dp),verticalArrangement=Arrangement.spacedBy(12.dp),contentPadding=PaddingValues(vertical=12.dp)){
                when(screen){
                    "Start" -> {
                        item {
                            MasterPanel(Modifier.fillMaxWidth()) {
                                Text("Speicherübersicht",fontSize=21.sp,fontWeight=FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(14.dp)) {
                                    StorageRing(bytes(potential),if(r==null||r.count==0) 0f else selected.size.toFloat()/r.count)
                                    Box(Modifier.height(110.dp).width(1.dp).background(scheme.primary.copy(alpha=0.35f)))
                                    Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) { MasterGlyph("image",scheme.onSurface); Column { Text("${r?.count ?: 0}",fontWeight=FontWeight.Bold,fontSize=19.sp); Text("Dateien",fontSize=14.sp) } }
                                        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(8.dp)) { MasterGlyph("duplicate",scheme.onSurface); Column { Text(bytes(potential),fontWeight=FontWeight.Bold,fontSize=17.sp); Text("Vorauswahl",fontSize=13.sp) } }
                                    }
                                }
                                SearchLocations(sources,disabled,skipped,running,::choose,
                                    add={slot="";open.launch(null)},
                                    toggleRoot={ key ->
                                        setScope(if(key in disabled) disabled-key else disabled+key,skipped)
                                    },
                                    toggleDirectory={ key ->
                                        setScope(disabled,if(key in skipped) skipped-key else skipped+key)
                                    },
                                    manage={screen="Ordner"})
                                if (r != null) {
                                    TextButton(onClick={screen="Ergebnisse"}) {
                                        Text("${bytes(r.bytes)} durchsucht · ${all.size} Treffer anzeigen")
                                    }
                                    if (r.errors.isNotEmpty()) Text("Suche unvollständig · Details in Ergebnisse",color=scheme.error)
                                }
                            }
                        }
                        item {
                            SearchButton(enabled=active.isNotEmpty() && !running,onClick={startSearch()})
                        }
                        item { Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){ Text(if(lastScan==0L) "Letzte Suche: noch keine" else "Letzte Suche: ${java.text.DateFormat.getDateInstance().format(java.util.Date(lastScan))}",fontSize=13.sp); if(status!="Bereit zur Analyse" && status!="Suche abgeschlossen") Text(status,fontSize=13.sp); if(running){LinearProgressIndicator(Modifier.fillMaxWidth());TextButton(onClick={paused=!paused}){Text(if(paused) "Fortsetzen" else "Pause")};TextButton(onClick={job?.cancel()}){Text("Abbrechen")}} } }
                        item {
                            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                Tile("Duplikate",r?.groups?.size?.toString()?:"0","duplicate",accentBlue,Modifier.weight(1f)){screen="Ergebnisse"}
                                Tile("Ähnliche Bilder","Geplant","image",accentBlue,Modifier.weight(1f)){screen="Ergebnisse"}
                            }
                        }
                        item {
                            Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
                                Tile("KI-Vorschläge","Geplant","ai",scheme.tertiary,Modifier.weight(1f)){screen="Einstellungen"}
                                Tile("Geschützte Ordner",(sources.count{it.rule==Rule.PROTECT}+rules.count{it.value==Rule.PROTECT}).toString(),"protect",scheme.secondary,Modifier.weight(1f)){screen="Ordner"}
                            }
                        }
                        item {
                            MasterPanel(Modifier.fillMaxWidth()) {
                                Text("Ordnerregeln",fontSize=20.sp,fontWeight=FontWeight.Bold)
                                if(sources.isEmpty()) TextButton(onClick={screen="Ordner"}){Text("Ordner hinzufügen")}
                                sources.forEach { source ->
                                    HorizontalDivider(Modifier.padding(vertical=8.dp))
                                    Row(Modifier.fillMaxWidth().clickable{screen="Ordner"},verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                                        MasterGlyph(if(source.rule==Rule.PROTECT) "protect" else "duplicate",if(source.rule==Rule.PROTECT) scheme.secondary else scheme.tertiary)
                                        Column(Modifier.weight(1f)){Text(source.name,fontWeight=FontWeight.Bold);Text(source.rule.label,fontSize=12.sp)}
                                        Text("›",fontSize=26.sp)
                                    }
                                }
                            }
                        }
                    }
                    "Ordner" -> {
                        item { Text("Ordnerregeln",style=MaterialTheme.typography.headlineSmall);Text("Wähle die freigegebenen Ordner. Alle Zugriffe sind lesend.") }
                        item {
                            MasterPanel(Modifier.fillMaxWidth()) {
                                Text("Standardorte · mit Unterordnern",fontWeight=FontWeight.Bold)
                                Text("Die Speicherübersicht legt fest, welche Freigaben durchsucht werden. Ausschlüsse gelten erst für die Auswahl.")
                                defaultLocations.forEach { (label,dir) ->
                                    OutlinedButton(enabled=!running,onClick={choose(label,dir)},modifier=Modifier.fillMaxWidth()) {
                                        Text("$label · " + sources.filter { it.slot==label }.joinToString { it.name }.ifEmpty { "freigeben" })
                                    }
                                }
                                TextButton(enabled=!running,onClick={choose("Fotos","Pictures")}) { Text("Bilder ergänzen · Pictures") }
                                Text("Ist Downloads gesperrt, wähle Unterordner oder einzelne Dateien.")
                                TextButton(enabled=!running,onClick={slot="Downloads";files.launch(arrayOf("*/*"))}) { Text("Dateien auswählen") }
                                Button(enabled=!running,onClick={slot="";open.launch(null)}) { Text("+ Weiteren Ordner hinzufügen") }
                                if (status.startsWith("Zugriff")) Text(status,color=scheme.error)
                            }
                        }
                        item { SearchButton(enabled=active.isNotEmpty() && !running,onClick={startSearch()}) }
                        items(sources){s ->
                            Card(Modifier.fillMaxWidth()){Column(Modifier.padding(16.dp)){Text(s.name,fontWeight=FontWeight.Bold)
                                Row(verticalAlignment=Alignment.CenterVertically) {
                                    Checkbox(s.uri !in disabled,{ checked ->
                                        setScope(if(checked) disabled-s.uri else disabled+s.uri,skipped)
                                    },enabled=!running)
                                    Text("Durchsuchen")
                                }
                                Text(s.uri,fontSize=12.sp)
                                RulePicker(s.rule,enabled=!running){new->sources=sources.map{if(it.uri==s.uri)it.copy(rule=new)else it};save(c,sources,rules)}
                                TextButton(enabled=!running,onClick={sources=sources.filterNot{it.uri==s.uri};rules=rules.filterKeys{!it.startsWith(s.uri+"|")};report=null;save(c,sources,rules)}){Text("Aus Liste entfernen")}
                            }}
                        }
                        items(rules.entries.toList()){entry -> Card(Modifier.fillMaxWidth()){Column(Modifier.padding(12.dp)){Text(entry.key.substringAfter("|"));Text(entry.value.label);TextButton(enabled=!running,onClick={rules=rules-entry.key;save(c,sources,rules)}){Text("Regel entfernen")}}} }
                    }
                    "Ergebnisse" -> {
                        item { Text("Nur bestätigte Treffer • Analysemodus",fontSize=13.sp) }
                        item { OutlinedTextField(search,{search=it},label={Text("Dateiname oder Pfad")},modifier=Modifier.fillMaxWidth(),singleLine=true) }
                        item { Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)){listOf("Alle","Zulässig","Vorauswahl","Geschützt","Ausgeschlossen","Offen").forEach{f->FilterChip(selected=filter==f,onClick={filter=f},label={Text(f,fontSize=11.sp)})}} }
                        item {
                            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                all.map { it.category }.distinct().forEach { label ->
                                    FilterChip(category==label,{category=if(category==label) "" else label},{Text(label)})
                                }
                            }
                            Row(Modifier.horizontalScroll(rememberScrollState()),horizontalArrangement=Arrangement.spacedBy(6.dp)) {
                                (all.map { protection.sender(it) } + senderFilter).filter { it.isNotBlank() }.distinct().forEach { name ->
                                    FilterChip(senderFilter==name,{senderFilter=if(senderFilter==name) "" else name},{Text("Von $name")})
                                }
                            }
                            val eligible = visible.intersect(analysis.allowed).map { it.identity }.toSet()
                            Text("${visible.size} von ${all.size} Treffern · ${bytes(r?.bytes ?: 0L)} durchsucht")
                            Row(Modifier.horizontalScroll(rememberScrollState())) {
                                TextButton(enabled=eligible.isNotEmpty(),onClick={change(protection.select(eligible,true))}) { Text("Sichtbare vormerken") }
                                TextButton(enabled=selected.isNotEmpty(),onClick={change(protection.select(selected.map { it.identity }.toSet(),false))}) { Text("Alle abwählen") }
                                Button(enabled=selected.isNotEmpty(),onClick={review=true}) { Text("Löschvorschau") }
                            }
                        }
                        item { Text("${selected.size} vorausgewählte Dateien • ${bytes(potential)}") }
                        if(r==null) item { Text(if(running) status else "Noch kein Suchergebnis. Starte zuerst eine Suche.") }
                        if(r!=null && all.isEmpty()) item { Text(if(r.errors.isEmpty()) "Keine exakten Duplikate gefunden." else "Keine bestätigten Treffer im erfassten Teil.") }
                        if(r!=null && r.errors.isNotEmpty()) item { Card{Column(Modifier.padding(12.dp)){Text("Scan unvollständig – Vorauswahl gesperrt",color=scheme.error);r.errors.take(10).forEach{Text(it,fontSize=12.sp)}}} }
                        items(r?.groups ?: emptyList()){ group ->
                            val subset=group.files.filter { it in visible }
                            if(subset.isNotEmpty()) Card(Modifier.fillMaxWidth()){
                                Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
                                    Text("${group.files.size} bestätigte Dateien",fontWeight=FontWeight.Bold);Text("SHA-256: ${group.hash.take(16)}…",fontSize=11.sp)
                                    subset.forEach{f->
                                        HorizontalDivider()
                                        val reason=analysis.reasons[f]
                                        val badge=if(reason!=null) scheme.secondary else if(f in selected) scheme.tertiary else scheme.primary
                                        Row(Modifier.fillMaxWidth().combinedClickable(onClick={menu=f},onLongClick={ruleTarget=f}),horizontalArrangement=Arrangement.spacedBy(12.dp),verticalAlignment=Alignment.CenterVertically){
                                            FileThumbnail(f)
                                            Column(Modifier.weight(1f),verticalArrangement=Arrangement.spacedBy(3.dp)){
                                                Text(f.path.substringBeforeLast("/"),fontWeight=FontWeight.Bold,fontSize=14.sp)
                                                Text(f.name,fontSize=13.sp)
                                                Text(bytes(f.size),fontSize=12.sp)
                                                protection.sender(f).takeIf { it.isNotBlank() }?.let { Text("Von $it",fontSize=12.sp) }
                                                Surface(color=badge.copy(alpha=0.22f),shape=RoundedCornerShape(14.dp)){
                                                    Text(if(f in selected) "Vorauswahl" else if(reason!=null) "Geschützt · $reason" else if(f in analysis.excluded) "Ausgeschlossen · ${analysis.excluded[f]}" else "Manuell prüfen",color=scheme.onSurface,fontSize=12.sp,modifier=Modifier.padding(horizontal=9.dp,vertical=5.dp))
                                                }
                                            }
                                            IconButton(onClick={menu=f}) { Text("⋮",fontSize=23.sp) }
                                        }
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
        menu?.let { file ->
            r?.groups?.firstOrNull { file in it.files }?.let { group ->
                DuplicateMenu(file,group,protection,analysis,::change,{menu=null;ruleTarget=file},{menu=null})
            }
        }
        if (review && r!=null) ReviewSheet(r,analysis) { review=false }
        ruleTarget?.let{ f ->
            ModalBottomSheet(onDismissRequest={ruleTarget=null},containerColor=scheme.surface){
                Column(Modifier.padding(20.dp).padding(bottom=24.dp)){
                    Text("Ordnerregel",style=MaterialTheme.typography.titleLarge)
                    Text(f.path.substringBeforeLast("/"))
                    Text("Gilt für diesen Ordner samt Unterordnern.",fontSize=12.sp)
                    if (f.folder in rules) TextButton(onClick={rules=rules-f.folder;save(c,sources,rules);ruleTarget=null}) { Text("Regel entfernen") }
                    RulePicker(ruleFor(f,sources,rules),enabled=!running){new -> rules=rules+(f.folder to new);save(c,sources,rules);ruleTarget=null}
                }
            }
        }
    }
}
@Composable private fun Tile(title:String,value:String,icon:String,accent:Color,modifier:Modifier,onClick:()->Unit){
    MasterPanel(modifier.heightIn(min=86.dp).clickable(onClick=onClick),accent){
        Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
            MasterGlyph(icon,accent)
            Column(Modifier.weight(1f)){Text(title,fontSize=13.sp,fontWeight=FontWeight.Medium);Text(value,fontWeight=FontWeight.Bold,fontSize=20.sp)}
            Text("›",fontSize=23.sp)
        }
    }
}
@Composable private fun RulePicker(rule:Rule,enabled:Boolean,onChange:(Rule)->Unit){
    Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
        Rule.entries.forEach { option ->
            val color = when(option){ Rule.PROTECT -> MaterialTheme.colorScheme.secondary; Rule.DUPLICATES -> MaterialTheme.colorScheme.tertiary; else -> MaterialTheme.colorScheme.primary }
            val description = when(option){ Rule.PROTECT -> "Immer behalten, auch bei Duplikaten"; Rule.DUPLICATES -> "Exakte Duplikate vorauswählen"; Rule.REVIEW -> "Dateien in diesem Ordner prüfen"; Rule.EXCLUDE -> "Mit Unterordnern von der Auswahl ausschließen" }
            MasterPanel(Modifier.fillMaxWidth().clickable(enabled=enabled){onChange(option)},color){
                Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(9.dp)){
                    MasterGlyph(when(option){Rule.PROTECT -> "protect"; Rule.DUPLICATES -> "duplicate"; else -> "search"},color)
                    Column(Modifier.weight(1f)){Text(option.label,fontWeight=FontWeight.Bold);Text(description,fontSize=12.sp)}
                    RadioButton(selected=rule==option,onClick={onChange(option)},enabled=enabled)
                }
            }
        }
    }
}
