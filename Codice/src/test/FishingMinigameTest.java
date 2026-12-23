package test;

import fishing.CastQuality;
import fishing.FishingMinigame;
import fishing.FishingResult;
import fishing.FishingSession;
import junit.framework.TestCase;
import partita.Zone;

public class FishingMinigameTest extends TestCase {
    private FishingMinigame game;
    private FakeGameClock clock;

    @Override protected void setUp() {
        clock = new FakeGameClock();
        game = new FishingMinigame(new FishingSession(Zone.FOSSA_DELLE_NEBBIE), clock);
    }

    private void drawAfter(long ms) {
        clock.advance(ms);
        game.frame();
    }

    private void stopCast(long ms) {
        game.cast("Pesce lanterna", 1500);
        drawAfter(ms);
        game.pull();
    }

    private void bite() {
        stopCast(1000);
        drawAfter(1500);
        assertTrue(game.isStriking());
        assertEquals(3200L, game.remainingMs());
    }

    public void testCastGradeBoundariesAndReturn() {
        for (int ms : new int[]{0, 383, 384, 719, 720, 960, 1200, 1201, 1536, 1537, 1920}) {
            stopCast(ms);
            int forward = Math.min(ms, 1920 - ms);
            CastQuality expected = forward < 384 ? CastQuality.SCARSO
                    : forward < 720 ? CastQuality.BUONO : CastQuality.OTTIMO;
            assertEquals("Tempo " + ms, expected, game.quality());
            game.pull();
            assertEquals(FishingResult.TOO_EARLY, game.result().orElseThrow());
        }
    }

    public void testCastUsesLastDisplayedPixelAtTheNewSpeed() {
        game.cast("A", 1500);
        drawAfter(480);
        assertEquals(150, game.markerPosition());
        drawAfter(480);
        assertEquals(299, game.markerPosition());
        clock.advance(480); // La linea sullo schermo indica ancora un lancio ottimo.
        game.pull();
        assertEquals(CastQuality.OTTIMO, game.quality());
    }

    public void testWaitBeginsAfterCastAndCanVary() {
        game.cast("A", 2300);
        drawAfter(8000);
        assertTrue(game.isCasting());
        game.pull();
        drawAfter(2299);
        assertFalse(game.isStriking());
        drawAfter(1);
        assertTrue(game.isStriking());
        assertEquals(0, game.markerPosition());
    }

    public void testFirstAndLastGreenPixelAndBothMisses() {
        for (int castMs : new int[]{100, 600, 1000}) {
            stopCast(castMs);
            drawAfter(1500);
            long previousPhase = 0;
            for (int edge = 0; edge < 5; edge++) {
                int start = game.targetStart();
                int end = start + game.quality().targetWidth();
                assertTrue(start > 0 && end < 300);
                int[] pixels = {start - 1, start, end - 1, end, start};
                long phase = (pixels[edge] * FishingMinigame.STRIKE_SWEEP_MS + 299) / 300;
                drawAfter(2 * FishingMinigame.STRIKE_SWEEP_MS - previousPhase + phase);
                previousPhase = phase;
                assertEquals(pixels[edge], game.markerPosition());
                game.pull();
                assertEquals(edge != 0 && edge != 3, game.hitAt(edge));
                if (edge < 4) {
                    assertTrue(game.isStriking());
                    assertTrue(Math.abs(start - game.targetStart()) >= 60);
                    assertEquals(3200L, game.remainingMs());
                }
            }
            assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
            game.dismissCatch();
        }
    }

    private void play(boolean hit) {
        for (int ms = 0; ms < 2 * FishingMinigame.STRIKE_SWEEP_MS; ms += 10) {
            drawAfter(10);
            int offset = game.markerPosition() - game.targetStart();
            if (hit == (offset >= 0 && offset < game.quality().targetWidth())) {
                game.pull();
                return;
            }
        }
        fail("Posizione non raggiunta in una andata e ritorno");
    }

    public void testAllHitAndMissSequences() {
        for (int sequence = 0; sequence < 32; sequence++) {
            bite();
            int hits = 0;
            for (int i = 0; i < 5; i++) {
                boolean hit = (sequence & (1 << i)) != 0;
                if (hit) hits++;
                play(hit);
                assertEquals(i + 1, game.attempts());
                assertEquals(hits, game.hits());
                assertEquals(hit, game.hitAt(i));
                if (hits == 3 || i + 1 - hits == 3) break;
                assertTrue(game.result().isEmpty());
            }
            FishingResult expected = Integer.bitCount(sequence) >= 3
                    ? FishingResult.CAUGHT : FishingResult.MISSED;
            assertEquals(expected, game.result().orElseThrow());
            if (expected == FishingResult.CAUGHT) game.dismissCatch();
        }
    }

