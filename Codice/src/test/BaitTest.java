package test;

import java.util.HashSet;
import java.util.Set;
import junit.framework.TestCase;
import partita.Bait;
import partita.Inventory;
import partita.Zone;

/** Story #13: un'esca speciale per ogni zona di pesca. */
public class BaitTest extends TestCase {

    public void testEveryFishingZoneHasItsBait() {
        Set<Integer> indexes = new HashSet<>();
        for (Zone zone : FishingFixtures.ZONES) {
            Bait bait = Bait.forZone(zone);
            assertNotSame(Bait.NESSUNA, bait);
            assertTrue(bait.getIndex() >= 0 && bait.getIndex() < Inventory.NUM_BAITS);
            assertTrue("ogni zona ha un'esca diversa", indexes.add(bait.getIndex()));
        }
    }

    public void testPalafittaHasNoBait() {
        assertSame(Bait.NESSUNA, Bait.forZone(Zone.PALAFITTA));
    }
}
