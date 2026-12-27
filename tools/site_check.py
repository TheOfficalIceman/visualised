"""Screenshots the website with a real browser and reports textures that could not be loaded."""
import functools
import http.server
import sys
import threading
from pathlib import Path

from playwright.sync_api import sync_playwright

ROOT = Path(__file__).resolve().parent.parent
OUT = Path(sys.argv[1] if len(sys.argv) > 1 else "site-shots")
OUT.mkdir(parents=True, exist_ok=True)

handler = functools.partial(http.server.SimpleHTTPRequestHandler, directory=str(ROOT / "website"))
server = http.server.ThreadingHTTPServer(("127.0.0.1", 8123), handler)
threading.Thread(target=server.serve_forever, daemon=True).start()

report = []
with sync_playwright() as p:
    browser = p.chromium.launch(args=["--use-gl=angle", "--use-angle=swiftshader", "--enable-unsafe-swiftshader",
                                      "--ignore-gpu-blocklist"])
    for name, size in (("desk", (1280, 720)), ("phone", (390, 844))):
        for slug in ("index", "download", "changelog", "features"):
            page = browser.new_page(viewport={"width": size[0], "height": size[1]})
            page.on("console", lambda m: m.type in ("warning", "error") and report.append(m.text))
            page.on("pageerror", lambda e: report.append(str(e)))
            page.goto(f"http://127.0.0.1:8123/{slug}.html")
            page.wait_for_timeout(9000)
            page.screenshot(path=str(OUT / f"{name}_{slug}.png"))
            if name == "desk" and slug == "index":
                page.screenshot(path=str(OUT / "desk_full.png"), full_page=True)
            real = page.evaluate("[document.querySelectorAll('img.mc-real').length,"
                                 " document.querySelectorAll('img[data-cube], img[data-item]').length]")
            report.append(f"{name} {slug}: {real[0]} of {real[1]} pictures use game textures")
            page.close()
    browser.close()
server.shutdown()
(OUT / "report.txt").write_text("\n".join(report) + "\n")
print("\n".join(report))
