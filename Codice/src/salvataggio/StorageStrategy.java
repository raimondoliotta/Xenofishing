package salvataggio;

import partita.GameMemento;

/** Strategy: dove e come viene salvato il memento. */
public interface StorageStrategy {

    void write(GameMemento m);

    boolean exists();

    /** @return il memento salvato, oppure null se non esiste. */
    GameMemento read();
}
