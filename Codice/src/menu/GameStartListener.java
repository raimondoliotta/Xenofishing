package menu;

import intro.IntroListener;

/** Apre la pesca alla fine dei dialoghi. */
public class GameStartListener implements IntroListener {

    private final MainMenu menu;

    public GameStartListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void onIntroFinished() {
        menu.showFishing();
    }
}
