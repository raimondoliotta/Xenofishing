package test;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;
import junit.framework.TestCase;
import partita.Boss;
import partita.SpeciesCatalog;
import partita.Zone;

/** Story #14: un boss per ogni zona di pesca, fuori dal catalogo delle specie. */
public class BossTest extends TestCase {

    public void testEveryFishingZoneHasItsBoss() {
        Set<Boss> bosses = EnumSet.noneOf(Boss.class);
        for (Zone zone : FishingFixtures.ZONES) {
            assertTrue("ogni zona ha un boss diverso", bosses.add(Boss.forZone(zone)));
        }
        assertEquals(Boss.values().length, bosses.size());
        try {
            Boss.forZone(Zone.PALAFITTA);
            fail("Alla Palafitta non si pesca");
        } catch (IllegalArgumentException expected) { }
    }

    public void testBossesAreNotSpecies() {
        Set<String> names = new HashSet<>();
        for (Zone zone : FishingFixtures.ZONES) names.addAll(SpeciesCatalog.forZone(zone));
        for (Boss boss : Boss.values()) {
            assertTrue(boss.getDisplayName(), names.add(boss.getDisplayName()));
            assertSame(boss, Boss.named(boss.getDisplayName()).orElseThrow());
        }
        assertTrue(Boss.named("Pesce lanterna").isEmpty());
    }

    public void testEachBossOpensTheNextZone() {
        Zone[] zones = FishingFixtures.ZONES;
        for (int i = 0; i < zones.length; i++) {
            Optional<Zone> next = i + 1 < zones.length ? Optional.of(zones[i + 1]) : Optional.empty();
            assertEquals(next, Boss.forZone(zones[i]).getNextZone());
        }
    }
}
