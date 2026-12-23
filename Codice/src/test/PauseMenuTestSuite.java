package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #18 (menu di pausa con tasti fissi). */
public class PauseMenuTestSuite {

    private PauseMenuTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #18 - Menu di pausa");
        suite.addTestSuite(PauseMenuTest.class);
        suite.addTestSuite(PauseMenuPanelTest.class);
        return suite;
    }

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
