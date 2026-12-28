package partita;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Inventario: per ogni canna ed esca indica se il giocatore la possiede. */
public class Inventory {

    public static final int NUM_RODS = 4;
    public static final int NUM_BAITS = 4;
    /** Indice della canna base posseduta a inizio partita. */
    public static final int STARTER_ROD = 0;

    private final List<Boolean> rods;
    private final List<Boolean> baits;

    /** Inventario vuoto: nessuna canna e nessuna esca. */
    public Inventory() {
        this(Collections.nCopies(NUM_RODS, Boolean.FALSE), Collections.nCopies(NUM_BAITS, Boolean.FALSE));
    }

    public Inventory(List<Boolean> rods, List<Boolean> baits) {
        this.rods = filled(rods, NUM_RODS);
        this.baits = filled(baits, NUM_BAITS);
    }

    /** I salvataggi precedenti possono avere piu' o meno posizioni: si riportano al numero attuale. */
    private static List<Boolean> filled(List<Boolean> flags, int size) {
        List<Boolean> all = new ArrayList<>(flags);
        while (all.size() < size) {
            all.add(Boolean.FALSE);
        }
        return new ArrayList<>(all.subList(0, size));
    }

    public boolean hasRod(int index) {
        return rods.get(index);
    }

    public void setRod(int index, boolean owned) {
        rods.set(index, owned);
    }

    public boolean hasBait(int index) {
        return baits.get(index);
    }

    public void setBait(int index, boolean owned) {
        baits.set(index, owned);
    }

    public List<Boolean> getRods() {
        return Collections.unmodifiableList(rods);
    }

    public List<Boolean> getBaits() {
        return Collections.unmodifiableList(baits);
    }
}
