package fishing;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/** Context del minigioco. Tutti gli istanti sono millisecondi di gioco attivo. */
public final class FishingMinigame {
    public static final int MAX_ATTEMPTS = 5;
    public static final int REQUIRED_HITS = 3;
    // Durata di una traversata. Il tempo per tentativo resta indipendente dalla velocità.
    public static final long CAST_SWEEP_MS = 960;
    /** Tempo base US-08. Per la traversata effettiva usare strikeSweepMs(). */
    public static final long STRIKE_SWEEP_MS = ZoneDifficulty.NEBBIE.strikeSweepMs();
    public static final long WINDOW_MS = 3200;
    private static final int TARGET_MARGIN = 12;
    private static final int MIN_SHIFT = 60;
    private final List<Boolean> attempts = new ArrayList<>(MAX_ATTEMPTS);
    private int hits;
    private int targetStart = -1;
    private final GameClock clock;
    private final FishingSession session;
<<<<<<< HEAD
    private final FishingDifficulty difficulty;
    private final SpeciesSelector selector;
=======
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
    private final SeaEventGenerator seaEvents;
    private SeaEvent seaEvent = new CalmSea();
    private FishingState currentState = new ReadyState();
    private String species;
    private CastQuality quality;
    private boolean paused;
    private long pauseStart;
    private long totalPause;

    /** Pesca senza eventi casuali: il mare è sempre calmo. */
    public FishingMinigame(FishingSession session, GameClock clock) {
        this(session, clock, SeaEventGenerator.alwaysCalm());
<<<<<<< HEAD
=======
    }

    /** Pesca con gli eventi casuali (US-12). */
    public FishingMinigame(FishingSession session, GameClock clock, SeaEventGenerator seaEvents) {
        this.session = Objects.requireNonNull(session);
        this.clock = Objects.requireNonNull(clock);
        this.seaEvents = Objects.requireNonNull(seaEvents);
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
    }

    /** Pesca con gli eventi casuali (US-12). */
    public FishingMinigame(FishingSession session, GameClock clock, SeaEventGenerator seaEvents) {
        this(session, clock, seaEvents, ZoneDifficulty.forZone(session.getZone()));
    }

    public FishingMinigame(FishingSession session, GameClock clock, SeaEventGenerator seaEvents,
                            FishingDifficulty difficulty) {
        this(session, clock, seaEvents, difficulty,
                new SpeciesSelector(session.getZone(), ThreadLocalRandom.current()));
    }

    public FishingMinigame(FishingSession session, GameClock clock, SeaEventGenerator seaEvents,
                            FishingDifficulty difficulty, SpeciesSelector selector) {
        this.selector = Objects.requireNonNull(selector);
        if (session.getZone() != selector.getZone()) {
            throw new IllegalArgumentException("Il selettore appartiene a un'altra zona");
        }
        this.difficulty = Objects.requireNonNull(difficulty);
        this.session = Objects.requireNonNull(session);
        this.clock = Objects.requireNonNull(clock);
        this.seaEvents = Objects.requireNonNull(seaEvents);
    }

    public void cast(long waitMs) {
        if (!canCast()) return;
        if (waitMs < 0) throw new IllegalArgumentException("Attesa negativa");
        cast(selector.nextSpecies(), waitMs);
    }

    /** Firma della US-08 per lanci espliciti, tutorial e simulazioni. */
    public void cast(String species, long waitMs) {
        if (canCast()) currentState.cast(this, species, waitMs);
    }

    void beginAttempt(String species, long waitMs) {
        if (species == null || species.isBlank() || waitMs < 0) {
            throw new IllegalArgumentException("Specie o tempo di attesa non valido");
        }
        selector.checkZone(species);
        clearAttempt();
        this.species = species;
        // L'evento si sceglie al lancio e vale per tutto il tentativo.
        seaEvent = seaEvents.next();
        setState(new CastingState(nowMs(), seaEvent.waitMs(waitMs)));
    }

