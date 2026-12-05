package intro;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

/**
 * Vista Swing dell'intro: mostra l'immagine corrente adattata al pannello.
 * Le schermate avanzano col timer, Esc le salta; Invio fa avanzare i dialoghi.
 */
public class IntroPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Durata di ogni schermata dell'intro. */
    public static final int DURATA_SCHERMATA_MS = 4000;

    private final transient Intro intro;
    private final transient Map<String, BufferedImage> cache = new HashMap<>();
    private final Timer timer;

    public IntroPanel(Intro intro) {
        this.intro = intro;
        setBackground(Color.BLACK);

        timer = new Timer(DURATA_SCHERMATA_MS, e -> esegui(intro::tick));
        timer.setRepeats(true);

        InputMap input = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        input.put(KeyStroke.getKeyStroke("ESCAPE"), "salta");
        input.put(KeyStroke.getKeyStroke("ENTER"), "avanti");
        getActionMap().put("salta", azione(intro::pressSkip));
        getActionMap().put("avanti", azione(intro::pressEnter));
    }

    /** Avvia l'avanzamento automatico delle schermate. */
    public void start() {
        if (intro.isInSchermate()) {
            timer.start();
        }
        repaint();
    }

    /** Esegue un input sull'intro, poi aggiorna timer e disegno. */
    private void esegui(Runnable input) {
        boolean eraInSchermate = intro.isInSchermate();
        input.run();
        if (!intro.isInSchermate()) {
            timer.stop();
        } else if (!eraInSchermate) {
            timer.restart();
        }
        repaint();
    }

    private AbstractAction azione(Runnable input) {
        return new AbstractAction() {
            private static final long serialVersionUID = 1L;

            @Override
            public void actionPerformed(ActionEvent e) {
                esegui(input);
            }
        };
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        String percorso = intro.current();
        if (percorso == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        BufferedImage img = carica(percorso);
        if (img != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g2.drawImage(img, 0, 0, getWidth(), getHeight(), null);
        }
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (intro.isInSchermate()) {
            disegnaSuggerimento(g2, "Press Esc to skip");
        }
        g2.dispose();
    }

    private void disegnaSuggerimento(Graphics2D g2, String testo) {
        g2.setFont(new Font("SansSerif", Font.PLAIN, 16));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, 140));
        g2.drawString(testo, getWidth() - fm.stringWidth(testo) - 20, getHeight() - 20);
    }

    private BufferedImage carica(String percorso) {
        return cache.computeIfAbsent(percorso, p -> {
            try {
                return ImageIO.read(new File(p));
            } catch (IOException e) {
                System.err.println("Impossibile caricare " + p + ": " + e.getMessage());
                return null;
            }
        });
    }
}
