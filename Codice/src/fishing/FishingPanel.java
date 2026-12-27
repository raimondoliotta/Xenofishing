package fishing;

import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.IntSupplier;
import javax.swing.AbstractAction;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import facade.GameFacade;
import menu.PauseKeys;
import menu.PauseMenu;
import fishdex.FishdexView;
import partita.FishdexComponent;
import partita.Zone;

/** Gli input e il disegno sono serializzati sul thread di Swing. */
public final class FishingPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    static final int WIDTH_PX = 480;
    static final int HEIGHT_PX = 270;
    static final Rectangle PAUSE_BUTTON = new Rectangle(391, 9, 79, 21);

    private final GameFacade facade;
    private final PauseMenu pauseMenu;
    private final FishingMinigame minigame;
    private final FishingScene scene;
    private final IntSupplier waitMs;
    private final Timer timer = new Timer(16, e -> onFrame());
    private final BufferedImage canvas = new BufferedImage(WIDTH_PX, HEIGHT_PX, BufferedImage.TYPE_INT_RGB);
    private final Zone zone;
    private boolean pressed;
    private boolean mapOpen;
    private FishdexView fishdex;
    private boolean resumeAfterClose;
    private final NewSpeciesNotifier notifier = new NewSpeciesNotifier();
    private boolean saveFailed;
    private long castTime;
    private long catchTime;

    /** Pesca senza menu principale (SoloPesca): la pausa mostra solo la scritta "IN PAUSA". */
    public FishingPanel(GameFacade facade) {
        this(facade, new PauseMenu());
    }

    /** Pesca con il menu di pausa del menu principale (US-18) e gli eventi casuali (US-12). */
    public FishingPanel(GameFacade facade, PauseMenu pauseMenu) {
        this(facade, GameClock.system(), () -> ThreadLocalRandom.current().nextInt(1400, 4001),
                pauseMenu, new SeaEventGenerator(() -> ThreadLocalRandom.current().nextInt(100)));
    }

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs) {
        this(facade, clock, waitMs, new PauseMenu());
    }

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs, PauseMenu pauseMenu) {
        this(facade, clock, waitMs, pauseMenu, SeaEventGenerator.alwaysCalm());
    }

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs, PauseMenu pauseMenu,
                        SeaEventGenerator seaEvents) {
        this.facade = facade;
        this.waitMs = waitMs;
        this.pauseMenu = pauseMenu;
        scene = new FishingScene();
        minigame = facade.openMinigame(clock, notifier, seaEvents);
        zone = facade.getCurrentGame().getZone();
        setPreferredSize(new Dimension(1280, 720));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e) || pressed) return;
                pressed = true;
                int x = e.getX() * WIDTH_PX / getWidth();
                int y = e.getY() * HEIGHT_PX / getHeight();
                if (isFishdexOpen()) {
                    clickFishdex(x, y);
                } else if (facade.hasFishdex() && !mapOpen && FishingScene.FISHDEX_BUTTON.contains(x, y)) {
                    toggleFishdex();
                } else if (mapOpen || FishingScene.MAP_BUTTON.contains(x, y)) {
                    toggleMap();
                } else if (PAUSE_BUTTON.contains(x, y)) {
                    togglePause();
                } else if (minigame.result().isEmpty() || minigame.isShowingCatch()
                        || FishingScene.RECAST_BUTTON.contains(x, y)) {
                    // Un tiro tardivo sul galleggiante non deve iniziare il lancio successivo.
                    onLeftPress();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) pressed = false;
            }
        });
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released M"), "map");
        getActionMap().put("map", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { toggleMap(); }
        });
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released F"), "fishdex");
        getActionMap().put("fishdex", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent event) { toggleFishdex(); }
        });
        // Tasti fissi della pausa (US-18). Con la mappa o il Fishdex aperti non fanno nulla.
        PauseKeys.bind(this, () -> {
            if (!mapOpen && !isFishdexOpen()) pauseMenu.keyPressed();
        }, pauseMenu::keyReleased);
    }

    public void onFrame() {
        if (!minigame.isPaused()) repaint();
    }

    public void onFocusLost() {
        pressed = false;
        pauseMenu.keyReleased();
        // Cambiando finestra si apre il menu di pausa; con la mappa o il Fishdex aperti
        // la pesca e' gia' ferma e la schermata resta quella.
        if (mapOpen || isFishdexOpen()) facade.pauseGame();
        else pauseMenu.open();
        repaint();
    }

    private void toggleMap() {
        if (isFishdexOpen()) return;
        if (mapOpen) resumeAfterScreen();
        else pauseForScreen();
        mapOpen = !mapOpen;
        repaint();
    }

    private void toggleFishdex() {
        if (mapOpen) return;
        if (isFishdexOpen()) {
            fishdex.close();
            resumeAfterScreen();
        } else {
            fishdex = facade.openFishdex();
            if (fishdex == null) return; // Capitan Venny non l'ha ancora consegnato.
            pauseForScreen();
        }
        repaint();
    }

    private boolean isFishdexOpen() { return fishdex != null && fishdex.isOpen(); }

    /** Apre il Fishdex come il tasto F (lo usa il menu di pausa); se e' gia' aperto non fa nulla. */
    public void openFishdex() {
        if (!isFishdexOpen()) toggleFishdex();
    }

    private void clickFishdex(int x, int y) {
        if (FishingScene.CLOSE_FISHDEX.contains(x, y)) {
            toggleFishdex();
            return;
        }
        List<Zone> zones = fishdex.getZones();
        for (int i = 0; i < zones.size(); i++) {
            if (FishingScene.fishdexTab(i).contains(x, y)) fishdex.selectZone(zones.get(i));
        }
        repaint();
    }

    // Mappa e Fishdex fermano la pesca e, alla chiusura, rispettano una pausa gia' attiva.
    private void pauseForScreen() {
        resumeAfterClose = !facade.isPaused();
        facade.pauseGame();
    }

    private void resumeAfterScreen() {
        if (resumeAfterClose) facade.resumeGame();
    }

    // La targhetta in alto a destra e i tasti P/Esc usano lo stesso pulsante del menu di pausa.
    private void togglePause() {
        if (mapOpen || isFishdexOpen()) return;
        pauseMenu.getPauseButton().click();
        repaint();
    }

    public void onLeftPress() {
        if (minigame.isPaused()) return;
        if (minigame.isShowingCatch()) {
            minigame.dismissCatch();
        } else if (minigame.canCast()) {
            notifier.clear();
            saveFailed = false;
            minigame.cast(nextSpecies(), waitMs.getAsInt());
        } else if (minigame.isCasting()) {
            castTime = minigame.nowMs();
            minigame.pull();
        } else {
            catchTime = minigame.nowMs();
            try {
                minigame.pull();
            } catch (UncheckedIOException error) {
                saveFailed = true;
                System.err.println(error.getMessage());
            }
        }
        repaint();
    }

    // Si pescano solo le specie del catalogo: ogni riga del Fishdex si può completare.
    private String nextSpecies() {
        List<FishdexComponent> species = facade.getCurrentGame().getFishdex().getSection(zone).getChildren();
        return species.get(ThreadLocalRandom.current().nextInt(species.size())).getName();
    }

    public FishingMinigame getMinigame() { return minigame; }

    @Override public void addNotify() {
        super.addNotify();
        timer.start();
    }

    @Override public void removeNotify() {
        timer.stop();
        pressed = false;
        super.removeNotify();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        if (mapOpen || isFishdexOpen()) {
            Graphics2D map = (Graphics2D) graphics.create();
            map.scale(getWidth() / (double) WIDTH_PX, getHeight() / (double) HEIGHT_PX);
            if (mapOpen) scene.drawMap(map, zone);
            else scene.drawFishdex(map, fishdex);
            map.dispose();
            return;
        }
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        long now = minigame.nowMs();
        scene.drawSea(g, now);
        // Il timer richiede solo il ridisegno. Una richiesta accodata non apre il segnale.
        minigame.frame();
        FishingResult result = minigame.result().orElse(null);
        scene.drawBoat(g, now, now - castTime, now - catchTime, minigame.quality() != null,
                result, minigame.isStriking());
        scene.drawHud(g, zone, minigame, result, notifier.getLastMessage(), saveFailed, facade.hasFishdex());
        g.dispose();

        Graphics2D output = (Graphics2D) graphics.create();
        output.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        output.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
        output.dispose();
    }
}
