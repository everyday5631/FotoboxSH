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
| 9 | **Benutzerdefinitionen / Vermietung:** eigenes Logo je Verwendung (hell: Start und Foto-Banner; dunkelblau: Kopfbalken), Texte, ggf. Farben, eigener Reiter im Setup. Das Icon ist zur Build-Zeit fest (Sonderfall). | offen, nicht dringend; wird in 27 ausgebaut |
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
| 22 | **Automatische Update-Prüfung:** Neue APK-Versionen soll das Gerät selbst erkennen, entweder über **Obtainium** (App-Store-Ersatz für GitHub-Releases) oder **eigenständig in der Fotobox-App**. Entscheid und Ausführung in «Details C». | offen, Entscheid nötig; Wunsch vom 02.12. bestätigt: selbst nach Updates suchen können und/oder Obtainium (hängt an 30) |
| 23 | **Kleinigkeiten vom 27.11. abends (in PR #24):** Splashscreen mit echtem Sonnhalde-Logo; Setup-Reiter neu geordnet (links technisch, rechts Alltag: System, Drucker, QR & Upload, Kamera, Ablauf, Aussehen, Fotos; Startreiter «Aussehen»). Die Screenshots in `docs/anleitung` zeigen noch die alte Aufteilung. | gebaut, Tablet-Test: «ging alles super» (nicht aufgeschlüsselt) |
| 24 | **«Person erkannt»-Meldung für Gäste ausblenden (Wunsch vom 02.12.):** Die Diagnose-Zeile auf dem Ergebnis («Hintergrund «…»: 63 % des Bildes als Person erkannt, Freistellung 1.2 s.») ist standardmässig **aus** und nur noch im Entwicklermodus sichtbar; der bestehende Schalter im Setup (Reiter «System», «Diagnose-Zeile zum Hintergrund auf dem Ergebnis») bleibt und blendet sie auf Wunsch wieder ein. Befund aus dem Code (nachgelesen, nicht auf dem Tablet geprüft): Standard ist heute **ein** (`backgroundDiagnostics = true` in `WcmSettings.kt`); ein bereits gespeicherter Wert auf dem Tablet bliebe nach einer blossen Änderung des Standards erhalten (Migration nötig, z. B. neuer Schlüssel). Die Warnungen «Keine Person erkannt …» und «Hintergrund wurde nicht erkannt …» erscheinen heute **unabhängig vom Schalter** auch für Gäste (`MainViewModel.applyBackground`); Vorschlag: auch diese nur bei eingeschalteter Diagnose zeigen, ins Log schreiben und im Verlauf («Fotos») festhalten. | offen, Auslegung zu bestätigen |
| 25 | **«Hintergrund Presets ein- und ausblenden (Wunsch vom 02.12.):** Die Standard-Hintergrundbilder für die Fotos sollen mehr bearbeitbar sein. Grundsätzlich ist es momentan so, dass es drei Bilder gibt, welche mitgeliefert werden. Diese enthalten jeweils das Logo der SONNHALDE wie auch einen simplen Farbverlauf, welcher auf den Farben der SONNHALDE aufbaut. Mit einer neuen Option in den Entwicklereinstellungen sollte es ermöglicht werden, diese ein- und auszuschalten. Das Ein- und Ausschalten setzt eine weitere Grundlage für die Anpassbarkeit der App. | offen, Auslegung zu bestätigen |
| 26 | **Start-Knopf im Entwicklermodus klar sichtbar machen (Wunsch vom 02.12.):** Der «Start»-Knopf unten im Setup wirkt grau, die Schrift ist kaum lesbar (Screenshot, Version 0.1.151). Ursache und Vorschlag in «Details D». | offen; Entscheid 02.12.: **nicht Gold**, sondern Cream oder der stechende Gelbton (Auslegung in «Details D» zu bestätigen) |
| 27 | **Corporate Branding umstellbar (Wunsch vom 02.12.):** Neuer Reiter im Entwicklermodus, mit dem sich das ganze Aussehen der App ändern lässt: Logos hochladen (z. B. «Logo 1, Logo 2, Logo quer»), die App teilt sie selbst den Stellen zu, danach Farben frei wählbar. Ziel: Fotobox an Auswärtige vermieten können, ohne Sonnhalde-Aussehen. Erweitert Traktandum 9, baut mit 25 (Hintergrund-Presets) zusammen. Entwurf in «Details E». | offen, Auslegung zu bestätigen |
| 28 | **Offene GitHub-Issues abarbeiten (Wunsch vom 02.12.):** Die von GitHub Copilot geöffneten Issues und Bugs ansehen und behandeln. Stand heute (nachgelesen): 5 offene Issues (#17, #19, #20, #21, #22), alle «Sicherheitsprüfung»; #18 ist geschlossen (Nextcloud-Ablaufdatum). Bugs: keine als solche gekennzeichnet. Liste und Zuordnung in «Details F». | offen |
| 29 | **Robustheit und Sicherheit der App prüfen (Wunsch vom 02.12.):** Wie stabil (Abstürze, Netz- und Druckerausfall, Speicher, Dauerbetrieb) und wie sicher (Zugangsdaten, PIN, Netzwerk, Berechtigungen, Abhängigkeiten, Build-Kette) ist die App? Umfang und Grenzen in «Details F». Baut auf 3, 14, 18 und 28 auf. | offen |
| 30 | **Echte Release-APK statt Debug-APK (Wunsch vom 02.12.):** Irgendwann eine vollwertige, nicht mehr debuggable APK als Release (eigene Build-Variante, eigenes Signaturzertifikat). Hängt mit Issue #19, Traktandum 22 und 14 zusammen. Entscheide und Risiken in «Details G». | offen, Entscheid nötig |
| 31 | **Weitere Upload-Ziele (Wunsch vom 02.12.):** Falls möglich zusätzlich z. B. Proton Drive, Infomaniak (kDrive) usw.; die Einrichtung soll möglichst einfach sein, z. B. Anmeldung mit dem persönlichen Konto statt Zugangsdaten abtippen. Machbarkeit und Entwurf in «Details H». | offen, Machbarkeit nicht geprüft |
| 32 | **Repository am Schluss möglichst offen und transparent (Wunsch vom 02.12.):** Andere sollen es einsehen und forken können. Heute schon öffentlich unter GPL-3.0 (nachgelesen); was vorher noch zu bereinigen ist, in «Details I». | offen, Zeitpunkt festlegen |
| 33 | **Clean-Room-Vergleich der Codebasis (Wunsch vom 02.12.):** Vergleich zwischen dem Code des früheren Programmierers und dem heutigen Code, damit die Clean-Room-Klausel nachweislich erfüllt ist. Voraussetzungen und offene Fragen in «Details I». | offen; Antwort 02.12.: alter Code **nicht zugänglich**, direkter Vergleich daher nicht möglich; Rechtefrage offen |
| 34 | **UX Verbessern (Wunsch vom 03.12.):** Den Haken beim bestätigen des Foto-druckes z.B. so machen, dass es gleich druckt statt zuerst zum Starbildschirm zurückzugehen. Die generelle App-Logik sollte angepasst werden, damit es einfacher wird und man weniger vorwissen braucht.| offen |
| 35 | **Druck ist zu langsam: messen, dann beschleunigen (Wunsch vom 03.12.):** Zuerst herausfinden, wo die Zeit zwischen dem Tippen auf «DRUCKEN» und dem Abzug im Fach bleibt (App-Schritte, WLAN-Wechsel, Drucker selbst), und was sich sonst messen lässt. Erst danach Massnahmen. Analyse aus dem Code und Messplan in «Details J». | **Messung gebaut (Entwurf-PR), ungetestet:** Zeit je Druckschritt im Log und im Reiter «Fotos», Knopf «Messung ohne Papier» im Reiter «Drucker». Messwerte vom Tablet stehen aus; danach Massnahmen. |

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

### Details D: Traktandum 26, Start-Knopf (Befund aus dem Code, **nicht gebaut, nicht auf dem Tablet geprüft**)
- *Befund:* Der Knopf (`SetupScreen.kt`) setzt `containerColor = Sonn.NavyDeep` und `contentColor = Sonn.Cream`. Die Schriftstile in `Theme.kt` (`style()`) legen die Textfarbe aber fest auf `Sonn.Navy`;
  eine im Stil gesetzte Farbe gewinnt gegen die Knopf-Schriftfarbe. Ergebnis: dunkle Schrift auf dunklem Grund, wie im Screenshot (0.1.151, e574700; im Code dieser Version dieselbe Zeile).
- *Vorschlag:* Schriftfarbe am Start-Text ausdrücklich setzen (hell) und den Knopf kräftiger machen, z. B. Gold wie der aktive Reiter «Aussehen» oder Navy mit weisser Schrift und goldenem Rand. Farbe bitte von der Nutzerperson wählen lassen.
- *Entscheid der Nutzerperson (02.12.):* Der Knopf muss auffallen. **Gold ist zu nah an der übrigen App** (aktiver Reiter, Überschriften). Gewünscht: etwas mit **Cream** oder der **stechende Gelbton aus dem Sonnhalde-Design**.
- *Auslegung von Claude (zu bestätigen):* Mit «stechendem Gelb» ist `Sonn.LogoGold` (`0xFFEFBB50`, Rahmen und Schrift «ENTWICKLERMODUS») gemeint, nicht das dunklere `HeadingGold` (`0xFFC8962E`, aktiver Reiter).
  Wichtig (aus `Theme.kt`): Der Seitenhintergrund ist selbst `Cream` (`0xFFFDF9F6`); ein reiner Cream-Knopf würde darauf **verschwinden**. Cream geht nur mit dunklem Rand und dunkler Schrift (Navy).
  Vorschlag: Knopf in `LogoGold` mit Navy-Schrift (hebt sich von der Cream-Seite und der Navy-Kopfleiste ab) oder Cream mit dickem Navy-Rand. Vor dem Bauen als Vorschau ansehen lassen.
- *Hinweis:* Dasselbe Muster (Schriftfarbe aus dem Stil) kann weitere Knöpfe mit dunklem Grund betreffen; beim Beheben alle Knöpfe mit eigener `containerColor` prüfen.

### Details E: Traktandum 27, Corporate Branding (Entwurf, **nichts davon ist umgesetzt**; alle Annahmen vor dem Bauen prüfen)
- *Heute fest eingebaut (aus dem Code):* drei Logodateien in `res/drawable-nodpi` (`sonnhalde_logo`, `sonnhalde_logo_vertical`, `sonnhalde_logo_zusatz_neg`), Farben als feste Werte im Objekt `Sonn` (`Theme.kt`), drei Hintergrundbilder in `assets/` (`sonnhalde_creme`, `_nachtblau`, `_sonne`),
  Texte wie «SONNHALDE» im Setup. Das Banner-Logo ist schon wählbar (Reiter «Aussehen»). App-Name und App-Symbol sind zur Build-Zeit fest (Sonderfall, siehe Traktandum 9).
- *Reiter «Branding» im Entwicklermodus:* Logo-Fächer mit Rollen, z. B. **hell** (Start, Banner), **dunkel/negativ** (Kopfbalken), **quer**, **hochkant**, **Bildmarke** (Splashscreen). Die Person lädt 1 bis 3 Dateien hoch; die App ordnet sie selbst zu
  (Annahme: nach Seitenverhältnis und Helligkeit, Vorschlag und Korrektur per Antippen). Fehlt eine Rolle, wird die nächstpassende genommen.
- *Farben:* wenige Grundfarben (Hauptfarbe, Akzent, Hell, Dunkel) wählbar; die übrigen Töne leitet die App ab. Lesbarkeit prüfen (Kontrast), gerade wegen Traktandum 26.
- *Profile:* ein Branding als Profil speichern, exportieren und importieren («Sonnhalde», «Kundenname»); Umschalten pro Anlass. Verbindung zu Traktandum 25 (Hintergrund-Presets ein-/ausschalten) und 15 (Konfiguration exportieren/importieren).
- *Grenzen und Fragen:* Das Sonnhalde-Logo bleibt Sonnhalde-Eigentum; im öffentlichen Repository nur mit Absprache als Beispiel liegen lassen (siehe Traktandum 32). Soll auch der Text «SONNHALDE» und die Splash-Animation anpassbar sein? Brauchen Mieter ein eigenes App-Symbol (nur über einen eigenen Build möglich)?

### Details F: Traktanden 28 und 29, Issues, Robustheit und Sicherheit (Stand nachgelesen am 02.12.2026)
- *Offene Issues:* #17 Build-Workflow hat `contents: write` auch bei Pull Requests; #19 Release-Workflow baut eine debuggable Debug-APK (→ Traktandum 30); #20 HTTP global erlaubt, Upload-Ziele erzwingen kein HTTPS (→ Traktandum 31);
  #21 Zugangsdaten unverschlüsselt in den Einstellungen, Backups erlaubt (→ Traktandum 14); #22 Kiosk-PIN `1234` als Standard, keine Sperre nach Fehlversuchen. Geschlossen: #18 (Nextcloud-Freigabe ohne Ablaufdatum, durch PR #25 behoben).
- *Unklar:* Die Issues zeigen als Ersteller das Konto `everyday5631`; ob GitHub Copilot sie angelegt hat, ist nicht geprüft. Bugs im engeren Sinn (Fehlverhalten) sind nicht als solche eingetragen; falls es weitere gibt (auch Copilot-Pull-Requests), bitte nennen.
- *Vorgehen:* je Issue Befund im Code gegenprüfen (nicht blind übernehmen), dann einzeln beheben; Wirkung auf den Alltag bedenken (z. B. PIN-Sperre darf das Personal nicht aussperren; HTTP-Zwang darf den WCMPlus-Drucker nicht brechen, falls dieser HTTP braucht).
- *Prüfung von Robustheit und Sicherheit (29):* Was Claude aus dem Code tun kann: Code-Durchsicht (Zugangsdaten, Netzwerk, Berechtigungen, Manifest, Abhängigkeiten, Workflows), Fehlerpfade (Kamera, Speicher, Netz, Drucker), Sperr- und Wiederholungslogik. Was nur auf dem Tablet geht: Dauertest, Neustart und Stromausfall, WLAN-Wechsel, Kiosk-Ausbruch (Traktanden 3, 13, 18).
  Eine unabhängige Sicherheitsprüfung durch Fachleute ersetzt das nicht.

### Details G: Traktandum 30, echte Release-APK (Befund aus dem Code und Entwurf)
- *Heute (aus dem Code):* `build.gradle.kts` kennt eine Variante `release` (ohne Signatur und ohne Verkleinerung), die Workflows `build.yml` und `release.yml` bauen aber mit `assembleDebug` und dem öffentlichen `app/debug.keystore`.
- *Nötig:* `release`-Variante mit `debuggable = false`, eigenes Signaturzertifikat (Schlüssel **nie** ins Repository; als geschütztes Geheimnis in GitHub Actions oder vom Menschen von Hand signiert), Workflow-Umbau, Prüfschritt «APK nicht debuggable».
- *Folge (aus `docs/RELEASE.md`):* Ein anderes Zertifikat lässt sich nicht über die Debug-Version drüberinstallieren; **auf jedem Tablet einmal deinstallieren** (Einstellungen und Fotos der App gehen verloren, vorher Konfiguration sichern, Traktandum 15).
- *Was ist «der Schlüssel»?* Eine Datei (Keystore) mit einem Passwort, mit der jede APK digital «unterschrieben» wird. Android installiert ein Update nur, wenn es mit demselben Schlüssel unterschrieben ist wie die installierte App. Wer den Schlüssel hat, kann Updates für die Tablets herausgeben; geht er verloren, geht das nie mehr.
- *Entscheide der Nutzerperson:* Wer verwahrt den Schlüssel und die Sicherung (Verlust = nie mehr Updates für installierte Geräte)? Wann der Wechsel (nicht mitten im Anlass)? Soll `dev-build` als Debug-Vorabversion bleiben?
- *Wo bewahren andere den Signaturschlüssel auf? (Annahmen aus Claudes Kenntnis, nicht je App geprüft):* Der Signaturschlüssel gehört der **Herausgeberin der App**, nicht den Nutzenden (anders als Verschlüsselungsschlüssel bei Tutanota, Proton, Ente, Threema). Apps im Google Play Store lassen ihn meist von Google verwahren («Play App Signing», für uns nicht anwendbar).
  Ausserhalb von Play (GitHub, eigene Website, F-Droid) verwahren die Herausgeber ihn selbst: Passwortmanager oder Tresor, mindestens eine Sicherung offline, bei grossen Projekten Hardware-Module; für automatische Builds als verschlüsseltes Geheimnis in GitHub Actions.
- *Empfehlung für die Fotobox (Entscheid der Nutzerperson vom 02.12.: so umsetzen; nichts davon ist eingerichtet):*
  1. **Zwei Kopien** der Schlüsseldatei an getrennten Orten. Eine Kopie kommt in die **interne Dateiablage der Sonnhalde**, im Bereich der Buchhaltung (Ordner «130_Buchhaltung» im Laufwerk «SOHA» oder ähnlich; der **genaue Pfad steht bewusst nicht in diesem Dokument**, siehe unten). Die zweite Kopie liegt an einem anderen Ort, z. B. im Passwortmanager als Dateianhang oder auf einem USB-Stick.
  2. **Passwort getrennt** von der Datei ablegen (Passwortmanager), nie am selben Ort wie die Schlüsseldatei.
  3. **Nie ins Repository.** Für automatische Builds käme ein GitHub-Secret in Frage (Risiko: Wer die Workflows ändern darf, kann es auslesen; hängt mit Issue #17 zusammen); Alternative ist das Unterschreiben von Hand auf dem eigenen Rechner (mühsamer, sicherer).
  4. Eine **feste Verantwortliche oder ein fester Verantwortlicher** wird namentlich benannt (nicht an ein persönliches Konto gebunden, vgl. Traktandum 33). Zugriff auf den Ordner nur für wenige Personen; zu klären, wer in der Buchhaltungsablage heute lesen darf und ob die Datei dort gesichert wird.
  5. Nach dem Ablegen **einmal prüfen**, dass die Kopie lesbar ist und das Passwort passt (Probe-Unterschrift auf einer Test-APK), und das Datum der Prüfung hier eintragen.
- *Warum der Pfad nicht hier steht:* Das Repository ist **öffentlich** (GPL-3.0). Ein interner Pfad verrät Aufbau und Ablageort des Schlüssels; das gehört nicht in ein öffentliches Dokument (vgl. `CLAUDE.md`, Abschnitt Sicherheit). Den genauen Pfad bitte in einer **internen** Notiz der Sonnhalde festhalten, nicht im Repository.
- *Zusammenhang Update-Prüfung (22):* Eine selbst prüfende Update-Funktion sollte erst nach dem Wechsel auf ein privates Zertifikat gebaut werden (Details C); Obtainium braucht benannte Releases (`vX.Y.Z`).

### Details H: Traktandum 31, weitere Upload-Ziele (Entwurf; **Aussagen zu den Diensten sind Annahmen aus Claudes Kenntnis, nicht geprüft**)
- *Bestand (aus dem Code):* `NextcloudUploader` (WebDAV, öffentlicher Freigabelink, Ablaufdatum) und `SharePointUploader` (Power-Automate-Flow über eine geheime URL).
- *Kandidaten:* Infomaniak kDrive (Annahme: WebDAV und eine eigene API mit Zugriffstoken vorhanden), Proton Drive (Annahme: **keine** offiziell dokumentierte offene Schnittstelle für Drittapps, Ende-zu-Ende-Verschlüsselung; öffentliche Download-Links für Gäste daher unsicher), weitere (Google Drive, Dropbox, OneDrive, S3-kompatibel). Pro Dienst klären: kann die App ohne Zusatzdienst eine Datei hochladen **und** einen öffentlichen Link mit Ablauf erzeugen?
- *Einfache Einrichtung:* Anmeldung mit dem persönlichen Konto idealerweise über OAuth (Anmeldung im Browser oder per Code am Handy, die App erhält nur ein widerrufbares Token) statt App-Passwort abtippen. Das braucht je Dienst eine registrierte App beim Anbieter (Aufwand, evtl. Prüfung durch den Anbieter).
- *Sicherheit:* Token verschlüsselt ablegen (Issue #21, Traktandum 14), HTTPS erzwingen (Issue #20). Architektur: gemeinsame Uploader-Schnittstelle (ein Eintrag je Dienst), damit weitere Ziele ohne Umbau folgen.
- *Reihenfolge-Vorschlag:* zuerst Machbarkeit je Dienst auf Papier klären und mit der Nutzerperson entscheiden, welcher Dienst (Infomaniak?) wirklich gebraucht wird, dann einen bauen.

### Details I: Traktanden 32 und 33, offenes Repository und Clean-Room (Befund nachgelesen, **keine Rechtsberatung**)
- *Stand Repository (GitHub-Abfrage):* öffentlich, Lizenz GPL-3.0, noch keine Forks. «Zum letzten Schritt offen» ist also schon erreicht; die Frage ist eher, **was vorher bereinigt** werden muss.
- *Vor dem aktiven Bewerben bereinigen:* Werkspasswort des WCMPlus-Hotspots in der Doku (Entscheid vertagt, auch aus der Historie), Zugangsdaten nie ins Repository, Sonnhalde-Logos und Fotos in README/Anleitung (Markenrecht, abgebildete Personen), Lizenzen der Bestandteile (Haarmodell, Töne, Schriften, ML Kit; Traktanden 8, 12),
  README und Einrichtung für Dritte (Traktandum 15), das öffentliche Debug-Zertifikat (Traktandum 30) und die offenen Sicherheits-Issues (28). Kennzeichnung, dass «UpReach» nur Vorbild für Aussehen und Ablauf war.
- *Clean-Room (33), Antwort der Nutzerperson vom 02.12.:* Der frühere Programmierer ist eine **ehemalige Mitarbeiterin**, die die App **lokal** gebaut hat, in **Kooperation mit dem Hersteller der Aluminiumteile** der Fotobox. Die Bausteine lagen auf **ihrem Office-Konto**; dieses ist **seit langem geschlossen und nicht mehr zugänglich**.
  Folge (Auslegung von Claude, nicht geprüft): Der alte Code liegt nicht vor, **ein Vergleich ist so nicht möglich**. Im Repository liegt nach meiner Kenntnis kein fremder Code; `CLAUDE.md` verbietet, UpReach zu zerlegen.
- *Offen zu 33:* Gehört der damalige Code der Sonnhalde (Arbeitsverhältnis) oder dem Hersteller (Kooperation)? Gibt es eine schriftliche Abmachung? Ist «UpReach» dieselbe Firma wie der Hersteller der Aluminiumteile oder getrennt davon? Gibt es noch Kopien (alte Tablets, E-Mails, Backups, der Hersteller)?
- *Ersatz für den Vergleich (Vorschlag, keine Rechtsberatung):* Entstehung der heutigen App belegen: lückenloser Git-Verlauf ab dem ersten Commit, Dokumentation der eigenen Gerätefakten und Entscheidungen (`docs/ENTWICKLUNG.md`, Erkenntnisse), eigene Messungen. Dazu eine Fachperson (Recht/Lizenz) fragen, ob das genügt.
- *Grenze:* Ein Clean-Room-Verfahren trennt normalerweise die Person, die den fremden Code kennt, von der Person, die neu schreibt. Ein **nachträglicher Vergleich** (Ähnlichkeitsprüfung: Struktur, Namen, Algorithmen, Texte) kann Hinweise liefern, ersetzt aber das Verfahren nicht und ist **kein Rechtsgutachten**.
  Darf der Code überhaupt in diese Sitzung gegeben werden, hängt von seiner Lizenz ab; im Zweifel zuerst Fachperson (Recht/Lizenz) fragen. Mögliches Vorgehen: Vergleich durch eine unbeteiligte Person oder mit Werkzeugen (Textähnlichkeit) lokal, Ergebnis dokumentieren.

### Details J: Traktandum 35, Druck zu langsam (Befund aus dem Code vom 03.12.; **nichts gemessen, nichts gebaut, nichts auf dem Tablet geprüft**)
- *Wo die Zeit stecken kann (Reihenfolge wie im Code, `MainViewModel.runPrintJob`, `PrinterNetwork`, `IppPrinter`):*
  1. **Warten auf den Upload**, falls der WLAN-Wechsel an ist: bis zu **30 s**, bevor das WLAN gewechselt wird.
  2. **Wechsel ins Drucker-WLAN** (`WifiNetworkSpecifier`): Zeitgrenze 30 s; dazu die Systemabfrage «Verbinden», die eine Person bestätigen muss. Dauer auf dem Tablet **unbekannt**.
  3. **Druckersuche bei jedem Druck neu:** im WLAN-Wechsel-Weg entsteht für jeden Druck ein **neues** `IppPrinter`-Objekt, der Zwischenspeicher für gefundene Warteschlangen greift also nie.
     Es werden 7 Pfade **parallel** mit `Get-Printer-Attributes` abgefragt (`/printers/QW410-4x6`, `…-4x4`, `/ipp/print`, `/printers/dnpimage`, `/printers/QW410`, `/ipp`, `/`). Die Suche wartet auf den **langsamsten**
     (Verbindungs-Zeitgrenze 5 s, **Lese-Zeitgrenze 90 s**). Wie der WCMPlus auf unbekannte Pfade antwortet (sofort mit Fehler oder gar nicht), ist **unbekannt**.
  4. **PDF verpacken:** das JPEG wird 1:1 eingebettet (Millisekunden, Annahme); die Dateigrösse des Druck-JPEG ist **nicht gemessen**.
  5. **Senden (`Print-Job`):** wartet auf die Antwort des WCMPlus (Lese-Zeitgrenze 90 s). **Unbekannt**, ob die Antwort sofort nach der Annahme kommt oder erst nach dem Druck.
  6. **Feste Pause von 2,5 s** («Zurück ins Internet-WLAN …») nach jedem Druck, danach die Rückkehr ins Gast-WLAN durch Android.
  7. **Der Drucker selbst** (DNP QW410, Thermosublimation, mehrere Durchgänge je Abzug): Druckdauer pro 4x6-Abzug laut Hersteller **nicht nachgeschlagen**. Bei 2 oder 3 Abzügen (ein Auftrag mit `copies`) vervielfacht sie sich; Aufträge laufen ausserdem nacheinander (`printLock`).
- *Mess-Schritte, die nichts kosten:* Stoppuhr von Hand (Tippen bis Abzug im Fach) als Ausgangswert; **ohne Papier** lassen sich WLAN-Wechsel, Suche und Antwortzeit des Druckers (`Get-Printer-Attributes`) messen.
- *Mess-Vorschlag (Entwurf):* Zeitstempel je Schritt (Upload-Warten, Bild lesen, WLAN verbinden, Suche inkl. Zeit je Pfad, Senden mit Dateigrösse, Pause, Gesamt) ins Log (Tag `Fotobox`) und je Foto in den Verlauf (`status.json`, sichtbar im Reiter «Fotos»);
  ein Test-Knopf im Reiter «Drucker» ohne Papier; optional (Schalter, Standard aus) nach dem Senden den Auftragsstatus abfragen (`Get-Job-Attributes`), um die Zeit des Druckers selbst zu sehen. Ob der WCMPlus den Befehl kennt, ist **nicht geprüft**;
  die Abfrage hält das Tablet länger im Drucker-WLAN.
- *Mögliche Massnahmen nach der Messung (Vermutungen, nicht belegt):* Suche überspringen oder auf die bekannte Warteschlange begrenzen (Ergebnis merken), feste Pause kürzen, WLAN-Wechsel vor dem Tippen vorbereiten, Abzüge nicht als ein grosser Auftrag senden, JPEG verkleinern.
- *Gebaut am 03.12. (nur kompiliert, **nicht auf dem Tablet geprüft**):* `print/PrintTimings.kt` (Stoppuhr, Log-Präfix `Druckzeit`, Tag `Fotobox`); Schritte ab dem Tippen: Auftrag speichern, Warten auf frühere Aufträge, Foto lesen, Warten auf Upload, Bild vorbereiten,
  WLAN-Wechsel, Suche (mit Zeit je Pfad), PDF, Senden, Netz freigeben, feste Pause. Die Zusammenfassung steht je Foto im Verlauf (Reiter «Fotos», Foto antippen). Setup, Reiter «Drucker» (unten): **«Messung ohne Papier»** (WLAN-Wechsel, Suche,
  5 Antwortzeiten des Druckers, Signal im Drucker-WLAN, Rückkehr ins Internet) und der Schalter **«Beim Drucken auch die Zeit im Drucker messen»** (Standard aus; fragt nach dem Senden `Get-Job-Attributes` ab; ob der WCMPlus das kann, ist offen, dann steht «Abfrage nicht möglich» im Ergebnis).
- *Messen (Vorschlag):* 1) «Messung ohne Papier» 3-mal tippen, Ergebnis abfotografieren. 2) Schalter «Zeit im Drucker messen» einschalten, einen echten Druck (1 Abzug) auslösen, dabei mit der Stoppuhr von Hand die Zeit vom Tippen bis zum Abzug im Fach nehmen,
  danach Foto im Reiter «Fotos» antippen und die Druckzeiten abfotografieren. 3) Schalter wieder ausschalten (er verlängert den Druck für Gäste). Optional Log: `./adb logcat -d -s Fotobox:V | grep Druckzeit`.
