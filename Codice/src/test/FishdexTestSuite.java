package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #6 (Fishdex). */
public final class FishdexTestSuite {

    private FishdexTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #6 - Fishdex");
        suite.addTestSuite(FishdexTest.class);
        suite.addTestSuite(FishdexViewTest.class);
        suite.addTestSuite(FishdexFacadeTest.class);
        suite.addTestSuite(FishdexPanelTest.class);
        suite.addTestSuite(FishSpritesTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(FishdexTestSuite.class.getName());
    }
}
