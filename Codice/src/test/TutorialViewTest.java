package test;

import facade.GameFacade;
import tutorial.*;
import junit.framework.TestCase;

public class TutorialViewTest extends TestCase {
    private TutorialView view;
    private boolean closed;
    private TutorialSlides slides;

    protected void setUp() {
        GameFacade.resetInstance();
        GameFacade facade = GameFacade.getInstance();
        facade.setStorage(new MemoryStorage());
        facade.newGame();
        slides = new TutorialSlides();
        view = new TutorialView(() -> closed = true);
        view.start(slides);
    }

    protected void tearDown() { GameFacade.resetInstance(); }

    public void testStartShowsFirstSlide() {
        SlideIterator expected = slides.createIterator();
        assertSame(expected.next(), view.getCurrentSlide());
        assertEquals("Avanti", view.getNextButton().getLabel());
    }

    public void testNextButtonShowsNextSlide() {
        SlideIterator expected = slides.createIterator();
        expected.next();
        view.getNextButton().click();
        assertSame(expected.next(), view.getCurrentSlide());
    }

    public void testLastSlideButtonSaysStart() {
        view.getNextButton().click();
        view.getNextButton().click();
        assertTrue(view.isLastSlide());
        assertEquals("Inizia", view.getNextButton().getLabel());
        assertFalse(closed);
    }

    public void testNextOnLastSlideClosesTutorial() {
        view.getNextButton().click();
        view.getNextButton().click();
        view.getNextButton().click();
        assertTrue(closed);
        assertFalse(GameFacade.getInstance().shouldShowTutorial());
    }

    public void testSkipClosesTutorial() {
        view.getSkipButton().click();
        assertTrue(closed);
        GameFacade.getInstance().continueGame();
        assertFalse(GameFacade.getInstance().shouldShowTutorial());
    }
}
