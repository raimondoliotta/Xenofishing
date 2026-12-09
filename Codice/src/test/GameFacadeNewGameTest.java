package test;

import facade.GameFacade;
import junit.framework.TestCase;
import partita.Game;

public class GameFacadeNewGameTest extends TestCase {

    private GameFacade facade;
    private MemoryStorage storage;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        facade.setStorage(storage);
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testGetInstanceReturnsSameObject() {
        assertSame(facade, GameFacade.getInstance());
    }

    public void testNewGameReturnsNotNullGame() {
        assertNotNull(facade.newGame());
    }

    public void testNewGameSetsCurrentGame() {
        Game game = facade.newGame();
        assertSame(game, facade.getCurrentGame());
    }

    public void testNewGameWritesSave() {
        facade.newGame();
        assertTrue(storage.exists());
        assertNotNull(storage.read());
    }

    public void testHasExistingSaveFalseOnFirstRun() {
        assertFalse(facade.hasExistingSave());
    }

    public void testHasExistingSaveTrueAfterNewGame() {
        facade.newGame();
        assertTrue(facade.hasExistingSave());
    }
}
