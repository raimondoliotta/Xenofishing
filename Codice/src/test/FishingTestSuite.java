package test;

import junit.framework.Test;
import junit.framework.TestSuite;

public final class FishingTestSuite {
    private FishingTestSuite() {}

    public static Test suite() {
        TestSuite suite = new TestSuite("US-08 - Minigioco di pesca");
        suite.addTestSuite(FishingMinigameTest.class);
        suite.addTestSuite(FishingPanelTest.class);
        suite.addTestSuite(FishingCatchTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(FishingTestSuite.class.getName());
    }
}
