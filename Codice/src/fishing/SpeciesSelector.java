package fishing;

import java.util.List;
import java.util.Objects;
import java.util.random.RandomGenerator;

import partita.SpeciesCatalog;
import partita.Zone;

/** Estrazione uniforme con reinserimento, indipendente dalle catture precedenti. */
public final class SpeciesSelector {
    private final Zone zone;
    private final RandomGenerator random;

    public SpeciesSelector(Zone zone, RandomGenerator random) {
        this.zone = Objects.requireNonNull(zone);
        this.random = Objects.requireNonNull(random);
        if (SpeciesCatalog.forZone(zone).isEmpty()) {
            throw new IllegalArgumentException("La zona non ha specie pescabili");
        }
    }

    public Zone getZone() { return zone; }

    /** Nelle simulazioni US-08 sono ammessi nomi fittizi, ma mai pesci di un'altra zona. */
    void checkZone(String species) {
        if (SpeciesCatalog.forZone(zone).contains(species)) return;
        for (Zone other : Zone.values()) {
            if (SpeciesCatalog.forZone(other).contains(species)) {
                throw new IllegalArgumentException("Specie estranea alla zona: " + species);
            }
        }
    }

    public String nextSpecies() {
        List<String> species = SpeciesCatalog.forZone(zone);
        return species.get(random.nextInt(species.size()));
    }
}
