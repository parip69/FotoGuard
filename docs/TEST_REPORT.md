# Testbericht 0.1.0
Java-Core: 9/9 PASS, siehe core-test-output.txt. Ausgeführt mit Java 21 Compiler-API.
Geprüft: bekannter SHA-256, gleiche Größe/anderer Inhalt, identische/ungleiche Inhalte, Länge, leere Datei, mehrere Buffer, letztes Byte, verschiedene Stream-Chunkgrößen.
Nicht ausgeführt: Gradle/Compose-Android-Kompilierung, Emulator, physisches Gerät, Windows PowerShell, vollständiger SAF-Scan. Android SDK und Gradle sowie PowerShell nicht vorhanden.
Vor Freigabe: Berechtigung entziehen, Quellen überlappend/alias, Backup abtrennen, Änderung zwischen Scan/Bestätigung, Regelkonflikte, Teilfehler, Messenger-Zuordnung, UI Hell/Dunkel und Update gleicher Signatur prüfen.

## Version 0.1.1 – DupliManager
- PASS: Windows-Release-Build inklusive Lint erfolgreich, APK-Paketkennung, VersionCode 2, VersionName 0.1.1, Launcher-Name und unveränderte Zertifikat-SHA-256 geprüft.
- Offen: Darstellung des adaptiven Icons und Update-Installation auf dem S24 Ultra. Die APK ist zur Geräteprüfung bereit.

## Dashboard-Design (Arbeitsstand)
- Umgesetzt: Compose-Layout gemäß freigegebener Vorlage, beide Farbschemata, echte Suchzeit, lokale Thumbnail-Vorschau ab Android 10, Regelkarten und Navigation.
- Offen: Kompilierung und Sichtprüfung auf dem S24 Ultra, einschließlich heller/dunkler Darstellung und Skalierung. Kein neuer Release erstellt.

## Version 0.1.2 – Phase 1 / Master-Prompt
- PASS: Release-Build und Lint erfolgreich (34 s); APK-Paketkennung, VersionCode 3, VersionName 0.1.2, App-Name und unverändertes Zertifikat geprüft. APK SHA-256 erzeugt.
- PASS: Java-Core, 9/9 synthetische Hash-/Bytevergleichstests, keine persönlichen Dateien.
- Offen: Darstellung und Installation auf dem S24 Ultra, da ADB kein Gerät meldet. Warnungen: nullable Java-String in MainActivity sowie deprecated Compose-Pfadmethoden.
- Nächste Phase: Suchumfang, Dateitypfilter, Suchfortschritt und Ergebniszusammenfassung gemäß Master-Prompt. Paket-/Repository-Migration ist wegen der bestehenden installierbaren Update-Kette separat abzustimmen.

## DupliManager 0.1.3
- PASS unter Windows mit Gradle 8.9, Release samt Lint, Paket de.parip69.fotoguard, Versionscode 4, Zertifikat gegen den Projektfingerabdruck geprüft, APK-Kopie mit SHA-256 abgeglichen.
- PASS für neun synthetische Inhaltsvergleiche und acht lokale Regelprüfungen mit simulierten Android-URIs und MIME-Typen. Geprüft wurden geschützte Vergleichskopie, vier Schutzarten, fehlende Sicherung, Scanfehler und Abwahl.
- Offen bleiben S24 Ultra (kein ADB-Gerät), reale Ordnerfreigaben, große Bestände, Auswertung von Messenger-Exporten und Sicherheitsabnahme. Nächster Schritt ist der Prüflauf mit Testkopien auf dem Gerät.

## Online-Update 0.1.1 auf 0.1.3
- PASS im schreibgeschützten Android-15-Emulator. Die Einstellungen von 0.1.1 meldeten 0.1.3 verfügbar. Der Downloadbutton öffnete den Systembrowser.
- PASS für den öffentlichen Abruf beider APKs und Prüfsummen, Zertifikat und identische lokale SHA-256. Die lokal gebaute, bytegleiche APK wurde per ADB über 0.1.1 installiert. Nach Kaltstart zeigte 0.1.3 „App ist aktuell“.
- Offen bleiben der vollständige Installationsdialog aus dem Browser und der Gerätetest am S24 Ultra. Die Skriptoption -VerifyOnly wurde am öffentlichen Release ausgeführt. Der neue Veröffentlichungsteil kommt bei der nächsten Version zum Einsatz.

## Vollsuche und nachträgliche Auswahl
Die Vollsuche berücksichtigt alle freigegebenen Orte einschließlich früher ausgeschlossener Unterordner. Die Ausschlüsse betreffen die Vorschau. Offen sind Build und Gerätetest mit gemischten Dateitypen, gespeicherten alten Suchfiltern und neu zugeordneten Absendern.
Offen für die Startsuche sind die erste Android-Freigabe, Neustart mit aktiven und abgewählten Suchorten, rekursive Unterordnerauswahl und der Wechsel zur Ergebnisliste. Stand im Quellcode, noch ohne neuen Build.

## 0.1.4
Windows-Release-Build erfolgreich. 9 synthetische Inhaltsvergleiche und 13 lokale Regelprüfungen mit simulierten Android-Klassen bestanden, darunter Ausschluss von Ordner, Kategorie, Datei, Absender und Sicherungskopie. Die Android-Freigaben und der automatische Start auf dem S24 Ultra sind offen.
