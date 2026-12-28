package menu;

import finale.EndingListener;

/** Alla fine del finale si torna al menu principale. */
public class EndingFinishedListener implements EndingListener {

    private final MainMenu menu;

    public EndingFinishedListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void onEndingFinished() {
        menu.showMainMenu();
    }
}
