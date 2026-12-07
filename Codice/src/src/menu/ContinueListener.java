package menu;

import facade.GameFacade;

/** Click su "Continua": carica l'ultimo salvataggio. */
public class ContinueListener implements ButtonListener {

    private final MainMenu menu;

    public ContinueListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void update(Button source) {
        if (GameFacade.getInstance().continueGame() != null) {
            menu.showPlaceholder();
        }
        menu.refresh();
    }
}
