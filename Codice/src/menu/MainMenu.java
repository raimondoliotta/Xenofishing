package menu;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.awt.image.RescaleOp;
import java.io.File;
import java.io.IOException;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import facade.GameFacade;
import intro.Intro;
import intro.IntroPanel;
import risorse.Asset;

/**
 * Menu principale. La logica dei pulsanti (Button + listener) non dipende da Swing,
 * cosi' si puo' testare senza aprire finestre; la finestra viene creata solo da show().
 */
public class MainMenu {

    public static final String NEW_GAME_LABEL = "Nuova partita";
    public static final String CONTINUE_LABEL = "Continua";
    public static final String EXIT_LABEL = "Esci";
    public static final String KEYBINDINGS_LABEL = "Comandi";

    private final Button newGameButton;
    private final Button continueButton;
    private final Button exitButton;
    private final Button keybindingsButton;

    private JFrame frame;
    private JButton continueSwingButton;

    public MainMenu() {
        newGameButton = new Button(NEW_GAME_LABEL);
        continueButton = new Button(CONTINUE_LABEL);
        exitButton = new Button(EXIT_LABEL);
        keybindingsButton = new Button(KEYBINDINGS_LABEL);

        newGameButton.subscribe(new NewGameListener(this));
        continueButton.subscribe(new ContinueListener(this));
        exitButton.subscribe(new ExitListener(this));
        keybindingsButton.subscribe(new KeybindingsListener(this));

        refresh();
    }

    /** Crea e mostra la finestra Swing del menu. */
    public void show() {
        if (frame == null) {
            frame = buildFrame();
        }
        refresh();
        frame.setVisible(true);
    }

    /** @return true se l'utente accetta di sovrascrivere il salvataggio esistente. */
    public boolean showOverwriteConfirm() {
        int choice = JOptionPane.showConfirmDialog(frame,
                "Esiste gia' un salvataggio. Vuoi sovrascriverlo?",
                NEW_GAME_LABEL, JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    /** @return true se l'utente conferma di voler uscire. */
    public boolean showExitConfirm() {
        int choice = JOptionPane.showConfirmDialog(frame,
                "Vuoi davvero uscire dal gioco?",
                EXIT_LABEL, JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        return choice == JOptionPane.YES_OPTION;
    }

    /**
     * Mostra l'elenco dei comandi (vedi {@link Keybindings}).
     * Senza finestra (es. nei test) non fa nulla.
     */
    public void showKeybindings() {
        if (frame == null) {
            return;
        }
        StringBuilder testo = new StringBuilder("<html><table cellpadding='4'>");
        for (Map.Entry<String, String> comando : Keybindings.getAll().entrySet()) {
            testo.append("<tr><td><b>").append(comando.getKey()).append("</b></td><td>")
                    .append(comando.getValue()).append("</td></tr>");
        }
        testo.append("</table></html>");
        JOptionPane.showMessageDialog(frame, testo.toString(),
                KEYBINDINGS_LABEL, JOptionPane.INFORMATION_MESSAGE);
    }

    /** Aggiorna lo stato dei pulsanti: "Continua" attivo solo se esiste un salvataggio. */
    public void refresh() {
        continueButton.setEnabled(GameFacade.getInstance().hasExistingSave());
        if (continueSwingButton != null) {
            continueSwingButton.setEnabled(continueButton.isEnabled());
        }
    }

    /**
     * Mostra l'intro nella finestra del menu (al posto dei pulsanti).
     * Senza finestra (es. nei test) non fa nulla.
     */
    public void showIntro(Intro intro) {
        if (frame == null) {
            return;
        }
        IntroPanel panel = new IntroPanel(intro);
        panel.setPreferredSize(new Dimension(LARGHEZZA, ALTEZZA));
        mostraPannello(panel);
        panel.start();
    }

    /** Schermata provvisoria mostrata a fine intro, finche' il gioco non esiste. */
    public void showPlaceholder() {
        if (frame == null) {
            return;
        }
        JLabel scritta = new JLabel("Gioco in costruzione", SwingConstants.CENTER);
        scritta.setFont(new Font("SansSerif", Font.BOLD, 36));
        scritta.setForeground(Color.WHITE);
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK);
        panel.setPreferredSize(new Dimension(LARGHEZZA, ALTEZZA));
        panel.add(scritta);
        mostraPannello(panel);
    }

    private void mostraPannello(JPanel panel) {
        frame.setContentPane(panel);
        frame.revalidate();
        frame.repaint();
        panel.requestFocusInWindow();
    }

    public Button getNewGameButton() {
        return newGameButton;
    }

    public Button getContinueButton() {
        return continueButton;
    }

    public Button getExitButton() {
        return exitButton;
    }

    public Button getKeybindingsButton() {
        return keybindingsButton;
    }

    // ------------------------- parte grafica -------------------------

    private static final int LARGHEZZA = 1280;
    private static final int ALTEZZA = 720;
    /** Fattore di scala delle immagini dei pulsanti (864x240 -> 432x120). */
    private static final double SCALA_BOTTONI = 0.5;
    private static final int SPAZIO_BOTTONI = 20;
    /** Distanza del bottone "Comandi" dai bordi in basso a destra. */
    private static final int MARGINE_ANGOLO = 20;
    /** Immagine del bottone "Comandi" (se manca si usa un pulsante testuale). */
    private static final String IMMAGINE_COMANDI = "Keyboardsettings.jpeg";
    /** Larghezza in pixel del bottone "Comandi" (l'immagine sorgente e' 2048x2048). */
    private static final int LATO_COMANDI = 48;

    private JFrame buildFrame() {
        JFrame f = new JFrame("Xeno Fishing");
        f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitButton.click(); // la X della finestra si comporta come "Esci"
            }
        });
        f.setResizable(false);

