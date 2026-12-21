# DupliManager · parip69 · v0.1.4

Native Android-Starterversion, Kotlin + Jetpack Compose, deutsch.
**Analyse-only: keine Datei wird gelöscht, verschoben oder verändert.**
Designreferenz: [docs/FotoGuard-Master.png](docs/FotoGuard-Master.png).

## Schnellstart am Windows-PC (VS Code oder Antigravity)
1. ZIP entpacken, den Ordner `fotoguard-parip69` öffnen (nicht nur `app`).
2. JDK 17 installieren und JAVA_HOME setzen. Android Studio bzw. dessen SDK Manager nur für die SDK-Installation verwenden: Android SDK Platform 35, Build Tools 35.0.0, Platform Tools. ANDROID_HOME auf den SDK-Ordner setzen (Standard: %LOCALAPPDATA%\Android\Sdk).
3. Für die **erste Installation einer neuen App** im VS-Code-Terminal ausführen:

       powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\Setup-Signing.ps1 -Initialize

   Nur einmal! Bei vorhandener FotoGuard-Installation aus einer früher signierten Version zuerst den Originalschlüssel wiederherstellen, nicht einen neuen generieren.
4. Debug-APK bauen:

       powershell -NoProfile -ExecutionPolicy RemoteSigned -File .\scripts\Build-APK.ps1

   Oder in VS Code: Terminal > Task ausführen > FotoGuard: APK bauen und prüfen. Antigravity: PowerShell-Befehle identisch.
5. Die Ausgabe liegt in app/build/outputs/apk/debug/app-debug.apk und daneben app-debug.apk.sha256. Nach erfolgreicher Zertifikatsprüfung per USB auf das Handy kopieren oder mit adb install -r installieren.
6. In der App unter Ordner > Ordner hinzufügen den Backup-Ordner auswählen, Regel "Immer schützen". Dann andere zugängliche Ordner hinzufügen und "Duplikate vorauswählen". Suche starten. Im Ergebnis auf den Pfad lange drücken, um Regeln zu bearbeiten.

Bei Auswahlproblemen nur durch Android freigegebene Ordner auswählen. Kein Vollzugriff, kein Root.
Dieser Starter nutzt SAF; automatische MediaStore-Inventarisierung ist noch geplant. Überlappende Quellen vermeiden.
Der erste Build benötigt Internet für Gradle und Maven-Abhängigkeiten; die App selbst hat keine INTERNET-Berechtigung.

## Signatur und Prüfsummen
- Stabiler Paketname: de.parip69.fotoguard (nicht ändern, wenn Updates statt Neuinstallationen gewünscht sind).
- Die lokale, einmalige Schlüsselgenerierung erzeugt PKCS12 mit RSA 3072 Bit und zufälligem Passwort. Der Schlüssel ist NICHT im ZIP und wird NICHT an ChatGPT/Git weitergegeben.
- Standardpfad: %USERPROFILE%\.fotoguard-signing außerhalb des Repositorys. Alternativ FOTOGUARD_SIGNING_HOME auf den wiederhergestellten geheimen Ordner setzen.
- Offlinesicherung des GESAMTEN Signaturordners auf verschlüsseltem Datenträger erstellen: fotoguard.p12, signing.properties, certificate.sha256 und certificate.der.
- certificate.sha256 ist der dauerhafte SHA-256-Fingerabdruck des öffentlichen Zertifikats. Bei jeder APK prüft das Buildskript zusätzlich die tatsächliche APK-Signatur mit apksigner.
- APK SHA-256 ändert sich mit jedem neuen Build. Die Zertifikats-Prüfsumme MUSS gleich bleiben.
- Gradle verweigert Builds ohne vollständige und passende Signaturdateien; Debug- und Release-Builds verwenden denselben expliziten Schlüssel. Kein stiller Ersatzschlüssel.
- Bei Schlüsselverlust ist ein normales Update der bisherigen App nicht möglich. Niemals den Schlüssel in Git einchecken. Versionscode für jede Ausgabe erhöhen.

