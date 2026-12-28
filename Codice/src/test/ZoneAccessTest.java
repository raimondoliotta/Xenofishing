package test;

import facade.GameFacade;
import fishing.NewSpeciesNotifier;
import junit.framework.TestCase;
import partita.Game;
import partita.SpeciesCatalog;
import partita.Zone;
import travel.CampaignZoneAccess;
import travel.PracticeZoneAccess;
import travel.TravelMap;
import travel.ZoneAccess;
import travel.ZoneStop;

public class ZoneAccessTest extends TestCase {
    private GameFacade facade;
    private Game game;
    private final ZoneAccess campaign = new CampaignZoneAccess();

    @Override protected void setUp() {
        GameFacade.resetInstance();
        facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        game = facade.newGame();
        facade.openMinigame(new FakeGameClock(), new NewSpeciesNotifier());
    }

    @Override protected void tearDown() { GameFacade.resetInstance(); }

    public void testCampaignUsesUnlocks() {
        for (int level = 0; level < 4; level++) {
            game.setLevel(level);
            for (int i = 0; i < FishingFixtures.ZONES.length; i++) {
                assertEquals(i <= level, campaign.isUnlocked(game, FishingFixtures.ZONES[i]));
            }
            assertFalse(campaign.isUnlocked(game, Zone.PALAFITTA));
        }
    }

    public void testFullFishdexDoesNotUnlockNextZone() {
        facade.giveFishdex();
        for (String fish : SpeciesCatalog.forZone(Zone.FOSSA_DELLE_NEBBIE)) facade.registerCatch(fish);
        TravelMap map = facade.openTravelMap();
        assertEquals(0, stop(map, Zone.FOSSA_DELLE_NEBBIE).missingCount().orElseThrow());
        assertFalse(map.canSelect(Zone.BARRIERA_DI_COBALTO));
        assertEquals(0, game.getLevel());
    }

    private ZoneStop stop(TravelMap map, Zone zone) {
        return map.stops().stream().filter(s -> s.zone() == zone).findFirst().orElseThrow();
    }

    public void testCountsOnlyForOwnedFishdexAndAccessibleZones() {
        TravelMap before = facade.openTravelMap();
        assertEquals(4, before.stops().size());
        for (ZoneStop s : before.stops()) assertTrue(s.missingCount().isEmpty());
        facade.closeTravelMap();
        facade.giveFishdex();
        facade.registerCatch("Pesce lanterna");
        TravelMap after = facade.openTravelMap();
        assertEquals(3, stop(after, Zone.FOSSA_DELLE_NEBBIE).missingCount().orElseThrow());
        assertTrue(stop(after, Zone.OCEANO_FLUORESCENTE).missingCount().isEmpty());
        assertTrue(stop(before, Zone.FOSSA_DELLE_NEBBIE).missingCount().isEmpty());
        try {
            after.stops().clear();
            fail("La vista della mappa deve essere immutabile");
        } catch (UnsupportedOperationException expected) { }
    }

    public void testPracticeIsIsolated() {
        assertFalse(new PracticeZoneAccess().isUnlocked(game, Zone.PALAFITTA));
        facade.giveFishdex();
        facade.enablePracticeZones();
        TravelMap practice = facade.openTravelMap();
        assertTrue(practice.stops().stream().allMatch(ZoneStop::unlocked));
        assertEquals(0, game.getLevel());
        facade.continueGame();
        facade.openMinigame(new FakeGameClock(), new NewSpeciesNotifier());
        assertFalse(facade.openTravelMap().canSelect(Zone.GRANDE_GOLA_BLU));
        facade.closeTravelMap();
        facade.enablePracticeZones();
        facade.newGame();
        facade.openMinigame(new FakeGameClock(), new NewSpeciesNotifier());
        assertFalse(facade.openTravelMap().canSelect(Zone.BARRIERA_DI_COBALTO));
    }
}
