package fishing;

/** Marea improvvisa: il pesce abbocca prima, ma il bersaglio è più stretto. */
public final class SuddenTide implements SeaEvent {
    // Multiplo di 3, come le ampiezze di CastQuality.
    private static final int NARROWING = 18;

    @Override public String message() { return "MAREA IMPROVVISA"; }
    @Override public long waitMs(long base) { return base / 2; }
    @Override public long strikeSweepMs(long base) { return base; }
    @Override public int targetWidth(int base) { return base - NARROWING; }
}
