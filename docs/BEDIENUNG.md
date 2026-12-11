# Bedienung der App

Beschreibung der Bildschirme und Knöpfe (Beschriftungen aus dem Code, mit Screenshots abgeglichen) (Stand: `main` mit Release `v0.1.36`). Einrichtung und Fehlersuche:
[EINRICHTUNG.md](EINRICHTUNG.md). Überblick: [README.md](../README.md).

> Die Screenshots (`docs/bilder/`) stammen vom Xiaomi-Tablet mit Version 0.1.36 (16df1e6). Die Beschreibung folgt dem Quellcode und wurde
> mit den Screenshots abgeglichen. QR-Codes und der Nextcloud-Link auf den Bildern sind geschwärzt bzw. durch einen Platzhalter ersetzt.

## Ablauf im Überblick

Splash (ca. 2 s, mit Versionsanzeige) → **Setup-Modus** (Einrichtung) → **Start** → **Retail-Modus** (Gäste): Startbildschirm → Kamera → Ergebnis → zurück zum Startbildschirm.

## 1. Setup-Modus (Personal)

Oben die Reiter, unten der grosse **Start**-Knopf, oben rechts **⏻** (App beenden, verlangt die PIN). Unten steht die aktive Konfiguration mit Version. Das ⏻-Symbol oben rechts wird auf dem Tablet als Kästchen-Zeichen dargestellt (Symbol fehlt in der Schrift), der Knopf öffnet trotzdem die PIN-Abfrage «App beenden».

![Setup: App beenden](bilder/setup-app-beenden.jpg)

**Reihenfolge der Reiter (neu seit Version 0.1.14x, Zweig `claude/festive-lamport-h0abxg`):** von links nach rechts, je weiter links desto technischer (einmal einrichten), je weiter rechts desto näher am Alltag.
Die Screenshots weiter unten zeigen noch die alte Aufteilung («Konfiguration», «Warteschlange», «WLAN»); die Inhalte sind unverändert, nur anders verteilt:

| Reiter (neu) | Inhalt | Früher |
|---|---|---|
| **System** | WLAN und WCMPlus-Status, Sicherheit (PIN, Kiosk), Freistellungs-Technik (Haarmodell, Diagnose-Zeile) | WLAN, Konfiguration |
| **Drucker** | WCMPlus-Verbindung, Drucker-WLAN, Druckformat, Testdruck | Drucker |
| **QR & Upload** | Upload-Ziel und Zugang, Upload-Warteschlange, QR-Code von Hand | Konfiguration, Warteschlange |
| **Kamera** | Front-/Rückkamera, Belichtung, Zoom | Kamera |
| **Ablauf** | Timer, automatisch drucken, Zeitlimit des Ergebnisses | Konfiguration |
| **Aussehen** | Banner, Foto-Hintergründe, Startbildschirm | Konfiguration |
| **Fotos** | Foto-Verlauf | neu |

Beim Öffnen des Setups erscheint zuerst «Aussehen». Die Anzahl wartender Uploads steht in Klammern am Reiter «QR & Upload», ein «(!)» am Reiter «Fotos» zeigt einen fehlgeschlagenen Druck.

### Reiter «Konfiguration»

![Setup Konfiguration, oben](bilder/setup-konfiguration-1.jpg)
![Setup Konfiguration, unten](bilder/setup-konfiguration-2.jpg)

| Bereich | Inhalt |
|---|---|
| **Foto – Banner unten** | Feld «Text im Banner rechts» (max. 28 Zeichen, Zähler und **Vorschau** darunter) |
| **Foto – Hintergrund** | Auswahl «Kein Hintergrund» (echter Hintergrund bleibt) oder ein Bild; **Bild hinzufügen (Galerie)**, **Ausgewähltes Bild löschen** (nur eigene Bilder). Schalter «Gäste wählen den Hintergrund beim Fotografieren». Die Personen werden freigestellt und vor das Bild gesetzt; im Live-Bild nur als halbtransparente Andeutung, freigestellt erst im fertigen Foto. Klappt die Freistellung nicht oder wird keine Person erkannt, steht ein Hinweis oben auf dem Ergebnis-Bildschirm |
| **Retail-Modus – Startbildschirm** | «Überschrift», «Text des Start-Knopfs», **Hintergrundbild wählen** / **Entfernen** |
| **Ablauf – Timer und Druck** | «Timer vor dem Foto»: **3 s / 5 s / 10 s**; Schalter «Foto automatisch drucken (1 Abzug)» |
| **Download – Upload-Ziel für QR-Code** | Ziel «SharePoint (Power Automate)» oder «Nextcloud» mit den jeweiligen Feldern, **Upload testen** (zeigt Link und QR-Code zum Testfoto) |
| **SharePoint – QR-Code erstellen** | Hilfsfunktion: einen SharePoint-Link einfügen → **QR-Code erzeugen**, dann **Herunterladen** / **Teilen** |
| **Sicherheit – PIN** | Anzeige «Kiosk: Device Owner (volle Sperre)» bzw. «kein Device Owner – nur «Bildschirm fixieren»»; «Neue PIN (mind. 4 Zeichen)» → **PIN speichern** |

