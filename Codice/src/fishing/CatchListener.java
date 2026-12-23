package fishing;

@FunctionalInterface
public interface CatchListener {
    void onCatch(CatchEvent event);
}
