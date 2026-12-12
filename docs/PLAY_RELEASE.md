# Google Play release (D-028) — checklist and drafts

**Status: drafts for the owner to review.** Play Console forms and policies change. Before
submitting, check every answer below against the live Play Console questions and current Google
Play policy pages. Nothing here is legal advice.

## 1. Checklist

| Item | Status |
|---|---|
| Release build with code/resource shrinking | Done (`assembleRelease`; staging APK 5.2 MB after the 2026-11-13 Compose update) |
| Shrunk build tested on a device (`assembleStaging`, separate app) | Done on emulator 2026-11-09: setup, routine, player (3D), history, delete flow |
| Upload key created and backed up (owner) | **To do** — see `docs/CONTINUE.md` |
| App Bundle built (`bundleRelease`) and signed | To do (after the key) |
| Health-condition wording and limits: final review + current clinical source (D-031, EVIDENCE §9) | **Blocks release** |
| Catalog wording review (owner) | To do |
| Accessibility pass (screen reader, large text, touch targets) | Code audit done (icon buttons labelled, pause button labelled); **TalkBack + largest font size on a device to do** |
| Dependency and SDK updates (lint warnings) | Done 2026-11-13: Gradle 9.9.1, Compose BOM 2026.09.00, Activity 1.13.0, Room 2.8.5, compile/target SDK 37; lint shows no warnings |
| Foreground service declaration (Play Console → App content) | **Draft for owner review** (§7): "media playback" type, for spoken cues while a routine runs with the screen off (D-037). Video shot list drafted (§7.4); video not recorded yet |
| Privacy policy published at a public URL | Page ready: `docs/privacy.html` (same text as §3; contact cleanandclearapps@gmail.com, developer Clean and Clear Apps). Owner: publish it on 2AronB.github.io (one page per app) and paste the URL into Play Console |
| Version for first release | Set 2026-12-05: `versionName` 1.0.0, `versionCode` 4 (each later upload needs a higher code) |
| Data safety form | Draft below |
| Health apps declaration | Draft below |
| Store listing text, screenshots, icon, feature graphic | Draft text below; feature-graphic generator and screenshot plan in §6.1, images not yet captured |
| Content rating questionnaire | To do (expect "Everyone") |
| Target audience: adults (not designed for children) | To confirm |
| Owner acceptance run on phone (PLAN §5 examples) | To do |

## 2. Facts the forms will ask about (verified from the code)

- **Permissions:** `VIBRATE` (buzz between steps), `POST_NOTIFICATIONS` (daily reminder,
  asked only when the user turns it on; also lets the "routine in progress" notification show),
  and, for running with the screen off (D-037), `FOREGROUND_SERVICE`,
  `FOREGROUND_SERVICE_MEDIA_PLAYBACK` and `WAKE_LOCK` (none of these three shows a prompt), and
  `RECEIVE_BOOT_COMPLETED` (D-043: re-arms the daily reminder after a phone restart; no prompt).
  **No `INTERNET` permission**, so the app cannot send anything anywhere.
- **No accounts, ads, analytics, crash reporting or third-party SDKs** that collect data.
  Libraries: AndroidX/Compose and Room (local database).
- **Data kept on the device only:** session history, profile answers (goal, focus areas, areas
  to avoid, health-condition yes/no answers, equipment, routine length), range-of-motion check
  answers, saved routines, settings. Android auto-backup is turned off. Users can export a
  backup file themselves; it goes wherever they choose and the app never uploads it.
- **Deleting data:** Settings → Your data → **Delete my data** (confirm + "can't be undone"
  tick) erases everything; uninstalling or clearing storage does too.

## 3. Privacy policy (draft)

