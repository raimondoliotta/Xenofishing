package finale;

/** Il razzo lascia il pianeta. */
final class PartenzaState extends SceneState {

    PartenzaState(Ending ending) {
        super(ending.getScenes(EndingSetting.SPAZIO));
    }

    @Override
    EndingState next(Ending ending) {
        return new TerraState(ending);
    }
}
