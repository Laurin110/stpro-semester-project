import java.util.Random;

public class GameEvents {
    static final int GENERAL_EVENT_COUNT = 15;

    // Fragen fuer das Quiz an der FH. Die richtige Antwort ist die Nummer 1, 2 oder 3.
    static final String[] QUIZ_QUESTIONS = {
        "Welchen Wert hat 7 / 2 bei int-Werten in Java?",
        "Wie viele Elemente hat new int[7]?",
        "Welchen Index hat das letzte Element von new int[5]?"
    };
    static final String[][] QUIZ_OPTIONS = {
        {"3.5", "3", "4"},
        {"7", "6", "8"},
        {"0", "5", "4"}
    };
    static final int[] QUIZ_CORRECT = {2, 1, 3};

    // Waehlt nach einer Aktion ein Ereignis: halb Ortsereignis, halb allgemeines Ereignis.
    static void triggerRandomEvent(GameState state, Random random) {
        state.eventCount++;
        if (random.nextInt(2) == 0) {
            showLocationEvent(state, random);
        } else {
            showEvent(state, random.nextInt(GENERAL_EVENT_COUNT), random);
        }
    }

    // Zeigt die beiden Antworten an und gibt true zurueck, wenn der Spieler 1 waehlt.
    static boolean accept(String yesText, String noText) {
        System.out.println("1 - " + yesText);
        System.out.println("2 - " + noText);
        return ConsoleUi.readChoice(1, 2) == 1;
    }

    // Zeigt drei Antworten an und gibt die gewaehlte Nummer zurueck.
    static int chooseOption(String first, String second, String third) {
        System.out.println("1 - " + first);
        System.out.println("2 - " + second);
        System.out.println("3 - " + third);
        return ConsoleUi.readChoice(1, 3);
    }

