package test;

import static test.FishingFixtures.ZONES;
import static test.FishingFixtures.catalog;
import facade.GameFacade;
import fishing.FishingSession;
import fishing.SpeciesSelector;
import partita.SpeciesCatalog;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import junit.framework.TestCase;
import partita.Fishdex;
import partita.GameMemento;
import partita.Zone;
import partita.ZoneSection;

public class ZoneCatalogTest extends TestCase {
    public void testFourDistinctPools() {
        Fishdex fishdex = catalog();
        String[][] expected = {
            {"Pesce lanterna", "Ghiozzo di nebbia", "Anguilla velata", "Sogliola di bruma"},
            {"Persico di cobalto", "Balestra corallino", "Sarago di cristallo", "Cavalluccio indaco"},
            {"Razza fluorescente", "Triglia aurora", "Murena al neon", "Ago di luce"},
            {"Abissale blu", "Drago pelagico", "Chimera di vetro", "Vipera degli abissi"}
        };
        assertEquals(4, fishdex.getChildren().size());
        assertEquals(16, fishdex.getTotalCount());
        Set<String> all = new HashSet<>();
        for (int i = 0; i < ZONES.length; i++) {
            ZoneSection section = fishdex.getSection(ZONES[i]);
            assertEquals(4, section.getTotalCount());
            Set<String> names = new HashSet<>();
            for (var entry : section.getChildren()) {
                assertTrue(all.add(entry.getName()));
                names.add(entry.getName());
            }
            assertEquals(Set.of(expected[i]), names);
        }
    }

    public void testOnlyLocalSpecies() {
        Fishdex fishdex = catalog();
        for (Zone z : ZONES) {
            ZoneSection section = fishdex.getSection(z);
            SpeciesSelector selector = new SpeciesSelector(z, new Random() {
                private int index;
                @Override public int nextInt(int bound) {
                    assertEquals(4, bound);
                    return index++ % bound;
                }
            });
            assertEquals(z, selector.getZone());
            for (int pass = 0; pass < 2; pass++) {
                for (var entry : section.getChildren()) {
                    String species = selector.nextSpecies();
                    assertEquals(entry.getName(), species);
                    fishdex.registerCatch(species);
                }
            }
            assertTrue(section.isComplete());
        }
    }

    public void testNoFishingAtPalafitta() {
        assertNull(catalog().getSection(Zone.PALAFITTA));
        try {
            new FishingSession(Zone.PALAFITTA);
            fail("Sessione alla Palafitta");
        } catch (IllegalArgumentException expected) { }
        try {
            new SpeciesSelector(Zone.PALAFITTA, new Random());
            fail("Selettore senza specie");
        } catch (IllegalArgumentException expected) { }
    }

    public void testCatalogIsImmutableAndIndependentOfCatches() {
        var names = SpeciesCatalog.forZone(Zone.BARRIERA_DI_COBALTO);
        try {
            names.add("Specie non registrata");
            fail("Catalogo modificabile");
        } catch (UnsupportedOperationException expected) { }
        Fishdex a = catalog();
        Fishdex b = catalog();
        a.registerCatch(names.get(0));
        assertTrue(a.isCaught(names.get(0)));
        assertFalse(b.isCaught(names.get(0)));
        assertEquals(4, names.size());
    }

    public void testOldSaveKeepsCatches() {
        GameFacade.resetInstance();
        try {
            GameFacade facade = GameFacade.getInstance();
            MemoryStorage storage = new MemoryStorage();
            facade.setStorage(storage);
            storage.write(new GameMemento("zone=BARRIERA_DI_COBALTO;level=0;rods=1,0,0,0,0;"
                    + "baits=0,0,0,0,0;fishdex=Pesce lanterna:1|Persico di cobalto:1|"
                    + "Razza fluorescente:0|Abissale blu:0"));
            Fishdex dex = facade.continueGame().getFishdex();
            assertEquals(16, dex.getTotalCount());
            assertEquals(2, dex.getCaughtCount());
            assertTrue(dex.isCaught("Pesce lanterna"));
            assertTrue(dex.isCaught("Persico di cobalto"));
            assertFalse(dex.isCaught("Sarago di cristallo"));
            assertEquals(3, dex.getSection(Zone.BARRIERA_DI_COBALTO).getMissingSpecies().size());
        } finally {
            GameFacade.resetInstance();
        }
    }
}
