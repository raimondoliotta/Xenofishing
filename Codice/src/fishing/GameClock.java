package fishing;

/** Sorgente monotona sostituibile nei test. */
@FunctionalInterface
public interface GameClock {
    long nowMs();

    static GameClock system() {
        long origin = System.nanoTime();
        return () -> (System.nanoTime() - origin) / 1_000_000;
    }
}
