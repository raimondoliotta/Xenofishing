package fishing;

import java.util.Objects;
import java.util.function.IntSupplier;

/** Sceglie l'evento di ogni lancio. La durata si conta in lanci, quindi la pausa non la consuma. */
public final class SeaEventGenerator {
    public static final int EVENT_CASTS = 3;
    public static final int TIDE_PERCENT = 15;
    public static final int STORM_PERCENT = 15;
    private final IntSupplier percent;
    private SeaEvent current = new CalmSea();
    private int castsLeft;

    /** @param percent fornisce numeri da 0 a 99. */
    public SeaEventGenerator(IntSupplier percent) {
        this.percent = Objects.requireNonNull(percent);
    }

    public static SeaEventGenerator alwaysCalm() {
        return new SeaEventGenerator(() -> 99);
    }

    public SeaEvent next() {
        if (castsLeft > 0) {
            castsLeft--;
            return current;
        }
        // Finito un evento, almeno un lancio è calmo: si estrae solo se il mare lo era già.
        if (!(current instanceof CalmSea)) {
            current = new CalmSea();
            return current;
        }
        int number = percent.getAsInt();
        if (number < TIDE_PERCENT) {
            begin(new SuddenTide());
        } else if (number < TIDE_PERCENT + STORM_PERCENT) {
            begin(new Storm());
        }
        return current;
    }

    private void begin(SeaEvent event) {
        current = event;
        castsLeft = EVENT_CASTS - 1; // Il lancio in corso è il primo.
    }
}
