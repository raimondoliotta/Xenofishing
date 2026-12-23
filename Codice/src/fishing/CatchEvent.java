package fishing;

import partita.Zone;

public record CatchEvent(String species, Zone zone) {
    public String getSpecies() { return species; }
    public Zone getZone() { return zone; }
}
