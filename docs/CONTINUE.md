# Continue here

**2026-12-12 (arm circles halfway direction check, blocked):** The mission was to confirm on an
emulator that arm circles change direction once around the middle of each side. Code reading
shows that change **is not built yet**: `MotionPlayer.sessionPose` / `sequencePose`
(`figure/Motion.kt`) play the same closed loop the whole hold and are never told how long the
hold is, so the figure keeps circling one way while the voice cue says to switch. Nothing to
check on a screen until the "play a sequence loop in reverse for the second half" slice lands.
No code changed; no emulator run.

**2026-12-12 (emulator walk-through retry, blocked):** Another unattended retry of the D-043
walk-through (see the 2026-12-12 "D-043 emulator pass, partial" entry below) stopped at step one:
running the SDK's `adb.exe` (even just `adb devices`) and `emulator.exe -list-avds` each needed an
approval that nobody was there to give. So the host's memory was not tested, and nothing was seen
on a screen. No code changed. **To unblock:** run it in an attended session, or allow `adb.exe`
and `emulator.exe` for unattended runs. Close other apps and run `.\gradlew.bat --stop` first so
Windows has the emulator's 4 GiB of commit memory free.

**2026-12-12 (notification Pause/Resume icons check, blocked):** The unattended run could not
start the emulator or ADB because both need an approval that nobody was there to give. So the
icons were **not seen on a screen**. Code reading only: `RunService.build` adds
"Pause" with `ic_pause` while running and "Resume" with `ic_play` while paused. Every
`RunSession` action, including `togglePause` (in-app or from the notification), refreshes the
notification through `RunService.update`, so the icon should swap on each tap. No code changed.

- **Still to do on the PC (emulator, not the phone):** start a routine, allow notifications,
  pull down the shade and confirm the pause icon, tap Pause and confirm the play icon labelled
  Resume, then resume (from the notification and from the app) and confirm it swaps back each time.

**2026-12-12 (store images, PLAN §8.8, partial):** Added a `feature` mode to
`tools/pose-preview/PosePreview.kt` that draws a draft 1024×500 Play feature graphic with the
app's own figure code and light-theme colours (`out/feature_graphic_1024x500.png`). It shows the
name, the store short description, "Offline · No ads · No account" and three moves in cards. The
preview painter now takes an optional palette; normal previews are unchanged. PLAY_RELEASE
§6.1 now has the feature-graphic notes and a six-shot screenshot plan with emulator capture
steps.

- **Local checks:** none ran. The unattended sandbox needed approval to run the emulator, ADB,
  Python and the pose-preview script, so the new Kotlin code was **not compiled or rendered**
  and no screenshots were captured. The tool is outside the Gradle build, so the unit-test gate
  does not cover it.
- **To do on the PC:** run `.\tools\pose-preview\build-and-run.ps1 feature`, fix any compile
  error, look at the PNG (text spacing, whether the three figures read well in their cards), then
  capture the §6.1 screenshots on an emulator with made-up history.

**2026-12-12 (flows A–C emulator check, blocked):** An unattended mission tried to check the
three new flows and their spoken setup clips on an emulator. Running the SDK's `adb.exe` needed
a permission approval, and no one was available to give it. Nothing was started, installed or
changed. The check is still pending. Run it in an attended session, or allow `adb.exe` and
`emulator.exe` for unattended runs.

**2026-12-12 (sequence flows A–C, PLAN §8):** Added Standing knee circles, Standing hip circles
and Neck half circles to the library as level-1 standing warm-up moves, with four new offline
setup clips (Kokoro `af_heart`). Knee circles run on both sides and cue balance support. Hip
circles are excluded by the existing osteoporosis rule for repeated spinal rounding. The
figure shows that loop through small torso leans because the pelvis stays centered. Neck half
circles keep the chin down and the arc in front, an editorial technique choice. The warm-up
citations support dynamic movement in general. The osteoporosis filter follows EVIDENCE §9.

- **Local checks:** Viewed all keyframes in Side, Angled, Front, Above and Back using
  `tools/pose-preview`. Adjusted the lowering knee frame to keep the moving foot clear of
  the floor. Confirmed that all four clips decode as non-silent mono Ogg Vorbis. All 108 JVM
  tests passed, including the generator filter test, and debug lint reported 0 errors,
  0 warnings and 2 hints before the final adjustment to soften the standing knees and avoid
  straightening past neutral between frames. Re-rendered that pose and reran 43 catalog,
  review-log, generator and voice tests with the final pose code using JUnit. All passed.
  Debug packaging ran out of Windows paging memory at `dexBuilderDebug`. The sandbox blocked
  cleanup of the isolated `clean-stretch-flows-gradle-25032` cache in the Windows temp folder.
