package fishing;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import travel.TravelMap;
import travel.ZoneStop;
import fishdex.FishdexView;
import hud.HudView;
import partita.Boss;
import partita.Fishdex;
import partita.SpeciesEntry;
import partita.Zone;

/** Scena in pixel art sulla griglia nativa 480 x 270 dell'intro. */
final class FishingScene {
    static final Rectangle RECAST_BUTTON = new Rectangle(64, 206, 352, 51);
    private static final Color INK = new Color(24, 28, 42);
    private static final Color NIGHT = new Color(26, 24, 52);
    private static final Color GOLD = new Color(255, 205, 103);
    private static final Color CREAM = new Color(255, 247, 217);
    private static final Color GREEN = new Color(110, 251, 174);
    private static final Color CORAL = new Color(255, 127, 114);
    private static final Color BRASS = new Color(154, 87, 52);
    private static final Font SMALL = new Font(Font.MONOSPACED, Font.BOLD, 11);
    private static final Font LARGE = new Font(Font.MONOSPACED, Font.BOLD, 16);
    private static final int TRACK_X = (480 - MovingBar.WIDTH) / 2;
    private static final int FLOAT_X = 330;
    private static final int FLOAT_Y = 163;
    static final Rectangle MAP_BUTTON = new Rectangle(303, 9, 80, 21);
    static final Rectangle FISHDEX_BUTTON = new Rectangle(383, 35, 87, 21);
    /** Targhette fisse dell'HUD (US-19), sotto lo spazio degli eventi del mare. */
    static final Rectangle HUD_ROD = new Rectangle(10, 59, 142, 19);
    static final Rectangle HUD_BAIT = new Rectangle(155, 59, 142, 19);
    static final Rectangle CLOSE_FISHDEX = new Rectangle(165, 230, 150, 22);
    private static final int FISHDEX_ROWS = 8;
    private static final Color CARD_EDGE = new Color(65, 103, 133);
    private static final Color CARD_BG = new Color(31, 49, 80);
    private static final Color LOCKED = new Color(48, 48, 79);
    private static final Color MUTED = new Color(145, 159, 189);
    private final BufferedImage background;
    private final BufferedImage chart;
    private final BufferedImage boat = new BufferedImage(132, 112, BufferedImage.TYPE_INT_ARGB);

    FishingScene() {
        try {
            background = FishingAssets.loadImage("pesca/fondale.png");
            chart = FishingAssets.loadImage("mappa.png");
        } catch (IOException error) {
            throw new UncheckedIOException("Impossibile caricare la mappa di pesca", error);
        }
        Graphics2D deck = boat.createGraphics();
        deck.translate(66, 56);
        drawSkiff(deck);
        deck.dispose();
    }

    static final Rectangle CLOSE_MAP = new Rectangle(145, 231, 190, 21);
    private static final Point COMPASS = new Point(237, 136);
    private static final Rectangle BASE_LABEL = new Rectangle(207, 172, 60, 18);
    static final Rectangle BASE_DEX = new Rectangle(342, 6, 69, 18);
    /** Il banco di Capitan Venny alla Palafitta. */
    static final Rectangle VENNY = new Rectangle(72, 98, 158, 124);
    static final Rectangle BASE_PAUSE = new Rectangle(415, 6, 58, 18);

    // Targhette dell'illustrazione e punti della rotta, sulla stessa griglia dei clic.
    private record MapSpot(Rectangle label, Point pin) {
        Rectangle badge() {
            return new Rectangle(label.x + label.width / 2 - 48, label.y + label.height + 1, 96, 19);
        }

        boolean contains(int x, int y) {
            return label.contains(x, y) || badge().contains(x, y)
                    || (Math.abs(x - pin.x) <= 13 && y >= pin.y - 20 && y <= pin.y + 12);
        }
    }

    private static final Map<Zone, MapSpot> STOPS = Map.of(
            Zone.FOSSA_DELLE_NEBBIE, new MapSpot(new Rectangle(48, 24, 110, 38), new Point(190, 100)),
            Zone.BARRIERA_DI_COBALTO, new MapSpot(new Rectangle(314, 24, 94, 28), new Point(297, 93)),
            Zone.OCEANO_FLUORESCENTE, new MapSpot(new Rectangle(58, 167, 92, 29), new Point(166, 198)),
            Zone.GRANDE_GOLA_BLU, new MapSpot(new Rectangle(344, 162, 86, 29), new Point(267, 205)));

    Optional<Zone> zoneAt(int x, int y) {
        if (COMPASS.distanceSq(x, y) <= 35 * 35 || BASE_LABEL.contains(x, y)) {
            return Optional.of(Zone.PALAFITTA);
        }
        for (var entry : STOPS.entrySet()) {
            if (entry.getValue().contains(x, y)) return Optional.of(entry.getKey());
        }
        return Optional.empty();
    }

