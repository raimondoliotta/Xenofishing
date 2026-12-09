package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test dell'intro della nuova partita. */
public class IntroTestSuite {

    private IntroTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Intro nuova partita");
        suite.addTestSuite(IntroTest.class);
        suite.addTestSuite(StoryIntroTest.class);
        return suite;
    }

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
