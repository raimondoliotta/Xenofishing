package fishing;

import partita.Bait;

/** Conserva i messaggi da mostrare quando si pesca una specie nuova o si riceve un'esca. */
public class NewSpeciesNotifier {
    private String lastMessage = "";
    private String baitMessage = "";

    public void showNewSpecies(String species) {
        lastMessage = "Nuova specie!  " + species;
    }

    public void showSpecialBait(Bait bait) {
        baitMessage = "Zona completa! Hai ricevuto: " + bait.getDisplayName();
    }

    /** @return l'ultimo messaggio, vuoto se non c'e' nessuna specie nuova da annunciare. */
    public String getLastMessage() { return lastMessage; }

    /** @return il messaggio dell'esca speciale, vuoto se non e' stata appena ricevuta. */
    public String getBaitMessage() { return baitMessage; }

    public void clear() {
        lastMessage = "";
        baitMessage = "";
    }
}
