# VIENNA: BLACKOUT

**Autor:** Laurin Kranewitter

Semesterprojekt für Structured Programming im ersten Semester.

## Projektidee

VIENNA: BLACKOUT ist ein deutschsprachiges Survival-Spiel für die Konsole. Ein fiktiver Stromausfall legt Wien lahm. Der Spieler muss fünf Tage überleben, bis Hilfe eintrifft. Dafür verwaltet er Gesundheit, Energie, Hunger und Durst sowie begrenzte Vorräte an Nahrung, Wasser und Medizin.

Die Stimmung verbindet Überlebensentscheidungen mit Wiener Humor und absurden Situationen. Zufällige Ereignisse bieten teilweise mehrere Antworten: Manche helfen, manche haben einen Haken, und manche sind einfach eine ziemlich schlechte Idee.

## Spielumfang

- Fünf Spieltage mit einem klaren Sieg nach der Rettung und einer Niederlage bei null Gesundheit.
- Sieben Orte: Wohnung als Unterschlupf, Prater, Supermarkt, Apotheke, FH Technikum Wien, Donauinsel und Westbahnhof.
- Vorräte suchen, reisen, essen, trinken, Medizin verwenden, rasten und Inventar ansehen.
- Aktionen verbrauchen Zeit; Reisen und Suchen kosten zusätzlich Energie. Hunger und Durst nehmen mit der Zeit zu.
- Ein überschaubarer Vorrat an Zufallsereignissen mit humorvollen Entscheidungen und Fallen. Folgen bleiben verständlich, damit Entscheidungen mehr als bloßes Raten sind.
- Übersichtliche Konsolenmenüs mit ASCII-Rahmen und Statusbalken.

Es sind kein komplexes Kampfsystem, keine echte Kartensimulation und keine Speicherfunktion vorgesehen.

## Technik

Das bestehende IntelliJ-Projekt ist für Java 8 eingerichtet. Die Umsetzung erfolgt ausschließlich mit der Java-Standardbibliothek, Variablen, einfachen Klassen, Arrays, Methoden, Schleifen und Verzweigungen. Es werden keine Collections, Vererbung, abstrakten Klassen, Streams, Lambdas, eigenen generischen Strukturen, GUI-Frameworks oder externen Abhängigkeiten verwendet. Records sind unter Java 8 nicht verfügbar.

## Aktueller Stand und Ausführung

Alle 16 Funktionen aus `features.md` sind implementiert. Öffne das Projekt in IntelliJ mit einem JDK 8 und starte die `main`-Methode in `src/Main.java`. Es werden keine zusätzlichen Abhängigkeiten benötigt.

Der Code ist in sechs einfache Klassen aufgeteilt:

| Datei | Aufgabe |
| --- | --- |
| `src/Main.java` | Spieleinstieg, Hauptschleife und Auswahl der Aktionen |
| `src/ConsoleUi.java` | Konsoleneingabe, Menüs, Regeln und Statusanzeige |
| `src/GameActions.java` | Suchen, Reisen, Versorgung, Rasten und Zeitberechnung |
| `src/GameEvents.java` | Allgemeine Ereignisse, Ortsereignisse und Quiz |
| `src/GameData.java` | Alle Regelwerte als Konstanten, Ortsdaten und Fundverteilungen |
| `src/GameState.java` | Aktuelle Statuswerte, Vorräte, Ort, Stunden und Statistikzähler |

Die Abläufe verwenden statische Methoden und den einfachen Datensatz `GameState`.

Alternativ im Projektordner mit einem JDK 8:

```text
mkdir out\check
javac -encoding UTF-8 -d out\check src\*.java
java -cp out\check Main
```

## Bedienung und Regeln

Gib die angezeigte Menüziffer ein und bestätige mit Enter. Im Hauptmenü: 1 suchen, 2 reisen, 3 essen, 4 trinken, 5 Medizin, 6 rasten, 7 Inventar, 8 Regeln, 0 beenden. Im Reisemenü führt 0 zurück. Geschlossene Eingabe beendet das Spiel ebenfalls sauber.

