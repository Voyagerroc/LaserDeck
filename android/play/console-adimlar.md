# Google Play Console — LaserDeck PTT adımları

Güncel sürüm: **2.1.1 (versionCode 15)**. Uygulama Play Console'da oluşturuldu;
ilk yayın adımları aşağıda **Tarihçe** bölümünde duruyor. Bu sürüm için
yapılacaklar "Şimdi" bölümündedir.

İletişim e-postası (konsol, mağaza girişi, gizlilik politikası, site):
**erol@voyagerroctechnologies.com** — tek adres. Konsoldaki "Geliştirici
iletişim e-postası" ve mağaza girişindeki e-posta da bu olmalı.

## Derleme (yerelde, imzalı)

Play'e giden paket **play** flavor'ıdır: uygulama içi güncelleme ve INTERNET
izni içermez.

```powershell
cd android
.\gradlew.bat :app:testPlayDebugUnitTest :app:bundlePlayRelease
# çıktı: app\build\outputs\bundle\playRelease\app-play-release.aab
```

İmza: Play App Signing açık; bizim anahtarımız yalnızca **yükleme (upload)
anahtarı**dır. Anahtar ve `keystore.properties` artık bu bilgisayarda değil
(anahtar kasası diskten kaldırıldı). İmzalı AAB üretmek için kasayı geri getir,
`android/keystore.properties` dosyasını yerleştir, derle, sonra kasayı yine
kaldır. Anahtar kaybolursa: Play Console → Kurulum → Uygulama imzalama →
"Yükleme anahtarı sıfırlama isteği".

**Durum (2026-12-08): sıfırlama bekliyor.** Eski yükleme anahtarı kayıp;
2026-12-07'de yeni anahtar üretildi (SHA-256 `2A:66:0B…`) ve sıfırlama istendi,
ayrıntı ve yeni anahtarın yeri: `../signing/SIGNING.md`. Konsol bildirimine göre
yeni anahtar 2026-12-09 ~19:30'dan itibaren geçerli olur; o zamana kadar
versionCode 15 yüklenemez ve aşağıdaki "Şimdi" adımları beklemededir. Kapalı
testte şu an önceki AAB duruyor (Tarihçe, 2. ve 5. adım).

**AAB yeniden derlenmeli (2026-12-08):** versionCode 15 henüz yüklenmedi ve
sürüm numarası değişmedi, ama kaynak değişti: yedek arayüz dili İngilizce oldu
(`res/values/` İngilizce, `res/values-tr/` Türkçe) ve sistem günlüğü metinleri
çevrilebilir kaynaklara taşındı. Daha önce derlenmiş bir vc15 AAB'si varsa
**kullanma**; yükleme anahtarı geçerli olunca bu commit'ten yeniden derle ve imzala.

`build/` gitignore'dadır; AAB depoda tutulmaz. CI aynı AAB'yi **imzasız**
derleyerek kaynaktan derlenebildiğini doğrular (`.github/workflows/ci.yml`).

## Şimdi: 2.1.1'i kapalı teste yüklemek

1. **Test et → Kapalı test** → mevcut kanal → **Yeni sürüm oluştur** →
   `app-play-release.aab` (versionCode 15) yükle. R8 açık olduğu için konsol
   `mapping.txt` isteyebilir: `app\build\outputs\mapping\playRelease\mapping.txt`.
2. **Sürüm notları** (`CHANGELOG.md` → 2.1.1, her biri ≤500 karakter):
   - `en-US` (varsayılan dil): "Release notes (EN)" bloğu
   - `tr-TR`: "Sürüm notu (TR)" bloğu
3. **Uygulama içeriği → Ön plan servisi izinleri**: `fgs-declaration.md`'deki
   metinle güncelle; `connectedDevice` **ve** `microphone` tiplerini seç,
   videoyu (ekran kapalıyken iki yönlü çağrı sahnesi dahil) bağla.
