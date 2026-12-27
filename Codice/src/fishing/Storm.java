package fishing;

/** Tempesta: il pesce abbocca più tardi e la barra di cattura corre più veloce. */
public final class Storm implements SeaEvent {
    @Override public String message() { return "TEMPESTA"; }
    @Override public long waitMs(long base) { return base * 3 / 2; }
    @Override public long strikeSweepMs(long base) { return base * 3 / 4; }
    @Override public int targetWidth(int base) { return base; }
}
