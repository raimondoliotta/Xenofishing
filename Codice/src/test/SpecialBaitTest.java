package test;

import facade.GameFacade;
import fishing.FishingSession;
import fishing.NewSpeciesNotifier;
import java.io.UncheckedIOException;
import java.util.List;
import junit.framework.TestCase;
import partita.Bait;
import partita.GameMemento;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #13: l'esca speciale arriva quando la zona e' completa. */
public class SpecialBaitTest extends TestCase {

    private static final Zone ZONE = Zone.FOSSA_DELLE_NEBBIE;
    private static final List<String> SPECIES = SpeciesCatalog.forZone(ZONE);

    private GameFacade facade;
    private FailingStorage storage;
    private NewSpeciesNotifier notifier;
    private FishingSession session;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new FailingStorage();
        facade.setStorage(storage);
        facade.newGame();
        facade.giveFishdex();
        notifier = new NewSpeciesNotifier();
        session = facade.startFishing(ZONE, notifier);
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private boolean hasBait(Zone zone) {
        return facade.getCurrentGame().getInventory().hasBait(Bait.forZone(zone).getIndex());
    }

    private void catchAllButLast() {
        for (String species : SPECIES.subList(0, SPECIES.size() - 1)) session.catchFish(species);
    }

    private void catchLast() {
        session.catchFish(SPECIES.get(SPECIES.size() - 1));
    }

    public void testIncompleteZoneGivesNoBait() {
        catchAllButLast();
        assertFalse(hasBait(ZONE));
        assertEquals("", notifier.getBaitMessage());
    }

    public void testLastSpeciesGivesZoneBait() {
        catchAllButLast();
        catchLast();
        assertTrue(hasBait(ZONE));
    }

    public void testOtherZonesBaitsAreNotGiven() {
        catchAllButLast();
        catchLast();
        for (Zone zone : FishingFixtures.ZONES) assertEquals(zone == ZONE, hasBait(zone));
    }

    public void testBaitIsGivenOnlyOnce() {
        catchAllButLast();
        catchLast();
        notifier.clear();
        catchLast();
        assertEquals("", notifier.getBaitMessage());
        assertFalse(facade.giveSpecialBait(ZONE));
        assertFalse(facade.giveSpecialBait(Zone.PALAFITTA));
    }

    public void testMessageAppearsWhenBaitIsReceived() {
        catchAllButLast();
        catchLast();
        assertTrue(notifier.getBaitMessage().contains("Esca delle nebbie"));
        assertTrue("resta anche l'annuncio della specie",
                notifier.getLastMessage().contains(SPECIES.get(SPECIES.size() - 1)));
    }

    public void testBaitIsSavedOnContinue() {
        catchAllButLast();
        catchLast();
        assertTrue(storage.read().getState().contains("baits=1,0,0,0,0"));
        facade.continueGame();
        assertTrue(hasBait(ZONE));
    }

    public void testOldSaveWithCompleteZoneGetsBait() {
        storage.write(new GameMemento("zone=FOSSA_DELLE_NEBBIE;level=0;rods=1,0,0,0,0;baits=0,0,0,0,0;fishdex="
                + String.join(":1|", SPECIES) + ":1"));
        facade.continueGame();
        assertTrue(hasBait(ZONE));
        assertFalse(hasBait(Zone.BARRIERA_DI_COBALTO));
    }

    public void testFailedSaveDoesNotGiveBait() {
        catchAllButLast();
        storage.failAfter(1); // La specie si salva, l'esca no.
        try {
            catchLast();
            fail("L'errore di salvataggio va segnalato");
        } catch (UncheckedIOException expected) { }
        assertFalse(hasBait(ZONE));
        assertEquals("", notifier.getBaitMessage());
        storage.repair();
        catchLast(); // Alla cattura successiva l'esca arriva.
        assertTrue(hasBait(ZONE));
    }
}
