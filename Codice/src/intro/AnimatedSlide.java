package intro;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/** Anima le tavole originali usando coordinate logiche 480 x 270. */
final class AnimatedSlide {
    private final BufferedImage image;
    private final boolean dialogue;
    private final List<int[]> lines = new ArrayList<>();
    private final Color paper;
    private int length;

    AnimatedSlide(BufferedImage image, boolean dialogue) {
        this.image = image;
        this.dialogue = dialogue;
        int left = dialogue ? 32 : 0;
        int right = dialogue ? 447 : 480;
        paper = new Color(pixel(left, dialogue ? 180 : 0));
        int[] line = null;
        for (int y = dialogue ? 180 : 0; y < (dialogue ? 252 : 270); y++) {
            int first = right, last = -1;
            for (int x = left; x < right; x++) {
                if (dialogue && x >= 437 && y >= 240) continue; // indicatore Avanti
                int rgb = pixel(x, y);
                if ((rgb >> 16 & 255) > 125 && (rgb >> 8 & 255) > 125 && (rgb & 255) > 125) {
                    first = Math.min(first, x);
                    last = x;
                }
            }
            if (last < 0) continue;
            if (line == null || y > line[3] + 4) {
                line = new int[] {first, y, last, y};
                lines.add(line);
            } else {
                line[0] = Math.min(line[0], first);
                line[2] = Math.max(line[2], last);
                line[3] = y;
            }
        }
        for (int[] row : lines) length += row[2] - row[0] + 5;
    }

    private int pixel(int x, int y) {
        return image.getRGB(x * image.getWidth() / 480, y * image.getHeight() / 270);
    }

    boolean revealing(long ms) { return progress(ms) < length; }

    private long progress(long ms) {
        return ms * (dialogue ? 330 : Math.max(200, length / 3 + 1)) / 1000;
    }

    void paint(Graphics2D g, long ms, boolean revealed) {
        g.drawImage(image, 0, 0, 480, 270, null);
        if (dialogue) {
            // Le fasce d'acqua ai lati dello scafo e sotto la chiglia.
            for (int y = 97; y < 160; y += 3) {
                int shift = (int) Math.round(2 * Math.sin(ms / 390.0 + y * .21));
                strip(g, 3, y, y >= 151 ? 474 : 77, 3, shift);
                if (y < 151) strip(g, 424, y, 53, 3, shift);
            }
            // La colonna di fumo segue la diagonale che parte dal relitto.
            for (int y = 9; y < 73; y += 2) {
                int center = 344 - (y - 19) * 3 / 2;
                int drift = (int) Math.round(2.5 * Math.sin(ms / 480.0 + y * .09));
                strip(g, center - 17, y, 37, 2, drift);
            }
        }
        if (revealed) return;
        long remaining = progress(ms);
        g.setColor(paper);
        for (int[] row : lines) {
            int start = row[0] - 2;
            int width = row[2] - row[0] + 5;
            int visible = (int) Math.min(width, remaining);
            g.fillRect(start + visible, row[1] - 1, width - visible, row[3] - row[1] + 3);
            remaining -= visible;
        }
    }

    private void strip(Graphics2D g, int x, int y, int w, int h, int shift) {
        int iw = image.getWidth(), ih = image.getHeight();
        g.drawImage(image, x, y, x + w, y + h, (x + shift) * iw / 480,
                y * ih / 270, (x + shift + w) * iw / 480, (y + h) * ih / 270, null);
    }
}
