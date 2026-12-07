# Changelog

LaserDeck PTT (Android, `com.voyagerroc.laserdeck.ptt`). One section per
`versionCode`. This file is the single source for release notes:
`android/play/surum-uret.py` reads the "Sürüm notu (TR)" block into
`site/surum.json`, and the TR/EN blocks are pasted into Play Console
("Yenilikler / What's new", max 500 characters each).

Format: newest first. Dates are build dates on the branch, not publication dates.

## [2.1.1] - 2026-12-07 (versionCode 15)

### Sürüm notu (TR)
Google Play sürümünde uygulama içi güncelleme denetimi ve internet izni kaldırıldı; güncellemeleri artık yalnızca Play yapar. Gelen çağrı kilit ekranında tam ekran açılamıyorsa üst bildirim olarak gelir ve izni açmak için yol gösterilir. Çağrı mikrofonu yanıtladığınız anda etkinleşir; Android arka planda izin vermezse uyarı görünür. İngilizce arayüz eklendi, uygulama küçüldü.

### Release notes (EN)
The Google Play version no longer checks for updates in-app and no longer requests internet access; Google Play handles updates. If an incoming call cannot open full screen on the lock screen, it shows as a heads-up notification and the app explains how to enable it. The call microphone starts when you answer; if Android blocks it in the background, you are warned. English UI added, smaller app.

### Changed
- Two distribution flavors with the same applicationId: `play` (Google Play;
  no INTERNET permission, no in-app updater) and `site` (sideload APK from
  laserdeck-ptt.voyagerroc.workers.dev; update check only here). Play AAB:
  `:app:bundlePlayRelease`; site APK: `:app:assembleSiteRelease`.
- The site updater also refuses to run when the installer is Google Play
  (`com.android.vending`).
- Microphone foreground-service type is added only when the user answers or
  places a call (or while the app is visible), not while an incoming call
  rings in the background; it is dropped when the call ends. Failures are
  shown to the user instead of only logged.
- Full-screen incoming call: `canUseFullScreenIntent()` is checked on Android
  14+; without it the call is a heads-up notification and the app offers the
  "Full screen notifications" setting once.
- R8 code and resource shrinking enabled for release builds.
- English UI (`values-en`). Remaining hard-coded UI text moved to resources.
- CI builds the unsigned Play AAB and site APK, runs release lint for both
  flavors and fails if the Play manifest requests INTERNET. The never-running
  `.gitlab-ci.yml` was removed.
- `android/play/site/test.html` (old closed-test page with an APK fallback)
  now only points to Google Play.

### Added
- JVM tests: update manifest parsing and version compare, installer-source
  guard, file-transfer SHA-256 verification, foreground-service type policy.
- `docs/ACCEPTANCE-TEST.md`: two-phone acceptance checklist.

## [2.1.0] - 2026-11 (versionCode 14)

### Sürüm notu (TR)
GPS şerit metre: tek telefonla iki nokta arası mesafe, hata bandıyla (isteğe bağlı konum izni). Radar ölçümü iki yönlü oldu ve ilan gücü düzeltmesi eklendi. Ayrıca sesli arama, fotoğraf aktarımı, duyuru panosu ve yakınlık kasası bu sürüm hattında yer alır.

### Release notes (EN)
GPS tape measure: distance between two points with a single phone, shown with an error band (optional location permission). Radar measurement is now two-way with advertised-power correction. Voice calls, photo transfer, broadcast board and proximity vault are part of this release line.

### Changed
- GPS tape measure module; two-way radar measurement with advertised-power
  correction. (Earlier history: see git log.)
