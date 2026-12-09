package test;

import tutorial.*;
import javax.swing.ImageIcon;
import junit.framework.TestCase;

public class TutorialSlidesTest extends TestCase {
    private TutorialSlides slides;

    protected void setUp() {
        slides = new TutorialSlides();
    }

    public void testHasThreeSlides() {
        assertEquals(3, slides.size());
    }

    public void testEverySlideHasImage() {
        SlideIterator iterator = slides.createIterator();
        while (iterator.hasNext()) {
            ImageIcon image = new ImageIcon(iterator.next().getSlide());
            assertTrue(image.getIconWidth() > 0 && image.getIconHeight() > 0);
        }
    }

    public void testIteratorReturnsSlidesInOrder() {
        SlideIterator first = slides.createIterator();
        SlideIterator second = slides.createIterator();
        for (String word : new String[]{"Terra", "Fishdex", "lenza"}) {
            assertTrue(first.hasNext());
            Slide slide = first.next();
            assertSame(slide, second.next());
            assertTrue(slide.dialogue().contains(word));
        }
    }

    public void testHasNextFalseAfterLastSlide() {
        SlideIterator iterator = slides.createIterator();
        for (int i = 0; i < slides.size(); i++) iterator.next();
        assertFalse(iterator.hasNext());
    }
}
