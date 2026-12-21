# PROJEKT: DupliManager
Entwickler: parip69
Plattform: Android
Zielgerät: Samsung Galaxy S24 Ultra
Sprache: Deutsch

1. PROJEKTZIEL
Entwickle einen modernen, intelligenten und sicheren
Datei- und Duplikatmanager für Android.

Das bisherige Projekt FotoGuard wird in DupliManager
umbenannt.

Projektordner: duplimanager-parip69
Repository: duplimanager-parip69
Paketname: de.parip69.duplimanager

Falls bereits eine APK installiert wurde, prüfe zuerst
die Auswirkungen einer Änderung des Paketnamens.
Bestehende Signaturschlüssel nicht ersetzen.

Die Anwendung soll sämtliche zugänglichen Dateitypen
verwalten können:
- Fotos
- Videos
- Sprachnachrichten
- Musik
- Dokumente
- PDF-Dateien
- ZIP-Dateien
- Weitere Dateitypen
Die App muss auch bei mehr als 100.000 Dateien
übersichtlich und reaktionsschnell bleiben.
2. VERBINDLICHES DESIGN
Verwende den zuletzt freigegebenen Dashboard-Screenshot
als visuelle Masterreferenz.

Das Design orientiert sich an unserem modernen
Ecodan-Wärmepumpen-Dashboard.

Farbpalette:

Mitternachtsblau:  #091526
Navyblau:          #10243C
Dunkelblau:        #1C3654
Stahlblau:         #315B8D
Mittelblau:        #5496C8
Himmelblau:        #83C9F0
Eisblau:           #B5E4F9

Terrakotta dunkel: #7E4149
Ziegelrot:         #A94E49
Terrakotta:        #C97871
Koralle:           #E3A094
Hell-Terrakotta:   #F4B8AC

Pastell-Mint:      #80C9B6
Hell-Mint:         #A7E6CE
Soft-Mint:         #C8F3DE
Eis-Mint:          #E4F9EF

Leuchtrot:         #FF5364
Heller Hintergrund:#F2F5FA

Designregeln:
- Mehrere Abstufungen von Navy- und Himmelblau.
- Dezente Farbverläufe.
- Abgerundete Kacheln.
- Feine Rahmen und leichte Tiefeneffekte.
- Dezente leuchtend rote Statuspunkte.
- Helles Pastellgrün statt Dunkelgrün.
- Rötliche Terrakotta-Akzente für Löschvorschläge.
- Keine übertriebenen Neon-Effekte.
- Keine unnötigen Animationen.
- Alle Farben zentral im Theme definieren.
- Sämtliche Texte kontrastreich und gut lesbar.
Verwende das zuletzt generierte DupliManager-Icon
als Mastervorlage.

Das Icon besteht aus zwei überlappenden Dateien,
einem stilisierten D, einem Mint-Haken, einer
Terrakotta-Dateiecke und einem kleinen roten Punkt.

Erstelle daraus Android Adaptive Icons mit
Vordergrund, Hintergrund und monochromer Variante.
3. AUTOMATISCHER HELLMODUS UND DUNKELMODUS
Standardmäßig übernimmt die App automatisch die
Systemeinstellung des Android-Geräts.

Wenn Android dunkel eingestellt ist, muss auch
DupliManager dunkel dargestellt werden.

Einstellungen:
- System automatisch
- Immer dunkel
- Immer hell
Die Einstellung dauerhaft speichern.

Sämtliche Seiten, Dialoge, Popups und Listen
müssen beide Darstellungsmodi unterstützen.
4. STARTSEITE
Die Startseite entspricht dem freigegebenen Design.

Oben:
- DupliManager-Logo
- App-Name
- Einstellungen-Symbol
Speicherübersicht:
- Ringdiagramm
- Anzahl gefundener Dateien
- Belegter Speicherplatz
- Potenziell freizugebender Speicherplatz
- Geschützter Speicherplatz
Große Schaltfläche:
"SUCHE STARTEN"

