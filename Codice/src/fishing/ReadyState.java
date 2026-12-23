package fishing;

class ReadyState implements FishingState {
    @Override public boolean canCast() { return true; }

    @Override
    public void cast(FishingMinigame game, String species, long waitMs) {
        game.beginAttempt(species, waitMs);
    }
}
