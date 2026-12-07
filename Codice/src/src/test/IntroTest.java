package test;

import java.util.Arrays;
import java.util.Collections;

import intro.Intro;
import junit.framework.TestCase;

public class IntroTest extends TestCase {

    private Intro intro;
    private FakeIntroListener listener;

    @Override
    protected void setUp() {
        intro = new Intro(Arrays.asList("s1", "s2", "s3"), Arrays.asList("d1", "d2"));
        listener = new FakeIntroListener();
        intro.subscribe(listener);
    }

    public void testStartsAtFirstSchermata() {
        assertTrue(intro.isInSchermate());
        assertEquals("s1", intro.current());
        assertFalse(intro.isFinished());
    }

    public void testTickAdvancesSchermate() {
        intro.tick();
        assertEquals("s2", intro.current());
    }

    public void testTickAfterLastSchermataGoesToFirstDialogo() {
        intro.tick();
        intro.tick();
        intro.tick();
        assertFalse(intro.isInSchermate());
        assertEquals("d1", intro.current());
    }

    public void testSkipGoesToFirstDialogo() {
        intro.tick();
        intro.pressSkip();
        assertFalse(intro.isInSchermate());
        assertEquals("d1", intro.current());
    }

    public void testEnterIgnoredDuringSchermate() {
        intro.pressEnter();
        assertEquals("s1", intro.current());
    }

    public void testTickAndSkipIgnoredDuringDialoghi() {
        intro.pressSkip();
        intro.tick();
        intro.pressSkip();
        assertEquals("d1", intro.current());
        assertFalse(intro.isFinished());
    }

    public void testEnterAdvancesDialoghi() {
        intro.pressSkip();
        intro.pressEnter();
        assertEquals("d2", intro.current());
    }

    public void testEnterOnLastDialogoFinishesAndNotifiesOnce() {
        intro.pressSkip();
        intro.pressEnter();
        intro.pressEnter();
        assertTrue(intro.isFinished());
        assertNull(intro.current());
        assertEquals(1, listener.getCalls());

        intro.pressEnter();
        intro.tick();
        intro.pressSkip();
        assertEquals("avvisa una volta sola", 1, listener.getCalls());
    }

    public void testWithoutSchermateStartsFromDialoghi() {
        Intro soloDialoghi = new Intro(Collections.<String>emptyList(), Arrays.asList("d1"));
        assertFalse(soloDialoghi.isInSchermate());
        assertEquals("d1", soloDialoghi.current());
    }

    public void testWithoutImagesIsFinished() {
        Intro vuota = new Intro(Collections.<String>emptyList(), Collections.<String>emptyList());
        assertTrue(vuota.isFinished());
    }
}
