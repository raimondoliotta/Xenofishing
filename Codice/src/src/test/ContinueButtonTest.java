package test;

import facade.GameFacade;
import junit.framework.TestCase;
import menu.MainMenu;
import partita.Game;
import partita.Zone;

public class ContinueButtonTest extends TestCase {

    private MainMenu menu;
    private GameFacade facade;
    private MemoryStorage storage;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        facade.setStorage(storage);
        menu = new MainMenu();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    /** Scrive un salvataggio e riavvia la facade, come se il gioco venisse riaperto. */
    private void saveAndRestart(Game game) {
        storage.write(game.createMemento());
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(storage);
        menu = new MainMenu();
    }

    public void testMainMenuHasContinueButton() {
        assertNotNull(menu.getContinueButton());
    }

    public void testButtonLabelIsContinue() {
        assertEquals("Continua", menu.getContinueButton().getLabel());
    }

    public void testContinueDisabledWithoutSave() {
        assertFalse(menu.getContinueButton().isEnabled());
    }

    public void testContinueEnabledWithSave() {
        facade.newGame();
        menu.refresh();
        assertTrue(menu.getContinueButton().isEnabled());
    }

    public void testClickNotifiesContinueListener() {
        saveAndRestart(new Game());
        assertNull(facade.getCurrentGame());

        menu.getContinueButton().click();

        assertNotNull(facade.getCurrentGame());
    }

    public void testContinueGameRestoresLastSave() {
        Game game = new Game();
        game.setZone(Zone.GRANDE_GOLA_BLU);
        game.setLevel(7);
        game.getInventory().setRod(2, true);
        game.getFishdex().setCaught("Pesce lanterna", true);
        saveAndRestart(game);

        Game restored = facade.continueGame();

        assertEquals(Zone.GRANDE_GOLA_BLU, restored.getZone());
        assertEquals(7, restored.getLevel());
        assertTrue(restored.getInventory().hasRod(2));
        assertTrue(restored.getFishdex().isCaught("Pesce lanterna"));
        assertFalse(restored.getFishdex().isEmpty());
    }

    public void testContinueGameSetsCurrentGame() {
        saveAndRestart(new Game());
        Game game = facade.continueGame();
        assertSame(game, facade.getCurrentGame());
    }

    public void testContinueGameWithoutSaveReturnsNull() {
        assertNull(facade.continueGame());
        assertNull(facade.getCurrentGame());
    }
}
