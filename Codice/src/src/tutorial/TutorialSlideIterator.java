package tutorial;

import java.util.Iterator;
import java.util.List;

public final class TutorialSlideIterator implements SlideIterator {
    private final Iterator<Slide> cursor;
    public TutorialSlideIterator(List<Slide> slides) { cursor = slides.iterator(); }
    public boolean hasNext() { return cursor.hasNext(); }
    public Slide next() { return cursor.next(); }
}
