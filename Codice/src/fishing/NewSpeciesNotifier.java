package fishing;

/** Conserva il messaggio da mostrare quando si pesca una specie nuova. */
public class NewSpeciesNotifier {
    private String lastMessage = "";

    public void showNewSpecies(String species) {
        lastMessage = "Nuova specie!  " + species;
    }

    /** @return l'ultimo messaggio, vuoto se non c'e' nessuna specie nuova da annunciare. */
    public String getLastMessage() { return lastMessage; }

    public void clear() { lastMessage = ""; }
}
