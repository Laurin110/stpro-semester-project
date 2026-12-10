import java.io.ByteArrayInputStream;

public class GameChecks {
    static int checks = 0;

    public static void main(String[] args) throws Exception {
        if (args.length == 1) {
            Main.random.setSeed(Long.parseLong(args[0]));
            Main.main(new String[0]);
            return;
        }
        // Eingaben fuer die nachfolgenden Menue- und Ereignispruefungen, in Aufrufreihenfolge.
        String answers = "abc\n\n-1\n1.5\n99999999999999999999999\n9\n 2 \n"
                + "0\n1\n2\n3\n4\n5\n6\n7\n1\n2\n"
                + "1\n1\n2\n1\n2\n1\n1\n1\n2\n"
                + "1\n1\n2\n1\n1\n1\n1\n1\n1\n1\n2\n1\n"
                + "1\n2\n2\n3\n1\n2\n";
        System.setIn(new ByteArrayInputStream(answers.getBytes("UTF-8")));
        check(ConsoleUi.readChoice(0, 8) == 2, "Ungueltige Eingaben werden wiederholt");
        checkConsumption();
        checkTravel();
        checkTime();
        checkSearch();
        checkEvents();
        checkNewEvents();
        checkHarshEvents();
        checkStatistics();
        checkTasksAndRescue();
        check(ConsoleUi.readChoice(0, 8) == -1 && ConsoleUi.inputClosed, "Eingabeende beendet Abfrage");
        System.out.println("PRUEFUNGEN BESTANDEN: " + checks);
    }

    // Zustand mit festen Vorraeten, damit die Pruefungen nicht von den Startwerten abhaengen.
    static GameState stateWith(int food, int water, int medicine) {
        GameState state = new GameState();
        state.supplies[GameData.FOOD] = food;
        state.supplies[GameData.WATER] = water;
        state.supplies[GameData.MEDICINE] = medicine;
        return state;
    }

    static void checkConsumption() {
        GameState state = stateWith(4, 5, 2);
        state.hunger = 50;
        GameActions.consume(state, 0);
        check(state.hunger == 50 - GameData.FOOD_EFFECT + GameData.HUNGER_PER_HOUR
                && state.supplies[0] == 3 && state.elapsedHours == 1,
                "Essen wirkt und kostet einen Vorrat plus eine Stunde");
        state.thirst = 60;
        GameActions.consume(state, 1);
        check(state.thirst == 60 - GameData.WATER_EFFECT + GameData.THIRST_PER_HOUR
                && state.supplies[1] == 4 && state.elapsedHours == 2,
                "Trinken wirkt und kostet einen Vorrat plus eine Stunde");
        state.health = 90;
        GameActions.consume(state, 2);
        check(state.health == 100 && state.supplies[2] == 1, "Medizin heilt bis maximal 100");
        int time = state.elapsedHours;
        GameActions.consume(state, 2);
        check(state.supplies[2] == 1 && state.elapsedHours == time, "Unnoetige Medizin bleibt erhalten");
        state.supplies[0] = 0;
        GameActions.consume(state, 0);
        check(state.supplies[0] == 0 && state.elapsedHours == time, "Leere Nahrung ohne Kosten");
        state.hunger = 1;
        state.supplies[0] = 1;
        GameActions.consume(state, 0);
        check(state.hunger == GameData.HUNGER_PER_HOUR, "Hunger faellt nicht unter null, danach verstreicht eine Stunde");
        state.supplies[1] = 9;
        GameActions.addSupplies(state, 1, 3);
        check(state.supplies[1] == 10, "Ueberzaehlige Funde passen nicht ins Inventar");
        GameActions.addSupplies(state, 1, 2);
        check(state.supplies[1] == 10, "Volles Inventar bleibt bei zehn");
    }

