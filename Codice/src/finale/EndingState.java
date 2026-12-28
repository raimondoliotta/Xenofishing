package finale;

/** State: comportamento del finale in base alla fase corrente. */
interface EndingState {

    /** Il giocatore vuole andare avanti. */
    void enter(Ending ending);

    /** @return la scena da mostrare, oppure null se il finale e' concluso. */
    EndingScene current(Ending ending);
}
