package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #13 (esca speciale del boss). */
public final class SpecialBaitTestSuite {

    private SpecialBaitTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #13 - Esca speciale");
        suite.addTestSuite(BaitTest.class);
        suite.addTestSuite(SpecialBaitTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(SpecialBaitTestSuite.class.getName());
    }
}
