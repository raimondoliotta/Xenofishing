package finale;

/** Il finale e' terminato: gli input non hanno effetto. */
final class ConclusoState implements EndingState {

    @Override
    public void enter(Ending ending) {
        // finale gia' concluso
    }

    @Override
    public EndingScene current(Ending ending) {
        return null;
    }
}
