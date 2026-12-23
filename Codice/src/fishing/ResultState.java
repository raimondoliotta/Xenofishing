package fishing;

/** Dopo una cattura bisogna prima chiudere il risultato. */
final class ResultState extends ReadyState {
    private final FishingResult outcome;

    ResultState(FishingResult outcome) {
        this.outcome = outcome;
    }

    @Override public boolean canCast() { return outcome != FishingResult.CAUGHT; }

    FishingResult outcome() { return outcome; }
}
