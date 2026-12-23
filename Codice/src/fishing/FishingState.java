package fishing;

/** Ogni stato gestisce solo gli input validi in quella fase. */
interface FishingState {
    default void cast(FishingMinigame game, String species, long waitMs) {}
    default void pull(FishingMinigame game) {}
    default void frame(FishingMinigame game) {}
    default boolean canCast() { return false; }
    default long remainingMs(long now) { return 0; }
}