    static void showEvent(GameState state, int event, Random random) {
        ConsoleUi.showFrame("ZUFALLSEREIGNIS");
        switch (event) {
            case 0:
                System.out.println("Eine Helferin verteilt versiegeltes Trinkwasser. Hochquell deluxe!");
                GameActions.addSupplies(state, GameData.WATER, 2);
                break;
            case 1:
                System.out.println("Du stolperst im Dunkeln ueber einen E-Scooter. Gesundheit -6.");
                GameActions.changeHealth(state, -6);
                break;
            case 2:
                System.out.println("Ein Nachbar tauscht 2 Wasser gegen 1 Nahrung.");
                if (accept("Tauschen (1 Nahrung abgeben, bis zu 2 Wasser bekommen)", "Ablehnen (keine Folgen)")) {
                    if (state.supplies[GameData.FOOD] == 0
                            || state.supplies[GameData.WATER] == GameData.MAX_SUPPLIES) {
                        System.out.println("Tausch nicht moeglich: Nahrung fehlt oder Wasservorrat voll.");
                    } else {
                        GameActions.removeSupplies(state, GameData.FOOD, 1);
                        GameActions.addSupplies(state, GameData.WATER, 2);
                    }
                }
                break;
            case 3:
                System.out.println("Ein Kuebel Donauwasser! Gratis, aber ungekocht und riskant.");
                if (accept("Trinken (bis zu -25 Durst, aber -20 Gesundheit)", "Stehen lassen (keine Folgen)")) {
                    state.thirst = GameActions.clamp(state.thirst - 25, GameData.MAX_STATUS);
                    GameActions.changeHealth(state, -20);
                    System.out.println("Der Durst laesst nach. Dein Magen meldet einen Notfall.");
                }
                break;
            case 4:
                System.out.println("Ein Fremder bietet ein Ueberraschungssackerl fuer 1 Medizin.");
                if (accept("Tauschen (1 Medizin weg; 50%: 3 Nahrung, sonst leer)", "Ablehnen (keine Folgen)")) {
                    if (state.supplies[GameData.MEDICINE] == 0) {
                        System.out.println("Ohne Medizin kein Geschaeft.");
                    } else {
                        GameActions.removeSupplies(state, GameData.MEDICINE, 1);
                        if (random.nextInt(2) == 0) {
                            GameActions.addSupplies(state, GameData.FOOD, 3);
                        } else {
                            System.out.println("Leer. Ein echtes Wiener Luftsackerl. Medizin verloren.");
                        }
                    }
                }
                break;
            case 5:
                System.out.println("Ein Strassenmusiker spielt ohne Verstaerker. Endlich unplugged.");
                if (accept("Zuhoeren (bis zu +10 Energie, keine Zusatzstunde)", "Weitergehen (keine Folgen)")) {
                    GameActions.changeEnergy(state, 10);
                    System.out.println("Die Musik macht Mut. Energie erholt sich.");
                }
                break;
            case 6:
                System.out.println("Ein Wuerstelstand grillt am Gaskocher. Eine Kaesekrainer gibt es fuer 1 Wasser.");
                if (accept("Kaufen (1 Wasser abgeben, sofort bis zu -40 Hunger)", "Weitergehen (keine Folgen)")) {
                    if (state.supplies[GameData.WATER] == 0) {
                        System.out.println("Ohne Wasser kein Geschaeft. Der Wuerstelmann schaut grantig.");
                    } else {
                        GameActions.removeSupplies(state, GameData.WATER, 1);
                        state.hunger = GameActions.clamp(state.hunger - 40, GameData.MAX_STATUS);
                        System.out.println("Heiss, fettig, herrlich. Der Hunger ist fast weg.");
                    }
                }
                break;
            case 7:
                System.out.println("Eine Wiener Taube landet auf deinem Rucksack.");
                if (GameActions.removeSupplies(state, GameData.FOOD, 1) == 1) {
                    System.out.println("Sie fliegt mit 1 Nahrung davon. Nahrung: "
                            + state.supplies[GameData.FOOD] + "/" + GameData.MAX_SUPPLIES + ".");
                } else {
                    System.out.println("Sie findet nichts zu essen und gurrt beleidigt.");
                }
                break;
            case 8:
                System.out.println("Die Hausmeisterin kontrolliert die Muelltrennung, auch im Blackout.");
                int answer = chooseOption("Diskutieren (-20 Energie)",
                        "Bestechen (-1 Nahrung)",
                        "Wegschleichen (50%: klappt, sonst -15 Gesundheit und verletzt)");
                if (answer == 1) {
                    GameActions.changeEnergy(state, -20);
                    System.out.println("Du verlierst die Diskussion trotzdem. Energie -20.");
                } else if (answer == 2) {
                    if (GameActions.removeSupplies(state, GameData.FOOD, 1) == 1) {
                        System.out.println("Sie nimmt die Nahrung und vergisst dich. Nahrung -1.");
                    } else {
                        System.out.println("Du hast nichts zum Bestechen. Du musst trotzdem diskutieren.");
                        GameActions.changeEnergy(state, -20);
                        System.out.println("Energie -20.");
                    }
                } else if (random.nextInt(2) == 0) {
                    System.out.println("Du schleichst unbemerkt davon.");
                } else {
                    System.out.println("Du stolperst ueber die Biotonne.");
                    GameActions.injure(state, 15);
                }
                break;
            case 9:
                System.out.println("Wasserrohrbruch im Stiegenhaus!");
                if (accept("Vorraete retten (-15 Gesundheit)", "Selber fluechten (-2 Nahrung, durchnaesst)")) {
                    GameActions.changeHealth(state, -15);
                    System.out.println("Die Vorraete sind gerettet, du bist es weniger. Gesundheit -15.");
                } else {
                    int lost = GameActions.removeSupplies(state, GameData.FOOD, 2);
                    System.out.println("Du bist in Sicherheit. Nahrung -" + lost + ".");
                }
                break;
            case 10:
                System.out.println("Du trittst im Dunkeln auf einen Lego-Stein.");
                GameActions.injure(state, 5);
                break;
            case 11:
                System.out.println("Du stuerzt ueber eine stehende Rolltreppe.");
                GameActions.injure(state, 10);
                break;
            case 12:
                System.out.println("Off-by-one-Fehler auf der Stiege: Du hast eine Stufe zu viel gezaehlt.");
                GameActions.injure(state, 8);
                break;
            case 13:
                System.out.println("Ein Hobby-Elektriker testet sein Notstromaggregat. Bumm. Gesundheit -20.");
                GameActions.changeHealth(state, -20);
                break;
            case 14:
                System.out.println("Ein Uni-Prof haelt trotz Blackout seine Vorlesung, im Freien und mit Kreide");
                System.out.println("auf dem Asphalt. Du bleibst aus Gewohnheit 90 Minuten stehen.");
                GameActions.changeEnergy(state, -15);
                int evaporated = GameActions.removeSupplies(state, GameData.WATER, 1);
                System.out.println("Energie -15, Wasser -" + evaporated + " (verdunstet).");
                break;
            default:
                break;
        }
    }

