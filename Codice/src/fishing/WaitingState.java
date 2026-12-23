package fishing;

record WaitingState(long biteAtMs) implements FishingState {
    @Override
    public void pull(FishingMinigame game) {
        game.finish(FishingResult.TOO_EARLY);
    }

    @Override
    public void frame(FishingMinigame game) {
        long now = game.nowMs();
        // L'intervallo inizia al primo frame del segnale, anche se il disegno è in ritardo.
        if (now >= biteAtMs) {
            game.beginStrike(now);
        }
    }
}
