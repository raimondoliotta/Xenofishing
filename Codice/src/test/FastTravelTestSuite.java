package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** US-18 – Viaggio rapido fra le zone di pesca. */
public final class FastTravelTestSuite {
    private FastTravelTestSuite() {}

    public static Test suite() {
        TestSuite suite = new TestSuite("US-18 - Viaggio rapido");
        suite.addTestSuite(ZoneAccessTest.class);
        suite.addTestSuite(FastTravelTest.class);
        suite.addTestSuite(TravelMapTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(FastTravelTestSuite.class.getName());
    }
}
