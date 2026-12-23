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
        GameFacade facade = GameFacade.getInstance();
        if (facade.continueGame() != null) {
            if (facade.hasFishdex()) {
                menu.showFishing();
            } else {
                // Gioco chiuso durante l'intro: Venny deve ancora consegnare il Fishdex.
                menu.showIntro(facade.resumeIntro(new GameStartListener(menu)));
            }
        }
        menu.refresh();
    }
}
