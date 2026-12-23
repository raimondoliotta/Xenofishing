package test;

import facade.GameFacade;
import fishing.FishingSession;
import fishing.NewSpeciesNotifier;
import junit.framework.TestCase;
import partita.Game;
import partita.Zone;

public class AutoRegisterFacadeTest extends TestCase {

    private static final String SPECIES = "Pesce lanterna";

    private GameFacade facade;
    private MemoryStorage storage;
    private NewSpeciesNotifier notifier;
    private FishingSession session;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new MemoryStorage();
        facade.setStorage(storage);
        facade.newGame();
        facade.giveFishdex();
        notifier = new NewSpeciesNotifier();
        session = facade.startFishing(Zone.FOSSA_DELLE_NEBBIE, notifier);
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    public void testCatchRegistersWithoutPlayerAction() {
        session.catchFish(SPECIES);
        assertTrue(facade.getCurrentGame().getFishdex().isCaught(SPECIES));
        assertTrue(facade.openFishdex().getRows().contains(SPECIES));
    }

    public void testNewSpeciesShowsMessage() {
        assertEquals("", notifier.getLastMessage());
        session.catchFish(SPECIES);
        assertEquals("Nuova specie!  " + SPECIES, notifier.getLastMessage());
    }

    public void testDuplicateCatchShowsNoMessage() {
        session.catchFish(SPECIES);
        notifier.clear();
        session.catchFish(SPECIES);
        assertEquals("", notifier.getLastMessage());
    }

    public void testRegistrationIsSaved() {
        session.catchFish(SPECIES);
        Game saved = new Game();
        saved.restore(storage.read());
        assertTrue(saved.getFishdex().isCaught(SPECIES));
    }

    public void testContinueKeepsRegisteredSpecies() {
        session.catchFish(SPECIES);
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(storage);
        facade.continueGame();
        assertTrue(facade.getCurrentGame().getFishdex().isCaught(SPECIES));
        notifier.clear();
        facade.startFishing(Zone.FOSSA_DELLE_NEBBIE, notifier).catchFish(SPECIES);
        assertEquals("dopo Continua non e' piu' una specie nuova", "", notifier.getLastMessage());
    }
}
