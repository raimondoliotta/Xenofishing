package menu;

/** Click su "Continua" nel menu di pausa: la pesca riprende da dove era. */
public class ResumeListener implements ButtonListener {

    private final PauseMenu pauseMenu;

    public ResumeListener(PauseMenu pauseMenu) {
        this.pauseMenu = pauseMenu;
    }

    @Override
    public void update(Button source) {
        pauseMenu.close();
    }
}
