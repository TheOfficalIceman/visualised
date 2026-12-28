"""Makes one vertical ad. Run: python3 render.py <lang> <folder with the voice wavs> <output folder> [preview]"""
import json
import subprocess
import sys
import wave
from pathlib import Path

import numpy as np
from playwright.sync_api import sync_playwright

HERE = Path(__file__).resolve().parent
FPS, RATE = 30, 44100
ADS = {
    "en": {"heads": ["Still on plain PvP?", "Visualised PvP", "123 modules", "Make it yours", "One Play button", "Join Visualised SMP"]},
    "ar": {"rtl": True, "heads": ["لسه بتلعب عادي؟", "Visualised PvP", "١٢٣ إضافة", "على ذوقك", "زر تشغيل واحد", "انضم إلى Visualised SMP"],
           # The voice spells the name in Arabic letters; on screen it stays as written on Discord.
           "caps": {1: "تعرّف على Visualised PvP", 5: "انضم إلى سيرفر Visualised لتحصل عليه. الرابط في البايو"}},
    "fr": {"heads": ["Encore en PvP classique ?", "Visualised PvP", "123 modules", "À ton goût", "Un seul bouton", "Rejoins Visualised SMP"]},
    "es": {"heads": ["¿PvP de siempre?", "Visualised PvP", "123 módulos", "Hazlo tuyo", "Un solo botón", "Únete a Visualised SMP"]},
    "de": {"heads": ["Noch normales PvP?", "Visualised PvP", "123 Module", "Ganz wie du willst", "Ein Knopf", "Komm auf Visualised SMP"]},
}


def voice(path):
    with wave.open(str(path), "rb") as f:
        rate = f.getframerate()
        data = np.frombuffer(f.readframes(f.getnframes()), "<i2").astype(float) / 32768
    at = np.arange(int(len(data) * RATE / rate)) * rate / RATE
    data = np.interp(at, np.arange(len(data)), data)
    return data * .9 / np.abs(data).max()


def sound(path, clips, scenes, length):
    """Voice over an original beat that dips while someone is talking."""
    t = np.arange(int(length * RATE)) / RATE
    music, speech, duck = np.zeros_like(t), np.zeros_like(t), np.ones_like(t)

    def add(track, start, s):
        a = int(start * RATE)
        b = min(len(track), a + len(s))
        if b > a:
            track[a:b] += s[: b - a]

    def tone(freq, secs, decay, gain, harmonics=(1, .3, .12)):
        x = np.arange(int(secs * RATE)) / RATE
        s = sum(g * np.sin(2 * np.pi * freq * (i + 1) * x) for i, g in enumerate(harmonics))
        return s * np.minimum(1, x / .008) * np.exp(-x * decay) * np.minimum(1, (secs - x) / .05) * gain

    note = lambda n: 440 * 2 ** ((n - 69) / 12)
    chords = [(57, 60, 64), (53, 57, 60), (48, 52, 55), (55, 59, 62)]
    rng = np.random.default_rng(7)
    for bar in range(int(length // 1.875) + 1):
        at, chord = bar * 1.875, chords[bar % 4]
        for n in chord:
            add(music, at, tone(note(n), 2.0, .5, .07, (1, .5, .2)))
        for beat in range(4):
            b = at + beat * .46875
            x = np.arange(int(.2 * RATE)) / RATE
            add(music, b, np.sin(2 * np.pi * (48 * x + 70 / 30 * (1 - np.exp(-30 * x)))) * np.exp(-x * 16) * .5)
            hat = int(.05 * RATE)
            add(music, b + .234, rng.standard_normal(hat) * np.exp(-np.arange(hat) / RATE * 90) * .06)
            add(music, b + .234, tone(note(chord[0] - 24), .22, 6, .2, (1, .4)))
        for step in range(8):
            add(music, at + step * .234, tone(note(chord[step % 3] + 12), .28, 11, .08))
    for (start, _), clip in zip(scenes, clips):
        add(speech, start + .12, clip)
        add(duck, start + .12, np.full(len(clip), -.7))
        if start:
            x = np.arange(int(.5 * RATE)) / RATE
            add(music, start - .3, np.diff(rng.standard_normal(len(x) + 1)) * np.exp(-((x - .3) / .11) ** 2) * .1)
    fade = int(.15 * RATE)
    duck = np.convolve(duck, np.ones(fade) / fade, "same")
    mix = music * duck * .8 * np.minimum(1, (length - t) / 1.2) + speech
    mix = np.tanh(mix) / np.tanh(1.3) * .9
    with wave.open(str(path), "wb") as f:
        f.setnchannels(1)
        f.setsampwidth(2)
        f.setframerate(RATE)
        f.writeframes((np.clip(mix, -1, 1) * 32767).astype("<i2").tobytes())


lang, voices, out = sys.argv[1], Path(sys.argv[2]), Path(sys.argv[3])
spoken = json.loads((HERE / "lines.json").read_text(encoding="utf-8"))[lang]["lines"]
ad = dict(ADS[lang])
ad["caps"] = [ad.get("caps", {}).get(i, line.replace("S M P", "SMP")) for i, line in enumerate(spoken)]
clips = [voice(voices / f"{lang}{i}.wav") for i in range(len(spoken))]
scenes, at = [], 0.0
for i, clip in enumerate(clips):
    secs = max(2.0, len(clip) / RATE + .45) + (1.6 if i == len(clips) - 1 else 0)
    secs = round(secs * FPS) / FPS
    scenes.append((at, at + secs))
    at += secs

with sync_playwright() as p:
    browser = p.chromium.launch(args=["--allow-file-access-from-files"])
    page = browser.new_page(viewport={"width": 1080, "height": 1920})
    errors = []
    page.on("pageerror", lambda e: errors.append(str(e)))
    page.goto((HERE / "ad.html").as_uri())
    page.evaluate("([a, s]) => setup(a, s)", [ad, scenes])
    page.wait_for_load_state("networkidle")
    page.evaluate("document.fonts.ready")
    if "preview" in sys.argv:
        for i, (start, end) in enumerate(scenes):
            page.evaluate(f"render({start + (end - start) * .75})")
            page.screenshot(path=str(out / f"{lang}_frame{i}.jpg"), type="jpeg", quality=85)
    else:
        wav = out / f"{lang}.wav"
        sound(wav, clips, scenes, at)
        part = out / f"{lang}.part.mp4"
        ffmpeg = subprocess.Popen(
            ["ffmpeg", "-y", "-loglevel", "error", "-f", "image2pipe", "-framerate", str(FPS), "-i", "-", "-i", str(wav),
             "-c:v", "libx264", "-preset", "veryfast", "-crf", "21", "-pix_fmt", "yuv420p", "-c:a", "aac", "-b:a", "160k",
             "-movflags", "+faststart", "-shortest", str(part)], stdin=subprocess.PIPE)
        for n in range(round(at * FPS)):
            page.evaluate(f"render({n / FPS})")
            ffmpeg.stdin.write(page.screenshot(type="jpeg", quality=92))
        ffmpeg.stdin.close()
        if ffmpeg.wait() == 0:
            part.rename(out / f"VisualisedPvP-tiktok-{lang}.mp4")
            wav.unlink()
    print(lang, round(at, 1), "s", errors)
    browser.close()