## Entwicklungsstand
Implementiert (Quellcode): Material-3-Startseite, drei Theme-Modi, SAF-Ordnerwahl, persistente Regeln, Suche nach Dateigröße + SHA-256 + direktem Vergleich, Ergebnisliste mit Pfad und Langdruck, reine Löschvorschau nur bei geschützter Vergleichskopie.
Keine Löschberechtigung oder Löschfunktion vorhanden. Ergebnisse sind eine Momentaufnahme. Fehler sperren die Vorauswahl. Vor einer späteren echten Löschung müssen Aliase, Berechtigungen, Änderungen und verbleibende Kopien erneut geprüft werden.
Nicht implementiert: Room/Hash-Cache, Thumbnail, Audioplayer, MediaStore, KI/OCR, ähnliche Bilder, Chatimport, persönliche Bewertung und Chatregeln, echte Löschung. Siehe ROADMAP.
Build in der Erstellungsumgebung NICHT ausgeführt: Android SDK und Gradle fehlen. Windows-Skripte nicht in PowerShell getestet. Der Java-Prüfkern wurde kompiliert und getestet; siehe docs/TEST_REPORT.md.
Gradle Wrapper-JAR nicht vorinstalliert; das Buildskript lädt die festgelegte offizielle Gradle-Version und prüft deren veröffentlichte SHA-256 beim ersten Download. Einen offiziellen Wrapper kann Codex nach dem ersten erfolgreich installierten Gradle ergänzen.

## GitHub und Updates
- Repository: https://github.com/parip69/FotoGuard
- Signatur: Alias `fotoguard`, Paket `de.parip69.fotoguard`, Zertifikat in `docs/SIGNING-CERTIFICATE.sha256`.
- Private Signatur lokal im bestehenden Signaturordner; geschützte GitHub-Secrets `FOTOGUARD_KEYSTORE_BASE64` und `FOTOGUARD_KEY_PASSWORD` für den manuellen Build desselben Quellcommits.
- Releases verwenden Tags `vX.Y.Z` und APK-Dateien `FotoGuard-vX.Y.Z.apk` plus SHA256-Datei. Der Versionscode wird bei weiteren Releases erhöht.
- Einstellungen bieten eine manuelle Versionsprüfung über GitHub und öffnen den APK-Download im Browser. Android übernimmt die Update-Installation und Signaturprüfung.

Vollständiger Entwicklungsauftrag: [Master-Prompt](docs/MASTER-PROMPT.md).
Die sichtbare Marke ist DupliManager. Die bestehende Paketkennung und Repository-Adresse bleiben für Updates der bisherigen APK erhalten. Ein Wechsel der Paketkennung installiert unter Android eine zweite App mit eigenen Daten und Berechtigungen.

## Suche und Schutz
In der Speicherübersicht unter „Suchorte“ einmalig Fotos (DCIM), Dokumente und Downloads über Android freigeben. Pictures bei Bedarf ergänzen. Wenn Android die Download-Wurzel sperrt, einzelne Dateien oder Unterordner freigeben. Beim Öffnen startet die Suche in allen aktiven Freigaben. Unter „Unterordner“ lassen sich einzelne Zweige abwählen und wieder einschließen. Die Auswahl wird gespeichert. Nach Änderungen startet „Suche starten“ eine neue Suche über alle Dateitypen. Bei mehrfach freigegebenen Pfaden die Auswahl für jede Freigabe prüfen.

Im Ergebnis öffnet ⋮ den Dateischutz. Kategorien basieren auf Dateiendungen. Gleiche manuell zugewiesene Absendernamen bilden eine Schutzgruppe. Ein langer Druck öffnet Ordnerregeln. Eine Vormerkung erfordert eine geschützte Vergleichskopie und einen fehlerfreien Scan. Die Vorschau zeigt eine Momentaufnahme. Eine echte Bereinigung ist gesperrt.

## Online-Update veröffentlichen
Für eine neue Ausgabe auf synchronisiertem main mit erhöhter Version und erhöhtem versionCode die VS-Code-Aufgabe „DupliManager – Online-Update veröffentlichen“ ausführen. Sie baut lokal mit der vorhandenen Signatur und veröffentlicht beide APK-Namen und Prüfsummen im GitHub-Release. Der Name FotoGuard wird von älteren App-Versionen angefordert. Die öffentliche Kontrolle kann separat mit `scripts\Publish-Update.ps1 -VerifyOnly` wiederholt werden.
