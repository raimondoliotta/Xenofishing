package intro;

/** Intro terminata: ogni input viene ignorato. */
final class FinitaState implements IntroState {

    @Override
    public void tick(Intro intro) {
        // niente
    }

    @Override
    public void enter(Intro intro) {
        // niente
    }

    @Override
    public void skip(Intro intro) {
        // niente
    }
}
