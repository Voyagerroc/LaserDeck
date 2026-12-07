# LaserDeck PTT — Android geliştirme ve deneme

LaserDeck iki Android telefon arasında Bluetooth Classic RFCOMM üzerinden
bas-konuş, tam çift yönlü arama, mesajlaşma ve fotoğraf aktarımı sunan
uygulamanın kaynak kodudur. GPS şerit metre ve yakınlık radarı ayrı
modüllerdir. Ürün kapsamı ve fiziksel sınırlar [kök README'de](../README.md)
anlatılır; burada geliştirici kurulumu ve doğrulama adımları bulunur.

## Derleme ortamı

- JDK 17; `java -version` çıktısını kontrol edin.
- Android SDK Platform 36. Android Studio SDK Manager ile kurun.
- Gradle wrapper, AGP ve Kotlin sürümleri depoda tanımlıdır:
  `gradle/wrapper/gradle-wrapper.properties` ve `build.gradle.kts`.
- SDK yolunu yalnızca yerel `local.properties` (`sdk.dir=...`) veya
  `ANDROID_HOME` ile tanımlayın. İlk senkron bağımlılıkları indirir.

İki dağıtım flavor'ı vardır (aynı applicationId):

- `play`: Google Play. INTERNET izni ve uygulama içi güncelleme YOK.
  Yayın paketi: `:app:bundlePlayRelease` (AAB).
- `site`: siteden yan yükleme. Güncelleme denetimi (`src/site/`) ve INTERNET
  yalnızca burada. Yayın paketi: `:app:assembleSiteRelease` (APK).

Bu dizinden Windows PowerShell:

```powershell
.\gradlew.bat :app:testPlayDebugUnitTest :app:testSiteDebugUnitTest :app:assemblePlayDebug --no-daemon
```

Linux/macOS:

```sh
chmod +x gradlew
./gradlew :app:testPlayDebugUnitTest :app:testSiteDebugUnitTest :app:assemblePlayDebug --no-daemon
```

İmzasız yayın derlemesi ve lint (anahtar gerekmez, CI da çalıştırır):

```sh
./gradlew :app:bundlePlayRelease :app:assembleSiteRelease :app:lintPlayRelease
```

JVM testleri cihaz gerektirmez. Debug build release imzalama anahtarı
gerektirmez. Test raporları `app/build/reports/tests/`, debug APK
`app/build/outputs/apk/play/debug/` altında bulunur. Yayın derlemelerinde R8
açıktır (`app/proguard-rules.pro`). Yayın çıktısının imzalı olduğu
varsayılmamalıdır: release imzalama yalnızca yerel
`keystore.properties` yüklendiğinde yapılandırılır. Anahtarlar repoya girmez.

## Kaynak haritası

Yollar `app/src/main/java/com/voyagerroc/laserdeck/ptt/` altındadır.

| Alan | Başlangıç dosyası | Kapsam |
| --- | --- | --- |
| Çerçeveleme | `protocol/LinkFrame.kt` | Taşıyıcıdan bağımsız başlık, yük ve CRC32 |
| Taşıyıcı | `transport/FrameTransport.kt`, `BluetoothRfcommTransport.kt` | RFCOMM bağlantısı |
| Codec | `audio/VoiceCodec.kt`, `audio/AmrCodec.kt` | PCM/AMR-NB kodlama sınırı |
| Bas-konuş | `PttController.kt`, `audio/AudioEngine.kt` | Yarı çift yönlü PTT akışı |
| Arama | `call/CallController.kt`, `audio/CallAudioSession.kt` | Tam çift yönlü arama ve cihaz ses işleme |
| Kayıp ses | `audio/PacketLossConcealer.kt` | Arama oynatımında kısa kayıplar için perde tekrarı/sönme, uzun kayıplar için konfor gürültüsü |
| Mesaj/fotoğraf | `chat/Messenger.kt`, `files/FileTransferManager.kt` | Teslimat ve aktarım akışları |
| Ön plan | `PttService.kt`, `call/ForegroundPolicy.kt` | Bağlantı/bildirim yaşam döngüsü; mikrofon FGS tipi ve tam ekran çağrı kararları |
| Güncelleme | `update/InstallSource.kt`, `src/site/.../update/UpdateChecker.kt` | Yalnızca site flavor'ında; Play kurulumunda çalışmaz |
| GPS | `modules/GpsTape.kt`, `geo/Geodesy.kt` | Tek telefonla A–B ölçümü ve belirsizlik bandı |

`PacketLossConcealer` arama sesinde kullanılır; bu, her modülde PLC veya
belirli cihazlarda ölçülmüş ses kalitesi garantisi değildir. JVM testleri
protokol, metin, mesajlaşma, jeodezi, aktarım SHA-256 doğrulaması, ön plan
servisi tip kararları ve (site) güncelleme denetimini kapsar; radyo, mikrofon,
yankı iptali ve gerçek mesafe ölçümleri için cihaz testi gerekir.

## İki telefonla kabul denemesi

Ayrıntılı kontrol listesi: [docs/ACCEPTANCE-TEST.md](../docs/ACCEPTANCE-TEST.md).
Özet:

1. Test edilen commit, APK SHA-256, Android sürümü ve iki cihaz modelini
   kaydedin; kişisel mesajları veya konumu test kaydına koymayın.
2. Telefonları sistem Bluetooth ayarlarında eşleştirin ve debug APK'yı
   ikisine kurun. İstenen izinleri ilgili özellikte değerlendirin.
3. Bir telefonda bekleme/sunucu, diğerinde bağlantı akışını izleyin; PTT'yi
   iki yönde deneyin. Arama, mesaj teslimatı ve örnek fotoğrafı ayrıca deneyin.
4. İzin reddi/geri alma, bağlantı kopması, uygulamanın arka plana alınması
   ve yeniden bağlanma sonuçlarını ayrı kaydedin.
5. Mesafe ve ses değerlendirmesine ortamı ve belirsizliği ekleyin. CI/JVM
   başarısı fiziksel telefon denemesinin yerine geçmez.

Bu bir kabul planıdır; adımların listelenmesi cihaz testinin yapıldığını
göstermez. iOS desteği yoktur. RFCOMM, AMR ve donanım ses işleme sınırları
korunur; Opus/Codec2, BLE taşıyıcısı ve uygulama katmanı şifreleme ayrı
gelecek çalışmalar olarak değerlendirilmelidir.

Dağıtım öncesi [sürüm kanıtı kontrol listesi](../docs/RELEASE.md) ve
[güvenlik bildirim yolu](../SECURITY.md) kullanılmalıdır.