Darunter:
- Zeitpunkt der letzten Suche
- Dauer der letzten Suche
Übersichtliche Kacheln:
- Exakte Duplikate
- Ähnliche Dateien
- KI-Vorschläge
- Geschützte Ordner
Zusätzliche Übersicht:
- Geschützte Kontakte
- Aktive Ordnerregeln
- Offene Prüfungen
Untere Navigation:
- Start
- Ergebnisse
- Ordner
- Einstellungen
Kontaktregeln über die Ergebnisfilter und
Ordner-/Regelverwaltung erreichbar machen.
5. SUCHE STARTEN
Beim Klick auf "Suche starten" ein modernes
Auswahlfenster öffnen.

Suchumfang:

[ ] Fotos
[ ] Videos
[ ] Audio und Sprachnachrichten
[ ] Dokumente
[ ] Archive
[ ] Sonstige Dateien
[x] Alle Dateitypen

Suchorte:

[ ] Interner Speicher
[ ] Benutzerdefinierte Backup-Ordner
[ ] WhatsApp-Medien
[ ] Telegram-Medien
[ ] Downloads
[ ] DCIM
[ ] Screenshots
[ ] Externe Speicher
[ ] Weitere freigegebene Ordner

Suchmethode:
- Exakte Duplikate
- Ähnliche Bilder und Medien
- KI-gestützte Analyse
Die zuletzt verwendeten Einstellungen speichern.

Optional einen Schnellstart anbieten, der direkt
mit den gespeicherten Suchregeln beginnt.

Nur zugängliche Speicherorte durchsuchen.
Android-Berechtigungen respektieren.
6. SCAN-FORTSCHRITT
Während der Suche eine übersichtliche
Fortschrittsanzeige darstellen.

Anzeigen:
- Fortschritt, soweit berechenbar
- Aktuell bearbeiteter Ordner
- Aktuelle Datei
- Anzahl gescannter Dateien
- Gefundene Duplikate
- Bereits berechnete Prüfsummen
- Speicherplatzpotenzial
- Verstrichene Zeit
- Geschätzte Restzeit, sofern zuverlässig
Schaltflächen:
- Pause
- Fortsetzen
- Abbrechen
Die App muss währenddessen bedienbar bleiben.

Suchfortschritt und Zwischenergebnisse speichern.
Unterbrochene Suchläufe nach Möglichkeit fortsetzen.
7. EXAKTE DUPLIKATPRÜFUNG
Dateien niemals nur anhand des Dateinamens,
Datums, der Dateigröße oder Auflösung vergleichen.

Prüfverfahren:
1. Dateien nach Dateigröße gruppieren.
2. SHA-256 des vollständigen Inhalts berechnen.
3. Übereinstimmende Dateien gruppieren.
4. Direkten Byte-für-Byte-Vergleich durchführen.
5. Vor einer tatsächlichen Löschung erneut prüfen.
Gleiche Dateinamen mit unterschiedlichem Inhalt
müssen immer als unterschiedliche Dateien gelten.

Unterschiedliche Dateinamen mit exakt gleichem
Inhalt dürfen als Duplikate erkannt werden.

Dateien streamen und nicht komplett in den
Arbeitsspeicher laden.

Prüfsummen in einer lokalen Datenbank speichern.
Bei veränderten Dateien neu berechnen.
8. ERGEBNISSE NACH DEM SUCHLAUF
Nach Abschluss der Suche automatisch eine
übersichtliche Ergebniszusammenfassung anzeigen.

