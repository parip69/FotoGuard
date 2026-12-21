# Testbericht 0.1.0
Java-Core: 9/9 PASS, siehe core-test-output.txt. Ausgeführt mit Java 21 Compiler-API.
Geprüft: bekannter SHA-256, gleiche Größe/anderer Inhalt, identische/ungleiche Inhalte, Länge, leere Datei, mehrere Buffer, letztes Byte, verschiedene Stream-Chunkgrößen.
Nicht ausgeführt: Gradle/Compose-Android-Kompilierung, Emulator, physisches Gerät, Windows PowerShell, vollständiger SAF-Scan. Android SDK und Gradle sowie PowerShell nicht vorhanden.
Vor Freigabe: Berechtigung entziehen, Quellen überlappend/alias, Backup abtrennen, Änderung zwischen Scan/Bestätigung, Regelkonflikte, Teilfehler, Messenger-Zuordnung, UI Hell/Dunkel und Update gleicher Signatur prüfen.

## Version 0.1.1 – DupliManager
- PASS: Windows-Release-Build inklusive Lint erfolgreich, APK-Paketkennung, VersionCode 2, VersionName 0.1.1, Launcher-Name und unveränderte Zertifikat-SHA-256 geprüft.
- Offen: Darstellung des adaptiven Icons und Update-Installation auf dem S24 Ultra. Die APK ist zur Geräteprüfung bereit.
