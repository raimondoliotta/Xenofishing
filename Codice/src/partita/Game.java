package partita;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Partita in corso. E' il Product del Builder, l'Originator del Memento
 * e il Publisher dell'Observer che tiene aggiornato l'HUD.
 * Lo stato viene serializzato come stringa nel formato:
 * zone=PALAFITTA;level=0;rods=1,0,0,0;baits=0,0,0,0;equippedRod=CANNA_BASE;equippedBait=NESSUNA;tutorialCompleted=false;fishdexOwned=false;rocketAssembled=false;bosses=0,0,0,0;fishdex=nome:1|altro:0
 * La zona di ogni specie non viene salvata: fa parte del catalogo costruito dal Director.
 */
public class Game {

    private Zone zone;
    private Fishdex fishdex;
    private Inventory inventory;
    private int level;
    private boolean tutorialCompleted;
    private boolean fishdexOwned;
    private boolean rocketAssembled;
    private final Set<Boss> caughtBosses = EnumSet.noneOf(Boss.class);
    private Rod equippedRod = Rod.CANNA_BASE;
    private Bait equippedBait = Bait.NESSUNA;
    private final List<HudListener> listeners = new ArrayList<>();

    public boolean isTutorialCompleted() { return tutorialCompleted; }
    public void setTutorialCompleted(boolean value) { tutorialCompleted = value; }

    /** @return true se Capitan Venny ha gia' consegnato il Fishdex. */
    public boolean hasFishdex() { return fishdexOwned; }
    public void setFishdexOwned(boolean b) { fishdexOwned = b; }

    /** @return true se il razzo e' gia' stato assemblato con Capitan Venny. */
    public boolean isRocketAssembled() { return rocketAssembled; }
    public void setRocketAssembled(boolean b) { rocketAssembled = b; }

    /** @return true se il boss e' gia' stato catturato (US-14). */
    public boolean isBossCaught(Boss b) { return caughtBosses.contains(b); }
    public void setBossCaught(Boss b) { caughtBosses.add(b); }

    public Game() {
        this.zone = Zone.PALAFITTA;
        this.fishdex = new Fishdex();
        this.inventory = new Inventory();
        this.level = 0;
    }

    // ------------------------- Observer (US-19) -------------------------

    /** Iscrive l'HUD e lo aggiorna subito con lo stato attuale. */
    public void subscribe(HudListener l) {
        listeners.add(l);
        l.update(this);
    }

    private void notifyListeners() {
        for (HudListener l : new ArrayList<>(listeners)) {
            l.update(this);
        }
    }

    // ------------------------- equipaggiamento (US-19) -------------------------

    public Rod getEquippedRod() { return equippedRod; }
    public Bait getEquippedBait() { return equippedBait; }

    public void equipRod(Rod r) {
        if (!owns(r)) throw new IllegalArgumentException("Canna non posseduta: " + r);
        equippedRod = r;
        notifyListeners();
    }

    /** Bait.NESSUNA toglie l'esca. */
    public void equipBait(Bait b) {
        if (!owns(b)) throw new IllegalArgumentException("Esca non posseduta: " + b);
        equippedBait = b;
        notifyListeners();
    }

    public boolean owns(Rod r) {
        return inventory.hasRod(r.getIndex());
    }

    public boolean owns(Bait b) {
        return b == Bait.NESSUNA || inventory.hasBait(b.getIndex());
    }

    // ------------------------- Memento -------------------------

    public GameMemento createMemento() {
        StringBuilder sb = new StringBuilder();
        sb.append("zone=").append(zone.name());
        sb.append(";level=").append(level);
        sb.append(";rods=").append(joinFlags(inventory.getRods()));
        sb.append(";baits=").append(joinFlags(inventory.getBaits()));
        sb.append(";equippedRod=").append(equippedRod.name());
        sb.append(";equippedBait=").append(equippedBait.name());
        sb.append(";tutorialCompleted=").append(tutorialCompleted);
        sb.append(";fishdexOwned=").append(fishdexOwned);
        sb.append(";rocketAssembled=").append(rocketAssembled);
        sb.append(";bosses=").append(joinFlags(
                Arrays.stream(Boss.values()).map(caughtBosses::contains).toList()));
        sb.append(";fishdex=");
        boolean first = true;
        for (Map.Entry<String, Boolean> e : fishdex.getCaught().entrySet()) {
            if (!first) {
                sb.append('|');
            }
            sb.append(e.getKey()).append(':').append(e.getValue() ? '1' : '0');
            first = false;
        }
        return new GameMemento(sb.toString());
    }

    public void restore(GameMemento m) {
        List<Boolean> rods = new ArrayList<>();
        List<Boolean> baits = new ArrayList<>();
        fishdex.clearCaught();
        tutorialCompleted = true; // I vecchi salvataggi sono partite gia' avviate.
        fishdexOwned = true; // Per lo stesso motivo hanno gia' il Fishdex.
        equippedRod = Rod.CANNA_BASE; // I vecchi salvataggi non hanno l'equipaggiamento.
        equippedBait = Bait.NESSUNA;
        rocketAssembled = false; // Il finale invece non esisteva ancora.
        caughtBosses.clear(); // E nemmeno i boss.

        for (String field : m.getState().split(";")) {
            String[] kv = field.split("=", 2);
            String key = kv[0];
            String value = kv.length > 1 ? kv[1] : "";
            switch (key) {
                case "zone" -> zone = Zone.valueOf(value);
                case "level" -> level = Integer.parseInt(value);
                case "tutorialCompleted" -> tutorialCompleted = Boolean.parseBoolean(value);
                case "fishdexOwned" -> fishdexOwned = Boolean.parseBoolean(value);
                case "equippedRod" -> equippedRod = Rod.valueOf(value);
                case "equippedBait" -> equippedBait = Bait.valueOf(value);
                case "rocketAssembled" -> rocketAssembled = Boolean.parseBoolean(value);
                case "rods" -> rods = parseFlags(value);
                case "baits" -> baits = parseFlags(value);
                case "bosses" -> {
                    List<Boolean> caught = parseFlags(value);
                    for (Boss b : Boss.values()) {
                        if (b.ordinal() < caught.size() && caught.get(b.ordinal())) caughtBosses.add(b);
                    }
                }
                case "fishdex" -> {
                    if (!value.isEmpty()) {
                        for (String entry : value.split("\\|")) {
                            int sep = entry.lastIndexOf(':');
                            fishdex.setCaught(entry.substring(0, sep), entry.endsWith("1"));
                        }
                    }
                }
                default -> { /* campo sconosciuto: ignorato */ }
            }
        }
        inventory = new Inventory(rods, baits);
        if (!owns(equippedRod)) equippedRod = Rod.CANNA_BASE;
        if (!owns(equippedBait)) equippedBait = Bait.NESSUNA;
        notifyListeners();
    }

    private static String joinFlags(List<Boolean> flags) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < flags.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(flags.get(i) ? '1' : '0');
        }
        return sb.toString();
    }

    private static List<Boolean> parseFlags(String value) {
        List<Boolean> flags = new ArrayList<>();
        if (!value.isEmpty()) {
            for (String f : value.split(",")) {
                flags.add("1".equals(f));
            }
        }
        return flags;
    }

    public Zone getZone() { return zone; }
    public void setZone(Zone zone) {
        this.zone = zone;
        notifyListeners();
    }

    public Fishdex getFishdex() { return fishdex; }
    public void setFishdex(Fishdex fishdex) { this.fishdex = fishdex; }

    public Inventory getInventory() { return inventory; }
    public void setInventory(Inventory inventory) { this.inventory = inventory; }

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
}
