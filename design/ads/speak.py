"""Records every line in lines.json with Piper (pip install piper-tts). Run from an empty folder: speak.py lines.json"""
import json
import subprocess
import sys
import urllib.request
import wave
from pathlib import Path

from piper import PiperVoice

for lang, ad in json.loads(Path(sys.argv[1]).read_text(encoding="utf-8")).items():
    name = ad["voice"]
    subprocess.run([sys.executable, "-m", "piper.download_voices", name], check=True)
    locale, speaker, quality = name.split("-")
    card = f"https://huggingface.co/rhasspy/piper-voices/raw/main/{locale[:2]}/{locale}/{speaker}/{quality}/MODEL_CARD"
    Path(f"out/{lang}.txt").write_bytes(urllib.request.urlopen(card, timeout=60).read())
    voice = PiperVoice.load(f"{name}.onnx")
    for i, line in enumerate(ad["lines"]):
        with wave.open(f"out/{lang}{i}.wav", "wb") as f:
            voice.synthesize_wav(line, f)
