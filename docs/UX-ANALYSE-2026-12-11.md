# UX-Analyse der Fotobox-App (11.12.2026)

Anlass: Auftrag von Müller Urs («UX analysieren und UI optimieren»). Grundlage: der Code (Stand `main` plus PR #43, Paket 2),
die beiden Bildschirmaufnahmen vom 10.12. (`Screenrecorder-2026-12-10-14-42-31-444.mp4` und `…14-54-36-465.mp4`, Version 0.1.203, aus je einem Bild alle 6 Sekunden gelesen)
und die Traktanden-Liste. **Nichts davon wurde auf dem Tablet getestet**; die Umsetzung (Teil 3) ist ungetestet und wird in der CI nur gebaut.

Zielgruppen: **Gäste** des Pflege- und Betreuungszentrums (oft ältere Personen, Angehörige, Mitarbeitende am Fest; sie kennen die App nicht, lesen nicht lange,
tippen mit dem Finger) und **Personal** (Einstellungs-Reiter, mit Fachwissen, aber unter Zeitdruck, etwa wenn der Drucker ausfällt).

## 1. Befunde Gästeweg

Bewertung: **hoch** = Gast bleibt stecken oder versteht es falsch; **mittel** = stört, bremst; **tief** = Feinschliff. «Umgesetzt» verweist auf Teil 3.

| Nr. | Schritt | Befund | Gewicht | Stand |
|---|---|---|---|---|
| G1 | Start | Start-Knopf weiss auf goldener Animation, gut sichtbar, Text knapp («jetzt starten»). Der «👆»-Emoji hängt vom Gerät ab. | tief | Vorschlag V4 |
| G2 | Aufnahme | **Nirgends steht, wie man auslöst.** Man sieht Live-Bild, Logo, Zurück-Pfeil und einen runden weissen Knopf; dass auch ein Tipp irgendwo auf den Bildschirm genügt, erfährt der Gast nicht. | **hoch** | umgesetzt |
| G3 | Aufnahme | Zurück-Pfeil «‹» ist ein 52-dp-Kreis, schwarz auf dem Live-Bild; für zittrige Finger knapp. Texte im Hintergrund-Wähler 12–14 sp, auf dem Live-Bild schwer lesbar. | mittel | umgesetzt (64 dp, 14–18 sp) |
| G4 | Aufnahme | Countdown-Zahl, Ladekreis, «Foto aufgenommen!» und Auswahlrahmen nutzen das alte Logo-Gold `#EFBB50`; im neuen Design ist Sonnengelb `#F9B119` der Hauptton (Traktandum 48). | mittel | umgesetzt |
| G5 | Aufnahme | Nach dem Auslösen ist die Rückmeldung («Foto aufgenommen! … Sie können sich jetzt wieder bewegen.») klar und gut. | – | bleibt |
| G6 | Ergebnis | Der Haken unten rechts hat **zwei Bedeutungen** (vor dem Druck: drucken, danach: fertig) und trägt keine Beschriftung. Gäste, die ihn zum ersten Mal sehen, erraten nicht, dass er druckt (der Hinweis steht weit weg in der Druck-Spalte). | **hoch** | umgesetzt (beschriftet: «Drucken», «Bitte warten», «Fertig») |
| G7 | Ergebnis | **Technische Fehlertexte für Gäste**: «UnknownHostException: Unable to resolve host "nextcloud.resol.name" …» und beim Druck «IllegalStateException: Drucker-WLAN … nicht erreichbar» (Video 2, Bild 2 bis 8). Verunsichert und hilft dem Gast nicht. | **hoch** | umgesetzt (verständlicher Satz; Grund bleibt im Verlauf «Fotos» bzw. im Log) |
| G8 | Ergebnis | Statuszeile «Verbinde mit Drucker-WLAN … (bitte ggf. «Verbinden» bestät…» läuft **unter den Haken** und wird abgeschnitten (Video 1 und 2, mehrfach). | mittel | umgesetzt (Platz unten reserviert, Schrift grösser, zentriert) |
| G9 | Ergebnis | «−» und «+» sind kleine Standardknöpfe (rund 40 dp, kleine Schrift); der Zähler «1 Abzug» 20 sp. | mittel | umgesetzt (64-dp-Kreise, Zähler 26 sp) |
| G10 | Ergebnis | Der Hinweis «Hintergrund: keiner gewählt (Original).» stand in beiden Videos als gelbe Warnung für Gäste. Das war die Diagnose-Zeile; seit Traktandum 24 ist sie standardmässig aus. | mittel | schon erledigt (24) |
| G11 | Ergebnis | Das Zeitlimit (90 s) ist für Gäste unsichtbar: Wer in Ruhe liest, landet unerwartet auf dem Start. Das Foto bleibt im Verlauf, aber der QR-Code ist weg. | mittel | Vorschlag V2 |
| G12 | Ergebnis | «QR-Code wird erstellt …» bleibt als graue Zeile stehen, solange Upload läuft (Video 1: mehrere Sekunden, ohne Bewegung). Eine Ladeanzeige würde zeigen, dass etwas geschieht. | tief | Vorschlag V3 |
| G13 | Ergebnis | Haus-Symbol unten links: Linienzeichnung, Grösse 64 dp, ohne Beschriftung. Mit «Fertig» neben dem Haken ist der Weg zurück doppelt abgedeckt; ob das Haus noch nötig ist, entscheidet der Tablet-Test. | tief | Vorschlag V5 |

## 2. Befunde Personal (Einstellungs-Reiter)

| Nr. | Bereich | Befund | Gewicht | Stand |
|---|---|---|---|---|
| P1 | Fotos | **ZIP-Export gibt zu wenig Rückmeldung**: «ZIP-Export läuft …» und das Ergebnis erscheinen als gelbe Meldung oben (ausserhalb des Blickfelds, wenn man nach unten gescrollt hat); die Knöpfe bleiben während des Exports aktiv (Doppelklick möglich); der Erfolgshinweis bleibt dauerhaft stehen. | **hoch** | erledigt durch Paket 2 (#43, nach dieser Analyse gemergt): Dialog «ZIP-Export läuft» und Ergebnisdialog; in diesem PR nicht doppelt gebaut |
| P2 | Drucker | Der Druckertest listet alle geprüften Adressen (7 bis 8 Zeilen `ipp://192.168.4.1:631/… Failed to connect`) in kleiner Schrift; das Ergebnis («Drucker nicht gefunden») geht darin unter (Video 2, Bild 11 bis 14). | mittel | umgesetzt (Ergebnis in der ersten Zeile fett, Rest hinter «Details anzeigen») |
| P3 | Allgemein | Schriften im Setup 11–13 sp (Hilfetexte, Reiter 14 sp). Auf dem Tablet bei normaler Armlänge lesbar, für Kurzsichtige knapp. Grössere Umbauten sind eine Gestaltungsfrage. | tief | Vorschlag V6 |
| P4 | Allgemein | Der dunkle Start-Knopf ist in Version 0.1.203 (Video) kaum lesbar (dunkle Schrift auf Navy). Seit Traktandum 41 (Sonnengelb, Anthrazit-Schrift, getestet am 10.12.) behoben. | – | schon erledigt (41) |
| P5 | Verlauf | Detaildialog zeigt Druckzeiten und Fehlertexte in 11–12 sp; für die Messung gewollt (Vorgabe: Mess- und Prüffunktionen bleiben). | – | bleibt |

## 3. Umgesetzt in diesem PR (Paket 1, Traktandum 51; ungetestet)

- **Aufnahme:** Hinweis «Zum Fotografieren tippen …» oben, grösserer Zurück-Knopf, lesbarere Texte im Hintergrund-Wähler, Sonnengelb statt Logo-Gold (Traktandum 48, Teil Farben).
- **Ergebnis:** beschrifteter Haken («Drucken» / «Bitte warten» / «Fertig»), grössere «−/+»-Knöpfe, Statuszeile nicht mehr unter dem Haken, **keine technischen Fehlertexte mehr für Gäste** (Grund bleibt im Verlauf «Fotos»).
- **Farben (48):** Countdown, Ladekreis, Statustext, Auswahlrahmen, «FOTOBOX» im Splash und die Linie im Kopfbalken jetzt Sonnengelb `#F9B119`. Die Konstante `Sonn.LogoGold` bleibt im Code (nicht mehr verwendet).
- **Personal:** Druckertest mit zugeklappten Details (P2). Die ZIP-Rückmeldung (P1) kam durch Paket 2 (#43) als Dialog.
- Mess- und Prüffunktionen sind unverändert (Druckzeiten, «Messung ohne Papier», Fehlertexte im Foto-Eintrag).
- Hinweis zu 48: Die Haus-Form wurde **nicht** angefasst (Feinjustierung braucht den Blick auf dem Tablet).

## 4. Vorschläge (Design-Entscheide, nicht umgesetzt)

| Nr. | Vorschlag | Begründung |
|---|---|---|
| V1 | **Entschieden 11.12.: Pille bleibt** (auf Build 0.1.293 getestet, Müller Urs). Ursprüngliche Frage: Pille beibehalten oder zurück zum Kreis? | Die Pille ist breiter (rund 200 dp) und verdeckt am Rand etwas mehr; Alternative: Kreis plus Text darunter. Entscheid nach dem Tablet-Test. |
| V2 | **Umgesetzt 11.12. (ungetestet):** Auf dem Ergebnis in den letzten 15 s vor dem Zeitlimit ein Hinweis «Bildschirm schliesst gleich – QR-Code jetzt scannen» mit Tipp zum Verlängern. | Gäste lesen langsam; heute verschwindet der QR-Code ohne Vorwarnung. |
| V3 | **Umgesetzt 11.12. (ungetestet):** Statt der grauen Zeile «QR-Code wird erstellt …» eine kleine Ladeanzeige an der Stelle des QR-Codes (gleiche Grösse, 150 dp), damit das Layout nicht springt. | Zeigt Fortschritt, vermeidet Sprung beim Erscheinen. |
| V4 | Start-Knopf auf dem Startbild in Sonnengelb statt weiss, sobald das Startbild ein dunkles Foto ist; auf der goldenen Animation bleibt er weiss. | Einheitlichkeit mit dem Rest, aber auf der gelben Animation würde er verschwinden. Eigener Entscheid der Nutzerperson. |
| V5 | **Entschieden 11.12. (Müller Urs): Haus bleibt**, wird zur Pille «Zum Start», gleich gross wie der Haken (gebaut, ungetestet). Ursprünglich: Haus-Symbol streichen, wenn «Fertig» im Test verstanden wird. | Weniger Knöpfe, ein Weg zurück. |
| V6 | Setup-Schriften um eine Stufe vergrössern (Hilfetexte 13 sp statt 11–12 sp, Reiter 16 sp). | Lesbarkeit; bräuchte Platz in der Reiterleiste (Scrollen schon vorhanden). |
| V7 | Der Erfolgshinweis von Einzel-Export, Hochladen usw. (obere gelbe Meldung) könnte wie beim ZIP nach 15 s verschwinden. | Gleiches Verhalten überall; betrifft viele Stellen, deshalb getrennt. |

## 5. Tablet-Testplan (für Müller Urs)

1. Kamera öffnen: Hinweis oben sichtbar? Erster Tipp irgendwo löst aus? Zurück-Pfeil trifft man leicht?
2. Foto, Ergebnis: Knopf unten rechts heisst «Drucken», nach dem Druck «Fertig»; «Bitte warten» während des Druckens.
3. «−/+» antippen: Zähler und Knopf reagieren, Statuszeile («Verbinde mit Drucker-WLAN …») ist ganz lesbar.
4. Drucker abschalten, Druck versuchen: Gast sieht nur den einfachen Satz; im Reiter «Fotos» steht die technische Meldung.
5. Internet trennen, Foto machen: Gast sieht den einfachen Satz zum Download-Link, «Nochmals versuchen» funktioniert.
6. Reiter «Fotos»: ZIP-Export (Paket 2): Dialog erscheint und das Ergebnis ist verständlich (nur zur Gegenprobe).
7. Reiter «Drucker», Drucker aus: «Drucker testen»: erste Zeile klar, «Details anzeigen» öffnet die Liste.

## 6. Nachtrag 11.12. (Rückmeldung nach Test auf Build 0.1.293)

- Die Umsetzung (Teil 3) und V2/V3 wurden von Müller Urs gut befunden; V1 (Pille) bleibt.
- **Befund aus dem Video 11:21:** Nach «Drucken» erschien die Zeile «Druckauftrag wartet …», verschob die Druck-Spalte und verkleinerte das Bild («stört das gesamte Verhältnis»). Behoben: Hinweis- und Statuszeilen haben eine feste Höhe (96 dp), nichts springt mehr. Beide Pillen haben eine Mindestbreite, damit «Drucken», «Bitte warten» und «Fertig» die Breite nicht ändern. Ungetestet.
- Das Haus ist eine Pille «Zum Start» in der Grösse des Haken-Knopfs (V5).
- **Cream statt Navy auf dem Ergebnis und beim Warten (Wunsch 11.12.):** Kopfbalken des Ergebnisses cremefarben mit farbigem Logo, Sonnengelb-Linie über die ganze Breite und Navy-Titel (wie die Kopfleiste im Setup); der Haken-Knopf ist Sonnengelb mit Anthrazit-Schrift; der Bildschirm «Foto aufgenommen!» ist cremefarben mit Navy-Schrift und gelbem Ladekreis; Statusleiste hell. Ungetestet. Bewusst unverändert: Splash (Navy mit weissem Logo), Kamerabild mit schwarzen Einblendungen, Navy als Schriftfarbe.
- **Entscheide 11.12. (Müller Urs):** V4 entfällt (Start-Knopf bleibt weiss, Sonnengelb wäre verwirrend). V6 wird zurzeit nicht gebraucht, später nochmals aufnehmen. V7 ist okay. V6 und V7 stehen als Traktandum 52 in `docs/TRAKTANDEN.md`.
