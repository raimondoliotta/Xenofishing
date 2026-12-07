package tutorial;

import menu.Button;
import menu.ButtonListener;

public record SkipTutorialListener(TutorialView view) implements ButtonListener {
    public void update(Button source) { view.close(); }
}
