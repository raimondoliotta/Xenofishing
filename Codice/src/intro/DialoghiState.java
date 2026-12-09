package intro;

/** Fase dei dialoghi: avanzano solo con Invio e non si possono saltare. */
final class DialoghiState implements IntroState {

    @Override
    public void tick(Intro intro) {
        // i dialoghi non avanzano da soli
    }

    @Override
    public void enter(Intro intro) {
        intro.nextDialogo();
    }

    @Override
    public void skip(Intro intro) {
        // i dialoghi non si possono saltare
    }
}
