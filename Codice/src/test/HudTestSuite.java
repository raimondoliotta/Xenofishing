package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #19 (HUD). */
public final class HudTestSuite {

    private HudTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #19 - HUD");
        suite.addTestSuite(HudTest.class);
        suite.addTestSuite(EquipmentTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(HudTestSuite.class.getName());
    }
}
