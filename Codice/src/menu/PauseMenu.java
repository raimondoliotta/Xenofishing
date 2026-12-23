package menu;

import facade.GameFacade;

/**
 * Menu di pausa (US-18). Come MainMenu non dipende da Swing: i pulsanti sono Button
 * (Publisher dell'Observer) e la pausa vera passa dalla GameFacade. La schermata
 * la mostra il MainMenu, cosi' si puo' testare senza aprire finestre.
 * Il pulsante Fishdex porta al Fishdex della pesca (US-06), lo stesso del tasto F.
 */
public class PauseMenu {

    public static final String PAUSE_LABEL = "Pausa";
    public static final String CONTINUE_LABEL = MainMenu.CONTINUE_LABEL;
    public static final String FISHDEX_LABEL = "Fishdex";
    public static final String KEYBINDINGS_LABEL = MainMenu.KEYBINDINGS_LABEL;
    public static final String MAIN_MENU_LABEL = "Menu principale";
    public static final String EXIT_LABEL = MainMenu.EXIT_LABEL;

    /** Pulsante fisso: la targhetta "P PAUSA" in alto a destra e i tasti P ed Esc. */
    private final Button pauseButton = new Button(PAUSE_LABEL);
    private final Button continueButton = new Button(CONTINUE_LABEL);
    private final Button fishdexButton = new Button(FISHDEX_LABEL);
    private final Button keybindingsButton = new Button(KEYBINDINGS_LABEL);
    private final Button mainMenuButton = new Button(MAIN_MENU_LABEL);
    private final Button exitButton = new Button(EXIT_LABEL);

    /** Chi mostra le schermate; null senza menu principale (SoloPesca, test della pesca). */
    private final MainMenu menu;
    private boolean open;
    private boolean keyHeld;

    /**
     * Menu senza menu principale: funzionano solo Pausa e Continua,
     * e la pesca mostra la scritta "IN PAUSA" come prima.
     */
    public PauseMenu() {
        this(null);
    }

    public PauseMenu(MainMenu menu) {
        this.menu = menu;
        pauseButton.subscribe(new PauseListener(this));
        continueButton.subscribe(new ResumeListener(this));
        if (menu != null) {
            // Gli stessi listener dei pulsanti del menu principale.
            keybindingsButton.subscribe(new KeybindingsListener(menu));
            mainMenuButton.subscribe(new BackToMenuListener(this));
            exitButton.subscribe(new ExitListener(menu));
            fishdexButton.subscribe(new FishdexListener(this));
        }
    }

    /** Ferma la pesca e mostra la schermata di pausa. */
    public void open() {
        if (open) {
            return;
        }
        open = true;
        GameFacade.getInstance().pauseGame();
        if (menu != null) {
            menu.showPauseMenu();
        }
    }

    /** Toglie la schermata di pausa: la pesca riprende esattamente da dove era. */
    public void close() {
        if (!open) {
            return;
        }
        open = false;
        GameFacade.getInstance().resumeGame();
        if (menu != null) {
            menu.hidePauseMenu();
        }
    }

    /**
     * Torna al menu principale. La pesca lasciata resta ferma e il salvataggio non cambia:
     * "Continua" del menu principale la riprende dall'ultimo salvataggio.
     */
    public void goToMainMenu() {
        open = false;
        if (menu != null) {
            menu.showMainMenu();
        }
    }

    /**
     * Va al Fishdex della pesca, lo stesso che si apre con F. Prima si chiude la pausa (la pesca
     * torna sullo schermo), poi si apre il Fishdex: e' lui a tenere ferma la pesca finche' resta
     * aperto, e chiudendolo si torna a pescare. Prima che Capitan Venny lo consegni non fa nulla.
     */
    public void openFishdex() {
        if (!open || menu == null || !GameFacade.getInstance().hasFishdex()) {
            return;
        }
        close();
        menu.showFishdex();
    }

    public boolean isOpen() {
        return open;
    }

    /**
     * Tasto fisso (P o Esc) premuto: conta solo la prima pressione. Cosi' la ripetizione
     * automatica di un tasto tenuto giu' non apre e chiude il menu di continuo, e l'Esc che
     * chiude un popup (Comandi, conferma d'uscita) non fa ripartire la pesca: di quell'Esc
     * alla finestra arriva solo il rilascio.
     */
    public void keyPressed() {
        if (keyHeld) {
            return;
        }
        keyHeld = true;
        pauseButton.click();
    }

    /** Tasto fisso rilasciato. */
    public void keyReleased() {
        keyHeld = false;
    }

    public Button getPauseButton() {
        return pauseButton;
    }

    public Button getContinueButton() {
        return continueButton;
    }

    public Button getFishdexButton() {
        return fishdexButton;
    }

    public Button getKeybindingsButton() {
        return keybindingsButton;
    }

    public Button getMainMenuButton() {
        return mainMenuButton;
    }

    public Button getExitButton() {
        return exitButton;
    }
}
