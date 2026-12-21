# DupliManager – Architektur
MainActivity.kt: Compose Theme, Scaffold, persistente Ordnerauswahl und Regeln in SharedPreferences, coroutine-basierte Bildschirmzustände.
Scanner.kt: DocumentFile-Baum, lesende Streams, gruppiert nach Größe, SHA-256 und direkter Vergleich; keine Schreib-/Delete-Implementierung.
ExactContent.java: unabhängig von Android testbarer bytebasierter Kern.
Gradle Signing Gate: festgelegte PKCS12-Identität, Zertifikat-SHA-256-Pin.
Nächste Schritte: Room-Repository, eindeutig identifizierte Dateien (Provider, Volume, documentId, MediaStore-Referenzen), Scan-Engine mit Cache, RulesEngine, ViewModels, KI- und Import-Schnittstellen, UI-Komponenten. Keine Löschaktion, solange Quellenalias/TOCTOU und Chatreferenzen ungeklärt.

MasterDesign.kt: wiederverwendbare Compose-Designkomponenten, lokale Vorschaubilder und zentrale Darstellung der Mastervorlage.