    static void checkTravel() {
        GameState state = new GameState();
        check(!GameActions.travel(state) && state.elapsedHours == 0 && state.energy == 80, "Reiseabbruch kostenlos");
        check(!GameActions.travel(state) && state.elapsedHours == 0, "Aktueller Ort kostenlos");
        for (int destination = 1; destination < 7; destination++) {
            check(GameActions.travel(state) && state.location == destination
                    && state.elapsedHours == destination && state.energy == 80 - 8 * destination,
                    "Reiseziel " + destination + " erreichbar mit korrekten Kosten");
        }
        check(GameActions.travel(state) && state.location == 0, "Rueckkehr zur Wohnung");
        check(ConsoleUi.countVisited(state.visited) == 7, "Alle Orte als besucht markiert");
        state.energy = 7;
        int time = state.elapsedHours;
        check(!GameActions.travel(state) && state.location == 0 && state.elapsedHours == time && state.energy == 7,
                "Reisen ohne Energie verhindert");
        check(!GameActions.search(state, Main.random) && state.elapsedHours == time && state.energy == 7,
                "Suchen ohne Energie verhindert");
    }

    static void checkTime() {
        GameState state = new GameState();
        state.elapsedHours = 23;
        GameActions.advanceTime(state, 2);
        check(state.elapsedHours == 25 && state.hunger == 15 + 2 * GameData.HUNGER_PER_HOUR
                && state.thirst == 15 + 2 * GameData.THIRST_PER_HOUR,
                "Tageswechsel erhaelt Status und zaehlt Stunden korrekt");
        state.hunger = 76;
        state.thirst = 75;
        GameActions.advanceTime(state, 2);
        // Durst 80 und 85 kosten je 3, Hunger erst bei 82 einmal 2.
        check(state.health == 92, "Kritische Grenzen werden pro Stunde ausgewertet");
        state.energy = 80;
        GameActions.rest(state);
        check(state.energy == 100, "Rasten begrenzt Energie auf 100");
        state = new GameState();
        state.location = 1;
        state.energy = 0;
        GameActions.rest(state);
        check(state.energy == 35 && state.elapsedHours == 4 && state.hunger == 15 + 4 * GameData.HUNGER_PER_HOUR
                && state.thirst == 15 + 4 * GameData.THIRST_PER_HOUR,
                "Rasten ausserhalb kostet vier Stunden und steigert Bedarf");
        state = new GameState();
        state.energy = 0;
        GameActions.rest(state);
        check(state.energy == 50, "Wohnung gibt mehr Erholung");
        state = new GameState();
        state.hunger = 100;
        state.thirst = 100;
        state.health = 4;
        GameActions.advanceTime(state, 4);
        check(state.health == 0 && state.elapsedHours == 1 && state.hunger == 100 && state.thirst == 100,
                "Tod stoppt auch mehrstuendige Aktionen sofort");
        ConsoleUi.showEnding(state);
        state = new GameState();
        state.elapsedHours = 119;
        GameActions.advanceTime(state, 4);
        check(state.elapsedHours == 120 && state.health == 100, "Spielzeit endet nach genau 120 Stunden");
        state = new GameState();
        state.elapsedHours = 119;
        state.health = 1;
        state.thirst = 100;
        GameActions.advanceTime(state, 1);
        check(state.health == 0 && state.elapsedHours == 120, "Toedliche letzte Stunde bleibt Niederlage");
        ConsoleUi.showEnding(state);
    }

    static void checkSearch() {
        Main.random.setSeed(42);
        boolean success = false;
        boolean empty = false;
        for (int location = 0; location < 7; location++) {
            for (int attempt = 0; attempt < 20; attempt++) {
                GameState state = stateWith(0, 0, 0);
                state.location = location;
                int lootBefore = state.lootLeft[location];
                check(GameActions.search(state, Main.random) && state.elapsedHours == 2 && state.energy == 68,
                        "Suche kostet Zeit und Energie");
                int total = state.supplies[0] + state.supplies[1] + state.supplies[2];
                check(total >= 0 && total <= 3 && state.supplies[2] <= 1, "Fundmenge innerhalb Grenzen");
                if (total == 0) {
                    empty = true;
                    check(state.lootLeft[location] == lootBefore, "Erfolglose Suche leert den Ort nicht");
                } else {
                    success = true;
                    check(state.lootLeft[location] == lootBefore - 1, "Fund leert den Ort um 1");
                }
            }
        }
        check(success && empty, "Erfolgreiche und erfolglose Suche vorhanden");
        GameState state = new GameState();
        state.lootLeft[0] = 0;
        check(!GameActions.search(state, Main.random) && state.elapsedHours == 0 && state.energy == 80,
                "Ausgeraeumter Ort: Suche ohne Kosten verhindert");
    }

