package test;

import dialogo.VennyDialogue;
import finale.Ending;
import finale.EndingScene;
import finale.EndingSetting;
import finale.StoryEnding;
import java.util.ArrayList;
import java.util.List;
import junit.framework.TestCase;

/** Story #17: fasi del finale, senza interfaccia grafica. */
public class EndingTest extends TestCase {

    private Ending ending;
    private int finished;

    @Override
    protected void setUp() {
        finished = 0;
        ending = create(StoryEnding.battuteVenny());
    }

    private Ending create(List<String> lines) {
        Ending e = StoryEnding.create(new VennyDialogue(lines));
        e.subscribe(() -> finished++);
        return e;
    }

    private static List<EndingSetting> play(Ending e) {
        List<EndingSetting> phases = new ArrayList<>();
        while (!e.isFinished()) {
            EndingSetting now = e.current().setting();
            if (phases.isEmpty() || phases.get(phases.size() - 1) != now) phases.add(now);
            assertFalse(e.current().text().isBlank());
            e.pressEnter();
        }
        return phases;
    }

    public void testStartsWithVennyDialogue() {
        assertEquals(EndingSetting.PALAFITTA, ending.current().setting());
        assertEquals(StoryEnding.battuteVenny().get(0), ending.current().text());
        assertFalse(ending.isFinished());
    }

    public void testPhasesFollowStoryOrder() {
        assertEquals(List.of(EndingSetting.PALAFITTA, EndingSetting.RAZZO,
                EndingSetting.SPAZIO, EndingSetting.TERRA), play(ending));
    }

    public void testListenerNotifiedOnceAtEnd() {
        assertEquals(0, finished);
        play(ending);
        assertEquals(1, finished);
        ending.pressEnter();
        assertEquals(1, finished);
        assertNull(ending.current());
    }

    public void testAssembledRocketStartsFromLaunch() {
        assertEquals(List.of(EndingSetting.SPAZIO, EndingSetting.TERRA), play(create(List.of())));
    }

    public void testEveryPhaseNeedsAScene() {
        try {
            new Ending(new VennyDialogue(List.of("Ciao")),
                    List.of(new EndingScene(EndingSetting.RAZZO, "", "Solo il razzo")));
            fail("Mancano la partenza e la Terra");
        } catch (IllegalArgumentException expected) { }
    }
}
