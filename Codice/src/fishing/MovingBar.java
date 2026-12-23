package fishing;

/** La durata di una traversata dipende dalla fase di pesca. */
abstract class MovingBar implements FishingState {
    static final int WIDTH = 300;
    private final long sweepMs;
    private final long started;
    private int position;

    MovingBar(long started, long sweepMs) {
        this.sweepMs = sweepMs;
        this.started = started;
    }

    @Override public void frame(FishingMinigame game) {
        long phase = (game.nowMs() - started) % (2 * sweepMs);
        long distance = Math.min(phase, 2 * sweepMs - phase);
        position = Math.min(WIDTH - 1, (int) (distance * WIDTH / sweepMs));
    }

    // Il clic viene valutato sull'ultimo pixel disegnato, anche fra due aggiornamenti.
    final int position() { return position; }
}
