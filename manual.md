# VIENNA: BLACKOUT – Spielanleitung

**Autor:** Laurin Kranewitter

## Starten

1. ZIP-Datei gegebenenfalls entpacken und den Projektordner in IntelliJ IDEA öffnen.
2. Als Projekt-SDK ein JDK 8 einstellen.
3. `src/Main.java` öffnen und die `main`-Methode über das grüne Startsymbol ausführen.
4. In die Konsole klicken, `1` eingeben und mit Enter bestätigen.

Es sind keine zusätzlichen Bibliotheken erforderlich.

## Ziel und Status

Überlebe den Stromausfall in Wien für fünf Tage (120 Spielstunden), bis die Rettung eintrifft. Bei **0 Gesundheit** verlierst du.

- **Gesundheit und Energie:** Höhere Werte sind besser.
- **Hunger und Durst:** Niedrigere Werte sind besser.
- Alle vier Werte liegen zwischen 0 und 100. Du kannst je höchstens 10 Nahrung, Wasser und Medizin tragen.

Zeit vergeht nur durch Spielaktionen, nicht während du eine Entscheidung überlegst. Pro Spielstunde steigen Hunger um 3 und Durst um 4. Ab 80 Hunger verlierst du stündlich 2 Gesundheit; ab 80 Durst zusätzlich 3.

## Bedienung

Gib die angezeigte Menüziffer ein und drücke Enter. Ungültige Eingaben werden erneut abgefragt.

| Taste | Aktion | Kosten und Wirkung |
| --- | --- | --- |
| `1` | Vorräte suchen | 2 Stunden, 12 Energie; 70 % Fundchance |
| `2` | Reisen | Ziel von `1` bis `7` wählen; 1 Stunde, 8 Energie |
| `3` | Essen | 1 Stunde, 1 Nahrung; Hunger sinkt um bis zu 35 |
| `4` | Trinken | 1 Stunde, 1 Wasser; Durst sinkt um bis zu 45 |
| `5` | Medizin nehmen | 1 Stunde, 1 Medizin; Gesundheit steigt um bis zu 30 |
| `6` | Rasten | 4 Stunden; bis zu 50 Energie in der Wohnung, sonst 35 |
| `7` | Inventar ansehen | Keine Kosten |
| `8` | Regeln anzeigen | Keine Kosten |
| `0` | Spiel beenden | Kein Spielstand wird gespeichert |

Im Reisemenü bedeutet `0` **zurück**. Abbruch, die Wahl des aktuellen Ortes und Aktionen ohne ausreichende Energie oder Vorräte kosten keine Zeit. Essen, Trinken und Medizin werden bei bereits optimalem Zielwert ebenfalls nicht verbraucht.

Versorgung wirkt zuerst; anschließend vergeht eine Stunde und Hunger sowie Durst steigen wieder. Auch beim Rasten steigen beide Werte weiter. Erreicht die Gesundheit 0 oder die Uhr 120 Stunden, endet die laufende Aktion sofort. Eine tödliche letzte Stunde zählt als Niederlage.

## Orte und Ereignisse

Du startest in der **Wohnung**. Weitere Orte sind Prater, Supermarkt, Apotheke, FH Technikum Wien, Donauinsel und Westbahnhof. Ihre Fundverteilungen werden angezeigt. Im Supermarkt findest du eher Nahrung, in der Apotheke Medizin und auf der Donauinsel Wasser. Eine Suche kann auch erfolglos bleiben.

Im Reisemenü sind noch nicht besuchte Orte mit „(neu)“ markiert.

Nach Suchen, Reisen und Rasten besteht eine Ereignischance von 25 %. Das Ereignis ist entweder ein allgemeines Ereignis oder das eigene Ereignis des aktuellen Ortes; an der FH Technikum Wien wartet zum Beispiel ein Java-Quiz. Manche Ereignisse wirken sofort, andere bieten nummerierte Entscheidungen. Lies die kurzen Angaben zu Kosten, Risiken und Gewinnen und bestätige deine Wahl mit Enter. Ereignisse kosten keine zusätzliche Stunde.

## Warnungen und Spielende

Ab 65 Hunger oder Durst erscheint unter dem Status eine Warnung, ab 80 ein kritischer Hinweis: Dann kostet jede Stunde Gesundheit.

Am Spielende siehst du eine Statistik mit erhaltenen und verbrauchten Vorräten, Suchen, Ereignissen und besuchten Orten. Du bekommst 1 Punkt je überlebter Stunde, 10 Punkte je besuchtem Ort und bei Rettung zusätzlich deine restliche Gesundheit. Daraus ergibt sich ein Rang von „Hat's probiert“ bis „Blackout-Legende“.

**Tipp:** Iss und trinke vor der kritischen Grenze von 80. Suche rechtzeitig Nachschub und raste, bevor dir die Energie ausgeht.
