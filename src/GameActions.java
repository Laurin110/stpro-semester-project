import java.util.Random;

public class GameActions {
    static boolean search(GameState state, Random random) {
        if (state.energy < GameData.SEARCH_ENERGY) {
            System.out.println("Zu wenig Energie zum Suchen. Du brauchst " + GameData.SEARCH_ENERGY
                    + ". Raste zuerst.");
            return false;
        }
        if (state.lootLeft[state.location] == 0) {
            System.out.println("Hier ist alles ausgeraeumt. Reise weiter; ueber Nacht kommt 1 Fund nach.");
            return false;
        }
        state.energy -= GameData.SEARCH_ENERGY;
        state.searchCount++;
        ConsoleUi.showFrame("SUCHE: " + GameData.LOCATIONS[state.location]);
        if (random.nextInt(100) < GameData.SEARCH_SUCCESS_PERCENT) {
            int type = chooseFindType(state.location, random.nextInt(100));
            int amount = 1;
            if (type != GameData.MEDICINE) {
                amount = 1 + random.nextInt(3);
            }
            state.successfulSearches++;
            state.lootLeft[state.location]--;
            addSupplies(state, type, amount);
            System.out.println("Hier noch " + state.lootLeft[state.location] + " von "
                    + GameData.LOOT_MAX + " Funden.");
        } else {
            System.out.println("Nichts gefunden. Nicht einmal ein trockenes Semmerl.");
        }
        advanceTime(state, GameData.SEARCH_HOURS);
        return true;
    }

    // roll liegt zwischen 0 und 99; die Gewichte des Ortes teilen diesen Bereich auf.
    static int chooseFindType(int location, int roll) {
        int limit = 0;
        for (int type = 0; type < GameData.SUPPLY_NAMES.length; type++) {
            limit += GameData.FIND_WEIGHTS[location][type];
            if (roll < limit) {
                return type;
            }
        }
        return GameData.MEDICINE;
    }

    static boolean travel(GameState state) {
        ConsoleUi.showFrame("REISEZIEL");
        for (int i = 0; i < GameData.LOCATIONS.length; i++) {
            String marker = "";
            if (i == state.location) {
                marker = " (hier bist du)";
            } else if (!state.visited[i]) {
                marker = " (neu)";
            }
            System.out.println((i + 1) + " - " + GameData.LOCATIONS[i] + " [" + state.lootLeft[i]
                    + " Funde]" + marker);
        }
        System.out.println("0 - Zurueck | Andere Orte: " + GameData.TRAVEL_HOURS + " Stunde und "
                + GameData.TRAVEL_ENERGY + " Energie");
        int choice = ConsoleUi.readChoice(0, GameData.LOCATIONS.length);
        if (choice <= 0) {
            return false;
        }
        if (choice - 1 == state.location) {
            System.out.println("Du bist schon hier. Das spart immerhin den Fahrschein.");
            return false;
        }
        if (state.energy < GameData.TRAVEL_ENERGY) {
            System.out.println("Zu wenig Energie zum Reisen. Du brauchst " + GameData.TRAVEL_ENERGY
                    + ". Raste zuerst.");
            return false;
        }
        state.location = choice - 1;
        state.visited[state.location] = true;
        state.energy -= GameData.TRAVEL_ENERGY;
        System.out.println("Du gehst zu Fuss zum Ort: " + GameData.LOCATIONS[state.location] + ".");
        advanceTime(state, GameData.TRAVEL_HOURS);
        return true;
    }

