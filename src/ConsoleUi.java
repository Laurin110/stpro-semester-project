import java.util.Scanner;

public class ConsoleUi {
    static final Scanner input = new Scanner(System.in);
    static boolean inputClosed = false;

    static void showIntroduction() {
        showFrame("VIENNA: BLACKOUT");
        System.out.println("Wien hat keinen Strom. Die Bim steht, der Grant bleibt.");
        System.out.println("Die Rettung kommt in " + GameData.TOTAL_DAYS + " Tagen. Halte bis dahin durch!");
        showRules();
        System.out.println("1 - Spiel starten    0 - Beenden");
    }

    static void showRules() {
        showFrame("SPIELREGELN");
        System.out.println("Ziel: " + GameData.TOTAL_HOURS + " Stunden ueberleben. Start: Tag 1, 00:00 Uhr.");
        System.out.println("Gesundheit und Energie: hoch ist gut. Hunger und Durst: niedrig ist gut.");
        System.out.println("Alle Statuswerte: 0 bis " + GameData.MAX_STATUS + ". Vorratsgrenze: "
                + GameData.MAX_SUPPLIES + " je Art.");
        System.out.println("Pro Stunde steigen Hunger um " + GameData.HUNGER_PER_HOUR
                + " und Durst um " + GameData.THIRST_PER_HOUR + ".");
        System.out.println("Ab " + GameData.CRITICAL_LEVEL + " Hunger verlierst du " + GameData.HUNGER_DAMAGE
                + " Gesundheit pro Stunde,");
        System.out.println("ab " + GameData.CRITICAL_LEVEL + " Durst weitere " + GameData.THIRST_DAMAGE
                + ". Bei 0 Gesundheit endet das Spiel.");
        System.out.println("Suchen: " + GameData.SEARCH_HOURS + " Stunden / " + GameData.SEARCH_ENERGY
                + " Energie, " + GameData.SEARCH_SUCCESS_PERCENT + "% Fundchance.");
        System.out.println("Reisen: " + GameData.TRAVEL_HOURS + " Stunde / " + GameData.TRAVEL_ENERGY
                + " Energie. Zu wenig Energie? Erst rasten.");
        System.out.println("Essen: -" + GameData.FOOD_EFFECT + " Hunger. Trinken: -" + GameData.WATER_EFFECT
                + " Durst. Medizin: +" + GameData.MEDICINE_EFFECT + " Gesundheit.");
        System.out.println("Verbrauchen kostet je 1 Vorrat und 1 Stunde.");
        System.out.println("Rasten: " + GameData.REST_HOURS + " Stunden, +" + GameData.REST_GAIN_HOME
                + " Energie daheim, sonst +" + GameData.REST_GAIN_OUTSIDE + ".");
        System.out.println("Nach Suchen, Reisen und Rasten: " + GameData.EVENT_PERCENT
                + "% Chance auf ein Ereignis.");
        System.out.println("Jeder Ort hat ein eigenes Ortsereignis. Ereignisse kosten keine Zeit.");
        System.out.println("Manche Ereignisse verletzen dich: -" + GameData.INJURY_DAMAGE
                + " Gesundheit pro Stunde, bis du Medizin nimmst.");
        System.out.println("Jeder Ort hat hoechstens " + GameData.LOOT_MAX
                + " Funde. Jeder Fund leert ihn, ueber Nacht kommt 1 nach.");
        System.out.println("Jeden Tag gibt es einen Auftrag bis 18:00 (Menue 9). Verpasst: -"
                + GameData.TASK_PENALTY_ENERGY + " Energie.");
        System.out.println("Finale: An Tag 5 um 24:00 faehrt der Evakuierungszug am Westbahnhof.");
        System.out.println("Wer woanders ist, wartet " + GameData.LATE_RESCUE_HOURS
                + " Stunden ohne Versorgung auf den Bus.");
        System.out.println("Inventar, Regeln und abgebrochene Aktionen kosten keine Zeit.");
        System.out.println("Bleibe versorgt; Rasten allein reicht nicht zum Ueberleben.");
    }

    static void showFrame(String title) {
        System.out.println();
        System.out.println("+----------------------------------------------------------------------+");
        System.out.println("  " + title);
        System.out.println("+----------------------------------------------------------------------+");
    }

