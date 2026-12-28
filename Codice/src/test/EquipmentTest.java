package test;

import facade.GameFacade;
import java.io.UncheckedIOException;
import junit.framework.TestCase;
import partita.Bait;
import partita.Game;
import partita.GameMemento;
import partita.Rod;

/** Story #19: canna ed esca equipaggiate, possesso e salvataggio. */
public class EquipmentTest extends TestCase {

    private GameFacade facade;
    private FailingStorage storage;
    private Game game;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new FailingStorage();
        facade.setStorage(storage);
        game = facade.newGame();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private void ownCobalto() {
        game.getInventory().setRod(Rod.CANNA_COBALTO.getIndex(), true);
        game.getInventory().setBait(Bait.ESCA_COBALTO.getIndex(), true);
    }

    public void testCannotEquipUnownedRodOrBait() {
        try {
            facade.equipRod(Rod.CANNA_ABISSALE);
            fail("Canna non posseduta");
        } catch (IllegalArgumentException expected) { }
        try {
            facade.equipBait(Bait.ESCA_ABISSALE);
            fail("Esca non posseduta");
        } catch (IllegalArgumentException expected) { }
        assertEquals(Rod.CANNA_BASE, game.getEquippedRod());
        assertEquals(Bait.NESSUNA, game.getEquippedBait());
    }

    public void testEquippedItemsSavedOnContinue() {
        ownCobalto();
        facade.equipRod(Rod.CANNA_COBALTO);
        facade.equipBait(Bait.ESCA_COBALTO);
        Game loaded = facade.continueGame();
        assertNotSame(game, loaded);
        assertEquals(Rod.CANNA_COBALTO, loaded.getEquippedRod());
        assertEquals(Bait.ESCA_COBALTO, loaded.getEquippedBait());
        assertEquals("Canna di Cobalto", facade.openHud().getRodLabel());
    }

    public void testNextItemSkipsUnowned() {
        assertFalse(facade.canChangeRod());
        assertFalse(facade.canChangeBait());
        ownCobalto();
        assertEquals(Rod.CANNA_COBALTO, facade.nextRod());
        assertEquals(Bait.ESCA_COBALTO, facade.nextBait());
        facade.equipBait(Bait.ESCA_COBALTO);
        assertEquals(Bait.NESSUNA, facade.nextBait());
    }

    public void testOldSaveUsesStarterEquipment() {
        storage.write(new GameMemento("zone=PALAFITTA;level=0;rods=1,0,0,0,0;baits=0,1,0,0,0;fishdex="));
        Game loaded = facade.continueGame();
        assertEquals(Rod.CANNA_BASE, loaded.getEquippedRod());
        assertEquals(Bait.NESSUNA, loaded.getEquippedBait());
        assertTrue(loaded.getInventory().hasBait(1));
    }

    public void testFailedSaveKeepsPreviousEquipment() {
        ownCobalto();
        storage.failAfter(0);
        try {
            facade.equipBait(Bait.ESCA_COBALTO);
            fail("L'errore di salvataggio va segnalato");
        } catch (UncheckedIOException expected) { }
        assertEquals(Bait.NESSUNA, game.getEquippedBait());
    }
}
