"""Renders the fallback backgrounds (also used by the launcher) from the 3D scenes."""
import functools
import http.server
import shutil
import threading
from pathlib import Path

from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent.parent
handler = functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(ROOT / "website"))
server = http.server.ThreadingHTTPServer(("127.0.0.1", 8124), handler)
threading.Thread(target=server.serve_forever, daemon=True).start()
with sync_playwright() as p:
    browser = p.chromium.launch(args=["--use-gl=angle", "--use-angle=swiftshader", "--enable-unsafe-swiftshader"])
    page = browser.new_page(viewport={"width": 1600, "height": 900}, reduced_motion="reduce")
    for slug, name, copy in (("index", "world", "world.jpg"), ("download", "chamber", "hero.jpg")):
        page.goto(f"http://127.0.0.1:8124/{slug}.html")
        page.wait_for_selector("#gl")
        page.wait_for_timeout(5000)
        page.add_style_tag(content="body > :not(#gl) { display: none !important } #gl { filter: none !important }")
        page.wait_for_timeout(1500)
        page.screenshot(path=str(ROOT / f"website/assets/{name}.jpg"), type="jpeg", quality=82)
        shutil.copy(ROOT / f"website/assets/{name}.jpg", ROOT / f"launcher/renderer/{copy}")
    browser.close()
server.shutdown()
