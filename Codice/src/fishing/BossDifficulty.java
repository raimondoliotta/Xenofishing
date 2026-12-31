package fishing;

/** Regole della sfida contro il boss (US-14): quelle della sua zona, rese piu' dure. */
public record BossDifficulty(FishingDifficulty zone) implements FishingDifficulty {
    // Multiplo di 3, come le ampiezze di CastQuality.
    private static final int NARROWING = 12;

    @Override public long strikeSweepMs() { return zone.strikeSweepMs() * 4 / 5; }

    @Override public int targetWidth(CastQuality quality) {
        return zone.targetWidth(quality) - NARROWING;
    }

    @Override public int requiredHits() { return 5; }

    @Override public int maxAttempts() { return 7; }
}
