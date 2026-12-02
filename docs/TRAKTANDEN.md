# Traktanden (To-do-Liste) der Sonnhalde Fotobox

Zum Bearbeiten von Hand gedacht: Die Tabelle ist die Liste, darunter stehen die Ausführungen zu einzelnen Traktanden.
Erkenntnisse, Messwerte und Entscheidungen stehen getrennt in `docs/ERKENNTNISSE-2026-11-27.md` (dort Abschnitt 8 und 8a für die Entscheidungen der Nutzerperson).
Neue Traktanden unten an die Tabelle anhängen (nächste freie Nummer), erledigte nicht löschen, sondern in der Spalte «Stand» als erledigt markieren.

## Liste (vollständig, mit Status)

| Nr. | Traktandum | Stand |
|---|---|---|
| 1 | ~~PR #12 und #14 mergen~~ **erledigt am 27.11.** (PR #13 war das falsche Repo, geschlossen). Offen bleibt nur, ob aus dem Stand `c347c24` ein **dauerhaftes Pre-Release** (benannter Tag, z. B. `v0.2.0-rc1`) im Browser veröffentlicht wird; `dev-build` wird laufend überschrieben. | erledigt / Nutzerperson |
| 2 | **Rückmeldung für Gäste auf dem Tablet testen** (Countdown-Hinweis, Bildschirm nach dem Auslösen, Taps ignoriert). | gebaut, ungetestet |
| 3 | **Rechenzeit und Speicher genauer prüfen** (alle Punkte aus Erkenntnisse, Abschnitt 7): Stresstest, `dumpsys meminfo`, Thermal, evtl. automatisches Umschalten des Haarmodells nach Zeit. | offen |
| 4 | **Knopf «Modell neu laden» im Entwicklermodus** (Haarmodell und ML-Kit-Erkennung freigeben und neu laden; evtl. zusätzlich beim App-Start vorwärmen, damit das erste Foto nicht langsamer ist). | offen |
| 5 | **Speicher:** Foto nach 2–3 Minuten freigeben (faktisch heute 90 s) und Fotos als Datei statt im Arbeitsspeicher halten: erst messen, dann entscheiden (Erkenntnisse, Abschnitt 7.2). | offen |
| 6 | **Druck als Pflicht (Failsafe):** Druckaufträge dürfen nicht verloren gehen: Aufträge auf dem Speicher ablegen, bei Fehler erneut versuchen, klare Meldung für das Personal. Heute: bei Fehler Meldung und Knopf «Über Android-Druckdialog drucken», keine Warteschlange für Druckaufträge. Upload bleibt davon getrennt. | **gebaut (PR #24); Nutzerperson meldet «ging alles super», Einzelpunkte nicht aufgeschlüsselt; Druck selbst und Wiederholungen ungetestet.** Druck liest das Foto vom Speicher, Aufträge laufen nacheinander, Status im Verlauf, wartende Aufträge werden nach einem Neustart nachgeholt, bei Fehler 2 Wiederholungen mit je 1 Abzug. Meldung ans Personal: Markierung «(!)» am Reiter «Fotos». |
| 7 | **Upload-Warteschlange automatisch senden**, sobald Internet da ist (heute von Hand im Reiter «Warteschlange»). Hängt mit Punkt 6 zusammen. | offen (alte Liste Punkt 6) |
| 8 | **Töne** (Nutzerperson: «Vorschlag super»): Tick im Countdown, Auslöse-Ton, Ton wenn das Foto fertig ist (Erfolg), evtl. Fehlerton; Schalter im Setup. Die Nutzerperson will **richtige Tondateien**, keine einfachen Pieptöne: aus einer Bibliothek mit **freier Lizenz** (z. B. CC0, wie Kenney oder Freesound mit CC0-Filter; Verfügbarkeit und Lizenz vor dem Einbau prüfen) in `res/raw/`, Quelle und Lizenz im Repo vermerken. **Rückfall:** von Android erzeugter Ton (`ToneGenerator`/Systemklang), falls Dateien fehlen oder nicht abspielbar sind. Entschieden. | offen, entschieden |
| 9 | **Benutzerdefinitionen / Vermietung:** eigenes Logo je Verwendung (hell: Start und Foto-Banner; dunkelblau: Kopfbalken), Texte, ggf. Farben, eigener Reiter im Setup. Das Icon ist zur Build-Zeit fest (Sonderfall). | offen, nicht dringend |
| 10 | **Banner:** Transparenz und Druck auf Papier prüfen. Stand 27.11.: **eigenes Logo im Banner getestet und in Ordnung**; **Transparenz noch nicht getestet**; Druck folgt zuletzt. | offen (Transparenz, Druck) |
| 11 | **Freistellung weiter beobachten:** Gruppen, blonde/helle Haare mit unveränderten Originalfotos, grosse Personenfläche; ggf. anderes Modell (Erkenntnisse, Abschnitt 5.5). | offen |
| 12 | **Haarmodell:** Lizenz der Modelldatei prüfen, App-Grösse am APK ablesen. | offen |
| 13 | **Druck und Kiosk-Beenden testen** (WLAN-Wechsel zum Drucker, PIN, Anheften). **Zuletzt.** | offen |
| 14 | **Zugangsdaten sicher ablegen** (Nextcloud-App-Passwort, später Power-Automate-Flow-URL): vor dem Einsatz bei der Sonnhalde zu klären. | offen (alte Liste Punkt 4) |
| 15 | Netz-Diagnose im Setup, Konfiguration exportieren/importieren, Fische-Bild als Standard-Hintergrund, Version 1.0 und README für Dritte. | zurückgestellt (alte Liste 2, 3, 5, 7) |
| 16 | **Foto-Verlauf im Entwicklermodus** («letzte ~6 Fotos»): mit Vorschau, erneut drucken, erneut hochladen, **exportieren** und **löschen** (einzeln und alle, mit PIN); Ring-Puffer und Löschregel. Anlass: Foto ist nach dem Zeitlimit weg (Erkenntnisse, Abschnitt 7.4). Ausführung in «Details A». | **gebaut (PR #24); Nutzerperson meldet «ging alles super» (Einzelpunkte nicht aufgeschlüsselt).** Reiter «Fotos»: 6 Fotos, höchstens 24 h (beides einstellbar), Vorschau, erneut drucken/hochladen, exportieren (Downloads/Fotobox), löschen mit PIN. |
| 17 | **Zeitlimit des Ergebnisses einstellbar machen** (Nutzerperson: ja; heute fest 90 s), **pausieren, solange gedruckt wird**; **Druckfehler nach dem Verlassen sichtbar machen** (heute wird er still verworfen), z. B. Hinweis für das Personal im Entwicklermodus. | **gebaut (PR #24); Nutzerperson meldet «ging alles super» (Einzelpunkte nicht aufgeschlüsselt).** Zeitlimit einstellbar (30–300 s, Standard 90 s), pausiert beim Drucken (höchstens 5 Minuten pro Druckschritt); Druckfehler nach dem Verlassen stehen im Verlauf. |
| 18 | **Dauertest/Messung im Entwicklermodus** (Erkenntnisse, Abschnitt 7.6). Die Nutzerperson will zuerst die übrigen Traktanden klären, danach die Messung per ADB und in der App. | offen, später |
| 19 | **Löschregel und Speicherort der Upload-Warteschlange** entscheiden (Erkenntnisse, Abschnitt 7.5); Empfehlung: intern lassen, Ansicht mit Export **und Lösch-Knopf** im Entwicklermodus (Nutzerperson: Export allein genügt nicht, es braucht auch das Löschen). | offen |
| 20 | **Drucker-Wartungsmodus («Drucker pausieren / freigeben»):** Knopf im Entwicklermodus, damit der Drucker sicher abgekoppelt, ausgeschaltet oder gewartet werden kann (neue Papierrolle, hängende Aufträge); Aufträge bleiben gespeichert und werden nach dem Freigeben der Reihe nach gedruckt. Ausführung in «Details A». Baut auf Traktandum 6 auf. | offen |
| 21 | **Ablaufdatum der Nextcloud-Freigabe einstellbar** (z. B. 40 Tage) und Aufräumen alter Dateien (siehe «Details B»); mit dem Nextcloud-Verantwortlichen klären. | offen, Klärung nötig |
| 22 | **Automatische Update-Prüfung:** Neue APK-Versionen soll das Gerät selbst erkennen, entweder über **Obtainium** (App-Store-Ersatz für GitHub-Releases) oder **eigenständig in der Fotobox-App**. Entscheid und Ausführung in «Details C». | offen, Entscheid nötig |
| 23 | **Kleinigkeiten vom 27.11. abends (in PR #24):** Splashscreen mit echtem Sonnhalde-Logo; Setup-Reiter neu geordnet (links technisch, rechts Alltag: System, Drucker, QR & Upload, Kamera, Ablauf, Aussehen, Fotos; Startreiter «Aussehen»). Die Screenshots in `docs/anleitung` zeigen noch die alte Aufteilung. | gebaut, Tablet-Test: «ging alles super» (nicht aufgeschlüsselt) |
| 24 | **«Person erkannt»-Meldung für Gäste ausblenden (Wunsch vom 02.12.):** Die Diagnose-Zeile auf dem Ergebnis («Hintergrund «…»: 63 % des Bildes als Person erkannt, Freistellung 1.2 s.») ist standardmässig **aus** und nur noch im Entwicklermodus sichtbar; der bestehende Schalter im Setup (Reiter «System», «Diagnose-Zeile zum Hintergrund auf dem Ergebnis») bleibt und blendet sie auf Wunsch wieder ein. Befund aus dem Code (nachgelesen, nicht auf dem Tablet geprüft): Standard ist heute **ein** (`backgroundDiagnostics = true` in `WcmSettings.kt`); ein bereits gespeicherter Wert auf dem Tablet bliebe nach einer blossen Änderung des Standards erhalten (Migration nötig, z. B. neuer Schlüssel). Die Warnungen «Keine Person erkannt …» und «Hintergrund wurde nicht erkannt …» erscheinen heute **unabhängig vom Schalter** auch für Gäste (`MainViewModel.applyBackground`); Vorschlag: auch diese nur bei eingeschalteter Diagnose zeigen, ins Log schreiben und im Verlauf («Fotos») festhalten. | offen, Auslegung zu bestätigen |
| 25 | **«Hintergrund Presets ein- und ausblenden (Wunsch vom 02.12.):** Die Standard-Hintergrundbilder für die Fotos sollen mehr bearbeitbar sein. Grundsätzlich ist es momentan so, dass es drei Bilder gibt, welche mitgeliefert werden. Diese enthalten jeweils das Logo der SONNHALDE wie auch einen simplen Farbverlauf, welcher auf den Farben der SONNHALDE aufbaut. Mit einer neuen Option in den Entwicklereinstellungen sollte es ermöglicht werden, diese ein- und auszuschalten. Das Ein- und Ausschalten setzt eine weitere Grundlage für die Anpassbarkeit der App. | offen, Auslegung zu bestätigen |

### Details A: Ausführung der neuen Traktanden 16, 17 und 20 (Entwurf, **nichts davon ist umgesetzt**)

**Traktandum 16, 17: Foto-Verlauf und Zeitlimit** (Wunsch der Nutzerperson, in Claudes Worten)
- *Warum:* Nach den 90 Sekunden springt die App zum Start, die Druck-Version ist dann weg. Das kann auch selten auftreten und ist trotzdem schlimm, zum Beispiel wenn dem Drucker die Papierrolle ausgeht
  oder der WLAN-Wechsel hängt. Das Personal muss ein Foto später noch drucken können.
- *Was:* Beim Fertigstellen jedes Fotos werden Druck- und digitale Version auf dem **internen Speicher** abgelegt (z. B. `files/history/<Zeitstempel>/` mit `print.jpg`, `digital.jpg`, `status.json` für Kopien, Druck- und Upload-Status,
  Uhrzeit). Ring-Puffer der letzten **N = 6** Fotos (Einstellung); ältere werden automatisch verdrängt.
- *Wo:* Reiter «Fotos» im Setup (Entwicklermodus, hinter der PIN). Liste mit Vorschaubild, Uhrzeit, Zeichen für «gedruckt» und «hochgeladen» (Erfolg/Fehler/offen).
- *Aktionen je Foto:* Vorschau gross, **Erneut drucken** (Anzahl Abzüge wählbar), **Erneut hochladen** (neuer QR-Code), **Exportieren** (Teilen/Speichern), **Löschen**. Oben **Alle löschen** (mit PIN-Abfrage und Bestätigung).
  Die Nutzerperson will das Löschen ausdrücklich zusätzlich zum Export.
- *Löschregel:* Standard: nur die letzten N, dazu automatisch nach **spätestens ~24 Stunden** (Wert einstellbar), weil es Gästefotos in einem Pflegezentrum sind; Entscheid über die Frist und ob Fotos nach erfolgreichem Druck und Upload früher
  gelöscht werden, trifft die Nutzerperson mit der Sonnhalde.
- *Zeitlimit (Traktandum 17):* Das 90-Sekunden-Limit des Ergebnisses pausiert, solange der Status «Drucken» läuft. Schlägt ein Druck fehl, nachdem der Gast gegangen ist, zeigt der Entwicklermodus (und optional ein kleiner Hinweis auf dem Startbildschirm für das Personal)
  «Druck fehlgeschlagen», und das Foto steht im Verlauf zum erneuten Drucken.
- *Speicherbedarf:* 6 Fotos mit je zwei JPEGs (~1–2 MB) = rund 10–25 MB auf dem Gerät, im Arbeitsspeicher nichts Zusätzliches (Vorschaubilder klein).
- *Abhängigkeit:* Der Verlauf liefert die Grundlage für Traktandum 6 (Druckaufträge dürfen nicht verloren gehen) und 20.

**Traktandum 20: Drucker-Wartungsmodus** (Vorschlag der Nutzerperson, in Claudes Worten)
- *Warum:* Wenn Aufträge hängen, der Drucker eine neue Papierrolle braucht oder neu gestartet werden muss, soll das Personal den Drucker **sicher abkoppeln** können, ohne dass Fotos verloren gehen, und danach alles in einem Zug nachdrucken.
- *Ablauf:*
  1. Knopf **«Drucker pausieren»**: Die App sendet nichts mehr an den Drucker. Ein laufender Auftrag wird abgewartet (mit Zeitgrenze) oder abgebrochen. Neue Druckwünsche von Gästen landen in einer **dauerhaften Druckwarteschlange**
     (Foto, Anzahl Abzüge, Zeit). Die App meldet «Sie können den Drucker jetzt ausschalten oder trennen» erst, wenn nichts mehr in Arbeit ist.
  2. **Gäste sehen keinen Hinweis** (Entscheid der Nutzerperson: «der Gast braucht das nicht zu wissen»). Auslegung: Der Druckknopf bleibt wie gewohnt, der Auftrag wird still gespeichert; die Nutzerperson soll im neuen Chat bestätigen, dass
     das gemeint ist (Alternative: Knopf ausblenden).
  3. Knopf **«Drucker freigeben»**: Die App verbindet neu (inklusive WLAN-Wechsel), liest den Druckerstatus (IPP `printer-state`, `printer-state-reasons`, z. B. Papier leer) und sendet die wartenden Aufträge **der Reihe nach**.
     Fortschritt «3 von 5», Fehlgeschlagenes bleibt in der Warteschlange.
- *Grenzen (ehrlich):* Die App kann den Drucker **nicht selbst ausschalten** und nicht neu starten. Aufträge, die der WCMPlus oder der DNP schon angenommen hat, kann die App nur abbrechen, wenn WCMPlus die IPP-Befehle für das Abbrechen von Aufträgen
  unterstützt (**nicht geprüft**). Gefahr von **Doppeldrucken**: Hat der Drucker einen Auftrag angenommen, die App aber einen Fehler gesehen, würde das Freigeben ihn nochmals senden; Aufträge brauchen eine eigene Kennung und die App sollte `Get-Jobs` prüfen
  (**nicht erprobt**). **Beim Start des DNP-Systems druckt der Drucker eine Status-Seite**, also kostet ein Neustart einen Abzug.
- *Voraussetzung:* Traktandum 6 (dauerhafte Druckaufträge mit Wiederholung) und Traktandum 16 (Fotos bleiben erhalten).
- *Tests:* Papierrolle bei den Tests knapp; Test nach den anderen Punkten und möglichst mit wenigen Abzügen.

### Details B: Offene Fragen an die Nutzerperson und Befunde
- **Pausierter Drucker (Traktandum 20):** **Beantwortet:** kein Hinweis für Gäste. Offen nur die Feinheit, ob der Druckknopf dann sichtbar bleibt (Claudes Auslegung, still speichern) oder ausgeblendet wird; kurz bestätigen lassen.
- **Aufbewahrung, Klärung nötig:** Die Nutzerperson nannte als Erfahrung der gemieteten Box «meist um einen Monat, eher 40 Tage». Unklar ist, **was** damals so lange blieb: die Fotos auf dem Gerät, die Download-Links oder die Dateien in der Cloud?
  Für den **Foto-Verlauf auf dem Tablet** (Traktandum 16) sind 40 Tage mehr als nötig und aus Datenschutzgründen eher zu lang; für die **Download-Links** (QR-Code) wäre ein fester Ablauf sinnvoll.
- **Befund Nextcloud (aus dem Code, nachgerechnet):** `NextcloudUploader` legt den öffentlichen Link **ohne Ablaufdatum** an (nur `path`, `shareType=3`, `permissions=1`, kein `expireDate`, kein Passwort). Wie lange ein QR-Link gilt, bestimmt also allein
  die Einstellung des Nextcloud-Servers (Administrator kann ein Standard-Ablaufdatum vorgeben; welches gilt, ist **nicht geprüft**). Die App löscht hochgeladene Dateien nie. Mögliches Traktandum: Ablaufdatum der Freigabe (z. B. 40 Tage) einstellbar machen
  und Dateien nach der Frist serverseitig aufräumen lassen. Entscheid der Nutzerperson und Absprache mit dem Nextcloud-Verantwortlichen nötig.
- **Sicherheit:** Entscheid vertagt (Erkenntnisse, Abschnitt 8, Punkt 11).

### Details C: Traktandum 22: Automatische Update-Prüfung (Wunsch der Nutzerperson am Ende der Sitzung; **nichts davon ist umgesetzt oder geprüft**)

Ziel: Das Tablet merkt von selbst, dass es eine neuere Version gibt, damit nicht jedes Mal von Hand eine APK geladen werden muss. Zwei Wege, Einschätzung von Claude (Aussagen zu Obtainium und Android sind **Annahmen aus Claudes Kenntnis**, vor dem Bauen zu prüfen):

**Weg A: Obtainium** (separate Open-Source-App, holt Updates direkt aus GitHub-Releases)
- Vorteil: **kein Code in der Fotobox-App nötig**, Prüfintervall und Benachrichtigung stellt Obtainium selbst ein; die Fotobox bleibt schlank.
- Voraussetzung: **benannte Releases** mit APK. Das Release `dev-build` hat immer **denselben Tag**; eine Versionserkennung über den Tag kann dort keine neue Version sehen. Für Obtainium wären Releases mit steigendem Tag (`vX.Y.Z`, auch `-rc1`) sinnvoll,
  über den vorhandenen Workflow `release.yml` oder von Hand im Browser. Ob Obtainium Pre-Releases und die APK-Versionsnummer wie gewünscht auswertet, ist **nicht geprüft**.
- Nachteil: zweite App auf dem Kiosk-Tablet; Updates müssen vom Personal bestätigt werden (Android fragt beim Installieren), und der Installationsdialog kann im **angehefteten** Kiosk-Modus blockiert sein (erst Anheften lösen, PIN).

**Weg B: eigenständig in der Fotobox-App** («Nach Updates suchen» im Entwicklermodus, hinter der PIN)
- Ablauf: App fragt die GitHub-API des öffentlichen Repos nach dem neuesten Release (kein Zugangsdaten nötig; ohne Anmeldung gilt ein Anfrage-Limit von 60 pro Stunde), vergleicht mit der eigenen Version (`BuildConfig`), zeigt «Update verfügbar», lädt die APK
  und startet die Installation über den Android-Installer.
- Android verlangt dafür die Berechtigung «Unbekannte Apps installieren» und eine **Bestätigung durch die Person** am Gerät; eine stille Installation geht nur als Geräte-Eigentümer-App (Device Owner) oder mit besonderen Rechten (Annahme, nicht geprüft).
- **Sicherheitsrisiko:** Das Signaturzertifikat `app/debug.keystore` ist **öffentlich im Repository**. Android prüft bei einem Update nur, dass die Signatur zur installierten App passt, und diese Signatur kann jeder nachbauen. Eine Update-Funktion, die APKs aus dem Netz lädt,
  braucht deshalb eine **eigene Prüfung** (z. B. SHA-256 aus einer vertrauenswürdigen Quelle) oder ein **privates Release-Zertifikat** (Wechsel erfordert Deinstallation auf allen Tablets, siehe `docs/RELEASE.md`). Ohne das ist ein automatisches Update ein Einfallstor.
- Mehr Aufwand und Pflege als Weg A; dafür volle Kontrolle (Zeitfenster, Hinweis nur im Entwicklermodus, nie mitten im Anlass).

**Gemeinsames:**
- Android erlaubt **kein Downgrade**; jede neue APK braucht einen höheren `versionCode` (`build.yml` und `release.yml` sorgen dafür). Spätere Dev-Builds können niedriger als ein Release sein.
- Update nie während eines Anlasses; bei der Fotobox nur mit Aufsicht, Ergebnis danach testen.
- Fragen an die Nutzerperson: Reicht eine **manuelle Prüfung** («Nach Updates suchen») oder soll es **automatisch** laufen (z. B. nachts im Leerlauf)? Soll ein **Stable**- und ein **Pre-Release**-Kanal getrennt werden? Wer bestätigt am Tablet?
  Ist ein eigenes Release-Zertifikat gewünscht (hängt mit Traktandum 14 und der Sicherheit zusammen)?
- Empfehlung von Claude zum Start: zuerst **Weg A (Obtainium)** mit benannten Pre-Releases ausprobieren (kein Code, geringes Risiko); eine eigene Update-Funktion erst bauen, wenn ein privates Zertifikat und eine Prüfsumme feststehen.

**Sicherheitshinweis:** Das Repository ist laut Beschreibung von PR #13 **öffentlich**. In der Dokumentation steht das **Werkspasswort des WCMPlus-Hotspots**; laut `CLAUDE.md` gehören keine WLAN-Passwörter ins Repository.
Ob es entfernt wird (und die Historie bereinigt), ist offen. Keine neuen Zugangsdaten eintragen.
