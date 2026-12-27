package test;

import fishing.CalmSea;
import fishing.FishingMinigame;
import fishing.FishingResult;
import fishing.FishingSession;
import fishing.SeaEvent;
import fishing.SeaEventGenerator;
import fishing.Storm;
import fishing.SuddenTide;
import junit.framework.TestCase;
import partita.Zone;

public class SeaEventMinigameTest extends TestCase {
    private static final int TIDE = 0;
    private static final int STORM = 20;
    private FakeGameClock clock;
    private FakePercent percent;
    private FishingMinigame minigame;

    @Override protected void setUp() {
        clock = new FakeGameClock();
        open(TIDE);
    }

    private void open(int number) {
        percent = new FakePercent(number);
<<<<<<< HEAD
        minigame = new FishingMinigame(FishingFixtures.session(Zone.FOSSA_DELLE_NEBBIE), clock,
=======
        minigame = new FishingMinigame(new FishingSession(Zone.FOSSA_DELLE_NEBBIE), clock,
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
                new SeaEventGenerator(percent));
    }

    private void drawAfter(long ms) {
        clock.advance(ms);
        minigame.frame();
    }

    // Lancio OTTIMO (bersaglio base di 102 pixel) con attesa base di 1500 ms.
    private void stopCast() {
<<<<<<< HEAD
        minigame.cast(1500);
=======
        minigame.cast("Pesce lanterna", 1500);
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
        drawAfter(1000);
        minigame.pull();
    }

    public void testTideMakesFishBiteSooner() {
        stopCast();
        assertTrue(minigame.seaEvent() instanceof SuddenTide);
        drawAfter(749);
        assertFalse(minigame.isStriking());
        drawAfter(1);
        assertTrue(minigame.isStriking());
        assertEquals(84, minigame.targetWidth());
    }

    // Gli stessi pixel di confine di US-08, ma sul bersaglio ristretto dalla marea.
    public void testTideHitAreaIsNarrower() {
        stopCast();
        drawAfter(750);
<<<<<<< HEAD
        long sweep = minigame.strikeSweepMs();
=======
        long sweep = FishingMinigame.STRIKE_SWEEP_MS;
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
        long previousPhase = 0;
        boolean[] expected = {false, true, true, false, true};
        for (int i = 0; i < expected.length; i++) {
            int start = minigame.targetStart();
            int end = start + minigame.targetWidth();
            int pixel = new int[]{start - 1, start, end - 1, end, start}[i];
            long phase = (pixel * sweep + 299) / 300;
            drawAfter(2 * sweep - previousPhase + phase);
            previousPhase = phase;
            assertEquals(pixel, minigame.markerPosition());
            minigame.pull();
            assertEquals(expected[i], minigame.hitAt(i));
        }
        assertEquals(FishingResult.CAUGHT, minigame.result().orElseThrow());
    }

    public void testStormUsesFasterBar() {
        open(STORM);
        stopCast();
        assertTrue(minigame.seaEvent() instanceof Storm);
        drawAfter(2249);
        assertFalse(minigame.isStriking());
        drawAfter(1);
        assertTrue(minigame.isStriking());
        assertEquals(102, minigame.targetWidth());
        drawAfter(240);
        assertEquals(150, minigame.markerPosition());
        drawAfter(240);
        assertEquals(299, minigame.markerPosition());
        assertEquals(3200L - 480, minigame.remainingMs());
    }

    public void testEventDoesNotChangeDuringAttempt() {
        stopCast();
        SeaEvent event = minigame.seaEvent();
<<<<<<< HEAD
        minigame.cast(1500); // Ignorato: il tentativo è già in corso.
=======
        minigame.cast("Altro pesce", 1500); // Ignorato: il tentativo è già in corso.
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
        drawAfter(750);
        for (int i = 0; i < 3; i++) {
            assertSame(event, minigame.seaEvent());
            drawAfter(3200);
        }
        assertEquals(FishingResult.TOO_LATE, minigame.result().orElseThrow());
        assertSame(event, minigame.seaEvent());
    }

    public void testPauseDoesNotConsumeEvent() {
        for (int cast = 1; cast <= 3; cast++) {
            minigame.pause();
            clock.advance(60000);
<<<<<<< HEAD
            minigame.cast(1500); // In pausa non si lancia.
=======
            minigame.cast("Pesce lanterna", 1500); // In pausa non si lancia.
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
            assertFalse(minigame.isCasting());
            minigame.resume();
            stopCast();
            assertTrue("Lancio " + cast, minigame.seaEvent() instanceof SuddenTide);
            minigame.pull(); // Troppo presto: il tentativo finisce subito.
        }
        stopCast();
        assertTrue(minigame.seaEvent() instanceof CalmSea);
    }

    public void testWithoutGeneratorSeaIsAlwaysCalm() {
<<<<<<< HEAD
        minigame = new FishingMinigame(FishingFixtures.session(Zone.FOSSA_DELLE_NEBBIE), clock);
=======
        minigame = new FishingMinigame(new FishingSession(Zone.FOSSA_DELLE_NEBBIE), clock);
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
        assertTrue(minigame.seaEvent() instanceof CalmSea);
        for (int cast = 0; cast < 20; cast++) {
            stopCast();
            assertTrue(minigame.seaEvent() instanceof CalmSea);
            minigame.pull();
        }
    }
}
