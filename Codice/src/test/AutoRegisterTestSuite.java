package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #10 (registrazione automatica nel Fishdex). */
public final class AutoRegisterTestSuite {

    private AutoRegisterTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #10 - Registrazione automatica");
        suite.addTestSuite(FishingSessionTest.class);
        suite.addTestSuite(AutoRegisterFacadeTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(AutoRegisterTestSuite.class.getName());
    }
}
