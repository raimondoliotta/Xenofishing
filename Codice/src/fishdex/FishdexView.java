package fishdex;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import partita.Fishdex;
import partita.FishdexComponent;
import partita.SpeciesEntry;
import partita.Zone;
import partita.ZoneSection;

/**
 * Schermata del Fishdex: una zona alla volta, con le specie pescate e quelle mancanti.
 * Contiene solo la logica (cosa mostrare); il disegno e' del pannello di pesca.
 */
public class FishdexView {

    private final Fishdex fishdex;
    private Zone selectedZone;
    private boolean open;

    public FishdexView(Fishdex fishdex) {
        this.fishdex = fishdex;
        List<Zone> zones = getZones();
        if (zones.isEmpty()) {
            throw new IllegalArgumentException("Il Fishdex non ha sezioni");
        }
        this.selectedZone = zones.get(0);
    }

    public void open() {
        open = true;
    }

    public void close() {
        open = false;
    }

    public boolean isOpen() {
        return open;
    }

    /** Mostra la sezione della zona indicata (la Palafitta non ne ha una). */
    public void selectZone(Zone z) {
        if (fishdex.getSection(z) == null) {
            throw new IllegalArgumentException("Nessuna sezione per " + z);
        }
        selectedZone = z;
    }

    public Zone getSelectedZone() {
        return selectedZone;
    }

    /** @return le zone che hanno una sezione, in ordine. */
    public final List<Zone> getZones() {
        List<Zone> zones = new ArrayList<>();
        for (FishdexComponent c : fishdex.getChildren()) {
            zones.add(((ZoneSection) c).getZone());
        }
        return Collections.unmodifiableList(zones);
    }

    /** @return il progresso (pescate/totali) della zona selezionata e di tutto il Fishdex. */
    public String getProgressLabel() {
        return "Zona " + progress(fishdex.getSection(selectedZone))
                + "   Totale " + progress(fishdex);
    }

    private static String progress(FishdexComponent c) {
        return c.getCaughtCount() + "/" + c.getTotalCount();
    }

    /** @return una riga per specie della zona selezionata: prima le pescate, poi le mancanti. */
    public List<String> getRows() {
        ZoneSection section = fishdex.getSection(selectedZone);
        List<String> rows = new ArrayList<>();
        for (SpeciesEntry entry : section.getCaughtSpecies()) {
            rows.add(entry.getDisplayName());
        }
        for (SpeciesEntry entry : section.getMissingSpecies()) {
            rows.add(entry.getDisplayName());
        }
        return rows;
    }
}
