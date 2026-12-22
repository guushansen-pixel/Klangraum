# Changelog

## 1.7 (code 8) – 2026-12-22

- Klangmaler: Lief beim Malen der Einschlaf-Timer ab, blieb der Klangmaler
  stumm. Jetzt kommt der Pegel zurück.
- Nachtbildschirm: Am Ende des Timers bleibt er schwarz, statt die helle
  Startseite im dunklen Zimmer zu zeigen.
- Flow-Timer und Atem-Dirigent speichern den Tag in Ortszeit; bisher zählte
  die erste Stunde nach Mitternacht (im Sommer zwei) zum Vortag.
- Herzschlag-Musik plant im Hintergrund weiter voraus, wie Regen und Glocken.
- Atem-Dirigent: Kommt 25 s lang kein Atemzug, gilt das alte Tempo nicht mehr.
- Sparsamer: Regentropfen kommen aus einem Vorrat (rund ein Fünftel der
  Rechenzeit bei starkem Regen im Hintergrund), der Takt läuft fünf- statt
  zehnmal pro Sekunde mit mehr Vorlauf, und der Gesamtpegel wird nur noch bei
  einer Änderung gesetzt.
- Eigene Mischungen löschen braucht einen zweiten Tipp; Regler und Schalter
  haben Namen für Screenreader.
- Vordergrunddienst: Ein Stopp unmittelbar nach dem Start kann die App nicht
  mehr abstürzen lassen.
- Am Gerät noch ungeprüft.

## 1.6 (code 7) – 2026-12-13

- Klang im Hintergrund: Ein Android-Vordergrunddienst mit ruhiger
  Benachrichtigung hält die App am Leben, solange Klang läuft, damit er bei
  ausgeschaltetem Display und in anderen Apps weiterspielt. Hält das
  Template den WebView beim Verlassen an, tut es das jetzt nur noch ohne
  laufenden Klang. Notausgang: `build.ps1 -NoBackground`.
- Regen und Glocken planen im Hintergrund weiter voraus, damit gedrosselte
  Takte keine Lücken reißen.
- Hintergrund-Prüfung: Kommt man zurück und der Klang lief in der
  Zwischenzeit nicht durch, sagt die App es; das letzte Ergebnis steht unter
  Info.
- Am Gerät noch ungeprüft.

## 1.5 (code 6) – 2026-12-07

- Design 2026 (gemeinsame Grundlage aus Breathe Well 2.9): Schalter,
  Start-Knopf und Klangmaler-Fläche im Akzent Lavendel; der
  Nachtbildschirm bleibt schwarz. Nur Aussehen, keine Funktionsänderung.

## 1.4 (code 5) – 2026-12-03

- Neu gebaut mit dem apk-builder-Template vom 2026-12-03: **gemeinsame Sicherung über HealthLog** (ab HealthLog 1.5). Die App schickt einmal am Tag beim Öffnen still ihren Datenstand an HealthLog und kann von dort wiederhergestellt werden (`AppBackup.java`). Am App-Code nichts geändert.

## 1.3 (code 4) – 2026-11-16

- Flow-Timer: Fokus-Blöcke (15 bis 90 min) mit einer Mischung nach Wahl,
  Pausen in Stille oder mit anderem Klang, bis zu vier Runden, Gong an
  jedem Wechsel, Fokus-Minuten pro Tag.
- Herzschlag-Musik: Puls mittippen oder einstellen; ein weicher Herzschlag
  mit Melodie in diesem Tempo, auf Wunsch gleitend hinunter zu einem Ziel.
- Klangmaler: Fläche zum Wischen (Tonhöhe in der Tonart, hell–dunkel), bis
  zu vier Finger, Kippen für Stereo und Echo; malt auch über eine laufende
  Mischung.
- Behoben: Wer bei laufender Mischung den Atem-Dirigenten startete, hörte
  die Mischung darunter weiter.
- Zurück schließt jetzt auch einen offenen Dialog.

## 1.2 (code 3) – 2026-11-16

- Atem-Dirigent: Handy auf dem Bauch, der Atem steuert die Brandung; ein
  Leitton atmet etwas langsamer und führt zu einem Ziel (6, 5 oder 4,5 pro
  Minute). Auswertung Anfang gegen Ende, Verlauf der letzten Sitzungen.

## 1.1 (code 2) – 2026-11-15

- Binaurale Beats ausgebaut: Schwebung frei von 0,5 bis 40 Hz (dazu Gamma
  40 Hz als Schnellwahl), Grundton 100 bis 400 Hz, Verlauf (die Schwebung
  gleitet in 10, 20 oder 30 Minuten zu einem Zielwert).
- Neue Mischung "Einschlafen": braunes Rauschen, Schwebung von 10 auf 2 Hz
  in 20 Minuten.

## 1.0 (code 1) – 2026-11-15

Erste Version.

- Sechs Ebenen: Rauschen (weiß, rosa, braun), Regen, Wellen, Klangteppich,
  Glocken, binaurale Beats.
- Fünf fertige Mischungen, eigene Mischungen speichern und löschen.
- Einschlaf-Timer mit Ausblenden, Nachtbildschirm.
- Begrenzung am Ausgang gegen Übersteuern.
- Android-Brücke `KrAndroid`: Display an während der Wiedergabe,
  Helligkeit für den Nachtbildschirm.
