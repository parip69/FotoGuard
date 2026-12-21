# DupliManager – Entwicklungsplan / Masterauftrag für Codex und Antigravity
Vollständiger verbindlicher Zielzustand: [MASTER-PROMPT.md](MASTER-PROMPT.md), Abschnitte 1–29. Die dort festgelegte Entwicklungsreihenfolge ergänzt diesen technischen Plan.
## P0 – Build und sichere Grundversion
- Build mit JDK 17, SDK 35, Gradle 8.9, Kotlin/Compose; echten Emulator-/S24-Ultra-Test ausführen.
- SAF-Zugriff testen; automatische MediaStore-Suche ergänzen, tatsächliche Speicherort-Identität ermitteln.
- Room mit Migrationsstrategie, DataStore, Hash-Cache mit sicherer Invalidierung, Scan-Checkpoint, Coroutine/WorkManager; Pause, Wiederaufnahme, Abbruch, Performance bei bis zu 100.000 Dateien.
- Pfad-Langdruck, Regeln für Unterordner an/aus, Ordnerpriorität und Einzeldateischutz; Regeln sofort auf alle Ergebnisse anwenden. Anzahl betroffener Dateien anzeigen. Export/Import als versioniertes JSON.
- Ausschlussregel und Schutz strikt trennen: geschützte Dateien lesen und vergleichen; bei Konflikt schützt PROTECT immer.
- Filter Dateityp, Pfad, Größe, Zeit, Schutz, Duplikate; realer Zeitstempel des letzten Scans; Screenshot-Design inkl. Thumbnails und Vergleich.

## P1 – alle Dateitypen
Bilder JPG PNG HEIC WEBP; Videos MP4 MOV MKV; Audio OPUS OGG AMR MP3 AAC WAV FLAC; Dokumente PDF DOCX XLSX; Archive ZIP und APK sowie sonstige lesbare Dateien.
Gruppierung nach Typ; vollständiger verfügbarer Pfad, Größe, Datum, Auflösung/Dauer soweit ermittelbar.
Audio-Player mit Wellenform, Abspieldauer, lokaler Vorschau. Video- und Dokumentenvorschau sicher.
Exakte Duplikate: Größe als Vorfilter, SHA-256 über gesamten Inhalt; direkter Bytevergleich vor Löschung. Namen, Datum, Auflösung nie als Beweis. Keine Gleichsetzung visueller Ähnlichkeit mit exakten Duplikaten.

## P2 – lokale Intelligenz
ML Kit on-device Bilderkennung und OCR; optional LiteRT-Modell, Bild-Embeddings, pHash/dHash, Ähnlichkeit, quality metrics. Lokale Modellauswahl und Lizenz prüfen, keine automatischen Uploads oder API-Kosten, Gemini Nano nur optionale Laufzeitprüfung. Optional lokale Whisper-Spracherkennung Deutsch/Rumänisch, auf S24 Ultra Ressourcen messen.
Wichtige Kategorien: Familie, Schule, Karate, Arbeit, Dokumente, Rechnungen, technische Screenshots, ESP32, Ecodan. Vorschlagskategorien: Werbung, Memes, Kettenbriefe, Grußbilder, schwarze/unscharfe Bilder, stumme/kurze Audioaufnahmen. Nur Vorschläge; persönliche Bedeutung nie als sichere KI-Aussage.
Persönliche Bewertungen lokal als Regeln/Embeddings. Eigene Schutzbegriffe. Ähnliche Bilder und Audio getrennt von exakten Duplikaten, gruppierte Auswahl, keine automatische endgültige Löschung.

## P3 – Messenger und dynamische Absender
WhatsApp/Telegram aktive Medien standardmäßig geschützt. Kein Root, kein Lesen/Entschlüsseln privater Datenbank. WhatsApp offizielle Chat-Exporte mit Medien über Teilen-Funktion lokal importieren (begrenzte, potenziell unvollständige Abdeckung, kein wiederherstellbares Chatbackup). Keine automatische vollständige Kontaktliste oder Zuordnung aus Dateinamen erfinden.
Dateien und Nachrichten als viele-zu-viele Zuordnung: Absender, Chat/Gruppe, Richtung, Herkunftsnachweis, Importzeit, Konfidenz, unbekannte/mehrdeutige Zuordnung. Nur eindeutig nachgewiesene Zuordnung als bestätigt; Exporte können mehrere identische Kopien enthalten.
Absenderauswahl dynamisch aus tatsächlich gefundenen und zugeordneten Dateien, nicht gesamtem Telefonbuch. 1000 Kontakte, 20 gefunden -> nur 20 + unbekannte Herkunft anzeigen. Suche per Name/Telefonnummer/Gruppe, Filter Foto/Audio/PDF/Dokument/Video, Anzahl und Speicherbedarf pro Absender. Schutzstufe je Absender und je Medientyp: alles schützen, intelligent prüfen, manuell prüfen, exakte Duplikate freigeben. Sofortige Neubewertung aller Treffer. Schutz von Datei, Ordner, Kontakt und Chat gewinnt immer. Aktive Messenger-Dateien mit unklarer Zuordnung niemals automatisch löschen; eine Kopie erhält nicht die Abspielbarkeit im ursprünglichen Chat. Weitergeleitet bedeutet nicht automatisch identisch oder entbehrlich.
Option: lokale, persönlich einstellbare Vorschläge für kurze/stumme/inhaltarme Voice-Nachrichten; kurze Dauer allein kein Löschbeweis.

## P4 – abgesicherte Bereinigung (nur nach expliziter Freigabe)
Analysemodus standardmäßig. Echte Dateiänderung erst nach überprüften Tests und Zustimmung von Gerhard. Jede geplante Löschung erneut anhand aktueller Rechte, Quellidentität (MediaStore/SAF-URI-Aliase), Inhaltsprüfung, gruppenweiter Invarianten und tatsächlich lesbarer unabhängiger verbleibender Datei absichern. Unzugänglicher Backup-Datenträger/USB, Änderungen während Scan, Fehlermeldungen, Konflikte, unbekannte Quelle -> sperren. Mindestens eine unabhängige Kopie muss bleiben, besser geschützte Backup-Kopie. Keine Teilentfernung bei Fehlern als Erfolg melden.
Zentrale Löschvorschau: Anzahl, Bytes, Pfade, verbleibende Kopien, explizite Sammelbestätigung, Android Systemdialoge. Papierkorb wenn verfügbar, sonst eindeutige zusätzliche Bestätigung für endgültiges Löschen. Keine Cloud-Löschaktionen; auf mögliche Sync-Auswirkungen hinweisen. Protokoll und optional CSV. Kein automatischer KI-Löschvorgang.

## P5 – Release
Sicherheitstests, große Bestände, UX/Accessibility, APK-Signaturprüfung und SHA-256, stabile applicationId, Versionscode erhöhen, Changelog.
Optional "Genie fragen" manuell über Android-Teilen, niemals Fotos eigenständig verschicken.
