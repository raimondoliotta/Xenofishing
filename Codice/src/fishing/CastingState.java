package fishing;

final class CastingState extends MovingBar {
    private final long waitMs;

    CastingState(long now, long waitMs) {
        super(now, FishingMinigame.CAST_SWEEP_MS);
        this.waitMs = waitMs;
    }

    @Override public void pull(FishingMinigame game) {
        game.releaseLine(CastQuality.at(position()), waitMs);
    }
}
