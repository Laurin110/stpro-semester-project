import java.util.Random;

public class GameActions {
    static boolean search(GameState state, Random random) {
        if (state.energy < GameData.SEARCH_ENERGY) {
            System.out.println("Zu wenig Energie zum Suchen. Du brauchst " + GameData.SEARCH_ENERGY
                    + ". Raste zuerst.");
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
            addSupplies(state, type, amount);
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
            System.out.println((i + 1) + " - " + GameData.LOCATIONS[i] + marker);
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
                || (type == GameData.MEDICINE && state.health == GameData.MAX_STATUS)) {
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
        // Stunden einzeln berechnen: Schaden beginnt genau an der kritischen Grenze.
        for (int i = 0; i < hours && state.health > 0 && state.elapsedHours < GameData.TOTAL_HOURS; i++) {
            state.elapsedHours++;
            state.hunger = clamp(state.hunger + GameData.HUNGER_PER_HOUR, GameData.MAX_STATUS);
            state.thirst = clamp(state.thirst + GameData.THIRST_PER_HOUR, GameData.MAX_STATUS);
            if (state.hunger >= GameData.CRITICAL_LEVEL) {
                state.health -= GameData.HUNGER_DAMAGE;
            }
            if (state.thirst >= GameData.CRITICAL_LEVEL) {
                state.health -= GameData.THIRST_DAMAGE;
            }
            state.health = clamp(state.health, GameData.MAX_STATUS);
            if (state.elapsedHours % 24 == 0 && state.elapsedHours < GameData.TOTAL_HOURS && state.health > 0) {
                ConsoleUi.showFrame("TAGESWECHSEL: TAG " + (state.elapsedHours / 24 + 1));
                System.out.println("Wieder ein Tag ohne Strom. Noch "
                        + (GameData.TOTAL_DAYS - state.elapsedHours / 24) + " Tage bis zur Rettung.");
            }
        }
        if (state.health < healthBefore) {
            System.out.println("Hunger/Durst kosten dich " + (healthBefore - state.health) + " Gesundheit.");
        }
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
}