    void drawMap(Graphics2D g, TravelMap map, Zone hovered) {
        g.drawImage(chart, 0, 0, 480, 270, null);
        boolean available = map.canSelect(Zone.PALAFITTA);
        for (ZoneStop stop : map.stops()) {
            MapSpot spot = STOPS.get(stop.zone());
            boolean current = stop.zone() == map.current();
            boolean selected = hovered == stop.zone();
            available |= map.canSelect(stop.zone());
            drawStop(g, spot, stop, current, selected);
        }
        boolean atBase = map.current() == Zone.PALAFITTA;
        boolean overBase = hovered == Zone.PALAFITTA;
        if (overBase || atBase) {
            g.setColor(GREEN);
            g.drawOval(COMPASS.x - 29, COMPASS.y - 29, 58, 58);
        }
        plaque(g, BASE_LABEL.x, BASE_LABEL.y, BASE_LABEL.width, BASE_LABEL.height);
        text(g, atBase ? "SEI QUI" : "BASE", COMPASS.x, BASE_LABEL.y + 13, SMALL,
                atBase || overBase ? GREEN : CREAM);
        String hint = !map.canTravel() ? "SOLO CONSULTAZIONE"
                : overBase ? "VAI ALLA PALAFITTA"
                : available ? "SCEGLI LA DESTINAZIONE" : "NESSUN MARE SBLOCCATO";
        g.setFont(SMALL);
        int halfWidth = g.getFontMetrics().stringWidth(hint) / 2 + 8;
        g.setColor(INK);
        g.fillRect(240 - halfWidth, 216, halfWidth * 2, 15);
        text(g, hint, 240, 227, SMALL, GOLD);
        plaque(g, CLOSE_MAP.x, CLOSE_MAP.y, CLOSE_MAP.width, CLOSE_MAP.height);
        text(g, atBase ? "M   TORNA ALLA BASE" : "M   TORNA ALLA PESCA", 240, CLOSE_MAP.y + 14, SMALL, CREAM);
    }

    // La Palafitta condivide il fondale animato del menu. Il caricamento avviene al primo attracco.
    private static final class Pier {
        static final BufferedImage[] BAY;
        static final BufferedImage MARKET = new BufferedImage(480, 270, BufferedImage.TYPE_INT_ARGB);
        static final Font KEY = new Font(Font.MONOSPACED, Font.BOLD, 10);

        static {
            Graphics2D g = MARKET.createGraphics();
            try {
                BAY = FishingAssets.loadPierFrames();
                // L'area del logo nel menu viene riempita con le stesse bande del cielo.
                int[] bands = {0, 14, 28, 41, 52};
                int[] sky = {0x1e144a, 0x32214e, 0x462e53, 0x5b3b58};
                for (int i = 0; i < sky.length; i++) {
                    g.setColor(new Color(sky[i]));
                    g.fillRect(128, bands[i], 224, bands[i + 1] - bands[i]);
                }
                g.setColor(CREAM);
                for (int[] star : new int[][]{{132,18},{152,6},{182,25},{191,43},{216,12},{258,18},
                        {287,34},{312,12},{328,43},{343,29},{226,39},{273,5}}) {
                    g.fillRect(star[0], star[1], 1, 1);
                }
                g.fillRect(173, 31, 5, 1);
                g.fillRect(175, 29, 1, 5);
                g.fillRect(293, 15, 3, 1);
                g.fillRect(294, 14, 1, 3);

                // Banco, tenda e bancone di Venny nelle coordinate native della tavola di dialogo.
                BufferedImage stall = FishingAssets.loadImage("intro/dialogo_palafitta_01.png");
                g.drawImage(stall, 77, 116, 225, 190, 404, 136, 996, 432, null);
                g.drawImage(stall, 71, 98, 231, 116, 380, 64, 1020, 136, null);
                g.drawImage(stall, 72, 190, 230, 222, 384, 432, 1016, 560, null);
                g.setColor(BRASS);
                g.fillRect(77, 94, 5, 4);
                g.fillRect(220, 94, 5, 4);
                g.setColor(GOLD);
                g.fillRect(77, 94, 1, 4);
                g.fillRect(220, 94, 1, 4);
                drawBunting(g);
                g.drawImage(FishingAssets.loadImage("personaggi/Claudio_Laterale.png"), 231, 133, 68, 90, null);
            } catch (IOException error) {
                throw new UncheckedIOException("Impossibile caricare la Palafitta", error);
            } finally {
                g.dispose();
            }
        }

        private static void drawBunting(Graphics2D g) {
            g.setColor(INK);
            g.fillRect(13, 135, 5, 87);
            g.setColor(BRASS);
            g.fillRect(14, 136, 3, 86);
            g.setColor(GOLD);
            g.fillRect(14, 136, 1, 86);
            g.setColor(INK);
            g.fillRect(10, 126, 11, 12);
            g.fillRect(12, 124, 7, 2);
            g.setColor(GOLD);
            g.fillRect(12, 128, 7, 8);
            g.setColor(CREAM);
            g.fillRect(13, 129, 4, 6);
            Color[] flags = {CORAL, GOLD, new Color(66, 207, 197)};
            for (int i = 0; i <= 59; i++) {
                int x = 17 + i;
                int y = 131 - i * i / 145;
                g.setColor(INK);
                g.fillRect(x, y, 1, 2);
                int p = i % 12;
                if (p >= 2 && p <= 10) {
                    g.setColor(flags[i / 12 % flags.length]);
                    g.fillRect(x, y + 2, 1, 10 - 2 * Math.abs(p - 6));
                }
            }
        }
    }

    // Sagoma della barca della GIF, compresi il remo, la lanterna e la bandiera.
    private static final Polygon DOCKED_BOAT = new Polygon(
            new int[]{384,389,401,404,420,430,436,449,451,465,464,455,456,449,413,404,391,398,390},
            new int[]{215,198,198,210,210,199,199,201,196,196,206,206,220,234,235,245,243,233,227}, 19);

