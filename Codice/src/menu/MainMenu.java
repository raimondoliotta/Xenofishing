package menu;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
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
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import facade.GameFacade;
import finale.Ending;
import finale.EndingPanel;
import finestra.Finestra;
import fishing.FishingPanel;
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
    private final PauseMenu pauseMenu;

    private Finestra frame;
    private JButton continueSwingButton;
    /** Schermata con i pulsanti del menu: si rimette quando si torna dal menu di pausa. */
    private JPanel menuPanel;
    /** Schermata provvisoria del menu di pausa (sfondo nero e pulsanti gia' esistenti). */
    private JPanel pausePanel;
    /** Pesca in corso: torna sullo schermo quando la pausa finisce. */
    private FishingPanel fishingPanel;

    public MainMenu() {
        newGameButton = new Button(NEW_GAME_LABEL);
        continueButton = new Button(CONTINUE_LABEL);
        exitButton = new Button(EXIT_LABEL);
        keybindingsButton = new Button(KEYBINDINGS_LABEL);

        newGameButton.subscribe(new NewGameListener(this));
        continueButton.subscribe(new ContinueListener(this));
        exitButton.subscribe(new ExitListener(this));
        keybindingsButton.subscribe(new KeybindingsListener(this));

        pauseMenu = new PauseMenu(this);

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
        frame.mostra(new IntroPanel(intro));
    }

    public void showFishing() {
        if (frame == null) return;
        fishingPanel = new FishingPanel(GameFacade.getInstance(), pauseMenu);
        fishingPanel.getVennyButton().subscribe(new VennyListener(this));
        frame.mostra(fishingPanel);
    }

    /** Mostra il finale al posto della Palafitta (US-17). Senza finestra non fa nulla. */
    public void showEnding(Ending ending) {
        if (frame == null) {
            return;
        }
        frame.mostra(new EndingPanel(ending));
    }

    /**
     * Mostra la schermata di pausa al posto della pesca (vedi {@link PauseMenu}).
     * Senza finestra (es. nei test) non fa nulla.
     */
    public void showPauseMenu() {
        if (frame == null) {
            return;
        }
        frame.mostra(pausePanel);
    }

    /** Toglie la schermata di pausa e rimette la pesca. Senza finestra non fa nulla. */
    public void hidePauseMenu() {
        if (frame == null || fishingPanel == null) {
            return;
        }
        frame.mostra(fishingPanel);
    }

    /** Torna alla schermata con i pulsanti del menu. Senza finestra non fa nulla. */
    public void showMainMenu() {
        if (frame == null) {
            return;
        }
        refresh();
        fishingPanel = null;
        frame.mostra(menuPanel);
    }

    /**
     * Apre il Fishdex della pesca, appena tornata sullo schermo dopo la pausa
     * (vedi {@link PauseMenu#openFishdex()}). Senza finestra (es. nei test) non fa nulla.
     */
    public void showFishdex() {
        if (frame == null || fishingPanel == null) {
            return;
        }
        fishingPanel.openFishdex();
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

    public PauseMenu getPauseMenu() {
        return pauseMenu;
    }

    // ------------------------- parte grafica -------------------------

    // Le misure valgono per una finestra 1280 x 720: SchermataPulsanti le adatta alle altre.

    /** Fattore di scala delle immagini dei pulsanti (864x240 -> 432x120). */
    private static final double SCALA_BOTTONI = 0.5;
    /** Nel menu di pausa i pulsanti con immagine sono la meta' di quelli del menu principale (216x60). */
    private static final double SCALA_PAUSA = SCALA_BOTTONI / 2;
    /** Pulsante di testo, per le voci senza immagine o se un'immagine manca. */
    private static final Dimension TESTO_NORMALE = new Dimension(200, 40);
    private static final int FONT_NORMALE = 16;
    /** Pulsante di testo del menu di pausa, meta' di quello normale (con 8 punti non si leggerebbe). */
    private static final Dimension TESTO_PAUSA = new Dimension(100, 20);
    private static final int FONT_PAUSA = 10;
    /** Immagine del bottone "Comandi" (se manca si usa un pulsante testuale). */
    private static final String IMMAGINE_COMANDI = "Keyboardsettings.jpeg";
    /** Larghezza in pixel del bottone "Comandi" (l'immagine sorgente e' 2048x2048). */
    private static final int LATO_COMANDI = 48;
    /** Ingrandendo la pixel art i pixel restano netti. */
    private static final Object NETTA = RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR;
    /** Per l'immagine di "Comandi", gia' sfumata da riduci. */
    private static final Object SFUMATA = RenderingHints.VALUE_INTERPOLATION_BILINEAR;

    private Finestra buildFrame() {
        Finestra f = new Finestra("Xeno Fishing");
        f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitButton.click(); // la X della finestra si comporta come "Esci"
            }
        });
        f.quandoPerdeIlFocus(() -> {
            pauseMenu.keyReleased();
            if (f.getSchermata() instanceof FishingPanel panel) {
                panel.onFocusLost();
            }
        });

        File cartella = Asset.trovaCartella("asset/menu");
        // Le immagini di Continua, Esci e Comandi servono anche alla schermata di pausa.
        BufferedImage immagineContinua = caricaImmagine(cartella, "bottone_continue.png");
        BufferedImage immagineEsci = caricaImmagine(cartella, "bottone_exit.png");
        BufferedImage immagineComandi = caricaImmagine(cartella, IMMAGINE_COMANDI);
        if (immagineComandi != null) {
            // Grande il doppio, cosi' resta nitida anche a schermo intero.
            immagineComandi = riduci(immagineComandi, 2 * LATO_COMANDI);
        }

        continueSwingButton = creaBottone(immagineContinua, SCALA_BOTTONI, NETTA, continueButton);
        menuPanel = new SchermataPulsanti(caricaSfondo(cartella, "sfondo_menu.gif"),
                creaBottone(immagineComandi, 0.5, SFUMATA, keybindingsButton),
                creaBottone(caricaImmagine(cartella, "bottone_new_game.png"),
                        SCALA_BOTTONI, NETTA, newGameButton),
                continueSwingButton,
                creaBottone(immagineEsci, SCALA_BOTTONI, NETTA, exitButton));

        pausePanel = creaSchermataPausa(immagineContinua, immagineEsci, immagineComandi);

        f.mostra(menuPanel);
        return f;
    }

    /**
     * Schermata provvisoria del menu di pausa: sfondo nero e gli stessi pulsanti del menu
     * principale (Continua ed Esci grandi la meta', Comandi nello stesso angolo), piu' Fishdex
     * e Menu principale. La grafica definitiva verra' dopo.
     */
    private JPanel creaSchermataPausa(BufferedImage continua, BufferedImage esci,
                                      BufferedImage comandi) {
        JLabel titolo = new JLabel("PAUSA");
        titolo.setFont(new Font("SansSerif", Font.BOLD, 36));
        titolo.setForeground(Color.WHITE);

        JPanel schermata = new SchermataPulsanti(null,
                creaBottone(comandi, 0.5, SFUMATA, pauseMenu.getKeybindingsButton()),
                titolo,
                creaBottone(continua, SCALA_PAUSA, NETTA, pauseMenu.getContinueButton()),
                // Fishdex e Menu principale non hanno un'immagine: pulsanti di testo.
                creaBottoneTesto(pauseMenu.getFishdexButton(), TESTO_PAUSA, FONT_PAUSA),
                creaBottoneTesto(pauseMenu.getMainMenuButton(), TESTO_PAUSA, FONT_PAUSA),
                creaBottone(esci, SCALA_PAUSA, NETTA, pauseMenu.getExitButton()));

        // Tasti fissi: P ed Esc chiudono la pausa anche da qui.
        PauseKeys.bind(schermata, pauseMenu::keyPressed, pauseMenu::keyReleased);
        return schermata;
    }

    /**
     * Crea il JButton grafico che inoltra il click al Button del modello.
     * L'immagine viene scalata di {@code fattore}; se manca ripiega su un normale pulsante testuale.
     *
     * @param interpolazione {@link #NETTA} o {@link #SFUMATA}
     */
    private JButton creaBottone(BufferedImage immagine, double fattore, Object interpolazione,
                                Button button) {
        if (immagine == null) {
            return creaBottoneTesto(button, TESTO_NORMALE, FONT_NORMALE);
        }
        JButton bottone = new JButton(new IconaScalabile(immagine, interpolazione));
        bottone.setRolloverIcon(new IconaScalabile(luminosita(immagine, 1.2f), interpolazione));
        bottone.setPressedIcon(new IconaScalabile(luminosita(immagine, 0.8f), interpolazione));
        bottone.setDisabledIcon(new IconaScalabile(disabilitata(immagine), interpolazione));
        bottone.setToolTipText(button.getLabel());
        bottone.setBorderPainted(false);
        bottone.setContentAreaFilled(false);
        bottone.setFocusPainted(false);
        bottone.setOpaque(false);
        bottone.setRolloverEnabled(true);
        bottone.setBorder(null);
        return collega(bottone, new Dimension((int) Math.round(immagine.getWidth() * fattore),
                (int) Math.round(immagine.getHeight() * fattore)), button);
    }

    /** Pulsante di testo grande {@code misura}, per le voci senza immagine (o se l'immagine manca). */
    private static JButton creaBottoneTesto(Button button, Dimension misura, int font) {
        JButton bottone = new JButton(button.getLabel());
        bottone.setFont(new Font("SansSerif", Font.PLAIN, font));
        // Senza margini il testo sta anche nei pulsanti piccoli del menu di pausa.
        bottone.setMargin(new Insets(0, 0, 0, 0));
        return collega(bottone, new Dimension(misura), button);
    }

    /** Misura a 1280 x 720; il click passa al Button del modello. */
    private static JButton collega(JButton bottone, Dimension misura, Button button) {
        bottone.setPreferredSize(misura);
        bottone.setEnabled(button.isEnabled());
        bottone.addActionListener(e -> button.click());
        return bottone;
    }

    /** Icona che riempie il pulsante: si adatta da sola quando la finestra cambia misura. */
    private record IconaScalabile(BufferedImage immagine, Object interpolazione) implements Icon {

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, interpolazione);
            g2.drawImage(immagine, 0, 0, c.getWidth(), c.getHeight(), null);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return immagine.getWidth();
        }

        @Override
        public int getIconHeight() {
            return immagine.getHeight();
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