> **Stretch privacy policy**
>
> Stretch works entirely on your phone. It has no internet permission, no accounts, no ads and
> no analytics, so it cannot send your information anywhere.
>
> **What Stretch stores, on your phone only:** your stretching history, the answers you give
> in setup (your goal, focus areas, areas to avoid, whether certain health conditions apply,
> equipment you have, and your usual routine length), your range-of-motion check answers, your
> saved routines and your settings.
>
> **What Stretch shares:** nothing. No one, including the developer, can see this information.
>
> **Backups:** Stretch does not use Android's automatic cloud backup. If you choose "Back up to
> a file", Stretch writes a file to the place you pick; what happens to that file afterwards is
> up to you.
>
> **Permissions:** vibration (a short buzz between steps), notifications (the daily reminder, if
> you turn it on, and a "routine in progress" notification), and permission to keep a routine's
> voice and timer running while your screen is off, and to set your daily reminder again after
> your phone restarts.
>
> **Deleting your information:** use Settings → Your data → Delete my data, or uninstall Stretch.
>
> **Health information:** Stretch is not medical advice and is not a medical device. Answers
> about health conditions are used only on your phone, to leave out moves that may not suit
> you.
>
> **Contact:** Clean and Clear Apps, cleanandclearapps@gmail.com. Last updated: 12 December 2026.

Publishable copy: `docs/privacy.html` (keep the two in step). It is hosted on the owner's shared
GitHub Pages site, **2AronB.github.io** (one page per app), not from this repo's `docs/`.

## 4. Data safety form (draft answers)

- Does the app collect or share any of the required user data types? **No.** Data that stays on
  the device and is never sent off it doesn't count as "collected" in Play's definitions.
  **Verify this definition in the current form before answering.**
- Is all user data encrypted in transit? Not applicable (nothing is transmitted).
- Can users request deletion? Data never leaves the device; uninstalling deletes it.

## 5. Health apps declaration (draft notes)

- Category: general fitness / wellness (stretching and flexibility routines).
- Not a medical device; it doesn't diagnose, treat or monitor any condition. The app says "not
  medical advice" in Settings, on Sources and in Tender spot.
- Health-related inputs: optional yes/no answers about conditions (pregnancy, osteoporosis,
  hypermobility, recent surgery), used only on the device to leave out moves. A "talk to your
  doctor" message is shown when one is answered yes.
- Health claims follow EVIDENCE §11 (no treatment, injury-prevention or recovery claims).

## 6. Store listing (draft)

**App name:** Stretch — offline routines

**Short description (≤ 80 characters):**
Hands-free stretching routines that fit your goals. No ads, no account.

**Full description:**
Stretch builds a short routine around your goal, the areas you want to work on and anything
you need to avoid. Then it runs it hands-free: a natural voice tells you what's next, chimes
count you down, and a simple animated figure shows each move.

- Routines for a full stretch, warm-up, cool-down or quick desk break
- Weekly goals per body area, based on published stretching research
- Easier and harder versions of stretches, plus optional strength holds and foam rolling
- Picture-based range-of-motion check-ins to see your progress
- A "sore spot" helper that builds a short, gentle routine
- Reminders at the time you choose, week streaks that never shame a missed day

Stretch is a CLEAN app: no ads, no trackers, no accounts, no subscriptions and no internet
permission. Everything stays on your phone. Sources are credited in the app. Stretch is not
medical advice.

### 6.1 Store images (draft, not yet captured)

**Feature graphic (1024 × 500, required).** Draft generator added 2026-12-12:
`tools\pose-preview\build-and-run.ps1 feature` writes
`tools\pose-preview\out\feature_graphic_1024x500.png` (git-ignored). It draws with the app's own
figure code and light-theme colours: the name "Stretch", the short description above,
"Offline · No ads · No account", and three moves (standing side bend, overhead reach, knee
circles) at their stretch pose in rounded cards. No personal data, no health claims. **Not yet
rendered or checked**: the mission's sandbox could not run the tool. Copy the PNG somewhere
permanent (e.g. `docs/store/`) once the owner likes it.

