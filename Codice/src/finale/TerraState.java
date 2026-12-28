package finale;

/** Claudio ritrova la sua famiglia. */
final class TerraState extends SceneState {

    TerraState(Ending ending) {
        super(ending.getScenes(EndingSetting.TERRA));
    }

    @Override
    EndingState next(Ending ending) {
        return new ConclusoState();
    }
}
