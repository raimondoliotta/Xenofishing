package builder;

import partita.Fishdex;
import partita.Game;
import partita.Inventory;
import partita.Zone;

/** ConcreteBuilder per la partita iniziale. */
public class StarterGameBuilder implements GameBuilder {

    private Game game;

    public StarterGameBuilder() {
        reset();
    }

    @Override
    public void reset() {
        game = new Game();
    }

    @Override
    public void setZone(Zone z) {
        game.setZone(z);
    }

    @Override
    public void setFishdex(Fishdex f) {
        game.setFishdex(f);
    }

    @Override
    public void setInventory(Inventory i) {
        game.setInventory(i);
    }

    @Override
    public void setLevel(int p) {
        game.setLevel(p);
    }

    @Override
    public Game getResult() {
        return game;
    }
}
