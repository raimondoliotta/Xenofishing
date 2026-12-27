package menu;

/** Click sul pulsante fisso "Pausa" (anche tasti P ed Esc): apre il menu di pausa, o lo chiude. */
public class PauseListener implements ButtonListener {

    private final PauseMenu pauseMenu;

    public PauseListener(PauseMenu pauseMenu) {
        this.pauseMenu = pauseMenu;
    }

    @Override
    public void update(Button source) {
        if (pauseMenu.isOpen()) {
            pauseMenu.close();
        } else {
            pauseMenu.open();
        }
    }
}
