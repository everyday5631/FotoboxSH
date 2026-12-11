# PR-Chronik: Vergleich der letzten 30 Pull Requests

Stand: 11.12.2026. Grundlage: die 30 jüngsten Pull Requests im Repository `everyday5631/FotoboxSH` (offen, gemergt und geschlossen),
Nummern #4 bis #41, dazu die Pull-Request-Texte. Zweck: eine Übersicht, was gebaut, entschieden, gemessen und offen ist,
ohne alle PRs einzeln zu lesen. Die Herkunft jeder Aussage ist die PR-Nummer.

**Wichtig:** Diese Chronik ersetzt keine Detailnotizen. Traktanden stehen in `docs/TRAKTANDEN.md`, die Erkenntnisse vom
27.11. in `docs/ERKENNTNISSE-2026-11-27.md`, die Patchnotes vom 27.11. in `docs/PATCHNOTES-2026-11-27.md`.

Legende Test-Stand: **Tablet** = auf dem Xiaomi-Tablet getestet (laut PR-Text); **ungetestet** = nur gebaut oder nur Text.

## 1. Übersicht der 30 PRs

| PR | Stand | Titel (gekürzt) | Test-Stand laut PR |
|---|---|---|---|
| #41 | offen | Theme: Kommentar zu Sonn.Sun korrigiert | Build läuft, nur Kommentar |
| #40 | offen | Paket 1: Haken druckt, Haus-Taste, Hinweise, Töne | ungetestet |
| #39 | gemergt | Traktandum 47: Beispielbilder Format digital | nur Doku |
| #38 | gemergt | Traktanden aufräumen: 6 Arbeitspakete | nur Doku |
| #37 | gemergt | Traktandum 39: zwei Konfigurationen | nur Doku |
| #36 | gemergt | Alle löschen: Nextcloud-Links optional widerrufen | ungetestet |
| #35 | gemergt | Traktanden 36 bis 38 (QR-Upload aus, ZIP, Alle im Verlauf) | nur Doku |
| #34 | geschlossen, nicht gemergt | Druck beschleunigen: zuerst drucken, Upload danach | ungetestet |
| #33 | gemergt | Drucker-WLAN automatisch bei Prüfung und Druckertests | nicht angegeben |
| #32 | gemergt | Entwicklermodus aufräumen, Sonnengelb als Akzent | nicht angegeben |
| #31 | gemergt | Traktandum 36: Haarmodell für mehrere Personen (Doku) | nur Doku |
| #30 | gemergt | Druck-Zeitmessung (Traktandum 35) | Messwerte vom Tablet |
| #29 | gemergt | Doku: Traktanden 26 bis 33 | nur Doku |
| #28 | gemergt | Startbildschirm: Animation statt blauem Verlauf | ungetestet |
| #27 | gemergt | Doku: Traktandum 24 | nur Doku |
| #26 | gemergt | Doku: Patchnotes vom 27.11.2026 | nur Doku |
| #25 | gemergt | Nextcloud: Download-Link mit Ablaufdatum | nicht angegeben |
| #24 | gemergt | Foto-Verlauf, Zeitlimit, serielle Druckwarteschlange | nicht angegeben |
| #23 | gemergt | Doku: Traktandum 22 und PR-Stand | nur Doku |
| #14 | gemergt | Ergebnis ohne Scrollen, feinere Freistellung | Teils Tablet (siehe PR) |
| #13 | geschlossen, nicht gemergt | Webseite aus der Dokumentation (GitHub Pages) | nicht angegeben |
| #12 | gemergt | Foto-Hintergrund: Auswahl beim Fotografieren, Vorschau, Hinweise | Vorschau auf dem Tablet getestet |
| #11 | gemergt | Foto-Hintergrund (Personen freistellen), App-Icon | ungetestet |
| #10 | gemergt | README: Sonnhalde-Logo | nur Doku |
| #9 | gemergt | README: Fotos vom Aufbau | nur Doku |
| #8 | gemergt | Banner anpassbar (Text, Farben, Logo, Transparenz) | Titel gekürzt, Text nicht vollständig gelesen |
| #7 | gemergt | Anleitung: index.html mit Screenshots | ungetestet, PDF nicht neu erzeugt |
| #6 | gemergt | Banner anpassbar und Einrichtungsanleitung | ungetestet |
| #5 | gemergt | Doku: README für Dritte, docs/EINRICHTUNG.md | nur Doku |
| #4 | gemergt | Release-Workflow per Knopfdruck, docs/RELEASE.md | Release-Workflow nie ausgeführt |

Hinweis: Die Nummern #15 bis #22 fehlen in dieser Liste. Es sind keine Pull Requests (vermutlich Issues).

## 2. Funktionen, nach Themen

