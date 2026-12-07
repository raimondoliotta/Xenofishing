package intro;

/** Fase delle schermate: avanzano da sole col timer, Esc le salta tutte. */
final class SchermateState implements IntroState {

    @Override
    public void tick(Intro intro) {
        intro.nextSchermata();
    }

    @Override
    public void enter(Intro intro) {
        // Invio non ha effetto sulle schermate
    }

    @Override
    public void skip(Intro intro) {
        intro.goToDialoghi();
    }
}
