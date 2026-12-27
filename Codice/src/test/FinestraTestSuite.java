package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della finestra ridimensionabile: proporzioni e schermate che si adattano. */
public class FinestraTestSuite {

    private FinestraTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Finestra ridimensionabile");
        suite.addTestSuite(AreaGiocoTest.class);
        suite.addTestSuite(SchermataPulsantiTest.class);
        return suite;
    }

    public static void main(String[] args) {
        junit.textui.TestRunner.run(suite());
    }
}