Kategorien:
- Alle Dateien
- Exakte Duplikate
- Ähnliche Dateien
- KI-Vorschläge
- Geschützt
- Löschkandidaten
- Manuell prüfen
Zusätzliche Filter:
- Fotos
- Videos
- Sprachnachrichten
- Dokumente
- Sonstige Dateien
Sortierung:
- Dateigröße
- Speichergewinn
- Datum
- Dateiname
- Ordner
- Absender
- Anzahl vorhandener Kopien
Möglichkeit zum Wechsel zwischen:
- Listenansicht
- Rasteransicht
- Gruppenansicht
Filter- und Sortiereinstellungen speichern.
9. DARSTELLUNG DER DUPLIKATGRUPPEN
Identische Dateien in einer gemeinsamen
aufklappbaren Gruppe darstellen.

Beispiel:

IMG_20261220.jpg
3 identische Dateien – je 8,2 MB

Kopie 1:
Backup/Fotos/
Status: Geschützt

Kopie 2:
DCIM/Screenshots/
Status: Duplikat freigegeben

Kopie 3:
WhatsApp/Media/WhatsApp Images/
Status: Manuell prüfen

Bei jedem Eintrag anzeigen:
- Miniaturbild oder Dateisymbol
- Vollständigen Dateinamen
- Vollständigen verfügbaren Speicherpfad
- Dateigröße
- Datum
- Auflösung bei Bildern
- Dauer bei Audio und Video
- Bekannten Absender
- Schutzstatus
- Auswahlstatus
- Drei-Punkte-Menü am rechten Rand
Keine Dateipfade erfinden. Wenn Android nur einen
Dokumentbezeichner bereitstellt, diesen verständlich
darstellen.

Ein Klick auf das Vorschaubild öffnet die Datei.
Ein Klick auf die Gruppe öffnet alle Fundorte.
10. DREI-PUNKTE-MENÜ PRO DATEI
Jeder einzelne Dateieintrag besitzt rechts
ein Drei-Punkte-Menü.

Beim Klick darauf öffnet sich ein modernes
Bottom-Sheet oder Kontextmenü.

Menüpunkte:
- Datei öffnen
- Dateiinformationen
- Fundorte anzeigen
- Diese Datei schützen
- Dateischutz entfernen
- Diese Datei zur Prüfung markieren
- Dieses exakte Duplikat zur Löschung vormerken
- Diesen Ordner schützen
- Diesen Ordner für Duplikate freigeben
- Diesen Ordner von der Suche ausschließen
- Ordnerregel bearbeiten
- Absender schützen, sofern bekannt
- Absenderregel bearbeiten, sofern bekannt
- Datei teilen
Die Schutz- und Löschfunktionen mit passenden
Symbolen und Farben versehen.

Geschützt:
Helles Pastell-Mint mit Schildsymbol.

Freigegeben:
Rötliches Terrakotta mit Duplikat-/Papierkorbsymbol.

Manuell prüfen:
Himmelblau mit Lupensymbol.

Ausgeschlossen:
Neutrales Blaugrau.

Das Freigeben eines Duplikats bedeutet zunächst
nur Vorauswahl. Es wird nicht sofort gelöscht.
11. LANGDRUCK AUF DATEIPFAD
Ein langer Druck auf den angezeigten Ordnerpfad
öffnet direkt die Ordnerregeln.

Optionen:
- Immer schützen
- Exakte Duplikate zur Löschung freigeben
- Manuell prüfen
- Von der Suche ausschließen
- Ordnerpriorität einstellen
- Regel entfernen
Zusätzliche Auswahl:
"Gilt auch für alle Unterordner"

Vor Übernahme anzeigen:
- Anzahl betroffener Dateien
- Anzahl betroffener Duplikate
- Potenziell betroffener Speicherplatz
Nach Bestätigung sämtliche aktuellen Ergebnisse
automatisch anhand der neuen Regel aktualisieren.

Regeln dauerhaft für zukünftige Suchläufe speichern.

Keine erneute vollständige Suche verlangen,
wenn lediglich eine Auswahlregel geändert wurde.
12. ORDNERPRIORITÄTEN
Benutzer kann festlegen, welcher Speicherort
bevorzugt erhalten bleiben soll.

