# LaserDeck PTT sitesi: dağıtım

Site `android/play/site/` klasörüdür; Cloudflare Worker (assets-only), ad `laserdeck-ptt`,
adres `https://laserdeck-ptt.voyagerroc.workers.dev`. Yapılandırma: `android/play/wrangler.jsonc`.

Sitede yalnızca **site** flavor'ının APK'sı durur (yan yükleme, uygulama içi güncelleme
denetimi var). Google Play'e giden **play** flavor'ında (AAB) güncelleme denetimi ve
INTERNET izni yoktur; Play AAB'si siteye konmaz. İki yapı farklı anahtarla imzalıdır.

`test.html` artık yalnızca Google Play'e yönlendiren küçük bir sayfadır (eski kapalı
test / APK yedek yolu kaldırıldı).

## Tuzak: APK depoda yok

`*.apk` `.gitignore`'dadır. Bu yüzden temiz bir klonun `site/` klasöründe APK bulunmaz.
`wrangler deploy` klasörün tamamını yeni sürüm olarak yayınlar; APK klasörde yoksa canlıdan
KALDIRILIR. Sonuç: `laserdeck-ptt-2.1.x.apk` 404 olur ve site sürümünün uygulama içi
güncellemesi kırılır (Play sürümü etkilenmez; onda güncelleme denetimi yok).

Dağıtımdan önce APK(lar) `site/` içine konur ve SHA-256 denetlenir. `surum.json` depoda
2.1.1'i gösteriyor: `laserdeck-ptt-2.1.1.apk` klasöre konmadan deploy edilirse yan yükleme
kullanıcıları 404'e giden bir güncelleme şeridi görür.

Durum (2026-12-08): canlı site hâlâ 2.1.0'ı gösteriyor (`surum.json` 2.1.0/14,
`laserdeck-ptt-2.1.1.apk` 404). Depodaki `site/index.html` "v2.1.1 · Google Play
kapalı test" yazıyor; versionCode 15 Play kapalı testine yüklenmeden ve 2.1.1 site
APK'sı klasöre konmadan deploy etme, yoksa bu ifade erken yayınlanır.

```sh
cd android
./gradlew :app:assembleSiteRelease          # keystore.properties gerekli (imzalı)
cp app/build/outputs/apk/site/release/app-site-release.apk play/site/laserdeck-ptt-2.1.1.apk
cp app/build/outputs/apk/site/release/app-site-release.apk play/site/laserdeck-ptt.apk   # sürümsüz ad, _headers'ta no-store
# eski sürümün APK'sı da klasörde kalmalı (laserdeck-ptt-2.1.0.apk), yoksa canlıdan kalkar
sha256sum play/site/*.apk   # 2.1.0 için beklenen: dfbf29c785c5a059d53d16450f66e0dd83d3f6572c7661f355fd2b06d0b74e39
```

## Dağıtım

```sh
cd android/play
python surum-uret.py                      # yalnızca sürüm değiştiyse; notu CHANGELOG.md'den alır
npx wrangler deploy
```

## Dağıtımdan sonra

- `curl -s https://laserdeck-ptt.voyagerroc.workers.dev/surum.json` → `versionCode` ve `apk` alanları beklenen değer.
- APK adresi 200 döner ve SHA-256 yukarıdakiyle aynıdır.
- `/`, `/test`, `/privacy-policy` 200 döner; `/test` Google Play'e yönlendirir.

## Uygulamanın okuduğu tek adres

`app/src/site/.../update/UpdateChecker.kt` (yalnızca site flavor'ında) yalnızca `https://laserdeck-ptt.voyagerroc.workers.dev/surum.json` adresine GET atar;
`versionCode` (sayı), `versionName`, `apk` (aynı kökenle başlamalı), `notes` alanlarını okur.
Yanıt 200 değilse, 8 KB'tan büyükse, `apk` farklı bir kökenle başlıyorsa ya da `.apk` ile bitmiyorsa
güncelleme sessizce yok sayılır. Uygulama Play'den kurulmuşsa (`com.android.vending`) denetim hiç çalışmaz.
