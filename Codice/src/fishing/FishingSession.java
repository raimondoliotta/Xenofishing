package fishing;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import partita.Zone;

/** Publisher di US-08. Gli iscritti possono annullare l'iscrizione durante la notifica. */
public final class FishingSession {
    private final Zone zone;
    private final Set<CatchListener> listeners = new LinkedHashSet<>();

    public FishingSession(Zone zone) {
        this.zone = Objects.requireNonNull(zone);
        if (zone == Zone.PALAFITTA) throw new IllegalArgumentException("Si pesca solo in mare");
    }

    public Zone getZone() { return zone; }

    public void subscribe(CatchListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void unsubscribe(CatchListener listener) {
        listeners.remove(listener);
    }

    public void catchFish(String species) {
        notifyListeners(new CatchEvent(species, zone));
    }

    private void notifyListeners(CatchEvent event) {
        for (CatchListener listener : List.copyOf(listeners)) {
            listener.onCatch(event);
        }
    }
}
