package menu;

import facade.GameFacade;
import finale.Ending;

/** Click su Capitan Venny alla Palafitta: con il Fishdex completo avvia il finale (US-17). */
public class VennyListener implements ButtonListener {

    private final MainMenu menu;

    public VennyListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void update(Button source) {
        Ending ending = GameFacade.getInstance().startEnding(new EndingFinishedListener(menu));
        if (ending != null) {
            menu.showEnding(ending);
        }
    }
}
