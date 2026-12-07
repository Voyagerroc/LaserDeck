# Ön plan servisi (Foreground Service) beyanı — Play Console

Sürüm: 2.1.1 (versionCode 15). Manifest: `PttService`
`android:foregroundServiceType="connectedDevice|microphone"`, izinler
`FOREGROUND_SERVICE_CONNECTED_DEVICE` + `FOREGROUND_SERVICE_MICROPHONE`.

> **Düzeltme (2.1.1):** Bu dosyanın eski sürümü "microphone izni kaldırıldı /
> the app does not request FOREGROUND_SERVICE_MICROPHONE" diyordu. Bu YANLIŞTI:
> sesli arama özelliği geldiğinden beri manifest microphone tipini de istiyor.
> Konsoldaki beyan aşağıdaki iki tipi de kapsayacak şekilde güncellenmelidir.

## İki tip, iki gerekçe

| Tip | Ne zaman | Konsolda seçilecek görev |
|---|---|---|
| `connectedDevice` | Hat açıkken her zaman (BEKLE/BAĞLAN'dan "Kapat"a kadar) | **Continuous data transfer to an external device** (eşleşmiş telefonla Bluetooth RFCOMM hattı) |
| `microphone` | YALNIZCA iki cihaz arası sesli arama sürerken | **Background audio input** (telefon kulağa gidince ekran kapanır; konuşma sürmeli) |

Kodun gerçek davranışı (`PttService.kt`, `call/ForegroundPolicy.kt`):
- `microphone` tipi gelen çağrı **çalarken eklenmez**. Kullanıcı çağrıyı
  yanıtladığında (ekrandaki ya da bildirimdeki YANITLA) veya arama başlattığında
  eklenir; uygulama öndeyken başlayan çağrılarda da eklenir.
- Çağrı bitince `microphone` tipi bırakılır, yalnızca `connectedDevice` kalır.
- Android tipi eklemeyi reddederse kullanıcıya uyarı (toast + bildirim)
  gösterilir; uygulama öne gelince yeniden denenir.
- Bas-konuş (PTT) mikrofonu yalnızca uygulama ekranı açıkken, düğme basılıyken
  kullanır; bunun için `microphone` tipi gerekmez.

## Durum: video ZORUNLU (28 Ağu 2026'da deneyerek doğrulandı)

Play Console, ön plan servisi beyanı için YouTube tanıtım videosu istiyor ve
video linki olmadan **Save düğmesi açılmıyor**. Denenenler:

| Denenen | Sonuç |
|---|---|
| `microphone` tipi → "Background audio input" | Video zorunlu |
| `connectedDevice` tipi → "Continuous data transfer to an external device" | Video zorunlu |
| `connectedDevice` tipi → "Other" (açıklama alanı var) | Açıklama dolu olsa da video zorunlu |

Tek video iki tipi de göstermeli.

## Videoda gösterilecekler (~1,5 dakika)

1. İki telefonda uygulama açık, biri "BEKLE", diğeri "BAĞLAN" → BAĞLI
2. Bas-konuş düğmesiyle konuşma, karşı telefondan sesin duyulması
3. Uygulamayı arka plana al / ekranı kapat → kalıcı bildirimin göründüğü,
   bağlantının kopmadığı (connectedDevice)
4. **Sesli arama:** A telefonu arar, B telefonunda gelen çağrı ekranı/bildirimi,
   B yanıtlar
5. **Ekran kapalıyken konuşma:** B telefonunu kulağa götür (ekran söner) ya da
   güç düğmesiyle ekranı kapat → iki yönlü konuşmanın sürdüğü, A'dan konuşulanın
   B'de, B'den konuşulanın A'da duyulduğu (microphone)
6. Çağrıyı KAPAT ile bitir; bildirimden "Kapat" ile hattın kapatılabildiği

YouTube'a **liste dışı (unlisted)** olarak yükle, linki konsola yapıştır.
Video iki telefonlu kabul testiyle aynı oturumda çekilir:
[`docs/ACCEPTANCE-TEST.md`](../../docs/ACCEPTANCE-TEST.md).

## Konsola yapıştırılacak açıklama metni (hazır)

> LaserDeck PTT is an offline walkie-talkie and two-person voice calling app.
> Two phones pair over Bluetooth and exchange live voice directly, with no
> server and no internet.
>
> connectedDevice (continuous data transfer to an external device): while the
> user has a link open, the foreground service holds the Bluetooth RFCOMM socket
> to the paired phone open and plays incoming push-to-talk audio as it arrives.
> If the service were paused or killed the socket drops, the other person's
> speech is lost mid-sentence and the user must reconnect manually, which
> defeats a walkie-talkie used where there is no network (mountains, basements,
> disaster response). The persistent notification shows the live link state and
> has a Close action.
>
> microphone (background audio input): only during a full-duplex voice call
> between the two paired phones. The microphone type is added when the user
> answers or places the call and removed when the call ends. During a call the
> user holds the phone to the ear, the proximity sensor turns the screen off and
> the app is no longer visible, but the user is still talking; without this type
> Android 14+ would cut the microphone mid-call. Push-to-talk itself uses the
> microphone only while the app is on screen and the button is held. Audio is
> never recorded or sent to any server.

## Seçilecek kutular

- `connectedDevice` → **Continuous data transfer to an external device**
- `microphone` → **Background audio input**

(Konsoldaki mevcut beyanda yalnızca `connectedDevice` varsa `microphone`
eklenmeli; açıklama metni yukarıdakiyle değiştirilmeli.)
