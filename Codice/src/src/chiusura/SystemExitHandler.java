package chiusura;

/** Chiude davvero la JVM. */
public class SystemExitHandler implements ExitHandler {

    @Override
    public void exit() {
        System.exit(0);
    }
}