    static boolean onMooredBoat(int x, int y) {
        return DOCKED_BOAT.contains(x, y) || (x >= 413 && x <= 430 && y >= 180 && y <= 196);
    }

    void drawBase(Graphics2D g, long frame, boolean hasDex, boolean paused, boolean boatHovered,
                  boolean endingReady) {
        g.drawImage(Pier.BAY[Math.floorMod(frame, Pier.BAY.length)], 0, 0, null);
        g.drawImage(Pier.MARKET, 0, 0, null);
        if (paused) {
            g.setColor(new Color(10, 13, 34, 128));
            g.fillRect(0, 0, 480, 270);
            plaque(g, 187, 56, 106, 23);
            text(g, "IN PAUSA", 240, 73, LARGE, GOLD);
        } else {
            if (boatHovered) {
                plaque(g, 395, 161, 52, 18);
                text(g, "MAPPA", 421, 174, Pier.KEY, GREEN);
            }
            g.setColor(INK);
            g.fillPolygon(new int[]{413, 429, 421}, new int[]{184, 184, 195}, 3);
            g.setColor(boatHovered ? GREEN : GOLD);
            g.fillPolygon(new int[]{415, 427, 421}, new int[]{185, 185, 193}, 3);
            if (endingReady) {
                plaque(g, 90, 84, 122, 18);
                text(g, "ASSEMBLA IL RAZZO", 151, 96, Pier.KEY, GREEN);
            }
        }
        if (hasDex) {
            plaque(g, BASE_DEX.x, BASE_DEX.y, BASE_DEX.width, BASE_DEX.height);
            g.setColor(paused ? MUTED : GREEN);
            g.fillRect(BASE_DEX.x + 7, BASE_DEX.y + 4, 9, 10);
            g.setColor(NIGHT);
            g.fillRect(BASE_DEX.x + 9, BASE_DEX.y + 4, 1, 9);
            g.setColor(CREAM);
            g.fillRect(BASE_DEX.x + 8, BASE_DEX.y + 12, 8, 1);
            text(g, "FISHDEX", BASE_DEX.x + 42, BASE_DEX.y + 12, Pier.KEY, paused ? MUTED : CREAM);
        }
        plaque(g, BASE_PAUSE.x, BASE_PAUSE.y, BASE_PAUSE.width, BASE_PAUSE.height);
        int x = BASE_PAUSE.x + 7, y = BASE_PAUSE.y + 5;
        g.setColor(GOLD);
        if (paused) {
            text(g, "RIPRENDI", BASE_PAUSE.x + 29, BASE_PAUSE.y + 12, Pier.KEY, GOLD);
        } else {
            g.fillRect(x, y, 3, 8);
            g.fillRect(x + 5, y, 3, 8);
            text(g, "PAUSA", BASE_PAUSE.x + 36, BASE_PAUSE.y + 12, Pier.KEY, CREAM);
        }
    }

    private static void drawStop(Graphics2D g, MapSpot spot, ZoneStop stop, boolean current, boolean hovered) {
        Point pin = spot.pin();
        Rectangle badge = spot.badge();
        if (hovered) {
            Rectangle label = spot.label();
            g.setColor(GREEN);
            g.drawRect(label.x - 2, label.y - 2, label.width + 3, label.height + 3);
            g.drawOval(pin.x - 9, pin.y - 9, 18, 18);
        }
        if (current) {
            g.setColor(INK);
            g.fillPolygon(new int[]{pin.x - 9, pin.x + 9, pin.x},
                    new int[]{pin.y - 19, pin.y - 19, pin.y - 5}, 3);
            g.setColor(GREEN);
            g.fillPolygon(new int[]{pin.x - 7, pin.x + 7, pin.x},
                    new int[]{pin.y - 18, pin.y - 18, pin.y - 7}, 3);
            g.drawOval(pin.x - 7, pin.y - 7, 14, 14);
        }
        plaque(g, badge.x, badge.y, badge.width, badge.height);
        int x = badge.x + 10;
        int y = badge.y + 5;
        String status;
        Color color;
        if (!stop.unlocked()) {
            color = CORAL;
            status = "BLOCCATA";
            g.setColor(color);
            g.drawRect(x + 2, y, 4, 5);
            g.fillRect(x, y + 4, 9, 6);
            g.setColor(NIGHT);
            g.fillRect(x + 4, y + 6, 1, 3);
        } else {
            color = current || hovered ? GREEN : CREAM;
            int missing = stop.missingCount().orElse(-1);
            status = switch (missing) {
                case -1 -> current ? "SEI QUI" : "SBLOCCATA";
                case 0 -> "COMPLETA";
                case 1 -> "MANCA 1";
                default -> "MANCANO " + missing;
            };
            g.setColor(current || hovered ? GREEN : GOLD);
            if (current) {
                g.fillRect(x + 3, y, 2, 10);
                g.fillRect(x, y + 3, 8, 2);
                g.fillRect(x + 1, y + 8, 6, 2);
                g.fillRect(x - 1, y + 6, 2, 2);
                g.fillRect(x + 7, y + 6, 2, 2);
            } else {
                g.fillRect(x, y + 4, 8, 2);
                for (int i = 0; i < 5; i++) g.fillRect(x + 4 + i, y + i, 1, 10 - 2 * i);
            }
        }
        text(g, status, badge.x + 54, badge.y + 13, SMALL, color);
    }

