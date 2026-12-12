package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie tutti i test della story #1 (menu). */
public class NewGameTestSuite {

    private NewGameTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #1 - Menu");
        suite.addTestSuite(StarterGameBuilderTest.class);
        suite.addTestSuite(GameFacadeNewGameTest.class);
        suite.addTestSuite(NewGameButtonTest.class);
        suite.addTestSuite(ContinueButtonTest.class);
        suite.addTestSuite(ExitButtonTest.class);
        suite.addTestSuite(KeybindingsButtonTest.class);
        return suite;
    }

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
