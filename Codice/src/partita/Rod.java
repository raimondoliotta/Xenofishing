package partita;

/** Canne da pesca: la canna base e una per ogni zona successiva. */
public enum Rod {
    CANNA_BASE("Canna Base"),
    CANNA_COBALTO("Canna di Cobalto"),
    CANNA_FLUORESCENTE("Canna Fluorescente"),
    CANNA_ABISSALE("Canna Abissale");

    private final String displayName;

    Rod(String displayName) {
        this.displayName = displayName;
    }

    /** @return la posizione della canna nell'inventario. */
    public int getIndex() {
        return ordinal();
    }

    /** @return il nome da mostrare al giocatore. */
    public String getDisplayName() {
        return displayName;
    }
}
