package travel;

import partita.Game;
import partita.Zone;

/** In SoloPesca i quattro mari si possono provare senza cambiare il livello. */
public final class PracticeZoneAccess implements ZoneAccess {
    @Override public boolean isUnlocked(Game game, Zone zone) {
        return zone != null && zone != Zone.PALAFITTA;
    }
}
