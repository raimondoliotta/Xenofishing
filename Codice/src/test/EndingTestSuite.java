package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #17 (razzo e finale). */
public final class EndingTestSuite {

    private EndingTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #17 - Razzo e finale");
        suite.addTestSuite(EndingTest.class);
        suite.addTestSuite(RocketFacadeTest.class);
        suite.addTestSuite(EndingPanelTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(EndingTestSuite.class.getName());
    }
}
