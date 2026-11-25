package menu;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import facade.GameFacade;

/**
 * Menu principale. La logica dei pulsanti (Button + listener) non dipende da Swing,
 * cosi' si puo' testare senza aprire finestre; la finestra viene creata solo da show().
 */
public class MainMenu {

    public static final String NEW_GAME_LABEL = "Nuova partita";
    public static final String CONTINUE_LABEL = "Continua";
    public static final String EXIT_LABEL = "Esci";

    private final Button newGameButton;
    private final Button continueButton;
    private final Button exitButton;

    private JFrame frame;
    private JButton continueSwingButton;

    public MainMenu() {
        newGameButton = new Button(NEW_GAME_LABEL);
        continueButton = new Button(CONTINUE_LABEL);
        exitButton = new Button(EXIT_LABEL);

        newGameButton.subscribe(new NewGameListener(this));
        continueButton.subscribe(new ContinueListener(this));
        exitButton.subscribe(new ExitListener(this));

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

    /** Aggiorna lo stato dei pulsanti: "Continua" attivo solo se esiste un salvataggio. */
    public void refresh() {
        continueButton.setEnabled(GameFacade.getInstance().hasExistingSave());
        if (continueSwingButton != null) {
            continueSwingButton.setEnabled(continueButton.isEnabled());
        }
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

    // ------------------------- parte grafica -------------------------

    private JFrame buildFrame() {
        JFrame f = new JFrame("Xeno Fishing");
        f.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        f.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                exitButton.click(); // la X della finestra si comporta come "Esci"
            }
        });
        f.setSize(400, 350);
        f.setLocationRelativeTo(null);
        f.setResizable(false);

        JPanel pannello = new JPanel();
        pannello.setLayout(new BoxLayout(pannello, BoxLayout.Y_AXIS));
        pannello.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));

        JLabel titolo = new JLabel("XENO FISHING");
        titolo.setFont(new Font("SansSerif", Font.BOLD, 28));
        titolo.setAlignmentX(Component.CENTER_ALIGNMENT);

        continueSwingButton = creaBottone(continueButton);

        pannello.add(titolo);
        pannello.add(Box.createVerticalStrut(30));
        pannello.add(creaBottone(newGameButton));
        pannello.add(Box.createVerticalStrut(15));
        pannello.add(continueSwingButton);
        pannello.add(Box.createVerticalStrut(15));
        pannello.add(creaBottone(exitButton));

        f.add(pannello);
        return f;
    }

    /** Crea il JButton grafico che inoltra il click al Button del modello. */
    private JButton creaBottone(Button button) {
        JButton bottone = new JButton(button.getLabel());
        bottone.setAlignmentX(Component.CENTER_ALIGNMENT);
        bottone.setMaximumSize(new Dimension(200, 40));
        bottone.setFont(new Font("SansSerif", Font.PLAIN, 16));
        bottone.setEnabled(button.isEnabled());
        bottone.addActionListener(e -> button.click());
        return bottone;
    }
}