- **Pending review:** All three moves are **Not reviewed**. In the app, check both sides of the
  knee loop, whether the torso leans read as hip circles, the front-only neck motion, and the
  sound of the four spoken setup clips.

**2026-12-12 (D-043 emulator pass, partial):** The Progress figure's accessibility description now
names the selected week. It previously always said “this week” even while showing last week's
totals. This came from reading the code; the spoken result still needs an emulator check.

- **Local checks:** All 107 JVM tests passed using Android Studio's JDK, Gradle 9.9.1, and a
  temporary Gradle home with the owner's dependency cache read-only. Debug lint found 0 errors,
  0 warnings and 2 hints. Debug packaging succeeded using a disposable debug key, skipping
  only Gradle's signing validation task because the sandbox denied its lock-file write.
  Android SDK `apksigner verify` passed on the resulting APK. `git diff --check` passed.
- **Emulator blocker:** A fresh API 37 test AVD, with snapshots off, failed to start. Windows
  reported less than 2 GiB of available commit memory against the emulator's 4 GiB requirement,
  including on a retry with a lower requested RAM size. The SDK's ADB also failed trying to
  create `\.android` in the sandbox. No owner device or existing emulator data was used.
  Re-run on the PC with enough memory for the emulator and SDK ADB running under the normal
  Windows user. The two emulator processes from this pass exited. The sandbox blocked cleanup
  of the mission-created scratch AVD and logs.
- **Still to verify in the app:** Tap a muscle in Figure and List, check the totals on both
  week tabs, and start **Stretch this now**, including with an avoided area. Check that Progress
  starts in List at the largest font setting and with TalkBack. Run through Back-scratch reach
  and Neck turn, the five D-043 moves and voice clips, the Back view, and the revised
  Thread the needle pose. Set a reminder, restart the emulator, and confirm delivery without
  reopening Stretch. Use a qualifying session to verify **Weekly goal met** appears once for the
  qualifying sides, is absent on the next visit and before setup, and reads correctly with
  TalkBack and across the light/dark palettes.
- **Code finding to reproduce:** **Stretch this now** calculates its displayed estimate with
  the default hold duration. The player uses the hold duration selected on Today. Compare
  the estimate and playback when Today is set to 60 seconds.

