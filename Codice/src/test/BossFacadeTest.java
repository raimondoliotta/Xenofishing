package test;

import facade.GameFacade;
import fishing.FishingSession;
import fishing.NewSpeciesNotifier;
import fishing.SeaEventGenerator;
import java.io.UncheckedIOException;
import java.util.Optional;
import junit.framework.TestCase;
import partita.Bait;
import partita.Boss;
import partita.Game;
import partita.GameMemento;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #14: l'esca speciale attira il boss e la sua cattura apre la zona successiva. */
public class BossFacadeTest extends TestCase {

    private static final Zone ZONE = Zone.FOSSA_DELLE_NEBBIE;
    private static final Zone NEXT = Zone.BARRIERA_DI_COBALTO;

    private GameFacade facade;
    private FailingStorage storage;
    private NewSpeciesNotifier notifier;

    @Override
    protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        storage = new FailingStorage();
        facade.setStorage(storage);
        facade.newGame();
        facade.giveFishdex();
        notifier = new NewSpeciesNotifier();
    }

    @Override
    protected void tearDown() {
        GameFacade.resetInstance();
    }

    private Game game() {
        return facade.getCurrentGame();
    }

    /** Pesca tutte le specie della zona: la US-13 consegna l'esca. */
    private FishingSession completeZone(Zone zone) {
        FishingSession session = facade.startFishing(zone, notifier);
        for (String species : SpeciesCatalog.forZone(zone)) session.catchFish(species);
        return session;
    }

    private static void catchBoss(FishingSession session) {
        session.catchFish(Boss.forZone(session.getZone()).getDisplayName());
    }

    public void testBossNeedsItsBaitEquipped() {
        assertFalse(facade.canLureBoss(ZONE));
        completeZone(ZONE);
        assertTrue(facade.canLureBoss(ZONE));
        assertFalse("l'esca va equipaggiata", facade.isBossLured(ZONE));
        facade.equipBait(Bait.forZone(ZONE));
        assertTrue(facade.isBossLured(ZONE));
        assertFalse("l'esca vale solo nella sua zona", facade.isBossLured(NEXT));
        assertFalse(facade.canLureBoss(Zone.PALAFITTA));
        facade.equipBait(Bait.NESSUNA);
        assertFalse(facade.isBossLured(ZONE));
    }

    public void testBaitDecidesWhoBites() {
        completeZone(ZONE);
        var fishing = facade.openMinigame(ZONE, new FakeGameClock(), notifier, SeaEventGenerator.alwaysCalm());
        fishing.cast(0);
        assertTrue(fishing.boss().isEmpty());
        fishing.pull();
        fishing.pull();
        facade.equipBait(Bait.forZone(ZONE));
        fishing.cast(0);
        assertSame(Boss.forZone(ZONE), fishing.boss().orElseThrow());
    }

    public void testNextZoneStaysLockedUntilTheBossIsCaught() {
        FishingSession session = completeZone(ZONE);
        facade.equipBait(Bait.forZone(ZONE));
        assertEquals(0, game().getLevel());
        catchBoss(session);
        assertEquals(1, game().getLevel());
        assertTrue(notifier.getZoneMessage().contains("Barriera di Cobalto"));
        facade.openMinigame(new FakeGameClock(), notifier);
        assertTrue(facade.openTravelMap().canSelect(NEXT));
        assertFalse(facade.openTravelMap().canSelect(Zone.OCEANO_FLUORESCENTE));
        assertTrue(facade.tryTravel(NEXT, new FakeGameClock(), notifier, SeaEventGenerator.alwaysCalm())
                .isPresent());
    }

    public void testEveryBossOpensOnlyTheNextZone() {
        for (int i = 0; i < FishingFixtures.ZONES.length; i++) {
            notifier.clear();
            assertEquals(i, game().getLevel());
            catchBoss(completeZone(FishingFixtures.ZONES[i]));
            assertTrue(game().isBossCaught(Boss.values()[i]));
            assertEquals("l'ultimo boss non apre altre zone", i == 3, notifier.getZoneMessage().isEmpty());
        }
        assertEquals("il livello resta l'ultimo mare raggiunto", 3, game().getLevel());
    }

    public void testCatchIsSavedOnContinue() {
        catchBoss(completeZone(ZONE));
        assertTrue(storage.read().getState().contains(";bosses=1,0,0,0;"));
        Game loaded = facade.continueGame();
        assertTrue(loaded.isBossCaught(Boss.forZone(ZONE)));
        assertFalse(loaded.isBossCaught(Boss.forZone(NEXT)));
        assertEquals(1, loaded.getLevel());
    }

    public void testCaughtBossDoesNotComeBack() {
        FishingSession session = completeZone(ZONE);
        facade.equipBait(Bait.forZone(ZONE));
        catchBoss(session);
        assertFalse(facade.isBossLured(ZONE));
        assertFalse(facade.canLureBoss(ZONE));
        notifier.clear();
        assertEquals(Optional.empty(), facade.catchBoss(ZONE));
        assertEquals(1, game().getLevel());
        assertTrue("l'esca resta nell'inventario", game().owns(Bait.forZone(ZONE)));
    }

    public void testBossIsNotAFishdexSpecies() {
        catchBoss(completeZone(ZONE));
        assertEquals(4, game().getFishdex().getCaughtCount());
        assertEquals(16, game().getFishdex().getTotalCount());
        assertFalse(game().getFishdex().getCaught().containsKey(Boss.forZone(ZONE).getDisplayName()));
    }

    public void testBossWithoutBaitUnlocksNothing() {
        catchBoss(facade.startFishing(ZONE, notifier));
        assertEquals(Optional.empty(), facade.catchBoss(ZONE));
        assertEquals(0, game().getLevel());
        assertFalse(game().isBossCaught(Boss.forZone(ZONE)));
        assertEquals("", notifier.getZoneMessage());
    }

    public void testBossOfAnotherZoneIsRejected() {
        FishingSession session = completeZone(ZONE);
        try {
            session.catchFish(Boss.forZone(NEXT).getDisplayName());
            fail("Boss di un'altra zona");
        } catch (IllegalArgumentException expected) { }
        assertEquals(0, game().getLevel());
    }

    /** I salvataggi precedenti alla US-14 non hanno il campo bosses. */
    public void testOldSaveCanStillFaceTheBoss() {
        storage.write(new GameMemento("zone=FOSSA_DELLE_NEBBIE;level=0;rods=1,0,0,0;baits=1,0,0,0;"
                + "equippedBait=ESCA_NEBBIE;fishdex=" + String.join(":1|", SpeciesCatalog.forZone(ZONE)) + ":1"));
        facade.continueGame();
        for (Boss boss : Boss.values()) assertFalse(game().isBossCaught(boss));
        assertTrue(facade.isBossLured(ZONE));
    }

    public void testFailedSaveDoesNotUnlock() {
        FishingSession session = completeZone(ZONE);
        facade.equipBait(Bait.forZone(ZONE));
        storage.failAfter(0);
        try {
            catchBoss(session);
            fail("L'errore di salvataggio va segnalato");
        } catch (UncheckedIOException expected) { }
        assertEquals(0, game().getLevel());
        assertFalse(game().isBossCaught(Boss.forZone(ZONE)));
        assertEquals("", notifier.getZoneMessage());
        storage.repair();
        assertTrue("il boss si puo' sfidare di nuovo", facade.isBossLured(ZONE));
        catchBoss(session);
        assertEquals(1, game().getLevel());
    }

    /** In SoloPesca le zone sono gia' aperte: il livello non cambia. */
    public void testPracticeKeepsLevel() {
        facade.openMinigame(new FakeGameClock(), notifier);
        facade.enablePracticeZones();
        catchBoss(completeZone(Zone.OCEANO_FLUORESCENTE));
        assertTrue(game().isBossCaught(Boss.forZone(Zone.OCEANO_FLUORESCENTE)));
        assertEquals(0, game().getLevel());
        assertEquals("", notifier.getZoneMessage());
    }
}
