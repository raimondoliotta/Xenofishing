package menu;

/** Click su "Comandi": mostra l'elenco dei comandi. */
public class KeybindingsListener implements ButtonListener {

    private final MainMenu menu;

    public KeybindingsListener(MainMenu menu) {
        this.menu = menu;
    }

    @Override
    public void update(Button source) {
        menu.showKeybindings();
    }
}
