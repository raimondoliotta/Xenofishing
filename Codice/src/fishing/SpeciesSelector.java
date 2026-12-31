package fishing;

import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.random.RandomGenerator;

import partita.Boss;
import partita.SpeciesCatalog;
import partita.Zone;

/**
 * Estrazione uniforme con reinserimento, indipendente dalle catture precedenti.
 * Con l'esca speciale non si estrae: abbocca il boss della zona (US-14).
 */
public final class SpeciesSelector {
    private final Zone zone;
    private final RandomGenerator random;
    private final BooleanSupplier bossLured;

    /** Pesca senza esca speciale: il boss non abbocca mai. */
    public SpeciesSelector(Zone zone, RandomGenerator random) {
        this(zone, random, () -> false);
    }

    /** @param bossLured indica, a ogni lancio, se l'esca attira il boss della zona. */
    public SpeciesSelector(Zone zone, RandomGenerator random, BooleanSupplier bossLured) {
        this.zone = Objects.requireNonNull(zone);
        this.random = Objects.requireNonNull(random);
        this.bossLured = Objects.requireNonNull(bossLured);
        if (SpeciesCatalog.forZone(zone).isEmpty()) {
            throw new IllegalArgumentException("La zona non ha specie pescabili");
        }
    }

    public Zone getZone() { return zone; }

    /** Nelle simulazioni US-08 sono ammessi nomi fittizi, ma mai pesci di un'altra zona. */
    void checkZone(String species) {
        if (SpeciesCatalog.forZone(zone).contains(species)) return;
        if (Boss.named(species).filter(boss -> boss != Boss.forZone(zone)).isPresent()) {
            throw new IllegalArgumentException("Boss estraneo alla zona: " + species);
        }
        for (Zone other : Zone.values()) {
            if (SpeciesCatalog.forZone(other).contains(species)) {
                throw new IllegalArgumentException("Specie estranea alla zona: " + species);
            }
        }
    }

    public String nextSpecies() {
        if (bossLured.getAsBoolean()) return Boss.forZone(zone).getDisplayName();
        List<String> species = SpeciesCatalog.forZone(zone);
        return species.get(random.nextInt(species.size()));
    }
}
