#!/usr/bin/env python3
"""Rigenera le immagini di asset/intro con i testi in inglese.

Parte dalle immagini originali in italiano (lette dal commit git ORIGINALI),
cancella il testo e lo riscrive con lo stesso font pixel 5x7, la stessa
sfumatura e la stessa ombra. Nel cartellino "CAPITAN VENNY" riordina le
lettere originali per formare "CAPTAIN VENNY".

Uso (dalla radice del repository):
    python3 Provvisiorio/traduci_intro.py              # sovrascrive asset/intro
    python3 Provvisiorio/traduci_intro.py --out /tmp/x # scrive altrove (anteprima)

Per cambiare un testo basta modificare SCHERMATE o DIALOGHI e rilanciare.
"""
import argparse
import io
import subprocess
from pathlib import Path

from PIL import Image

REPO = Path(__file__).resolve().parents[1]
ORIGINALI = "34c08d5"  # commit con le immagini in italiano
CARTELLA = "asset/intro"

# --------------------------------------------------------------------------
# Testi
# --------------------------------------------------------------------------
SCHERMATE = {
    1: ["In 4050", "a severe pandemic", "strikes the Earth…"],
    2: ["Healthy people", "are forced to flee", "the planet", "in search of fortune"],
    3: ["Claudio,", "a young fisherman,", "sets off for a planet", "different from the one",
        "his family is heading to"],
    4: ["The day before landing,", "the ship's life support", "system fails",
        "in every occupied pod…"],
    5: ["except Claudio's,", "who is left as the only", "survivor on board."],
    6: ["The next day…"],
    7: ["The impact was so", "violent that Claudio", "lost consciousness"],
}

VENNY, CLAUDIO = "VENNY", "CLAUDIO"
DIALOGHI = {
    "01": (VENNY, "Hey, you! I fished you out of the middle of the sea, clinging to a piece of wreckage. I'm Captain Venny!"),
    "02": (CLAUDIO, "Where… where am I? What is this place? And what are you?"),
    "03": (VENNY, "You're on a planet covered in water. See that rocket over there? It was yours, right?"),
    "04": (CLAUDIO, "My ship… I'm the only survivor. Now I don't know how to get back."),
    "05": (VENNY, "Maybe I can help you. I know a way to get you back to Earth."),
    "06": (CLAUDIO, "Really?! Tell me everything, please!"),
    "07": (VENNY, "It's not free, young man. In return, I need a hand."),
    "08": (CLAUDIO, "What kind of hand?"),
    "11": (VENNY, "You're a fisherman. You fish, I study them and record them in my notebook."),
    "12": (CLAUDIO, "Why don't you fish yourself? You've got a boat, a rod, everything."),
    "13": (VENNY, "Uhm… well… I'm terribly afraid of water. I won't even go near the edge!"),
    "14": (CLAUDIO, "A sea captain who's afraid of water? That's a good one!"),
    "15": (VENNY, "Don't laugh! Every fish we catalog brings us closer to the way back to Earth."),
    "16": (CLAUDIO, "Alright, it's a deal. I'll fish for you, captain."),
    "17": (VENNY, "Perfect! Grab the rod and cast the line. Let's begin!"),
}