    static Rectangle fishdexTab(int index) {
        return new Rectangle(28 + index * 107, 42, 103, 21);
    }

    private static String shortName(Zone zone) {
        return switch (zone) {
            case FOSSA_DELLE_NEBBIE -> "FOSSA";
            case BARRIERA_DI_COBALTO -> "BARRIERA";
            case OCEANO_FLUORESCENTE -> "OCEANO";
            case GRANDE_GOLA_BLU -> "GOLA BLU";
            case PALAFITTA -> throw new IllegalArgumentException("Zona di pesca non valida");
        };
    }

    static Rectangle practiceButton(int index) {
        return new Rectangle(12 + index * 115, 177, 111, 21);
    }

    void drawPracticeZones(Graphics2D g, List<Zone> zones, Zone current, Fishdex dex) {
        for (int i = 0; i < zones.size(); i++) {
            Zone z = zones.get(i);
            Rectangle r = practiceButton(i);
            plaque(g, r.x, r.y, r.width, r.height);
            int count = dex.getSection(z).getCaughtCount();
            int total = dex.getSection(z).getTotalCount();
            String label = (i + 1) + " " + shortName(z) + " " + count + "/" + total;
            text(g, label, r.x + r.width / 2, r.y + 14, SMALL, current == z ? GREEN : CREAM);
        }
    }

    void drawFishdex(Graphics2D g, FishdexView view) {
        g.drawImage(background, 0, 0, 480, 270, null);
        plaque(g, 16, 10, 448, 250);
        text(g, "FISHDEX", 240, 32, LARGE, GOLD);
        List<Zone> zones = view.getZones();
        for (int i = 0; i < zones.size(); i++) {
            Rectangle tab = fishdexTab(i);
            plaque(g, tab.x, tab.y, tab.width, tab.height);
            String label = shortName(zones.get(i));
            boolean selected = zones.get(i) == view.getSelectedZone();
            text(g, label, tab.x + tab.width / 2, tab.y + 14, SMALL, selected ? GREEN : CREAM);
        }
        text(g, view.getSelectedZone().getDisplayName().toUpperCase(Locale.ROOT), 240, 83, SMALL, GOLD);
        List<String> rows = view.getRows();
        if (rows.size() <= 4) {
            for (int i = 0; i < rows.size(); i++) {
                drawEntry(g, fishdexTab(i).x, rows.get(i));
            }
        } else {
            drawList(g, rows);
        }
        text(g, view.getProgressLabel(), 240, 224, SMALL, CREAM);
        plaque(g, CLOSE_FISHDEX.x, CLOSE_FISHDEX.y, CLOSE_FISHDEX.width, CLOSE_FISHDEX.height);
        text(g, "F   CHIUDI", 240, CLOSE_FISHDEX.y + 15, SMALL, CREAM);
    }

    private static void drawEntry(Graphics2D g, int x, String name) {
        boolean unknown = SpeciesEntry.UNKNOWN.equals(name);
        int center = x + 51;
        g.setColor(INK);
        g.fillRect(x, 91, 103, 116);
        g.setColor(unknown ? LOCKED : CARD_EDGE);
        g.fillRect(x + 1, 92, 101, 112);
        g.setColor(unknown ? NIGHT : CARD_BG);
        g.fillRect(x + 2, 93, 99, 110);
        g.setColor(unknown ? LOCKED : CARD_EDGE);
        g.fillRect(x + 9, 164, 85, 1);
        if (unknown) {
            // Le specie mancanti condividono la stessa icona, senza anticipare la sagoma.
            g.setColor(MUTED);
            g.fillRect(center - 6, 116, 13, 3);
            g.fillRect(center - 8, 119, 4, 10);
            g.fillRect(center + 5, 119, 4, 10);
            g.fillRect(center - 11, 126, 23, 16);
            g.setColor(NIGHT);
            g.fillRect(center - 2, 130, 5, 5);
            g.fillRect(center - 1, 134, 3, 5);
            text(g, name, center, 187, SMALL, MUTED);
            return;
        }
        FishSprites.drawInDex(g, name, center, 129);
        if (g.getFontMetrics(SMALL).stringWidth(name) <= 94) {
            text(g, name, center, 187, SMALL, GREEN);
        } else {
            int split = name.lastIndexOf(' ');
            text(g, name.substring(0, split), center, 180, SMALL, GREEN);
            text(g, name.substring(split + 1), center, 194, SMALL, GREEN);
        }
    }

    // Mantiene il formato a elenco per cataloghi con piu' di quattro voci.
    private static void drawList(Graphics2D g, List<String> rows) {
        int columns = rows.size() > FISHDEX_ROWS ? 2 : 1;
        int perColumn = Math.max(FISHDEX_ROWS, (rows.size() + 1) / 2);
        int step = 16 * FISHDEX_ROWS / perColumn;
        for (int i = 0; i < rows.size(); i++) {
            int center = columns == 1 ? 240 : 134 + i / perColumn * 212;
            boolean missing = rows.get(i).equals(SpeciesEntry.UNKNOWN);
            text(g, rows.get(i), center, 102 + i % perColumn * step, SMALL, missing ? CORAL : GREEN);
        }
    }