    static void showLocation(GameState state) {
        showFrame("ORT: " + GameData.LOCATIONS[state.location]);
        System.out.println(GameData.DESCRIPTIONS[state.location]);
        System.out.println("Bei Fund: Nahrung " + GameData.FIND_WEIGHTS[state.location][GameData.FOOD]
                + "%, Wasser " + GameData.FIND_WEIGHTS[state.location][GameData.WATER]
                + "%, Medizin " + GameData.FIND_WEIGHTS[state.location][GameData.MEDICINE] + "%."
                + " Noch " + state.lootLeft[state.location] + " von " + GameData.LOOT_MAX + " Funden.");
    }

    static void showStatus(GameState state) {
        int hour = state.elapsedHours % 24;
        String clock = "" + hour;
        if (hour < 10) {
            clock = "0" + hour;
        }
        System.out.println("Tag " + (state.elapsedHours / 24 + 1) + " von " + GameData.TOTAL_DAYS + " | "
                + clock + ":00 Uhr | Noch " + (GameData.TOTAL_HOURS - state.elapsedHours) + " Stunden");
        System.out.println("Gesundheit " + statusBar(state.health) + " " + state.health + "/100");
        System.out.println("Energie    " + statusBar(state.energy) + " " + state.energy + "/100");
        System.out.println("Hunger     " + statusBar(state.hunger) + " " + state.hunger + "/100 (hoch = schlecht)");
        System.out.println("Durst      " + statusBar(state.thirst) + " " + state.thirst + "/100 (hoch = schlecht)");
        System.out.println("Vorrat: Nahrung " + state.supplies[GameData.FOOD]
                + " | Wasser " + state.supplies[GameData.WATER]
                + " | Medizin " + state.supplies[GameData.MEDICINE]);
        showWarning("Hunger", state.hunger, "essen");
        showWarning("Durst", state.thirst, "trinken");
        if (state.injured) {
            System.out.println("! VERLETZT: -" + GameData.INJURY_DAMAGE + " Gesundheit pro Stunde. Medizin nehmen!");
        }
        int day = state.elapsedHours / 24;
        if (state.taskActive) {
            System.out.println("Auftrag bis 18:00 (" + GameData.LOCATIONS[GameData.TASK_LOCATIONS[day]] + "): "
                    + GameData.TASK_TEXTS[day]);
        }
        if (day == GameData.TOTAL_DAYS - 1) {
            System.out.println("Finale: Um 24:00 faehrt der Evakuierungszug am Westbahnhof!");
        }
    }

    // Warnt rechtzeitig, bevor Hunger oder Durst Gesundheit kosten.
    static void showWarning(String name, int value, String action) {
        if (value >= GameData.CRITICAL_LEVEL) {
            System.out.println("! KRITISCH: " + name + " kostet jede Stunde Gesundheit. Sofort " + action + "!");
        } else if (value >= GameData.WARNING_LEVEL) {
            System.out.println("! Achtung: " + name + " bald kritisch (ab " + GameData.CRITICAL_LEVEL
                    + "). Bald " + action + ".");
        }
    }

    static String statusBar(int value) {
        String bar = "[";
        for (int i = 0; i < 10; i++) {
            if (i < value / 10) {
                bar += "#";
            } else {
                bar += "-";
            }
        }
        return bar + "]";
    }

    static void showMenu(int restGain) {
        showFrame("WAS TUST DU?");
        System.out.println("1 - Vorrat suchen (" + GameData.SEARCH_HOURS + " h, " + GameData.SEARCH_ENERGY + " Energie)");
        System.out.println("2 - Reisen (" + GameData.TRAVEL_HOURS + " h, " + GameData.TRAVEL_ENERGY + " Energie)");
        System.out.println("3 - Essen (1 h, 1 Nahrung, -" + GameData.FOOD_EFFECT + " Hunger)");
        System.out.println("4 - Trinken (1 h, 1 Wasser, -" + GameData.WATER_EFFECT + " Durst)");
        System.out.println("5 - Medizin nehmen (1 h, 1 Medizin, +" + GameData.MEDICINE_EFFECT + " Gesundheit)");
        System.out.println("6 - Rasten (" + GameData.REST_HOURS + " h, +" + restGain + " Energie)");
        System.out.println("7 - Inventar    8 - Regeln    9 - Auftrag abgeben    0 - Spiel beenden");
    }

    static int readChoice(int minimum, int maximum) {
        while (true) {
            System.out.print("Deine Wahl: ");
            if (!input.hasNextLine()) {
                inputClosed = true;
                return -1;
            }
            String answer = input.nextLine().trim();
            if (answer.length() == 1) {
                int choice = answer.charAt(0) - '0';
                if (choice >= minimum && choice <= maximum) {
                    return choice;
                }
            }
            System.out.println("Ungueltige Eingabe. Bitte eine Zahl von " + minimum + " bis " + maximum + " eingeben.");
        }
    }