Beispiel:

Priorität 1: Backup
Priorität 2: Familienfotos
Priorität 3: Dokumente
Priorität 4: DCIM
Priorität 5: Downloads

Geschützte Ordner dürfen niemals durch
DupliManager verändert oder gelöscht werden.

Ein geschützter Ordner wird weiterhin durchsucht,
damit er als Vergleichsquelle verwendet werden kann.

Ein ausgeschlossener Ordner wird nicht durchsucht.

Ordnerpriorität und Schutzregel sind
unterschiedliche Funktionen.

Ein Schutz hat immer Vorrang vor einer Priorität.
13. AUTOMATISCHE DUPLIKATVORAUSWAHL
Wenn eine Datei mehrfach vorhanden ist,
sollen die gespeicherten Regeln automatisch
angewendet werden.

Beispiel:

Backup/Bild.jpg:
Geschützt und behalten.

DCIM/Bild.jpg:
Identisches Duplikat, automatisch vorauswählen.

Downloads/Bild.jpg:
Identisches Duplikat, automatisch vorauswählen.

WhatsApp/Bild.jpg:
Aktive Messenger-Datei, gesondert prüfen.

Es muss mindestens eine tatsächlich vorhandene,
vollständige und lesbare Kopie erhalten bleiben.

Eine in der Datenbank gespeicherte Prüfsumme
allein reicht nicht als Nachweis eines
verfügbaren Backups.

Wenn das Backup nicht mehr erreichbar ist,
Löschvorschläge sofort sperren.

Vor der Löschung erneut prüfen, dass die
verbleibende Kopie nicht selbst zur Löschung
vorgesehen ist und nicht nur ein zweiter
Zugriffspfad auf dieselbe physische Datei ist.
14. DYNAMISCHE ABSENDERLISTE
Integriere eine Ansicht "Gefundene Absender".

Nicht das gesamte Telefonbuch anzeigen.

Nur Personen und Gruppen anzeigen, denen
die tatsächlich gefundenen Dateien zuverlässig
zugeordnet werden können.

Beispiel:
1000 Kontakte vorhanden.
Nur 20 Absender mit gefundenen Medien.
Dann ausschließlich diese 20 Absender anzeigen.

Pro Absender anzeigen:
- Name
- Telefonnummer, sofern bekannt
- Chat oder Gruppe
- Anzahl Fotos
- Anzahl Videos
- Anzahl Sprachnachrichten
- Anzahl Dokumente
- Gesamtspeicherplatz
- Schutzstatus
Suchfunktion:
- Name
- Telefonnummer
- Chatname
- Gruppenname
Dateitypfilter:
- Alle
- Fotos
- Audiodateien
- Videos
- Dokumente
- Sonstige
Bei Auswahl von beispielsweise Sprachnachrichten
nur Absender mit zugeordneten Sprachnachrichten
anzeigen.

Unbekannte oder nicht eindeutig zuordenbare
Absender in einer separaten Kategorie anzeigen.
15. KONTAKT- UND ABSENDERREGELN
Jeder gefundene Absender besitzt folgende
einstellbare Schutzstufen:
- Alles schützen
- Intelligent prüfen
- Manuell prüfen
- Exakte Duplikate freigeben
Zusätzlich Regeln je Kontakt und Dateityp erlauben.

Beispiel Isabella:

Fotos:
Immer schützen.

Dokumente:
Immer schützen.

Sprachnachrichten:
Intelligent prüfen.

Videos:
Manuell prüfen.

Beispiel Arbeitskollegen:

Dokumente:
Schützen.

Fotos:
Intelligent prüfen.

Sprachnachrichten:
Exakte Duplikate freigeben.

Die Regeln sofort auf sämtliche zugeordneten
Dateien anwenden.

