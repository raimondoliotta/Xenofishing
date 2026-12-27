package test;

import facade.GameFacade;
import fishing.CatchEvent;
import fishing.FishingMinigame;
import fishing.FishingSession;
import fishing.NewSpeciesNotifier;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import junit.framework.TestCase;
import partita.GameMemento;
import partita.Zone;

public class FishingCatchTest extends TestCase {
    private FishingSession session;
    private FakeCatchListener listener;
    private FishingMinigame game;
    private FakeGameClock clock;

    @Override protected void setUp() {
        GameFacade.resetInstance();
        clock = new FakeGameClock();
        session = FishingFixtures.session(Zone.BARRIERA_DI_COBALTO);
        listener = new FakeCatchListener();
        session.subscribe(listener);
        game = new FishingMinigame(session, clock);
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    private void catchOne() {
        game.cast(100);
        game.frame();
        game.pull();
        clock.advance(100);
        game.frame();
        int notices = listener.getReceived().size();
        long previous = 0;
        for (int n = 0; n < 3; n++) {
            long phase = (game.targetStart() + 15) * game.strikeSweepMs() / 300;
            clock.advance(2 * game.strikeSweepMs() - previous + phase);
            previous = phase;
            game.frame();
            game.pull();
            if (n < 2) {
                assertTrue(game.result().isEmpty());
                assertEquals(notices, listener.getReceived().size());
            }
        }
        assertEquals(3, game.hits());
    }

    public void testOneEventWithSpeciesAndZone() {
        session.subscribe(listener);
        catchOne();
        assertEquals(List.of(new CatchEvent(game.species(), Zone.BARRIERA_DI_COBALTO)), listener.getReceived());
        session.unsubscribe(listener);
        game.dismissCatch();
        catchOne();
        assertEquals(1, listener.getReceived().size());
    }

    public void testMissPublishesNothing() {
        game.cast(100);
        game.pull();
        game.pull(); // Prima del morso.
        game.cast(0);
        game.pull();
        game.frame();
        for (int n = 0; n < 3; n++) {
            game.frame();
            game.pull(); // Primo pixel, fuori dal verde.
        }
        assertTrue(game.canCast());
        game.cast(0);
        game.pull();
        game.frame();
        for (int n = 0; n < 3; n++) {
            clock.advance(FishingMinigame.WINDOW_MS);
            game.frame();
        }
        assertTrue(game.canCast());
        assertTrue(listener.getReceived().isEmpty());
    }

    public void testRepeatedPullIsIgnored() {
        session.subscribe(event -> game.pull());
        catchOne();
        game.pull();
        game.frame();
        assertTrue(game.isShowingCatch());
        game.dismissCatch();
        assertTrue(game.canCast());
        assertEquals(1, listener.getReceived().size());
    }

    public void testContinueRestoresFishAndZone() {
        GameFacade facade = GameFacade.getInstance();
        MemoryStorage storage = new MemoryStorage();
        facade.setStorage(storage);
        facade.newGame();
        List<String> notices = new ArrayList<>();
        FishingSession active = facade.startFishing(Zone.BARRIERA_DI_COBALTO, new NewSpeciesNotifier() {
            @Override public void showNewSpecies(String species) { notices.add(species); }
        });
        game = new FishingMinigame(active, clock);
        catchOne();
        String selected = game.species();
        active.catchFish(selected); // La stessa specie non produce un secondo avviso.
        assertEquals(List.of(selected), notices);
        assertTrue(facade.continueGame().getFishdex().isCaught(selected));
        assertEquals(Zone.BARRIERA_DI_COBALTO, facade.getCurrentGame().getZone());
        String missing = facade.getCurrentGame().getFishdex().getSection(Zone.BARRIERA_DI_COBALTO)
                .getMissingSpecies().get(0).getName();
        active.catchFish(missing);
        assertFalse(facade.getCurrentGame().getFishdex().isCaught(missing));
    }

    public void testFailedSaveAllowsRetry() {
        GameFacade facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        facade.setStorage(new MemoryStorage() {
            @Override public void write(GameMemento m) {
                throw new UncheckedIOException(new IOException("Errore di scrittura simulato"));
            }
        });
        try {
            facade.registerCatch("Persico");
            fail("Errore di scrittura atteso");
        } catch (UncheckedIOException expected) {
            assertFalse(facade.getCurrentGame().getFishdex().isCaught("Persico"));
        }
        facade.setStorage(new MemoryStorage());
        assertTrue(facade.registerCatch("Persico"));
    }
}
