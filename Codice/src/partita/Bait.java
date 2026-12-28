package partita;

/** Esche speciali: una per ogni zona di pesca, per attirarne il boss. */
public enum Bait {
    NESSUNA(-1, "Nessuna esca"),
    ESCA_NEBBIE(0, "Esca delle nebbie"),
    ESCA_COBALTO(1, "Esca di cobalto"),
    ESCA_FLUORESCENTE(2, "Esca fluorescente"),
    ESCA_ABISSALE(3, "Esca abissale");

    private final int index;
    private final String displayName;

    Bait(int index, String displayName) {
        this.index = index;
        this.displayName = displayName;
    }

    /** @return l'esca della zona; NESSUNA per la Palafitta, dove non si pesca. */
    public static Bait forZone(Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> ESCA_NEBBIE;
            case BARRIERA_DI_COBALTO -> ESCA_COBALTO;
            case OCEANO_FLUORESCENTE -> ESCA_FLUORESCENTE;
            case GRANDE_GOLA_BLU -> ESCA_ABISSALE;
            case PALAFITTA -> NESSUNA;
        };
    }

    /** @return la posizione dell'esca nell'inventario, -1 per NESSUNA. */
    public int getIndex() {
        return index;
    }

    /** @return il nome da mostrare al giocatore. */
    public String getDisplayName() {
        return displayName;
    }
}
