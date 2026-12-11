# PR-Chronik: alle Pull Requests des Repositories

Stand: 11.12.2026 (11:10 Uhr), gegen GitHub geprüft. Grundlage: alle 38 Pull Requests im Repository `everyday5631/FotoboxSH` (#1 bis #44, #52, #53;
die Nummern #15 bis #22 und #45 bis #51 sind Issues, z. B. Issue #18 in PR #25, die Copilot-Issues #45 bis #51 stehen in `docs/TRAKTANDEN.md`, Details F). Davon sind 34 gemergt,
2 geschlossen ohne Merge (#13, #34) und 2 offen (#41, #52).
Jeder Eintrag nennt die PR-Nummer, damit man die Quelle im GitHub-Verlauf wiederfindet.

Diese Datei ist für zwei Lesende geschrieben: für Menschen (Nutzerperson, Betreuung, neue Helfende) und für KI-Sitzungen,
die den Stand ohne Vorwissen verstehen müssen. Deshalb: jede Aussage mit PR-Nummer, Stand und Test-Angabe.

**Verwandte Dokumente:** Traktanden (Wünsche, Status): `docs/TRAKTANDEN.md`. Erkenntnisse vom 27.11.: `docs/ERKENNTNISSE-2026-11-27.md`.
Patchnotes vom 27.11.: `docs/PATCHNOTES-2026-11-27.md`. Gerätefakten und Entscheidungen: `docs/ENTWICKLUNG.md`.

**Legende Test-Stand**
- **Tablet**: auf dem Xiaomi-Tablet mit DNP QW410 getestet (laut PR-Text).
- **gebaut**: GitHub-Actions-Build grün, auf dem Tablet nicht geprüft.
- **Doku**: nur Text, kein App-Code.
- **ungetestet**: laut PR-Text weder gebaut noch geprüft, oder nur teilweise.

---

## 1. Zeitleiste

| Datum | PRs |
|---|---|
| 01.10.2026 | #1 |
| 02.10.2026 | #2, #3, #4, #5, #6, #7, #8 |
| 20.11.2026 | #9, #10 |
| 26.11.2026 | #11, #12, #13 |
| 27.11.2026 | #14, #23, #24, #25, #26 (Tag der grossen Sitzung) |
| 02.12.2026 | #27, #28, #29 |
| 03.12.2026 | #30, #31 |
| 10.12.2026 | #32 bis #39 (Traktanden-Tag mit Paketen) |
| 11.12.2026 | #40, #42, #43, #44, #53 (gemergt), #41, #52 und #56 (offen), Paket 3 (Drucker-Betrieb, siehe Ende von Abschnitt 2) |

Hinweis: Die Daten sind die Erstellungsdaten der PRs. Der Inhalt kann auf älteren Zweigen entstanden sein.

---

## 2. Die PRs im Einzelnen

Format je PR: **Titel** (Nummer, Stand, Datum, Zweig). Dann Inhalt, Test-Stand, Besonderheiten.

### Phase 1: Aufbau der App (Oktober 2026)

**#1: Android-App: WCMPlus-Verbindung, Sonnhalde-Banner, QR-Code-Download** (gemergt, 01.10., Zweig `claude/optimistic-babbage-uc9lut`)
- Erste Android-App, Kotlin und Jetpack Compose, im Sonnhalde-Design (Farben und Banner aus dem Repo `Se-Design`).
- WCMPlus-Verbindungstest per HTTP, Standard `http://localhost:8080`, im Setup einstellbar.
- QR-Code aus einem SharePoint-Link (einfügen oder «Teilen» aus SharePoint), Download als PNG nach `Downloads`, plus Teilen.
- GitHub-Actions-Workflow baut die Debug-APK.
- Stand damals: Die WCMPlus-API war unbekannt; `WcmClient` enthielt nur den Verbindungstest. Druckaufträge sollten folgen, sobald die Schnittstelle bekannt ist.
- Test: nicht gebaut und nicht getestet, weil in der Sitzung kein Android-SDK verfügbar war. Arial gibt es unter Android nicht, daher System-Sans-Serif.

**#2: Upload-Test mit Schritt-Diagnose und QR-Code zum Testfoto** (gemergt, 02.10., Zweig `claude/optimistic-babbage-uc9lut`)
- Nextcloud-Upload prüft vier Schritte einzeln: Verbindung, Anmeldung und Ordner, Upload, Freigabe-Link. Bei Fehler wird gemeldet, welcher Schritt scheiterte und warum.
- «Upload testen» im Setup zeigt bei Erfolg den Link und einen QR-Code zum Testfoto. Damit lässt sich der Weg mit dem Handy gegenprüfen. Gilt auch für das Power-Automate-Ziel.
- Adresse wird normalisiert: `https://` wird ergänzt, `/index.php` entfernt.
- `docs/nextcloud.md` bekommt eine Fehlertabelle.
- Test: nicht auf einem Gerät getestet. Der Test braucht ein Tablet mit Internet, nicht den Drucker-Hotspot.

**#3: Übergabe-Dokumentation für neue Sitzungen** (gemergt, 02.10., Zweig `claude/optimistic-babbage-uc9lut`)
- `CLAUDE.md` mit kurzen Arbeitsregeln für neue Claude-Sitzungen: Bauen über GitHub Actions, Tests auf dem Tablet, Git- und Release-Ablauf, Sicherheit.
- `docs/ENTWICKLUNG.md` mit Ablauf der App, Paketen, Gerätefakten (WCMPlus, QW410, Netz), Entscheidungen, Grenzen und offenen Punkten.
- Reine Doku, kein Code geändert.
- **Bedeutung:** Ab hier gibt es die Übergabe-Struktur, die bis heute gilt (CLAUDE.md, ENTWICKLUNG.md, TRAKTANDEN.md).

**#4: Release-Workflow per Knopfdruck und docs/RELEASE.md** (gemergt, 02.10., Zweig `claude/optimistic-babbage-uc9lut`)
- Neuer Workflow `.github/workflows/release.yml` (`workflow_dispatch`, Eingaben `tag` und `ref`). Baut die APK, setzt `versionName` aus dem Tag, prüft die APK und veröffentlicht ein GitHub-Release mit `Sonnhalde-Fotobox-<tag>.apk`, SHA-256 und Release-Notes. Verweigert vorhandene Tags.
- `app/build.gradle.kts`: `APP_VERSION` und `APP_VERSION_CODE` überschreibbar. Ohne Variablen bleibt alles wie bisher (`0.1.<Lauf-Nummer>`).
- `versionCode` im Release = letzte Lauf-Nummer von `build.yml` plus Lauf-Nummer des Release-Workflows.
- `docs/RELEASE.md`: Anleitung, einmalige GitHub-Einstellung, Zurückziehen, Versionsschema, offene Frage zum Release-Zertifikat.
- Test: nur YAML-Syntax lokal geprüft. **Der Release-Workflow wurde laut PR nie ausgeführt.** Der erste Lauf durch die Nutzerperson ist der Test.

**#5: Doku: README für Dritte neu, Einrichtungsanleitung (docs/EINRICHTUNG.md)** (gemergt, 02.10., Zweig `claude/docs-readme-einrichtung`)
- `README.md` neu für Erstleser: Funktionen, Voraussetzungen, Installation und Update, Fünf-Schritte-Einstieg, Verweise.
- Neu `docs/EINRICHTUNG.md`: Checkliste, Netz-Varianten, WCMPlus, Upload, Kiosk, Fehlersuche-Tabelle, Datenschutz, Wartung.
- Ungetestetes und Ungeklärtes ist im Text als «ungetestet» oder «offen» markiert. Menünamen gegen `SetupScreen.kt` geprüft. Nur Markdown, nicht gegen den Build geprüft.

**#6: Banner anpassbar (Text links/rechts, Farbe, Logo, Transparenz, digital) und Einrichtungsanleitung** (gemergt, 02.10., Zweig `claude/optimistic-babbage-uc9lut`)
- Banner im Setup, Reiter Konfiguration:
  - Text links und rechts, je höchstens 28 Zeichen, gleiche Schriftgrösse.
  - Textfarbe: Schwarz, Gold, Navy (Sonnhalde-Farben) oder Regenbogen.
  - Eigenes Logo (PNG oder JPG). «Standard-Logo» stellt das Sonnhalde-Logo wieder her.
  - Transparenz des Banner-Hintergrunds 0 bis 100 %. Bei 100 % liegt das Banner unter dem Foto wie bisher, darunter scheint das Foto durch.
  - Banner auch auf der digitalen Version (QR-Code und Download), ein- und ausschaltbar. Der bisherige bunte Text-Sticker entfällt dafür.
- Neue Einstellungen: `bannerTextLeft`, `bannerColor` (Standard navy), `bannerAlpha` (Standard 100), `bannerDigital` (Standard ein). Bestehende Einstellungen (`bannerText` = rechts) bleiben gültig.
- Einrichtungsanleitung für Dritte in `docs/anleitung/` (PDF und HTML).
- Test: ungetestet. Offen: Logo-Auswahl, Darstellung bei Transparenz, Lesbarkeit der Farben, Banner auf dem Download-Foto.
- Das PDF beschreibt noch den Stand 0.1.36 und kennt die neuen Banner-Optionen nicht.

**#7: Anleitung: index.html mit eingebetteten Screenshots** (gemergt, 02.10., Zweig `claude/new-session-g7pkpe`)
- `docs/anleitung/index.html` ersetzt durch die überarbeitete Fassung mit eingebettetem Logo und Screenshots. Eine einzelne Datei von etwa 9 MB.
- `docs/anleitung/README.md` angepasst.
- Die Datei lädt React über unpkg, also braucht das Öffnen Internet.
- Das PDF `Sonnhalde-Fotobox-Einrichtungsanleitung.pdf` wurde **nicht** neu erzeugt und entspricht noch der alten Fassung.
- Test: ungetestet.

**#8: Banner anpassbar: Text links/rechts, 4 Textfarben, eigenes Logo, Transparenz, Banner auf digitaler Version** (gemergt, 02.10., Zweig `claude/optimistic-babbage-uc9lut`)
- Inhaltlich dasselbe wie #6, als separater Titel und mit Commit-Text. Der PR-Text enthält nur den Titel und die Session-Angabe. Die Angaben oben stammen aus #6.

### Phase 2: README, Fotohintergrund, Ergebnis (20. bis 26. November)

**#9: README: Fotos vom Aufbau** (gemergt, 20.11., Zweig `readme-fotos`)
- Drei Fotos aus den Tests vom 19.11.2026 im README unter «So sieht es aus»: Timer-Bildschirm, Tablet auf dem DNP QW410, fertiger Abzug.
- Nur README und `docs/bilder`, kein Code.

**#10: README: Sonnhalde-Logo oben ergänzen** (gemergt, 20.11., Zweig `readme-logo`)
- Logo zentriert über dem Titel im README. Kopie mit weissem Hintergrund (`docs/bilder/sonnhalde-logo.png`), damit es im dunklen GitHub-Modus lesbar bleibt.
- Ergänzt #9, das ohne diesen Commit gemergt wurde.

**#11: Foto-Hintergrund (Personen freistellen) und App-Icon Sonnhalde-Bildmarke** (gemergt, 26.11., Zweig `claude/gifted-rubin-xf8v6r`)
- Foto-Hintergrund wie bei Teams: Im Setup (Konfiguration, «Foto – Hintergrund») wählt die Betreiberin oder der Betreiber ein Bild. Die Personen werden auf dem Tablet freigestellt (ML Kit `segmentation-selfie`, Modell in der App, ohne Internet, nichts wird hochgeladen) und vor das Bild gesetzt. Gilt für Druck und digitale Version.
- Eigene Bilder aus der Galerie hinzufügen oder löschen (inklusive EXIF-Drehung). Drei mitgelieferte Platzhalter in Sonnhalde-Farben unter `app/src/main/assets/backgrounds/`.
- Bei fehlendem Bild oder Fehler der Erkennung bleibt das Originalfoto.
- App-Icon: Sonnhalde-Bildmarke (gelb) auf Dunkelblau, inklusive Themed-Icon. Quelle `brand/vektor/Sonnhalde-Bildmarke-gelb.svg` im Repo `Se-Design`.
- README, `docs/BEDIENUNG.md`, `docs/ENTWICKLUNG.md` ergänzt.
- Test: gebaut, auf dem Tablet nicht geprüft.

**#12: Foto-Hintergrund: Auswahl beim Fotografieren, halbtransparente Vorschau, Hinweis bei Fehler** (gemergt, 26.11., Zweig `claude/gifted-rubin-xf8v6r`)
- Auswahl beim Fotografieren: Auf dem Kamera-Bildschirm erscheint unten in der Mitte «Hintergrund wählen» mit «Original» und allen Bildern. Die Wahl gilt für das nächste Foto. Beim Zurück zum Startbildschirm wird sie auf die Vorauswahl aus dem Setup zurückgesetzt. Schalter im Setup: «Gäste wählen den Hintergrund beim Fotografieren».
- Vorschau: Der gewählte Hintergrund liegt halbtransparent über dem Live-Bild. Freigestellt wird erst im fertigen Foto. **Auf dem Tablet getestet: funktioniert.**
- Hinweise auf dem Ergebnis-Bildschirm: Warnung bei Fehler, «keine Person erkannt» (unter 1 %), «ganzes Bild als Person» (über 97 %). Dazu eine Diagnose-Zeile (welcher Hintergrund galt, wie viel als Person erkannt), im Setup abschaltbar. Logcat-Tag `Fotobox`.
- Anlass: Auf dem Tablet kam bei einem Foto mit Person der Hintergrund nicht an, ohne Hinweis.
- Banner auf dem Ergebnis-Bildschirm: weisses Logo mit Zusatz (`Sonnhalde-Logo-Zusatz-hor-neg.png` aus dem Design-System) statt der Text-Wortmarke.
- **Offen:** Warum die Freistellung bei dem Foto mit Person keinen neuen Hintergrund ergab. Die Diagnose-Zeile soll das klären. Möglicherweise war kein Hintergrund gewählt.
- Test: Vorschau auf dem Tablet getestet. Diagnose-Zeile, neues Banner-Logo und die Ursache des Fehlers **nicht** getestet.

**#13: Webseite: Dokumentation automatisch auf GitHub Pages, Kategorie pro Seite** (**geschlossen, nicht gemergt**, 26.11., Zweig `claude/stoic-hopper-h7zvjy`)
- Geplant: `tools/build_site.py` baut `README.md` und `docs/**/*.md` zu einer statischen Seite mit Navigation nach Kategorien. Bilder, PDF und `docs/anleitung/index.html` werden unverändert kopiert. Links auf `.md` werden zu `.html`.
- Geplant: Workflow `.github/workflows/pages.yml`. Im PR nur bauen (Prüfung), nach dem Merge in `main` veröffentlichen.
- Geplant: Kategorie-Pflicht. Jede Seite braucht `category:` im Kopfblock, erlaubt: `bedienung`, `anbindung`, `entwicklung` (Liste in `docs/_site.json`).
- **Stand heute:** Nicht gemergt. Auf `main` gibt es weder `tools/build_site.py` noch `docs/_site.json`. Die Doku ist nicht automatisch veröffentlicht. Die Regel «Kategorie pro Seite» gilt deshalb für den heutigen Stand nicht.
- Für ein neues Anlaufen müsste der PR neu aufgesetzt werden.

**#14: Ergebnis ohne Scrollen, feinere Freistellung (zweiter Durchgang + Guided Filter)** (gemergt, 27.11., Zweig `claude/dazzling-thompson-fvlhl1`)
- Kein Scrollen mehr im Querformat auf dem Ergebnis-Bildschirm. **Tablet: gut sichtbar.**
- Feinerer Rand bei der Freistellung: zweiter Erkennungsdurchgang auf dem Personenausschnitt, Guided Filter, enge Schwellen 0.40 und 0.60 (`BackgroundRemover`, `MaskMath`). **Mit echter Person: «voll okay».**
- Haarmodell (`HairModel`, TensorFlow Lite, Modell `assets/models/hair_segmenter.tflite`), abschaltbar unter Konfiguration, Foto-Hintergrund, «Haarmodell verwenden». Es bringt auf dem Tablet fast nichts (0,03 bis 0,06 % des Bildes) und bleibt auf Wunsch der Nutzerperson drin.
- Emoji im Banner funktionieren (vorher zerriss der Regenbogen sie). Setup-Kopfleiste mit Logo, Kennzeichnung «ENTWICKLERMODUS» und echtem Ausschalten-Symbol. **Tablet: in Ordnung.**
- Rückmeldung für Gäste: «Bitte lächeln und kurz stillhalten» im Countdown. Nach dem Auslösen ein Bildschirm «Foto aufgenommen!» mit Fortschritt; Taps werden ignoriert. Diagnose-Zeile und Logcat zeigen die Dauer der Freistellung. **Nicht auf dem Tablet getestet.**
- Doku: `docs/ERKENNTNISSE-2026-11-27.md` (Stand, Messwerte, Entscheidungen, Traktandenliste, Testprotokoll), `docs/ENTWICKLUNG.md`, Prüfskripte `tools/maskcheck/`.
- Der Zweig enthält zusätzlich die Commits von #12.

**#23: Doku: Traktandum 22 (automatische Update-Prüfung) und aktueller PR-Stand** (gemergt, 27.11., Zweig `claude/dazzling-thompson-fvlhl1`)
- Neues Traktandum 22: automatische Update-Prüfung (Obtainium oder eigenständig in der App). Abwägung, Risiken und Fragen in `docs/ERKENNTNISSE-2026-11-27.md`, Abschnitt 9.3.
- Wichtigster Punkt: Das Signaturzertifikat `app/debug.keystore` liegt öffentlich im Repository. Eine Update-Funktion, die APKs aus dem Netz lädt, braucht deshalb eine eigene Prüfung oder ein privates Release-Zertifikat.
- PR-Stand nachgezogen: #12 und #14 gemergt, `main` bei `c347c24`, Build-Lauf 127, App zeigt Version 0.1.127. `dev-build` ist ein laufend überschriebenes Pre-Release.
- `docs/START-NEUER-CHAT.md` angepasst.
- Nur Doku. Nichts getestet.

**#24: Foto-Verlauf, einstellbares Zeitlimit, serielle Druckwarteschlange (Traktandum 16, 17, 6)** (gemergt, 27.11., Zweig `claude/festive-lamport-h0abxg`)
- Block A der vereinbarten Arbeitsreihenfolge (Traktanden 16, 17, 6) plus zwei Kleinigkeiten vom Tablet-Test.
- **Foto-Verlauf** (Reiter «Fotos» im Setup): Druck- und digitale Version der letzten Fotos auf dem internen Speicher (`files/history/`). Standard 6 Fotos, höchstens 24 Stunden, beides einstellbar. Das älteste Foto fällt hinaus. Wartende oder laufende Druckaufträge werden nie gelöscht.
- Pro Foto: Vorschau, erneut drucken, erneut hochladen (neuer QR-Code), exportieren (`Downloads/Fotobox`), löschen (einzeln und alle, mit PIN).
- **Zeitlimit** des Ergebnis-Bildschirms einstellbar, Standard 90 Sekunden. Pausiert beim Drucken, höchstens 5 Minuten je Druckschritt.
- **Druck als Pflicht:** Der Druck liest das Foto vom Speicher. Aufträge laufen nacheinander. Wartende Aufträge werden nach einem Neustart nachgeholt. Ein unterbrochener Druck wird als «Fehler» markiert, nicht automatisch wiederholt. Bei Fehler bis zu 2 Wiederholungen mit je 1 Abzug. Druckfehler sind im Reiter «Fotos» sichtbar («(!)»).
- **Abzug-Grenze** (Fund beim Tablet-Test): pro Foto höchstens 3 Abzüge. Der Druckknopf ist während und nach dem Drucken grau. Vorher liess sich «Drucken» beliebig oft tippen.
- Behoben: Ein spät fertiger Upload oder Druck eines früheren Fotos kann den Zustand des nächsten Gasts nicht mehr überschreiben.
- Oberfläche: Splashscreen mit echtem Sonnhalde-Logo. Setup-Reiter neu geordnet, links technisch, rechts Alltag: System, Drucker, QR und Upload, Kamera, Ablauf, Aussehen, Fotos. Haarmodell und Diagnose-Zeile liegen jetzt unter «System».
- Test: Build 0.1.143 und 0.1.144 grün. Tablet: Die Nutzerperson meldet «ging alles super», ohne Einzelpunkte. **Ungetestet:** der Druck selbst, die Wiederholungen bei Fehler und das Nachholen wartender Aufträge nach einem Neustart (Fotopapier knapp, Druck zuletzt).
- Die Screenshots in `docs/anleitung` zeigen noch die alte Reiter-Aufteilung.

**#25: Nextcloud: Download-Link mit Ablaufdatum (Standard 12 Stunden, einstellbar)** (gemergt, 27.11., Zweig `claude/bold-heisenberg-u6lbb4`)
- Teil von Traktandum 21 und Issue #18 (Nextcloud-Freigabe ohne Ablauf). Bewusst klein gehalten, damit sie nicht mit #24 kollidiert. Ein Probe-Merge mit #24 lief ohne Konflikt.
- Jeder Download-Link (QR-Code) bekommt ein Ablaufdatum (`expireDate` der OCS-Share-API). Standard **12 Stunden**.
- Einstellbar im Setup: 1 Stunde, 6 Stunden, 12 Stunden, 24 Stunden, 2 Tage, 7 Tage oder ohne Ablauf.
- **Grenze von Nextcloud:** Das Ablaufdatum kennt nur ganze Tage. Die App rundet auf, sodass der Link nie früher abläuft als eingestellt. Er kann bis etwa einen Tag länger gelten.
- **Stundengenau** (Schalter, standardmässig an): Nach jedem erfolgreichen Upload widerruft die App im Hintergrund die Freigabe-Links eigener Fotos (`foto-<ms>.jpg`, `test-<ms>.jpg`) im Upload-Ordner, die älter als die Frist sind. Alter laut Server, höchstens 50 pro Durchgang, nie im Hauptverzeichnis. **Die Fotos selbst bleiben in Nextcloud.**
- Logcat (Tag `Fotobox`): «Nextcloud-Freigabe laeuft ab: …» zeigt das Ablaufdatum laut Server. «Nextcloud: N Freigaben im Ordner, M abgelaufene Links widerrufen» zeigt das Aufräumen.
- Doku: `docs/nextcloud.md`, `docs/EINRICHTUNG.md`.
- **Test: nicht auf dem Tablet und nicht gegen einen echten Nextcloud-Server getestet.** Ungeprüft: ob der Server das Datum annimmt, wann genau der Link abläuft, und das Widerrufen.

**#26: Doku: Patchnotes vom 27.11.2026** (gemergt, 27.11., Zweig `claude/modest-cray-qpya8b`)
- Neue Datei `docs/PATCHNOTES-2026-11-27.md`: alle Änderungen vom 27.11. aus vier Chats, mit Stand der PRs, Entscheidungen, neuen Traktanden und Chronologie.
- Jeder Abschnitt trennt «gebaut», «auf dem Tablet bestätigt» und «ungetestet».
- Nur Doku.

### Phase 3: Traktanden-Doku, Startbildschirm, Druckzeit (2. und 3. Dezember)

**#27: Doku: Traktandum 24 (Person-erkannt-Meldung ausblenden)** (gemergt, 02.12., Zweig `claude/nifty-curie-rzdxt9`)
- Neues Traktandum 24 in `docs/ERKENNTNISSE-2026-11-27.md`: Meldung «Person erkannt» standardmässig ausblenden, nur im Entwicklermodus sichtbar.
- Nur Doku.

**#28: Startbildschirm: Animation statt blauem Verlauf** (gemergt, 02.12., Zweig `claude/pensive-darwin-hsabm9`)
- Neu: `ui/StartBackground.kt`, eine gezeichnete Animation (Canvas, keine Bilddateien): warmer Goldverlauf, langsam drehende Sonnenstrahlen oben rechts, treibende Lichtflecken, aufsteigende Lichtpunkte. Nahtlose 48-Sekunden-Schleife.
- `WelcomeScreen`: Ohne eigenes Hintergrundbild (weder im Setup gewählt noch `start_background.jpg`) läuft die Animation statt des blauen Verlaufs. Ein Bild hat weiterhin Vorrang. Der Abdunkel-Verlauf unten ist warm-dunkel.
- Doku: `docs/ENTWICKLUNG.md`, `README.md`.
- Test: gebaut. **Nicht auf dem Tablet getestet** (Aussehen, Lesbarkeit der weissen Schrift, Ruckeln, Akku und Wärme im Dauerbetrieb).

**#29: Doku: Traktanden 26 bis 33** (gemergt, 02.12., Zweig `claude/nifty-curie-rzdxt9`)
- Neue Traktanden 26 bis 33 in `docs/TRAKTANDEN.md` mit Einzelheiten in «Details D» bis «Details I». Verknüpfung mit den Traktanden 9 und 22.
- Nur Doku.
- Die Details sind: D Startknopf (26), E Corporate Branding (27), F Issues, Robustheit und Sicherheit (28, 29), G echte Release-APK (30), H weitere Upload-Ziele (31), I offenes Repository und Clean-Room (32, 33).

**#30: Druck-Zeitmessung (Traktandum 35)** (gemergt, 03.12., Zweig `claude/kind-cori-f1mzdy`)
- Zeitmessung für das Drucken (Traktandum 40, «Druck zu langsam»). **Noch ohne Änderung am Druckverhalten.**
- Stoppuhr je Druckschritt ab dem Tippen (Log-Präfix `Druckzeit`, Tag `Fotobox`) und je Foto im Reiter «Fotos».
- Reiter «Drucker»: Knopf «Messung ohne Papier». Er prüft WLAN-Wechsel, Suche je Pfad, fünf Antwortzeiten, Signal und Rückkehr ins Internet.
- Schalter, standardmässig aus: nach dem Senden den Auftragsstatus des Druckers abfragen (Zeit im Drucker selbst).
- Test: gebaut. Auf dem Tablet eingesetzt. Die Messwerte vom 10.12. stammen daraus. Offen: der Schalter «Zeit im Drucker messen» und `Get-Job-Attributes`. Ob der WCMPlus `Get-Job-Attributes` kennt, ist nicht bestätigt.
- Stand 10.12.: `main` eingemerged. `testPrinterWifi` entfällt, weil `main` das Drucker-WLAN jetzt in `testPrinter` erledigt. «Messung ohne Papier» bleibt.

**#31: Traktandum 36: Besseres Haarmodell für mehrere Personen** (gemergt, 03.12., Zweig `claude/project-thread-jpnsmn`)
- Nur Doku. Neues Traktandum 36 in `docs/TRAKTANDEN.md`, Abschnitt «Details K».
- Ist-Stand aus dem Code: Das Haarmodell läuft auf das ganze Bild gestaucht, der zweite Durchgang fällt bei Gruppen weg, es gibt eine gemeinsame Maske.
- Vorschlag: zuerst Gruppenfotos testen. Dann Haarmodell pro Kopf, zweiter Durchgang pro Person, eventuell anderes Modell. Offene Fragen stehen im Abschnitt.
- Nummern: #30 trägt Traktandum 35 und «Details J», deshalb hier 36 und «Details K». Später umnummeriert.

**#32: Entwicklermodus aufräumen, Sonnengelb als Hauptton (Traktandum 35)** (gemergt, 10.12., Zweig `claude/entwicklermodus-aufraeumen`)
- Grundton Cream: Kopfleiste im Setup cremefarben mit farbigem Logo, Sonnengelb-Linie darunter, Reiter dunkelblau, Statusleiste hell mit dunklen Symbolen.
- Akzent: Sonnengelb `#F9B119` mit Anthrazit-Schrift `#282828` statt Gold oder Dunkelblau. Gilt für Primärknöpfe, aktiven Reiter, Kennzeichnung «ENTWICKLERMODUS», Abschnittslinie, Regler, gewählte Hintergrund-Kachel und den Start-Knopf. Das löst die dunkle Schrift auf dem Start-Knopf (Traktandum 26).
- Schriftfarbe der Knöpfe ist jetzt ausdrücklich gesetzt. Gesperrte Knöpfe grau.
- Reiter «Aussehen» in der Reihenfolge des Gästewegs: Startbildschirm, Foto-Hintergrund, Banner. Klarere Bezeichnungen («Startbild», «Foto-Hintergrund»).
- Aufgeräumt: tote Einstellung `printMedia` entfernt (Verhalten des Druckauftrags unverändert). `statusPath`, `token` und `printerUri` im Reiter «Drucker» unter «Erweitert».
- Test: nicht angegeben.
- **Entscheid 10.12.:** Cream ist der Grundton, Sonnengelb der Akzent.

**#33: Drucker-WLAN automatisch bei Prüfung und Druckertests** (gemergt, 10.12., Zweig `claude/project-thread-28fgfz`)
- Problem: «Erneut prüfen» im Reiter «Drucker» war nutzlos, weil die Drucker-WLAN-Einstellung weiter unten stand und die Prüfung nie dorthin wechselte.
- «Erneut prüfen», «Drucker testen» und «Testdruck» verbinden jetzt selbst mit dem Drucker-WLAN, wenn der Schalter «Zum Drucken ins Drucker-WLAN wechseln» an ist. Gemeinsamer Helfer `withPrinter` im ViewModel, serialisiert mit Druckaufträgen über `printLock`.
- Die Drucker-WLAN-Einstellungen stehen jetzt über der Verbindungsanzeige. Der Knopf «Drucker-WLAN testen» entfällt, ersetzt durch «Drucker testen».
- Automatische Prüfung beim App-Start und nach Speichern bleibt ohne WLAN-Wechsel.
- Test: nicht angegeben.

**#34: Druck beschleunigen: zuerst drucken, Upload danach (Traktandum 35)** (**geschlossen, nicht gemergt**, 10.12., Zweig `claude/project-thread-u46a7d`)
- Gemessen mit Version 0.1.176, ein Abzug: 8,9 Sekunden Warten auf den Upload vor dem WLAN-Wechsel, 2,5 Sekunden feste Pause nach dem Druck.
- Geplant: Nur bei WLAN-Wechsel mit Auto-Druck wartet der Druck nicht mehr auf den Upload. Nach dem Druck, auch bei Fehler, wartet die App auf Internet und lädt hoch, bis zu 3 Versuche. Der QR-Code erscheint später.
- Upload geht nicht verloren: Foto und Verlaufs-Nummer werden festgehalten. Scheitert der Upload, nachdem der Gast weitergegangen ist, kommt das Foto in die Warteschlange.
- Feste Pause 2,5 Sekunden ersetzt durch Warten auf «Internet wieder da», höchstens 8 Sekunden, sofort weiter, wenn schon da.
- **Stand:** Geschlossen ohne Merge. Auf Wunsch der Nutzerperson nicht wieder öffnen. Der Code bleibt auf dem Zweig.
- Test: ungetestet.

**#35: Traktanden 36 bis 38: QR-Upload aus, ZIP-Export, Alle im Verlauf** (gemergt, 10.12., Zweig `claude/project-thread-mbvzet`)
- Nur Doku. Drei neue Wünsche vom 10.12. in `docs/TRAKTANDEN.md`:
  - 36: QR-Upload komplett abschaltbar.
  - 37: Bulk-Export des Verlaufs als ZIP.
  - 38: «Alle» statt nur 20 Fotos im Verlauf.
- Details und offene Fragen in «Details J». Nichts umgesetzt oder getestet.

**#36: Alle löschen: Nextcloud-Links optional widerrufen** (gemergt, 10.12., Zweig `claude/project-thread-jarnhw`)
- «Alle löschen» im Reiter «Fotos» zeigt im Bestätigungsdialog ein Häkchen «Download-Links in Nextcloud gleichzeitig widerrufen». Standard an, nur sichtbar, wenn Fotos einen Link haben.
- Neu `NextcloudUploader.revokeLinks`: widerruft nur öffentliche Links (shareType 3) eigener Fotos im Upload-Ordner, zugeordnet über den Link-Token. Fotodateien in Nextcloud werden nie gelöscht.
- Bei Fehler oder fehlender Nextcloud-Einrichtung wird trotzdem lokal gelöscht und eine Meldung gezeigt.
- Einzelnes «Löschen» bleibt unverändert, nur lokal.
- Doku: `BEDIENUNG.md`, `TRAKTANDEN.md` (Nr. 36).
- Test: nicht kompiliert und nicht auf dem Tablet getestet, nach PR-Text.

**#37: Traktandum 39: zwei Konfigurationen** (gemergt, 10.12., Zweig `claude/project-thread-mbvzet`)
- Nur Doku. Traktandum 39: zwei Konfigurationen (Sonnhalde plus eine weitere) mit «Details K» in `docs/TRAKTANDEN.md`.
- Nichts umgesetzt oder getestet.
- Die Nummern 43 bis 45 aus diesem PR (laut Memory) kamen durch #38 in `main`.

**#38: Traktanden aufräumen: 6 Arbeitspakete** (gemergt, 10.12., Zweig `claude/project-thread-j0ggpg`)
- Neue Übersicht «Arbeitspakete» (6 Pakete) in `docs/TRAKTANDEN.md`. In der Tabelle steht je Traktandum «Paket n».
- Enthält die Doku-Änderungen aus #37 (Traktanden 43 bis 46) und #31 (Traktandum 42), dazu Traktandum 40 und «Details K» aus #30, damit die Nummern nicht mehr kollidieren.
- **Regel vom 10.12.:** Traktanden nur als Paket umsetzen, nie einzeln.

**#39: Traktandum 47: Beispielbilder zum Format der digitalen Version** (gemergt, 10.12., Zweig `claude/project-thread-mbvzet`)
- Nur Doku. Zwei Beispielbilder von Müller Urs unter `docs/bilder/format-vergleich/`, Auswertung in Traktandum 47, «Details R».
- Die digitale Version ist 900 x 765 (4:3-Foto plus Banner darunter). Die ältere Version ist 3:2.
- **Entscheid:** Sollbild digital = älteres Breitbild 3:2 mit Banner im Bild, nicht 900 x 765.

### Phase 4: Jüngste PRs (11. Dezember)

**#40: Paket 1: Haken druckt, Haus-Taste, Hinweise, Töne** (gemergt, 11.12., Zweig `claude/project-thread-8b2ly1`)
- Paket 1 «Gästeweg und Oberfläche», Traktanden 44, 34, 46, 24, 25, 8. Die Traktanden 26 und 41 waren schon in #32.
- Traktand 44 und 34, Haken druckt: Der Knopf «DRUCKEN» entfällt. Anzahl wählen, Haken ✓ drücken, es wird gedruckt. Neu unten links eine Haus-Taste (zurück zum Start ohne Druck).
- Traktand 46: Alle gelben Hinweise haben ein ✕. Ergebnis: bis zum nächsten Foto weg.
- Traktand 24: «Person erkannt»-Diagnose standardmässig aus. Ein alt gespeichertes «ein» gilt nicht mehr. Auch die Warnungen «Keine Person erkannt» und «Hintergrund nicht erkannt» erscheinen nur mit Diagnose. Mess- und Prüffunktionen bleiben im Code.
- Traktand 25: Schalter «Mitgelieferte Hintergründe anbieten» im Reiter «Aussehen».
- Traktand 8: Töne (Tick, Auslösen, fertig, Fehler) als Schalter im Reiter «Ablauf». Tondateien fehlen noch; Ablage unter `res/raw/snd_*.mp3|ogg`. Bis dahin Android-Töne als Rückfall.
- Annahme Haken nach dem Druck: Der Bildschirm zeigt «Ihr Foto wird gedruckt», der Haken bedeutet dann «fertig». Sind noch Abzüge möglich und man ändert die Anzahl, druckt der Haken wieder. Bei Druckfehler druckt er nochmals. Während des Druckens ist er grau.
- Test: Build grün. **Auf dem Tablet getestet (Müller Urs, 11.12., Version ab 0.1.279): «funktioniert alles»**, nicht nach Punkten aufgeschlüsselt. Töne: Tick, Auslöse-Ton, Fehlerton; der Fertig-Ton entfiel nach Rückmeldung. Die Tondateien fehlen weiterhin, Android-Töne bleiben dauerhaft als Rückfall (Müller Urs: «okay»). Quelle: `docs/TRAKTANDEN.md`.

**#41: Theme: Kommentar zu Sonn.Sun korrigiert (Akzent statt Hauptton)** (**offen**, 11.12., Zweig `claude/theme-kdoc-akzent`; unverändert offen, reiner Kommentar)
- Der Kommentar zu `Sonn.Sun` in `Theme.kt` nannte Sonnengelb noch «Hauptton der Marke». Korrigiert auf: Cream ist der Grundton, Sonnengelb der Akzent (Entscheid vom 10.12.).
- Nur ein Kommentar, keine Verhaltensänderung, keine Farbwerte geändert.

**#42: Doku: PR-Chronik der letzten 30 PRs, Regel in CLAUDE.md** (gemergt, 11.12., Zweig `claude/project-thread-4gmkon`)
- `CLAUDE.md`: Regel, dass alles Dokumentierbare unter `docs/` festgehalten wird.
- Diese Datei (`docs/PR-CHRONIK.md`). Erste Fassung nur für die letzten 30 PRs, jetzt erweitert auf alle.

**#43: Paket 2: Verlauf, Upload, Aufräumen** (gemergt, 11.12., Zweig `claude/project-thread-f5pef1`)
- Traktanden 5, 7, 19, 36, 37, 38, 47 (21 war schon gebaut). Upload und QR-Code abschaltbar (von Hand im Entwicklermodus trotzdem möglich), ZIP-Export von Verlauf und Warteschlange mit Warte- und Ergebnisfenster, «Alle»/«unbegrenzt» im Verlauf mit Speicherschutz und Speicheranzeige, Digitalbild 3:2 in voller Kameraauflösung (JPEG 100), Upload-Warteschlange automatisch senden, Löschregel.
- Test: **Tablet** (Müller Urs, 11.12., Version 0.1.286): alles bestanden; die Löschregel nach 7 Tagen wurde nicht abgewartet. Details und Annahmen: `docs/TRAKTANDEN.md`, «Details U».
- Nach dem Merge angelegte Copilot-Issues zu diesem PR: #49, #50, #51 (Upload-Warteschlange bei Update und Zielwechsel, Upload-Wege koordinieren, Verlauf bei «Alle»). Offen, nicht bearbeitet (Paket 5, Traktandum 28).

**#44: UX-Analyse und UI-Optimierung (Gästeweg, ZIP-Rückmeldung)** (gemergt, 11.12., Zweig `claude/project-thread-2uxi1u`)
- Traktandum 51 und Farben aus 48. Analyse `docs/UX-ANALYSE-2026-12-11.md` (Befunde G1–G13, P1–P5, Vorschläge V1–V7, Testplan).
- Kamera: Hinweis zum Auslösen, grösserer Zurück-Knopf. Ergebnis: beschrifteter Haken («Drucken», «Bitte warten», «Fertig»), grosse «−/+»-Knöpfe, keine technischen Fehlertexte mehr für Gäste (Grund bleibt im Verlauf), Haus als Pille «Zum Start», feste Höhe für Statuszeilen. V2 Vorwarnung vor dem Zeitlimit und V3 Ladeanzeige für den QR-Code gebaut.
- Gästefarben: Logo-Gold durch Sonnengelb ersetzt. Ergebnis und Warte-Bildschirm auf Cream mit Sonnengelb. Personal: Druckertest mit zugeklappten Details. Mess- und Prüffunktionen unverändert.
- Entscheide (Müller Urs, 11.12.): V1 Pille bleibt, V4 Start-Knopf bleibt weiss («Sonnengelb ist verwirrend»), V5 Haus bleibt als Pille. V6 und V7 nicht gebaut (Traktandum 52).
- Test: **Tablet** (Müller Urs, 11.12., Stand `11d379b`): Farben, Pille und Cream-Umstellung gut befunden, «alles gut».

**#52: Eigene Hintergrundbilder löschen (Traktandum 51)** (**offen**, 11.12., Zweig `claude/project-thread-rfamzs`)
- Eigene Foto-Hintergründe lassen sich von jeder Kachel aus löschen («✕», danach Rückfrage); mitgelieferte bleiben nicht löschbar. Nur `SetupScreen.kt`. Details und Eintrag stehen in diesem PR selbst (Löschen-Thread), hier nichts doppelt.
- Test: gebaut, **auf dem Tablet ungetestet**. Hinweis: Die Traktandum-Nummer 51 kollidiert mit der UX-Analyse (ebenfalls 51), beim Zusammenführen prüfen.

**#53: Doku: UX-Entscheide, Traktandum 52 (V6, V7) vormerken** (gemergt, 11.12., Zweig `claude/project-thread-2uxi1u`)
- Nur Doku: V4 entfällt, V6 (grössere Setup-Schriften) und V7 (Erfolgsmeldungen blenden sich aus) als Traktandum 52 vorgemerkt, nicht gebaut.

**Paket 3: Drucker-Betrieb** (Entwurf-PR, 11.12., Zweig `claude/project-thread-pnklgs`; Nummer steht im PR)
- Traktanden 20, 40, 45, 13. Drucker pausieren und freigeben (mit Statusprüfung, Gast sieht nichts), Doppeldruck-Schutz bei ungewisser Auftragsannahme (Issue #46), gemerkte Warteschlange, Schalter «schnelle Rückkehr» (Standard aus), Dauertest ohne Papier. Kabel (45) bewusst nicht gebaut.
- Test: gebaut (Build in Actions), **auf dem Tablet ungetestet**. Papiersparende Testliste in `docs/TRAKTANDEN.md`, «Details X». Zugleich dieser Chronik-Nachtrag zu #40 bis #53.


**#56: Haarmodell mit Stufenwahl (Traktandum 42, Paket 6)** (**offen**, Entwurf, 11.12., Zweig `claude/project-thread-vhji6r`)
- Setup, Reiter «System»: vier Stufen statt des Schalters «Haarmodell verwenden»: **Kein Modell**, **Basis-Modell** (bisheriges `hair_segmenter`, Standard), **Erweitertes Modell** (zusätzlich MediaPipe `selfie_multiclass_256x256`, 16 MB) und **Premium-Modell** (MODNet, 26 MB, Portrait-Matting, plus Basis). Ein alter Schalterwert wird einmalig übernommen; nicht gebrauchte Modelle werden freigegeben. Namen nach Wunsch von Müller Urs (11.12.): «Jetziges Modell» passte nicht mehr, wenn es nicht das aktuelle ist.
- BiRefNet lite bewusst nicht gebaut (nur ONNX mit 114/224 MB, Laden plus erstes Bild über 2 Minuten auf dem Cloud-Rechner, abgebrochen). Begründung und Modellvergleich: `docs/HAARMODELL.md`, `docs/TRAKTANDEN.md` «Details Z».
- Modelle als Assets (+41,8 MB im Repository); APK-Zuwachs und Laufzeit auf dem Tablet **nicht gemessen**.
- Test: Build grün. **Tablet** (Müller Urs, 11.12.): Stufen ausprobiert, Premium-Modell «braucht lang, aber wirklich gut», deutlicher Unterschied, vor allem blonde Haare auf hellem Hintergrund. Gruppenfotos nicht getestet.

---

## 3. Funktionen des heutigen Stands (nach Bereichen)

Stand 11.12.2026, aus den PRs zusammengetragen. Was davon auf dem Tablet bestätigt ist, steht bei den PRs oben.

**Gästeweg**
- Start mit gezeichneter Animation (#28) oder eigenem Startbild.
- Foto-Hintergrund: Auswahl beim Fotografieren (#12), Freistellung mit ML Kit und Haarmodell (#11, #14).
- Countdown mit Rückmeldung «Bitte lächeln» und Bildschirm «Foto aufgenommen!» (#14).
- Ergebnis ohne Scrollen (#14). Haken druckt (#40, gemergt). Haus-Taste (#40, gemergt).

**Druck**
- Druckwarteschlange seriell, Foto vom Speicher, Wiederholung bei Fehler mit bis zu 2 Wiederholungen (#24).
- Abzug-Grenze 3 je Foto (#24).
- Drucker-WLAN-Wechsel bei Prüfung und Testdruck (#33).
- Zeitmessung und Messung ohne Papier (#30). Diese Funktionen bleiben im Code (Vorgabe).
- Paket 3 (Entwurf, ungetestet): Drucker pausieren/freigeben, kein automatisches Wiederholen bei ungewisser Annahme, Dauertest ohne Papier.

**Upload und Nextcloud**
- Upload-Test mit Schritt-Diagnose (#2).
- Freigabe-Links mit Ablauf, Standard 12 Stunden (#25), stundengenaues Widerrufen.
- «Alle löschen» mit optionalem Widerruf der Links (#36).

**Verlauf**
- Foto-Verlauf der letzten Fotos, Standard 6 Fotos und 24 Stunden (#24), mit erneut drucken, erneut hochladen, exportieren, löschen.

**Banner und Gestaltung**
- Banner mit Text links und rechts, Farben, Logo, Transparenz, digital (#6, #8).
- Sonnhalde-Farben: Cream Grundton, Sonnengelb Akzent (#32, #41).
- App-Icon Sonnhalde-Bildmarke (#11).

**Setup und Bedienung**
- Reiter neu geordnet: System, Drucker, QR und Upload, Kamera, Ablauf, Aussehen, Fotos (#24, #32).
- Entwicklermodus mit ENTWICKLERMODUS-Kennzeichnung (#14, #32).

**Release**
- Release-Workflow per Knopfdruck (#4). Noch nie ausgeführt.

---

## 4. Entscheide (mit PR-Nummer)

| Entscheid | PR | Datum |
|---|---|---|
| Einrichtungsanleitung für Dritte in `docs/` führen | #5, #6, #7 | 02.10. |
| Cream ist Grundton, Sonnengelb Akzent (Hex `#F9B119`, Schrift `#282828`) | #32, #41 | 10.12. |
| Traktanden nur als Paket umsetzen | #38 | 10.12. |
| Sollbild digital = 3:2 mit Banner im Bild, nicht 900 x 765 | #39 | 10.12. |
| Haken druckt, Haus-Taste, Hinweise mit ✕ | #40 (gemergt) | 11.12. |
| Start-Knopf bleibt weiss, Haus als Pille, V6/V7 später | #44, #53 | 11.12. |
| Ergebnis und Warte-Bildschirm auf Cream mit Sonnengelb | #44 | 11.12. |
| Tondateien fehlen weiter, Android-Töne dauerhaft als Rückfall | #40 | 11.12. |
| Person-erkannt-Diagnose standardmässig aus | #27 (Traktandum 24), #40 | 02.12., 11.12. |
| Nextcloud-Links mit Ablauf, Standard 12 Stunden | #25 | 27.11. |
| Haarmodell bleibt, aber abschaltbar | #14 | 27.11. |
| Mess- und Prüffunktionen bleiben dauerhaft im App-Code | #30 (Vorgabe vom 10.12.) | 10.12. |
| PR #34 nicht wieder öffnen | #34 (geschlossen) | 10.12. |
| Update-Prüfung nur mit eigener Prüfung oder privatem Release-Zertifikat | #23 (Traktandum 22) | 27.11. |

---

## 5. Messwerte

| Wert | Quelle | Bedingungen |
|---|---|---|
| 8,9 s Warten auf den Upload vor dem WLAN-Wechsel | #34 | Version 0.1.176, ein Abzug |
| 2,5 s feste Pause nach dem Druck | #34 | dieselbe Messung |
| Haarmodell: 0,03 bis 0,06 % des Bildes | #14 | Tablet |
| Erkennungsgrenzen: unter 1 % keine Person, über 97 % ganzes Bild | #12 | Hinweise auf dem Ergebnis-Bildschirm |
| Schwellen Freistellung 0.40 und 0.60 | #14 | Mit echter Person: «voll okay» |
| Foto-Verlauf: Standard 6 Fotos, 24 Stunden | #24 | einstellbar |
| Zeitlimit Ergebnis: 90 Sekunden | #24 | einstellbar, pausiert beim Drucken |
| Abzüge je Foto: höchstens 3 | #24 | Fund beim Tablet-Test |
| Nextcloud-Ablauf: nur ganze Tage, Rundung nach oben | #25 | Nextcloud-Grenze |
| Widerruf: höchstens 50 Links je Durchgang | #25 | nicht gegen Server getestet |
| Startanimation: Schleife 48 Sekunden | #28 | nicht auf dem Tablet geprüft |
| Druckzeiten je Schritt | #30 | Messung auf dem Tablet, Messwerte vom 10.12. |
| Bildformat digital: 900 x 765 (alt 3:2) | #39 | Beispielbilder in `docs/bilder/format-vergleich/` |

---

## 6. Offene Punkte

1. **Release-Workflow** (#4): noch nie ausgeführt. Der erste Lauf ist der Test.
2. **Foto-Hintergrund-Fehler** (#12): Ursache offen, warum ein Foto mit Person keinen neuen Hintergrund bekam.
3. **Töne** (#40): Tondateien fehlen (`res/raw/snd_*.mp3|ogg`).
4. **Haken-Logik** (#40): am 11.12. auf dem Tablet getestet («funktioniert alles»), Nachdruck und Fehlerfall nicht einzeln aufgeschlüsselt.
5. **Gruppenfotos und Haarmodell** (#31, Traktandum 36): zuerst Gruppenfotos testen.
6. **Zeit im Drucker messen** (#30): Schalter und `Get-Job-Attributes` nicht bestätigt.
7. **Nextcloud-Ablauf und Widerruf** (#25): nicht gegen echten Server getestet.
8. **PDF der Anleitung** (#6, #7): muss neu erzeugt werden, zeigt noch 0.1.36.
9. **Update-Prüfung** (#23): offen, nichts umgesetzt.
10. **Webseite aus der Dokumentation** (#13): nicht gemergt. Stand heute gibt es keinen automatischen Doku-Build.
11. **Druck vor Upload** (#34): geschlossen, nicht wieder öffnen.
12. **Ungetestet auf dem Tablet**: #6, #7, #11, #25, #28, #34, #36 laut PR-Text; #52 (Hintergrund löschen) und Paket 3 (Drucker-Betrieb) sind gebaut, aber ungetestet.
13. **Copilot-Issues #45 bis #51** (Sicherheits- und Robustheitsprüfung, Paket 5): offen. #46 (IPP-Druck bei ungewisser Auftragsannahme nicht automatisch wiederholen) berührt Paket 3, siehe «Details X».
14. **Traktandum 52** (V6, V7): vorgemerkt, nicht gebaut.
15. **Traktandum 50** (dev-build-Release kollidiert bei zwei Läufen): nur Befund, Workflow unverändert.

13. **Eigene Hintergrundbilder löschen** (Traktandum 53): «✕» mit Rückfrage auf eigenen Kacheln, ungetestet auf dem Tablet.

---

## 7. Hinweise zum Arbeitsverfahren

- Die Nummern in `docs/TRAKTANDEN.md` kollidierten mehrfach, wenn PRs gleichzeitig Traktanden anlegten (#30, #31, #37). #38 hat das aufgeräumt. Vor jedem Eintrag `main` holen und freie Nummer prüfen.
- Nach jedem Merge kollidiert `TRAKTANDEN.md` in den übrigen PRs an derselben Tabellenstelle.
- #34 baute auf #30 auf. Nach einem Merge von #30 muss die Basis neu gesetzt werden.
- Merge-Commit statt Squash (Vorgabe der Nutzerperson), damit der Verlauf der Zweige sichtbar bleibt.
- Einige frühe PR-Texte (#8, #9, #10, #27) sind knapp. Die Angaben dazu stammen aus Titel und Commit-Text oder aus einem verwandten PR.
- Die Angaben zu #14 und #24 sind aus den Texten übernommen. Den Code selbst habe ich für diese Chronik nicht gelesen.