        File cartella = Asset.trovaCartella("asset/menu");
        JPanel sfondo = new SfondoPanel(caricaSfondo(cartella, "sfondo_menu.gif"));
        sfondo.setPreferredSize(new Dimension(LARGHEZZA, ALTEZZA));
        sfondo.setLayout(new GridBagLayout());

        JPanel colonna = new JPanel();
        colonna.setOpaque(false);
        colonna.setLayout(new BoxLayout(colonna, BoxLayout.Y_AXIS));

        continueSwingButton = creaBottone(caricaImmagine(cartella, "bottone_continue.png"),
                SCALA_BOTTONI, continueButton);

        colonna.add(creaBottone(caricaImmagine(cartella, "bottone_new_game.png"),
                SCALA_BOTTONI, newGameButton));
        colonna.add(Box.createVerticalStrut(SPAZIO_BOTTONI));
        colonna.add(continueSwingButton);
        colonna.add(Box.createVerticalStrut(SPAZIO_BOTTONI));
        colonna.add(creaBottone(caricaImmagine(cartella, "bottone_exit.png"),
                SCALA_BOTTONI, exitButton));

        // Colonna e bottone "Comandi" condividono l'unica cella, che occupa tutto lo sfondo:
        // la colonna resta centrata, il bottone va nell'angolo in basso a destra.
        GridBagConstraints cella = new GridBagConstraints();
        cella.gridx = 0;
        cella.gridy = 0;
        cella.weightx = 1;
        cella.weighty = 1;

        cella.anchor = GridBagConstraints.CENTER;
        sfondo.add(colonna, cella);

        cella.anchor = GridBagConstraints.LAST_LINE_END;
        cella.insets = new Insets(0, 0, MARGINE_ANGOLO, MARGINE_ANGOLO);
        BufferedImage immagineComandi = caricaImmagine(cartella, IMMAGINE_COMANDI);
        if (immagineComandi != null) {
            immagineComandi = riduci(immagineComandi, LATO_COMANDI);
        }
        sfondo.add(creaBottone(immagineComandi, 1.0, keybindingsButton), cella);

