package menu;

import facade.GameFacade;

/**
 * Click su "Nuova partita": chiede conferma se esiste gia' un salvataggio,
 * crea la partita e avvia l'intro.
 */
public class NewGameListener implements ButtonListener {

    private final MainMenu menu;

    public NewGameListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void update(Button source) {
        GameFacade facade = GameFacade.getInstance();
        if (facade.hasExistingSave() && !menu.showOverwriteConfirm()) {
            return;
        }
        facade.newGame();
        menu.refresh();
        menu.showIntro(facade.startIntro(new GameStartListener(menu)));
    }
}