- Start in der Wohnung an Tag 1 um 00:00 Uhr mit 100 Gesundheit, 80 Energie, 15 Hunger, 15 Durst sowie 4 Nahrung, 5 Wasser und 2 Medizin.
- Nach 120 Stunden erfolgt die Rettung. Bei 0 Gesundheit endet das Spiel sofort; eine tödliche letzte Stunde zählt als Niederlage.
- Statuswerte bleiben zwischen 0 und 100, Vorräte zwischen 0 und 10 je Art. Überschüssige Funde bleiben liegen.
- Pro Stunde steigen Hunger um 3 und Durst um 4. Ab 80 Hunger entstehen stündlich 2 Gesundheitsschaden, ab 80 Durst zusätzlich 3. Die Prüfung erfolgt nach dem stündlichen Anstieg.
- Suchen kostet 2 Stunden und 12 Energie. Mit 70 Prozent Wahrscheinlichkeit gibt es einen Fund: 1–3 Nahrung/Wasser oder 1 Medizin. Die Verteilung hängt vom Ort ab und wird angezeigt.
- Reisen zu einem beliebigen anderen Ort kostet 1 Stunde und 8 Energie. Bei fehlender Energie, Abbruch oder Wahl des aktuellen Ortes entstehen keine Kosten.
- Essen senkt Hunger um bis zu 35, Trinken senkt Durst um bis zu 45, Medizin heilt bis zu 30 Gesundheit. Zuerst wirkt der Vorrat, dann vergeht 1 Stunde. Dabei steigen Hunger und Durst wieder. Leere Vorräte oder ein bereits optimaler Zielwert kosten weder Vorräte noch Zeit.
- Rasten kostet bis zu 4 Stunden und gibt bis zu 50 Energie in der Wohnung, sonst 35. Hunger und Durst steigen weiter; Rasten kann bei schlechter Versorgung tödlich sein.
- Nach Suchen, Reisen und Rasten tritt mit 25 Prozent Wahrscheinlichkeit ein Ereignis ein. Je zur Hälfte ist es ein Ortsereignis des aktuellen Ortes oder eines von acht allgemeinen Ereignissen: Wasserhilfe, Stolperunfall, Vorratstausch, riskantes Donauwasser, Überraschungssackerl, Straßenmusik, Würstelstand oder diebische Taube. Ereignisse kosten keine zusätzliche Stunde. Risiken und mögliche Gewinne stehen vor der Entscheidung im Menü.
- Ortsereignisse: Gulasch der Nachbarin (Wohnung), Losbude (Prater), Streit um Waffeln (Supermarkt), Wundertropfen (Apotheke), Java-Quiz eines Tutors (FH Technikum Wien), Tausch mit einem Kajakfahrer (Donauinsel) und ein herrenloser Koffer (Westbahnhof).
- Ab 65 Hunger oder Durst zeigt der Status eine Warnung, ab 80 einen kritischen Hinweis.
- Am Spielende folgt eine Statistik: erhaltene und verbrauchte Vorräte, Suchen, Ereignisse und besuchte Orte. Punkte: 1 je überlebter Stunde, 10 je besuchtem Ort und bei Rettung zusätzlich die verbleibende Gesundheit. Daraus ergibt sich ein Rang von „Hat's probiert“ bis „Blackout-Legende“.
- Inventar und Regeln kosten keine Zeit. Zufallsereignisse finden nach Spielende nicht mehr statt.

Tipp: Trinke und iss vor der kritischen Grenze. Suche im Supermarkt eher Nahrung, an der Donauinsel eher Wasser und in der Apotheke eher Medizin. Eine Rettung ist möglich, aber Zufall und Entscheidungen beeinflussen die Erfolgschancen.

## Prüfung

Es gibt einen einfachen Prüflauf ohne Testframework und ohne zusätzliche Bibliotheken:

```text
javac -encoding UTF-8 -d out\check src\*.java tests\GameChecks.java
java -cp out\check GameChecks
```

Er prüft Verbrauch, leere Vorräte, Grenzen, Energiekosten, alle Reiseziele, Tageswechsel, Tod und Rettungsgrenze, alle allgemeinen und Ortsereignisse, das Quiz, die Statistik sowie ungültige Eingaben. Der optionale zusätzliche Konsolentest `python tests/playthrough.py` benötigt Python 3 und steuert das echte Spiel bis zu Sieg beziehungsweise Niederlage; er prüft auch Abbruch und Eingabeende. Das Spiel selbst benötigt nur Java.

Geprüft mit JDK 8: Kompilierung mit `-Xlint:all` ohne Meldungen, 352 bestandene Regelprüfungen sowie zehn vollständige Konsolendurchläufe mit Rettung und ein Durchlauf mit Niederlage durch fehlende Versorgung. Die zehn Siege verwenden feste Zufallsstartwerte und eine einfache Versorgungsstrategie; sie garantieren keinen Sieg für jede Spielweise.

## Abgabe

Die Abgabe erfolgt entweder als ZIP-Datei des Projekts oder als Textdatei mit dem Link zum Git-Repository, beispielsweise `kranewitter_git_project.txt`. Das Projekt muss `readme.md`, `features.md` und `agents.md` enthalten. Ein fertiges Abgabearchiv oder eine Repository-Linkdatei wird erst erstellt, wenn das Projekt fertig und das Abgabeformat festgelegt ist.
