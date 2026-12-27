package menu;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractButton;
import javax.swing.JComponent;
import javax.swing.JPanel;

import finestra.AreaGioco;

/**
 * Schermata con una colonna di elementi al centro e il bottone "Comandi" nell'angolo in basso
 * a destra: menu principale e menu di pausa. Le misure valgono per una finestra 1280 x 720;
 * quando la finestra cambia, pulsanti, spazi e scritte si scalano tutti insieme.
 */
public final class SchermataPulsanti extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int SPAZIO = 20;
    /** Distanza del bottone "Comandi" dai bordi in basso a destra. */
    private static final int MARGINE_ANGOLO = 20;
    /** Le scritte non scendono sotto questi punti: in una finestra piccola non si leggerebbero. */
    private static final float FONT_MINIMO = 10;

    private final transient Image sfondo;
    private final transient List<Elemento> colonna = new ArrayList<>();
    private final transient Elemento comandi;

    /**
     * @param sfondo  immagine adattata alla schermata, oppure null per lo sfondo nero
     * @param comandi bottone nell'angolo in basso a destra
     * @param colonna elementi al centro, dall'alto in basso
     */
    public SchermataPulsanti(Image sfondo, JComponent comandi, JComponent... colonna) {
        super(null);
        setBackground(Color.BLACK);
        this.sfondo = sfondo;
        for (JComponent componente : colonna) {
            this.colonna.add(new Elemento(componente));
            add(componente);
        }
        this.comandi = new Elemento(comandi);
        add(comandi);
    }

    @Override
    public void doLayout() {
        double scala = getWidth() / (double) AreaGioco.LARGHEZZA;
        int spazio = (int) Math.round(SPAZIO * scala);
        int altezza = spazio * (colonna.size() - 1);
        for (Elemento e : colonna) {
            e.ridimensiona(scala);
            altezza += e.componente.getHeight();
        }
        int y = (getHeight() - altezza) / 2;
        for (Elemento e : colonna) {
            int x = (int) Math.round((getWidth() - e.componente.getWidth()) / 2.0);
            e.componente.setLocation(x, y);
            y += e.componente.getHeight() + spazio;
        }

        int margine = (int) Math.round(MARGINE_ANGOLO * scala);
        comandi.ridimensiona(scala);
        comandi.componente.setLocation(getWidth() - margine - comandi.componente.getWidth(),
                getHeight() - margine - comandi.componente.getHeight());
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (sfondo == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        // "this" come ImageObserver: Swing ridisegna a ogni frame della GIF
        g2.drawImage(sfondo, 0, 0, getWidth(), getHeight(), this);
        g2.dispose();
    }

    /** Un componente con la misura e il carattere che ha a 1280 x 720. */
    private static final class Elemento {

        private final JComponent componente;
        private final Dimension misura;
        private final Font font;

        Elemento(JComponent componente) {
            this.componente = componente;
            this.misura = componente.getPreferredSize();
            this.font = componente.getFont();
        }

        void ridimensiona(double scala) {
            double s = scala;
            if (!(componente instanceof AbstractButton bottone && bottone.getIcon() != null)) {
                s = Math.max(scala, FONT_MINIMO / font.getSize2D());
                Font nuovo = font.deriveFont((float) (font.getSize2D() * s));
                if (!nuovo.equals(componente.getFont())) {
                    componente.setFont(nuovo);
                }
            }
            if (componente.isPreferredSizeSet()) {
                componente.setSize((int) Math.round(misura.width * s),
                        (int) Math.round(misura.height * s));
            } else {
                // Un'etichetta si misura da sola con il nuovo carattere, cosi' non viene tagliata.
                componente.setSize(componente.getPreferredSize());
            }
        }
    }
}
