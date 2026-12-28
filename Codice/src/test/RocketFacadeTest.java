package test;

import facade.GameFacade;
import finale.Ending;
import finale.EndingSetting;
import finale.StoryEnding;
import fishing.NewSpeciesNotifier;
import java.io.UncheckedIOException;
import junit.framework.TestCase;
import partita.GameMemento;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #17: condizioni del finale e salvataggio del razzo. */
public class RocketFacadeTest extends TestCase {

    private GameFacade facade;
    private FailingStorage storage;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new FailingStorage();
        facade.setStorage(storage);
        facade.newGame();
        facade.giveFishdex();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private void completeFishdex() {
        for (Zone zone : FishingFixtures.ZONES) {
            for (String species : SpeciesCatalog.forZone(zone)) facade.registerCatch(species);
        }
    }

    private void dock() {
        facade.openMinigame(new FakeGameClock(), new NewSpeciesNotifier());
        facade.openTravelMap();
        assertTrue(facade.tryDock());
    }

    private Ending talkToVenny() {
        Ending ending = facade.startEnding(() -> { });
        for (int i = 0; i < StoryEnding.battuteVenny().size(); i++) ending.pressEnter();
        return ending;
    }

    public void testIncompleteFishdexCannotStartEnding() {
        dock();
        assertFalse(facade.canStartEnding());
        assertNull(facade.startEnding(() -> { }));
        facade.assembleRocket();
        assertFalse(facade.getCurrentGame().isRocketAssembled());
    }

    public void testEndingStartsOnlyAtPalafitta() {
        completeFishdex();
        facade.openMinigame(new FakeGameClock(), new NewSpeciesNotifier());
        assertFalse("in mare non c'e' Venny", facade.canStartEnding());
        facade.openTravelMap();
        assertTrue(facade.tryDock());
        assertTrue(facade.canStartEnding());
    }

    public void testDialogueEndAssemblesRocket() {
        completeFishdex();
        dock();
        Ending ending = facade.startEnding(() -> { });
        assertFalse(facade.getCurrentGame().isRocketAssembled());
        assertEquals(EndingSetting.PALAFITTA, ending.current().setting());
        assertEquals(EndingSetting.RAZZO, talkToVenny().current().setting());
        assertTrue(facade.getCurrentGame().isRocketAssembled());
    }

    public void testRocketIsSavedOnContinue() {
        completeFishdex();
        dock();
        talkToVenny();
        facade.continueGame();
        assertTrue(facade.getCurrentGame().isRocketAssembled());
        dock();
        assertEquals("si riprende dalla partenza", EndingSetting.SPAZIO,
                facade.startEnding(() -> { }).current().setting());
    }

    public void testOldSaveHasNoRocket() {
        storage.write(new GameMemento("zone=PALAFITTA;level=0;rods=1,0,0,0,0;baits=0,0,0,0,0;fishdex="));
        assertFalse(facade.continueGame().isRocketAssembled());
    }

    public void testFailedSaveDoesNotAssembleRocket() {
        completeFishdex();
        dock();
        storage.failAfter(0);
        Ending ending = facade.startEnding(() -> { });
        ending.pressEnter();
        ending.pressEnter();
        try {
            ending.pressEnter();
            fail("L'errore di salvataggio va segnalato");
        } catch (UncheckedIOException expected) { }
        assertFalse(facade.getCurrentGame().isRocketAssembled());
        assertEquals(EndingSetting.PALAFITTA, ending.current().setting());
        storage.repair();
        ending.pressEnter();
        assertTrue(facade.getCurrentGame().isRocketAssembled());
    }
}
