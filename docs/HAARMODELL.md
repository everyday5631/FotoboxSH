# Haarmodell: Stufenwahl und Modellvergleich (11.12.2026)

Zu Traktandum 42 (Paket 6), Details Z in `docs/TRAKTANDEN.md`. **Gebaut; auf dem Tablet von Müller Urs am 11.12. ausprobiert (Premium-Modell: «braucht lang, aber wirklich gut», deutlicher Unterschied, vor allem blonde Haare auf hellem Hintergrund). Zeiten nicht gemessen, Gruppen nicht getestet.**

## Stufen in den Einstellungen
Setup, Reiter «System», «Freistellung (technisch)»: **Kein Modell** (nur ML-Kit-Personen-Erkennung), **Basis-Modell** (früher «Basis-Modell») (MediaPipe `hair_segmenter`, 512 px, 0,8 MB), **Premium-Modell** (zusätzlich `selfie_multiclass_256x256`, 16 MB).
**Fünf Stufen** (11.12., nach Wunsch «baue beide ein»): Kein, Basis, **Erweitert** (zusätzlich `selfie_multiclass`, 16 MB) und **Premium** (MODNet 26 MB plus Jetziges). Standard: «Basis-Modell» (wie bisher). Gespeichert als `hairModelLevel`; der alte Schalter `backgroundHairModel` wird einmalig als Vorgabe gelesen.

## Geprüfte Kandidaten
| Modell | Grösse | Auflösung | Haar | Lizenz (nach Modellkarte, nicht neu geprüft) | Stand |
|---|---|---|---|---|---|
| MediaPipe `hair_segmenter` | 0,78 MB | 512 | eigene Klasse | Apache 2.0 | **Basis-Modell** |
| MediaPipe `selfie_multiclass_256x256` | 15,6 MB | 256 | Klasse 1 von 6 (Logits, Softmax) | Apache 2.0 | **Erweitertes Modell** (zusätzlich) |
| MediaPipe `selfie_segmenter` | 0,25 MB | 256 | nein, nur Person | Apache 2.0 | bleibt als Familie von ML Kit |
| MODNet (Portrait-Matting), `litert-community/MODNet-LiteRT` | 26,2 MB | 512 | echte weiche Alpha-Maske, Haarsträhnen | Apache 2.0 (Modellkarte) | **Premium-Modell** |
| BiRefNet / U²-Net | 170 MB und mehr | 1024 | sehr gut | MIT bzw. Apache 2.0 | zu gross, zu langsam fürs Tablet |

Die Formen (Eingang `[1,256,256,3]`, Ausgang `[1,256,256,6]`) wurden am 11.12. mit `ai-edge-litert` am heruntergeladenen Modell nachgeprüft; die Ausgabe sind Logits, kein Softmax.

## MODNet («Premium-Modell»)
Quelle: Hugging Face `litert-community/MODNet-LiteRT` (`modnet.tflite`, 26 166 776 Byte, Gewichte von ZHKKKe/MODNet). Eingang `[1,3,512,512]` NCHW, RGB, `(x/255-0.5)/0.5`; Ausgang `[1,1,512,512]` Alpha 0..1. Form und Ausgabebereich am 11.12. mit `ai-edge-litert` nachgeprüft (Ausgabe 0..1).
Laufzeit **auf dem Cloud-Rechner** (nicht auf dem Tablet): ca. 0,2 s je Bild bei 4 Threads, CPU. Auf dem Snapdragon 8 Gen 2 **nicht gemessen**.
Einbau: MODNet läuft auf Erkennungsbild und Personen-Ausschnitt; das weiche Alpha wird nicht verschärft, sondern mit dem selben Nahbereichs-Tor (nur nahe an der erkannten Person) per Maximum zur ML-Kit-Maske gelegt, danach Guided Filter wie bisher. Das jetzige Haarmodell läuft zusätzlich mit.
**Grenze:** MODNet ist für Porträts mit **einer** Hauptperson trainiert; Gruppen sind **nicht getestet** (Annahme: weniger zuverlässig).

## BiRefNet: nicht eingebaut (Begründung)
`BiRefNet_lite` (MIT, `onnx-community/BiRefNet_lite-ONNX`) gibt es nur als ONNX: 224 MB (fp32) oder 114 MB (fp16), Eingang fest 1024 x 1024. Gemessen auf dem Cloud-Rechner (fp16, CPU, ONNX Runtime): **Laden plus erste Inferenz dauerten zusammen über 2 Minuten (von mir abgebrochen, Laden und Rechnen nicht getrennt gemessen; fp16 hat auf der CPU keine schnellen Kerne, fp32 wäre schneller)**.
Zusätzlich: Datei grösser als die 100-MB-Grenze von GitHub (nicht ins Repository), braucht ONNX Runtime Android (+ ca. 15 MB), ein Nachlade-Verfahren und Prüfsumme. Für den Gästebetrieb (Foto, danach wenige Sekunden warten) ungeeignet. Möglich später als Nachbearbeitung oder mit GPU/NNAPI; **nichts davon gebaut oder auf dem Tablet gemessen.**

## Grösse
Modelldateien +15,6 MB (multiclass) und +26,2 MB (MODNet) im Repository (Git-Historie wächst einmalig). APK-Zuwachs: Modelle liegen unkomprimiert in den Assets, daher ungefähr +42 MB; **nicht gemessen**, am Actions-Artefakt ablesen. Alternative bei Bedarf: Modell beim ersten Einschalten von Nextcloud nachladen (nicht gebaut).

## Grenzen
- «Erweitertes»/«Premium-Modell» kosten zwei Modelle × (Bild + Ausschnitt); Laufzeit auf dem Xiaomi-Tablet **nicht gemessen** (jetziges Modell: 107–117 ms je Bild, `docs/ERKENNTNISSE-2026-11-27.md` 5.4).
- Das Nahbereichs-Tor bleibt: Personen, die ML Kit ganz übersieht, bekommen auch mit dem besten Modell keine Haare.
- Test ohne Papier: Foto aufnehmen, Diagnose-Zeile und Logzeile «Haarmodell (MULTICLASS+HAIR) … ms» vergleichen; «Messung ohne Papier» bleibt unverändert.

## Tablet-Leistung (Datenblatt von Müller Urs, 11.12.)
Snapdragon 8 Gen 2, 8 oder 12 GB RAM (LPDDR5X), UFS 4.0: Oberklasse. Grössere Modelle sind deshalb realistisch; ein Matting-Modell wie MODNet (ca. 25 MB) dürfte problemlos laufen, auch BiRefNet lite wäre denkbar. **Alles ungemessen**, genaue RAM-Variante des Geräts nicht bekannt.
