# Funktionen von VIENNA: BLACKOUT

**Status:** Abgehakt `[x]` = implementiert und geprüft, offen `[ ]` = geplant. Aktuell sind alle 20 Funktionen abgehakt. Das Spiel ist als Java-8-Konsolenspiel spielbar. Die konkreten Regeln und Prüfkommandos stehen in `readme.md`.

Der Code ist in sechs einfache Klassen nach Aufgaben gegliedert. Alle Regelwerte stehen als benannte Konstanten in `GameData.java`. Die Klassenübersicht steht in `readme.md`.

1. [x] **Deutscher Spieleinstieg:** Startbildschirm, kurze Erklärung des Blackouts und verständliche Spielregeln.
2. [x] **Spielerstatus:** Gesundheit, Energie, Hunger und Durst mit Zahlen und einfachen Statusbalken. Höhere Gesundheit und Energie sind gut; höherer Hunger und Durst sind schlecht.
3. [x] **Vorräte und Inventar:** Nahrung, Wasser und Medizin als einfache Mengenangaben verwalten und anzeigen.
4. [x] **Wiener Schauplätze:** Wohnung, Prater, Supermarkt, Apotheke, FH Technikum Wien, Donauinsel und Westbahnhof mit kurzen Beschreibungen und unterschiedlichen Fundmöglichkeiten.
5. [x] **Vorräte suchen:** Zeit und Energie einsetzen, um ortsabhängig Vorräte zu finden; Suchergebnisse können auch erfolglos sein.
6. [x] **Reisen:** Über ein Menü den Ort wechseln; Reisen kostet Zeit und Energie. Noch nicht besuchte Orte sind mit „(neu)“ markiert.
7. [x] **Versorgung:** Essen senkt Hunger, Trinken senkt Durst und Medizin verbessert die Gesundheit. Die jeweiligen Vorräte werden verbraucht.
8. [x] **Rasten:** Energie zurückgewinnen, während Zeit vergeht und Hunger sowie Durst weiter steigen.
9. [x] **Zeit und Tageswechsel:** Aktionen treiben die Uhr voran. Der Spieler muss fünf Tage überstehen.
10. [x] **Zufällige Ereignisse:** 15 allgemeine Ereignisse mit direkten Folgen oder Entscheidungen, Wiener Humor, verlockenden Fallen und nachvollziehbaren Folgen.
11. [x] **Sieg und Niederlage:** Rettung nach fünf überstandenen Tagen (per Zug oder knapp per Ersatzbus); Spielende bei null Gesundheit, jeweils mit eigenem Abschlussbildschirm.
12. [x] **Konsolendarstellung:** ASCII-Rahmen, getrennte Orts- und Ereignisansichten sowie übersichtliche Menüs ohne grafische Oberfläche oder Farbcodes.
13. [x] **Robuste Eingabe:** Ungültige Menüeingaben werden erklärt und erneut abgefragt, ohne das Spiel zum Absturz zu bringen.
14. [x] **Ortsereignisse:** Jeder der sieben Orte hat ein eigenes Ereignis, zum Beispiel eine Losbude im Prater, Wundertropfen vor der Apotheke oder ein Java-Quiz an der FH Technikum Wien.
15. [x] **Warnhinweise:** Ab 65 Hunger oder Durst erscheint eine Warnung, ab 80 ein kritischer Hinweis, weil dann jede Stunde Gesundheit verloren geht.
16. [x] **Abschlussstatistik:** Am Spielende eine Tabelle mit erhaltenen und verbrauchten Vorräten, Suchen, Ereignissen, Aufträgen, besuchten Orten sowie Punkten und Rang.
17. [x] **Geplünderte Orte:** Jeder Ort hat höchstens 2 Funde. Jeder Fund leert ihn, über Nacht kommt 1 Fund nach; das Reisemenü zeigt die restlichen Funde.
18. [x] **Gefährliche Ereignisse:** Dilemmas, bei denen jede Antwort etwas kostet (Hausmeisterin, Wasserrohrbruch), und Chaos-Ereignisse mit sofortigem Schaden (Notstromaggregat, Uni-Vorlesung im Freien).
19. [x] **Verletzungen:** Manche Ereignisse verletzen dauerhaft und kosten 1 Gesundheit pro Stunde, bis Medizin genommen wird.
20. [x] **Tagesaufträge und Finale:** Jeden Tag ein Auftrag bis 18:00 mit Belohnung oder Strafe; an Tag 5 fährt um 24:00 der Evakuierungszug am Westbahnhof, sonst folgen 12 Stunden Wartezeit ohne Versorgung.
