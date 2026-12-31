package partita;

import java.util.Arrays;
import java.util.Optional;

/**
 * Pesci boss: uno per ogni zona di pesca (US-14). Abboccano solo con l'esca speciale
 * della loro zona e non sono specie del Fishdex.
 */
public enum Boss {
    SILURO_DELLE_NEBBIE("Siluro delle nebbie", Zone.BARRIERA_DI_COBALTO),
    SQUALO_DI_COBALTO("Squalo di cobalto", Zone.OCEANO_FLUORESCENTE),
    CELACANTO_AL_NEON("Celacanto al neon", Zone.GRANDE_GOLA_BLU),
    LEVIATANO_ABISSALE("Leviatano abissale", null);

    private final String displayName;
    private final Zone nextZone;

    Boss(String displayName, Zone nextZone) {
        this.displayName = displayName;
        this.nextZone = nextZone;
    }

    public static Boss forZone(Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> SILURO_DELLE_NEBBIE;
            case BARRIERA_DI_COBALTO -> SQUALO_DI_COBALTO;
            case OCEANO_FLUORESCENTE -> CELACANTO_AL_NEON;
            case GRANDE_GOLA_BLU -> LEVIATANO_ABISSALE;
            case PALAFITTA -> throw new IllegalArgumentException("Alla Palafitta non ci sono boss");
        };
    }

    /** @return il boss con questo nome; vuoto se il nome e' di una specie normale. */
    public static Optional<Boss> named(String name) {
        return Arrays.stream(values()).filter(boss -> boss.displayName.equals(name)).findFirst();
    }

    /** @return il nome da mostrare al giocatore. */
    public String getDisplayName() {
        return displayName;
    }

    /** @return la zona che si apre catturandolo; vuoto per l'ultimo boss. */
    public Optional<Zone> getNextZone() {
        return Optional.ofNullable(nextZone);
    }
}
