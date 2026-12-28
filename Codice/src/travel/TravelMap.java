package travel;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import partita.Game;
import partita.Zone;

/** Fotografia della partita prima della sospensione dovuta alla mappa. */
public record TravelMap(Zone current, boolean wasPaused, boolean canTravel, List<ZoneStop> stops) {
    public TravelMap {
        stops = List.copyOf(stops);
    }

    public static TravelMap capture(Game game, ZoneAccess access, boolean wasPaused, boolean canCast) {
        List<ZoneStop> stops = new ArrayList<>();
        for (Zone zone : Zone.values()) {
            if (zone == Zone.PALAFITTA) continue;
            boolean unlocked = access.isUnlocked(game, zone);
            OptionalInt missing = unlocked && game.hasFishdex()
                    ? OptionalInt.of(game.getFishdex().getSection(zone).getMissingSpecies().size())
                    : OptionalInt.empty();
            stops.add(new ZoneStop(zone, unlocked, missing));
        }
        return new TravelMap(game.getZone(), wasPaused, !wasPaused && canCast, stops);
    }

    public boolean canSelect(Zone target) {
        // La bussola è una destinazione comune, senza specie o requisiti di livello.
        return canTravel && current != target && (target == Zone.PALAFITTA
                || stops.stream().anyMatch(stop -> stop.zone() == target && stop.unlocked()));
    }
}
