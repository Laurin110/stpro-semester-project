public class GameState {
    int health = 100;
    int energy = 80;
    int hunger = 15;
    int thirst = 15;
    int elapsedHours = 0;
    int location = GameData.HOME;
    int[] supplies = {4, 5, 2};

    // Werte fuer die Abschlussstatistik
    int searchCount = 0;
    int successfulSearches = 0;
    int eventCount = 0;
    int[] collected = new int[3];
    int[] used = new int[3];
    boolean[] visited = {true, false, false, false, false, false, false};
}
