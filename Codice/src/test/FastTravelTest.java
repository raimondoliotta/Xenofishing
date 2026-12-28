package test;

import facade.GameFacade;
import fishing.FishingMinigame;
import fishing.NewSpeciesNotifier;
import fishing.SeaEventGenerator;
import java.util.Optional;
import junit.framework.TestCase;
import partita.Fishdex;
import partita.Game;
import partita.Inventory;
import partita.SpeciesCatalog;
import partita.Zone;
import travel.TravelMap;

public class FastTravelTest extends TestCase {
    private final FakeGameClock clock = new FakeGameClock();
    private final NewSpeciesNotifier notifier = new NewSpeciesNotifier();
    private final SeaEventGenerator events = SeaEventGenerator.alwaysCalm();
    private GameFacade facade;
    private Game game;
    private FishingMinigame first;

    @Override protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        game = facade.newGame();
        facade.giveFishdex();
        game.setLevel(3);
        first = facade.openMinigame(clock, notifier, events);
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private Optional<FishingMinigame> move(Zone target) {
        return facade.tryTravel(target, clock, notifier, events);
    }

    public void testReturnKeepsFishdex() {
        Fishdex dex = game.getFishdex();
        Inventory inventory = game.getInventory();
        inventory.setRod(2, true);
        inventory.setBait(1, true);
        facade.registerCatch("Pesce lanterna");
        facade.openTravelMap();
        FishingMinigame last = move(Zone.GRANDE_GOLA_BLU).orElseThrow();
        assertNotSame(first, last);
        assertTrue(last.canCast());
        assertEquals(520L, last.strikeSweepMs());
        assertSame(game, facade.getCurrentGame());
        assertEquals(Zone.GRANDE_GOLA_BLU, game.getZone());
        last.cast(100);
        assertTrue(SpeciesCatalog.forZone(Zone.GRANDE_GOLA_BLU).contains(last.species()));
        last.pull();
        last.pull(); // Tiro anticipato, ora si può ripartire.
        assertTrue(facade.openTravelMap().canTravel());
        FishingMinigame back = move(Zone.FOSSA_DELLE_NEBBIE).orElseThrow();
        assertEquals(640L, back.strikeSweepMs());
        assertTrue(back.canCast());
        assertSame(dex, game.getFishdex());
        assertTrue(dex.isCaught("Pesce lanterna"));
        assertSame(inventory, game.getInventory());
        assertTrue(inventory.hasRod(2));
        assertTrue(inventory.hasBait(1));
        assertEquals(3, game.getLevel());
        assertEquals(Zone.FOSSA_DELLE_NEBBIE, game.getZone());
    }

    public void testLockedZoneRejected() {
        game.setLevel(0);
        assertTrue(move(Zone.BARRIERA_DI_COBALTO).isEmpty());
        TravelMap map = facade.openTravelMap();
        for (Zone invalid : new Zone[]{null, Zone.PALAFITTA, Zone.FOSSA_DELLE_NEBBIE, Zone.BARRIERA_DI_COBALTO}) {
            assertTrue(move(invalid).isEmpty());
            assertSame(map, facade.openTravelMap());
            assertEquals(Zone.FOSSA_DELLE_NEBBIE, game.getZone());
            assertTrue(first.isPaused());
        }
        facade.closeTravelMap();
        assertTrue(first.canCast());
    }

    public void testRevalidateBeforeTravel() {
        assertTrue(facade.openTravelMap().canSelect(Zone.OCEANO_FLUORESCENTE));
        game.setLevel(1);
        assertTrue(move(Zone.OCEANO_FLUORESCENTE).isEmpty());
        assertTrue(move(Zone.BARRIERA_DI_COBALTO).isPresent());
        assertTrue(move(Zone.FOSSA_DELLE_NEBBIE).isEmpty());
        assertEquals(Zone.BARRIERA_DI_COBALTO, game.getZone());
    }

    public void testOldSessionIgnored() {
        facade.openTravelMap();
        move(Zone.BARRIERA_DI_COBALTO).orElseThrow();
        // Anche una notifica tardiva valida nella vecchia zona deve essere ignorata.
        first.resume();
        catchFish(first, "Pesce lanterna");
        assertFalse(game.getFishdex().isCaught("Pesce lanterna"));
        assertEquals(Zone.BARRIERA_DI_COBALTO, game.getZone());
    }

    private void catchFish(FishingMinigame fishing, String species) {
        fishing.cast(species, 0);
        fishing.pull();
        fishing.frame();
        for (int hit = 0; hit < 3; hit++) {
            while (fishing.markerPosition() < fishing.targetStart()
                    || fishing.markerPosition() >= fishing.targetStart() + fishing.targetWidth()) {
                clock.advance(2);
                fishing.frame();
                assertTrue(fishing.isStriking());
            }
            fishing.pull();
        }
        assertTrue(fishing.isShowingCatch());
    }

    public void testCatchAfterTravelUsesDestinationAndSavesProgress() {
        facade.openTravelMap();
        FishingMinigame next = move(Zone.BARRIERA_DI_COBALTO).orElseThrow();
        catchFish(next, "Persico di cobalto");
        assertFalse(facade.openTravelMap().canTravel());
        assertTrue(move(Zone.FOSSA_DELLE_NEBBIE).isEmpty());
        facade.closeTravelMap();
        next.dismissCatch();
        assertTrue(facade.openTravelMap().canTravel());
        assertTrue(move(Zone.FOSSA_DELLE_NEBBIE).isPresent());
        Game saved = facade.continueGame();
        assertEquals(Zone.BARRIERA_DI_COBALTO, saved.getZone());
        assertTrue(saved.getFishdex().isCaught("Persico di cobalto"));
        assertEquals(3, saved.getLevel());
    }

    public void testNewSessionInvalidatesOpenMap() {
        facade.openTravelMap();
        FishingMinigame replacement = facade.openMinigame(clock, notifier, events);
        assertTrue(move(Zone.GRANDE_GOLA_BLU).isEmpty());
        assertTrue(replacement.canCast());
    }

    public void testDockRequiresActiveMapAndInvalidatesFishingSession() {
        assertFalse(facade.tryDock());
        assertTrue(facade.openTravelMap().canSelect(Zone.PALAFITTA));
        assertTrue(facade.tryDock());
        assertFalse(facade.tryDock());
        first.resume();
        catchFish(first, "Pesce lanterna");
        assertFalse(game.getFishdex().isCaught("Pesce lanterna"));
        assertEquals(Zone.PALAFITTA, game.getZone());
        TravelMap map = facade.openTravelMap();
        assertFalse(map.canSelect(Zone.PALAFITTA));
        assertEquals(4, map.stops().size());
        assertFalse(facade.tryDock());
        assertTrue(move(Zone.OCEANO_FLUORESCENTE).isPresent());
        assertNull(facade.getDockedFrom());
    }

    public void testReloadDiscardsDockAndOpenMap() {
        facade.openTravelMap();
        assertTrue(facade.tryDock());
        facade.openTravelMap();
        facade.continueGame();
        assertNull(facade.getDockedFrom());
        assertFalse(facade.isPaused());
        assertTrue(move(Zone.OCEANO_FLUORESCENTE).isEmpty());
        assertTrue(facade.openMinigame(clock, notifier).canCast());
    }
}