    public void testSecondClickBeforeNextFrameDoesNotSpendAnAttempt() {
        bite();
        play(true);
        int start = game.targetStart();
        assertTrue(game.markerPosition() < start || game.markerPosition() >= start + game.quality().targetWidth());
        game.pull();
        assertEquals(1, game.attempts());
        assertEquals(start, game.targetStart());
        assertEquals(1, game.hits());
    }

    public void testBetterCastsWidenTarget() {
        assertTrue(CastQuality.OTTIMO.targetWidth() > CastQuality.BUONO.targetWidth());
        assertTrue(CastQuality.BUONO.targetWidth() > CastQuality.SCARSO.targetWidth());
    }

    public void testReturnTripAndLastDisplayedPosition() {
        bite();
        drawAfter(640);
        assertEquals(299, game.markerPosition());
        drawAfter(320);
        assertEquals(150, game.markerPosition());
        drawAfter(320);
        assertEquals(0, game.markerPosition());
        long phase = (game.targetStart() + 30) * FishingMinigame.STRIKE_SWEEP_MS / 300;
        drawAfter(phase);
        int position = game.markerPosition();
        clock.advance(FishingMinigame.STRIKE_SWEEP_MS - phase); // Nessun nuovo frame.
        game.pull();
        assertEquals(1, game.hits());
        assertEquals(position, game.markerPosition());
        drawAfter(0);
        assertEquals(299, game.markerPosition());
    }

    public void testDeadlineAndTimeoutMiss() {
        bite();
        int start = game.targetStart();
        drawAfter(3199);
        clock.advance(1);
        game.pull();
        assertEquals(1, game.attempts());
        assertFalse(game.hitAt(0));
        assertTrue(start != game.targetStart());
        assertTrue(game.result().isEmpty());
        drawAfter(3200);
        assertEquals(2, game.attempts());
        assertTrue(game.isStriking());
        drawAfter(3201);
        assertEquals(3, game.attempts());
        assertEquals(FishingResult.TOO_LATE, game.result().orElseThrow());
        assertTrue(game.canCast());
    }

    public void testCanStillWinAfterTwoTimeouts() {
        bite();
        drawAfter(3200);
        drawAfter(3200);
        play(true);
        play(true);
        play(true);
        assertEquals(5, game.attempts());
        assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
    }

    public void testPauseFreezesCountdown() {
        bite();
        play(true);
        drawAfter(400);
        int start = game.targetStart();
        int position = game.markerPosition();
        game.pause();
        drawAfter(8000);
        game.pull();
        assertTrue(game.result().isEmpty());
        assertEquals(2800L, game.remainingMs());
        game.resume();
        drawAfter(0);
        assertEquals(start, game.targetStart());
        assertEquals(position, game.markerPosition());
        assertEquals(1, game.attempts());
        assertEquals(1, game.hits());
        play(true);
        play(true);
        assertEquals(FishingResult.CAUGHT, game.result().orElseThrow());
    }

    public void testPauseDuringWaitPreservesBiteTime() {
        stopCast(300);
        drawAfter(1400);
        game.pause();
        clock.advance(30000);
        game.resume();
        drawAfter(99);
        assertFalse(game.isStriking());
        drawAfter(1);
        assertTrue(game.isStriking());
    }

    public void testRecastResetsAttempt() {
        bite();
        play(true);
        play(true);
        play(true);
        int previous = game.targetStart();
        assertFalse(game.canCast());
        game.cast("B", 300);
        assertTrue(game.isShowingCatch());
        game.pause();
        game.dismissCatch();
        assertTrue(game.isShowingCatch());
        game.resume();
        game.dismissCatch();
        drawAfter(12000);
        assertTrue(game.canCast());
        assertFalse(game.isCasting());
        assertNull(game.species());
        assertNull(game.quality());
        assertEquals(-1, game.targetStart());
        assertEquals(0, game.attempts());
        assertEquals(0, game.hits());
        game.cast("B", 300);
        assertEquals(0, game.hits());
        assertEquals(0, game.attempts());
        assertTrue(game.result().isEmpty());
        assertNull(game.quality());
        assertTrue(game.isCasting());
        assertEquals(0, game.markerPosition());
        game.cast("C", 10000);
        assertEquals("B", game.species());
        game.pull();
        drawAfter(300);
        assertTrue(Math.abs(previous - game.targetStart()) >= 60);
    }
}
