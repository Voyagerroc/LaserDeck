# LaserDeck

Push-to-talk, voice calls, messages and photos between two nearby Android phones over Bluetooth, with no internet, server or account. For people who need to talk where there is no signal: field work, hiking, events, building sites.

**Türkçe özet:** LaserDeck, birbirine yakın iki Android telefon arasında internet, sunucu veya hesap gerektirmeden bas-konuş, sesli arama, mesajlaşma ve fotoğraf aktarımı sağlayan bir uygulamadır. Bağlantı yalnızca Bluetooth üzerinden kurulur; kapsama alanı olmayan yerlerde iletişim için tasarlanmıştır. Uygulama Google Play kapalı testindedir; v2.1.1 (sürüm kodu 15) bu depoda hazırdır ancak henüz Play'e yüklenmemiştir (yükleme anahtarı sıfırlaması bekleniyor).

**Status:** v2.1.1 (versionCode 15) is ready in this source but not yet uploaded to Google Play: the upload waits for the upload-key reset requested on 2026-12-07 ([android/signing/SIGNING.md](android/signing/SIGNING.md)). The Google Play closed test currently carries an earlier build. Unit tests, unsigned release builds and release lint run in CI; the two-phone physical acceptance test ([docs/ACCEPTANCE-TEST.md](docs/ACCEPTANCE-TEST.md)) is not recorded yet.

