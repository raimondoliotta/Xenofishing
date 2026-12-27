package fishing;

import partita.Zone;

/** Profili immutabili. La traversata dura meno e il verde si restringe nelle zone successive. */
public enum ZoneDifficulty implements FishingDifficulty {
    NEBBIE(640, 0),
    COBALTO(600, 3),
    FLUORESCENTE(560, 6),
    GOLA_BLU(520, 9);

    private final long sweepMs;
    private final int narrowingPx;

    ZoneDifficulty(long sweepMs, int narrowingPx) {
        this.sweepMs = sweepMs;
        this.narrowingPx = narrowingPx;
    }

    public static ZoneDifficulty forZone(Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> NEBBIE;
            case BARRIERA_DI_COBALTO -> COBALTO;
            case OCEANO_FLUORESCENTE -> FLUORESCENTE;
            case GRANDE_GOLA_BLU -> GOLA_BLU;
            case PALAFITTA -> throw new IllegalArgumentException("Alla Palafitta non si pesca");
        };
    }

    @Override public long strikeSweepMs() { return sweepMs; }

    @Override public int targetWidth(CastQuality quality) {
        return quality.targetWidth() - narrowingPx;
    }
}
