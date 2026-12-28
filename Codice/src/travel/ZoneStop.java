package travel;

import java.util.OptionalInt;
import partita.Zone;

/** Il conteggio assente distingue i dati nascosti da una zona completata. */
public record ZoneStop(Zone zone, boolean unlocked, OptionalInt missingCount) {}
