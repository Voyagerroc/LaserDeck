# -*- coding: utf-8 -*-
"""Magaza gorsellerini uret.html'den uretir (headless Chrome + Pillow).

    python android/play/assets-src/uret.py            # ekran-1..4, en + tr
    python android/play/assets-src/uret.py --one      # one-cikan.png de

Cikti: android/play/gorseller/<dil>/ekran-N.png, 1080x1920, RGB (alfa yok).
Telefon alani ham/<dil>/ekran-N.png icindeki GERCEK uygulama yakalamasidir.
"""
import os
import pathlib
import subprocess
import sys
import tempfile

from PIL import Image

HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "gorseller"
CHROME = os.environ.get("CHROME", r"C:\Program Files\Google\Chrome\Application\chrome.exe")


def render(kare, dil, size, target):
    w, h = size
    with tempfile.TemporaryDirectory() as tmp:
        raw = pathlib.Path(tmp) / "kare.png"
        url = (HERE / "uret.html").as_uri() + "?kare=%s&dil=%s" % (kare, dil)
        subprocess.run(
            [CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars",
             "--force-device-scale-factor=1", "--window-size=%d,%d" % (w, h),
             "--virtual-time-budget=4000", "--screenshot=" + str(raw), url],
            check=True, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        img = Image.open(raw).convert("RGB")
        if img.size != (w, h):
            img = img.crop((0, 0, w, h))
        assert img.size == (w, h), img.size
        target.parent.mkdir(parents=True, exist_ok=True)
        img.save(target, "PNG", optimize=True)
    print(target.relative_to(HERE.parent), img.size, img.mode, target.stat().st_size)


def main():
    for dil in ("en", "tr"):
        for n in (1, 2, 3, 4):
            render(str(n), dil, (1080, 1920), OUT / dil / ("ekran-%d.png" % n))
        if "--one" in sys.argv:
            render("one", dil, (1024, 500), OUT / dil / "one-cikan.png")


if __name__ == "__main__":
    main()
