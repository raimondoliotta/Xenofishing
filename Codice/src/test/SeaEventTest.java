package test;

import fishing.CalmSea;
import fishing.SeaEvent;
import fishing.Storm;
import fishing.SuddenTide;
import junit.framework.TestCase;

public class SeaEventTest extends TestCase {

    public void testCalmSeaChangesNothing() {
        SeaEvent calm = new CalmSea();
        assertEquals(2000L, calm.waitMs(2000));
        assertEquals(640L, calm.strikeSweepMs(640));
        assertEquals(78, calm.targetWidth(78));
        assertEquals("", calm.message());
    }

    public void testTideHalvesWaitAndNarrowsTarget() {
        SeaEvent tide = new SuddenTide();
        assertEquals(1000L, tide.waitMs(2000));
        assertEquals(640L, tide.strikeSweepMs(640));
        assertEquals(60, tide.targetWidth(78));
        assertFalse(tide.message().isEmpty());
    }

    public void testStormLengthensWaitAndSpeedsUpBar() {
        SeaEvent storm = new Storm();
        assertEquals(3000L, storm.waitMs(2000));
        assertEquals(480L, storm.strikeSweepMs(640));
        assertEquals(78, storm.targetWidth(78));
        assertFalse(storm.message().isEmpty());
    }
}
