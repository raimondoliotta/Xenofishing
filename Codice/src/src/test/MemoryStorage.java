package test;

import partita.GameMemento;
import salvataggio.StorageStrategy;

/** Fake: salva il memento in memoria invece che su disco. */
public class MemoryStorage implements StorageStrategy {

    private GameMemento saved;

    @Override
    public void write(GameMemento m) {
        saved = m;
    }

    @Override
    public boolean exists() {
        return saved != null;
    }

    @Override
    public GameMemento read() {
        return saved;
    }
}
