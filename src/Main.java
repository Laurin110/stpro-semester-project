import java.util.Random;

public class Main {
    static final Random random = new Random();

    public static void main(String[] args) {
        ConsoleUi.showIntroduction();
        if (ConsoleUi.readChoice(0, 1) != 1) {
            System.out.println("Bis zum naechsten Blackout!");
            return;
        }
        GameState state = new GameState();
        GameActions.startNewDay(state);
        boolean playing = true;
        while (playing && !ConsoleUi.inputClosed
                && state.health > 0 && state.elapsedHours < GameData.TOTAL_HOURS) {
            ConsoleUi.showLocation(state);
            ConsoleUi.showStatus(state);
            ConsoleUi.showMenu(GameActions.restGain(state));
            int choice = ConsoleUi.readChoice(0, 9);
            boolean eventPossible = false;
            switch (choice) {
                case 1:
                    eventPossible = GameActions.search(state, random);
                    break;
                case 2:
                    eventPossible = GameActions.travel(state);
                    break;
                case 3:
                case 4:
                case 5:
                    GameActions.consume(state, choice - 3); // 3 Nahrung, 4 Wasser, 5 Medizin
                    break;
                case 6:
                    GameActions.rest(state);
                    eventPossible = true;
                    break;
                case 7:
                    ConsoleUi.showInventory(state);
                    break;
                case 8:
                    ConsoleUi.showRules();
                    break;
                case 9:
                    GameActions.deliverTask(state);
                    break;
                case 0:
                    playing = false;
                    break;
                default:
                    playing = false;
            }
            if (!ConsoleUi.inputClosed && state.health > 0 && state.elapsedHours < GameData.TOTAL_HOURS
                    && eventPossible && random.nextInt(100) < GameData.EVENT_PERCENT) {
                GameEvents.triggerRandomEvent(state, random);
            }
        }
        if (state.health > 0 && state.elapsedHours == GameData.TOTAL_HOURS) {
            GameActions.finishRescue(state);
        }
        ConsoleUi.showEnding(state);
    }
}
