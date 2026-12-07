package test;

import intro.IntroListener;

/** Listener finto che conta quante volte l'intro lo ha avvisato. */
public class FakeIntroListener implements IntroListener {

    private int calls;

    @Override
    public void onIntroFinished() {
        calls++;
    }

    public int getCalls() {
        return calls;
    }
}
