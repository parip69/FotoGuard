package de.parip69.fotoguard

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

@Composable
fun UpdateCard() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var status by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var download by remember { mutableStateOf<String?>(null) }
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text("App-Updates")
            TextButton(enabled = !busy, onClick = {
                busy = true
                download = null
                scope.launch {
                    try {
                        val release = withContext(Dispatchers.IO) {
                            val connection = URL("https://api.github.com/repos/parip69/FotoGuard/releases/latest").openConnection() as HttpsURLConnection
                            connection.connectTimeout = 10000
                            connection.readTimeout = 10000
                            try {
                                check(connection.responseCode == 200) { "HTTP ${connection.responseCode}" }
                                JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                            } finally { connection.disconnect() }
                        }
                        val version = release.getString("tag_name").removePrefix("v")
                        val current = context.packageManager.getPackageInfo(context.packageName, 0).versionName.orEmpty()
                        val next = version.split('.').map { it.toInt() }
                        val installed = current.split('.').map { it.toInt() }
                        require(next.size == 3 && installed.size == 3)
                        val newer = (0..2).firstOrNull { next[it] != installed[it] }?.let { next[it] > installed[it] } == true
                        if (newer) {
                            val assets = release.getJSONArray("assets")
                            val name = "FotoGuard-v$version.apk"
                            check((0 until assets.length()).any { assets.getJSONObject(it).getString("name") == name }) { "APK fehlt" }
                            download = "https://github.com/parip69/FotoGuard/releases/download/v$version/$name"
                            status = "Version $version verfügbar"
                        } else status = "App ist aktuell"
                    } catch (e: Exception) {
                        status = "Update-Prüfung fehlgeschlagen: ${e.message}"
                    } finally { busy = false }
                }
            }) { Text(if (busy) "Prüfe…" else "Auf Updates prüfen") }
            if (status.isNotEmpty()) Text(status)
            download?.let { url ->
                Button(onClick = { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url))) }) {
                    Text("APK herunterladen")
                }
            }
        }
    }
}