4. **Uygulama içeriği → Tam ekran amaç (Full-screen intent) izni** beyanı:
   - Soru: "Uygulamanız USE_FULL_SCREEN_INTENT iznini kullanıyor mu?" → **Evet**
   - Çekirdek işlev: **Arama (calling) — gelen sesli aramalar**
   - Açıklama (yapıştır):
     > LaserDeck PTT places two-person voice calls between paired phones over
     > Bluetooth. When the other phone calls, the incoming call screen must open
     > over the lock screen so the user can answer or decline, like a regular
     > phone call. The full-screen intent is used only for incoming calls. If the
     > permission is not granted, the call is shown as a high-priority heads-up
     > notification instead and the app offers the system setting once.
   - Bu beyan yapılmazsa Android 14+ cihazlarda izin otomatik verilmez; uygulama
     o zaman üst bildirime düşer (kod buna hazır), ama gelen çağrı ekranı kilit
     ekranında açılmaz.
5. **Veri güvenliği**: değişiklik yok — veri toplanmıyor/paylaşılmıyor. Play
   sürümünde INTERNET izni bile yok; konum yalnızca cihazda işleniyor.
6. **Gizlilik politikası** URL'si aynı:
   `https://laserdeck-ptt.voyagerroc.workers.dev/privacy-policy` (rev. 4, Play
   sürümünün internet kullanmadığını yazıyor; siteye `npx wrangler deploy` ile
   yayınlanmalı, bkz. `DEPLOY.md`).
7. **Mağaza girişi → varsayılan dil ve metinler**: aşağıdaki "Varsayılan dil:
   en-US" bölümünü uygula, sonra **Grafikler**'i "Görseller" bölümüne göre güncelle.
8. Tüm formlar yeşilse **incelemeye gönder**.
9. Testçiler: 12+ testçi en az 14 gün katılımda kalmalı (kişisel hesap koşulu);
   katılım bağlantısı: `https://play.google.com/apps/testing/com.voyagerroc.laserdeck.ptt`.

## Varsayılan dil: en-US (Mağaza girişi)

Uygulama ilk oluşturulurken varsayılan dil Türkçe seçilmişti (Tarihçe, 1. adım).
Hedef: **varsayılan dil İngilizce (ABD) — en-US**, Türkçe ek çeviri. Böylece
çevirisi olmayan ülkelerde mağaza sayfası İngilizce görünür; uygulamanın yedek
arayüz dili de İngilizcedir.

1. **Büyüme → Mağaza varlığı → Ana mağaza girişi** → sağ üstte dil menüsü →
   **Çevirileri yönet → Kendi çevirilerinizi yönetin** → **İngilizce (Amerika
   Birleşik Devletleri) – en-US** ekle.
2. en-US girişini `store-listing.md` → "en-US — default listing" metinleriyle
   doldur (ad 29, kısa 71, tam ~2400 karakter) ve en-US görsellerini yükle.
3. Aynı menüden **Çevirileri yönet → Varsayılan dili değiştir** → **en-US** seç.
   (Konsol, yeni varsayılan dilde ad, kısa/tam açıklama ve zorunlu görseller dolu
   değilse değişikliğe izin vermez; önce 2. adımı bitir.)
4. tr-TR girişi çeviri olarak kalır: `store-listing.md` → "tr-TR — çeviri"
   metinleri ve tr görselleri.
5. Kaydet; değişiklik bir sonraki incelemeyle yayına girer.

Menü adları konsol sürümüne göre biraz değişebilir; aranan şey "Manage
translations → Change default language".

## Görseller (Mağaza girişi)

Kaynak klasör: `android/play/gorseller/`

| Alan | en-US (varsayılan) | tr-TR |
|---|---|---|
| Uygulama simgesi (512×512) | `icon-512.png` | `icon-512.png` |
| Öne çıkan görsel (1024×500) | `gorseller/en/one-cikan.png` | `gorseller/tr/one-cikan.png` |
| Telefon ekran görüntüleri (1080×1920) | `gorseller/en/ekran-1.png` … `ekran-4.png` | `gorseller/tr/ekran-1.png` … `ekran-4.png` |

