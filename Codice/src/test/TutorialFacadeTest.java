package test;

import facade.GameFacade;
import partita.GameMemento;
import junit.framework.TestCase;

public class TutorialFacadeTest extends TestCase {
    private GameFacade facade;
    private MemoryStorage storage;

    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        facade.setStorage(storage);
    }

    protected void tearDown() { GameFacade.resetInstance(); }

    public void testNewGameShowsTutorial() {
        facade.newGame();
        assertTrue(facade.shouldShowTutorial());
    }

    public void testContinueResumesUnfinishedTutorial() {
        facade.newGame();
        facade.continueGame();
        assertTrue(facade.shouldShowTutorial());
    }

    public void testCompleteTutorialIsSaved() {
        facade.newGame();
        facade.completeTutorial();
        partita.Game saved = new partita.Game();
        saved.restore(storage.read());
        assertTrue(saved.isTutorialCompleted());
    }

    public void testContinueDoesNotShowTutorialAgain() {
        facade.newGame();
        facade.completeTutorial();
        facade.continueGame();
        assertFalse(facade.shouldShowTutorial());
        facade.newGame();
        assertTrue(facade.shouldShowTutorial());
    }

    public void testLegacySave() {
        storage.write(new GameMemento("zone=PALAFITTA;level=0"));
        facade.continueGame();
        assertFalse(facade.shouldShowTutorial());
    }
}
