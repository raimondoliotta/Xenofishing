package menu;

/** Click su "Menu principale" nel menu di pausa: torna al menu iniziale, il salvataggio resta. */
public class BackToMenuListener implements ButtonListener {

    private final PauseMenu pauseMenu;

    public BackToMenuListener(PauseMenu pauseMenu) {
        this.pauseMenu = pauseMenu;
    }

    @Override
    public void update(Button source) {
        pauseMenu.goToMainMenu();
    }
}
