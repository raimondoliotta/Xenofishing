package tutorial;

import java.awt.Image;
public record Slide(Image image, String dialogue) {
    public Image getSlide() { return image; }
}