    static void showLocationEvent(GameState state, Random random) {
        ConsoleUi.showFrame("ORTSEREIGNIS: " + GameData.LOCATIONS[state.location]);
        switch (state.location) {
            case 0:
                System.out.println("Frau Novak von Tuer 7 bringt einen Rest Gulasch: \"Bevor's schlecht wird!\"");
                state.hunger = GameActions.clamp(state.hunger - 20, GameData.MAX_STATUS);
                System.out.println("Hunger sinkt um bis zu 20.");
                break;
            case 1:
                System.out.println("Eine Losbude verlost trotz Blackout. \"Jedes dritte Los gewinnt!\"");
                if (accept("Los ziehen (1 Wasser einsetzen; 1 zu 3: 3 Nahrung)", "Weitergehen (keine Folgen)")) {
                    if (state.supplies[GameData.WATER] == 0) {
                        System.out.println("Ohne Wasser kein Los.");
                    } else {
                        GameActions.removeSupplies(state, GameData.WATER, 1);
                        if (random.nextInt(3) == 0) {
                            System.out.println("Gewonnen! Ein Karton Zuckerwatte und Kekse.");
                            GameActions.addSupplies(state, GameData.FOOD, 3);
                        } else {
                            System.out.println("Niete. Du bekommst eine Plastikrose. Wasser verloren.");
                        }
                    }
                }
                break;
            case 2:
                System.out.println("Zwei Leute streiten um die letzten Packungen Waffeln.");
                if (accept("Dazwischengehen (-10 Gesundheit, +2 Nahrung)", "Weitergehen (keine Folgen)")) {
                    GameActions.changeHealth(state, -10);
                    System.out.println("Ein Ellbogen trifft dich, aber du schnappst dir zwei Packungen.");
                    GameActions.addSupplies(state, GameData.FOOD, 2);
                }
                break;
            case 3:
                System.out.println("Ein Mann im Bademantel bietet \"Wundertropfen aus dem Internet\" an.");
                if (accept("Probieren (50%: +20 Energie, sonst -15 Gesundheit)", "Ablehnen (keine Folgen)")) {
                    if (random.nextInt(2) == 0) {
                        GameActions.changeEnergy(state, 20);
                        System.out.println("Schmeckt nach Kaffee. Energie steigt um bis zu 20.");
                    } else {
                        GameActions.changeHealth(state, -15);
                        System.out.println("Schmeckt nach Reue. Gesundheit -15.");
                    }
                }
                break;
            case 4:
                showQuiz(state, random.nextInt(QUIZ_QUESTIONS.length));
                break;
            case 5:
                System.out.println("Ein Kajakfahrer hat Wasserkanister, aber nichts zu essen.");
                if (accept("Tauschen (2 Nahrung abgeben, bis zu 3 Wasser bekommen)", "Ablehnen (keine Folgen)")) {
                    if (state.supplies[GameData.FOOD] < 2) {
                        System.out.println("Tausch nicht moeglich: Du brauchst 2 Nahrung.");
                    } else {
                        GameActions.removeSupplies(state, GameData.FOOD, 2);
                        GameActions.addSupplies(state, GameData.WATER, 3);
                    }
                }
                break;
            case 6:
                System.out.println("Ein herrenloser Koffer steht am Bahnsteig.");
                if (accept("Oeffnen (50%: 1 Medizin und 1 Nahrung, sonst -15 Energie)", "Liegen lassen (keine Folgen)")) {
                    if (random.nextInt(2) == 0) {
                        System.out.println("Eine Reiseapotheke und eine Jause!");
                        GameActions.addSupplies(state, GameData.MEDICINE, 1);
                        GameActions.addSupplies(state, GameData.FOOD, 1);
                    } else {
                        GameActions.changeEnergy(state, -15);
                        System.out.println("Ein Taubenschwarm fliegt heraus. Du rennst. Energie -15.");
                    }
                }
                break;
            default:
                break;
        }
    }

    static void showQuiz(GameState state, int question) {
        System.out.println("Ein Tutor sitzt im Dunkeln und lernt fuer die Pruefung.");
        System.out.println("\"Hilf mir bei einer Frage, dann teile ich meine Jause!\"");
        System.out.println(QUIZ_QUESTIONS[question]);
        for (int i = 0; i < QUIZ_OPTIONS[question].length; i++) {
            System.out.println((i + 1) + " - " + QUIZ_OPTIONS[question][i]);
        }
        if (ConsoleUi.readChoice(1, 3) == QUIZ_CORRECT[question]) {
            System.out.println("Richtig! Der Tutor teilt mit dir.");
            GameActions.addSupplies(state, GameData.FOOD, 1);
            GameActions.addSupplies(state, GameData.WATER, 1);
        } else {
            System.out.println("Falsch. \"Das kommt sicher zur Pruefung...\" Keine Jause, aber keine Strafe.");
        }
    }
}
