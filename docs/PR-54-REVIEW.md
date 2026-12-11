# Review findings for PR #54

**Review contributor — OpenAI Codex**

These four findings come from static review of commit `22bd8c8`. The APK build passed. I did not verify the findings on a tablet or printer.

- **[P1] A second request can overwrite the first while the printer is paused.** A guest can request one copy and then another from the same result screen. Both requests write to the same photo history record, so resuming sends only the last request. Accumulate pending copies atomically or store each print request separately. [MainViewModel.kt, line 574](https://github.com/everyday5631/FotoboxSH/blob/22bd8c8c1119713b2aafae0961127e363c87e31c/app/src/main/java/ch/sonnhalde/fotobox/MainViewModel.kt#L574)
- **[P1] An ambiguous HTTP failure can lead to duplicate prints.** A gateway can return HTTP 504 after the printer accepts the job. Treating that response as a definite rejection allows the app to resubmit the print. Treat ambiguous HTTP responses as uncertain and retry only when the failure establishes that the printer did not accept the job. [IppPrinter.kt, line 222](https://github.com/everyday5631/FotoboxSH/blob/22bd8c8c1119713b2aafae0961127e363c87e31c/app/src/main/java/ch/sonnhalde/fotobox/print/IppPrinter.kt#L222)
- **[P2] A request can get stranded during resume.** Resume reads the pending jobs before clearing the pause flag. A job saved and deferred between those steps can remain pending with the printer active. Coordinate queue insertion and resume under the same lock so every job is either drained or dispatched normally. [MainViewModel.kt, line 648](https://github.com/everyday5631/FotoboxSH/blob/22bd8c8c1119713b2aafae0961127e363c87e31c/app/src/main/java/ch/sonnhalde/fotobox/MainViewModel.kt#L648)
- **[P2] The cached queue can override a paper-format change.** In printer Wi-Fi mode, a responding cached queue becomes the only candidate. After a format change on the same printer, the next job can still go to the old queue. Invalidate the cached queue when the configured queue changes. [IppPrinter.kt, line 73](https://github.com/everyday5631/FotoboxSH/blob/22bd8c8c1119713b2aafae0961127e363c87e31c/app/src/main/java/ch/sonnhalde/fotobox/print/IppPrinter.kt#L73)

## Stand der Behebung (11.12.2026, Commit `a400b94`, Build grün, auf dem Tablet ungetestet)

Alle vier Punkte waren schon vor dieser Datei bearbeitet (Review lief gegen `22bd8c8`, die Korrektur ist `a400b94`). Details: `docs/TRAKTANDEN.md`, «Details X».

- P1 zweiter Wunsch überschreibt den ersten: behoben, Wünsche für dasselbe Foto werden bei Pause addiert (höchstens 3 Abzüge).
- P1 HTTP-Fehler: behoben, nur 4xx gilt als sicher abgelehnt, 5xx als ungewiss.
- P2 Freigeben: behoben, Freigeben und Liste der wartenden Aufträge laufen unter derselben Sperre wie die Pausen-Prüfung, laufende Aufträge (`inFlight`) werden nicht doppelt gesendet.
- P2 gemerkte Warteschlange: behoben, sie gilt nur bei unverändert eingestelltem Druckformat.
