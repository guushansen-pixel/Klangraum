# Klangraum

Offline-Android-App mit live erzeugten Klanglandschaften (Web Audio, keine
Audiodateien). Reine Web-App in einer Datei, die per
[apk-builder](../apk-builder) zur APK wird. Ebenen, Prüfumfang, Grenzen und
Datenmodell stehen in [README.md](README.md), Versionen in
[CHANGELOG.md](CHANGELOG.md).

## Build & Test

Kein Bundler, kein Build-Step. Testserver `klangraum` aus der
Workspace-`.claude/launch.json` (Port 8180), dann
`http://localhost:8180/web/`. `?debug=1` führt den Selbsttest aus (Konsole
und Zeile auf der Startseite, auch per `await krTests()`; asynchron, weil er
Klang ohne Lautsprecher rendert). Er muss komplett `OK` zeigen.

Im Browser-Pane von Claude Code läuft auch der echte `AudioContext`
(`E.ac.state === 'running'` nach Klick auf Start). Hören kann Claude ihn
nicht: Klangqualität beurteilt nur Daniel am Gerät.

APK bauen, **immer über den eigenen Wrapper** (baut die Brücke `KrAndroid`
ein: `android-src/ScreenBridge.java`):

```powershell
cd "D:\claude code projects\klangraum"
.\build.ps1 -VersionName "1.1" -VersionCode 2 -Release   # signiert -> dist\klangraum-<v>.apk
```

Der Wrapper ruft `new-app.ps1` bewusst ohne `-KeepScreenOn` auf: Das Display
bleibt nur an, während Klang läuft (`setKeepScreenOn` über die Brücke).

### Gerätetest am Pixel (seit 2026-12-23)

Immer mit `..\apk-builder\tools\pixel.mjs`, keine eigenen adb- oder uiautomator-Skripte.

1. Logik am PC prüfen (Selbsttest, Browser).
2. Testversion bauen (`.\build.ps1` ohne `-Release`) und aus `..\apk-builder` testen:
   `node tools\pixel.mjs test out\Klangraum-debug-<Stempel>.apk ..\klangraum\tools\geraetetest.mjs --shots <Ordner>`.
   Nur prüfen, was der PC nicht kann. Sie liegt mit eigenen, leeren Daten neben der echten App und wird danach gelöscht.
3. Echte App: `node tools\pixel.mjs update <release.apk>` (Update, Start, Absturz-Log).

Auch Kurz- und Nachtests laufen so: neue Prüfpunkte als Schritte in `geraetetest.mjs`, nicht als einzelne
adb-Taps mit Screenshots. In der echten App nur prüfen, was deren Daten oder Signatur braucht. Wer einen
Test beauftragt (Koordinator), schreibt das in den Auftrag.

Fehlt `tools/geraetetest.mjs`, beim ersten Gerätetest anlegen (Muster: `..\zirkus\tools\geraetetest.mjs`)
und vorher mit `pixel.mjs pc` ohne Handy proben. Vor jedem Lauf Daniel fragen, App und Umfang nennen;
ein Ja gilt für genau diesen Lauf. Cloud-Sitzungen erreichen das Handy nicht: Ablauf schreiben, Lauf offen melden.
HealthLog-Übergabe, Sicherung und Datenumzug nur an der Release-App prüfen. Details: `..\apk-builder\CLAUDE.md`.

## Konventionen

- Alles in `web/index.html`, kein Framework, kein Netzwerk, keine
  Audiodateien, keine Pakete.
- Jede Ebene ist ein Eintrag in `LAYERS` mit `def` (Vorgaben) und
  `build(ac, out, p, ctx)` und muss auch auf einem `OfflineAudioContext`
  laufen. Zeitgesteuerte Ebenen (Regen, Glocken) planen ihre Ereignisse in
  `tick(now)` voraus.
- Neue Ebene oder neuer Regler: in `LAYERS`, `ORDER`, `layerControls` und
  ggf. `PRESETS` ergänzen. `normLayers` füllt gespeicherte Mischungen mit
  neuen Reglern auf, eine Migration ist dafür nicht nötig.
- Pegel nach dem Selbsttest abstimmen: Jede Mischung muss unter 0,99 Spitze
  bleiben, ohne dass die Begrenzung am Ausgang ständig arbeitet.
- Kein `confirm()`/`alert()`: eigene Dialoge über `openModal`.

## Aktueller Stand

v1.0 (code 1, 2026-11-15): sechs Ebenen, fünf Mischungen, eigene
Mischungen, Timer, Nachtbildschirm. Selbsttest 26/26; Start, Stopp,
Zuschalten einer Ebene und Timer im Browser geprüft. Signierte APK
`dist/klangraum-1.0.apk`.

Damals noch ungehört (seit v1.6 am Gerät abgenommen, siehe unten). Offen war:

1. Klingt es gut? Erwartbar sind Nachbesserungen an Pegeln und Klangfarben
   (Regen und Wellen sind die heikelsten).
2. Knackt oder stottert die Wiedergabe im WebView (Regen erzeugt viele
   kurze Klangquellen pro Sekunde)?
3. Läuft der Klang bei ausgeschaltetem Display oder im Hintergrund weiter?
   Wenn nicht und Daniel das braucht: Vordergrunddienst im Wrapper ergänzen.
4. Nachtbildschirm: Helligkeit und Display-an über die Brücke.

Geplante Aufbauten aus der Ideenliste: Flow-Timer (Fokus-Blöcke mit
Soundscape) und Herzschlag-Musik (Tempo aus der Puls-Kamera des
Körper-Labors).

