# -*- coding: utf-8 -*-
"""
site/surum.json dosyasini build.gradle.kts'ten uretir.

YALNIZCA "site" (yan yukleme) dagitimi icindir. Google Play surumunde
uygulama ici guncelleme yoktur (play flavor'da UpdateChecker ve INTERNET
izni bulunmaz); Play AAB'si `gradlew :app:bundlePlayRelease` ile uretilir ve
bu betikle ilgisi yoktur.

Neden betik: surum numarasi uc yerde birden geciyor (gradle, APK dosya adi,
surum bildirimi). Elle tutulan bir kopya er ya da gec suruklenir ve uygulama
ya hic guncelleme gormez ya da olmayan bir dosyaya yonlendirir.

Notlar: arguman verilmezse kok dizindeki CHANGELOG.md'nin ilgili surum
bolumundeki "### Sürüm notu (TR)" blogu okunur (tek kaynak).

Kullanim (play/ klasorunde):
    python surum-uret.py                 # notu CHANGELOG.md'den al
    python surum-uret.py "Yenilikler"    # notu elle ver
    python surum-uret.py --kontrol       # APK aramadan yalnizca surum.json yaz
Ardindan: npx wrangler deploy  (bkz. DEPLOY.md)
"""
import io
import json
import os
import re
import sys

BASE = "https://laserdeck-ptt.voyagerroc.workers.dev"
HERE = os.path.dirname(os.path.abspath(__file__))
GRADLE = os.path.join(HERE, "..", "app", "build.gradle.kts")
CHANGELOG = os.path.join(HERE, "..", "..", "CHANGELOG.md")
SITE = os.path.join(HERE, "site")
NOT_BASLIGI = "### Sürüm notu (TR)"


def oku_surum():
    src = io.open(GRADLE, encoding="utf-8").read()
    kod = re.search(r"versionCode\s*=\s*(\d+)", src)
    ad = re.search(r'versionName\s*=\s*"([^"]+)"', src)
    if not kod or not ad:
        raise SystemExit("build.gradle.kts icinde surum bulunamadi")
    return int(kod.group(1)), ad.group(1)


def oku_not(surum_adi):
    """CHANGELOG.md icinde '## [surum]' bolumunun TR surum notunu dondurur."""
    if not os.path.exists(CHANGELOG):
        return ""
    metin = io.open(CHANGELOG, encoding="utf-8").read()
    bolum = re.search(
        r"^## \[" + re.escape(surum_adi) + r"\][^\n]*\n(.*?)(?=^## \[|\Z)",
        metin, re.S | re.M,
    )
    if not bolum:
        return ""
    blok = bolum.group(1)
    i = blok.find(NOT_BASLIGI)
    if i < 0:
        return ""
    govde = blok[i + len(NOT_BASLIGI):]
    j = govde.find("\n###")
    if j >= 0:
        govde = govde[:j]
    return " ".join(govde.split())


def main():
    argumanlar = [a for a in sys.argv[1:] if a != "--kontrol"]
    kontrol = "--kontrol" in sys.argv[1:]

    kod, ad = oku_surum()
    apk_adi = "laserdeck-ptt-%s.apk" % ad
    apk_yolu = os.path.join(SITE, apk_adi)
    if not kontrol and not os.path.exists(apk_yolu):
        raise SystemExit(
            "APK site klasorunde yok: %s\n"
            "Once site flavor'ini derleyip IMZALAYIP kopyala (Play AAB'si degil!):\n"
            "  gradlew :app:assembleSiteRelease\n"
            "  cp app/build/outputs/apk/site/release/app-site-release.apk play/site/%s"
            % (apk_adi, apk_adi)
        )

    notlar = argumanlar[0] if argumanlar else oku_not(ad)
    if not notlar:
        print("UYARI: surum notu bos (CHANGELOG.md'de '## [%s]' / '%s' yok)" % (ad, NOT_BASLIGI))
    if len(notlar) > 500:
        raise SystemExit("Surum notu 500 karakteri asiyor (%d)" % len(notlar))

    manifest = {
        "versionCode": kod,
        "versionName": ad,
        "apk": "%s/%s" % (BASE, apk_adi),
        "notes": notlar,
    }
    hedef = os.path.join(SITE, "surum.json")
    # Depoda surum.json CRLF ile izleniyor (git ls-files --eol: i/crlf);
    # LF yazmak her uretimde sahte bir diff yaratiyordu.
    io.open(hedef, "w", encoding="utf-8", newline="\r\n").write(
        json.dumps(manifest, ensure_ascii=False, indent=2) + "\n"
    )
    print("surum.json yazildi: %s (kod %d)" % (ad, kod))
    print(json.dumps(manifest, ensure_ascii=False))


if __name__ == "__main__":
    main()
