package travel;

import partita.Game;
import partita.Zone;

/** Il livello salvato indica l'ultimo mare raggiunto, a partire dalla Fossa. */
public final class CampaignZoneAccess implements ZoneAccess {
    @Override public boolean isUnlocked(Game game, Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> true;
            case BARRIERA_DI_COBALTO -> game.getLevel() >= 1;
            case OCEANO_FLUORESCENTE -> game.getLevel() >= 2;
            case GRANDE_GOLA_BLU -> game.getLevel() >= 3;
            case PALAFITTA -> false;
        };
    }
}