[![CI status](https://github.com/Voyagerroc/LaserDeck/actions/workflows/ci.yml/badge.svg)](https://github.com/Voyagerroc/LaserDeck/actions/workflows/ci.yml)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/assets/laserdeck-screens-dark.webp">
  <img src="docs/assets/laserdeck-screens-light.webp" alt="Three real LaserDeck 2.1.0 screens: walkie-talkie tab, messages tab and modules tab showing the GPS tape measure, all idle." width="100%">
</picture>

*Real emulator screenshots (2.1.0 debug build, no second phone connected); only frames and labels were added. The app UI is in English and Turkish (it follows the phone language; English is the fallback for every other language) with a single fixed dark theme. The Play Store listing's default language is en-US, with a tr-TR translation. Store screenshots under `android/play/gorseller/` are real emulator captures in the matching language with a caption band added; the feature graphic and icon are designed artwork. Before/after captures of the 2.1.1 UI changes (permission prompts, About dialog, readable version label and hints) are in [docs/ux/](docs/ux/README.md).*

## What it does

- **Push-to-talk** (half duplex), like a walkie-talkie.
- **Full-duplex voice calls** with echo cancellation and noise suppression where the device supports it.
- **Messaging** with delivery receipts, offline queue and history.
- **Photo transfer** of the original bytes, verified with SHA-256.
- **Proximity radar** (Android 12+): shows distance as a ring, not direction.
- **GPS tape measure**: distance between two points, always shown with a ± error band.

Everything runs over Bluetooth Classic RFCOMM. No internet, Wi-Fi, mobile data, server or account is used. The Google Play build has no INTERNET permission at all; only the sideload (site) build makes one update check that carries no user data. Location is read only while the GPS tape measure is open and never leaves the device.

## Who it is for

- Pairs or small teams who need to talk where there is no mobile coverage (outdoors, rural sites, basements, events).
- Anyone who prefers private device-to-device communication without accounts or cloud services.
- Android developers interested in a Bluetooth RFCOMM framing/transport design in Kotlin.

## Download

**Google Play (closed testing).** Package `com.voyagerroc.laserdeck.ptt`. Testers join at [play.google.com/apps/testing/com.voyagerroc.laserdeck.ptt](https://play.google.com/apps/testing/com.voyagerroc.laserdeck.ptt), then install from the [Play listing](https://play.google.com/store/apps/details?id=com.voyagerroc.laserdeck.ptt). Google Play installs and updates the app; the Play build contains no in-app updater and no internet permission. Production release follows the closed-test period.

**Sideload APK (legacy).** [v2.1.0 release page](https://github.com/Voyagerroc/LaserDeck/releases/tag/v2.1.0) (pre-release): `laserdeck-ptt-2.1.0.apk` (about 1.2 MB) and `SHA256SUMS.txt`. Compare the SHA-256 before installing. Requires Android 8.0 (API 26) or newer. Product page: [voyagerroctechnologies.com/urunler/laserdeck](https://voyagerroctechnologies.com/urunler/laserdeck/). That APK is the existing public build, attached unchanged; it was not rebuilt from this source and is not proven byte-identical to it. No 2.1.1 sideload APK or GitHub release has been published yet. See [docs/RELEASE.md](docs/RELEASE.md).

**The two are signed differently.** The Play build is signed by Google (Play App Signing); the site/GitHub APK is signed with a local release key. Android will not install one over the other: uninstall the sideloaded app before installing from Play (chat history on the phone is lost).

## Feature and test coverage

Every feature below exists in the source. The second column shows what CI unit tests cover. None is counted as accepted on two physical phones yet ([docs/RELEASE.md](docs/RELEASE.md); the two-phone plan is in [android/README.md](android/README.md)).

| Feature | Unit tests |
|---|---|
| Push-to-talk | None; only the `LinkFrame` framing layer is tested (`LinkFrameTest`) |
| Full-duplex call (AEC, noise suppression) | Partly: foreground-service type and full-screen-intent policy (`ForegroundPolicyTest`), audio not |
| Messaging (receipts, offline queue, history) | Yes (`MessengerTest`, `TextPayloadTest`) |
| Photo transfer (original bytes, SHA-256) | Partly: SHA-256 verification and name sanitising (`TransferIntegrityTest`), Bluetooth path not |
| Proximity radar (Android 12+) | None |
| GPS tape measure (± band) | Partly: math tested (`GeodesyTest`), receiver not |
| In-app update check (site build only) | Yes (`UpdateCheckerTest`, `InstallSourceTest`) |

**Limits.** Expected range is roughly 10–30 m line of sight, based on radio physics, not measured with two phones in this release. Hardware echo cancellation depends on the device; the call screen says so when it is missing. The radar measures distance only (one antenna cannot give direction). A single consumer GPS fix is about ±3–5 m; the difference of two points is better but not error-free.

## For developers

**Tech stack:** Kotlin 2.4.21, Android Gradle Plugin 9.5.3, Gradle wrapper, compileSdk/targetSdk 36, minSdk 26, R8 for release builds. CI on GitHub Actions (`.github/workflows/ci.yml`) only; the former `.gitlab-ci.yml` never ran (no verified runner) and was removed.

**Build flavors** (dimension `dist`, same applicationId):

| Flavor | Use | INTERNET / updater | Release command |
|---|---|---|---|
| `play` | Google Play | no / no | `:app:bundlePlayRelease` (AAB) |
| `site` | sideload APK from the release site | yes / yes (`surum.json`) | `:app:assembleSiteRelease` (APK) |

**Repo layout**

```
android/            Android app (Gradle project)
  app/src/main/     Kotlin sources (com.voyagerroc...), resources, manifest
  app/src/play/     Play flavor: no-op update prompt
  app/src/site/     Site flavor: UpdateChecker + INTERNET permission
  app/src/test/     JVM unit tests (testSite/: site-only tests)
  play/             Store listing assets, privacy policy, surum.json version manifest
docs/RELEASE.md     Release checklist and provenance notes
docs/ACCEPTANCE-TEST.md  Two-phone acceptance checklist
CHANGELOG.md        Release notes (source for Play "What's new" and surum.json)
docs/assets/        README screenshots
docs/ux/            Before/after emulator screenshots of the 2.1.1 UX pass
```

**Build and test.** Requirements: JDK 17, Android SDK Platform 36, Git, and network access for the first dependency download. Set the SDK path via `sdk.dir` in a local `android/local.properties` (not committed) or `ANDROID_HOME`.

Windows PowerShell:

```powershell
cd android
.\gradlew.bat :app:testPlayDebugUnitTest :app:testSiteDebugUnitTest :app:assemblePlayDebug --no-daemon
```

Linux/macOS:

```sh
cd android
chmod +x gradlew
./gradlew :app:testPlayDebugUnitTest :app:testSiteDebugUnitTest :app:assemblePlayDebug --no-daemon
```

No signing key or physical device is needed. The debug APK is written to `android/app/build/outputs/apk/play/debug/`. Unsigned release builds (`:app:bundlePlayRelease`, `:app:assembleSiteRelease`) and `:app:lintPlayRelease` also work without a key. For release signing see [docs/RELEASE.md](docs/RELEASE.md); for the source map and two-phone test plan see [android/README.md](android/README.md).

### Architecture

All modules sit on the transport-independent `LinkFrame` framing layer; the carrier is behind the `FrameTransport` interface (currently `BluetoothRfcommTransport`). Diagram labels are in Turkish, matching the app.

```mermaid
flowchart TD
    subgraph Input["Girdi ve Sensör Katmanı"]
        Mic["Mikrofon (AEC + Gürültü Bastırma)"]
        Cam["Kamera (Fotoğraf)"]
        GPS["GNSS / GPS Alıcısı"]
        UI["Klavye & Dokunmatik Ekran"]
    end

    subgraph Modules["Uygulama Modülleri"]
        PTT["Bas-Konuş (PttController)"]
        Call["Tam Çift Yönlü Arama (CallController)"]
        Msg["Teslimat Onaylı Mesajlaşma (Messenger)"]
        Files["Orijinal Fotoğraf Aktarımı (FileTransferManager)"]
        Radar["Yakınlık Radarı (RadarScope)"]
        Tape["GPS Şerit Metre (GpsTape)"]
    end

    subgraph Protocol["Protokol ve Taşıma Katmanı"]
        LF["LinkFrame (0xAA 0x7E | Başlık | Yük | CRC32)"]
        FT["FrameTransport Arayüzü"]
        BT["BluetoothRfcommTransport (RFCOMM)"]
    end

    Input --> Modules
    Modules --> LF
    LF --> FT
    FT --> BT
```

### Distribution

Google Play is the main channel (closed testing now); see `android/play/console-adimlar.md` for the Play Console steps, `android/play/fgs-declaration.md` for the foreground-service declaration and `android/play/store-listing.md` for listing texts. The release site runs on Cloudflare Workers; `android/play/` also contains the privacy policy and the `surum.json` version manifest used only by the site build's update check.

## Contributing, security, license

- Contributing: [CONTRIBUTING.md](CONTRIBUTING.md)
- Security reports: [SECURITY.md](SECURITY.md)
- Contact: [voyagerroctechnologies.com/yasal/iletisim](https://voyagerroctechnologies.com/yasal/iletisim/)
- License: MIT, see [LICENSE](LICENSE)

Made by [Voyagerroc Technologies](https://voyagerroctechnologies.com/).