Ein ausdrücklicher Schutz hat immer Vorrang.
16. WHATSAPP UND TELEGRAM
WhatsApp- und Telegram-Medien analysieren,
soweit Android rechtmäßigen und technisch
zulässigen Zugriff bereitstellt.

Mögliche Quellen:
- Freigegebene Medienordner
- Offizielle Chat-Exporte
- Import über die Android-Teilen-Funktion
- Vom Benutzer bereitgestellte Metadaten
Keine private WhatsApp-Datenbank ungefragt
auslesen oder Android-Schutzmechanismen umgehen.

Kein Root voraussetzen.

Die Dateinamen allein reichen nicht aus, um
den tatsächlichen Absender zu identifizieren.

Dateien können mehreren Chats zugeordnet sein.

Wenn mindestens ein geschützter Chat eine
Datei benötigt, hat dieser Schutz Vorrang.

Unbekannte Zuordnungen kennzeichnen.

WhatsApp-Chat-Exporte sind möglicherweise
unvollständig. Niemals eine vollständige
Zuordnung behaupten, wenn sie nicht vorliegt.

Weitergeleitete Dateien müssen nicht zwangsläufig
exakte Duplikate sein.

Wichtig:
Eine gesicherte Kopie außerhalb von WhatsApp
bedeutet nicht, dass die Nachricht nach Löschung
des aktiven Originals im Chat abspielbar bleibt.

Aktive Messenger-Dateien deshalb standardmäßig
schützen und nur nach gesonderter Prüfung
für eine Bereinigung freigeben.
17. AUDIO- UND SPRACHNACHRICHTEN
Unterstütze insbesondere:
- OPUS
- OGG
- MP3
- WAV
- AAC
- AMR
- FLAC
Jede Sprachnachricht soll direkt in der
Ergebnisliste abspielbar sein.

Anzeigen:
- Play/Pause
- Wellenform
- Abspieldauer
- Dateigröße
- Dateiname
- Speicherpfad
- Absender, wenn zuverlässig bekannt
- Schutzstatus
- Drei-Punkte-Menü
Die lokale KI soll perspektivisch erkennen:
- Stille Aufnahmen
- Versehendliche Aufnahmen
- Sehr kurze Nachrichten
- Wiederkehrende Geräusche
- Unwichtige Sprachinhalte
- Wichtige Informationen und Termine
Kurze Nachrichten niemals allein aufgrund
ihrer Dauer als unwichtig einstufen.

Optional ein lokales Whisper-Modell für
Deutsch und Rumänisch integrieren.
18. LOKALE KÜNSTLICHE INTELLIGENZ
Die App soll standardmäßig ohne kostenpflichtige
Cloud-KI, API-Schlüssel und ChatGPT-Tokens arbeiten.

Geeignete Technologien evaluieren:
- Google ML Kit
- Lokale OCR-Texterkennung
- LiteRT
- Lokale Bildklassifizierungsmodelle
- Bild-Embeddings
- Whisper für Spracherkennung
- Optional Gemini Nano, falls das Gerät
  die benötigten Schnittstellen unterstützt
KI-Komponenten modular aufbauen.

Modelllizenzen, Geschwindigkeit, RAM-Verbrauch
und Akkubelastung überprüfen.

Keine automatische Übertragung privater
Bilder, Dokumente, Chats oder Audiodateien
an externe Server.
19. INTELLIGENTE INHALTSKLASSIFIZIERUNG
Möglicherweise wichtige Inhalte:
- Familie
- Kinder
- Schule
- Hausaufgaben
- Stundenpläne
- Arbeitsdokumente
- Rechnungen
- Karate
- Vereine
- Persönliche Erinnerungen
- Technische Schaltpläne
- ESP32
- Ecodan
- Programmierung
Möglicherweise unwichtige Inhalte:
- Memes
- Grußbilder
- Kettenbriefe
- Werbung
- Wiederkehrende Internetbilder
- Unwichtige Screenshots
- Leere Aufnahmen
- Unscharfe Fotos
- Schwarze Bilder
YouTube-Screenshots und WhatsApp-Bilder
niemals pauschal als unwichtig einstufen.