### Reiter «Kamera»

![Setup Kamera](bilder/setup-kamera.jpg)

Live-Vorschau (4:3). **Frontkamera** / **Rückkamera**, Schieberegler **Belichtungskorrektur** und **Zoom**. Fehlt die Berechtigung, steht
«Bitte Kamera-Zugriff erlauben.».

### Reiter «Drucker»

![Setup Drucker, oben](bilder/setup-drucker-1.jpg)
![Setup Drucker, WLAN und Druckformat](bilder/setup-drucker-2.jpg)
![Setup Drucker, Druckformat](bilder/setup-drucker-3.jpg)

1. **WCMPlus-Verbindung:** Statuspunkt (grün = verbunden, rot = nicht erreichbar) mit Adresse; **Erneut prüfen**, **Drucker testen** und **Erweiterte Verbindung anzeigen** (Adresse von
   WCMPlus, Pfad für Verbindungstest, Zugangs-Token, Drucker-Adresse IPP – leer = automatisch suchen; gilt erst nach **Verbindung speichern**).
   Das Ergebnis erscheint darunter: «Gefundene Druckwarteschlangen» (z. B. `QW410-4x4`, `QW410-4x6` mit IPP-Adresse), «Verwendet wird: QW410-4x6», `printer-state`, `printer-state-reasons` und die unterstützten Dokumentformate.
   Im Screenshot steht die WCMPlus-Verbindung auf «Nicht erreichbar» (Portal `192.168.4.1:80`), obwohl die Druckwarteschlangen gefunden wurden: Portal-Prüfung und Druckersuche sind getrennte Abfragen.
2. **Drucker-WLAN automatisch:** Schalter «Zum Drucken ins Drucker-WLAN wechseln», Name, Passwort und Adresse des Drucker-WLANs,
   **Drucker-WLAN testen**.
3. **Druckformat:** «Druckformat (Warteschlange des Druckers)», «Skalierung» (Einpassen / Füllen (zuschneiden) / Drucker entscheidet),
   «Ausrichtung» (Automatisch / Quer / Hoch / Nicht senden), «Bild drehen» (0°/90°/180°/270°), **Testdruck (Foto mit Banner)**.
   Hinweis in der App: Gäste können bis zu 3 Abzüge drucken. «Druckformat» bietet «Automatisch (4x6)», `QW410-4x4` und `QW410-4x6`. Im Screenshot sind Einpassen, Quer und 90° gewählt (Werte dieses Tablets, keine allgemeine Empfehlung).

### Reiter «Fotos» (Foto-Verlauf; Paket 2 vom 11.12. noch nicht auf dem Tablet getestet, kein Screenshot)

Die letzten Fotos (Standard 6, höchstens 24 Stunden; beides einstellbar, bei der Anzahl auch **Alle**, bei der Aufbewahrung auch **unbegrenzt**) mit Vorschaubild, Uhrzeit sowie Status von Druck und Download. Ein Tippen öffnet die Grossansicht mit
**Erneut drucken** (1–3 Abzüge; bei einem Fehler bis zu zweimal neu versucht, je mit 1 Abzug), **Erneut hochladen** (zeigt den neuen QR-Code), **Exportieren** (Dateien im Ordner «Downloads/Fotobox»)
und **Löschen** (PIN). **Alle löschen** fragt zuerst nach (mit Häkchen «Download-Links in Nextcloud gleichzeitig widerrufen», standardmässig an; die Fotodateien in Nextcloud bleiben immer) und verlangt die PIN. Schlägt ein Druck fehl, steht am Reiter «(!)». Gäste sehen diese Liste nie.

**ZIP-Export:** Vor jedem Foto steht ein Häkchen. **Alle als ZIP exportieren** oder **Auswahl als ZIP** schreibt eine Datei `fotobox-verlauf-<Datum>.zip` in «Downloads/Fotobox» (Inhalt wählbar: Druck und digital, nur Druck, nur digital; Dateien `<ID>-druck.jpg` und `<ID>-digital.jpg`). Kein PIN nötig, wie beim Einzelexport.

**Speicher:** Unter den Einstellungen steht, wie viel der Verlauf und die wartenden Uploads belegen, wie viel auf dem Tablet frei ist und wie viel Arbeitsspeicher die App braucht. Bei «Alle» oder «unbegrenzt» füllt sich der Speicher; unter 300 MB freiem Platz löscht die App die ältesten Fotos selbst (die neuesten 3 und wartende Druckaufträge bleiben).

### Reiter «QR & Upload»: Upload-Warteschlange

![Setup Warteschlange](bilder/setup-warteschlange.jpg)