        f.setContentPane(sfondo);
        f.pack();
        f.setLocationRelativeTo(null);
        return f;
    }

    /**
     * Crea il JButton grafico che inoltra il click al Button del modello.
     * L'immagine viene scalata di {@code fattore}; se manca ripiega su un normale pulsante testuale.
     */
    private JButton creaBottone(BufferedImage immagine, double fattore, Button button) {
        JButton bottone;
        if (immagine == null) {
            bottone = new JButton(button.getLabel());
            bottone.setFont(new Font("SansSerif", Font.PLAIN, 16));
            Dimension d = new Dimension(200, 40);
            bottone.setPreferredSize(d);
            bottone.setMaximumSize(d);
        } else {
            BufferedImage base = scala(immagine, fattore);
            bottone = new JButton(new ImageIcon(base));
            bottone.setRolloverIcon(new ImageIcon(luminosita(base, 1.2f)));
            bottone.setPressedIcon(new ImageIcon(luminosita(base, 0.8f)));
            bottone.setDisabledIcon(new ImageIcon(disabilitata(base)));
            bottone.setToolTipText(button.getLabel());
            bottone.setBorderPainted(false);
            bottone.setContentAreaFilled(false);
            bottone.setFocusPainted(false);
            bottone.setOpaque(false);
            bottone.setRolloverEnabled(true);
            bottone.setBorder(null);
            Dimension d = new Dimension(base.getWidth(), base.getHeight());
            bottone.setPreferredSize(d);
            bottone.setMaximumSize(d);
        }
        bottone.setAlignmentX(JComponent.CENTER_ALIGNMENT);
        bottone.setEnabled(button.isEnabled());
        bottone.addActionListener(e -> button.click());
        return bottone;
    }

    /** Pannello che disegna lo sfondo (GIF animata) adattato alla finestra. */
    private static final class SfondoPanel extends JPanel {

        private static final long serialVersionUID = 1L;
        private final transient Image immagine;

        SfondoPanel(Image immagine) {
            this.immagine = immagine;
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (immagine == null) {
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            // "this" come ImageObserver: Swing ridisegna a ogni frame della GIF
            g2.drawImage(immagine, 0, 0, getWidth(), getHeight(), this);
            g2.dispose();
        }
    }

    // ------------------------- caricamento immagini -------------------------

    private static BufferedImage caricaImmagine(File cartella, String nome) {
        if (cartella == null) {
            return null;
        }
        try {
            return ImageIO.read(new File(cartella, nome));
        } catch (IOException e) {
            System.err.println("Impossibile caricare " + nome + ": " + e.getMessage());
            return null;
        }
    }

    /** Le GIF animate vanno caricate col Toolkit: ImageIO leggerebbe solo il primo frame. */
    private static Image caricaSfondo(File cartella, String nome) {
        if (cartella == null) {
            return null;
        }
        File file = new File(cartella, nome);
        return file.isFile() ? Toolkit.getDefaultToolkit().createImage(file.getPath()) : null;
    }

    /** Ridimensiona senza sfumare i pixel (pixel art). */
    private static BufferedImage scala(BufferedImage src, double fattore) {
        int w = (int) Math.round(src.getWidth() * fattore);
        int h = (int) Math.round(src.getHeight() * fattore);
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    /**
     * Riduce di molto un'immagine grande alla larghezza data (proporzioni invariate),
     * mediando i pixel: con riduzioni forti il nearest neighbor deformerebbe il disegno.
     */
    private static BufferedImage riduci(BufferedImage src, int larghezza) {
        int altezza = (int) Math.round(src.getHeight() * (double) larghezza / src.getWidth());
        BufferedImage out = new BufferedImage(larghezza, altezza, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.drawImage(src.getScaledInstance(larghezza, altezza, Image.SCALE_AREA_AVERAGING), 0, 0, null);
        g.dispose();
        return out;
    }

    /** Schiarisce (>1) o scurisce (<1) i colori lasciando invariata la trasparenza. */
    private static BufferedImage luminosita(BufferedImage src, float fattore) {
        RescaleOp op = new RescaleOp(new float[] {fattore, fattore, fattore, 1f},
                new float[] {0f, 0f, 0f, 0f}, null);
        return op.filter(src, null);
    }

    /** Versione grigia e semitrasparente per il pulsante disabilitato. */
    private static BufferedImage disabilitata(BufferedImage src) {
        BufferedImage grigia = new BufferedImage(src.getWidth(), src.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < src.getHeight(); y++) {
            for (int x = 0; x < src.getWidth(); x++) {
                int argb = src.getRGB(x, y);
                int a = (argb >>> 24) & 0xFF;
                int r = (argb >> 16) & 0xFF;
                int gr = (argb >> 8) & 0xFF;
                int b = argb & 0xFF;
                int l = (r * 30 + gr * 59 + b * 11) / 100;
                grigia.setRGB(x, y, (a << 24) | (l << 16) | (l << 8) | l);
            }
        }
        BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(),
                BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.6f));
        g.drawImage(grigia, 0, 0, null);
        g.dispose();
        return out;
    }
}
