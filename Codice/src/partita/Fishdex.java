package partita;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Registro dei pesci: per ogni pesce indica se e' gia' stato pescato.
 * E' la radice del Composite: contiene una sezione per ogni zona di pesca.
 */
public class Fishdex extends FishdexComponent {

    private final Map<Zone, ZoneSection> zones = new EnumMap<>(Zone.class);
    /** Specie registrate che non sono nel catalogo: si conservano, ma non hanno una sezione. */
    private final Map<String, SpeciesEntry> uncatalogued = new LinkedHashMap<>();

    public Fishdex() {
        super("Fishdex");
    }

    // ------------------------- catalogo -------------------------

    @Override
    public void add(FishdexComponent c) {
        if (!(c instanceof ZoneSection section)) {
            throw new IllegalArgumentException("Il Fishdex contiene solo sezioni");
        }
        if (zones.putIfAbsent(section.getZone(), section) != null) {
            throw new IllegalArgumentException("Sezione gia' presente: " + section.getName());
        }
    }

    /** Aggiunge una specie al catalogo della zona, creando la sezione se manca. */
    public void addSpecies(Zone z, String species) {
        if (findInSections(species) != null) {
            throw new IllegalArgumentException("Specie gia' presente: " + species);
        }
        if (!zones.containsKey(z)) {
            add(new ZoneSection(z));
        }
        SpeciesEntry known = uncatalogued.remove(species);
        zones.get(z).add(known != null ? known : new SpeciesEntry(species));
    }

    /** @return la sezione della zona, oppure null se non esiste (es. Palafitta). */
    public ZoneSection getSection(Zone z) {
        return zones.get(z);
    }

    @Override
    public List<FishdexComponent> getChildren() {
        return Collections.unmodifiableList(new ArrayList<>(zones.values()));
    }

    // ------------------------- catture -------------------------

    /** @return true se non e' stato ancora pescato nessun pesce. */
    public boolean isEmpty() {
        return !getCaught().containsValue(Boolean.TRUE);
    }

    public void setCaught(String fish, boolean isCaught) {
        SpeciesEntry entry = find(fish);
        if (entry == null) {
            entry = new SpeciesEntry(fish);
            uncatalogued.put(fish, entry);
        }
        entry.setCaught(isCaught);
    }

    public void registerCatch(String species) {
        setCaught(species, true);
    }

    public boolean isCaught(String fish) {
        SpeciesEntry entry = find(fish);
        return entry != null && entry.isCaught();
    }

    /** @return tutte le specie, zona per zona, con true se pescate (non modificabile). */
    public Map<String, Boolean> getCaught() {
        Map<String, Boolean> caught = new LinkedHashMap<>();
        for (SpeciesEntry entry : entries()) {
            caught.put(entry.getName(), entry.isCaught());
        }
        return Collections.unmodifiableMap(caught);
    }

    /** Azzera le catture mantenendo il catalogo (usato prima di ripristinare un salvataggio). */
    void clearCaught() {
        uncatalogued.clear();
        for (SpeciesEntry entry : entries()) {
            entry.setCaught(false);
        }
    }

    // ------------------------- conteggi -------------------------

    @Override
    public int getCaughtCount() {
        return zones.values().stream().mapToInt(FishdexComponent::getCaughtCount).sum();
    }

    @Override
    public int getTotalCount() {
        return zones.values().stream().mapToInt(FishdexComponent::getTotalCount).sum();
    }

    // ------------------------- ricerca -------------------------

    private SpeciesEntry find(String species) {
        SpeciesEntry entry = findInSections(species);
        return entry != null ? entry : uncatalogued.get(species);
    }

    private SpeciesEntry findInSections(String species) {
        for (SpeciesEntry entry : sectionEntries()) {
            if (entry.getName().equals(species)) {
                return entry;
            }
        }
        return null;
    }

    private List<SpeciesEntry> entries() {
        List<SpeciesEntry> all = sectionEntries();
        all.addAll(uncatalogued.values());
        return all;
    }

    private List<SpeciesEntry> sectionEntries() {
        List<SpeciesEntry> all = new ArrayList<>();
        for (ZoneSection section : zones.values()) {
            for (FishdexComponent c : section.getChildren()) {
                all.add((SpeciesEntry) c);
            }
        }
        return all;
    }
}
