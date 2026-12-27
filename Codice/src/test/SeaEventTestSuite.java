package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #12 (eventi casuali: maree e tempeste). */
public final class SeaEventTestSuite {
    private SeaEventTestSuite() {}

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #12 - Eventi casuali");
        suite.addTestSuite(SeaEventTest.class);
        suite.addTestSuite(SeaEventGeneratorTest.class);
        suite.addTestSuite(SeaEventMinigameTest.class);
        suite.addTestSuite(SeaEventPanelTest.class);
        return suite;
    }

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
