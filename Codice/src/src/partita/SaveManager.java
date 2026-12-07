package partita;

import salvataggio.StorageStrategy;

/** Caretaker: conserva i memento delegando la scrittura alla StorageStrategy. */
public class SaveManager {

    private final StorageStrategy storage;

    public SaveManager(StorageStrategy s) {
        this.storage = s;
    }

    public void save(GameMemento m) {
        storage.write(m);
    }

    public boolean hasSave() {
        return storage.exists();
    }

    /** @return l'ultimo salvataggio, oppure null se non esiste. */
    public GameMemento load() {
        return storage.read();
    }
}