# --------------------------------------------------------------------------
# Font 5x7 (+2 righe di discendenti). I glifi senza commento sono estratti
# dalle immagini originali; quelli marcati "nuovo" sono disegnati a mano.
# --------------------------------------------------------------------------
_ = "....."
FONT = {
    '!': ['#', '#', '#', '#', '#', '.', '#', '.', '.'],
    "'": ['#', '#', '.', '.', '.', '.', '.', '.', '.'],
    ',': ['.', '.', '.', '.', '.', '.', '#', '#', '.'],
    '.': ['.', '.', '.', '.', '.', '.', '#', '.', '.'],
    '?': ['.###.', '#...#', '....#', '...#.', '..#..', '.....', '..#..', _, _],
    '…': [_, _, _, _, _, _, '#.#.#', _, _],  # nuovo
    '0': ['.###.', '#...#', '#..##', '#.#.#', '##..#', '#...#', '.###.', _, _],  # nuovo
    '4': ['...#.', '..##.', '.#.#.', '#..#.', '#####', '...#.', '...#.', _, _],  # nuovo
    '5': ['#####', '#....', '####.', '....#', '....#', '#...#', '.###.', _, _],  # nuovo
    'A': ['.###.', '#...#', '#...#', '#####', '#...#', '#...#', '#...#', _, _],  # nuovo
    'B': ['####.', '#...#', '#...#', '####.', '#...#', '#...#', '####.', _, _],  # nuovo
    'C': ['.###.', '#...#', '#....', '#....', '#....', '#...#', '.###.', _, _],
    'D': ['####.', '#...#', '#...#', '#...#', '#...#', '#...#', '####.', _, _],
    'E': ['#####', '#....', '#....', '####.', '#....', '#....', '#####', _, _],
    'F': ['#####', '#....', '#....', '####.', '#....', '#....', '#....', _, _],
    'G': ['.###.', '#...#', '#....', '#.###', '#...#', '#...#', '.###.', _, _],  # nuovo
    'H': ['#...#', '#...#', '#...#', '#####', '#...#', '#...#', '#...#', _, _],
    'I': ['###', '.#.', '.#.', '.#.', '.#.', '.#.', '###', '...', '...'],
    'L': ['#....', '#....', '#....', '#....', '#....', '#....', '#####', _, _],  # nuovo
    'M': ['#...#', '##.##', '#.#.#', '#.#.#', '#...#', '#...#', '#...#', _, _],  # nuovo
    'N': ['#...#', '##..#', '##..#', '#.#.#', '#..##', '#..##', '#...#', _, _],
    'O': ['.###.', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.', _, _],
    'P': ['####.', '#...#', '#...#', '####.', '#....', '#....', '#....', _, _],
    'R': ['####.', '#...#', '#...#', '####.', '#.#..', '#..#.', '#...#', _, _],  # nuovo
    'S': ['.####', '#....', '#....', '.###.', '....#', '....#', '####.', _, _],
    'T': ['#####', '..#..', '..#..', '..#..', '..#..', '..#..', '..#..', _, _],
    'U': ['#...#', '#...#', '#...#', '#...#', '#...#', '#...#', '.###.', _, _],
    'V': ['#...#', '#...#', '#...#', '#...#', '#...#', '.#.#.', '..#..', _, _],
    'W': ['#...#', '#...#', '#...#', '#.#.#', '#.#.#', '##.##', '#...#', _, _],  # nuovo
    'Y': ['#...#', '#...#', '.#.#.', '..#..', '..#..', '..#..', '..#..', _, _],  # nuovo
    'a': [_, _, '.###.', '....#', '.####', '#...#', '.####', _, _],
    'b': ['#....', '#....', '####.', '#...#', '#...#', '#...#', '####.', _, _],
    'c': [_, _, '.###.', '#...#', '#....', '#...#', '.###.', _, _],
    'd': ['....#', '....#', '.####', '#...#', '#...#', '#...#', '.####', _, _],
    'e': [_, _, '.###.', '#...#', '#####', '#....', '.###.', _, _],
    'f': ['..##', '.#..', '####', '.#..', '.#..', '.#..', '.#..', '....', '....'],
    'g': [_, _, '.####', '#...#', '#...#', '#...#', '.####', '....#', '.###.'],
    'h': ['#....', '#....', '####.', '#...#', '#...#', '#...#', '#...#', _, _],
    'i': ['#', '.', '#', '#', '#', '#', '#', '.', '.'],
    'j': ['..#', '...', '..#', '..#', '..#', '..#', '..#', '..#', '##.'],  # nuovo
    'k': ['#...', '#...', '#..#', '#.#.', '##..', '#.#.', '#..#', '....', '....'],  # nuovo
    'l': ['#', '#', '#', '#', '#', '#', '#', '.', '.'],
    'm': [_, _, '##.#.', '#.#.#', '#.#.#', '#.#.#', '#.#.#', _, _],
    'n': [_, _, '####.', '#...#', '#...#', '#...#', '#...#', _, _],
    'o': [_, _, '.###.', '#...#', '#...#', '#...#', '.###.', _, _],
    'p': [_, _, '####.', '#...#', '#...#', '#...#', '####.', '#....', '#....'],
    'q': [_, _, '.####', '#...#', '#...#', '#...#', '.####', '....#', '....#'],
    'r': [_, _, '#.##.', '##..#', '#....', '#....', '#....', _, _],
    's': [_, _, '.####', '#....', '.###.', '....#', '####.', _, _],
    't': ['.#..', '.#..', '####', '.#..', '.#..', '.#..', '..##', '....', '....'],
    'u': [_, _, '#...#', '#...#', '#...#', '#...#', '.####', _, _],
    'v': [_, _, '#...#', '#...#', '#...#', '.#.#.', '..#..', _, _],
    'w': [_, _, '#...#', '#...#', '#.#.#', '#.#.#', '.#.#.', _, _],  # nuovo
    'x': [_, _, '#...#', '.#.#.', '..#..', '.#.#.', '#...#', _, _],  # nuovo
    'y': [_, _, '#...#', '#...#', '#...#', '.####', '....#', '....#', '.###.'],
    'z': [_, _, '#####', '...#.', '..#..', '.#...', '#####', _, _],
}


class Stile:
    """Misure ricavate dalle immagini originali (in pixel dell'immagine 1920x1080)."""

    def __init__(self, pixel, spazio_lettere, spazio_parola, bande, ombre):
        self.pixel = pixel                  # lato di un pixel del font
        self.spazio_lettere = spazio_lettere
        self.spazio_parola = spazio_parola  # aggiunto allo spazio_lettere
        self.bande = bande                  # [(fino_a_y_relativa, colore)] dall'alto
        self.ombre = ombre                  # [(dy, colore)] disegnate in quest'ordine


STILE_DIALOGO = Stile(
    pixel=8, spazio_lettere=12, spazio_parola=24,
    bande=[(8, (255, 255, 255)), (24, (250, 252, 255)), (44, (232, 238, 248)), (10**6, (196, 206, 224))],
    ombre=[(4, (60, 66, 92))],
)
STILE_SCHERMATA = Stile(
    pixel=12, spazio_lettere=16, spazio_parola=36,
    bande=[(8, (255, 255, 255)), (36, (250, 252, 255)), (64, (232, 238, 248)), (10**6, (196, 206, 224))],
    ombre=[(8, (44, 50, 72)), (4, (80, 88, 116))],
)


def larghezza(testo, s):
    w = 0
    for i, ch in enumerate(testo):
        if ch == " ":
            w += s.spazio_parola
            continue
        w += len(FONT[ch][0]) * s.pixel
        if i < len(testo) - 1:
            w += s.spazio_lettere
    return w


def maschera_riga(testo, s):
    """Maschera (L) della riga: 255 dove c'è un pixel del font."""
    alt = 9 * s.pixel
    m = Image.new("L", (larghezza(testo, s) + s.pixel, alt), 0)
    x = 0
    for ch in testo:
        if ch == " ":
            x += s.spazio_parola
            continue
        glifo = FONT[ch]
        for r, riga in enumerate(glifo):
            for c, v in enumerate(riga):
                if v == "#":
                    m.paste(255, (x + c * s.pixel, r * s.pixel,
                                  x + (c + 1) * s.pixel, (r + 1) * s.pixel))
        x += len(glifo[0]) * s.pixel + s.spazio_lettere
    return m


def scrivi(img, testo, x, top, s):
    m = maschera_riga(testo, s)
    for dy, colore in s.ombre:
        img.paste(colore, (x, top + dy), m)
    sfumatura = Image.new("RGB", m.size)
    y0 = 0
    for fino, colore in s.bande:
        sfumatura.paste(colore, (0, y0, m.size[0], min(fino, m.size[1])))
        y0 = fino
        if y0 >= m.size[1]:
            break
    img.paste(sfumatura, (x, top), m)


def a_capo(testo, s, max_w):
    righe, cur = [], ""
    for parola in testo.split(" "):
        prova = parola if not cur else cur + " " + parola
        if larghezza(prova, s) <= max_w:
            cur = prova
        else:
            righe.append(cur)
            cur = parola
    righe.append(cur)
    return righe


# --------------------------------------------------------------------------
# Immagini
# --------------------------------------------------------------------------
def originale(nome):
    dati = subprocess.run(["git", "-C", str(REPO), "show", f"{ORIGINALI}:{CARTELLA}/{nome}"],
                          check=True, capture_output=True).stdout
    return Image.open(io.BytesIO(dati)).convert("RGB")


def schermata(n):
    righe = SCHERMATE[n]
    s = STILE_SCHERMATA
    img = Image.new("RGB", (1920, 1080), (0, 0, 0))
    passo = 12 * s.pixel                      # 144 px tra una riga e l'altra
    alt_blocco = len(righe) * passo - 3 * s.pixel
    top = (1080 - alt_blocco) // 2 + 10       # stessa posizione degli originali
    for i, riga in enumerate(righe):
        w = larghezza(riga, s)
        if w > 1840:
            raise ValueError(f"schermata {n}: riga troppo lunga ({w}px): {riga!r}")
        x = round((1920 - w) / 2 / 4) * 4
        scrivi(img, riga, x, top + i * passo, s)
    return img


SFONDO_BOX = (22, 20, 44)
COLORI_TESTO = {(255, 255, 255), (250, 252, 255), (232, 238, 248), (196, 206, 224), (60, 66, 92)}
AREA_TESTO = (130, 722, 1746, 1011)            # x0, y0, x1, y1 (esclusi cornice e freccia)
TESTO_X, TESTO_TOP, PASSO_RIGHE, MAX_RIGHE = 144, 732, 96, 3
MAX_W = AREA_TESTO[2] - TESTO_X - 8

COLORI_NOME = {(255, 244, 180), (255, 226, 120), (214, 160, 70), (24, 14, 12)}  # oro + ombra
CARTELLINO_X = (128, 792)                      # interno del cartellino di Venny


def cancella_testo(img):
    px = img.load()
    x0, y0, x1, y1 = AREA_TESTO
    for y in range(y0, y1):
        for x in range(x0, x1):
            if px[x, y] in COLORI_TESTO:
                px[x, y] = SFONDO_BOX
    rimasti = {px[x, y] for y in range(y0, y1) for x in range(x0, x1)} - {SFONDO_BOX}
    if rimasti:
        raise RuntimeError(f"pixel inattesi nell'area del testo: {sorted(rimasti)[:5]}")


def lettere_cartellino(img):
    """Righe (ya, yb) e colonne [inizio, fine] di ogni lettera del nome nel cartellino."""
    px = img.load()
    xa, xb = CARTELLINO_X
    righe = [y for y in range(600, 722) if any(px[x, y] in COLORI_NOME for x in range(xa, xb))]
    ya, yb = righe[0], righe[-1] + 1
    occ = [any(px[x, y] in COLORI_NOME for y in range(ya, yb)) for x in range(xa, xb)]
    segmenti, s = [], None
    for i, o in enumerate(occ + [False]):
        if o and s is None:
            s = i
        if not o and s is not None:
            segmenti.append((xa + s, xa + i - 1))
            s = None
    return ya, yb, segmenti


def capitan_in_captain(img):
    ya, yb, seg = lettere_cartellino(img)
    if len(seg) != 12:  # C A P I T A N  V E N N Y
        raise RuntimeError(f"attese 12 lettere nel cartellino, trovate {len(seg)}")
    capitan = seg[:7]
    pezzi = [img.crop((a, ya, b + 1, yb)) for a, b in capitan]
    spazi = [capitan[i + 1][0] - capitan[i][1] - 1 for i in range(6)]
    # lo sfondo del cartellino cambia solo in verticale: uso una colonna tra C e A
    colonna = img.crop((capitan[0][1] + 1, ya, capitan[0][1] + 2, yb))
    x0, x1 = capitan[0][0], capitan[-1][1]
    for x in range(x0, x1 + 1):
        img.paste(colonna, (x, ya))
    x = x0
    for k, idx in enumerate([0, 1, 2, 4, 5, 3, 6]):  # CAPITAN -> CAPTAIN
        img.paste(pezzi[idx], (x, ya))
        x += pezzi[idx].size[0] + (spazi[k] if k < 6 else 0)
    assert x - 1 == x1


def dialogo(k):
    chi, testo = DIALOGHI[k]
    img = originale(f"dialogo_mare_{k}.png")
    cancella_testo(img)
    if chi == VENNY:
        capitan_in_captain(img)
    righe = a_capo(testo, STILE_DIALOGO, MAX_W)
    if len(righe) > MAX_RIGHE:
        raise ValueError(f"dialogo {k}: il testo non sta in {MAX_RIGHE} righe: {righe}")
    for i, riga in enumerate(righe):
        scrivi(img, riga, TESTO_X, TESTO_TOP + i * PASSO_RIGHE, STILE_DIALOGO)
    return img


def main():
    ap = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    ap.add_argument("--out", default=str(REPO / CARTELLA), help="cartella di destinazione")
    out = Path(ap.parse_args().out)
    out.mkdir(parents=True, exist_ok=True)
    for n in SCHERMATE:
        schermata(n).save(out / f"schermata_intro_{n}.png", optimize=True)
    for k in DIALOGHI:
        dialogo(k).save(out / f"dialogo_mare_{k}.png", optimize=True)
    print(f"Scritte {len(SCHERMATE) + len(DIALOGHI)} immagini in {out}")


if __name__ == "__main__":
    main()
