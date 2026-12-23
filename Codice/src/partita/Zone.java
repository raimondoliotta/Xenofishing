package partita;

/** Luoghi del gioco: le quattro zone di pesca e la Palafitta, dove non si pesca. */
public enum Zone {
    FOSSA_DELLE_NEBBIE("Fossa delle Nebbie Sottomarine"),
    BARRIERA_DI_COBALTO("Barriera di Cobalto"),
    OCEANO_FLUORESCENTE("Oceano Fluorescente"),
    GRANDE_GOLA_BLU("Grande Gola Blu"),
    PALAFITTA("Palafitta");

    private final String displayName;

    Zone(String displayName) {
        this.displayName = displayName;
    }

    /** @return il nome da mostrare al giocatore. */
    public String getDisplayName() {
        return displayName;
    }
}
