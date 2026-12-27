package test;

import fishing.CastQuality;
import fishing.FishingDifficulty;
import fishing.FishingMinigame;
import fishing.SeaEventGenerator;
import fishing.ZoneDifficulty;
import junit.framework.TestCase;
import partita.Zone;

public class ZoneDifficultyTest extends TestCase {
    public void testFirstZoneUnchanged() {
        FishingDifficulty base = ZoneDifficulty.forZone(Zone.FOSSA_DELLE_NEBBIE);
        assertEquals(640L, base.strikeSweepMs());
        for (CastQuality q : CastQuality.values()) assertEquals(q.targetWidth(), base.targetWidth(q));
        try {
            ZoneDifficulty.forZone(Zone.PALAFITTA);
            fail("La Palafitta non deve avere un profilo di pesca");
        } catch (IllegalArgumentException expected) { }
    }

    public void testProgressionByZone() {
        long[] times = {640, 600, 560, 520};
        int[] widths = {78, 75, 72, 69};
        for (int i = 0; i < FishingFixtures.ZONES.length; i++) {
            FishingDifficulty profile = ZoneDifficulty.forZone(FishingFixtures.ZONES[i]);
            assertEquals(times[i], profile.strikeSweepMs());
            assertEquals(widths[i], profile.targetWidth(CastQuality.BUONO));
        }
    }

    public void testBetterCastIsEasier() {
        for (Zone z : FishingFixtures.ZONES) {
            FishingDifficulty profile = ZoneDifficulty.forZone(z);
            assertTrue(profile.targetWidth(CastQuality.SCARSO) < profile.targetWidth(CastQuality.BUONO));
            assertTrue(profile.targetWidth(CastQuality.BUONO) < profile.targetWidth(CastQuality.OTTIMO));
        }
    }

    public void testEventsApplyOnce() {
        // Mare calmo, marea, tempesta. Ogni combinazione parte da una sessione nuova.
        for (int roll : new int[]{99, 0, 20}) {
            for (int cast : new int[]{0, 500, 900}) {
                int i = 0;
                for (Zone z : FishingFixtures.ZONES) {
                    FakeGameClock clock = new FakeGameClock();
                    FishingMinigame game = new FishingMinigame(FishingFixtures.session(z), clock,
                            new SeaEventGenerator(() -> roll));
                    game.cast(1000);
                    clock.advance(cast);
                    game.frame();
                    game.pull();
                    clock.advance(roll == 0 ? 500 : roll == 20 ? 1500 : 1000);
                    game.frame();
                    assertTrue(game.isStriking());
                    long sweep = 640 - 40 * i;
                    if (roll == 20) sweep = sweep * 3 / 4;
                    int width = (cast == 0 ? 54 : cast == 500 ? 78 : 102) - 3 * i - (roll == 0 ? 18 : 0);
                    assertEquals(width, game.targetWidth());
                    assertEquals(sweep, game.strikeSweepMs());
                    assertEquals(3200L, game.remainingMs());
                    clock.advance(sweep / 2);
                    game.frame();
                    assertEquals(150, game.markerPosition());
                    clock.advance(sweep / 2);
                    game.frame();
                    assertEquals(299, game.markerPosition());
                    assertEquals(width, game.targetWidth());
                    i++;
                }
            }
        }
    }
}
