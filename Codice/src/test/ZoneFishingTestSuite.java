package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** US-11: catalogo, difficolta e sessione di pesca. */
public final class ZoneFishingTestSuite {
    private ZoneFishingTestSuite() {}

    public static Test suite() {
        TestSuite suite = new TestSuite("US-11");
        suite.addTestSuite(ZoneCatalogTest.class);
        suite.addTestSuite(ZoneDifficultyTest.class);
        suite.addTestSuite(ZoneFishingTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(ZoneFishingTestSuite.class.getName());
    }
}
