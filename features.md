# Funktionen von VIENNA: BLACKOUT

**Status:** Alle 16 folgenden Funktionen sind implementiert (✅). Das Spiel ist als Java-8-Konsolenspiel spielbar. Die konkreten Regeln und Prüfkommandos stehen in `readme.md`.

Der Code ist in sechs einfache Klassen nach Aufgaben gegliedert. Alle Regelwerte stehen als benannte Konstanten in `GameData.java`. Die Klassenübersicht steht in `readme.md`.

1. ✅ **Deutscher Spieleinstieg:** Startbildschirm, kurze Erklärung des Blackouts und verständliche Spielregeln.
2. ✅ **Spielerstatus:** Gesundheit, Energie, Hunger und Durst mit Zahlen und einfachen Statusbalken. Höhere Gesundheit und Energie sind gut; höherer Hunger und Durst sind schlecht.
3. ✅ **Vorräte und Inventar:** Nahrung, Wasser und Medizin als einfache Mengenangaben verwalten und anzeigen.
4. ✅ **Wiener Schauplätze:** Wohnung, Prater, Supermarkt, Apotheke, FH Technikum Wien, Donauinsel und Westbahnhof mit kurzen Beschreibungen und unterschiedlichen Fundmöglichkeiten.
5. ✅ **Vorräte suchen:** Zeit und Energie einsetzen, um ortsabhängig Vorräte zu finden; Suchergebnisse können auch erfolglos sein.
6. ✅ **Reisen:** Über ein Menü den Ort wechseln; Reisen kostet Zeit und Energie. Noch nicht besuchte Orte sind mit „(neu)“ markiert.
7. ✅ **Versorgung:** Essen senkt Hunger, Trinken senkt Durst und Medizin verbessert die Gesundheit. Die jeweiligen Vorräte werden verbraucht.
8. ✅ **Rasten:** Energie zurückgewinnen, während Zeit vergeht und Hunger sowie Durst weiter steigen.
9. ✅ **Zeit und Tageswechsel:** Aktionen treiben die Uhr voran. Der Spieler muss fünf Tage überstehen.
10. ✅ **Zufällige Ereignisse:** Acht allgemeine Ereignisse mit direkten Folgen oder Entscheidungen, Wiener Humor, verlockenden Fallen und nachvollziehbaren Folgen.
11. ✅ **Sieg und Niederlage:** Rettung nach fünf überstandenen Tagen; Spielende bei null Gesundheit, jeweils mit eigenem Abschlussbildschirm.
12. ✅ **Konsolendarstellung:** ASCII-Rahmen, getrennte Orts- und Ereignisansichten sowie übersichtliche Menüs ohne grafische Oberfläche oder Farbcodes.
13. ✅ **Robuste Eingabe:** Ungültige Menüeingaben werden erklärt und erneut abgefragt, ohne das Spiel zum Absturz zu bringen.
14. ✅ **Ortsereignisse:** Jeder der sieben Orte hat ein eigenes Ereignis, zum Beispiel eine Losbude im Prater, Wundertropfen vor der Apotheke oder ein Java-Quiz an der FH Technikum Wien.
15. ✅ **Warnhinweise:** Ab 65 Hunger oder Durst erscheint eine Warnung, ab 80 ein kritischer Hinweis, weil dann jede Stunde Gesundheit verloren geht.
16. ✅ **Abschlussstatistik:** Am Spielende eine Tabelle mit erhaltenen und verbrauchten Vorräten, Suchen, Ereignissen, besuchten Orten sowie Punkten und Rang.
