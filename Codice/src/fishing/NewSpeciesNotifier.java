package fishing;

import partita.Bait;
import partita.Zone;

/** Conserva i messaggi da mostrare quando si pesca una specie nuova, si riceve un'esca o si apre una zona. */
public class NewSpeciesNotifier {
    private String lastMessage = "";
    private String baitMessage = "";
    private String zoneMessage = "";

    public void showNewSpecies(String species) {
        lastMessage = "Nuova specie!  " + species;
    }

    public void showSpecialBait(Bait bait) {
        baitMessage = "Zona completa! Hai ricevuto: " + bait.getDisplayName();
    }

    public void showUnlockedZone(Zone zone) {
        zoneMessage = "Nuova zona sbloccata: " + zone.getDisplayName();
    }

    /** @return l'ultimo messaggio, vuoto se non c'e' nessuna specie nuova da annunciare. */
    public String getLastMessage() { return lastMessage; }

    /** @return il messaggio dell'esca speciale, vuoto se non e' stata appena ricevuta. */
    public String getBaitMessage() { return baitMessage; }

    /** @return il messaggio della zona aperta dal boss, vuoto se non e' stato appena catturato. */
    public String getZoneMessage() { return zoneMessage; }

    public void clear() {
        lastMessage = "";
        baitMessage = "";
        zoneMessage = "";
    }
}
