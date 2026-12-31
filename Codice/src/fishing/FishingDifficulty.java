package fishing;

/** Regole della zona, o del suo boss, prima degli effetti del mare. */
public interface FishingDifficulty {
    long strikeSweepMs();
    int targetWidth(CastQuality quality);
    /** Centri necessari per la cattura. */
    default int requiredHits() { return FishingMinigame.REQUIRED_HITS; }
    /** Prove a disposizione in un tentativo. */
    default int maxAttempts() { return FishingMinigame.MAX_ATTEMPTS; }
}
