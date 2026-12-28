package finale;

import java.util.List;

/** Base delle fasi fatte di scene in sequenza: dopo l'ultima si passa alla fase seguente. */
abstract class SceneState implements EndingState {

    private final List<EndingScene> scenes;
    private int index;

    SceneState(List<EndingScene> scenes) {
        this.scenes = scenes;
    }

    /** @return la fase che segue questa. */
    abstract EndingState next(Ending ending);

    @Override
    public void enter(Ending ending) {
        if (index + 1 < scenes.size()) {
            index++;
        } else {
            ending.setState(next(ending));
        }
    }

    @Override
    public EndingScene current(Ending ending) {
        return scenes.get(index);
    }
}
