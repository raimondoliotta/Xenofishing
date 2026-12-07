package partita;

import java.time.LocalDateTime;

/** Memento: istantanea immutabile dello stato di una partita. */
public final class GameMemento {

    private final String state;
    private final LocalDateTime date;

    public GameMemento(String state) {
        this(state, LocalDateTime.now());
    }

    public GameMemento(String state, LocalDateTime date) {
        this.state = state;
        this.date = date;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getState() {
        return state;
    }
}