    static void showInventory(GameState state) {
        showFrame("INVENTAR - kostet keine Zeit");
        for (int i = 0; i < GameData.SUPPLY_NAMES.length; i++) {
            System.out.println(GameData.SUPPLY_NAMES[i] + ": " + state.supplies[i] + "/" + GameData.MAX_SUPPLIES);
        }
    }

    static void showEnding(GameState state) {
        if (state.health == 0) {
            showFrame("NIEDERLAGE");
            System.out.println("Gesundheit auf 0. Du hast " + state.elapsedHours + " Stunden ueberstanden.");
            System.out.println("Tipp: Trinke und iss fruehzeitig; suche gezielt und nutze Medizin.");
        } else if (state.evacuated) {
            showFrame("SIEG - EVAKUIERT!");
            System.out.println("Du sitzt im Evakuierungszug. Fuenf Tage sind ueberstanden!");
            System.out.println("Du hast mit " + state.health + " Gesundheit ueberlebt. Zeit fuer eine Melange.");
        } else if (state.elapsedHours >= GameData.TOTAL_HOURS) {
            showFrame("SIEG - KNAPP GERETTET");
            System.out.println("Der Ersatzbus hat dich doch noch abgeholt.");
            System.out.println("Du hast mit " + state.health + " Gesundheit ueberlebt. Naechstes Mal: Westbahnhof!");
        } else {
            showFrame("SPIEL BEENDET");
            if (inputClosed) {
                System.out.println("Die Eingabe wurde geschlossen.");
            }
            System.out.println("Spiel vorzeitig beendet. Es wird kein Spielstand gespeichert.");
        }
        showStatistics(state);
    }

    static void showStatistics(GameState state) {
        showFrame("STATISTIK");
        System.out.printf("Ueberlebt:     %d von %d Stunden%n", Math.min(state.elapsedHours, GameData.TOTAL_HOURS),
                GameData.TOTAL_HOURS);
        System.out.printf("Auftraege:     %d von %d erledigt%n", state.tasksDone, GameData.TOTAL_DAYS);
        System.out.printf("Suchen:        %d (davon %d erfolgreich)%n", state.searchCount, state.successfulSearches);
        System.out.printf("Ereignisse:    %d%n", state.eventCount);
        System.out.printf("Besuchte Orte: %d von %d%n", countVisited(state.visited), GameData.LOCATIONS.length);
        System.out.println();
        System.out.printf("%-10s %10s %12s%n", "Vorrat", "erhalten", "verbraucht");
        for (int i = 0; i < GameData.SUPPLY_NAMES.length; i++) {
            System.out.printf("%-10s %10d %12d%n", GameData.SUPPLY_NAMES[i], state.collected[i], state.used[i]);
        }
        System.out.printf("%-10s %10d %12d%n", "Summe", sum(state.collected), sum(state.used));
        int score = calculateScore(state);
        System.out.println();
        System.out.println("Punkte: " + score + " - Rang: " + rankName(score));
    }

    // Punkte: 1 je ueberlebte Stunde, 10 je besuchtem Ort, Bonus je Auftrag,
    // bei Rettung die restliche Gesundheit und fuer den Zug ein Zusatzbonus.
    static int calculateScore(GameState state) {
        int score = Math.min(state.elapsedHours, GameData.TOTAL_HOURS) + 10 * countVisited(state.visited)
                + GameData.TASK_BONUS * state.tasksDone;
        if (state.health > 0 && state.elapsedHours >= GameData.TOTAL_HOURS) {
            score += state.health;
        }
        if (state.health > 0 && state.evacuated) {
            score += GameData.EVACUATION_BONUS;
        }
        return score;
    }

    static String rankName(int score) {
        if (score >= 300) {
            return "Blackout-Legende";
        } else if (score >= 230) {
            return "Graetzl-Held";
        } else if (score >= 150) {
            return "Ueberlebenskuenstler";
        }
        return "Hat's probiert";
    }

    static int countVisited(boolean[] visited) {
        int count = 0;
        for (int i = 0; i < visited.length; i++) {
            if (visited[i]) {
                count++;
            }
        }
        return count;
    }

    static int sum(int[] values) {
        int total = 0;
        for (int i = 0; i < values.length; i++) {
            total += values[i];
        }
        return total;
    }
}
