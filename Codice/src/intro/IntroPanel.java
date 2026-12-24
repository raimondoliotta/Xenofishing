package intro;

import java.awt.Color;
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
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.Timer;

import finestra.AreaGioco;

/**
 * Vista Swing dell'intro: mostra l'immagine corrente adattata al pannello.
 * Le schermate avanzano col timer, Esc le salta; Invio fa avanzare i dialoghi.
 */
public class IntroPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Durata di ogni schermata dell'intro. */
    public static final int DURATA_SCHERMATA_MS = 4000;

    private final transient Intro intro;
    private AnimatedSlide slide;
    private String path;
    private long started;
    private boolean revealed;
    private final Timer animation = new Timer(40, e -> repaint());
    private final Timer timer;

    public IntroPanel(Intro intro) {
        this.intro = intro;
        setBackground(Color.BLACK);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                if (event.getButton() != MouseEvent.BUTTON1 || slide == null || !path.equals(intro.current())) {
                    return;
                }
                if (slide.practiceClick()) {
                    revealed = true;
                    repaint();
                }
            }
        });

        timer = new Timer(DURATA_SCHERMATA_MS, e -> esegui(intro::tick));
        timer.setRepeats(true);

        InputMap input = getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        input.put(KeyStroke.getKeyStroke("ESCAPE"), "salta");
        input.put(KeyStroke.getKeyStroke("ENTER"), "avanti");
        getActionMap().put("salta", azione(intro::pressSkip));
        getActionMap().put("avanti", azione(() -> {
            if (!intro.isInSchermate() && slide != null && !revealed && slide.revealing(elapsed())) {
                revealed = true;
            } else {
                intro.pressEnter();
            }
        }));
    }

    /** Le animazioni e l'avanzamento automatico partono quando il pannello va sullo schermo. */
    @Override public void addNotify() {
        super.addNotify();
        animation.start();
        if (intro.isInSchermate()) {
            timer.start();
        }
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
        if (!percorso.equals(path)) {
            path = percorso;
            BufferedImage img = carica(percorso);
            slide = img == null ? null : new AnimatedSlide(img, !intro.isInSchermate(),
                    new File(percorso).getName().startsWith("dialogo_palafitta_"),
                    new File(percorso).getName().equals("dialogo_palafitta_04.png"));
            started = System.nanoTime();
            revealed = false;
        }
        if (slide != null) {
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            Graphics2D scene = (Graphics2D) g2.create();
            scene.scale(getWidth() / 480.0, getHeight() / 270.0);
            slide.paint(scene, elapsed(), revealed);
            scene.dispose();
        }
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        if (intro.isInSchermate()) {
            disegnaSuggerimento(g2, "Press Esc to skip");
        }
        g2.dispose();
    }

    private void disegnaSuggerimento(Graphics2D g2, String testo) {
        // 16 punti a 20 pixel dal bordo nella finestra iniziale, in proporzione nelle altre.
        double scala = getWidth() / (double) AreaGioco.LARGHEZZA;
        int margine = (int) Math.round(20 * scala);
        g2.setFont(new Font("SansSerif", Font.PLAIN, (int) Math.max(10, Math.round(16 * scala))));
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(new Color(255, 255, 255, 140));
        g2.drawString(testo, getWidth() - fm.stringWidth(testo) - margine, getHeight() - margine);
    }

    private BufferedImage carica(String percorso) {
            try {
                return ImageIO.read(new File(percorso));
            } catch (IOException e) {
                System.err.println("Impossibile caricare " + percorso + ": " + e.getMessage());
                return null;
            }
    }

    private long elapsed() { return (System.nanoTime() - started) / 1_000_000; }

    @Override public void removeNotify() {
        timer.stop();
        animation.stop();
        super.removeNotify();
    }
}
