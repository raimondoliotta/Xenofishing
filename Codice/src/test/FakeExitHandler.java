package test;

import chiusura.ExitHandler;

/** Fake: registra la chiamata invece di chiudere la JVM. */
public class FakeExitHandler implements ExitHandler {

    private boolean called;

    @Override
    public void exit() {
        called = true;
    }

    public boolean wasCalled() {
        return called;
    }
}
