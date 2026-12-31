package test;

import junit.framework.Test;
import junit.framework.TestSuite;

/** Raccoglie i test della story #14 (boss di zona). */
public final class BossTestSuite {

    private BossTestSuite() {
    }

    public static Test suite() {
        TestSuite suite = new TestSuite("Story #14 - Boss di zona");
        suite.addTestSuite(BossTest.class);
        suite.addTestSuite(BossFightTest.class);
        suite.addTestSuite(BossFacadeTest.class);
        suite.addTestSuite(BossSpritesTest.class);
        suite.addTestSuite(BossPanelTest.class);
        return suite;
    }

    public static void main(String[] args) {
        org.junit.runner.JUnitCore.main(BossTestSuite.class.getName());
    }
}