«Wartende Fotos: N» (grün bei 0, sonst rot, mit Platzbedarf und Alter des ältesten). Nicht hochgeladene Fotos warten hier und werden **automatisch gesendet**, sobald das Internet da ist
(Prüfung alle 2 Minuten, nicht während der Aufnahme oder des Druckens; Schalter «Automatisch senden»). **Jetzt senden** versucht es sofort,
**Als ZIP exportieren** sichert die wartenden Fotos nach «Downloads/Fotobox», **Leeren …** verwirft sie (mit Rückfrage). **Löschregel:** wartende Fotos werden nach 1, 3, 7 (Standard), 30 Tagen oder nie gelöscht.
Am Reiter steht die Anzahl in Klammern. Ein gesendetes Foto steht im Verlauf danach als «hochgeladen» mit neuem Link.

**Upload und QR-Code ausschalten:** Ganz oben im Abschnitt «Upload-Ziel für QR-Code» der Schalter «Upload und QR-Code verwenden» (Standard an). Aus: kein Hochladen, kein QR-Code (das Ergebnis zeigt nur die Druck-Version), keine automatische Warteschlange. Von Hand geht es im Entwicklermodus trotzdem: «Hochladen» bei einem Foto im Reiter «Fotos» und «Jetzt senden» in der Warteschlange (Ziel und Zugang müssen eingerichtet sein). Foto, Druck und Verlauf laufen weiter.

### Reiter «WLAN»

![Setup WLAN](bilder/setup-wlan.jpg)

Hinweis zum Netz, der Knopf **Android-WLAN-Einstellungen öffnen**, darunter der WCMPlus-Status (im Screenshot «WCMPlus: nicht erreichbar», weil das Tablet im Internet-WLAN war) und **Erneut prüfen**.

## 2. Retail-Modus (Gäste)

1. **Startbildschirm:**

   ![Startbildschirm](bilder/welcome.jpg)

    Hintergrundbild, Logo, Überschrift und der weisse Start-Knopf (Text einstellbar). Unten rechts klein die Version. Ist der Kiosk nicht gesperrt, erscheint oben rechts der Hinweis «Kiosk-Sperre nicht aktiv: in den Android-Einstellungen «Bildschirm fixieren» einschalten (oder App als Device Owner einrichten).» ([Bild](bilder/welcome-hinweis.jpg)).
2. **Kamera:**

   ![Kamera im Retail-Modus](bilder/kamera-retail.jpg)

    Live-Bild. Ein **Tipp irgendwo auf das Bild** oder auf den **runden Auslöser** rechts startet den Timer; der Countdown erscheint gross
   in der Mitte. Oben links Logo und der Knopf **‹** (zurück zum Start). Unten rechts der Text-Sticker. Fehlt die Berechtigung:
   «Bitte Kamera-Zugriff erlauben.».
3. **Ergebnis («Ihr Foto»)** (Querformat, QR-Code geschwärzt):

   ![Ergebnis](bilder/ergebnis.jpg)

  
   - (Nur bei eingeschaltetem Upload.) Links bzw. oben **DIGITALE VERSION** mit QR-Code und «ZUM HERUNTERLADEN SCANNEN». Während des Uploads «QR-Code wird erstellt …».
     Schlägt es fehl: Hinweis «Der Download-Link konnte nicht erstellt werden …» und **Nochmals versuchen** (das Foto wartet zusätzlich in der Warteschlange).
   - Rechts bzw. unten **DRUCK-VERSION** mit **−** / **+** (Anzahl Abzüge, 1–3); gedruckt wird mit dem beschrifteten Knopf **✓ Drucken** unten rechts (Stand 11.12.). Danach der Fortschritt, bei Erfolg
     «Ihr Foto wird gedruckt.». Bei Fehler sehen Gäste «Das Foto konnte nicht gedruckt werden …» (die technische Meldung steht im Reiter «Fotos») und den Ausweg **Über Android-Druckdialog drucken**.
   - Derselbe Knopf heisst nach dem Druck **✓ Fertig**, beendet und führt zum Startbildschirm. Nach **90 Sekunden** ohne Eingabe passiert das automatisch (einstellbar im Setup unter «Ablauf»; solange gedruckt wird, läuft die Zeit nicht ab).
   - Ist «Foto automatisch drucken» eingeschaltet, startet der Druck (1 Abzug) ohne Knopfdruck.

### Verwaltung / Beenden aus dem Retail-Modus

![PIN-Abfrage im Retail-Modus](bilder/pin-retail-beenden.jpg)

**Langer Druck** auf das Logo (Startbildschirm, Kamera) bzw. den Banner (Ergebnis) öffnet die PIN-Abfrage «Retail-Modus beenden» (Feld «PIN», bei falscher Eingabe «PIN falsch»,
**OK** / **Abbrechen**). Mit richtiger PIN geht es zurück in den Setup-Modus; ⏻ dort beendet die App.

## Offen

- Nicht als Screenshot vorhanden: Ergebnis-Seite bei Upload-/Druckfehler («Nochmals versuchen», «Über Android-Druckdialog drucken»), laufender Countdown, Android-Systemfenster beim WLAN-Wechsel.
- Das Kästchen-Zeichen statt ⏻ ist eine Beobachtung vom Tablet; ob es ein Schriftproblem der App ist, ist ungeklärt.
