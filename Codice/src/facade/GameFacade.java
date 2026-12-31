package facade;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

import builder.NewGameDirector;
import builder.StarterGameBuilder;
import chiusura.ExitHandler;
import chiusura.SystemExitHandler;
import dialogo.AssembleRocketListener;
import dialogo.DialogueListener;
import dialogo.GiveFishdexListener;
import dialogo.VennyDialogue;
import finale.Ending;
import finale.EndingListener;
import finale.StoryEnding;
import fishdex.FishdexView;
import fishing.BossCatchListener;
import fishing.FishdexRegistrationListener;
import fishing.FishingMinigame;
import fishing.FishingSession;
import fishing.GameClock;
import fishing.NewSpeciesNotifier;
import fishing.SeaEventGenerator;
import fishing.SpecialBaitListener;
import fishing.SpeciesSelector;
import fishing.ZoneDifficulty;
import hud.HudView;
import intro.Intro;
import partita.Bait;
import partita.Boss;
import partita.Rod;
import partita.SpeciesCatalog;
import partita.Zone;
import intro.IntroListener;
import intro.StoryIntro;
import partita.Game;
import partita.GameMemento;
import partita.SaveManager;
import salvataggio.FileStorage;
import salvataggio.StorageStrategy;
import travel.CampaignZoneAccess;
import travel.PracticeZoneAccess;
import travel.TravelMap;
import travel.ZoneAccess;

/** Facade (Singleton): unico punto d'accesso del menu alla logica di gioco. */
public final class GameFacade {

    private static GameFacade instance;

    private final NewGameDirector director;
    private SaveManager saveManager;
    private Game currentGame;
    private FishingMinigame fishing;
    private FishingSession activeSession;
    private ZoneAccess access = new CampaignZoneAccess();
    private TravelMap activeMap;
    private Zone dockedFrom;
    private boolean basePaused;
    private ExitHandler exitHandler;

    private GameFacade() {
        director = new NewGameDirector();
        saveManager = new SaveManager(new FileStorage());
        exitHandler = new SystemExitHandler();
    }

    public static synchronized GameFacade getInstance() {
        if (instance == null) {
            instance = new GameFacade();
        }
        return instance;
    }

    /** Elimina l'istanza corrente (usato dai test). */
    public static synchronized void resetInstance() {
        instance = null;
    }

    public boolean hasExistingSave() {
        return saveManager.hasSave();
    }

    /** Crea una nuova partita, la rende corrente e la salva subito. */
    public Game newGame() {
        endFishing();
        currentGame = buildGame();
        saveManager.save(currentGame.createMemento());
        return currentGame;
    }

    private Game buildGame() {
        StarterGameBuilder builder = new StarterGameBuilder();
        director.construct(builder);
        return builder.getResult();
    }

    /**
     * Crea l'intro della nuova partita e iscrive chi va avvisato quando finisce.
     * Termina con il dialogo in cui Capitan Venny consegna il Fishdex.
     */
    public Intro startIntro(IntroListener l) {
        Intro intro = StoryIntro.create(startFishdexDialogue(new GiveFishdexListener()));
        intro.subscribe(l);
        return intro;
    }

    /** Come startIntro, ma solo con il dialogo di Venny: per chi ha chiuso il gioco prima della fine. */
    public Intro resumeIntro(IntroListener l) {
        Intro intro = new Intro(List.of(), List.of(), startFishdexDialogue(new GiveFishdexListener()));
        intro.subscribe(l);
        return intro;
    }

    /** Crea il dialogo di Capitan Venny e iscrive chi va avvisato quando finisce. */
    public VennyDialogue startFishdexDialogue(DialogueListener l) {
        VennyDialogue dialogue = new VennyDialogue(StoryIntro.tavoleVenny());
        dialogue.subscribe(l);
        return dialogue;
    }

