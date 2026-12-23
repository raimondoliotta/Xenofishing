package fishing;

/** Limiti in pixel logici sulla barra di lancio e ampiezza della zona di cattura. */
public enum CastQuality {
    SCARSO(0, 54),
    BUONO(120, 78),
    OTTIMO(225, 102);

    private final int start;
    private final int targetWidth;

    CastQuality(int start, int targetWidth) {
        this.start = start;
        this.targetWidth = targetWidth;
    }

    public int start() { return start; }
    public int targetWidth() { return targetWidth; }

    static CastQuality at(int position) {
        if (position >= OTTIMO.start) return OTTIMO;
        if (position >= BUONO.start) return BUONO;
        return SCARSO;
    }
}
