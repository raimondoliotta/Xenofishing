package test;

import facade.GameFacade;
import junit.framework.TestCase;
import menu.MainMenu;
import partita.Game;

public class ExitButtonTest extends TestCase {

    private MainMenu menu;
    private GameFacade facade;
    private MemoryStorage storage;
    private FakeExitHandler exitHandler;

    private boolean confirmAsked;
    private boolean confirmAnswer;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        exitHandler = new FakeExitHandler();
        facade.setStorage(storage);
        facade.setExitHandler(exitHandler);
        confirmAsked = false;
        confirmAnswer = true;
        menu = new MainMenu() {
            @Override
            public boolean showExitConfirm() {
                confirmAsked = true;
                return confirmAnswer;
            }
        };
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testMainMenuHasExitButton() {
        assertNotNull(menu.getExitButton());
    }

    public void testButtonLabelIsExit() {
        assertEquals("Esci", menu.getExitButton().getLabel());
    }

    public void testClickAsksExitConfirm() {
        confirmAnswer = false;
        menu.getExitButton().click();
        assertTrue(confirmAsked);
        assertFalse("rifiutando la conferma il gioco non si chiude", exitHandler.wasCalled());
    }

    public void testExitDoesNotSave() {
        Game game = facade.newGame();
        game.setLevel(3);

        menu.getExitButton().click();

        Game saved = new Game();
        saved.restore(storage.read());
        assertEquals("Esci non deve sovrascrivere il salvataggio", 0, saved.getLevel());
    }

    public void testExitCallsExitHandler() {
        menu.getExitButton().click();
        assertTrue(exitHandler.wasCalled());
    }
}