**Phone screenshots (2–8, 16:9 or 9:16, 320–3840 px per side).** Capture on an emulator (never
the owner's phone) with a fresh test profile that has finished setup, using made-up history
only, in the light theme and default font, status bar tidied
(`adb shell settings put global sysui_demo_allowed 1` then demo mode), with
`adb exec-out screencap -p > shot.png`. Suggested set, in listing order:

1. Today: a generated routine for a goal, showing the time estimate and the move list
2. Player: a hold in progress with the animated figure, countdown and highlighted muscles
3. Library: a move's detail with its steps, the easier/harder version and the source credit
4. Progress: the body figure with weekly area totals (sample sessions only)
5. Setup: avoiding an area / health conditions step (shows that limits are respected)
6. Reminders and the "CLEAN" privacy promise (no ads, no account, data stays on the phone)

Keep captions, if any, within EVIDENCE §11 claims tiers.

## 7. Foreground service declaration (draft, issue #5)

**Status: draft for the owner to review. Not submitted.** The Play Console form asks, for each
foreground service type the app declares, what the user-visible feature is, why it can't wait or
be paused, and (sometimes) for a link to a short video. Check the exact questions in the live
form (Play Console → App content → Foreground service permissions) before answering; the
wording below is ours, not Google's.

### 7.1 What the code does (checked 2026-12-05 against `main`)

Every claim in §7.2 is backed by one of these. "Verified" here means read in the code, not
watched on a device.

| Claim | Where it was checked |
|---|---|
| One foreground service, `RunService`, not exported, type `mediaPlayback` | `app/src/main/AndroidManifest.xml` lines 39–40 (`<service android:name=".run.RunService" android:exported="false" android:foregroundServiceType="mediaPlayback" />`) |
| Permissions `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MEDIA_PLAYBACK`, `WAKE_LOCK` | `AndroidManifest.xml` lines 9–11 |
| Started with type media playback (Android 10+) | `run/RunService.kt` line 38: `startForeground(..., ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)` |
| Started only when the user starts a routine | `run/RunSession.kt` `start()` (line 63, `RunService.start(app)`), called from `ActiveRun.obtain` when the player opens a routine |
| What plays in the background: recorded voice clips for each step, a 3-2-1 tick, an end-of-hold chime (plus a vibration between steps) | `ui/Cues.kt`: `say()` plays a bundled clip with `MediaPlayer` (falls back to the phone's offline text-to-speech if a clip is missing); `tick()` / `chime()` use `ToneGenerator` on the music stream; called from `RunSession.perform()` |
| Notification: channel "Routine in progress" (low importance, no badge); title = current stretch (and side), text = "Get into position" / "Holding" / "Paused" / "Routine complete"; live countdown while running; **Pause / Resume** and **Skip** buttons; tapping it opens the app | `run/RunService.kt` `build()` lines 83–126 |
| Notification refreshes on every step change, pause or skip | `RunService.update()`, called from `RunSession.act()` and `perform()` |
| Stops when the routine finishes (about 6 s later, so the "complete" line can play) | `RunSession.perform()` → `RunEvent.Finished` → `RunService.stop(app)` after `FINISH_GRACE_MS = 6_000` |
| Stops when the user ends the routine early (End button or system Back) | `RunSession.end()` → `close()` → `RunService.stop(app)` |
| Stops when the app is swiped away from Recents | `RunService.onTaskRemoved()` closes the session and calls `stopSelf()` |
| Stops itself if there is no routine running | `RunService.onStartCommand()` lines 32–35 |
| Wake lock: partial only, held while a step is running, released on pause and at the end, and re-armed with a 10-minute timeout | `run/RunSession.kt` `holdWakeLock()` / `releaseWakeLock()`, `WAKE_TIMEOUT_MS` |
| No network: there is no `INTERNET` permission | `AndroidManifest.xml` (see §2) |

### 7.2 Draft answers

**Which foreground service type(s) does the app use?**
Media playback (`FOREGROUND_SERVICE_MEDIA_PLAYBACK`). No other types.

**Describe the feature that uses it (user-visible):**
> Stretch runs guided stretching routines hands-free. While a routine plays, the app speaks each
> step out loud ("left side, hold for 30 seconds"), plays a short countdown and a chime when a
> hold ends, so the user can follow along without looking at the phone. Many users lock the
> screen or put the phone down while they stretch. The foreground service keeps the spoken
> cues and the timer playing while the screen is off or another app is open.

**Why does it need to run as a foreground service, and why media playback?**
> The feature is audio the user asked for and is actively listening to: the voice and chimes
> that guide the routine. If the system paused or delayed the app when the screen turned off,
> the voice would stop mid-routine and the timing of each hold would be wrong. The service only
> plays the app's own bundled audio clips and tones (and, if a clip is missing, the phone's
> offline text-to-speech). It does no downloading, syncing or network work; the app has no
> internet permission.

**What does the user see while it runs?**
> A "Routine in progress" notification for as long as the routine runs. It shows the current
> stretch and side, what to do now ("Get into position", "Holding", "Paused"), a live countdown,
> and **Pause** and **Skip** buttons. Tapping the notification returns to the routine screen.

**When does it start and stop?**
> It starts only when the user starts a routine. It stops when the routine finishes (a few
> seconds later, after the closing line is spoken), when the user ends the routine early, or
> when the user swipes the app away from Recents. It never starts by itself, at boot, or from
> the daily reminder.

**What happens if the user denies it / it can't start?**
> The routine still runs while the screen is on. If Android refuses to start the service, the
> app logs it and carries on in the foreground only (`RunService.start()` catches the failure).

### 7.3 Things the owner should know before submitting (agent observations, not decisions)

- **Pausing keeps the service running.** While a routine is paused, the notification stays (with
  **Resume** and **Skip**) and no audio plays; the wake lock is released. This is so the user can
  resume from the lock screen. A reviewer may ask about it; the answer is that the user chose to
  pause the audio they are listening to, as with any media app.
- **If the user has turned off both voice and chimes in Settings,** the service still runs during
  a routine but plays no sound (only the vibration and the notification countdown). Media
  playback might then not describe it well. Options for the owner, if a reviewer raises it: say
  so in the declaration, or later change the app so it doesn't start the service when both are
  off. **Nothing changed now** (this issue is docs only).
- The app doesn't use a media session (no lock-screen media controls) or request audio focus.
  The mediaPlayback type doesn't strictly require either as far as the agent knows, but this is
  an **assumption** — check current Android and Play guidance.
- On Android 13+, if notifications are not allowed, the service still runs but the notification
  doesn't show in the shade (see §2). Record the video with notifications allowed.
- The Pause and Resume buttons use the same play icon (`R.drawable.ic_play`); the labels differ.
  Cosmetic only, noted for a later polish pass.

### 7.4 Video shot list (draft, 30–60 s, record on the emulator)

Record with the emulator's screen recorder (Extended controls → Record and play, or
`adb shell screenrecord`). Use a test profile that has already finished setup, notifications
allowed, voice and chimes **on** in Settings, and the emulator's sound on so the voice is in the
recording. Don't show any real personal data. Upload as an unlisted video and paste the link in
the form.

