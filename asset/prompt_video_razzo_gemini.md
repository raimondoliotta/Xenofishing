# Prompt per Gemini (Veo): video del razzo che parte dalla Terra

## Come usarlo

1. Su Gemini scegli la generazione video (Veo).
2. **Allega come immagine di riferimento** il primo frame di `asset/menu/sfondo_menu.gif`
   (va bene anche uno screenshot del menu). È il passaggio più importante: senza un'immagine
   Gemini inventa uno stile suo, come nel video attuale.
3. Incolla il **PROMPT** qui sotto (in inglese, perché Veo lo segue meglio).
4. Se il risultato ha ancora l'audio, toglilo con:
   `ffmpeg -i video.mp4 -an -c:v copy video_muto.mp4`

### Cosa non andava nel video attuale (perché il prompt insiste su certi punti)

- Lo stile è un finto pixel art "dipinto": troppi dettagli, sfumature, luci e ombre
  realistiche. Il menu invece ha colori piatti, pochi colori e pixel grandi.
- La palette è scura e rosso lava, mentre il menu ha un tramonto pesca/malva e un mare turchese.
- La scena cambia di continuo (pianeta di lava, Terra realistica, anelli, oceano in tempesta)
  e finisce con lo schianto e l'esplosione. Qui il video mostra solo il decollo dalla Terra.
- C'è l'audio.

---

## PROMPT

```
Silent 8-second 16:9 pixel art animation, no audio, no music, no sound effects.

STYLE (must match the attached reference image exactly): retro 16-bit pixel art,
low native resolution (about 480x270 pixels) upscaled with hard nearest-neighbor edges,
big clearly visible square pixels, flat colors, no gradients, no soft shading, no blur,
no anti-aliasing, no glow, no realistic lighting, no 3D. Limited palette of about 16 colors
taken from the reference: sky in horizontal flat bands going from peach (#ea987e, #d48b73)
to mauve (#c17e71, #ad706c, #95615a) to purple (#845662, #6f495c, #563548) to dark navy
(#262653, #181740); sea in turquoise and teal (#9ccbc0, #5ab4b6, #4995a5, #3d7e95, #245377);
accents in warm gold (#f0c060) and dark maroon. Clouds are small flat pixel shapes in pale
pink. Stars are single white pixels. Animation is stepped like a retro video game sprite,
around 12 frames per second, everything aligned to the same pixel grid.

SCENE: the rocket takes off from Earth.

0-2 s: Static wide shot of the same calm sunset seaside as the reference image: banded
peach-to-purple sky, turquoise sea with horizontal pixel waves, a wooden pier. At the end of
the pier stands a small retro rocket on a simple metal launch pad: chunky cartoon shape,
cream-white body, dark maroon nose cone and fins, a round porthole with a gold rim.
The engine ignites: flickering flames made of a few orange, yellow and white pixel blocks,
and round blocky pixel smoke puffs spreading on the pad.

2-4 s: Lift-off. The rocket rises vertically and the camera tilts up smoothly to follow it.
The sky bands scroll down, from peach through mauve to purple. A trail of round pixel smoke
puffs stays behind it. The rocket passes a couple of small pink pixel clouds.

4-6 s: The rocket leaves the atmosphere into dark navy space full of twinkling single-pixel
stars. In the sky are the teal ringed planet and the small pink moon from the reference image.

6-8 s: The camera pulls back. The Earth is now visible at the bottom of the frame as a large
simple pixel-art curve: turquoise ocean, a few flat green landmasses, a thin light-blue
atmosphere line. The rocket, now small, flies upward and away toward the teal ringed planet,
leaving a short flickering flame trail. Hold the last frame for half a second.

The whole video is calm, clean and readable, like a cutscene from a cozy indie pixel art
fishing game. Same art style, palette and pixel size in every frame.

AVOID: audio, text, title, logo, letters, watermark, people, characters, explosions,
crash, fire on the rocket body, lava, red apocalyptic sky, storm, realistic Earth texture,
space shuttle, photorealism, painterly detail, gradients, motion blur, lens flare, bloom,
camera shake, style changes between shots, scene cuts.
```

---

## Se il primo risultato non va bene

Rigenera aggiungendo in cima al prompt solo la correzione che serve:

- **Pixel troppo piccoli o immagine troppo dettagliata:**
  `Use even bigger pixels: native resolution 320x180, very few details, flat shapes only.`
- **Colori diversi dal menu:**
  `Use ONLY the colors of the attached reference image, no other colors.`
- **Il razzo cambia forma tra un'inquadratura e l'altra:**
  `The rocket is a single consistent sprite that never changes shape, size proportions or colors.`
- **Fa tagli di scena invece di un movimento continuo:**
  `One continuous shot with a single smooth camera tilt up, no cuts.`
- **Veo crea clip di 8 s:** se vuoi un video più lungo usa "Estendi" partendo dall'ultimo
  frame e incolla di nuovo la parte STYLE e AVOID, così lo stile resta lo stesso.
