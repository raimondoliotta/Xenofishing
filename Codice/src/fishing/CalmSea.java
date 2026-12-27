package fishing;

/** Mare calmo: le regole di US-08 restano invariate. */
public final class CalmSea implements SeaEvent {
    @Override public String message() { return ""; }
    @Override public long waitMs(long base) { return base; }
    @Override public long strikeSweepMs(long base) { return base; }
    @Override public int targetWidth(int base) { return base; }
}