Ekran görüntüleri gerçek uygulama yakalamasıdır (emülatör, ilgili dilde arayüz);
üstlerine yalnızca tanıtım bandı ve çerçeve eklendi. Hangi ekranların çekildiği
ve nasıl yeniden üretileceği: `store-listing.md` → "Grafikler".

`screenshot-1.png`, `screenshot-2.png` ve `feature-1024x500.png` eski
görsellerdir; yeni yüklemede kullanılmaz.

Kategori: **İletişim** | İletişim e-postası: **erol@voyagerroctechnologies.com**

## Uygulama içeriği formları (özet — değişirse güncelle)

- **Reklam**: Reklam içermiyor.
- **Uygulama erişimi**: "Tüm işlevler özel erişim olmadan kullanılabilir" +
  not: "Tam işlev için Bluetooth ile eşleştirilmiş İKİ cihaz gerekir; tek
  cihazda arayüz incelenebilir ama ses iletimi karşı cihaz ister."
- **İçerik derecelendirmesi**: Kategori "Yardımcı programlar/İletişim";
  kullanıcılar arası iletişim: **EVET** (sesli, yalnızca eşleştirilmiş bilinen
  cihazla); konum paylaşımı: hayır.
- **Hedef kitle**: 18+.
- **Veri güvenliği**: veri TOPLANMIYOR ve PAYLAŞILMIYOR. Konum (GPS şerit
  metre) yalnızca cihazda işlenir, aktarılmaz, saklanmaz.
- **Ön plan servisi**: `fgs-declaration.md`.
- **Tam ekran amaç**: yukarıdaki 4. adım.

## Sonraki sürümler

1. `android/app/build.gradle.kts` → `versionCode` +1, `versionName`.
2. `CHANGELOG.md`'ye yeni bölüm (EN + TR sürüm notu).
   Yeni arayüz metni eklerken: İngilizcesi `res/values/` **ve** `res/values-en/`
   (birebir kopya), Türkçesi `res/values-tr/`. `StringResourcesTest` eksik
   çeviriyi ve yedek dile sızan Türkçeyi yakalar. Arayüz değiştiyse ekran
   görüntülerini yeniden çek (`assets-src/uret.py`).
3. `:app:bundlePlayRelease` → kapalı/üretim kanalına yükle.
4. Site (yan yükleme) dağıtımı ayrı bir zincirdir: `:app:assembleSiteRelease`,
   `surum-uret.py`, `DEPLOY.md`. Site APK'sı farklı anahtarla imzalıdır; Play
   sürümünün üzerine kurulamaz.

## Konsol tuzağı hatırlatması (PayRadar deneyiminden)

"Next/İleri" düğmesi kilitliyse sağ üst ⋮ menüsünden **Save/Kaydet** dene.

---

## Tarihçe: ilk yayın adımları (tamamlandı, yalnızca kayıt için)

Bu adımlar uygulama Play Console'da ilk kez oluşturulurken izlendi; tekrar
yapılmaz.

- **0. Hedef API**: 31 Ağustos 2026'dan itibaren yeni uygulamalar targetSdk 36
  ister — uygulama targetSdk 36 ile derleniyor.
- **1. Uygulama oluştur**: Ad `LaserDeck PTT — Telsiz`, dil Türkçe, uygulama,
  ücretsiz; beyan kutuları onaylandı.
- **2. Kapalı test**: Play App Signing ("Google tarafından oluşturulan anahtar")
  kabul edildi, bizim anahtar upload key oldu. İlk AAB yüklendi; ilk sürüm notu
  "İlk sürüm: Bluetooth üzerinden internetsiz bas-konuş."; testçi listesi
  eklendi.
- **3. Uygulama içeriği formları** ilk kez dolduruldu (yukarıdaki özet).
- **4. Mağaza girişi** ilk kez `store-listing.md` metinleriyle dolduruldu.
- **5. Gönderim**: kapalı test incelemeye gönderildi.
- **6. Üretim**: kapalı testte 12 testçi 14 gün katıldıktan sonra "Üretime
  yükselt" başvurusu açılır (henüz yapılmadı).
