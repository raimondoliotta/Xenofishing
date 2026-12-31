package fishing;

final class StrikeState extends MovingBar {
    private long deadlineMs;
    private boolean awaitingFrame;

    StrikeState(long started, long sweepMs) {
        super(started, sweepMs);
        deadlineMs = started + FishingMinigame.WINDOW_MS;
    }

    @Override public long remainingMs(long now) {
        return Math.max(0, deadlineMs - now);
    }

    @Override public void pull(FishingMinigame game) {
        // Un secondo clic prima di disegnare il nuovo bersaglio non lo consuma.
        if (awaitingFrame) return;
        long now = game.nowMs();
        int offset = position() - game.targetStart();
        boolean hit = now < deadlineMs && offset >= 0 && offset < game.targetWidth();
        resolve(game, now, hit);
    }

    @Override public void frame(FishingMinigame game) {
        long now = game.nowMs();
        if (now >= deadlineMs) resolve(game, now, false);
        if (!game.isStriking()) return;
        super.frame(game);
        awaitingFrame = false;
    }

    private void resolve(FishingMinigame game, long now, boolean hit) {
        game.recordAttempt(hit);
        int left = game.maxAttempts() - game.attempts();
        if (game.hits() >= game.requiredHits()) {
            game.finish(FishingResult.CAUGHT);
        } else if (game.hits() + left < game.requiredHits()) {
            game.finish(now >= deadlineMs ? FishingResult.TOO_LATE : FishingResult.MISSED);
        } else {
            // La linea continua la corsa. Cambiano solo bersaglio e tempo disponibile.
            game.moveTarget(hit ? position() : -1);
            deadlineMs = now + FishingMinigame.WINDOW_MS;
            awaitingFrame = true;
        }
    }
}
