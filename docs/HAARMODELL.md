# Haarmodell: Stufenwahl und Modellvergleich (11.12.2026)

Zu Traktandum 42 (Paket 6), Details Z in `docs/TRAKTANDEN.md`. **Gebaut, nicht auf dem Tablet getestet.**

## Stufen in den Einstellungen
Setup, Reiter «System», «Freistellung (technisch)»: **Kein Modell** (nur ML-Kit-Personen-Erkennung), **Jetziges Modell** (MediaPipe `hair_segmenter`, 512 px, 0,8 MB), **Bestes Modell** (zusätzlich `selfie_multiclass_256x256`, 16 MB).
Standard: «Jetziges Modell» (wie bisher). Gespeichert als `hairModelLevel`; der alte Schalter `backgroundHairModel` wird einmalig als Vorgabe gelesen.

## Geprüfte Kandidaten
| Modell | Grösse | Auflösung | Haar | Lizenz (nach Modellkarte, nicht neu geprüft) | Stand |
|---|---|---|---|---|---|
| MediaPipe `hair_segmenter` | 0,78 MB | 512 | eigene Klasse | Apache 2.0 | **Jetziges Modell** |
| MediaPipe `selfie_multiclass_256x256` | 15,6 MB | 256 | Klasse 1 von 6 (Logits, Softmax) | Apache 2.0 | **Bestes Modell** (zusätzlich) |
| MediaPipe `selfie_segmenter` | 0,25 MB | 256 | nein, nur Person | Apache 2.0 | bleibt als Familie von ML Kit |
| MODNet (Portrait-Matting) | ca. 25 MB | 512 | echte Alpha-Maske, Haarsträhnen | Apache 2.0 | **nicht eingebaut**, siehe unten |
| BiRefNet / U²-Net | 170 MB und mehr | 1024 | sehr gut | MIT bzw. Apache 2.0 | zu gross, zu langsam fürs Tablet |

Die Formen (Eingang `[1,256,256,3]`, Ausgang `[1,256,256,6]`) wurden am 11.12. mit `ai-edge-litert` am heruntergeladenen Modell nachgeprüft; die Ausgabe sind Logits, kein Softmax.

## Warum nicht MODNet oder ein Matting-Modell
Ein echtes Matting-Modell wäre die qualitativ beste Lösung für feine Haare. In dieser Cloud-Umgebung waren die Gewichte aber nicht erreichbar (Hugging Face und fremde GitHub-Repositories gesperrt; nur Google-Storage mit den MediaPipe-Modellen), also nicht herunterladbar, nicht prüfbar, nicht konvertierbar.
Deshalb wurde «Bestes Modell» mit dem erreichbaren MediaPipe-Modell gebaut. Die Stufenwahl ist so angelegt (`HairModel.Kind`), dass ein weiteres Modell (z. B. MODNet als TFLite) als vierter Eintrag ergänzt werden kann, sobald die Datei im Repository liegt.
**Nächster Schritt, falls «Bestes Modell» nicht überzeugt:** MODNet als TFLite bereitstellen (Netzfreigabe oder Datei von Hand ins Repository), zusätzlich als dritte Stufe oder anstelle von `selfie_multiclass`.

## Grösse
Modelldatei +15,6 MB im Repository (Git-Historie wächst einmalig). APK-Zuwachs: Modell liegt unkomprimiert in den Assets, daher ungefähr +15 MB; **nicht gemessen**, am Actions-Artefakt ablesen. Alternative bei Bedarf: Modell beim ersten Einschalten von Nextcloud nachladen (nicht gebaut).

## Grenzen
- Bestes Modell kostet zwei Modelle × (Bild + Ausschnitt); Laufzeit auf dem Xiaomi-Tablet **nicht gemessen** (jetziges Modell: 107–117 ms je Bild, `docs/ERKENNTNISSE-2026-11-27.md` 5.4).
- Das Nahbereichs-Tor bleibt: Personen, die ML Kit ganz übersieht, bekommen auch mit dem besten Modell keine Haare.
- Test ohne Papier: Foto aufnehmen, Diagnose-Zeile und Logzeile «Haarmodell (MULTICLASS+HAIR) … ms» vergleichen; «Messung ohne Papier» bleibt unverändert.

## Tablet-Leistung (Datenblatt von Müller Urs, 11.12.)
Snapdragon 8 Gen 2, 8 oder 12 GB RAM (LPDDR5X), UFS 4.0: Oberklasse. Grössere Modelle sind deshalb realistisch; ein Matting-Modell wie MODNet (ca. 25 MB) dürfte problemlos laufen, auch BiRefNet lite wäre denkbar. **Alles ungemessen**, genaue RAM-Variante des Geräts nicht bekannt.