    private void clearAttempt() {
        species = null;
        quality = null;
        seaEvent = new CalmSea();
        attempts.clear();
        hits = 0;
    }

    public boolean isShowingCatch() {
        return currentState instanceof ResultState end && end.outcome() == FishingResult.CAUGHT;
    }

    public void dismissCatch() {
        if (paused || !isShowingCatch()) return;
        clearAttempt();
        setState(new ReadyState());
    }

    void releaseLine(CastQuality quality, long waitMs) {
        this.quality = quality;
        setState(new WaitingState(nowMs() + waitMs));
    }

    void beginStrike(long now) {
        moveTarget(-1);
<<<<<<< HEAD
        setState(new StrikeState(now, strikeSweepMs()));
=======
        setState(new StrikeState(now, seaEvent.strikeSweepMs(STRIKE_SWEEP_MS)));
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
    }

    // Dopo un centro, il nuovo verde non deve coprire lo stesso pixel.
    void moveTarget(int lastHit) {
        // Multipli di 3: anche nella prova ridotta a 2/3 i bordi sono pixel esatti.
        int last = MovingBar.WIDTH - targetWidth() - TARGET_MARGIN;
        int next;
        do {
            next = 3 * ThreadLocalRandom.current().nextInt(TARGET_MARGIN / 3, last / 3 + 1);
        } while ((targetStart >= 0 && Math.abs(next - targetStart) < MIN_SHIFT)
                || (lastHit >= next && lastHit < next + targetWidth()));
        targetStart = next;
    }

    void recordAttempt(boolean hit) {
        attempts.add(hit);
        if (hit) hits++;
    }

    public int targetStart() { return quality == null ? -1 : targetStart; }
<<<<<<< HEAD
    /** L'evento modifica i valori della zona, senza accumulare effetti tra tentativi. */
    public long strikeSweepMs() {
        return seaEvent.strikeSweepMs(difficulty.strikeSweepMs());
    }

    public int targetWidth() {
        return quality == null ? 0 : seaEvent.targetWidth(difficulty.targetWidth(quality));
    }
=======
    /** Ampiezza del bersaglio: dipende dal lancio e dall'evento in corso. */
    public int targetWidth() { return quality == null ? 0 : seaEvent.targetWidth(quality.targetWidth()); }
>>>>>>> 8ff1c845a3227284d0d09db6564ab43b4f738652
    public SeaEvent seaEvent() { return seaEvent; }
    public int hits() { return hits; }
    public int attempts() { return attempts.size(); }
    public boolean hitAt(int index) { return attempts.get(index); }

    public void pull() {
        if (!paused) currentState.pull(this);
    }

    public void frame() {
        if (!paused) currentState.frame(this);
    }

    void setState(FishingState next) {
        currentState = next;
    }

    void finish(FishingResult result) {
        // Prima chiudiamo il tentativo: anche un observer che chiama pull() non lo ripete.
        setState(new ResultState(result));
        if (result == FishingResult.CAUGHT) session.catchFish(species);
    }

    public Optional<FishingResult> result() {
        return currentState instanceof ResultState end
                ? Optional.of(end.outcome()) : Optional.empty();
    }

    public boolean isCasting() { return currentState instanceof CastingState; }
    public boolean isStriking() { return currentState instanceof StrikeState; }
    public CastQuality quality() { return quality; }

    public int markerPosition() {
        if (currentState instanceof MovingBar bar) return bar.position();
        throw new IllegalStateException("Nessuna barra attiva");
    }

    public boolean canCast() { return !paused && currentState.canCast(); }
    public long remainingMs() { return currentState.remainingMs(nowMs()); }
    public boolean isPaused() { return paused; }
    public String species() { return species; }

    long nowMs() {
        return (paused ? pauseStart : clock.nowMs()) - totalPause;
    }

    public void pause() {
        if (paused) return;
        pauseStart = clock.nowMs();
        paused = true;
    }

    public void resume() {
        if (!paused) return;
        totalPause += clock.nowMs() - pauseStart;
        paused = false;
    }
}
