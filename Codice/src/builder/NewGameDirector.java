package builder;

import partita.Fishdex;
import partita.Inventory;
import partita.SpeciesCatalog;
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

    private Fishdex buildFishdex() {
        Fishdex fishdex = new Fishdex();
        for (Zone zone : Zone.values()) {
            for (String species : SpeciesCatalog.forZone(zone)) {
                fishdex.addSpecies(zone, species);
            }
        }
        return fishdex;
    }
}
