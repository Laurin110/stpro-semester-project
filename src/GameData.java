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
    static final int THIRST_PER_HOUR = 4;
    static final int CRITICAL_LEVEL = 80;
    static final int WARNING_LEVEL = 65;
    static final int HUNGER_DAMAGE = 2;
    static final int THIRST_DAMAGE = 3;

    // Kosten und Wirkung der Aktionen
    static final int SEARCH_HOURS = 2;
    static final int SEARCH_ENERGY = 12;
    static final int SEARCH_SUCCESS_PERCENT = 70;
    static final int TRAVEL_HOURS = 1;
    static final int TRAVEL_ENERGY = 8;
    static final int FOOD_EFFECT = 35;
    static final int WATER_EFFECT = 45;
    static final int MEDICINE_EFFECT = 30;
    static final int REST_HOURS = 4;
    static final int REST_GAIN_HOME = 50;
    static final int REST_GAIN_OUTSIDE = 35;
    static final int EVENT_PERCENT = 25;

    static final int HOME = 0;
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
