package finale;

import java.util.ArrayList;
import java.util.List;

import dialogo.VennyDialogue;

/**
 * Finale del gioco (US-17): dialogo con Capitan Venny, assemblaggio del razzo,
 * partenza e arrivo sulla Terra. Non dipende da Swing.
 * E' il Context del pattern State e il Publisher dell'Observer.
 */
public class Ending {

    private final VennyDialogue venny;
    private final List<EndingScene> scenes;
    private final List<EndingListener> listeners = new ArrayList<>();
    private EndingState state;

    /**
     * @param venny  dialogo iniziale; se e' gia' finito il razzo esiste e si riparte dalla partenza
     * @param scenes scene di assemblaggio, partenza e Terra: almeno una per ogni fase
     */
    public Ending(VennyDialogue venny, List<EndingScene> scenes) {
        this.venny = venny;
        this.scenes = List.copyOf(scenes);
        for (EndingSetting phase : List.of(EndingSetting.RAZZO, EndingSetting.SPAZIO, EndingSetting.TERRA)) {
            if (getScenes(phase).isEmpty()) {
                throw new IllegalArgumentException("Nessuna scena per la fase " + phase);
            }
        }
        state = venny.isFinished() ? new PartenzaState(this) : new DialogoState();
    }

    /** Da chiamare quando il giocatore preme Invio o fa clic. */
    public void pressEnter() {
        state.enter(this);
    }

    /** @return la scena da mostrare, oppure null se il finale e' concluso. */
    public EndingScene current() {
        return state.current(this);
    }

    public boolean isFinished() {
        return state instanceof ConclusoState;
    }

    public void subscribe(EndingListener l) {
        listeners.add(l);
    }

    private void notifyFinished() {
        for (EndingListener l : new ArrayList<>(listeners)) {
            l.onEndingFinished();
        }
    }

    // ------------------------- usati dagli stati -------------------------

    void setState(EndingState next) {
        state = next;
        if (isFinished()) {
            notifyFinished();
        }
    }

    VennyDialogue getVenny() {
        return venny;
    }

    List<EndingScene> getScenes(EndingSetting phase) {
        return scenes.stream().filter(scene -> scene.setting() == phase).toList();
    }
}