| # | Time | Action | What the shot shows |
|---|---|---|---|
| 1 | 0–5 s | Open Stretch on **Today**. | The app and a suggested routine with **Start**. |
| 2 | 5–12 s | Tap **Start**. The player opens; let the first "get into position" line play. | The routine screen, the figure and the spoken cue (audible). |
| 3 | 12–18 s | Press the emulator's power button to turn the screen off; wait a few seconds, then wake it to the lock screen. | The voice and chimes keep going with the screen off (audible). |
| 4 | 18–26 s | On the lock screen (or after unlocking, pull down the shade), show the **Routine in progress** notification. | Current stretch and side, "Holding", the live countdown, **Pause** and **Skip**. |
| 5 | 26–32 s | Tap **Pause** in the notification. | Status changes to "Paused", the countdown stops, sound stops, the button now says **Resume**. |
| 6 | 32–38 s | Tap **Resume**, then **Skip**. | The routine continues; the notification moves to the next step and the next cue is spoken. |
| 7 | 38–45 s | Tap the notification to open the app. | It returns to the routine screen at the same step. |
| 8 | 45–55 s | Tap **End** (or system Back) to finish the routine early, then pull down the shade. | The routine is saved as ended early and the notification is gone: the service has stopped. |

Optional, if time allows (keep the video under 60 s; drop shot 7 first): run a very short
routine (for example a Quick break with the shortest length) to the end and show the
notification switch to "Routine complete" and then disappear.

**Pending manual checks before recording:** none of the above has been watched on an emulator
by the agent; shots 3–8 describe what the code should do. Do a dry run first and fix the
script if anything looks different.
