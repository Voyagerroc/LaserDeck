# LaserDeck PTT — Play Store Listing Metinleri

> **Taslak (2.1.1, sürüm kodu 15; `android/app/build.gradle.kts`):** Aşağıdaki metinler 2.1.x özellik kümesi için yazıldı. Sürüm notlarının tek kaynağı kök dizindeki `CHANGELOG.md`. Play Console'da hangi metnin yüklü olduğu bu depodan doğrulanamaz; konsola girilene kadar taslaktır. Eski 1.1.0 metni bu dosyanın geçmişindedir (git). Karakter sınırları: ad ≤30, kısa ≤80, tam ≤4000, yenilikler ≤500.

**Varsayılan (birincil) mağaza dili: İngilizce (Amerika Birleşik Devletleri) — `en-US`.** Çevirisi olmayan her ülkede bu giriş gösterilir. `tr-TR` ek çeviridir. Uygulamanın kendisi de aynı kurala uyar: yedek (fallback) arayüz dili İngilizcedir (`res/values/`), Türkçe `res/values-tr/` içindedir. Karakter sayıları Unicode kod noktası olarak sayılmıştır (Play Console'un saydığı gibi); metni değiştirince yeniden sayın.

## en-US — default listing

### App name (≤30)
```
LaserDeck PTT — Walkie Talkie
```
(29 characters. Alternative: `LaserDeck PTT` — 13)

### Short description (≤80)
```
Offline walkie-talkie: talk and text between two phones over Bluetooth.
```
(71 characters)

### Full description (≤4000)
```
LaserDeck PTT connects two Android phones with no internet. Where there is no
signal — on a mountain, in a basement, at a fair — you can talk, call, text and
send photos directly from phone to phone over Bluetooth. The app must be
installed on both phones.

FEATURES
• Push-to-talk: hold the button to talk, release to let the other side speak
• Voice calls: the other phone rings, answer and talk both ways; the phone's
  echo canceller and noise suppression are used where available
• Messaging: delivery-confirmed chat over the same link; messages written while
  the link is down wait in a queue and go out when it returns
• Photo transfer: the photo you choose is sent without recompression and its
  integrity is verified (SHA-256); received photos are saved to
  Pictures/LaserDeck (about 4 MB takes two minutes)
• Proximity radar: rough distance range and closing/moving-away trend from
  Bluetooth LE signal strength (no direction; Android 12+)
• GPS tape measure: distance between two points with one phone, with an error
  band (optional location permission)
• MODULES tab: broadcast board, carrier network, sync show, proximity vault
• Works in the background: a persistent notification is shown while a link or
  call is active
• No server, no account, no ads, no analytics, no internet permission

HOW TO USE
1) Pair the two phones in Android Settings > Bluetooth.
2) Install the app on both phones and grant microphone and Bluetooth access.
3) Tap "WAIT" on one phone; on the other pick the device and tap "CONNECT".
4) Hold the big button on the RADIO tab to talk; chat on the CHAT tab.

RANGE
Bluetooth range is best outdoors with line of sight (typically 10–30 m, varies by
device). Walls and obstacles reduce range.

PERMISSIONS
• Microphone: to capture voice during push-to-talk and calls.
• Bluetooth / nearby devices: to connect to the paired phone and for radar.
• Location (optional): only for the GPS tape measure; location is never sent
  or written to disk.
• Notifications: to show link and call status.
• Full-screen notifications: to show an incoming call over the lock screen.
Audio is not recorded and is never sent to any server. Chat history and received
photos stay on your phone.

The app UI is available in English and Turkish and follows your phone's
language. This is a pre-release app. The source code is public on GitHub:
github.com/Voyagerroc/LaserDeck
```
(2394 characters, line breaks included)

## tr-TR — çeviri

### Uygulama adı (≤30)
```
LaserDeck PTT — Telsiz
```
(22 karakter. Alternatif: `LaserDeck PTT` — 13)

### Kısa açıklama (≤80)
```
İnternetsiz telsiz: iki telefon arası konuş, yazış, fotoğraf gönder.
```
(68 karakter)

### Tam açıklama (≤4000)
```
LaserDeck PTT, iki Android telefonu internetsiz ortamda birbirine bağlayan bir
telsiz uygulamasıdır. Şebeke çekmeyen yerlerde — dağda, bodrumda, fuar alanında —
Bluetooth üzerinden doğrudan telefondan telefona konuşabilir, arayabilir, yazışabilir
ve fotoğraf gönderebilirsiniz. Her iki telefonda da uygulama kurulu olmalıdır.

ÖZELLİKLER
• Bas-konuş: düğmeye basılı tut, bırakınca karşı taraf konuşur
• Sesli arama: karşı telefon çalar, yanıtlanınca iki yönlü konuşursunuz; telefonun
  yankı giderici ve gürültü bastırması kullanılır
• Mesajlaşma: aynı hat üzerinden teslim onaylı yazışma; hat kopukken yazılan mesaj
  kuyrukta bekler, bağlantı dönünce gider
• Fotoğraf aktarımı: seçtiğiniz fotoğraf yeniden sıkıştırılmadan, bütünlüğü
  doğrulanarak gider; alınanlar galerinizde Pictures/LaserDeck klasörüne kaydedilir
  (yaklaşık 4 MB iki dakika sürer)
• Yakınlık radarı: Bluetooth LE sinyal gücünden kaba mesafe aralığı ve
  yaklaşıyor/uzaklaşıyor eğilimi (yön vermez; Android 12+)
• GPS şerit metre: tek telefonla iki nokta arası mesafe, hata bandıyla (isteğe bağlı
  konum izni)
• MODÜL sekmesi: duyuru panosu, taşıyıcı ağ, senkron gösteri, yakınlık kasası
• Arka planda çalışır: çağrı ve hat sürerken kalıcı bildirim gösterilir
• Sunucu yok, hesap yok, reklam yok, analitik yok, internet izni yok

NASIL KULLANILIR
1) İki telefonu Android Ayarlar > Bluetooth menüsünden eşleştirin.
2) Uygulamayı iki telefona da kurun, mikrofon ve Bluetooth izinlerini verin.
3) Bir telefonda "BEKLE"ye basın; diğerinde cihazı seçip "BAĞLAN"a basın.
4) TELSİZ sekmesinde büyük düğmeye basılı tutarak konuşun, MESAJ sekmesinden yazışın.

MENZİL
Bluetooth menzili açık alanda ve görüş hattında en iyi sonucu verir (tipik 10–30 m;
cihaza göre değişir). Duvarlar ve engeller menzili azaltır.

İZİNLER
• Mikrofon: bas-konuş sırasında ve sesli aramada ses yakalamak için.
• Bluetooth / yakındaki cihazlar: eşleşmiş telefona bağlanmak ve radar/duyuru için.
• Konum (isteğe bağlı): yalnızca GPS şerit metre modülü için; konum gönderilmez,
  diske yazılmaz.
• Bildirim: hat ve çağrı durumunu göstermek için.
• Tam ekran bildirim: gelen çağrıyı kilit ekranının üstünde göstermek için.
Ses kaydedilmez ve hiçbir sunucuya gönderilmez. Sohbet geçmişi ve alınan
fotoğraflar telefonunuzda kalır. Uygulama internet izni istemez.

Arayüz İngilizce ve Türkçedir; telefonunuzun dilini izler. Bu uygulama bir ön
sürümdür. Kaynak kodu GitHub'da herkese açıktır:
github.com/Voyagerroc/LaserDeck
```
(2460 karakter, satır sonları dahil)

## Sürüm notu (2.1.1 — "What's new / Yenilikler" alanı, ≤500 karakter)

Tek kaynak: `CHANGELOG.md` → `## [2.1.1]`. Kopyalar:

en-US (398 characters):
```
The Google Play version no longer checks for updates in-app and no longer requests internet access; Google Play handles updates. If an incoming call cannot open full screen on the lock screen, it shows as a heads-up notification and the app explains how to enable it. The call microphone starts when you answer; if Android blocks it in the background, you are warned. English UI added, smaller app.
```

tr-TR (378 karakter):
```
Google Play sürümünde uygulama içi güncelleme denetimi ve internet izni kaldırıldı; güncellemeleri artık yalnızca Play yapar. Gelen çağrı kilit ekranında tam ekran açılamıyorsa üst bildirim olarak gelir ve izni açmak için yol gösterilir. Çağrı mikrofonu yanıtladığınız anda etkinleşir; Android arka planda izin vermezse uyarı görünür. İngilizce arayüz eklendi, uygulama küçüldü.
```

Önceki sürümün (2.1.0) notu `CHANGELOG.md` içindedir.

## Grafikler
- `icon-512.png` — 512×512 uygulama simgesi (her iki dil)
- Öne çıkan görsel (1024×500): `gorseller/en/one-cikan.png` (varsayılan),
  `gorseller/tr/one-cikan.png`
- Telefon ekran görüntüleri (1080×1920, RGB, alfa yok, dil başına 4):
  `gorseller/en/ekran-1..4.png` (varsayılan), `gorseller/tr/ekran-1..4.png`

Ekran görüntüleri **gerçek uygulama yakalamasıdır**, maket değildir: Pixel 6
profilli emülatörde (1080×2400, Android 15) Play debug derlemesi çalıştırılıp
`adb exec-out screencap -p` ile alındı; uygulama dili her set için
`cmd locale set-app-locales` ile seçildi (en-US, tr-TR). Ham yakalamalar
`assets-src/ham/<dil>/ekran-N.png`; `assets-src/uret.html` yalnızca üstteki
tanıtım bandını ve çerçeveyi ekler, `assets-src/uret.py` hepsini yeniden üretir.
Emülatörde ikinci telefon olmadığı için eşleşmiş cihaz gerektirmeyen ekranlar
seçildi; içerik örnek veridir (kişisel veri yok):

| # | Ekran | Görünen durum |
|---|---|---|
| 1 | RADIO / TELSİZ sekmesi | WAIT'e basılmış, hat bekleniyor; sistem günlüğünde gerçek satırlar |
| 2 | CHAT / MESAJ sekmesi | Boş sohbet, yazma alanı ve fotoğraf düğmesi |
| 3 | MODULES / MODÜL sekmesi | Duyuru panosu yayında, taşıyıcı ağda bir mesaj |
| 4 | MODULES / MODÜL → GPS şerit metre | A→B ölçümü tamamlanmış (26 m ± 2,9 m; emülatör konumu) |

Bağlı hat gerektiren ekranlar (canlı bas-konuş, çağrı, radar ölçümü) iki gerçek
telefonla çekilmeden mağazaya konmaz.

- `feature-1024x500.png`, `screenshot-1.png`, `screenshot-2.png` eski görsellerdir;
  yeni yüklemede kullanılmaz.

## Sınıflandırma önerileri
- Kategori: **İletişim** (Communication)
- Etiketler: walkie talkie, PTT, offline
- Reklam içerir: **Hayır** — Uygulama içi satın alma: **Yok**
