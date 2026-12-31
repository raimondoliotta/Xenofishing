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
import menu.Button;
import menu.PauseKeys;
import menu.PauseMenu;
import fishdex.FishdexView;
import hud.HudView;
import partita.Boss;
import partita.Zone;
import travel.TravelMap;

/** Gli input e il disegno sono serializzati sul thread di Swing. */
public final class FishingPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    static final int WIDTH_PX = 480;
    static final int HEIGHT_PX = 270;
    static final Rectangle PAUSE_BUTTON = new Rectangle(391, 9, 79, 21);

    private final GameFacade facade;
    private final PauseMenu pauseMenu;
    /** Capitan Venny alla Palafitta: chi mostra il finale si iscrive qui (US-17). */
    private final Button vennyButton = new Button("Capitan Venny");
    private FishingMinigame minigame;
    private final GameClock clock;
    private final SeaEventGenerator events;
    private List<Zone> practiceZones = List.of();
    private final FishingScene scene;
    private final IntSupplier waitMs;
    private final Timer timer = new Timer(16, e -> onFrame());
    private final BufferedImage canvas = new BufferedImage(WIDTH_PX, HEIGHT_PX, BufferedImage.TYPE_INT_RGB);
    private Zone zone;
    private final HudView hud;
    private boolean pressed;
    private TravelMap map;
    private Zone hoveredZone;
    private boolean boatHovered;
    private long pierFrame;
    private static final long PIER_FRAME_MS = 200; // 20 centesimi per ogni fotogramma del menu.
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

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs, SeaEventGenerator events) {
        this(facade, clock, waitMs, new PauseMenu(), events);
    }

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs, PauseMenu pauseMenu) {
        this(facade, clock, waitMs, pauseMenu, SeaEventGenerator.alwaysCalm());
    }

    public FishingPanel(GameFacade facade, GameClock clock, IntSupplier waitMs, PauseMenu pauseMenu,
                        SeaEventGenerator seaEvents) {
        this.facade = facade;
        this.clock = clock;
        this.events = seaEvents;
        this.waitMs = waitMs;
        this.pauseMenu = pauseMenu;
        scene = new FishingScene();
        minigame = facade.openMinigame(clock, notifier, seaEvents);
        zone = facade.getCurrentGame().getZone();
        hud = facade.openHud();
        setPreferredSize(new Dimension(1280, 720));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        MouseAdapter mouse = new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                if (map == null && (zone != Zone.PALAFITTA || isFishdexOpen())) return;
                int x = e.getX() * WIDTH_PX / getWidth();
                int y = e.getY() * HEIGHT_PX / getHeight();
                if (map == null) {
                    boolean overBoat = !facade.isPaused() && FishingScene.onMooredBoat(x, y);
                    boolean clickable = overBoat || FishingScene.BASE_PAUSE.contains(x, y)
                            || onVenny(x, y) || onEquipment(x, y)
                            || (!facade.isPaused() && facade.hasFishdex() && FishingScene.BASE_DEX.contains(x, y));
                    setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    if (boatHovered != overBoat) {
                        boatHovered = overBoat;
                        repaint();
                    }
                    return;
                }
                Zone zoneUnderMouse = scene.zoneAt(x, y).orElse(null);
                Zone next = map.canSelect(zoneUnderMouse) ? zoneUnderMouse : null;
                if (hoveredZone != next) {
                    hoveredZone = next;
                    repaint();
                }
                boolean clickable = next != null || FishingScene.CLOSE_MAP.contains(x, y);
                setCursor(Cursor.getPredefinedCursor(clickable ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            }

            @Override public void mouseExited(MouseEvent e) {
                if (hoveredZone != null || boatHovered) {
                    hoveredZone = null;
                    boatHovered = false;
                    repaint();
                }
            }

            @Override
            public void mousePressed(MouseEvent e) {
                if (!SwingUtilities.isLeftMouseButton(e) || pressed) return;
                pressed = true;
                int x = e.getX() * WIDTH_PX / getWidth();
                int y = e.getY() * HEIGHT_PX / getHeight();
                if (map != null) {
                    clickMap(x, y);
                } else if (isFishdexOpen()) {
                    clickFishdex(x, y);
                } else if (clickEquipment(x, y)) {
                    repaint();
                } else if (zone == Zone.PALAFITTA) {
                    clickBase(x, y);
                } else if (facade.hasFishdex() && FishingScene.FISHDEX_BUTTON.contains(x, y)) {
                    toggleFishdex();
                } else if (FishingScene.MAP_BUTTON.contains(x, y)) {
                    toggleMap();
                } else if (PAUSE_BUTTON.contains(x, y)) {
                    togglePause();
                } else {
                    if (showPracticeZones()) {
                        for (int i = 0; i < practiceZones.size(); i++) {
                            if (FishingScene.practiceButton(i).contains(x, y)) {
                                selectPracticeZone(practiceZones.get(i));
                                return;
                            }
                        }
                    }
                    if (minigame.result().isEmpty() || minigame.isShowingCatch()
                            || FishingScene.RECAST_BUTTON.contains(x, y)) {
                        onLeftPress();
                    }
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e)) pressed = false;
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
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
            if (map == null && !isFishdexOpen()) {
                pauseMenu.keyPressed();
                repaint();
            }
        }, pauseMenu::keyReleased);
    }

    public void onFrame() {
        if (minigame != null) {
            if (!minigame.isPaused()) repaint();
        } else if (!facade.isPaused()) {
            long frame = clock.nowMs() / PIER_FRAME_MS;
            if (frame != pierFrame) {
                pierFrame = frame;
                repaint();
            }
        }
    }

    public void onFocusLost() {
        pressed = false;
        pauseMenu.keyReleased();
        // Cambiando finestra si apre il menu di pausa; con la mappa o il Fishdex aperti
        // la pesca e' gia' ferma e la schermata resta quella.
        if (map != null || isFishdexOpen()) facade.pauseGame();
        else pauseMenu.open();
        repaint();
    }

    private void toggleMap() {
        if (isFishdexOpen() || (zone == Zone.PALAFITTA && facade.isPaused() && map == null)) return;
        if (map == null) {
            boatHovered = false;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            map = facade.openTravelMap();
        } else {
            facade.closeTravelMap();
            clearMap();
        }
        repaint();
    }

    private void clearMap() {
        map = null;
        hoveredZone = null;
        setCursor(Cursor.getPredefinedCursor(zone == Zone.PALAFITTA ? Cursor.DEFAULT_CURSOR : Cursor.HAND_CURSOR));
    }

    private void clickMap(int x, int y) {
        if (FishingScene.CLOSE_MAP.contains(x, y)) {
            toggleMap();
            return;
        }
        scene.zoneAt(x, y).ifPresent(this::travelTo);
    }

    private void travelTo(Zone destination) {
        if (destination == Zone.PALAFITTA) {
            if (!facade.tryDock()) return;
            minigame = null;
        } else {
            var next = facade.tryTravel(destination, clock, notifier, events);
            if (next.isEmpty()) return;
            minigame = next.get();
        }
        zone = destination;
        clearMap();
        notifier.clear();
        saveFailed = false;
        castTime = catchTime = 0;
        repaint();
    }

    private void clickBase(int x, int y) {
        if (FishingScene.BASE_PAUSE.contains(x, y)) {
            togglePause();
        } else if (!facade.isPaused()) {
            if (FishingScene.onMooredBoat(x, y)) toggleMap();
            else if (facade.hasFishdex() && FishingScene.BASE_DEX.contains(x, y)) toggleFishdex();
            else if (onVenny(x, y)) vennyButton.click();
        }
    }

    /** Venny risponde solo quando il razzo si puo' assemblare. */
    private boolean onVenny(int x, int y) {
        return !facade.isPaused() && facade.canStartEnding() && FishingScene.VENNY.contains(x, y);
    }

    public Button getVennyButton() { return vennyButton; }

    /** Una targhetta dell'HUD risponde solo se c'e' un'altra canna o esca da equipaggiare. */
    private boolean onEquipment(int x, int y) {
        return !facade.isPaused()
                && ((FishingScene.HUD_ROD.contains(x, y) && facade.canChangeRod())
                || (FishingScene.HUD_BAIT.contains(x, y) && facade.canChangeBait()));
    }

    /** @return true se il clic e' stato usato per cambiare canna o esca. */
    private boolean clickEquipment(int x, int y) {
        if (!onEquipment(x, y)) return false;
        try {
            if (FishingScene.HUD_ROD.contains(x, y)) facade.equipRod(facade.nextRod());
            else facade.equipBait(facade.nextBait());
        } catch (UncheckedIOException error) {
            System.err.println(error.getMessage()); // resta equipaggiato quello di prima
        }
        return true;
    }

    private void toggleFishdex() {
        if (map != null || (zone == Zone.PALAFITTA && facade.isPaused() && !isFishdexOpen())) return;
        if (isFishdexOpen()) {
            fishdex.close();
            resumeAfterScreen();
        } else {
            boatHovered = false;
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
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

    // Anche il Fishdex rispetta la pausa precedente alla sua apertura.
    private void pauseForScreen() {
        resumeAfterClose = !facade.isPaused();
        facade.pauseGame();
    }

    private void resumeAfterScreen() {
        if (resumeAfterClose) facade.resumeGame();
    }

    // La targhetta in alto a destra e i tasti P/Esc usano lo stesso pulsante del menu di pausa.
    private void togglePause() {
        if (map != null || isFishdexOpen()) return;
        pauseMenu.getPauseButton().click();
        repaint();
    }

    public void onLeftPress() {
        if (minigame == null || minigame.isPaused()) return;
        if (minigame.isShowingCatch()) {
            minigame.dismissCatch();
        } else if (minigame.canCast()) {
            notifier.clear();
            saveFailed = false;
            minigame.cast(waitMs.getAsInt());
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

    /** Solo per SoloPesca, nella partita temporanea con Fishdex disponibile. */
    public void enablePracticeZones() {
        facade.enablePracticeZones();
        practiceZones = facade.openFishdex().getZones();
        for (int i = 0; i < practiceZones.size(); i++) {
            Zone destination = practiceZones.get(i);
            String key = "zone" + (i + 1);
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke("released " + (i + 1)), key);
            getActionMap().put(key, new AbstractAction() {
                @Override public void actionPerformed(ActionEvent event) { selectPracticeZone(destination); }
            });
        }
        repaint();
    }

    private boolean showPracticeZones() {
        return !practiceZones.isEmpty() && map == null && !isFishdexOpen()
                && (zone == Zone.PALAFITTA ? !facade.isPaused() : minigame.canCast());
    }

    private void selectPracticeZone(Zone destination) {
        if (!showPracticeZones() || zone == destination) return;
        // Le scorciatoie della prova passano dagli stessi controlli della mappa.
        facade.openTravelMap();
        travelTo(destination);
        facade.closeTravelMap();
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
        if (map != null) {
            Graphics2D chart = (Graphics2D) graphics.create();
            chart.scale(getWidth() / (double) WIDTH_PX, getHeight() / (double) HEIGHT_PX);
            chart.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            scene.drawMap(chart, map, hoveredZone);
            chart.dispose();
            return;
        }
        Graphics2D g = canvas.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
        if (isFishdexOpen()) {
            scene.drawFishdex(g, fishdex);
        } else if (zone == Zone.PALAFITTA) {
            scene.drawBase(g, pierFrame, facade.hasFishdex(), facade.isPaused(), boatHovered,
                    facade.canStartEnding());
            if (!facade.isPaused()) drawEquipment(g);
        } else {
            drawFishing(g);
        }
        g.dispose();

        Graphics2D output = (Graphics2D) graphics.create();
        output.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        output.drawImage(canvas, 0, 0, getWidth(), getHeight(), null);
        output.dispose();
    }

    private void drawEquipment(Graphics2D g) {
        if (hud.isVisible()) scene.drawEquipment(g, hud, facade.canChangeRod(), facade.canChangeBait());
    }

    /** Con l'esca della zona il giocatore deve sapere come sfidare il boss (US-14). */
    private String castHint() {
        if (facade.isBossLured(zone)) return "Con questa esca abbocca il boss della zona";
        if (facade.canLureBoss(zone)) return "Clicca sull'esca in alto per attirare il boss";
        return "Clic sinistro per avviare la barra";
    }

    private void drawFishing(Graphics2D g) {
        long now = minigame.nowMs();
        scene.drawSea(g, now);
        // Il timer richiede solo il ridisegno. Una richiesta accodata non apre il segnale.
        minigame.frame();
        FishingResult result = minigame.result().orElse(null);
        Boss boss = minigame.boss().orElse(null);
        boolean cast = minigame.quality() != null;
        if (boss != null && cast && result == null) scene.drawBossShadow(g, boss, minigame, now - castTime);
        scene.drawBoat(g, now, now - castTime, now - catchTime, cast,
                result, minigame.isStriking(), minigame.species(), boss);
        drawEquipment(g);
        scene.drawHud(g, minigame, result, notifier, castHint(), saveFailed, facade.hasFishdex());
        if (showPracticeZones()) {
            scene.drawPracticeZones(g, practiceZones, zone, facade.getCurrentGame().getFishdex());
        }
    }
}
