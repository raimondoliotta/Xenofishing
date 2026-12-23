package partita;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Composite: la sezione del Fishdex con le specie di una zona di pesca. */
public class ZoneSection extends FishdexComponent {

    private final Zone zone;
    private final List<FishdexComponent> species = new ArrayList<>();

    public ZoneSection(Zone zone) {
        super(zone.getDisplayName());
        if (zone == Zone.PALAFITTA) {
            throw new IllegalArgumentException("Alla Palafitta non si pesca");
        }
        this.zone = zone;
    }

    public Zone getZone() {
        return zone;
    }

    @Override
    public void add(FishdexComponent c) {
        if (!(c instanceof SpeciesEntry)) {
            throw new IllegalArgumentException("Una sezione contiene solo specie");
        }
        species.add(c);
    }

    @Override
    public List<FishdexComponent> getChildren() {
        return Collections.unmodifiableList(species);
    }

    public List<SpeciesEntry> getCaughtSpecies() {
        return select(true);
    }

    public List<SpeciesEntry> getMissingSpecies() {
        return select(false);
    }

    private List<SpeciesEntry> select(boolean caught) {
        List<SpeciesEntry> result = new ArrayList<>();
        for (FishdexComponent c : species) {
            if (c instanceof SpeciesEntry entry && entry.isCaught() == caught) {
                result.add(entry);
            }
        }
        return result;
    }

    @Override
    public int getCaughtCount() {
        return species.stream().mapToInt(FishdexComponent::getCaughtCount).sum();
    }

    @Override
    public int getTotalCount() {
        return species.stream().mapToInt(FishdexComponent::getTotalCount).sum();
    }
}