    static void consume(GameState state, int type) {
        if (state.supplies[type] == 0) {
            System.out.println("Kein Vorrat vorhanden: " + GameData.SUPPLY_NAMES[type] + ". Suche Nachschub.");
            return;
        }
        if ((type == GameData.FOOD && state.hunger == 0) || (type == GameData.WATER && state.thirst == 0)
                || (type == GameData.MEDICINE && state.health == GameData.MAX_STATUS && !state.injured)) {
            System.out.println("Gerade nicht noetig. Vorrat bleibt erhalten; keine Zeit vergeht.");
            return;
        }
        state.supplies[type]--;
        state.used[type]++;
        if (type == GameData.FOOD) {
            state.hunger = clamp(state.hunger - GameData.FOOD_EFFECT, GameData.MAX_STATUS);
            System.out.println("Du isst: Hunger sinkt um bis zu " + GameData.FOOD_EFFECT + ".");
        } else if (type == GameData.WATER) {
            state.thirst = clamp(state.thirst - GameData.WATER_EFFECT, GameData.MAX_STATUS);
            System.out.println("Du trinkst: Durst sinkt um bis zu " + GameData.WATER_EFFECT + ".");
        } else {
            state.health = clamp(state.health + GameData.MEDICINE_EFFECT, GameData.MAX_STATUS);
            System.out.println("Du nimmst Medizin: Gesundheit steigt um bis zu " + GameData.MEDICINE_EFFECT + ".");
            if (state.injured) {
                state.injured = false;
                System.out.println("Die Verletzung ist versorgt.");
            }
        }
        advanceTime(state, 1);
    }

    static int restGain(GameState state) {
        if (state.location == GameData.HOME) {
            return GameData.REST_GAIN_HOME;
        }
        return GameData.REST_GAIN_OUTSIDE;
    }

    static void rest(GameState state) {
        state.energy = clamp(state.energy + restGain(state), GameData.MAX_STATUS);
        System.out.println("Du rastest bis zu " + GameData.REST_HOURS
                + " Stunden. Energie erholt sich, Hunger und Durst steigen.");
        advanceTime(state, GameData.REST_HOURS);
    }

    static void advanceTime(GameState state, int hours) {
        int healthBefore = state.health;
        for (int i = 0; i < hours && state.health > 0 && state.elapsedHours < GameData.TOTAL_HOURS; i++) {
            passOneHour(state);
        }
        showHealthLoss(state, healthBefore);
    }

    // Eine Spielstunde: Bedarf steigt, Schaden beginnt genau an der kritischen Grenze.
    static void passOneHour(GameState state) {
        state.elapsedHours++;
        state.hunger = clamp(state.hunger + GameData.HUNGER_PER_HOUR, GameData.MAX_STATUS);
        state.thirst = clamp(state.thirst + GameData.THIRST_PER_HOUR, GameData.MAX_STATUS);
        if (state.hunger >= GameData.CRITICAL_LEVEL) {
            state.health -= GameData.HUNGER_DAMAGE;
        }
        if (state.thirst >= GameData.CRITICAL_LEVEL) {
            state.health -= GameData.THIRST_DAMAGE;
        }
        if (state.injured) {
            state.health -= GameData.INJURY_DAMAGE;
        }
        state.health = clamp(state.health, GameData.MAX_STATUS);
        if (state.health == 0 || state.elapsedHours > GameData.TOTAL_HOURS) {
            return;
        }
        if (state.elapsedHours % 24 == GameData.TASK_DEADLINE_HOUR && state.taskActive) {
            state.taskActive = false;
            state.energy = clamp(state.energy - GameData.TASK_PENALTY_ENERGY, GameData.MAX_STATUS);
            System.out.println("18:00 - Auftrag verpasst. Energie -" + GameData.TASK_PENALTY_ENERGY + ".");
        }
        if (state.elapsedHours % 24 == 0 && state.elapsedHours < GameData.TOTAL_HOURS) {
            startNewDay(state);
        }
    }

    static void showHealthLoss(GameState state, int healthBefore) {
        if (state.health < healthBefore) {
            System.out.println("Hunger, Durst oder Verletzung kosten dich " + (healthBefore - state.health)
                    + " Gesundheit.");
        }
    }

    // Tagesbeginn: Orte fuellen sich etwas auf, neuer Auftrag, an Tag 5 der Funkspruch.
    static void startNewDay(GameState state) {
        int day = state.elapsedHours / 24 + 1;
        ConsoleUi.showFrame("TAG " + day + " VON " + GameData.TOTAL_DAYS);
        if (day > 1) {
            System.out.println("Wieder ein Tag ohne Strom. Jeder Ort hat 1 neuen Fund.");
            for (int i = 0; i < state.lootLeft.length; i++) {
                if (state.lootLeft[i] < GameData.LOOT_MAX) {
                    state.lootLeft[i]++;
                }
            }
        }
        int task = day - 1;
        state.taskActive = true;
        System.out.println("Auftrag: " + GameData.TASK_TEXTS[task]);
        System.out.println("Abgabe bis 18:00 (Menue 9). Belohnung: " + GameData.TASK_REWARD_AMOUNTS[task] + " "
                + GameData.SUPPLY_NAMES[GameData.TASK_REWARD_SUPPLIES[task]] + ". Verpasst: -"
                + GameData.TASK_PENALTY_ENERGY + " Energie.");
        if (day == GameData.TOTAL_DAYS) {
            System.out.println();
            System.out.println("Das Radio knistert: \"Evakuierungszug ab Westbahnhof, 24:00 Uhr.\"");
            System.out.println("Wer dann nicht am Westbahnhof ist, wartet " + GameData.LATE_RESCUE_HOURS
                    + " Stunden ohne Versorgung auf den Bus.");
        }
    }