    void drawSea(Graphics2D g, long now) {
        g.drawImage(background, 0, 0, 480, 270, null);
        // Piccoli banchi sotto il pelo dell'acqua, con traiettorie sfalsate.
        for (int i = 0; i < 7; i++) {
            double phase = now * .00048 + i * .29;
            int x = (int) (242 + 109 * Math.sin(phase)) + (i % 3) * 12;
            int y = (int) (128 + 51 * Math.cos(phase)) + (i % 4) * 8;
            Graphics2D fish = (Graphics2D) g.create();
            fish.translate(x, y);
            fish.rotate(Math.atan2(-51 * Math.sin(phase), 109 * Math.cos(phase)));
            fish.setColor(new Color(8, 41, 79, 125));
            fish.fillOval(-7, -3, 15, 6);
            int fin = (int) (2 * Math.sin(now * .009 + i));
            fish.fillPolygon(new int[]{-5, -12, -12}, new int[]{0, -3 + fin, 3 + fin}, 3);
            fish.dispose();
        }
        for (int i = 0; i < 50; i++) {
            double phase = now * .002 + i * 7.3;
            int x = 56 + i * 149 % 360 + (int) (4 * Math.cos(phase));
            int y = 55 + i * 67 % 155;
            int glow = (int) (90 * Math.sin(phase));
            if (glow <= 0) continue;
            g.setColor(new Color(163, 254, 250, glow));
            g.fillRect(x, y, 3 + i % 8, 1);
            g.fillRect(x + 5, y - 2, 4, 1);
        }
    }

    /** L'ombra del boss gira intorno al galleggiante; quando abbocca lo raggiunge e tira la lenza (US-14). */
    void drawBossShadow(Graphics2D g, Boss boss, FishingMinigame game, long sinceCast) {
        double angle = sinceCast * .0022;
        double x = 312 + 62 * Math.sin(angle);
        double y = 150 + 16 * Math.cos(angle);
        double side = Math.max(-1, Math.min(1, 3 * Math.cos(angle)));
        if (game.isStriking()) {
            double bite = game.attempts() > 0 ? 1
                    : Math.min(1, (FishingMinigame.WINDOW_MS - game.remainingMs()) / 250.0);
            x += (FLOAT_X - 52 + 3 * Math.sin(sinceCast * .05) - x) * bite;
            y += (FLOAT_Y - 5 + 2 * Math.cos(sinceCast * .037) - y) * bite;
            side += (1 - side) * bite;
        }
        Graphics2D water = (Graphics2D) g.create();
        water.setComposite(AlphaComposite.SrcOver.derive(Math.min(1f, sinceCast / 800f)));
        BossSprites.drawShadow(water, boss, x, y, side);
        water.dispose();
    }

    void drawBoat(Graphics2D g, long now, long sinceCast, long sincePull, boolean cast,
                  FishingResult result, boolean strike, String species, Boss boss) {
        int bob = (int) Math.round(2 * Math.sin(now * .0027));
        int boatX = 155 + (int) (3 * Math.sin(now * .0016));
        int boatY = 128 + bob;
        g.drawImage(boat, boatX - 66, boatY - 56, null);
        for (int i = 0; i < 3; i++) {
            int radius = 4 + (int) ((now / 65 + i * 8) % 24);
            g.setColor(new Color(191, 255, 246, 165 - 5 * radius));
            g.drawArc(boatX - 56 - radius, boatY - radius, radius * 2, radius * 2, 132, 96);
        }

        boolean waiting = cast && result == null;
        boolean caught = result == FishingResult.CAUGHT;
        int tipX = boatX + 80;
        int tipY = boatY + (waiting || (caught && boss != null) ? 15 : -12); // Il boss piega la canna.
        g.setColor(INK);
        for (int i = -1; i <= 1; i++) g.drawLine(boatX + 16, boatY + 3 + i, tipX, tipY + i);
        g.setColor(GOLD);
        g.drawLine(boatX + 16, boatY + 3, tipX - 1, tipY);
        g.setColor(INK);
        g.fillOval(boatX + 21, boatY + 2, 7, 7);
        g.setColor(CREAM);
        g.fillOval(boatX + 22, boatY + 3, 5, 5);
        if (!waiting && !caught) return;

        double reach = caught ? Math.max(0, 1 - sincePull / 530.0) : Math.min(1, sinceCast / 380.0);
        int x = tipX + 10 + (int) ((FLOAT_X - tipX - 10) * reach);
        int y = tipY + (int) ((FLOAT_Y - tipY) * reach - 17 * Math.sin(reach * Math.PI));
        g.setColor(CREAM);
        g.drawLine(tipX, tipY, x, y);
        if (waiting && reach == 1) {
            for (int i = 0; i < 2; i++) {
                int radius = 7 + (int) ((now / (strike ? 14 : 50) + i * 10) % 20);
                g.setColor(new Color(172, 253, 255, 245 - radius * 8));
                g.drawOval(x - radius, y - radius, 2 * radius, 2 * radius);
            }
        }
        if (caught && boss != null) {
            BossSprites.drawOnLine(g, boss, x, y);
        } else if (caught) {
            FishSprites.drawOnLine(g, species, x, y);
        } else {
            g.setColor(INK);
            g.fillOval(x - 5, y - 5, 11, 11);
            g.setColor(CREAM);
            g.fillOval(x - 4, y - 4, 9, 9);
            g.setColor(strike ? GREEN : new Color(238, 56, 67));
            g.fillArc(x - 4, y - 4, 9, 9, 0, 180);
        }
    }

