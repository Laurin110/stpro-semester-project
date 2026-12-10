public class GameData {
    // Grenzen und Spieldauer
    static final int MAX_STATUS = 100;
    static final int MAX_SUPPLIES = 10;
    static final int TOTAL_DAYS = 5;
    static final int TOTAL_HOURS = TOTAL_DAYS * 24;

    // Positionen im Vorrats-Array state.supplies
    static final int FOOD = 0;
    static final int WATER = 1;
    static final int MEDICINE = 2;
    static final String[] SUPPLY_NAMES = {"Nahrung", "Wasser", "Medizin"};

    // Stuendlicher Bedarf und Schaden ab der kritischen Grenze
    static final int HUNGER_PER_HOUR = 3;
    static final int THIRST_PER_HOUR = 5;
    static final int CRITICAL_LEVEL = 80;
    static final int WARNING_LEVEL = 65;
    static final int HUNGER_DAMAGE = 2;
    static final int THIRST_DAMAGE = 3;

    // Kosten und Wirkung der Aktionen
    static final int SEARCH_HOURS = 2;
    static final int SEARCH_ENERGY = 12;
    static final int SEARCH_SUCCESS_PERCENT = 60;
    static final int TRAVEL_HOURS = 1;
    static final int TRAVEL_ENERGY = 8;
    static final int FOOD_EFFECT = 30;
    static final int WATER_EFFECT = 40;
    static final int MEDICINE_EFFECT = 30;
    static final int REST_HOURS = 4;
    static final int REST_GAIN_HOME = 50;
    static final int REST_GAIN_OUTSIDE = 35;
    static final int EVENT_PERCENT = 30;

    // Verletzung: kostet jede Stunde Gesundheit, bis Medizin genommen wird
    static final int INJURY_DAMAGE = 1;

    // Begrenzte Beute: jeder erfolgreiche Fund leert den Ort, ueber Nacht kommt 1 Fund nach
    static final int LOOT_MAX = 2;

    // Tagesauftraege: Index = Tag - 1. Abgabe bis 18:00 am jeweiligen Ort.
    static final int TASK_DEADLINE_HOUR = 18;
    static final int TASK_PENALTY_ENERGY = 15;
    static final String[] TASK_TEXTS = {
        "Frau Novak braucht 2 Wasser fuer die Katze.",
        "Der Losbudenbesitzer im Prater will 2 Nahrung.",
        "Die Apothekerin braucht 2 Wasser fuer Medikamente, die gekuehlt werden muessen.",
        "Dein Tutor an der FH braucht 1 Medizin.",
        "Der Schaffner am Westbahnhof will 2 Nahrung."
    };
    static final int[] TASK_LOCATIONS = {0, 1, 3, 4, 6};
    static final int[] TASK_SUPPLIES = {WATER, FOOD, WATER, MEDICINE, FOOD};
    static final int[] TASK_AMOUNTS = {2, 2, 2, 1, 2};
    static final int[] TASK_REWARD_SUPPLIES = {MEDICINE, WATER, MEDICINE, FOOD, WATER};
    static final int[] TASK_REWARD_AMOUNTS = {1, 3, 2, 3, 3};

    // Finale: Wer um 24:00 an Tag 5 nicht am Westbahnhof ist, wartet ohne Versorgung auf den Bus.
    static final int LATE_RESCUE_HOURS = 12;

    // Zusatzpunkte fuer die Abschlussstatistik
    static final int EVACUATION_BONUS = 30;
    static final int TASK_BONUS = 15;

    static final int HOME = 0;
    static final int WESTBAHNHOF = 6;
    static final String[] LOCATIONS = {
        "Wohnung", "Prater", "Supermarkt", "Apotheke",
        "FH Technikum Wien", "Donauinsel", "Westbahnhof"
    };
    static final String[] DESCRIPTIONS = {
        "Dein Unterschlupf. Rasten bringt hier 50 statt 35 Energie.",
        "Das Riesenrad steht. Zwischen Buden liegen vergessene Vorratskisten.",
        "Leere Regale, aber im Lager koennten noch Lebensmittel sein.",
        "Die Leuchtreklame ist aus. Hinter dem Tresen liegt vielleicht Medizin.",
        "Auch ohne WLAN gibt es hier noch einen Getraenkeautomaten.",
        "Viel Ruhe, wenig Betrieb. Suche nach abgepackten Vorraeten.",
        "Kein Zug faehrt. Reisende haben vielleicht etwas zurueckgelassen."
    };
    // Spalten: Nahrung, Wasser, Medizin. Jede Zeile ergibt 100 Prozent.
    static final int[][] FIND_WEIGHTS = {
        {40, 50, 10}, {50, 45, 5}, {65, 30, 5}, {10, 15, 75},
        {30, 60, 10}, {20, 75, 5}, {40, 40, 20}
    };
}
