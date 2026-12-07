package test;

import junit.framework.Test;
import junit.framework.TestSuite;

public class TutorialTestSuite {
    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(TutorialTestSuite.class.getName());
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("US4 - Tutorial");
        suite.addTestSuite(TutorialSlidesTest.class);
        suite.addTestSuite(TutorialViewTest.class);
        suite.addTestSuite(TutorialFacadeTest.class);
        return suite;
    }
}