    // Lo scafo, le panche e i remi sono disegnati in pianta, con la prua verso est.
    private static void drawSkiff(Graphics2D g) {
        g.setColor(new Color(8, 39, 68, 122));
        g.fillOval(-60, -24, 126, 62);
        g.setColor(new Color(124, 227, 222));
        g.drawArc(-63, -32, 127, 65, 27, 128);
        g.drawArc(-63, -31, 127, 65, 197, 138);
        int[] hullX = {-55, -49, -30, 8, 32, 49, 61, 49, 32, 8, -30, -49, -55};
        int[] hullY = {-18, -24, -28, -28, -22, -13, 0, 13, 22, 28, 28, 24, 18};
        Polygon hull = new Polygon(hullX, hullY, hullX.length);
        g.setColor(INK);
        g.fill(hull);
        g.draw(hull);
        g.setColor(new Color(174, 44, 58));
        AffineTransform original = g.getTransform();
        g.scale(.97, .94);
        g.fill(hull);
        g.setColor(CREAM);
        g.scale(.95, .88);
        g.fill(hull);
        g.setColor(BRASS);
        g.scale(.94, .88);
        g.fill(hull);
        g.setColor(new Color(89, 49, 44));
        g.draw(hull);
        g.setClip(hull);
        for (int i = -24; i <= 24; i += 6) {
            g.setColor(new Color(201, 127, 70));
            g.fillRect(-53, i, 115, 4);
            g.setColor(new Color(246, 172, 87));
            g.fillRect(-53, i, 115, 1);
            g.setColor(new Color(111, 58, 46));
            g.fillRect(i % 12 == 0 ? -24 : 21, i, 2, 5);
        }
        g.setClip(null);
        g.setTransform(original);
        for (int seat : new int[]{-32, -4, 28}) {
            int height = seat == 28 ? 18 : 22;
            g.setColor(INK);
            g.fillRect(seat - 1, -height, 10, 2 * height);
            g.setColor(BRASS);
            g.fillRect(seat, -height + 1, 8, 2 * height - 2);
            g.setColor(GOLD);
            g.fillRect(seat, -height + 1, 2, 2 * height - 2);
        }
        for (int side : new int[]{-1, 1}) {
            Graphics2D oar = (Graphics2D) g.create();
            oar.scale(1, side);
            oar.setColor(INK);
            oar.fillPolygon(new int[]{-7, -4, -26, -27, -36, -42, -33, -30},
                    new int[]{8, 11, 37, 41, 52, 47, 35, 34}, 8);
            oar.setColor(new Color(232, 161, 85));
            oar.fillPolygon(new int[]{-6, -5, -28, -29, -36, -40, -32, -29},
                    new int[]{10, 11, 37, 40, 50, 47, 36, 35}, 8);
            oar.setColor(GOLD);
            oar.fillRect(-22, 25, 5, 4);
            oar.dispose();
        }
        // Salvagente a poppa.
        g.setColor(INK);
        g.fillOval(-49, -10, 20, 20);
        for (int angle = 0; angle < 360; angle += 45) {
            g.setColor(angle % 90 == 0 ? CREAM : new Color(235, 70, 57));
            g.fillArc(-48, -9, 18, 18, angle, 45);
        }
        g.setColor(INK);
        g.fillOval(-43, -4, 8, 8);
        g.setColor(BRASS);
        g.fillOval(-42, -3, 6, 6);
        drawAngler(g);
    }

    private static void drawAngler(Graphics2D g) {
        for (int side : new int[]{-1, 1}) {
            int y = side * 9;
            g.setColor(INK);
            g.fillOval(2, y - 4, 20, 9);
            g.setColor(new Color(70, 97, 158));
            g.fillRect(6, y - 3, 11, 6);
            g.setColor(INK);
            g.fillOval(-8, y - 6, 19, 13);
            g.setColor(CREAM);
            g.fillOval(-7, y - 5, 17, 11);
        }
        g.setColor(INK);
        g.fillOval(-13, -12, 31, 25);
        g.setColor(new Color(255, 201, 145));
        g.fillOval(-7, -10, 24, 21);
        g.fillRect(16, 1, 5, 5);
        g.setColor(INK);
        g.fillRect(13, -5, 2, 3);
        g.fillRect(13, 4, 2, 3);
        int[] hairX = {-16,-11,-13,-6,-2,2,9,10,14,9,10,5,0,-8,-7,-14,-11};
        int[] hairY = {-3,-6,-13,-11,-15,-12,-12,-8,-6,-2,7,13,11,14,10,8,3};
        g.setColor(new Color(183, 53, 38));
        g.fillPolygon(hairX, hairY, hairX.length);
        g.setColor(INK);
        g.drawPolygon(hairX, hairY, hairX.length);
        g.setColor(new Color(239, 93, 46));
        g.fillOval(-10, -10, 17, 16);
        g.fillRect(4, -7, 5, 4);
        g.setColor(new Color(255, 158, 69));
        g.fillRect(-6, -8, 6, 2);
        g.fillRect(-8, -6, 3, 3);
    }