    static void checkEvents() {
        GameState state = stateWith(4, 5, 2);
        GameEvents.showEvent(state, 0, Main.random);
        check(state.supplies[1] == 7, "Wasserhilfe liefert zwei Wasser");
        state.health = 4;
        GameEvents.showEvent(state, 1, Main.random);
        check(state.health == 0, "Unfall kann toedlich sein, Gesundheit bleibt bei null");
        state = stateWith(4, 5, 2);
        GameEvents.showEvent(state, 2, Main.random);
        check(state.supplies[0] == 3 && state.supplies[1] == 7, "Tausch verbraucht Nahrung");
        state.supplies[0] = 0;
        GameEvents.showEvent(state, 2, Main.random);
        check(state.supplies[1] == 7, "Kein Tausch ohne Gegenleistung");
        GameEvents.showEvent(state, 3, Main.random);
        check(state.health == 100 && state.thirst == 15, "Riskantes Wasser ablehnen");
        state.thirst = 10;
        GameEvents.showEvent(state, 3, Main.random);
        check(state.health == 80 && state.thirst == 0, "Riskantes Wasser wirkt wie angekuendigt");
        GameEvents.showEvent(state, 4, Main.random);
        check(state.supplies[2] == 2, "Sackerl ablehnen verbraucht nichts");
        Main.random.setSeed(0);
        GameEvents.showEvent(state, 4, Main.random);
        check(state.supplies[2] == 1 && state.supplies[0] == 0, "Leeres Sackerl kostet Medizin");
        Main.random.setSeed(4096);
        GameEvents.showEvent(state, 4, Main.random);
        check(state.supplies[2] == 0 && state.supplies[0] == 3, "Volles Sackerl bringt Nahrung");
        state.energy = 95;
        GameEvents.showEvent(state, 5, Main.random);
        check(state.energy == 100, "Musik erhoeht Energie bis maximal 100");
        state.energy = 50;
        GameEvents.showEvent(state, 5, Main.random);
        check(state.energy == 50 && state.elapsedHours == 0, "Ereignis ablehnen ohne Zeitkosten");
    }