### Banner und Gestaltung (#6, #8, #14, #32)
- Banner mit Text links und rechts (je max. 28 Zeichen), vier Textfarben (Schwarz, Gold, Navy, Regenbogen), eigenes Logo, Transparenz 0 bis 100 %.
- Banner auch auf der digitalen Version, ein- und ausschaltbar (#6). Der frühere bunte Text-Sticker entfällt dafür.
- Emoji im Banner funktionieren (#14, Regenbogen zerriss sie vorher).
- Startbildschirm mit gezeichneter Animation statt blauem Verlauf, ausser wenn ein eigenes Bild gewählt ist (#28).
- Sonnhalde-Farben: Cream als Grundton, Sonnengelb `#F9B119` als Akzent mit Anthrazit-Schrift (#32, Entscheid vom 10.12.).

### Freistellung und Foto-Hintergrund (#11, #12, #14, #31)
- Personen werden auf dem Tablet mit ML Kit (`segmentation-selfie`) freigestellt und vor ein gewähltes Hintergrundbild gesetzt. Das Modell liegt in der App, es wird nichts hochgeladen (#11).
- Gäste können den Hintergrund beim Fotografieren wählen; die Vorschau ist halbtransparent (#12, auf dem Tablet getestet).
- Hinweise auf dem Ergebnis-Bildschirm bei Fehler, bei «keine Person erkannt» (unter 1 %) und bei «ganzes Bild als Person» (über 97 %). Dazu eine Diagnose-Zeile (#12). Seit #40 ist die Diagnose standardmässig aus.
- Zweiter Erkennungsdurchgang auf dem Personenausschnitt, Guided Filter, enge Schwellen 0.40 und 0.60 (#14, «mit echter Person: voll okay»).
- Haarmodell (TensorFlow Lite) abschaltbar. Es bringt auf dem Tablet fast nichts (0,03 bis 0,06 % des Bildes) und bleibt auf Wunsch drin (#14).
- Bei Gruppenfotos ist das Haarmodell ungelöst: der zweite Durchgang fällt bei mehreren Personen weg (#31, Traktandum 36).

### Ergebnis-Bildschirm und Gästeweg (#14, #40)
- Kein Scrollen mehr im Querformat (#14, auf dem Tablet getestet).
- Rückmeldung «Bitte lächeln und kurz stillhalten» im Countdown (#14).
- Paket 1 (#40, ungetestet): Der Knopf DRUCKEN entfällt, der Haken ✓ druckt direkt. Neue Haus-Taste zurück zum Start. Alle gelben Hinweise haben ein ✕. Töne (Tick, Auslösen, fertig, Fehler) als Schalter, die Tondateien fehlen aber noch und es gilt der Android-Rückfall.

### Foto-Verlauf, Zeitlimit und Druck (#24, #30, #33, #34)
- Foto-Verlauf im Reiter «Fotos»: letzte Fotos auf dem internen Speicher (`files/history/`). Standard 6 Fotos, höchstens 24 Stunden. Pro Foto: Vorschau, erneut drucken, erneut hochladen, exportieren, löschen. Löschen ist mit PIN geschützt (#24).
- Zeitlimit des Ergebnis-Bildschirms einstellbar, Standard 90 Sekunden, pausiert beim Drucken (höchstens 5 Minuten je Druckschritt) (#24).
- Druckwarteschlange: Der Druck liest das Foto vom Speicher, Aufträge laufen nacheinander, wartende Aufträge gehen nicht verloren (#24).
- Drucker-WLAN: «Erneut prüfen», «Drucker testen» und «Testdruck» wechseln selbst ins Drucker-WLAN, wenn der Schalter an ist. Die Automatik beim Start bleibt ohne Wechsel (#33).
- Zeitmessung je Druckschritt (Log-Präfix `Druckzeit`), Knopf «Messung ohne Papier», optional Auftragsstatus des Druckers abfragen (Standard aus) (#30).

### Nextcloud und Upload (#25, #36)
- Download-Links mit Ablaufdatum, Standard 12 Stunden, wählbar von 1 Stunde bis ohne Ablauf (#25).
- Nextcloud kennt nur ganze Tage. Die App rundet auf, der Link kann also bis zu einen Tag länger gelten als eingestellt (#25).
- Stundengenaues Widerrufen: nach jedem Upload werden Freigabe-Links eigener Fotos widerrufen (Schalter, standard an). Fotodateien werden nie gelöscht (#25).
- «Alle löschen» fragt, ob Nextcloud-Links gleichzeitig widerrufen werden (#36, Standard an). Bei Fehler wird trotzdem lokal gelöscht.

### Dokumentation und Release (#4, #5, #7, #9, #10, #13, #26, #27, #29, #31, #35, #37, #38, #39)
- Release-Workflow per Knopfdruck, `docs/RELEASE.md` (#4). **Der Workflow ist laut PR noch nie gelaufen.**
- `README.md` für Dritte neu, `docs/EINRICHTUNG.md` (#5), Einrichtungsanleitung als `docs/anleitung/index.html` mit eingebetteten Bildern (#7). Das PDF wurde **nicht** neu erzeugt.
- Webseite aus `README.md` und `docs/` über GitHub Pages (#13). **Nicht gemergt**; auf main gibt es kein `tools/build_site.py`.
- Traktanden-Doku in mehreren PRs (#23, #27, #29, #31, #35, #37), seit #38 mit Arbeitspaketen 1 bis 6.

## 3. Entscheide

- **Cream ist der Grundton, Sonnengelb der Akzent** (#32, #41). Sonnengelb `#F9B119`, Schrift Anthrazit `#282828`.
- **Traktanden nur als Paket umsetzen** (Regel vom 10.12., #38). Neue Wünsche bekommen «Paket N» in der Spalte «Stand».
- **Druck vor Upload** (#34) war als Massnahme gedacht, wurde aber **geschlossen, nicht gemergt**. Die Entscheidung dazu liegt bei der Nutzerperson.
- **Sollbild digital: 3:2 mit Banner im Bild**, nicht 900 x 765 (#39, Traktandum 47). Die Beispielbilder liegen in `docs/bilder/format-vergleich/`.
- **Haken druckt** (#40, Traktanden 44 und 34): Der Haken bedeutet nach dem Druck «fertig». Noch ungetestet, die Annahme steht im PR-Text.
- **Person-erkannt-Diagnose standardmässig aus** (#40, Traktandum 24). Mess- und Prüffunktionen bleiben im Code.
- **Nextcloud-Links mit Ablauf** (#25). Standard 12 Stunden.
- **Update-Prüfung nur mit eigener Prüfung**: `app/debug.keystore` liegt öffentlich im Repository. Wer APKs aus dem Netz lädt, braucht deshalb eine eigene Prüfung oder ein privates Release-Zertifikat (#23, Traktandum 22).

## 4. Messwerte

| Wert | Quelle | Bedingungen |
|---|---|---|
| 8,9 s Warten auf den Upload vor dem WLAN-Wechsel | #34 | Version 0.1.176, 1 Abzug |
| 2,5 s feste Pause nach dem Druck | #34 | dieselbe Messung; in #34 durch Warten auf Internet ersetzt, höchstens 8 s |
| Haarmodell: 0,03 bis 0,06 % des Bildes | #14 | Tablet, Einzelperson |
| Erkennungsschwellen 1 % und 97 % | #12 | Hinweise auf dem Ergebnis-Bildschirm |
| Foto-Verlauf: Standard 6 Fotos, 24 Stunden | #24 | Standardwerte, einstellbar |
| Zeitlimit Ergebnis: 90 Sekunden | #24 | Standardwert, einstellbar |

Die Messwerte vom 10.12. stammen laut #30 aus der Zeitmessung. Die Zahlen selbst stehen im PR-Text nur teilweise.

## 5. Offene Punkte

1. **Release-Workflow** (#4): noch nie ausgeführt. Der erste Lauf ist der Test.
2. **Töne** (#40): Tondateien fehlen (`res/raw/snd_*.mp3|ogg`).
3. **Haken-Logik** (#40): auf dem Tablet ungetestet. Verhalten bei Nachdruck und Fehler ist eine Annahme.
4. **Gruppenfotos und Haarmodell** (#31, Traktandum 36): offen, zuerst Gruppenfotos testen.
5. **Zeit im Drucker messen** (#30): der Schalter und `Get-Job-Attributes` sind nicht bestätigt; ob der WCMPlus das kennt, ist offen.
6. **PDF der Anleitung** (#7): muss neu erzeugt werden.
7. **Update-Prüfung** (#23): offen, nichts umgesetzt.
8. **Konfliktgefahr bei `docs/TRAKTANDEN.md`**: Nach jedem Merge kollidieren Tabellenzeilen in offenen PRs. Vor dem Eintragen immer `main` holen.
9. **Ungetestet auf dem Tablet**: #6, #7, #11, #28, #36, #40 laut PR-Text.

## 6. Hinweise zum Arbeitsverfahren

- Mehrere PRs haben Nummern-Kollisionen in `TRAKTANDEN.md` erzeugt (#30, #31, #37 mit denselben Nummern). #38 hat das aufgeräumt.
- PR #34 hat auf PR #30 aufgebaut. Nach einem Merge von #30 muss die Basis neu gesetzt werden.
- Einige frühe PR-Texte (#8, #9, #10, #27) sind knapp. Die Angaben dazu stammen aus dem Titel und dem Commit-Text.
