package tutorial;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.*;
import menu.Button;
import facade.GameFacade;

public final class TutorialView extends JPanel {
    private final Button nextButton = new Button("Avanti");
    private final Button skipButton = new Button("Salta");
    private final JButton next = new JButton();
    private final JLabel portrait = new JLabel("", SwingConstants.CENTER);
    private final JLabel dialogue = new JLabel();
    private final Runnable onClose;
    private SlideIterator iterator;
    private Slide current;
    private int letters;
    private final Timer typing = new Timer(32, e -> {
        letters++;
        renderDialogue();
    });

    private void renderDialogue() {
        String text = current.dialogue();
        letters = Math.min(letters, text.length());
        dialogue.setText("<html><b>Capitan Venny</b><br>" + text.substring(0, letters) + "</html>");
        if (letters == text.length()) typing.stop();
    }

    @Override public void addNotify() {
        super.addNotify();
        if (current != null && letters < current.dialogue().length()) typing.start();
    }

    @Override public void removeNotify() {
        typing.stop();
        super.removeNotify();
    }

    public TutorialView(Runnable onClose) {
        super(new BorderLayout());
        this.onClose = onClose;
        setBackground(new Color(24, 28, 42));
        dialogue.setForeground(Color.WHITE);
        dialogue.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 24));
        dialogue.setBorder(BorderFactory.createEmptyBorder(16, 48, 16, 48));
        JPanel controls = new JPanel();
        JButton skip = new JButton(skipButton.getLabel());
        nextButton.subscribe(new NextSlideListener(this));
        skipButton.subscribe(new SkipTutorialListener(this));
        next.addActionListener(e -> {
            if (current != null && letters < current.dialogue().length()) {
                letters = current.dialogue().length();
                renderDialogue();
            } else {
                nextButton.click();
            }
        });
        skip.addActionListener(e -> skipButton.click());
        controls.add(skip);
        controls.add(next);
        add(portrait, BorderLayout.NORTH);
        add(dialogue, BorderLayout.CENTER);
        add(controls, BorderLayout.SOUTH);
    }

    public void start(SlideCollection slides) {
        iterator = slides.createIterator();
        showNext();
    }

    public void showNext() {
        if (iterator == null) return;
        if (!iterator.hasNext()) {
            close();
            return;
        }
        current = iterator.next();
        portrait.setIcon(new ImageIcon(current.getSlide()));
        letters = 0;
        renderDialogue();
        if (isDisplayable()) typing.restart();
        nextButton.setLabel(isLastSlide() ? "Inizia" : "Avanti");
        next.setText(nextButton.getLabel());
    }

    public Slide getCurrentSlide() { return current; }
    public boolean isLastSlide() { return iterator != null && !iterator.hasNext(); }
    public Button getNextButton() { return nextButton; }
    public Button getSkipButton() { return skipButton; }

    public void close() {
        if (iterator == null) return;
        GameFacade.getInstance().completeTutorial();
        iterator = null;
        typing.stop();
        current = null;
        onClose.run();
    }
}
