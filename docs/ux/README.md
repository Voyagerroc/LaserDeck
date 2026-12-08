# UX screenshots — closed-test readiness pass (2.1.1)

Emulator: Pixel 6 profile (1080x2400, 412x915 dp), Android 15 (API 35),
Play debug build, no paired device (Bluetooth link screens need two phones).
Images are downscaled to 360 px wide.

| Before | After | What changed |
|---|---|---|
| before-01-izin-aciklamasiz | after-01-izin-aciklamasi | System permission prompt appeared behind the boot screen with no explanation. Now a short dialog explains each permission first. |
| before-02-izin-reddedildi | after-02-izin-seridi, after-03-izin-kalici-ret | After denial the screen said IDLE with disabled buttons and an empty list. Now status says PERMISSION NEEDED, a strip offers GRANT, and after a permanent denial it opens app settings. |
| before-03-telsiz | after-04-telsiz | Version label was drawn in the divider colour (~1.3:1, unreadable). Spurious "link dropped" log line at start-up removed; empty log shows a hint; device list uses the app's monospace style. |
| — | after-05-hakkinda | New About dialog (tap `v2.1.1 [i]`): version, privacy policy link, app permissions, contact. |
| — | after-06-eslesmis-cihaz-yok | CONNECT with no paired device opens a dialog with a Bluetooth settings shortcut instead of a toast. |
| — | after-07-olcum-geri | System Back now closes the measure panel instead of leaving the app. |
| before-04-modul-ipucu-gorunmez | after-09-tr-yazi130-modul | Hint text in the divider colour was unreadable; now readable. |
| — | after-08-tr-yazi130-telsiz | Turkish UI at 130 % font size: button labels no longer wrap ("[ CONNECT ]" used to break onto two lines). Before the fix a phone with languages "Turkish, English" showed the English UI. |
