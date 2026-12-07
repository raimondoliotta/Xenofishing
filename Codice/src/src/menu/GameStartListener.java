package menu;

import intro.IntroListener;

/**
 * Observer dell'intro: quando finisce passa alla schermata di gioco.
 * Per ora il gioco non esiste e viene mostrata una schermata segnaposto.
 */
public class GameStartListener implements IntroListener {

    private final MainMenu menu;

    public GameStartListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void onIntroFinished() {
        menu.showPlaceholder();
    }
}
