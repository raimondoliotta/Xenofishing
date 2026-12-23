package intro;

/** Fase del dialogo con Capitan Venny: avanza solo con Invio e non si puo' saltare. */
final class VennyState implements IntroState {

    @Override
    public void tick(Intro intro) {
        // il dialogo non avanza da solo
    }

    @Override
    public void enter(Intro intro) {
        intro.nextVenny();
    }

    @Override
    public void skip(Intro intro) {
        // il dialogo non si puo' saltare
    }
}
