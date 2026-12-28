package finale;

/** Capitan Venny parla con Claudio. Dopo l'ultima battuta si assembla il razzo. */
final class DialogoState implements EndingState {

    @Override
    public void enter(Ending ending) {
        ending.getVenny().next();
        if (ending.getVenny().isFinished()) {
            ending.setState(new AssemblaggioState(ending));
        }
    }

    @Override
    public EndingScene current(Ending ending) {
        return new EndingScene(EndingSetting.PALAFITTA, StoryEnding.VENNY, ending.getVenny().current());
    }
}
