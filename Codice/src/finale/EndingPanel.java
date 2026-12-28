package finale;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import finestra.AreaGioco;
import risorse.Asset;

/**
 * Vista Swing del finale: disegna la scena corrente sulla griglia 480 x 270 del gioco.
 * Invio o un clic fanno andare avanti.
 */
public final class EndingPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int WIDTH_PX = 480;
    private static final int HEIGHT_PX = 270;
    private static final int TEXT_WIDTH = 420;
    private static final Color INK = new Color(24, 28, 42);
    private static final Color GOLD = new Color(255, 205, 103);
    private static final Color CREAM = new Color(255, 247, 217);
    private static final Color CORAL = new Color(255, 127, 114);
    private static final Color BRASS = new Color(154, 87, 52);
    private static final Font TEXT = new Font(Font.MONOSPACED, Font.BOLD, 12);
    private static final Font SMALL = new Font(Font.MONOSPACED, Font.BOLD, 10);

    private final transient Ending ending;
    private final transient BufferedImage canvas =
            new BufferedImage(WIDTH_PX, HEIGHT_PX, BufferedImage.TYPE_INT_RGB);
    private final transient BufferedImage claudio = sprite("Claudio_Laterale.png");
    private final transient BufferedImage venny = sprite("Captain_Venny_Laterale.png");
    private final Timer animation = new Timer(40, e -> repaint());
    private long started = System.nanoTime();
    private boolean saveFailed;

    public EndingPanel(Ending ending) {
        this.ending = ending;
        setPreferredSize(new Dimension(AreaGioco.LARGHEZZA, AreaGioco.ALTEZZA));
        setBackground(Color.BLACK);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (e.getButton() == MouseEvent.BUTTON1) {
                    advance();
                }
            }
        });
        // Al rilascio: tenere premuto Invio non fa scorrere tutte le scene.
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke("released ENTER"), "avanti");
        getActionMap().put("avanti", new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                advance();
            }
        });
    }

    private void advance() {
        EndingScene before = ending.current();
        try {
            ending.pressEnter();
            saveFailed = false;
        } catch (UncheckedIOException error) {
            saveFailed = true; // il dialogo resta sull'ultima battuta: si puo' riprovare
            System.err.println(error.getMessage());
        }
        EndingScene after = ending.current();
        if (before != null && after != null && before.setting() != after.setting()) {
            started = System.nanoTime();
        }
        repaint();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        animation.start();
    }

    @Override
    public void removeNotify() {
        animation.stop();
        super.removeNotify();
    }

    private static BufferedImage sprite(String name) {
        File folder = Asset.trovaCartella("asset/personaggi");
        if (folder == null) {
            return null;
        }
        try {
            return ImageIO.read(new File(folder, name));
        } catch (IOException e) {
            System.err.println("Impossibile caricare " + name + ": " + e.getMessage());
            return null;
        }
    }

    // ------------------------- disegno -------------------------

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        EndingScene scene = ending.current();
        if (scene == null) {
            return;
        }
        int time = (int) ((System.nanoTime() - started) / 1_000_000);
        Graphics2D g = canvas.createGraphics();
        switch (scene.setting()) {
            case PALAFITTA -> drawPier(g, time, false);
            case RAZZO -> drawPier(g, time, true);
            case SPAZIO -> drawSpace(g, time);
            case TERRA -> drawEarth(g);
        }
        drawText(g, scene);
        g.dispose();

        Graphics2D output = (Graphics2D) graphics.create();
        output.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        output.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
        output.dispose();
    }

    private void drawPier(Graphics2D g, int time, boolean assembled) {
        bands(g, 0, 110, new Color(30, 20, 74), new Color(233, 142, 122));
        stars(g, 45);
        bands(g, 110, HEIGHT_PX, new Color(98, 196, 196), new Color(22, 56, 100));
        g.setColor(new Color(190, 235, 230));
        for (int i = 0; i < 40; i++) {
            g.fillRect((i * 67 + time / 120) % WIDTH_PX, 116 + i * 29 % 80, 7, 1);
        }
        g.setColor(new Color(94, 55, 38));
        for (int x = 20; x < WIDTH_PX; x += 48) {
            g.fillRect(x, 182, 5, 50);
        }
        g.setColor(BRASS);
        g.fillRect(0, 174, WIDTH_PX, 9);
        g.setColor(new Color(196, 132, 82));
        g.fillRect(0, 174, WIDTH_PX, 2);
        if (assembled) {
            drawRocket(g, 330, 174);
        } else {
            drawWreck(g);
        }
        person(g, venny, 120, 174, false);
        person(g, claudio, 200, 174, false);
    }

    /** I resti della nave prima dell'assemblaggio. */
    private static void drawWreck(Graphics2D g) {
        g.setColor(INK);
        g.fillRect(294, 146, 38, 28);
        g.fillRect(338, 156, 26, 18);
        g.fillRect(370, 150, 24, 24);
        g.setColor(new Color(215, 222, 235));
        g.fillRect(296, 148, 34, 24);
        g.setColor(CORAL);
        g.fillPolygon(new int[]{340, 362, 351}, new int[]{172, 172, 158}, 3);
        g.setColor(new Color(122, 137, 168));
        g.fillRect(372, 152, 20, 20);
        g.setColor(new Color(92, 190, 220));
        g.fillOval(306, 153, 13, 13);
    }

    /** @param bottom linea su cui poggia il razzo */
    private static void drawRocket(Graphics2D g, int x, int bottom) {
        int top = bottom - 116;
        g.setColor(INK);
        g.fillPolygon(new int[]{x - 20, x, x + 20}, new int[]{top + 34, top - 2, top + 34}, 3);
        g.fillRect(x - 20, top + 32, 40, 74);
        g.fillPolygon(new int[]{x - 36, x - 18, x - 18}, new int[]{bottom, top + 66, bottom}, 3);
        g.fillPolygon(new int[]{x + 36, x + 18, x + 18}, new int[]{bottom, top + 66, bottom}, 3);
        g.setColor(CORAL);
        g.fillPolygon(new int[]{x - 17, x, x + 17}, new int[]{top + 32, top + 3, top + 32}, 3);
        g.fillPolygon(new int[]{x - 32, x - 20, x - 20}, new int[]{bottom - 2, top + 74, bottom - 2}, 3);
        g.fillPolygon(new int[]{x + 32, x + 20, x + 20}, new int[]{bottom - 2, top + 74, bottom - 2}, 3);
        g.setColor(new Color(215, 222, 235));
        g.fillRect(x - 18, top + 34, 36, 70);
        g.setColor(new Color(160, 173, 199));
        g.fillRect(x + 9, top + 34, 9, 70);
        g.setColor(BRASS);
        g.fillRect(x - 18, top + 76, 36, 4);
        g.setColor(INK);
        g.fillOval(x - 11, top + 44, 22, 22);
        g.setColor(new Color(92, 190, 220));
        g.fillOval(x - 8, top + 47, 16, 16);
        g.setColor(INK);
        g.fillRect(x - 11, bottom - 12, 22, 12);
    }

    private static void drawSpace(Graphics2D g, int time) {
        g.setColor(new Color(12, 12, 34));
        g.fillRect(0, 0, WIDTH_PX, HEIGHT_PX);
        stars(g, HEIGHT_PX);
        g.setColor(new Color(33, 88, 128));
        g.fillOval(40, 150, 400, 400);
        g.setColor(new Color(62, 146, 164));
        g.fillOval(52, 158, 376, 376);
        // Il razzo sale per due secondi e mezzo, poi resta in volo.
        int bottom = 260 - Math.min(time, 2500) * 100 / 2500;
        int flame = 16 + time / 80 % 3 * 5;
        g.setColor(CORAL);
        g.fillPolygon(new int[]{230, 250, 240}, new int[]{bottom, bottom, bottom + flame + 8}, 3);
        g.setColor(GOLD);
        g.fillPolygon(new int[]{234, 246, 240}, new int[]{bottom, bottom, bottom + flame}, 3);
        drawRocket(g, 240, bottom);
    }

    private void drawEarth(Graphics2D g) {
        bands(g, 0, 150, new Color(92, 170, 226), new Color(214, 238, 246));
        g.setColor(GOLD);
        g.fillOval(388, 22, 38, 38);
        g.setColor(CREAM);
        for (int[] cloud : new int[][]{{70, 38}, {210, 24}, {300, 62}}) {
            g.fillRect(cloud[0], cloud[1], 44, 7);
            g.fillRect(cloud[0] + 9, cloud[1] - 5, 24, 5);
        }
        g.setColor(new Color(96, 160, 98));
        g.fillOval(-60, 112, 320, 160);
        g.fillOval(200, 120, 360, 160);
        g.setColor(new Color(74, 134, 82));
        g.fillRect(0, 170, WIDTH_PX, 100);
        // La casa di Claudio.
        g.setColor(INK);
        g.fillRect(308, 116, 84, 60);
        g.fillPolygon(new int[]{298, 402, 350}, new int[]{118, 118, 80}, 3);
        g.setColor(CREAM);
        g.fillRect(310, 118, 80, 56);
        g.setColor(CORAL);
        g.fillPolygon(new int[]{303, 397, 350}, new int[]{116, 116, 83}, 3);
        g.setColor(BRASS);
        g.fillRect(341, 142, 18, 32);
        g.setColor(new Color(92, 190, 220));
        g.fillRect(318, 130, 14, 13);
        g.fillRect(368, 130, 14, 13);
        // La famiglia lo aspetta davanti alla porta.
        relative(g, 272, 40, new Color(196, 92, 128), new Color(92, 48, 38));
        relative(g, 291, 26, GOLD, new Color(134, 56, 38));
        person(g, claudio, 210, 176, true);
    }

    private static void relative(Graphics2D g, int x, int height, Color clothes, Color hair) {
        int top = 176 - height;
        g.setColor(INK);
        g.fillRect(x - 6, top - 1, 13, height + 1);
        g.setColor(hair);
        g.fillRect(x - 5, top, 11, 5);
        g.setColor(new Color(166, 112, 86));
        g.fillRect(x - 4, top + 5, 9, 6);
        g.setColor(clothes);
        g.fillRect(x - 5, top + 11, 11, height - 16);
        g.setColor(new Color(58, 66, 110));
        g.fillRect(x - 4, 171, 3, 5);
        g.fillRect(x + 2, 171, 3, 5);
    }

    private static void person(Graphics2D g, BufferedImage image, int x, int bottom, boolean mirrored) {
        if (image == null) {
            return;
        }
        int height = 88;
        int width = image.getWidth() * height / image.getHeight();
        if (mirrored) {
            g.drawImage(image, x + width / 2, bottom - height, -width, height, null);
        } else {
            g.drawImage(image, x - width / 2, bottom - height, width, height, null);
        }
    }

    private static void bands(Graphics2D g, int from, int to, Color first, Color last) {
        int count = 10;
        for (int i = 0; i < count; i++) {
            int y = from + (to - from) * i / count;
            g.setColor(new Color(mix(first.getRed(), last.getRed(), i, count),
                    mix(first.getGreen(), last.getGreen(), i, count),
                    mix(first.getBlue(), last.getBlue(), i, count)));
            g.fillRect(0, y, WIDTH_PX, to - y);
        }
    }

    private static int mix(int first, int last, int step, int count) {
        return first + (last - first) * step / (count - 1);
    }

    private static void stars(Graphics2D g, int height) {
        g.setColor(CREAM);
        for (int i = 0; i < 60; i++) {
            g.fillRect((i * i * 37 + i * 101) % WIDTH_PX, (i * i * 23 + i * 59) % height, 1 + i % 7 / 6, 1);
        }
    }

    private void drawText(Graphics2D g, EndingScene scene) {
        box(g, 16, 200, 448, 62);
        if (!scene.speaker().isEmpty()) {
            g.setFont(SMALL);
            box(g, 26, 189, g.getFontMetrics().stringWidth(scene.speaker()) + 18, 18);
            g.setColor(GOLD);
            g.drawString(scene.speaker(), 35, 201);
        }
        g.setFont(TEXT);
        g.setColor(CREAM);
        int y = 221;
        for (String line : wrap(scene.text(), g.getFontMetrics())) {
            g.drawString(line, 30, y);
            y += 15;
        }
        String hint = saveFailed ? "Errore salvataggio. Invio per riprovare" : "Invio per continuare";
        g.setFont(SMALL);
        g.setColor(saveFailed ? CORAL : GOLD);
        g.drawString(hint, 452 - g.getFontMetrics().stringWidth(hint), 255);
    }

    private static void box(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(BRASS);
        g.fillRect(x, y, width, height);
        g.setColor(INK);
        g.fillRect(x + 2, y + 2, width - 4, height - 4);
    }

    private static List<String> wrap(String text, FontMetrics metrics) {
        List<String> lines = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            if (line.length() > 0 && metrics.stringWidth(line + " " + word) > TEXT_WIDTH) {
                lines.add(line.toString());
                line.setLength(0);
            }
            if (line.length() > 0) {
                line.append(' ');
            }
            line.append(word);
        }
        lines.add(line.toString());
        return lines;
    }
}