    static void checkNewEvents() {
        GameState state = stateWith(4, 5, 2);
        state.hunger = 50;
        GameEvents.showEvent(state, 6, Main.random);
        check(state.supplies[1] == 4 && state.hunger == 10, "Kaesekrainer kostet Wasser und senkt Hunger");
        state.supplies[1] = 0;
        state.hunger = 50;
        GameEvents.showEvent(state, 6, Main.random);
        check(state.supplies[1] == 0 && state.hunger == 50, "Kaesekrainer ohne Wasser nicht moeglich");
        GameEvents.showEvent(state, 7, Main.random);
        check(state.supplies[0] == 3, "Taube stiehlt eine Nahrung");
        state.supplies[0] = 0;
        GameEvents.showEvent(state, 7, Main.random);
        check(state.supplies[0] == 0, "Taube findet bei leerem Vorrat nichts");

        state = stateWith(4, 5, 2);
        state.hunger = 30;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.hunger == 10 && state.elapsedHours == 0, "Gulasch in der Wohnung senkt Hunger ohne Zeitkosten");
        state.location = 1;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.supplies[1] == 5, "Losbude ablehnen kostet nichts");
        state.supplies[1] = 0;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.supplies[1] == 0 && state.supplies[0] == 4, "Losbude ohne Wasser nicht moeglich");
        state.location = 2;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.health == 90 && state.supplies[0] == 6, "Waffelstreit kostet Gesundheit und bringt Nahrung");
        state.location = 3;
        GameEvents.showLocationEvent(state, Main.random);
        check((state.energy == 100 && state.health == 90) || (state.energy == 80 && state.health == 75),
                "Wundertropfen wirken wie angekuendigt");
        state = stateWith(4, 5, 2);
        GameEvents.showQuiz(state, 1);
        check(state.supplies[0] == 5 && state.supplies[1] == 6, "Richtige Quizantwort bringt Jause");
        GameEvents.showQuiz(state, 0);
        check(state.supplies[0] == 5 && state.supplies[1] == 6 && state.health == 100,
                "Falsche Quizantwort ohne Strafe");
        state.location = 5;
        state.supplies[0] = 1;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.supplies[0] == 1 && state.supplies[1] == 6, "Kajaktausch braucht zwei Nahrung");
        state.supplies[0] = 4;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.supplies[0] == 2 && state.supplies[1] == 9, "Kajaktausch liefert Wasser");
        state.location = 6;
        GameEvents.showLocationEvent(state, Main.random);
        check(state.supplies[2] == 2 && state.energy == 80, "Koffer liegen lassen kostet nichts");
        GameEvents.showLocationEvent(state, Main.random);
        check((state.supplies[2] == 3 && state.supplies[0] == 3) || state.energy == 65,
                "Koffer wirkt wie angekuendigt");
        for (int question = 0; question < GameEvents.QUIZ_QUESTIONS.length; question++) {
            int correct = GameEvents.QUIZ_CORRECT[question];
            check(correct >= 1 && correct <= GameEvents.QUIZ_OPTIONS[question].length, "Quizantwort vorhanden");
        }
    }

    static void checkHarshEvents() {
        GameState state = stateWith(2, 5, 2);
        GameEvents.showEvent(state, 8, Main.random);
        check(state.energy == 60 && state.supplies[0] == 2, "Hausmeisterin: Diskutieren kostet Energie");
        GameEvents.showEvent(state, 8, Main.random);
        check(state.supplies[0] == 1 && state.energy == 60, "Hausmeisterin: Bestechen kostet Nahrung");
        state.supplies[0] = 0;
        GameEvents.showEvent(state, 8, Main.random);
        check(state.energy == 40, "Hausmeisterin: Ohne Nahrung wird diskutiert");
        GameEvents.showEvent(state, 8, Main.random);
        check((state.health == 100 && !state.injured) || (state.health == 85 && state.injured),
                "Hausmeisterin: Wegschleichen klappt oder verletzt");

        state = stateWith(3, 5, 2);
        GameEvents.showEvent(state, 9, Main.random);
        check(state.health == 85 && state.supplies[0] == 3, "Rohrbruch: Vorraete retten kostet Gesundheit");
        GameEvents.showEvent(state, 9, Main.random);
        check(state.supplies[0] == 1 && state.health == 85, "Rohrbruch: Fluechten kostet zwei Nahrung");

        int[] events = {10, 11, 12};
        int[] damage = {5, 10, 8};
        for (int i = 0; i < events.length; i++) {
            state = new GameState();
            GameEvents.showEvent(state, events[i], Main.random);
            check(state.injured && state.health == 100 - damage[i], "Verletzungsereignis " + events[i]);
        }
        state = new GameState();
        GameEvents.showEvent(state, 13, Main.random);
        check(state.health == 80 && !state.injured, "Notstromaggregat kostet 20 Gesundheit");
        state = stateWith(1, 1, 1);
        GameEvents.showEvent(state, 14, Main.random);
        check(state.energy == 65 && state.supplies[1] == 0, "Vorlesung kostet Energie und Wasser");
        GameEvents.showEvent(state, 14, Main.random);
        check(state.energy == 50 && state.supplies[1] == 0 && state.elapsedHours == 0,
                "Vorlesung ohne Wasser bleibt bei null und kostet keine Zeit");

        state = stateWith(1, 1, 1);
        state.injured = true;
        GameActions.advanceTime(state, 2);
        check(state.health == 100 - 2 * GameData.INJURY_DAMAGE, "Verletzung kostet jede Stunde Gesundheit");
        state.health = 100;
        GameActions.consume(state, GameData.MEDICINE);
        check(!state.injured && state.supplies[2] == 0, "Medizin heilt Verletzung auch bei voller Gesundheit");
    }

    static void checkStatistics() {
        check(GameActions.chooseFindType(3, 0) == 0 && GameActions.chooseFindType(3, 10) == 1
                && GameActions.chooseFindType(3, 25) == 2 && GameActions.chooseFindType(3, 99) == 2,
                "Fundart folgt den Gewichten des Ortes");
        for (int location = 0; location < GameData.FIND_WEIGHTS.length; location++) {
            check(ConsoleUi.sum(GameData.FIND_WEIGHTS[location]) == 100, "Fundgewichte ergeben 100 Prozent");
        }
        GameState state = new GameState();
        check(ConsoleUi.countVisited(state.visited) == 1, "Start zaehlt die Wohnung als besucht");
        state.hunger = 50;
        GameActions.consume(state, 0);
        GameActions.addSupplies(state, 1, 2);
        check(state.used[0] == 1 && state.collected[1] == 2, "Statistik zaehlt Verbrauch und Funde");
        state.supplies[2] = 10;
        GameActions.addSupplies(state, 2, 3);
        check(state.collected[2] == 0, "Liegengelassene Funde zaehlen nicht");
        state.elapsedHours = 120;
        state.health = 60;
        state.visited[3] = true;
        check(ConsoleUi.calculateScore(state) == 200 && ConsoleUi.rankName(200).equals("Ueberlebenskuenstler"),
                "Punkte bei Rettung mit dem Bus");
        state.evacuated = true;
        state.tasksDone = 1;
        check(ConsoleUi.calculateScore(state) == 245 && ConsoleUi.rankName(245).equals("Graetzl-Held"),
                "Zug und Auftrag bringen Bonuspunkte");
        state.health = 0;
        check(ConsoleUi.calculateScore(state) == 155, "Keine Gesundheits- und Zugpunkte bei Niederlage");
        ConsoleUi.showStatistics(state);
    }

    static void checkTasksAndRescue() {
        GameState state = stateWith(0, 1, 0);
        GameActions.startNewDay(state);
        check(state.taskActive, "Tag 1 startet mit Auftrag");
        state.location = 2;
        GameActions.deliverTask(state);
        check(state.taskActive && state.supplies[1] == 1, "Auftrag nur am richtigen Ort");
        state.location = 0;
        GameActions.deliverTask(state);
        check(state.taskActive && state.supplies[1] == 1, "Auftrag nur mit genug Vorrat");
        state.supplies[1] = 2;
        GameActions.deliverTask(state);
        check(!state.taskActive && state.supplies[1] == 0 && state.supplies[2] == 1 && state.tasksDone == 1
                && state.elapsedHours == 0, "Auftrag erledigt: Abgabe, Belohnung, keine Zeitkosten");
        GameActions.deliverTask(state);
        check(state.tasksDone == 1, "Auftrag nur einmal pro Tag");

        state = new GameState();
        state.taskActive = true;
        state.elapsedHours = 17;
        GameActions.advanceTime(state, 1);
        check(!state.taskActive && state.energy == 80 - GameData.TASK_PENALTY_ENERGY,
                "Verpasster Auftrag um 18:00 kostet Energie");

        state = new GameState();
        state.lootLeft = new int[7];
        state.elapsedHours = 23;
        GameActions.advanceTime(state, 1);
        check(state.lootLeft[0] == 1 && state.lootLeft[6] == 1 && state.taskActive,
                "Neuer Tag: 1 Fund je Ort und neuer Auftrag");
        state.lootLeft[3] = GameData.LOOT_MAX;
        state.elapsedHours = 47;
        GameActions.advanceTime(state, 1);
        check(state.lootLeft[3] == GameData.LOOT_MAX, "Beute bleibt an der Obergrenze");

        state = new GameState();
        state.elapsedHours = GameData.TOTAL_HOURS;
        state.location = GameData.WESTBAHNHOF;
        GameActions.finishRescue(state);
        check(state.evacuated && state.elapsedHours == GameData.TOTAL_HOURS, "Am Westbahnhof: Evakuierung");
        ConsoleUi.showEnding(state);

        state = new GameState();
        state.elapsedHours = GameData.TOTAL_HOURS;
        GameActions.finishRescue(state);
        check(!state.evacuated && state.health == 100
                && state.elapsedHours == GameData.TOTAL_HOURS + GameData.LATE_RESCUE_HOURS
                && state.thirst == 15 + GameData.LATE_RESCUE_HOURS * GameData.THIRST_PER_HOUR,
                "Zug verpasst: Wartezeit ohne Versorgung");
        ConsoleUi.showEnding(state);

        state = new GameState();
        state.elapsedHours = GameData.TOTAL_HOURS;
        state.thirst = 100;
        state.health = 5;
        GameActions.finishRescue(state);
        check(state.health == 0 && !state.evacuated, "Wartezeit kann toedlich sein");
        ConsoleUi.showEnding(state);
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("FEHLER: " + message);
        }
        checks++;
    }
}