**2026-12-12 (licence, docs only):** Added an MIT `LICENSE` (copyright Clean and Clear Apps,
per the owner's release defaults of 12 Dec) and a **Licence** section in `README.md` that also
notes the Apache 2.0 Gradle wrapper and the Kokoro-82M voice model credit.
- **Checks:** docs only; the burner's gate runs the unit tests.

**2026-12-12 (privacy contact, PLAN §8.8, docs only):** `docs/privacy.html` and PLAY_RELEASE §3
now name the developer **Clean and Clear Apps** and the contact **cleanandclearapps@gmail.com**
(owner release defaults, 12 Dec); `CONTACT_ADDRESS` is gone and the date is 12 December 2026.
Both note that the page is hosted on the owner's shared GitHub Pages site **2AronB.github.io**
(one page per app), not from this repo's `docs/`.
- **Waiting on the owner:** copy the page to 2AronB.github.io and paste its URL into Play Console.
- **Checks:** docs only; the burner's gate runs the unit tests.

**2026-12-05 (release polish, PLAN §8.8):** The "routine in progress" notification now shows a
**pause icon** (two bars, new `ic_pause.xml`) on its Pause button and the play icon only on
Resume; before, both used the play icon. Version is now **1.0.0, versionCode 4**. Added
**`docs/privacy.html`**, a plain standalone page with the §3 privacy policy text, dated
5 December 2026, with `CONTACT_ADDRESS` as the placeholder.
- **Waiting on the owner:** pick a contact address, replace `CONTACT_ADDRESS`, and publish the
  page (GitHub Pages serving `docs/` is one free option) — publishing is the owner's step.
- **Not seen yet (emulator):** the notification's Pause/Resume icons on a real Android screen.
- **Checks:** Gradle could not be run in this session (the sandbox blocked it), so tests, build
  and lint were **not** run by the agent; the burner's gate runs the unit tests afterwards. No new
  test (an icon choice has nothing to unit-test).

**2026-12-05 (issue #5, PLAN §8.8, docs only):** Drafted the Play **foreground service
declaration** and a 30–60 s **video shot list** in `docs/PLAY_RELEASE.md` §7; the checklist row
now says "Draft for owner review". Each claim was checked by reading the manifest,
`run/RunService.kt`, `run/RunSession.kt` and `ui/Cues.kt` (table in §7.1). No app code changed.
- **Waiting on the owner:** review the draft answers (§7.2) and the observations in §7.3 (the
  service keeps running while paused; with voice *and* chimes off it runs without sound).
- **Not done / pending manual checks:** nothing was watched on an emulator; do a dry run of the
  shot list before recording, then record and upload the video.
- **Checks:** docs only; the burner's gate runs the unit tests.

**2026-12-05 (issue #4, proposal only):** Wrote PLAN §8 "Sequence flows: proposal": five new
looping moves — A standing knee circles, B standing hip circles (left out for osteoporosis),
C neck half circles (no backward rolls), D standing ankle circles and E wrist circles (D and E
need a new sideways ankle/wrist value on the figure first) — plus an optional "play the loop in
reverse" engine change. No code, poses, cues or voice clips changed. **Waiting on the owner:**
which of A–E (if any) to build, and whether to add the reverse-direction loop. Checks: docs only;
the burner's gate runs the unit tests.

**2026-12-05 (issue #3, PLAN §8.7):** Progress now shows a small **"Weekly goal met"** note when
a muscle side reaches this week's goal, e.g. "Hamstrings: both sides" or "Calves: left side".
It's plain text in a small card above Weekly goals: no confetti, no exclamation marks, no streak
words, and nothing at all about goals that aren't met (EVIDENCE P-7). Each side is shown once per
week (Monday start); it stays on screen for that visit and is gone next time. "Met" is recomputed
from history; only *which sides were already shown, and for which week* is saved, in the small
settings file (`goals_met_week`, `goals_met_sides`; not restored from backups, so after a restore
a note may appear once more). Logic: `plan/GoalsMet.kt`; tests: `GoalsMetTest` (met, not met / no
goal, already shown this week, new week starts fresh, saved-text round trip, wording).
- **Checks:** Gradle could not be run in this session (the sandbox blocked it), so tests and lint
  were **not** run by the agent; the burner's gate runs the unit tests afterwards.
- **Not seen yet (emulator, then phone):** the note appearing after a routine fills a side, not
  reappearing on the next visit that week, both light/dark and every colour theme, TalkBack
  reading it, and that nothing shows before setup is done.
- **Recommendation / assumption:** wording "Weekly goal met" and the spot above the body view were
  picked as the quietest option; owner to confirm.

**2026-12-05:** Added one catalog JVM test for unique move names and for repeated cue lines
within each move, ignoring case and surrounding whitespace. It found no duplicates. All 100
tests passed with the local Gradle 9.9.1 distribution and temporary cache directories because the
wrapper's default cache path was not writable in the sandbox. No manual checks are pending for
this test-only change.

**State on 2026-11-20 (D-046):** every first-release slice (S0–S7) exists, plus S8 (strengthen and
foam rolling), S9 (range-of-motion checks, now 9), a 3D figure, 77 moves (every muscle has at
least three main moves, D-043), the catalog split by body
area with an owner review log, and **routines that keep running with the screen off** (D-037).
Version `0.3.0-first-release-slices` (versionCode 3; now 1.0.0 / 4 since 2026-12-05), database v6, compile/target SDK 37.
99 JVM tests pass; lint shows no errors (2 "newer version available" warnings). Pushed to https://github.com/2AronB/CLEAN_Stretch.

The day-by-day log, with every check that was run, is in `docs/HISTORY.md`. Decisions are in
`docs/DECISIONS.md` (D-001…D-046). How to add a move: `docs/ADDING_STRETCHES.md`. Play
Store checklist and drafts: `docs/PLAY_RELEASE.md`.

## What the app does now

**Today**
- Suggested routine for the chosen kind (Full stretch / Warm-up / Cool-down / Quick break),
  shown as move tiles with **Start** (straight into the player) and **Edit** (optional
  changes, D-032).
- "Make it yours" setup card until setup is done; "Unfinished routine → Resume / Save what I
  did" after an interruption; "Sore spot?" (Tender spot); saved routines; this week's days and
  week streak; an evidence card.

**Routine generator (Generator v2, `plan/Generator.kt`)**
- Weekly goals per muscle, per side (D-039): primary areas get the chosen dose (5 / 10 / 15
  min), secondary areas 5 min; today's share = what's left on the weaker side ÷ planned days
  left, never more than 4 min per muscle per side per session; moves that help several needy
  muscles are preferred; warm-ups chase goals with flowing moves only; a met goal shifts time
  elsewhere with a note.
- Variety: seeded by date; moves used often this week go to the back. Order stays standing →
  floor.
- Warm-ups use flowing moves first; full routines and cool-downs use holds. Optional
  Strengthen block at the end (automatic for Desk and hypermobility) and a minute of foam
  rolling at the start of warm-ups and cool-downs if the user has a roller.
- Safety filters: areas to avoid, no floor, no kneeling, no wall, no roller, pregnancy (no lying,
  easier only), osteoporosis (no spinal flexion or twisting, no rolling on the spine),
  hypermobility (easier only). Notes explain anything left out.

**Setup and settings**
- First run: 6 pages (goal + 65+, weekly goals (Off / Secondary / Primary per area, dose choice
  with explanations, live weekly total), limits and equipment incl. foam roller and
  Strengthen switch, health conditions with the doctor-advice dialog, routine length, schedule:
  if-then cue, days a week, daily reminder).
- Afterwards, Settings → **Goal, focus and limits** (highlighted card) opens a menu of the six
  sections with summaries.
- Settings also has light/dark, **colours** (Burnt fall default, Spring pastels, Winter calm,
  Summer energy, Wallpaper; D-038), still figures, voice/chimes/vibration switches,
  backup / restore / **Delete my data**, Sources & credits, and Pose Studio.

**Player**
- Keeps running with the screen off or the app in the background (D-037): the timer lives in
  `run/RunEngine.kt` (real clock time) and `run/RunSession.kt`, kept alive by `run/RunService.kt`
  (foreground service, "media playback"). Its notification shows the stretch, a live countdown,
  Pause/Resume and Skip; tapping it returns to the player. Swiping the app away stops the run and
  Today offers Resume. The notification only shows if notifications are allowed (Android 13+);
  the run works either way.
- Hands-free: pre-recorded Kokoro **af_heart** voice clips (D-026), 3-2-1 ticks and chimes,
  vibration, keep-screen-on. Setup time depends on the move (5 / 10 / 15 s) with "I'm ready";
  "+15 s"; skip and back; End saves an "ended early" session; checkpoint and resume after the
  app is killed.
- 3D figure with Side / Angled / Front / Above views (view chip), floor, mat, shadows and black
  outlines (D-034, D-035); hands bend at the wrist when a pose sets a wrist angle (D-040). Rolling keeps hands or feet planted with two-bone IK.

**Library (72 moves, 20 muscles in 7 areas)**
- 51 holds, 11 flowing moves, 7 strengthen holds and 3 foam-rolling moves; easier/harder pairs
  with "Other versions" links.
- Search where every word must match and everyday words are understood ("easy hamstring",
  "roller calves", "twist"), plus filters for type, area, muscle, position, equipment, level and
  "Fits my limits"; results easiest first.

**Progress**
- Week streak, **body view** (front and back figures, a bar per muscle per side filling toward
  this week's goal; colour = primary / secondary / no goal; tap a muscle for its minutes;
  `ui/BodyMap.kt`), range-of-motion card (picture-based check-ins: toe reach, overhead reach,
  ankle lunge, straight-leg raise; "+N steps since…"; tap one check to update just that one),
  and session history.

**Reminders**: daily, "around" the chosen time (one-shot alarm with a 10-minute window, re-armed
daily and on every setting change; the notification permission is asked only when it's turned
on). The app also re-arms reminders at launch, after Android restarts, and after app updates
(D-043).

**Data**: on the device only (Room v5 + small settings file). Versioned backup file with
validated restore, Delete my data, no internet permission, Android auto-backup off.

**Release build**: shrunk (4.2 MB APK); signing reads the git-ignored `keystore.properties`;
`staging` build = shrunk + debug-signed, installed as a separate app for testing.

## Added 2026-11-19 (later): owner round D-044 — seen on the emulator

- **Player:** 15 s to get into position (10 s to switch sides) while the figure shows the new
  stretch once; "Starting in 3-2-1" with spoken numbers, then "Begin. Hold for N seconds."
  Nothing is announced during a hold.
- **Today:** routine type remembered; **Hold each stretch 30 / 45 / 60 s** (warm-ups 30 s);
  **Include: Kneeling / Floor / Foam roller / Strengthen** (replaces Setup's limits page; no
  wall question). Routine length follows the weekly goals, capped at 15 min.
- **Weekly goals:** 5 / 7 / 10 / 15 min, new users start on 7.
- **Setup:** three sections — Goal and weekly goals; Health and limits (65+, avoid,
  conditions); Days and reminders (1–3 reminders, each with its own routine).

## Added 2026-11-20: D-045 — weekly goals sized to real life

- No areas picked = the weekly goal for 8 commonly stiff muscles (neck, chest, upper and lower
  back, hip flexors, glutes, hamstrings, calves); smaller muscles (arms, core, inner/outer/deep
  hip, shins) aim for half. Default plan fell from ~137 to 60 min of holding a week.
- Seen on the emulator: Setup summary and weekly goals page.
- D-046: new users default to 5 days a week (needs ~16 min/day; a 15-min routine reaches
  ~11 of 12 goal minutes). Moves that stretch both sides at once are preferred.

## Added 2026-11-19: owner round D-043 (seen on the emulator during D-044 only in part)

Owner's order: moves (min 3 per muscle) → body view → last two checks → engine work; plus
approval for `RECEIVE_BOOT_COMPLETED`. All four are built, tested and committed:

- **5 new moves** (Not reviewed in `docs/REVIEW_LOG.md`, new voice clips): Hands-behind-head
  chest stretch, Eagle arms (level 2), Wall triceps, Towel triceps (level 2), Arm circles (the
  first move that loops through several positions). Chest, shoulders and triceps now have three
  main moves each; a test keeps it that way for every muscle.
- **Body view:** tap a muscle → **Stretch this now** (up to three stretches for it, your limits
  respected). **Figure / List** switch (list starts on with TalkBack or very large text).
  **This week / Last week** switch.
- **Motion checks:** **Back-scratch reach** (seen from behind) and **Neck turn** (a small nose
  shows the turn).
- **Figure and engine:** head turn and a Back view (also in the view chip); flowing moves can loop
  through several positions (circles); **thread the needle** now has a hand flat on the floor and
  the threading arm resting on the floor (still "Changes requested" until you look).
- **Reminders** come back by themselves after a phone restart or app update.

Checks: 89 JVM tests pass, debug build and lint fine. **Not seen on the emulator**: it shut down
during this session and the only one running belonged to CLEAN Sensors, so it was left alone.

## Added 2026-11-14: moves for the five empty muscles (PLAN §8.2)

14 new moves, all `Not reviewed` in `docs/REVIEW_LOG.md`, each with poses checked in every view
with `tools/pose-preview` and new af_heart voice clips (44 new clips; no existing clip changed):

| Muscle | New moves (key) |
|---|---|
| Shins & ankles | Standing shin stretch (`standing_shin`), Kneeling shin stretch (`kneeling_shin`, level 2), Ankle pumps (`ankle_pumps`, flowing) |
| Biceps | Wall biceps stretch (`wall_biceps`), Standing biceps stretch (`standing_biceps`), Seated biceps stretch (`seated_biceps`, level 2) |
| Outer hip | Standing outer-hip stretch (`standing_outer_hip`), Seated outer-hip stretch (`seated_outer_hip`), Side leg swings (`side_leg_swings`, flowing) |
| Deep hip rotators | Seated figure-four stretch (`seated_figure_four`), Pigeon stretch (`pigeon`, level 2), Knee to opposite shoulder (`knee_to_opposite_shoulder`) |
| Side body | Seated side bend (`seated_side_bend`), Standing side reaches (`side_reaches`, flowing) |

- **Standing side bend** now counts for Side body as well as Lats (owner: "Yes, main = both").
  Nothing else about it changed.
- New Easier/Harder links: standing shin → kneeling shin, standing biceps → seated biceps,
  lying figure-four → pigeon. Search also understands foot/feet, itb, tfl, abductor, waist, "figure 4".
- `GeneratorTest` used to assert that shins had no moves; it now expects a normal target.
- Checks run after every muscle (84 JVM tests) and again on `main` after merging the D-042 work
  (85 JVM tests; lint 0 errors, 0 warnings, 2 style hints in BodyMap.kt and TodayScreen.kt): all pass,
  `assembleDebug` builds, `lintDebug` reports no issues. Not run: the emulator (nothing in this
  work touches the database or screens), so the new moves have **not** been seen in the app itself.
- Chest, shoulders and triceps were filled on 2026-11-19 (D-043).

## Verified vs not

- **Verified:** JVM tests for generator, safety rules, weekly dose, library filter and search,
  backup, history/streaks, ROM trends, IK pins, joint ranges, 3D solver, voice-clip coverage;
  emulator walk-throughs of most screens; the shrunk staging build (setup, 3D player, history,
  delete); reminder delivery on the emulator; voice quality and setup times on the owner's phone.
- **Verified 2026-11-13 (API 37 emulator):** screen locked + forced Doze for 70 s mid-routine:
  holds recorded at full length and steps advanced on time; voice clips played; notification
  countdown, Pause (timer stops, wake lock released), Resume, tap-to-return, End (saved, service
  and wake lock gone), finish screen, rotating mid-run (same run continues).
- **Still to see on the emulator (agent) and phone (owner):** everything from 2026-11-19 (D-043):
  the five new moves and their clips, Stretch this now, list mode, last week, the two new checks,
  the Back view, thread the needle's new pose, and a reminder after a restart.
- **Still to see on the owner's phone:** a real routine with the phone locked (voice through the
  speaker, battery), Generator v2 suggestions day to day, library search/filters, Tender spot,
  the setup section menu, round-5 moves in motion, TalkBack and the largest font size, and the
  14 new moves from 2026-11-14 (in motion, and how their voice clips sound).

## Owner actions

1. Create the Play **upload key** (Android Studio → Build → Generate Signed Bundle/APK → Create
   new), fill `keystore.properties`, and back the key up safely.
2. **Final review of health conditions** and their limits against a current clinical source
   before release (D-031). This blocks release.
3. Review wording: the 12 round-5 cue sets and the level-2 choices (seated twist, side lunge,
   wide-leg), strength and rolling cautions, and ROM check levels.
4. Review the 14 new moves from 2026-11-14 and the 5 from 2026-11-19 in the app (pose, motion,
   cues, voice clips), plus thread the needle's new pose, and say which are approved; they're
   listed above and in `docs/REVIEW_LOG.md`.
5. Review the drafts in `docs/PLAY_RELEASE.md` (privacy policy, Data safety, health declaration,
   store text) and add a contact address.

## Next (recommended order)

Owner said 2026-11-19: they're using the app and will give feedback when ready.

**The full plan is `docs/PLAN.md` §8.** Short version:

1. **Owner review:** the commonly stiff list and which muscles count as smaller (D-045).
2. Agent: emulator walk-through of the D-043 body view, motion checks and new moves (the D-044
   pass covered the player, Today, Setup and reminders).
2. Owner feedback round from using the app; owner reviews of the new moves (see Owner actions).
3. Goals tuning (PLAN §8.7): "goal met" moment (built 2026-12-05, needs an emulator look),
   optional foam-rolling toggle (not decided).
4. Sequence flows in PLAN §8 "Sequence flows: proposal": the owner approved A–E on 2026-12-12.
   A–C are built. D–E and automatic reversal are separate missions.
5. Before release (§8.8): clinical review of health conditions (blocks release), screenshots and
   store graphics, content rating, foreground-service declaration, `bundleRelease` with the upload key.

## Working on this project (practical notes)

- Build, test and lint: `$env:JAVA_HOME = 'C:\Program Files\Android\Android Studio\jbr'` then
  `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug`.
- Database-upgrade tests (emulator running, D-041):
  `.\gradlew.bat :app:connectedDebugAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true`.
  **Always pass that flag**: without it Gradle uninstalls the app afterwards, which deletes its data.
  A database change needs a new schema version and a test case in `MigrationTest`.
- **Memory:** this PC has 16 GB. Run `.\gradlew.bat --stop` after building (idle Gradle daemons
  hold ~5 GB) and run one emulator at a time. Never test on the owner's phone (AGENTS.md).
- Poses without an emulator: `tools/pose-preview/build-and-run.ps1` renders every keyframe from
  all four views using the app's own drawing code.
- Voice clips: `tools/voice/generate.py` with the Kokoro setup in
  `C:\Users\Kayli\Desktop\CLEAN Development\kokoro` (steps in ADDING_STRETCHES.md §6).
- A new git worktree has no `local.properties` (it's git-ignored), so Gradle can't find the
  Android SDK. Copy it from the main folder first.
- Parallel sessions: use git worktrees; the only file that tends to conflict is this one.
  Merge into `main`, run the full checks, then push.
