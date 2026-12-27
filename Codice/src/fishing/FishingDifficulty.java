package fishing;

/** Regole della zona prima degli effetti del mare. */
public interface FishingDifficulty {
    long strikeSweepMs();
    int targetWidth(CastQuality quality);
}
