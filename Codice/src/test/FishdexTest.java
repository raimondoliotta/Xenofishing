package test;

import java.util.ArrayList;
import java.util.List;

import builder.NewGameDirector;
import builder.StarterGameBuilder;
import junit.framework.TestCase;
import partita.Fishdex;
import partita.SpeciesEntry;
import partita.Zone;
import partita.ZoneSection;

public class FishdexTest extends TestCase {

    private Fishdex fishdex;

    @Override
    protected void setUp() {
        fishdex = new Fishdex();
        fishdex.addSpecies(Zone.FOSSA_DELLE_NEBBIE, "A");
        fishdex.addSpecies(Zone.FOSSA_DELLE_NEBBIE, "B");
        fishdex.addSpecies(Zone.GRANDE_GOLA_BLU, "C");
    }

    private static Fishdex newGameFishdex() {
        StarterGameBuilder builder = new StarterGameBuilder();
        new NewGameDirector().construct(builder);
        return builder.getResult().getFishdex();
    }

    public void testEveryFishingZoneHasSection() {
        Fishdex initial = newGameFishdex();
        for (Zone zone : Zone.values()) {
            ZoneSection section = initial.getSection(zone);
            if (zone == Zone.PALAFITTA) {
                assertNull("alla Palafitta non si pesca", section);
            } else {
                assertSame(zone, section.getZone());
                assertTrue(section.getTotalCount() > 0);
            }
        }
        assertEquals(4, initial.getChildren().size());
    }

    public void testNewFishdexHasNothingCaught() {
        Fishdex initial = newGameFishdex();
        assertTrue(initial.isEmpty());
        assertEquals(0, initial.getCaughtCount());
        assertFalse(initial.isComplete());
    }

    public void testRegisterCatchMarksSpecies() {
        fishdex.registerCatch("A");
        assertTrue(fishdex.isCaught("A"));
        assertFalse(fishdex.isCaught("B"));
        assertEquals(List.of("A"), names(fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).getCaughtSpecies()));
        assertEquals(List.of("B"), names(fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).getMissingSpecies()));
    }

    public void testCountsPerZone() {
        fishdex.registerCatch("A");
        fishdex.registerCatch("A");
        assertEquals(1, fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).getCaughtCount());
        assertEquals(2, fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).getTotalCount());
        assertEquals(0, fishdex.getSection(Zone.GRANDE_GOLA_BLU).getCaughtCount());
        assertEquals(1, fishdex.getSection(Zone.GRANDE_GOLA_BLU).getTotalCount());
    }

    public void testTotalIsSumOfZones() {
        fishdex.registerCatch("A");
        fishdex.registerCatch("C");
        assertEquals(2, fishdex.getCaughtCount());
        assertEquals(3, fishdex.getTotalCount());
    }

    public void testZoneCompleteWhenAllCaught() {
        fishdex.registerCatch("A");
        assertFalse(fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).isComplete());
        fishdex.registerCatch("B");
        assertTrue(fishdex.getSection(Zone.FOSSA_DELLE_NEBBIE).isComplete());
        assertFalse(fishdex.isComplete());
        fishdex.registerCatch("C");
        assertTrue(fishdex.isComplete());
    }

    public void testSpeciesBelongsToOneZoneOnly() {
        try {
            fishdex.addSpecies(Zone.GRANDE_GOLA_BLU, "A");
            fail("Specie duplicata accettata");
        } catch (IllegalArgumentException expected) {
            assertEquals(3, fishdex.getTotalCount());
        }
    }

    public void testPalafittaCannotHaveSpecies() {
        try {
            fishdex.addSpecies(Zone.PALAFITTA, "D");
            fail("Alla Palafitta non si pesca");
        } catch (IllegalArgumentException expected) {
            assertNull(fishdex.getSection(Zone.PALAFITTA));
        }
    }

    private static List<String> names(List<SpeciesEntry> entries) {
        List<String> names = new ArrayList<>();
        for (SpeciesEntry entry : entries) {
            names.add(entry.getName());
        }
        return names;
    }
}
