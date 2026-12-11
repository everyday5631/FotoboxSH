# Signierte Release-APK (Traktandum 30, Paket 5)

Stand: 11.12.2026. **Der Workflow wurde noch nie ausgeführt und die APK nicht auf dem Tablet getestet.** Er wurde nur auf gültiges YAML geprüft.

Workflow: `.github/workflows/release-signed.yml` («Release (signiert)»). Er baut `assembleRelease` (nicht debuggable) mit einem **eigenen Schlüssel**
und veröffentlicht als Release nur die signierte APK. Der alte Workflow `release.yml` (Debug-Zertifikat) bleibt unverändert bestehen.

## Warum nicht alles vollautomatisch?

Ein Workflow kann den Schlüssel selbst erzeugen und wiederverwenden. Er kann aber **kein Geheimnis im Repository anlegen** (GitHub erlaubt das dem
Workflow-Token nicht), und das Repository ist **öffentlich**: alles, was im Repository, in Artefakten oder in Logs liegt, kann jede Person mit GitHub-Konto lesen.
Darum braucht es genau **einen** Handgriff von dir: ein langes Passwort als Secret `KEYSTORE_PASSPHRASE` hinterlegen. Alles andere läuft automatisch.

## Wie es funktioniert

1. Erster Lauf: Der Workflow erzeugt den Schlüssel (RSA 4096, 30 Jahre gültig) mit **zufälligen Passwörtern**, packt Schlüssel und Passwörter zusammen und
   **verschlüsselt** sie (AES-256, PBKDF2) mit deinem `KEYSTORE_PASSPHRASE`. Nur die verschlüsselte Datei `keystore.tar.enc` landet auf dem Zweig `release-keystore`.
   Klartext-Schlüssel und Zufallspasswörter stehen nie im Repository, in Logs (maskiert) oder im Release.
2. Jeder weitere Lauf: lädt die verschlüsselte Datei, entschlüsselt sie mit dem Secret und signiert mit **demselben Schlüssel**. So bleiben Updates möglich.
3. Passt das Passwort nicht, bricht der Lauf ab. Ein vorhandener Schlüssel wird **nie** überschrieben oder neu erzeugt.
4. Geprüft werden Signatur, «nicht debuggable», Paketname, Version = Tag, Mindest-Android 29 und dass nicht das Debug-Zertifikat verwendet wurde.
5. Im Release liegen nur die APK, ihre SHA-256-Prüfsumme und der Fingerabdruck des Zertifikats (öffentliche Angaben).

## Vor- und Nachteile

- **Vorteil:** Du musst nichts herunterladen oder weiterkopieren; Schlüssel überlebt, solange das Repository besteht; kein Klartext öffentlich.
- **Nachteil:** Die *verschlüsselte* Datei ist öffentlich lesbar. Die Sicherheit hängt vollständig am Passwort. Darum verlangt der Workflow mindestens 20 Zeichen;
  nimm 30 oder mehr **zufällige** Zeichen (Passwortmanager). Wer das Passwort hat **und** die Datei, kann Updates für die Tablets herausgeben.
- **Nachteil:** Wird das Repository gelöscht oder der Zweig entfernt, ist der Schlüssel weg (ohne Sicherung gibt es dann nie mehr Updates für installierte Tablets). Darum Schritt 4.
- **Alternativen (nicht gebaut):** Schlüssel nur als Secret (sicherer, aber du müsstest die Datei einmal herunterladen und von Hand einfügen); Schlüssel nur als
  Workflow-Artefakt (läuft nach höchstens 90 Tagen ab und ist in öffentlichen Repositories für alle mit GitHub-Konto herunterladbar).

## Schritt für Schritt (nur du kannst das)

1. **Passwort anlegen:** Im Passwortmanager ein zufälliges Passwort mit **mindestens 30 Zeichen** erzeugen und speichern (Name z. B. «Fotobox Release-Schlüssel»).
   Dann auf GitHub im Repository: *Settings → Secrets and variables → Actions → New repository secret*. Name: `KEYSTORE_PASSPHRASE`, Wert: dieses Passwort. Speichern.
2. **Einstellung prüfen:** *Settings → Actions → General → Workflow permissions* → «Read and write permissions» (wie in `docs/RELEASE.md`).
3. **Release starten:** *Actions → Release (signiert) → Run workflow*. Tag z. B. `v0.2.0`, Ref leer lassen (= `main`). Warten (ca. 5 Minuten, erster Lauf etwas länger).
4. **Sicherung (einmal, nach dem ersten erfolgreichen Lauf):** Auf GitHub den Zweig `release-keystore` öffnen, die Datei `keystore.tar.enc` herunterladen und an
   einem zweiten Ort ablegen (z. B. interne Dateiablage, siehe Traktandum 30, Details G). Passwort getrennt davon im Passwortmanager. Datum in Details G eintragen.
5. **Auf dem Tablet:** Die APK ist anders signiert als die Debug-Version. Einmal die alte App **deinstallieren** (vorher Konfiguration sichern, Traktandum 15), dann die APK aus dem Release installieren.
   Danach sind Updates mit späteren signierten Releases wieder direkt möglich.

## Offen / nicht getestet

- Ersten Lauf abwarten; Fehler im Workflow sind bis dahin nicht ausgeschlossen.
- `dev-build` bleibt mit dem Debug-Zertifikat signiert und lässt sich später nicht über ein signiertes Release installieren (und umgekehrt).
- Verkleinerung (R8) bleibt aus (Modelle, TensorFlow Lite); eine Prüfung wäre ein eigener Schritt.
