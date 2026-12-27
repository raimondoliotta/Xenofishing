package test;

import fishing.CalmSea;
import fishing.SeaEventGenerator;
import fishing.Storm;
import fishing.SuddenTide;
import junit.framework.TestCase;

public class SeaEventGeneratorTest extends TestCase {
    private FakePercent percent;
    private SeaEventGenerator generator;

    // Marea al primo lancio, poi tempesta appena si può estrarre di nuovo.
    @Override protected void setUp() {
        percent = new FakePercent(0, 20);
        generator = new SeaEventGenerator(percent);
    }

    private static Class<?> first(int number) {
        return new SeaEventGenerator(new FakePercent(number)).next().getClass();
    }

    public void testPercentLimitsChooseEvent() {
        assertEquals(SuddenTide.class, first(0));
        assertEquals(SuddenTide.class, first(14));
        assertEquals(Storm.class, first(15));
        assertEquals(Storm.class, first(29));
        assertEquals(CalmSea.class, first(30));
        assertEquals(CalmSea.class, first(99));
    }

    public void testEventLastsThreeCasts() {
        for (int cast = 1; cast <= 3; cast++) {
            assertTrue("Lancio " + cast, generator.next() instanceof SuddenTide);
        }
        assertFalse(generator.next() instanceof SuddenTide);
    }

    public void testCalmCastAfterEveryEvent() {
        for (int cast = 0; cast < 3; cast++) generator.next();
        assertTrue(generator.next() instanceof CalmSea);
        assertTrue(generator.next() instanceof Storm);
    }
}
