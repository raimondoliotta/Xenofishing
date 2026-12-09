package menu;

import facade.GameFacade;

/** Click su "Esci": chiede conferma e chiude. */
public class ExitListener implements ButtonListener {

    private final MainMenu menu;

    public ExitListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void update(Button source) {
        if (menu.showExitConfirm()) {
            GameFacade.getInstance().exitGame();
        }
    }
}
