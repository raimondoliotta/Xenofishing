package dialogo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dialogo con Capitan Venny sulla palafitta. Non dipende da Swing.
 * E' il Publisher dell'Observer: avvisa gli iscritti quando si supera l'ultima battuta.
 */
public class VennyDialogue {

    private final List<String> lines;
    private final List<DialogueListener> listeners = new ArrayList<>();
    private int index;

    /** @param lines battute in ordine; nel gioco sono i percorsi delle tavole disegnate */
    public VennyDialogue(List<String> lines) {
        this.lines = new ArrayList<>(lines);
    }

    public void subscribe(DialogueListener l) {
        listeners.add(l);
    }

    /** Passa alla battuta successiva; dopo l'ultima il dialogo e' finito. */
    public void next() {
        if (isFinished()) {
            return;
        }
        index++;
        if (isFinished()) {
            try {
                notifyEnd();
            } catch (RuntimeException failure) {
                index--; // resta sull'ultima battuta, cosi' il giocatore puo' riprovare
                throw failure;
            }
        }
    }

    private void notifyEnd() {
        for (DialogueListener l : new ArrayList<>(listeners)) {
            l.onDialogueEnd(this);
        }
    }

    /** @return la battuta da mostrare, oppure null se il dialogo e' finito. */
    public String current() {
        return isFinished() ? null : lines.get(index);
    }

    public boolean isFinished() {
        return index >= lines.size();
    }

    public List<String> getLines() {
        return Collections.unmodifiableList(lines);
    }
}