v1.1 (code 2, 2026-11-15): Binaurale Beats auf Daniels Wunsch ausgebaut
(`beatAt`, Regler mit echtem Wertebereich über `slider(..., rng)`): freie
Schwebung 0,5–40 Hz, Grundton 100–400 Hz, Verlauf zu einem Zielwert in 10,
20 oder 30 Minuten; neue Mischung "Einschlafen". Selbsttest 30/30, im
Browser geprüft. Daniel hat Kopfhörer. Signierte APK
`dist/klangraum-1.1.apk`; am Gerät weiterhin nichts getestet und gehört.

v1.2 (code 3, 2026-11-16): Atem-Dirigent auf Daniels Wunsch (`breathTracker`,
`pacerRate`, `dirigentSummary`, Zustand `D`, Ansicht `atem`). Nutzt den
Bewegungssensor, der auf dem Pixel im WebView nachweislich läuft
(Körper-Labor). Im Browser mit `DeviceMotionEvent`s aus der Konsole testbar:
`S.dirigent.min` klein setzen und per Intervall eine Sinusbewegung auf x
einspeisen. Selbsttest 36/36. Am Körper noch nicht ausprobiert. APK
`dist/klangraum-1.2.apk`.

v1.3 (code 4, 2026-11-16): die drei Ausbaustufen Flow-Timer (`flowPlan`,
`flowAt`, `flowFade`, Zustand `F`), Herzschlag-Musik (`tapBpm`, `pulsTempo`,
`buildPuls`, Zustand `H`) und Klangmaler (`malerVoice`, `malerTouch`,
Zustand `M`); Beschreibung im README. In einer Cloud-Sitzung gebaut, deshalb
**noch keine APK**: am Laptop `.\build.ps1 -VersionName 1.3 -VersionCode 4
-Release`. Selbsttest 47/47 (auch Herzschlag und Klangmaler werden ohne
Lautsprecher gerendert); alle drei im Browser per Roboter durchgespielt,
der Flow-Timer mit geraffter Uhr über zwei Runden.

Neue Regeln dabei:
- Ein Modus holt sich Klang über `ensureAudio()`, meldet sich in `busy()`
  und `stopModes()` an und endet mit `idle()`. Nie selbst `E.ac.suspend()`
  rufen: `idle()` wartet einen ausklingenden Gong ab.
- Der Flow-Timer spielt über `E.over`/`E.fade` durch die normale
  Wiedergabe; `S.layers` fasst er nicht an.
- Der Klangmaler ist der einzige Modus, der neben einer laufenden Mischung
  bestehen darf (`play()` und `stop()` nehmen darauf Rücksicht).
- Zeitabläufe der Modi rechnen mit `Date.now()`, damit sie sich im Test
  raffen lassen und ein gedrosselter Timer nichts verschiebt.

Am Gerät offen für v1.3: wie Herzschlag und Klangmaler klingen, ob
Mehrfinger-Wischen im WebView flüssig ist, die Kipp-Richtungen, und ob der
Flow-Timer bei 25 Minuten Display-an sauber durchläuft.

v1.5 (code 6, 2026-12-07): Design 2026 (gemeinsame Grundlage aus Breathe Well 2.9, Akzent Lavendel #A98BFF): angehängter CSS-Block „Design 2026“, nur Tokens und Bausteine. Schalter, Start-Knopf und Klangmaler-Fläche im Lavendel; `#night` bleibt schwarz. Nur CSS plus Versionsanzeige; im Browser geprüft (Start, Klangmaler). (1.4, code 5, war der Neubau mit AppBackup.)

v1.6 (code 7, 2026-12-13): Hintergrundwiedergabe vorbereitet, in einer
Cloud-Sitzung gebaut, **noch keine APK und am Gerät ungeprüft**.
Vordergrunddienst `android-src/KlangService.java` (mediaPlayback), Brücke
`KrAndroid.setBackground` hängt am `onstatechange` des `AudioContext`;
`build.ps1` setzt die Manifest-Einträge und entschärft `webView.onPause()`/
`pauseTimers()` der MainActivity, falls das Template sie hat
(`-NoBackground` baut ohne Dienst). Java gegen Android-14-API kompiliert,
Patch-Logik mit pwsh gegen ein Attrappen-Template geprüft. Web: `aheadSec`
(Vorlauf 2,5 s im Hintergrund), Hintergrund-Prüfung `bgResult`/`BG`.
Selbsttest 48/48. Testcheckliste fürs Handy: Claude Doc „Klangraum
Gerätetest“.

v1.6 am Pixel abgenommen (2026-12-14): Klang und Timer laufen bei Display aus,
Daniel findet den Klang gut, nichts nachstimmen. APK am Laptop gebaut, nicht
im Repo.

v1.7 (code 8, 2026-12-22): Durchsicht mit Fehlerbehebungen, siehe CHANGELOG.
In einer Cloud-Sitzung gebaut, **noch keine APK und am Gerät ungeprüft**.
Selbsttest 52/52, alle Modi im Browser durchgespielt, Java kompiliert.
Neue Regeln: Gesamtpegel nur über `masterTo`/`masterFollow` setzen (nie direkt
an `E.master.gain`, sonst stimmt `E.goal` nicht); Kalendertage über
`localDay`; Texte im Takt über `setText`. Am Gerät zu hören: ob der Regen
(Tropfen aus dem Vorrat `dropBuffers`) klingt wie vorher.
