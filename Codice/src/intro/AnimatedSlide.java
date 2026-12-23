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
    private final boolean palafitta;
    private final FishingPractice practice;

    boolean practiceClick() {
        if (practice == null) return false;
        practice.click();
        return true;
    }

    private final List<int[]> letters = new ArrayList<>();
    private int length;

    AnimatedSlide(BufferedImage image, boolean dialogue) {
        this(image, dialogue, false);
    }

    AnimatedSlide(BufferedImage image, boolean dialogue, boolean palafitta) {
        this(image, dialogue, palafitta, false);
    }

    AnimatedSlide(BufferedImage image, boolean dialogue, boolean palafitta, boolean fishingSlide) {
        practice = fishingSlide ? new FishingPractice() : null;
        this.palafitta = palafitta;
        this.image = image;
        this.dialogue = dialogue;
        int left = dialogue ? 32 : 0;
        int right = dialogue ? 447 : 480;
        paper = new Color(pixel(left, dialogue ? 180 : 0));
        if (palafitta) {
            // Le tavole della palafitta hanno tre righe con caratteri separati da colonne vuote.
            for (int y = 182; y <= 230; y += 24) {
                boolean previous = false;
                for (int x = 33; x < 437; x++) {
                    boolean ink = false;
                    for (int j = y; j < y + 20; j++) {
                        if (pixel(x, j) != paper.getRGB()) {
                            ink = true;
                            break;
                        }
                    }
                    if (ink && !previous) letters.add(new int[]{x, y});
                    previous = ink;
                }
            }
            length = letters.size();
            return;
        }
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
        if (palafitta) return ms / 40;
        return ms * (dialogue ? 330 : Math.max(200, length / 3 + 1)) / 1000;
    }

    void paint(Graphics2D g, long ms, boolean revealed) {
        g.drawImage(image, 0, 0, 480, 270, null);
        if (palafitta) {
            if (practice != null) {
                practice.paint(g);
            } else {
                animatePier(g, ms);
            }
            if (!revealed && revealing(ms)) {
                int[] next = letters.get((int) progress(ms));
                g.setColor(paper);
                g.fillRect(next[0], next[1], 437 - next[0], 20);
                for (int y = next[1] + 24; y <= 230; y += 24) {
                    g.fillRect(33, y, 404, 20);
                }
                g.fillRect(439, 244, 9, 6);
            }
            return;
        }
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

    // Solo mare aperto, lontano dai personaggi, dal pontile e dalle barre.
    private void animatePier(Graphics2D g, long ms) {
        water(g, 3, 83, 89, 140, ms);
        water(g, 311, 109, 34, 140, ms);
        water(g, 366, 109, 111, 169, ms);
        for (int[] star : STARS) {
            int x = star[0], y = star[1];
            double glow = Math.sin(ms / 760.0 + x);
            g.setColor(glow > .65 ? STAR_LIGHT : STAR_DIM);
            g.fillRect(x, y, 1, 1);
            if (glow > .97) {
                g.setColor(STAR_GLOW);
                g.fillRect(x - 1, y, 3, 1);
                g.fillRect(x, y - 1, 1, 3);
            }
        }
    }

    private static final int[][] STARS = {{17, 17}, {83, 8}, {296, 8}, {459, 12}};
    private static final Color STAR_LIGHT = new Color(0xfff5ce);
    private static final Color STAR_DIM = new Color(0xa699c8);
    private static final Color STAR_GLOW = new Color(0xdbc9e7);

    private void water(Graphics2D g, int x, int top, int width, int bottom, long ms) {
        for (int y = top; y < bottom; y += 3) {
            int shift = (int) Math.round(2 * Math.sin(ms / 590.0 + y * .42)
                    + Math.sin(ms / 940.0 + y * .19));
            strip(g, x, y, width, Math.min(3, bottom - y), shift);
        }
    }

    private void strip(Graphics2D g, int x, int y, int w, int h, int shift) {
        int iw = image.getWidth(), ih = image.getHeight();
        g.drawImage(image, x, y, x + w, y + h, (x + shift) * iw / 480,
                y * ih / 270, (x + shift + w) * iw / 480, (y + h) * ih / 270, null);
    }
}
