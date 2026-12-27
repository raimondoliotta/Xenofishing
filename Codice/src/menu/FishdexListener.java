package menu;

/** Click su "Fishdex" nel menu di pausa: chiude la pausa e apre il Fishdex della pesca. */
public class FishdexListener implements ButtonListener {

    private final PauseMenu pauseMenu;

    public FishdexListener(PauseMenu pauseMenu) {
        this.pauseMenu = pauseMenu;
    }

    @Override
    public void update(Button source) {
        pauseMenu.openFishdex();
    }
}