    static void deliverTask(GameState state) {
        int task = state.elapsedHours / 24;
        if (!state.taskActive) {
            System.out.println("Heute gibt es keinen offenen Auftrag mehr.");
            return;
        }
        int location = GameData.TASK_LOCATIONS[task];
        int type = GameData.TASK_SUPPLIES[task];
        int amount = GameData.TASK_AMOUNTS[task];
        if (state.location != location) {
            System.out.println("Fuer diesen Auftrag musst du zum Ort: " + GameData.LOCATIONS[location] + ".");
            return;
        }
        if (state.supplies[type] < amount) {
            System.out.println("Du brauchst " + amount + " " + GameData.SUPPLY_NAMES[type] + ".");
            return;
        }
        state.supplies[type] -= amount;
        state.taskActive = false;
        state.tasksDone++;
        ConsoleUi.showFrame("AUFTRAG ERLEDIGT");
        System.out.println("Du gibst " + amount + " " + GameData.SUPPLY_NAMES[type] + " ab. Danke!");
        addSupplies(state, GameData.TASK_REWARD_SUPPLIES[task], GameData.TASK_REWARD_AMOUNTS[task]);
    }

    // Um 24:00 an Tag 5: Zug am Westbahnhof oder lange Wartezeit ohne Versorgung.
    static void finishRescue(GameState state) {
        if (state.location == GameData.WESTBAHNHOF) {
            state.evacuated = true;
            return;
        }
        ConsoleUi.showFrame("ZUG VERPASST");
        System.out.println("Sie haben den Zug versaeumt. Der Schienenersatzverkehr kommt in "
                + GameData.LATE_RESCUE_HOURS + " Stunden.");
        int healthBefore = state.health;
        for (int i = 0; i < GameData.LATE_RESCUE_HOURS && state.health > 0; i++) {
            passOneHour(state);
        }
        showHealthLoss(state, healthBefore);
    }

    static int clamp(int value, int maximum) {
        if (value < 0) {
            return 0;
        }
        if (value > maximum) {
            return maximum;
        }
        return value;
    }

    static void addSupplies(GameState state, int type, int amount) {
        int accepted = Math.min(amount, GameData.MAX_SUPPLIES - state.supplies[type]);
        state.supplies[type] += accepted;
        state.collected[type] += accepted;
        System.out.println(GameData.SUPPLY_NAMES[type] + ": +" + accepted + " (Vorrat "
                + state.supplies[type] + "/" + GameData.MAX_SUPPLIES + ").");
        if (accepted < amount) {
            System.out.println("Kein Platz fuer weitere " + (amount - accepted) + ". Du laesst sie liegen.");
        }
    }

    // Entfernt hoechstens den vorhandenen Vorrat und gibt die tatsaechlich entfernte Menge zurueck.
    static int removeSupplies(GameState state, int type, int amount) {
        int removed = Math.min(amount, state.supplies[type]);
        state.supplies[type] -= removed;
        return removed;
    }

    static void changeHealth(GameState state, int change) {
        state.health = clamp(state.health + change, GameData.MAX_STATUS);
    }

    static void changeEnergy(GameState state, int change) {
        state.energy = clamp(state.energy + change, GameData.MAX_STATUS);
    }

    static void injure(GameState state, int damage) {
        changeHealth(state, -damage);
        state.injured = true;
        System.out.println("Gesundheit -" + damage + ". Du bist verletzt: -" + GameData.INJURY_DAMAGE
                + " Gesundheit pro Stunde, bis du Medizin nimmst.");
    }
}
