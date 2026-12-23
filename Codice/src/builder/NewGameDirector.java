package builder;

import partita.Fishdex;
import partita.Inventory;
import partita.Zone;

/** Director: sa in che ordine e con quali valori si crea una nuova partita. */
public class NewGameDirector {

    /** Nuova partita: Palafitta, Fishdex senza catture e ancora da ricevere, solo la canna base, livello 0. */
    public void construct(GameBuilder b) {
        b.reset();
        b.setZone(Zone.PALAFITTA);
        b.setFishdex(buildFishdex());
        Inventory inventory = new Inventory();
        inventory.setRod(Inventory.STARTER_ROD, true);
        b.setInventory(inventory);
        b.setLevel(0);
    }

    /**
     * Catalogo del Fishdex: le specie pescabili in ogni zona.
     * E' l'unico elenco del gioco: la pesca sceglie le specie da qui (US-09: aggiungerle qui).
     */
    private Fishdex buildFishdex() {
        Fishdex fishdex = new Fishdex();
        fishdex.addSpecies(Zone.FOSSA_DELLE_NEBBIE, "Pesce lanterna");
        fishdex.addSpecies(Zone.BARRIERA_DI_COBALTO, "Persico di cobalto");
        fishdex.addSpecies(Zone.OCEANO_FLUORESCENTE, "Razza fluorescente");
        fishdex.addSpecies(Zone.GRANDE_GOLA_BLU, "Abissale blu");
        return fishdex;
    }
}
