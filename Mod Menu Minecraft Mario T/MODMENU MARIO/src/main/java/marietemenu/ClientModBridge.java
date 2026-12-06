package marietemenu;

public class ClientModBridge {
    private static Runnable openScreenAction = () -> {};

    public static void setOpenScreenAction(Runnable action) {
        openScreenAction = action;
    }

    public static void openPlayerSelectScreen() {
        openScreenAction.run();
    }
}