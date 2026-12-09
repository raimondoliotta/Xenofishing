package intro;

/** State: comportamento dell'intro in base alla fase corrente. */
interface IntroState {

    /** E' scaduto il timer di avanzamento automatico. */
    void tick(Intro intro);

    /** Il giocatore ha premuto Invio. */
    void enter(Intro intro);

    /** Il giocatore ha premuto Esc. */
    void skip(Intro intro);
}
