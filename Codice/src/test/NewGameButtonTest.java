package test;

import facade.GameFacade;
import junit.framework.TestCase;
import menu.Button;
import menu.MainMenu;
import partita.GameMemento;

public class NewGameButtonTest extends TestCase {

    private MainMenu menu;
    private MemoryStorage storage;
    private boolean confirmAsked;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        storage = new MemoryStorage();
        GameFacade.getInstance().setStorage(storage);
        confirmAsked = false;
        menu = new MainMenu() {
            @Override
            public boolean showOverwriteConfirm() {
                confirmAsked = true;
                return false; // l'utente rifiuta di sovrascrivere
            }
        };
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testMainMenuHasNewGameButton() {
        assertNotNull(menu.getNewGameButton());
    }

    public void testButtonLabelIsNewGame() {
        assertEquals("Nuova partita", menu.getNewGameButton().getLabel());
    }

    public void testClickNotifiesListener() {
        final Button[] notified = new Button[1];
        Button button = menu.getNewGameButton();
        button.subscribe(source -> notified[0] = source);
        button.click();
        assertSame(button, notified[0]);
    }

    public void testClickAsksConfirmIfSaveExists() {
        GameFacade.getInstance().newGame();
        GameMemento before = storage.read();

        menu.getNewGameButton().click();

        assertTrue(confirmAsked);
        assertSame("rifiutando la conferma il salvataggio non cambia", before, storage.read());
    }
}
