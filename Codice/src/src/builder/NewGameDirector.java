package builder;

import partita.Fishdex;
import partita.Inventory;
import partita.Zone;

/** Director: sa in che ordine e con quali valori si crea una nuova partita. */
public class NewGameDirector {

    /** Nuova partita: Palafitta, Fishdex vuoto, solo la canna base, livello 0. */
    public void construct(GameBuilder b) {
        b.reset();
        b.setZone(Zone.PALAFITTA);
        b.setFishdex(new Fishdex());
        Inventory inventory = new Inventory();
        inventory.setRod(Inventory.STARTER_ROD, true);
        b.setInventory(inventory);
        b.setLevel(0);
    }
}