Die KI soll den Inhalt bewerten und ihre
Vorschläge verständlich begründen.

Benutzerdefinierte Schlüsselwörter und
Schutzbegriffe unterstützen.
20. PERSÖNLICHE LERNFUNKTION
Der Benutzer kann Dateien bewerten:
- Wichtig
- Unwichtig
- Immer behalten
- Löschvorschlag
- Ähnliche Inhalte bevorzugt schützen
- Ähnliche Inhalte zur Prüfung vorschlagen
Bewertungen ausschließlich lokal speichern.

Die Vorschläge über persönliche Regeln,
Kategorien und Bildähnlichkeiten verbessern.

Keine echte Modellnachschulung behaupten,
wenn lediglich Bewertungen gespeichert werden.
21. ÄHNLICHE DATEIEN
Exakte und ähnliche Dateien strikt trennen.

Erkennen:
- Verkleinerte Bilder
- Komprimierte Bilder
- Leicht beschnittene Fotos
- Bearbeitete Bilder
- Serienaufnahmen
- Optisch ähnliche Screenshots
Geeignete Verfahren:
- Perceptual Hash
- pHash
- dHash
- Bild-Embeddings
Ähnliche Dateien gemeinsam anzeigen
und vergleichbar machen.

Anzeigen:
- Auflösung
- Dateigröße
- Bildqualität
- Ähnlichkeitswert
- Dateipfad
Ähnliche Dateien sind keine exakten Duplikate.
Keine automatische endgültige Löschung
anhand visueller Ähnlichkeit.
22. SCHUTZLOGIK
Schutzebenen:
1. Einzelne Datei
2. Ordner
3. Unterordner
4. Kontakt
5. Chatgruppe
6. Inhaltliche Schutzkategorie
Ein ausdrücklicher Schutz gewinnt immer.

Auch wenn eine andere Regel eine Datei
zur Löschung freigibt, bleibt die Datei
bei bestehendem Schutz erhalten.

Die Benutzeroberfläche muss anzeigen,
warum eine Datei geschützt ist.
23. SAMMELAUSWAHL
Schaltflächen bereitstellen:
- Alle zulässigen Duplikate auswählen
- Alle ausgewählten Dateien abwählen
- Auswahl umkehren
- Sichtbare Ergebnisse auswählen
- Ganze Duplikatgruppe auswählen
- Alle zulässigen Duplikate eines Ordners
  auswählen
Geschützte Dateien dürfen nicht durch eine
Sammelauswahl zur Löschung markiert werden.

Bei einem Klick auf eine Ordnerregel
die Auswahl automatisch neu berechnen.
24. BEREINIGUNG BESTÄTIGEN
Vor jeder tatsächlichen Bereinigung eine
übersichtliche Zusammenfassung anzeigen:
- Anzahl ausgewählter Dateien
- Freizugebender Speicherplatz
- Betroffene Ordner
- Betroffene Dateitypen
- Verbleibende Sicherungskopien
- Geschützte Dateien
- Fehler und Warnungen
Erneute Sicherheitsprüfung durchführen.

Aktionen:
- Abbrechen
- Auswahl überprüfen
- In Papierkorb verschieben
Papierkorb bevorzugen, sofern der jeweilige
Speicheranbieter dies unterstützt.

Falls nur eine endgültige Löschung möglich ist,
eine separate ausdrückliche Bestätigung verlangen.

Alle Löschaktionen protokollieren.

Keine KI-Vorschläge ungeprüft endgültig löschen.

