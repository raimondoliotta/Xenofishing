package travel;

import partita.Game;
import partita.Zone;

/** Legge i permessi della partita. Il viaggio non sblocca nuove zone. */
public interface ZoneAccess {
    boolean isUnlocked(Game game, Zone zone);
}
