"""Films trailer.html frame by frame and adds music made here. Run: python3 render.py [preview]"""
import subprocess
import sys
import wave
from pathlib import Path

import numpy as np
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
ASSETS = HERE.parent.parent / "website/assets"
FPS, LENGTH, RATE = 30, 30, 44100


def music(path):
    """An original loop: pads, bass, kick, hats and a plucked arpeggio at 120 beats a minute."""
    t = np.arange(LENGTH * RATE) / RATE
    mix = np.zeros_like(t)

    def add(start, sound):
        a = int(start * RATE)
        b = min(len(mix), a + len(sound))
        mix[a:b] += sound[: b - a]

    def tone(freq, length, decay, gain, harmonics=(1, .3, .12)):
        x = np.arange(int(length * RATE)) / RATE
        s = sum(g * np.sin(2 * np.pi * freq * (i + 1) * x) for i, g in enumerate(harmonics))
        env = np.minimum(1, x / .008) * np.exp(-x * decay) * np.minimum(1, (length - x) / .05)
        return s * env * gain

    note = lambda n: 440 * 2 ** ((n - 69) / 12)
    chords = [(57, 60, 64), (53, 57, 60), (48, 52, 55), (55, 59, 62)]  # Am F C G
    rng = np.random.default_rng(7)
    for bar in range(15):
        chord = chords[bar % 4]
        at = bar * 2.0
        for n in chord:
            add(at, tone(note(n), 2.1, .5, .07, (1, .5, .2)))
        for beat in range(4):
            b = at + beat * .5
            if at >= 4:
                x = np.arange(int(.22 * RATE)) / RATE
                add(b, np.sin(2 * np.pi * (48 * x + 70 / 30 * (1 - np.exp(-30 * x)))) * np.exp(-x * 16) * .55)
                add(b + .25, rng.standard_normal(int(.05 * RATE)) * np.exp(-np.arange(int(.05 * RATE)) / RATE * 90) * .06)
                add(b + .25, tone(note(chord[0] - 24), .24, 6, .22, (1, .4)))
        for step in range(8):
            add(at + step * .25, tone(note(chord[step % 3] + 12 + (12 if step % 4 == 3 else 0)), .3, 11, .09))
    for cut in (5, 10, 14, 19, 23):
        x = np.arange(int(.7 * RATE)) / RATE
        noise = np.diff(rng.standard_normal(len(x) + 1))
        add(cut - .45, noise * np.exp(-((x - .45) / .16) ** 2) * .09)
        add(cut, tone(55, .9, 4, .4, (1,)))
    mix *= np.minimum(1, t / .3) * np.minimum(1, (LENGTH - t) / 1.5)
    mix = np.tanh(mix * 1.1) * .85
    with wave.open(str(path), "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(RATE)
        f.writeframes((mix * 32767).astype("<i2").tobytes())


with sync_playwright() as p:
    browser = p.chromium.launch(args=["--allow-file-access-from-files"])
    page = browser.new_page(viewport={"width": 1920, "height": 1080})
    errors = []
    page.on("pageerror", lambda e: errors.append(str(e)))
    page.goto((HERE / "trailer.html").as_uri())
    page.wait_for_load_state("networkidle")
    page.evaluate("document.fonts.ready")
    if "preview" in sys.argv:
        for i, t in enumerate((3.5, 7.5, 16.5, 21.5, 28.5)):
            page.evaluate(f"render({t})")
            page.screenshot(path=f"/tmp/claude-0/-home-claude/28de7091-5d34-5cfe-963b-06a4d06809bd/scratchpad/frame{i}.jpg", type="jpeg", quality=85)
        print(errors)
        sys.exit()
    sound = HERE / "music.wav"
    music(sound)
    part = ASSETS / "trailer.part.mp4"
    ffmpeg = subprocess.Popen(
        ["ffmpeg", "-y", "-loglevel", "error", "-f", "image2pipe", "-framerate", str(FPS), "-i", "-", "-i", str(sound),
         "-c:v", "libx264", "-preset", "medium", "-crf", "23", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k",
         "-movflags", "+faststart", "-shortest", str(part)], stdin=subprocess.PIPE)
    for n in range(LENGTH * FPS):
        page.evaluate(f"render({n / FPS})")
        ffmpeg.stdin.write(page.screenshot(type="jpeg", quality=92))
    ffmpeg.stdin.close()
    if ffmpeg.wait() == 0:
        part.rename(ASSETS / "trailer.mp4")
        sound.unlink()
    browser.close()