    /** Zona, canna ed esca (US-19): stessa posizione in mare e alla Palafitta. In verde cio' che si puo' cambiare. */
    void drawEquipment(Graphics2D g, HudView hud, boolean canChangeRod, boolean canChangeBait) {
        String name = hud.getZoneLabel().toUpperCase(Locale.ROOT);
        int width = g.getFontMetrics(SMALL).stringWidth(name) + 22;
        plaque(g, 10, 9, width, 21);
        text(g, name, 10 + width / 2, 23, SMALL, GOLD);
        equipment(g, HUD_ROD, hud.getRodLabel(), canChangeRod);
        equipment(g, HUD_BAIT, hud.getBaitLabel(), canChangeBait);
    }

    private static void equipment(Graphics2D g, Rectangle r, String label, boolean changeable) {
        plaque(g, r.x, r.y, r.width, r.height);
        text(g, label.toUpperCase(Locale.ROOT), r.x + r.width / 2, r.y + 13, SMALL, changeable ? GREEN : CREAM);
    }

    void drawHud(Graphics2D g, FishingMinigame game, FishingResult result,
                 NewSpeciesNotifier news, String castHint, boolean saveFailed, boolean fishdexOwned) {
        plaque(g, MAP_BUTTON.x, MAP_BUTTON.y, MAP_BUTTON.width, MAP_BUTTON.height);
        text(g, "M  MAPPA", 343, 23, SMALL, CREAM);
        Rectangle pause = FishingPanel.PAUSE_BUTTON;
        plaque(g, pause.x, pause.y, pause.width, pause.height);
        text(g, game.isPaused() ? "RIPRENDI" : "P  PAUSA", 430, 23, SMALL, CREAM);
        if (fishdexOwned) {
            plaque(g, FISHDEX_BUTTON.x, FISHDEX_BUTTON.y, FISHDEX_BUTTON.width, FISHDEX_BUTTON.height);
            text(g, "F  FISHDEX", FISHDEX_BUTTON.x + FISHDEX_BUTTON.width / 2, FISHDEX_BUTTON.y + 14, SMALL, CREAM);
        }

        drawSeaEvent(g, game.seaEvent());

        if (game.isPaused()) {
            g.setColor(new Color(12, 14, 33, 155));
            g.fillRect(0, 0, 480, 270);
            plaque(g, 146, 104, 188, 58);
            text(g, "IN PAUSA", 240, 128, LARGE, GOLD);
            text(g, "Premi P per riprendere", 240, 148, SMALL, CREAM);
            return;
        }
        if (game.isCasting() || game.isStriking()) {
            drawMeter(g, game);
        } else if (result != null) {
            showResult(g, result, game, news.getLastMessage(), saveFailed);
            String reward = news.getBaitMessage().isEmpty() ? news.getZoneMessage() : news.getBaitMessage();
            if (!reward.isEmpty()) drawReward(g, reward);
        } else if (game.canCast()) {
            prompt(g, "LANCIA LA LENZA", GOLD, castHint);
        } else {
            prompt(g, "LANCIO " + game.quality(), qualityColor(game.quality()), game.boss().isPresent()
                    ? "Qualcosa di enorme si avvicina..." : "Attendi che il pesce abbocchi...");
        }
    }

    // Targhetta sotto il nome della zona (US-12). Con il mare calmo non c'è nulla da segnalare.
    private void drawSeaEvent(Graphics2D g, SeaEvent event) {
        String message = event.message();
        if (message.isEmpty()) return;
        int width = g.getFontMetrics(SMALL).stringWidth(message) + 22;
        plaque(g, 10, 35, width, 21);
        text(g, message, 10 + width / 2, 49, SMALL, CORAL);
    }

    // Esca ricevuta (US-13) o zona aperta (US-14): resta finche' il giocatore chiude la cattura.
    private static void drawReward(Graphics2D g, String message) {
        int width = g.getFontMetrics(SMALL).stringWidth(message) + 22;
        plaque(g, 240 - width / 2, 181, width, 21);
        text(g, message, 240, 195, SMALL, GOLD);
    }

    private static Color qualityColor(CastQuality quality) {
        return switch (quality) {
            case SCARSO -> CORAL;
            case BUONO -> GOLD;
            case OTTIMO -> GREEN;
        };
    }

