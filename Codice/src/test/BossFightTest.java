package test;

import fishing.BossDifficulty;
import fishing.CastQuality;
import fishing.FishingDifficulty;
import fishing.FishingMinigame;
import fishing.FishingResult;
import fishing.FishingSession;
import fishing.SeaEventGenerator;
import fishing.SpeciesSelector;
import fishing.ZoneDifficulty;
import java.util.Random;
import junit.framework.TestCase;
import partita.Boss;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #14: la sfida contro il boss usa il minigioco della US-08 con regole piu' dure. */
public class BossFightTest extends TestCase {

    private static final Zone ZONE = Zone.FOSSA_DELLE_NEBBIE;
    private static final Boss BOSS = Boss.forZone(ZONE);

    private final FakeGameClock clock = new FakeGameClock();
    private final FakeCatchListener listener = new FakeCatchListener();
    private boolean lured = true;
    private FishingMinigame game;

    @Override
    protected void setUp() {
        game = minigame(ZONE, SeaEventGenerator.alwaysCalm());
    }

    private FishingMinigame minigame(Zone zone, SeaEventGenerator events) {
        FishingSession session = new FishingSession(zone);
        session.subscribe(listener);
        return new FishingMinigame(session, clock, events, ZoneDifficulty.forZone(zone),
                new SpeciesSelector(zone, new Random(7), () -> lured));
    }

    private void bite() {
        game.cast(0);
        game.pull();
        game.frame();
        assertTrue(game.isStriking());
    }

    /** Porta la linea sul verde, o fuori, e tira. */
    static void strike(FishingMinigame game, FakeGameClock clock, boolean hit) {
        for (int i = 0; i < 2000; i++) {
            clock.advance(1);
            game.frame();
            int offset = game.markerPosition() - game.targetStart();
            if (hit == (offset >= 0 && offset < game.targetWidth())) {
                game.pull();
                return;
            }
        }
        fail("La linea non ha attraversato la barra");
    }

    private void strike(boolean hit) {
        strike(game, clock, hit);
    }

    public void testLuredBossAlwaysBites() {
        for (int i = 0; i < 20; i++) {
            game.cast(0);
            assertEquals(BOSS.getDisplayName(), game.species());
            assertSame(BOSS, game.boss().orElseThrow());
            game.pull();
            game.pull(); // Tiro anticipato: il boss scappa e si puo' riprovare.
            assertEquals(FishingResult.TOO_EARLY, game.result().orElseThrow());
        }
        assertTrue(listener.getReceived().isEmpty());
    }

    public void testWithoutLureOnlyZoneSpeciesBite() {
        lured = false;
        for (int i = 0; i < 40; i++) {
            game.cast(0);
            assertTrue(SpeciesCatalog.forZone(ZONE).contains(game.species()));
            assertTrue(game.boss().isEmpty());
            game.pull();
            game.pull();
        }
    }

    public void testBossIsHarderThanItsZone() {
        for (Zone zone : FishingFixtures.ZONES) {
            FishingDifficulty fish = ZoneDifficulty.forZone(zone);
            FishingDifficulty boss = new BossDifficulty(fish);
            assertTrue(boss.strikeSweepMs() < fish.strikeSweepMs());
            assertTrue(boss.requiredHits() > fish.requiredHits());
            // Tre errori fanno scappare sia i pesci normali sia il boss.
            assertEquals(fish.maxAttempts() - fish.requiredHits(), boss.maxAttempts() - boss.requiredHits());
            for (CastQuality quality : CastQuality.values()) {
                assertTrue(boss.targetWidth(quality) < fish.targetWidth(quality));
            }
        }
    }

    /** Anche con il lancio peggiore e la marea il verde esiste e finisce su pixel esatti. */
    public void testTargetIsAlwaysReachable() {
        for (Zone zone : FishingFixtures.ZONES) {
            for (int roll : new int[]{99, 0, 20}) {
                game = minigame(zone, new SeaEventGenerator(() -> roll));
                bite();
                assertTrue(game.targetWidth() >= 15);
                assertEquals(0, game.targetWidth() % 3);
                for (int i = 0; i < 5; i++) strike(true);
                assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
            }
        }
    }

    public void testBossNeedsFiveHits() {
        bite();
        strike(false);
        strike(false);
        for (int hit = 1; hit <= 4; hit++) {
            strike(true);
            assertEquals(hit, game.hits());
            assertTrue(game.isStriking());
        }
        assertTrue(listener.getReceived().isEmpty());
        strike(true);
        assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
        assertEquals(1, listener.getReceived().size());
        assertEquals(BOSS.getDisplayName(), listener.getReceived().get(0).getSpecies());
        assertEquals(ZONE, listener.getReceived().get(0).getZone());
    }

    public void testThirdMissLetsTheBossEscape() {
        bite();
        for (int i = 0; i < 4; i++) strike(true);
        strike(false);
        strike(false);
        assertTrue(game.isStriking());
        strike(false);
        assertEquals(FishingResult.MISSED, game.result().orElseThrow());
        assertTrue(listener.getReceived().isEmpty());
        assertTrue("si puo' rilanciare subito", game.canCast());
    }

    /** L'esca conta al momento del lancio, come gli eventi del mare. */
    public void testLureIsReadOnlyAtCast() {
        bite();
        lured = false;
        assertSame(BOSS, game.boss().orElseThrow());
        assertEquals(7, game.maxAttempts());
        for (int i = 0; i < 5; i++) strike(true);
        assertEquals(BOSS.getDisplayName(), listener.getReceived().get(0).getSpecies());
        game.dismissCatch();
        assertTrue(game.boss().isEmpty());
        bite();
        assertTrue(game.boss().isEmpty());
        assertEquals(3, game.requiredHits());
        assertEquals(5, game.maxAttempts());
        assertEquals(640L, game.strikeSweepMs());
        for (int i = 0; i < 3; i++) strike(true);
        assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
    }

    public void testBossOfAnotherZoneIsRejected() {
        try {
            game.cast(Boss.forZone(Zone.GRANDE_GOLA_BLU).getDisplayName(), 0);
            fail("Boss di un'altra zona");
        } catch (IllegalArgumentException expected) { }
        assertTrue(game.canCast());
    }
}
