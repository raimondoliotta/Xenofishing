package builder;

import partita.Fishdex;
import partita.Game;
import partita.Inventory;
import partita.Zone;

/** Builder: costruisce una partita passo per passo. */
public interface GameBuilder {

    void reset();

    void setZone(Zone z);

    void setFishdex(Fishdex f);

    void setInventory(Inventory i);

    void setLevel(int p);

    Game getResult();
}