    private static void drawMeter(Graphics2D g, FishingMinigame game) {
        plaque(g, 64, 190, 352, 71);
        int y = 221;
        int height = 13;
        g.setColor(INK);
        g.fillRect(TRACK_X - 2, y - 2, MovingBar.WIDTH + 4, height + 4);
        if (game.isCasting()) {
            text(g, "LANCIO", 121, 209, LARGE, GOLD);
            text(g, "Clic per fermare la linea", 300, 208, SMALL, CREAM);
            CastQuality[] levels = CastQuality.values();
            for (int i = 0; i < levels.length; i++) {
                CastQuality level = levels[i];
                int end = i + 1 == levels.length ? MovingBar.WIDTH : levels[i + 1].start();
                Color color = qualityColor(level);
                g.setColor(color);
                g.fillRect(TRACK_X + level.start(), y, end - level.start(), height);
                text(g, level.name(), TRACK_X + (level.start() + end) / 2, 250, SMALL, color);
            }
        } else {
            Boss boss = game.boss().orElse(null);
            text(g, boss == null ? "CATTURA" : "BOSS", 126, 209, LARGE, boss == null ? GREEN : CORAL);
            drawAttempts(g, game);
            text(g, "Centri " + game.hits() + "/" + game.requiredHits(), 126, 250, SMALL, GREEN);
            if (boss == null) text(g, "Clic sul verde", 240, 250, SMALL, CREAM);
            else text(g, boss.getDisplayName().toUpperCase(Locale.ROOT), 240, 250, SMALL, CORAL);
            text(g, "Prova " + (game.attempts() + 1) + "/" + game.maxAttempts(), 354, 250, SMALL, GOLD);
            long tenths = (game.remainingMs() + 99) / 100;
            text(g, "Tempo " + tenths / 10 + "," + tenths % 10 + " s", 349, 208, SMALL, CREAM);
            g.setColor(CORAL);
            g.fillRect(TRACK_X, y, MovingBar.WIDTH, height);
            g.setColor(GREEN);
            g.fillRect(TRACK_X + game.targetStart(), y, game.targetWidth(), height);
        }
        // Il centro della linea bianca coincide con il pixel usato per valutare il clic.
        int x = TRACK_X + game.markerPosition();
        g.setColor(new Color(255, 255, 255, 90));
        g.fillRect(TRACK_X, y, MovingBar.WIDTH, 2);
        g.setColor(INK);
        g.fillRect(x - 2, y - 2, 5, height + 4);
        g.setColor(Color.WHITE);
        g.fillRect(x, y - 3, 1, height + 6);
        g.fillPolygon(new int[]{x - 5, x + 5, x}, new int[]{y - 9, y - 9, y - 3}, 3);
    }

    private static void drawAttempts(Graphics2D g, FishingMinigame game) {
        for (int i = 0; i < game.maxAttempts(); i++) {
            int x = 234 + (i - game.maxAttempts() / 2) * 19;
            int y = 198;
            boolean played = i < game.attempts();
            boolean hit = played && game.hitAt(i);
            g.setColor(played ? (hit ? GREEN : CORAL) : (i == game.attempts() ? GOLD : BRASS));
            g.fillRect(x, y, 13, 12);
            g.setColor(INK);
            if (!played) {
                g.fillRect(x + 1, y + 1, 11, 10);
            } else if (hit) {
                for (int p = 0; p < 3; p++) g.fillRect(x + 2 + p, y + 5 + p, 2, 2);
                for (int p = 0; p < 6; p++) g.fillRect(x + 4 + p, y + 7 - p, 2, 2);
            } else {
                for (int p = 0; p < 6; p++) {
                    g.fillRect(x + 3 + p, y + 2 + p, 2, 2);
                    g.fillRect(x + 8 - p, y + 2 + p, 2, 2);
                }
            }
        }
    }

    private static void showResult(Graphics2D g, FishingResult result, FishingMinigame game,
                                   String newSpecies, boolean saveFailed) {
        String score = game.attempts() == 0 ? "" : game.hits() + " su " + game.attempts() + "   ";
        String retry = score + "[ Clicca qui per rilanciare ]";
        boolean boss = game.boss().isPresent();
        switch (result) {
            case MISSED -> prompt(g, boss ? "IL BOSS È SCAPPATO!" : "PESCE SCAPPATO!", CORAL, retry);
            case TOO_EARLY -> prompt(g, "TROPPO PRESTO!", CORAL, retry);
            case TOO_LATE -> prompt(g, "TROPPO TARDI!", CORAL, retry);
            case CAUGHT -> {
                String title = !newSpecies.isEmpty() ? newSpecies
                        : (boss ? "Boss catturato!  " : "Cattura!  ") + game.species();
                String hint = saveFailed ? "Errore salvataggio. Clic per chiudere" : score + "[ Clic per chiudere ]";
                prompt(g, title, GREEN, hint);
            }
        }
    }

    private static void prompt(Graphics2D g, String title, Color color, String hint) {
        plaque(g, RECAST_BUTTON.x, RECAST_BUTTON.y, RECAST_BUTTON.width, RECAST_BUTTON.height);
        Font font = g.getFontMetrics(LARGE).stringWidth(title) > RECAST_BUTTON.width - 22
                ? LARGE.deriveFont(15f) : LARGE;
        text(g, title, 240, 228, font, color);
        text(g, hint, 240, 245, SMALL, CREAM);
    }

    private static void plaque(Graphics2D g, int x, int y, int width, int height) {
        g.setColor(INK);
        g.fillRect(x, y, width, height + 2);
        g.setColor(BRASS);
        g.fillRect(x + 1, y + 1, width - 2, height - 2);
        g.setColor(GOLD);
        g.drawRect(x + 2, y + 2, width - 5, height - 5);
        g.setColor(NIGHT);
        g.fillRect(x + 3, y + 3, width - 6, height - 6);
        g.setColor(GOLD);
        g.fillRect(x + 1, y + 1, 4, 4);
        g.fillRect(x + width - 5, y + 1, 4, 4);
        g.fillRect(x + width - 5, y + height - 5, 4, 4);
        g.fillRect(x + 1, y + height - 5, 4, 4);
    }

    private static void text(Graphics2D g, String s, int center, int y, Font font, Color color) {
        g.setFont(font);
        int x = center - g.getFontMetrics().stringWidth(s) / 2;
        g.setColor(Color.BLACK);
        g.drawString(s, x + 1, y + 1);
        g.setColor(color);
        g.drawString(s, x, y);
    }
}