Keine automatischen Cloud-Löschaktionen durchführen.
25. DATENBANK UND PERFORMANCE
Verwende Room/SQLite für:
- Dateiindex
- Dateigrößen
- SHA-256-Prüfsummen
- Suchläufe
- Duplikatgruppen
- Ordnerregeln
- Schutzregeln
- Kontaktzuordnungen
- KI-Bewertungen
- Löschprotokolle
Einstellungen über DataStore speichern.

Bei großen Datenbeständen:
- LazyColumn
- LazyVerticalGrid
- Optimierter Thumbnail-Cache
- Begrenzte Parallelverarbeitung
- Hintergrundverarbeitung
- Inkrementelle Suchläufe
- Sichere Cache-Invalidierung
Die Benutzeroberfläche darf nicht einfrieren.
26. APK UND SIGNATUR
Die bestehende Signaturstrategie aus dem
bereitgestellten Starterprojekt übernehmen.

Nur einmal einen permanenten Signaturschlüssel
erzeugen, falls noch keine Signatur existiert.

Private Schlüssel niemals im Git-Repository,
Chat oder in öffentlichen Dateien speichern.

Bei jedem neuen APK-Build:
- APK signieren
- APK-Signatur überprüfen
- SHA-256-Fingerabdruck des Zertifikats prüfen
- SHA-256-Prüfsumme der APK erzeugen
Der Zertifikatsfingerabdruck muss bei jeder
neuen Version identisch bleiben.

Die APK-Prüfsumme darf sich ändern.

Versionsnummern und versionCode korrekt pflegen.
27. PROJEKTDOKUMENTATION
Bestehende Dokumentation übernehmen und
auf den neuen Namen DupliManager aktualisieren.

Pflege folgende Dateien:
- AGENTS.md
- README.md
- CHANGELOG.md
- ROADMAP.md
- ARCHITECTURE.md
- DESIGN.md
- SAFETY.md
- TEST_REPORT.md
Design-Screenshot und App-Icon dauerhaft
als Masterreferenzen im Projekt speichern.

Keine privaten Schlüssel oder persönlichen
Testdaten im Repository speichern.
28. ENTWICKLUNGSREIHENFOLGE
Phase 1:
- Bestehendes Starterprojekt prüfen
- Namensänderung zu DupliManager
- App-Icon integrieren
- Design exakt umsetzen
- Hell- und Dunkelmodus
- Installierbare APK erstellen
Phase 2:
- Dateisuche
- Prüfsummen
- Duplikatgruppen
- Dateitypfilter
- Ergebnisansicht
Phase 3:
- Drei-Punkte-Menü
- Langdruck
- Ordner- und Datei-Schutzregeln
- Automatische Vorauswahl
- Sammelauswahl
Phase 4:
- Audio- und Videovorschau
- Dokumentenvorschau
- Dynamische Absenderlisten
- Messenger-Zuordnungen
Phase 5:
- Lokale KI
- OCR
- Ähnlichkeitserkennung
- Sprachtranskription
- Persönliche Lernregeln
Phase 6:
- Sicherheitsprüfung
- Kontrollierte Löschfunktion
- Performanceoptimierung
- Release-APK
29. VERBINDLICHE ARBEITSREGELN
Das freigegebene Design nicht eigenmächtig
grundlegend verändern.

Keine Funktionen vortäuschen.
Unfertige Funktionen als geplant kennzeichnen.

Nach jeder Entwicklungsphase:
- Änderungen zusammenfassen
- Tests durchführen
- Testergebnisse dokumentieren
- Bekannte Fehler aufführen
- APK erstellen, soweit möglich
Tokensparend arbeiten.
Keine unnötigen Komplettanalysen des Projekts.
Nur relevante Dateien lesen und bearbeiten.

Bis zur ausdrücklichen Freigabe des Benutzers
ausschließlich im Analysemodus arbeiten.

Keine persönlichen Dateien für automatische
Löschtests verwenden.

Beginne jetzt mit der Überprüfung des bestehenden
Starterprojekts und der Umbenennung zu DupliManager.
