package finale;

/** Claudio e Capitan Venny montano il razzo. */
final class AssemblaggioState extends SceneState {

    AssemblaggioState(Ending ending) {
        super(ending.getScenes(EndingSetting.RAZZO));
    }

    @Override
    EndingState next(Ending ending) {
        return new PartenzaState(ending);
    }
}
