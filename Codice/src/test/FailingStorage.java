package test;

import java.io.IOException;
import java.io.UncheckedIOException;
import partita.GameMemento;

/** Fake: come MemoryStorage, ma la scrittura puo' fallire dopo un certo numero di salvataggi. */
final class FailingStorage extends MemoryStorage {
    private int writesLeft = Integer.MAX_VALUE;

    void failAfter(int writes) { writesLeft = writes; }

    void repair() { writesLeft = Integer.MAX_VALUE; }

    @Override public void write(GameMemento m) {
        if (writesLeft-- <= 0) throw new UncheckedIOException(new IOException("disco pieno"));
        super.write(m);
    }
}
