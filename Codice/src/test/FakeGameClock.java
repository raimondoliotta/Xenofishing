package test;

import fishing.GameClock;

public final class FakeGameClock implements GameClock {
    private long currentTime;

    @Override public long nowMs() { return currentTime; }

    public void advance(long ms) {
        if (ms < 0) throw new IllegalArgumentException("Il tempo deve avanzare");
        currentTime += ms;
    }
}