    /** Consegna il Fishdex al giocatore e salva. */
    public void giveFishdex() {
        if (currentGame == null || currentGame.hasFishdex()) return;
        currentGame.setFishdexOwned(true);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.setFishdexOwned(false);
            throw failure;
        }
    }

    public boolean hasFishdex() {
        return currentGame != null && currentGame.hasFishdex();
    }

    // ------------------------- HUD ed equipaggiamento (US-19) -------------------------

    /** Crea l'HUD della partita corrente: da qui in poi si aggiorna da solo. */
    public HudView openHud() {
        HudView hud = new HudView();
        currentGame.subscribe(hud);
        hud.show();
        return hud;
    }

    /** Cambia la zona corrente; i permessi li controlla chi viaggia (vedi tryTravel). */
    public void changeZone(Zone z) {
        currentGame.setZone(z);
    }

    /** Equipaggia una canna posseduta e salva. */
    public void equipRod(Rod r) {
        Rod before = currentGame.getEquippedRod();
        currentGame.equipRod(r);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.equipRod(before);
            throw failure;
        }
    }

    /** Equipaggia un'esca posseduta (o Bait.NESSUNA) e salva. */
    public void equipBait(Bait b) {
        Bait before = currentGame.getEquippedBait();
        currentGame.equipBait(b);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.equipBait(before);
            throw failure;
        }
    }

    /** @return la canna posseduta che segue quella equipaggiata; la stessa se e' l'unica. */
    public Rod nextRod() {
        Rod[] all = Rod.values();
        int i = currentGame.getEquippedRod().ordinal();
        do {
            i = (i + 1) % all.length;
        } while (all[i] != currentGame.getEquippedRod() && !currentGame.owns(all[i]));
        return all[i];
    }

    /** @return l'esca che segue quella equipaggiata, compresa NESSUNA. */
    public Bait nextBait() {
        Bait[] all = Bait.values();
        int i = currentGame.getEquippedBait().ordinal();
        do {
            i = (i + 1) % all.length;
        } while (all[i] != currentGame.getEquippedBait() && !currentGame.owns(all[i]));
        return all[i];
    }

    public boolean canChangeRod() {
        return nextRod() != currentGame.getEquippedRod();
    }

    public boolean canChangeBait() {
        return nextBait() != currentGame.getEquippedBait();
    }

    /** @return true se alla Palafitta si puo' parlare con Venny del razzo: serve il Fishdex completo. */
    public boolean canStartEnding() {
        return hasFishdex() && currentGame.getZone() == Zone.PALAFITTA
                && currentGame.getFishdex().isComplete();
    }

    /**
     * Crea il finale e iscrive chi va avvisato quando termina (US-17).
     * Se il razzo e' gia' stato assemblato riprende dalla partenza.
     *
     * @return il finale, oppure null se non si puo' ancora avviare
     */
    public Ending startEnding(EndingListener l) {
        if (!canStartEnding()) return null;
        VennyDialogue dialogue = new VennyDialogue(
                currentGame.isRocketAssembled() ? List.of() : StoryEnding.battuteVenny());
        dialogue.subscribe(new AssembleRocketListener());
        Ending ending = StoryEnding.create(dialogue);
        ending.subscribe(l);
        return ending;
    }

    /** Assembla il razzo e salva; senza le condizioni del finale non fa nulla. */
    public void assembleRocket() {
        if (!canStartEnding() || currentGame.isRocketAssembled()) return;
        currentGame.setRocketAssembled(true);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.setRocketAssembled(false);
            throw failure;
        }
    }

    /** Apre il Fishdex sulla zona corrente; null se Capitan Venny non l'ha ancora consegnato. */
    public FishdexView openFishdex() {
        if (!hasFishdex()) return null;
        FishdexView view = new FishdexView(currentGame.getFishdex());
        if (currentGame.getZone() != Zone.PALAFITTA) view.selectZone(currentGame.getZone());
        view.open();
        return view;
    }

    /** Carica l'ultimo salvataggio e lo rende partita corrente; null se non esiste. */
    public Game continueGame() {
        GameMemento memento = saveManager.load();
        if (memento == null) {
            return null;
        }
        Game game = buildGame(); // il catalogo del Fishdex non e' nel salvataggio
        game.restore(memento);
        endFishing();
        currentGame = game;
        // I salvataggi precedenti alla US-13 possono avere zone complete senza esca.
        // Non serve salvare subito: il controllo si ripete a ogni "Continua".
        for (Zone zone : Zone.values()) {
            if (deservesBait(zone)) currentGame.getInventory().setBait(Bait.forZone(zone).getIndex(), true);
        }
        return currentGame;
    }

    /** Chiude il gioco (nessun salvataggio). */
    public void exitGame() {
        exitHandler.exit();
    }

    public boolean shouldShowTutorial() {
        return currentGame != null && !currentGame.isTutorialCompleted();
    }

    public void completeTutorial() {
        if (!shouldShowTutorial()) return;
        currentGame.setTutorialCompleted(true);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.setTutorialCompleted(false);
            throw failure;
        }
    }

    public FishingSession startFishing(Zone zone, NewSpeciesNotifier notifier) {
        if (currentGame == null) throw new IllegalStateException("Partita non avviata");
        FishingSession session = new FishingSession(zone);
        FishdexRegistrationListener registration = new FishdexRegistrationListener(this, notifier);
        SpecialBaitListener bait = new SpecialBaitListener(this, notifier);
        BossCatchListener boss = new BossCatchListener(this, notifier);
        // Una sessione precedente non deve registrare catture nella nuova partita.
        session.subscribe(event -> {
            if (session != activeSession) return;
            // Il boss non e' una specie: non passa dal Fishdex e non conta per l'esca.
            if (Boss.forZone(zone).getDisplayName().equals(event.getSpecies())) {
                boss.onCatch(event);
                return;
            }
            if (!SpeciesCatalog.forZone(zone).contains(event.getSpecies())) {
                throw new IllegalArgumentException("Specie estranea alla zona: " + event.getSpecies());
            }
            registration.onCatch(event);
            bait.onCatch(event); // Dopo la registrazione: la zona puo' essere appena diventata completa.
        });
        activeMap = null;
        dockedFrom = null;
        basePaused = false;
        changeZone(zone);
        activeSession = session;
        fishing = null;
        return session;
    }

    /** Apre la pesca con il mare sempre calmo. */
    public FishingMinigame openMinigame(GameClock clock, NewSpeciesNotifier notifier) {
        return openMinigame(clock, notifier, SeaEventGenerator.alwaysCalm());
    }

    /** Apre la pesca con gli eventi casuali (US-12). */
    public FishingMinigame openMinigame(GameClock clock, NewSpeciesNotifier notifier,
                                        SeaEventGenerator seaEvents) {
        Zone zone = currentGame.getZone();
        if (zone == Zone.PALAFITTA) zone = Zone.FOSSA_DELLE_NEBBIE;
        return openMinigame(zone, clock, notifier, seaEvents);
    }

    /** Crea la sessione iniziale o quella della destinazione già verificata. */
    public FishingMinigame openMinigame(Zone zone, GameClock clock, NewSpeciesNotifier notifier,
                                        SeaEventGenerator seaEvents) {
        FishingSession session = startFishing(zone, notifier);
        fishing = new FishingMinigame(session, clock, seaEvents, ZoneDifficulty.forZone(zone),
                new SpeciesSelector(zone, ThreadLocalRandom.current(), () -> isBossLured(zone)));
        return fishing;
    }

    /** Solo per la partita temporanea aperta dal launcher SoloPesca. */
    public void enablePracticeZones() {
        if (fishing == null || !hasFishdex() || activeMap != null) {
            throw new IllegalStateException("Partita di prova non disponibile");
        }
        access = new PracticeZoneAccess();
    }

    public TravelMap openTravelMap() {
        if (fishing == null && dockedFrom == null) throw new IllegalStateException("Pesca non avviata");
        if (activeMap == null) {
            // Sulla Palafitta non esiste un minigioco. In mare si controlla prima della pausa.
            boolean ready = dockedFrom != null || fishing.canCast();
            activeMap = TravelMap.capture(currentGame, access, isPaused(), ready);
            pauseGame();
        }
        return activeMap;
    }

    public void closeTravelMap() {
        if (activeMap == null) return;
        boolean resume = !activeMap.wasPaused();
        activeMap = null;
        if (resume) resumeGame();
    }

    private boolean canDepartFor(Zone target) {
        return activeMap != null && isPaused() && currentGame.getZone() == activeMap.current()
                && activeMap.canSelect(target);
    }

    /** Attracco alla Palafitta. Si conserva la partita, ma nessuna sessione può più notificare catture. */
    public boolean tryDock() {
        if (!canDepartFor(Zone.PALAFITTA)) return false;
        dockedFrom = activeMap.current();
        activeMap = null;
        activeSession = null;
        fishing = null;
        basePaused = false;
        changeZone(Zone.PALAFITTA);
        return true;
    }

    /** Mare di provenienza per il pulsante di ritorno della base. */
    public Zone getDockedFrom() { return dockedFrom; }

    /** Un rifiuto lascia aperta la mappa e conserva la sessione sospesa. */
    public Optional<FishingMinigame> tryTravel(Zone target, GameClock clock, NewSpeciesNotifier notifier,
                                              SeaEventGenerator events) {
        if (!canDepartFor(target) || !access.isUnlocked(currentGame, target)) {
            return Optional.empty();
        }
        // startFishing invalida la vecchia mappa e le notifiche della sessione precedente.
        return Optional.of(openMinigame(target, clock, notifier, events));
    }

    public boolean registerCatch(String species) {
        if (currentGame.getFishdex().isCaught(species)) return false;
        GameMemento before = currentGame.createMemento();
        currentGame.getFishdex().registerCatch(species);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException error) {
            currentGame.restore(before);
            throw error;
        }
        return true;
    }

    /**
     * Consegna l'esca speciale della zona e salva (US-13).
     *
     * @return true se l'esca e' stata consegnata adesso; false se manca qualche specie o c'e' gia'
     */
    public boolean giveSpecialBait(Zone zone) {
        if (currentGame == null || !deservesBait(zone)) return false;
        int index = Bait.forZone(zone).getIndex();
        currentGame.getInventory().setBait(index, true);
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.getInventory().setBait(index, false);
            throw failure;
        }
        return true;
    }

    private boolean deservesBait(Zone zone) {
        Bait bait = Bait.forZone(zone);
        return bait != Bait.NESSUNA && currentGame.getFishdex().getSection(zone).isComplete()
                && !currentGame.getInventory().hasBait(bait.getIndex());
    }

    // ------------------------- boss di zona (US-14) -------------------------

    /** @return true se il boss della zona si puo' sfidare: l'esca c'e' e non e' ancora stato catturato. */
    public boolean canLureBoss(Zone zone) {
        return currentGame != null && zone != Zone.PALAFITTA && currentGame.owns(Bait.forZone(zone))
                && !currentGame.isBossCaught(Boss.forZone(zone));
    }

    /** @return true se al prossimo lancio nella zona abbocca il boss: la sua esca e' equipaggiata. */
    public boolean isBossLured(Zone zone) {
        return canLureBoss(zone) && currentGame.getEquippedBait() == Bait.forZone(zone);
    }

    /**
     * Registra la cattura del boss, apre la zona successiva e salva.
     *
     * @return la zona appena sbloccata; vuoto se era gia' aperta o se non ce ne sono altre
     */
    public Optional<Zone> catchBoss(Zone zone) {
        if (!canLureBoss(zone)) return Optional.empty();
        Boss boss = Boss.forZone(zone);
        GameMemento before = currentGame.createMemento();
        // Nella partita di prova le zone sono gia' aperte e il livello non cambia.
        Optional<Zone> unlocked = boss.getNextZone().filter(next -> !access.isUnlocked(currentGame, next));
        currentGame.setBossCaught(boss);
        if (unlocked.isPresent()) currentGame.setLevel(boss.ordinal() + 1); // L'ultimo mare raggiunto.
        try {
            saveManager.save(currentGame.createMemento());
        } catch (RuntimeException failure) {
            currentGame.restore(before);
            throw failure;
        }
        return unlocked;
    }

    public boolean isPaused() {
        return dockedFrom != null ? basePaused : fishing != null && fishing.isPaused();
    }

    public void pauseGame() {
        if (dockedFrom != null) basePaused = true;
        else if (fishing != null) fishing.pause();
    }

    public void resumeGame() {
        if (activeMap != null) return;
        if (dockedFrom != null) basePaused = false;
        else if (fishing != null) fishing.resume();
    }

    private void endFishing() {
        activeMap = null;
        dockedFrom = null;
        basePaused = false;
        access = new CampaignZoneAccess();
        activeSession = null;
        fishing = null;
    }

    public Game getCurrentGame() {
        return currentGame;
    }

    public void setStorage(StorageStrategy s) {
        saveManager = new SaveManager(s);
    }

    public void setExitHandler(ExitHandler h) {
        exitHandler = h;
    }
}
