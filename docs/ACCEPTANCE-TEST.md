# Two-phone acceptance test — LaserDeck PTT 2.1.1

The owner runs this on two physical Android phones before promoting a build
(closed test → production). CI and JVM tests do not replace it. Record the
result in [RELEASE.md](RELEASE.md) and film the FGS video
([android/play/fgs-declaration.md](../android/play/fgs-declaration.md)) in the
same session.

Mark each line **PASS / FAIL / N/A** and add a note for every FAIL.

## 0. Record the setup

| Field | Phone A | Phone B |
|---|---|---|
| Model | | |
| Android version (need at least one Android 14+) | | |
| Install source (Play closed test / site APK / adb) | | |
| App version shown in boot screen | 2.1.1 | 2.1.1 |

- Source commit: `git rev-parse HEAD` → ______
- Build: Play AAB from closed test (preferred) or `app-play-release` APK.
- Do not put personal messages, photos or locations into the record.

## 1. Install and permissions

- [ ] Both phones paired once in Android Settings → Bluetooth.
- [ ] First launch: after the boot screen a **Permissions** dialog explains
      microphone / Nearby devices / notifications, then **CONTINUE** shows the
      system prompts. **NOT NOW** leaves a red strip "…need the microphone and
      Nearby devices…" with **[ GRANT ]**; status reads PERMISSION NEEDED.
- [ ] Deny twice → strip button becomes **[ SETTINGS ]** and opens the app's
      settings page; granting there and coming back hides the strip at once.
- [ ] Android 14+: if "Full screen notifications" is off for the app, a one-time
      "Incoming call screen" dialog offers **OPEN SETTINGS**; "NOT NOW" is not
      shown again.
- [ ] Play install only: Settings → Apps → LaserDeck → Permissions shows **no
      internet / network access** and no update banner ever appears.
- [ ] Phone language English → UI in English; Turkish → UI in Turkish.
      Also: languages "Türkçe, English" (Turkish first) → UI must be Turkish.
      Any other single language (e.g. Deutsch) → English, the fallback; so
      does "Deutsch, English, Türkçe". The SYSTEM LOG lines follow the same
      language as the rest of the UI.
- [ ] Tap **v2.1.1 [i]** (top right) → About: version, contact, **PRIVACY
      POLICY** opens the browser, **PERMISSIONS** opens app settings.
- [ ] No paired device → **CONNECT** shows "No paired device" with
      **BLUETOOTH SETTINGS**; after pairing and returning, the device is listed
      and the selection survives leaving and returning to the app.
- [ ] Radar tap → measure panel; system **Back** closes the panel (does not
      leave the app). Back on the boot screen skips it.
- [ ] Accessibility: Settings → Display size and text → font size max: no
      button label is cut or wrapped onto a second line; TalkBack reads the
      selected tab as "selected", the radar as "Radar: open distance
      measurement", the photo/send/cancel icons by name.

## 2. Link (connectedDevice FGS)

- [ ] A: **WAIT**, B: pick A, **CONNECT** → both show CONNECTED / BAĞLI.
- [ ] Persistent "PTT connection" notification on both phones.
- [ ] Press Home on both, wait 2 minutes, screen off → link still up when reopened.
- [ ] Notification **Close** ends the link and removes the notification.
- [ ] Walk out of range → link lost is shown; walk back → it reconnects.

## 3. Push-to-talk

- [ ] Hold PTT on A → A shows ON AIR, B hears A; release → stops.
- [ ] Same B → A.
- [ ] While receiving, the other side's PTT is blocked (half duplex).

## 4. Voice call — microphone FGS (most important, Android 14+ phone as B)

- [ ] A (app open) taps **CALL** → B rings.
- [ ] **B locked, app in background, screen off**: incoming call opens full
      screen over the lock screen (or, with full-screen permission off, a
      heads-up call notification with Answer/Decline appears). No crash.
- [ ] B answers **from the notification** (not the app) → two-way audio.
- [ ] B holds the phone to the ear / turns the screen off with the power key:
      **both directions keep working for at least 60 s with the screen off.**
- [ ] Same test with B answering from inside the app.
- [ ] A calls while A's own screen turns off during ringing → when B answers,
      audio works both ways.
- [ ] If Android refuses the microphone, the user sees "Call microphone
      restricted" (toast and/or notification) — note device/Android version.
- [ ] Hang up from either side → both show "Call ended"; the call notification
      goes away; the link notification stays.
- [ ] Decline, no answer (timeout) and busy (call while already in a call) show
      the matching end reason.
- [ ] Mute and speaker toggles work; echo/noise line matches the device.

## 5. Messaging and photo transfer

- [ ] Text A → B and B → A, delivery mark changes QUEUED → SENT → DELIVERED.
- [ ] Write while disconnected → stays QUEUED → sent after reconnect.
- [ ] Message notification when the CHAT tab is not visible.
- [ ] Send a ~4 MB photo → progress bar, arrives in Pictures/LaserDeck,
      byte-identical (compare SHA-256 on a PC if possible).
- [ ] Cancel a transfer mid-way on either side → both show cancelled.

## 6. Modules

- [ ] Radar (Android 12+): distance range and trend update; pauses during audio.
- [ ] GPS tape measure: grant location only here, mark A and B outdoors, result
      shows ± band; receiver turns off when the app is in the background.
- [ ] Broadcast board, carrier network, sync show and proximity vault each
      perform their basic action once.

## 7. Release build sanity (R8)

- [ ] All of the above on the **release** build (Play closed test), not only
      debug — R8 is enabled since 2.1.1.
- [ ] No crash in Play Console → Android vitals after the session.

## 8. Site (sideload) build only — if the site APK is still distributed

- [ ] Install the signed site APK over the previous site APK (same key) → data kept.
- [ ] With an older `surum.json` → no banner; with a newer one → banner, tapping
      **UPDATE** opens the browser to the APK on laserdeck-ptt.voyagerroc.workers.dev.
- [ ] Installing the Play build over the site build fails (different signing
      keys) — expected; uninstall first.

## Result

| Section | Result | Notes |
|---|---|---|
| 1 Install/permissions | | |
| 2 Link | | |
| 3 PTT | | |
| 4 Call / mic FGS | | |
| 5 Messages/photos | | |
| 6 Modules | | |
| 7 R8 release | | |
| 8 Site build | | |

Tester: ______  Date: ______  Verdict: ACCEPT / REJECT
