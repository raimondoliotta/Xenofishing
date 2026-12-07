package intro;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Intro di una nuova partita: prima le schermate (avanzano da sole, Esc le salta),
 * poi i dialoghi (avanzano solo con Invio). Non dipende da Swing.
 * E' il Context del pattern State e il Publisher dell'Observer.
 */
public class Intro {

    private final List<String> schermate;
    private final List<String> dialoghi;
    private final List<IntroListener> listeners = new ArrayList<>();
    private IntroState stato;
    private int index;

    /**
     * @param schermate percorsi delle immagini delle schermate, in ordine
     * @param dialoghi  percorsi delle immagini dei dialoghi, in ordine
     */
    public Intro(List<String> schermate, List<String> dialoghi) {
        this.schermate = new ArrayList<>(schermate);
        this.dialoghi = new ArrayList<>(dialoghi);
        this.index = 0;
        if (!this.schermate.isEmpty()) {
            stato = new SchermateState();
        } else if (!this.dialoghi.isEmpty()) {
            stato = new DialoghiState();
        } else {
            stato = new FinitaState();
        }
    }

    // ------------------------- input -------------------------

    /** Da chiamare allo scadere del timer di avanzamento automatico. */
    public void tick() {
        stato.tick(this);
    }

    /** Da chiamare quando il giocatore preme Invio. */
    public void pressEnter() {
        stato.enter(this);
    }

    /** Da chiamare quando il giocatore preme Esc. */
    public void pressSkip() {
        stato.skip(this);
    }

    // ------------------------- stato -------------------------

    /** @return il percorso dell'immagine da mostrare, oppure null se l'intro e' finita. */
    public String current() {
        if (stato instanceof SchermateState) {
            return schermate.get(index);
        }
        if (stato instanceof DialoghiState) {
            return dialoghi.get(index);
        }
        return null;
    }

    public boolean isInSchermate() {
        return stato instanceof SchermateState;
    }

    public boolean isFinished() {
        return stato instanceof FinitaState;
    }

    public List<String> getSchermate() {
        return Collections.unmodifiableList(schermate);
    }

    public List<String> getDialoghi() {
        return Collections.unmodifiableList(dialoghi);
    }

    // ------------------------- Observer -------------------------

    public void subscribe(IntroListener l) {
        listeners.add(l);
    }

    private void notifyFinished() {
        for (IntroListener l : new ArrayList<>(listeners)) {
            l.onIntroFinished();
        }
    }

    // ------------------------- transizioni (usate dagli stati) -------------------------

    void nextSchermata() {
        if (index + 1 < schermate.size()) {
            index++;
        } else {
            goToDialoghi();
        }
    }

    void goToDialoghi() {
        index = 0;
        if (dialoghi.isEmpty()) {
            finish();
        } else {
            stato = new DialoghiState();
        }
    }

    void nextDialogo() {
        if (index + 1 < dialoghi.size()) {
            index++;
        } else {
            finish();
        }
    }

    void finish() {
        if (isFinished()) {
            return;
        }
        stato = new FinitaState();
        notifyFinished();
    }
}
