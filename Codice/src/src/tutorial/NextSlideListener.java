package tutorial;

import menu.Button;
import menu.ButtonListener;

public record NextSlideListener(TutorialView view) implements ButtonListener {
    public void update(Button source) { view.showNext(); }
}
