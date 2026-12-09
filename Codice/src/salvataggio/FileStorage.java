package salvataggio;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import partita.GameMemento;

/**
 * Salvataggio su file di testo.
 * Riga 1: data del salvataggio (ISO-8601). Riga 2: stato della partita.
 */
public class FileStorage implements StorageStrategy {

    public static final String DEFAULT_PATH = "xenofishing.sav";

    private final String path;

    public FileStorage() {
        this(DEFAULT_PATH);
    }

    public FileStorage(String path) {
        this.path = path;
    }

    @Override
    public void write(GameMemento m) {
        String content = m.getDate() + System.lineSeparator() + m.getState();
        try {
            Files.writeString(Path.of(path), content, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new UncheckedIOException("Impossibile scrivere il salvataggio in " + path, e);
        }
    }

    @Override
    public boolean exists() {
        return Files.isRegularFile(Path.of(path));
    }

    @Override
    public GameMemento read() {
        if (!exists()) {
            return null;
        }
        try {
            List<String> lines = Files.readAllLines(Path.of(path), StandardCharsets.UTF_8);
            if (lines.size() < 2) {
                return null;
            }
            return new GameMemento(lines.get(1), LocalDateTime.parse(lines.get(0)));
        } catch (IOException e) {
            throw new UncheckedIOException("Impossibile leggere il salvataggio da " + path, e);
        }
    }
}
