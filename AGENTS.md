# FotoGuard – verbindliche Projektleitlinien
Antworte auf Deutsch. Lies README.md und docs/ROADMAP.md. Design-Master: docs/FotoGuard-Master.png; Farben in docs/DESIGN.md. Ändere das freigegebene Layout nicht ohne Rücksprache.
Verwende native Android-Technik Kotlin/Compose, stabile Abhängigkeiten, modulare Komponenten und Tests. Keine unnötigen Komplett-Scans des Repositorys. Nach jeder Phase Changes, Tests mit realen Ergebnissen, offene Punkte und nächste Schritte dokumentieren.
Paketname de.parip69.fotoguard fest; versionCode bei Releases erhöhen. Private Signaturdaten niemals ins Projekt, ZIP, Git, Logs oder Chat. Kein erneutes Generieren für Updates. Signaturprüfung und APK-SHA256 unverändert erhalten.
Kein Zugriff auf private Datenbanken anderer Apps, kein Root, keine Abkürzungen bei Android-Berechtigungen.
Vorerst Analyse-only. KEINE echte Löschung hinzufügen, bevor Gerhard den Prüflauf und Sicherheitsplan ausdrücklich freigegeben hat. Schutz gewinnt immer; unklare Herkunft/fehlendes Backup sperrt Löschung.
Kein ungefragter Cloud-Upload, keine automatische KI-API-Kosten. Lokale KI als austauschbare Schnittstelle. Unfertige Funktionen als geplant kennzeichnen.
Erste Aufgabe: lokale Windows-Umgebung prüfen, Projekt bauen, Compilerfehler korrigieren, auf S24 Ultra im Analysemodus testen. Keine Signatur neu erzeugen, falls schon eine existiert. Keine persönlichen Dateien in automatisierten Tests verwenden.
