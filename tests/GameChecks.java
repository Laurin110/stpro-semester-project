import java.io.ByteArrayInputStream;

public class GameChecks {
    static int checks = 0;

    public static void main(String[] args) throws Exception {
        if (args.length == 1) {
            Main.random.setSeed(Long.parseLong(args[0]));
            Main.main(new String[0]);
            return;
        }
        // Eingaben fuer die nachfolgenden Menue- und Ereignispruefungen.
        String answers = "abc\n\n-1\n1.5\n99999999999999999999999\n9\n 2 \n"
                + "0\n1\n2\n3\n4\n5\n6\n7\n1\n2\n"
                + "1\n1\n2\n1\n2\n1\n1\n1\n2\n"
                + "1\n1\n2\n1\n1\n1\n1\n1\n1\n1\n2\n1\n";
        System.setIn(new ByteArrayInputStream(answers.getBytes("UTF-8")));
        check(ConsoleUi.readChoice(0, 8) == 2, "Ungueltige Eingaben werden wiederholt");
        checkConsumption();
        checkTravel();
        checkTime();
        checkSearch();
        checkEvents();
        checkNewEvents();
        checkStatistics();
        check(ConsoleUi.readChoice(0, 8) == -1 && ConsoleUi.inputClosed, "Eingabeende beendet Abfrage");
        System.out.println("PRUEFUNGEN BESTANDEN: " + checks);
    }

    static void checkConsumption() {
        GameState state = new GameState();
        state.hunger = 50;
        GameActions.consume(state, 0);
        check(state.hunger == 18 && state.supplies[0] == 3 && state.elapsedHours == 1,
                "Essen wirkt und kostet einen Vorrat plus eine Stunde");
        state.thirst = 60;
        GameActions.consume(state, 1);
        check(state.thirst == 19 && state.supplies[1] == 4 && state.elapsedHours == 2,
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
        check(state.hunger == 3, "Hunger faellt nicht unter null, danach verstreicht eine Stunde");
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
        check(state.elapsedHours == 25 && state.hunger == 21 && state.thirst == 23,
                "Tageswechsel erhaelt Status und zaehlt Stunden korrekt");
        state.hunger = 76;
        state.thirst = 75;
        GameActions.advanceTime(state, 2);
        check(state.health == 95, "Kritische Grenzen werden pro Stunde ausgewertet");
        state.energy = 80;
        GameActions.rest(state);
        check(state.energy == 100, "Rasten begrenzt Energie auf 100");
        state = new GameState();
        state.location = 1;
        state.energy = 0;
        GameActions.rest(state);
        check(state.energy == 35 && state.elapsedHours == 4 && state.hunger == 27 && state.thirst == 31,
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
        check(state.elapsedHours == 120 && state.health == 100, "Rettung nach genau 120 Stunden");
        ConsoleUi.showEnding(state);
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
                GameState state = new GameState();
                state.location = location;
                state.supplies = new int[3];
                check(GameActions.search(state, Main.random) && state.elapsedHours == 2 && state.energy == 68,
                        "Suche kostet Zeit und Energie");
                int total = state.supplies[0] + state.supplies[1] + state.supplies[2];
                check(total >= 0 && total <= 3 && state.supplies[2] <= 1, "Fundmenge innerhalb Grenzen");
                if (total == 0) {
                    empty = true;
                } else {
                    success = true;
                }
            }
        }
        check(success && empty, "Erfolgreiche und erfolglose Suche vorhanden");
    }

    static void checkEvents() {
        GameState state = new GameState();
        GameEvents.showEvent(state, 0, Main.random);
        check(state.supplies[1] == 7, "Wasserhilfe liefert zwei Wasser");
        state.health = 4;
        GameEvents.showEvent(state, 1, Main.random);
        check(state.health == 0, "Unfall kann toedlich sein, Gesundheit bleibt bei null");
        state = new GameState();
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
        GameState state = new GameState();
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

        state = new GameState();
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
        state = new GameState();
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
        check(ConsoleUi.calculateScore(state) == 200 && ConsoleUi.rankName(200).equals("Graetzl-Held"),
                "Punkte bei Rettung");
        state.health = 0;
        check(ConsoleUi.calculateScore(state) == 140, "Keine Gesundheitspunkte bei Niederlage");
        ConsoleUi.showStatistics(state);
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new IllegalStateException("FEHLER: " + message);
        }
        checks++;
    }
}
