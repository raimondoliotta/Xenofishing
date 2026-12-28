package finale;

/** Observer: viene avvisato quando il finale e' terminato. */
@FunctionalInterface
public interface EndingListener {

    void onEndingFinished();
}
