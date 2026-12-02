# ComApp for Galaxy Watch (Wear OS)

A small watch version of ComApp for the user's Galaxy Watch7: server status as a light ring
around the round screen, Ping to the server, the Power commands, the network device list and a
Power tile. Requested in chat on 2026-11-28, decisions settled 2026-12-02.
Ticket: none yet (requested in chat).

Status: **approved 2026-12-02.** Branch `wear-app` (from `public-release`), one PR.
Watch app version: 1.0.0 (separate from the phone app's 2.x line).

## What exists today (research)

- Everything the watch needs is already in Firebase; **no agent change and no rules change**:
  - `users/{uid}/devices/{id}`: paired computers (name, platform, capabilities).
  - `data/{id}/commands`: `PING`, `SLEEP`, `RESTART`, `SHUTDOWN`, `CAFFEINATE`, `SCAN`, built by
    `PingProtocol` (`sleepCommand()`, `caffeinateCommand(on)`, ...).
  - `data/{id}/power/latest`: rewritten by the agent every 60 s (`POWER_REPORT_SECONDS`) with a
    server `reportedAt`; also carries `caffeinate: Boolean`.
  - `data/{id}/network/latest` (`scannedAt`, `devices`) and `data/{id}/network/aliases`
    (MAC -> name, the names given with a long press on the phone).
- Rules allow any **non-anonymous** sign-in whose `uid` owns the device. A watch signed in with
  the same Google account gets the same `uid`, so it sees every computer the phone paired.
- There is **no "server online" field**. The phone's light is Firebase connection plus command
  status (`CommandLightRules`). The watch derives "server online" from the age of
  `power/latest/reportedAt`.
- `data/{id}/phone` is the phone app's presence (shown in the server app's window). **The watch
  must never write it**, or closing the watch app would mark the phone offline.
- Strings come from `tools/strings/*.py` (EN/TR/NL) through `tools/build_strings.py`; the watch's
  come from `tools/strings/wear/*.py` into `wear/src/main/res` (same generator, same `--check`).
- CI (`android-build.yml`) runs `testDebugUnitTest assembleDebug` for every module.

## Phases

### Phase 0: Sign-in probe (highest risk first)
Verified when: on the real Watch7 the user signs in with Google and the watch lists the names of
the computers paired on the phone.
Files: `settings.gradle.kts`, `wear/` (new module), `gradle/libs.versions.toml`.

#### Step 0.1: Minimal `wear` module that signs in and lists computers (Size: M)
- Acceptance criteria: `:wear` builds with applicationId `com.ferhatsanli.comapp` and the same
  `google-services.json`; Google sign-in through Credential Manager on the watch; after sign-in
  the screen shows the paired computers' names from `users/{uid}/devices`.
- Verification command: `./gradlew :wear:assembleDebug`, then the user installs it on the watch
  the same way as the phone app and reports what the screen shows.
- Files likely touched: `settings.gradle.kts`, `wear/build.gradle.kts`, `wear/src/main/**`.
- Test seams: on device only (sign-in cannot be unit tested).
- Blocked by: none.
- **If sign-in fails on the watch:** stop and bring the error back; the fallback (phone hands the
  sign-in to the watch through the Data Layer API) is a new decision, not built silently.

### Phase 1: Shared code
Verified when: phone app and watch both compile against `:shared`; existing phone unit tests and
new shared tests pass.
Files: `shared/` (new module), `app/**` imports of `PingProtocol`.

#### Step 1.1: `:shared` module with the command builders and status rules (Size: S)
- Acceptance criteria: `PingProtocol` moves to `:shared` (phone behavior unchanged); new pure
  Kotlin `ServerStatus` rules: ONLINE when Firebase is connected and `reportedAt` is under 3
  minutes old (server time via `.info/serverTimeOffset`), BUSY while connecting or a command is
  PENDING/PROCESSING, OFFLINE otherwise; one `sendCommand(...)` entry point that later
  AppFunctions can call too.
- Verification command: `./gradlew testDebugUnitTest`
- Files likely touched: `shared/**`, `app/src/main/java/.../PingProtocol.kt` (moved), imports.
- Test seams: unit tests on `ServerStatus` (fresh, stale, disconnected, pending).
- Blocked by: 0.1

### Phase 2: Main screen
Verified when: on the watch the ring follows the real server state and every Power command
reaches the server.
Files: `wear/src/main/**`, `tools/strings/wear.py` (new).

#### Step 2.1: Status ring (Size: S)
- Acceptance criteria: thin, glowing ring at the screen edge; slow heartbeat pulse in green (same green as the phone's SUCCESS light) when
  ONLINE, same pulse in orange when BUSY, solid red when OFFLINE; in ambient (always-on) mode a
  dim solid ring, no animation; the ring shows the default server.
- Verification command: `./gradlew :wear:testDebugUnitTest :wear:assembleDebug`
- Test seams: `ServerStatus` -> ring color/animation mapping (unit test); look checked on device.
- Blocked by: 1.1

#### Step 2.2: Ping and Power (Size: M)
- Acceptance criteria: default server's name on top; Ping sends `PING` and shows the result in
  ms; Power: Sleep, Restart, Shutdown, Caffeinate on/off; Restart and Shutdown ask for
  confirmation first, Sleep and Caffeinate don't; Caffeinate switch reflects
  `power/latest/caffeinate`; buttons disabled while a command is pending; hidden when the
  computer's capabilities say it is not supported.
- Verification command: `./gradlew :wear:testDebugUnitTest :wear:assembleDebug`
- Test seams: command maps from `:shared` (unit test); end to end on watch + Mac.
- Blocked by: 2.1

### Phase 3: Network screen
Verified when: the list on the watch matches the phone's list for the same scan.

#### Step 3.1: Network list (Size: S)
- Acceptance criteria: screen titled "Network"; one row per device from `network/latest`; the
  alias from `network/aliases` if there is one, otherwise only the IP address; read only (no
  copy, no rename, no ping per device); a Scan button at the bottom sends `SCAN`.
- Verification command: `./gradlew :wear:testDebugUnitTest :wear:assembleDebug`
- Test seams: row label rule (alias or IP) unit test.
- Blocked by: 2.2

### Phase 4: Settings
#### Step 4.1: Default server, version, sign out (Size: S)
- Acceptance criteria: pick the default server from the paired computers (stored on the watch;
  the first one if none picked); app version shown only here; sign out; language follows the
  watch (EN/TR/NL).
- Verification command: `./gradlew :wear:testDebugUnitTest :wear:assembleDebug` and
  `python3 tools/build_strings.py --check`
- Blocked by: 3.1

### Phase 5: Tile
#### Step 5.1: Power tile (Size: M)
- Acceptance criteria: default server's name and a status dot; Sleep and Caffeinate buttons;
  no Restart/Shutdown; tapping elsewhere opens the app.
- Verification command: `./gradlew :wear:assembleDebug`, then checked on the watch.
- Blocked by: 4.1

### Phase 6: Close
#### Step 6.1: CI and docs (Size: XS)
- Acceptance criteria: CI builds `:wear` and `:shared`; `docs/data-model.md` notes that the watch
  is a read and command client that never writes presence; this plan moves to `plans/archive/`.
- Blocked by: 5.1

## Decision log
| Decision | Chosen option | Why |
| --- | --- | --- |
| Watch OS | Wear OS (Galaxy Watch7), Kotlin + Compose for Wear OS | user's watch; same stack as the phone |
| Where the code lives | `wear` + `shared` modules in this repo | shared command shapes, one place to change |
| Connection | watch talks to Firebase itself, signs in with the same Google account | no rules change, works without the phone nearby |
| Server online | `power/latest/reportedAt` younger than 3 min | no presence field exists; agent reports every 60 s |
| Play Store | not in v1, installed by hand | Wear review must not delay the phone app's v1 |
| Watch sign-in | try `GetSignInWithGoogleOption`; if Samsung's Credential Manager still crashes, hand the sign-in over from the phone through the Data Layer (task 0002) | `GetGoogleIdOption` crashes Samsung's system picker on the Watch7 (2026-12-02) |
| Ring colors | green ONLINE, orange BUSY, red OFFLINE | user's choice, green matches the phone's SUCCESS light |
| Design | standard Wear OS (Material) look, ComApp only in the ring | user's choice; may change after screenshots |
| Version | watch app has its own versionName from 1.0.0, shown only in Settings; versionCode starts at 100001 | same package as the phone, so codes must never collide on Play later |
| Branch | `wear-app` from `public-release`, one PR | user's choice |

## Not yet specified
- After v1: Gemini voice commands through AppFunctions (1.0.0 stable since 2026-11-18). Open:
  can Gemini on the watch reach a function in the phone app, and is the Gemini side open to
  third-party apps yet? Researched when this is picked up.
- Fog: a custom watch design after the user sends Samsung screenshots.

## Always / Never
- Always: bump the watch versionCode/versionName with every change; texts through
  `tools/strings`; check compile errors before saying a change is ready.
- Never: write `data/{id}/phone` or any setting from the watch; timed Sleep or "sleep until
  morning"; Speak, Downloads, Apps, System update; ping to network devices; copying IP/MAC;
  pairing from the watch; Tizen.

## Progress
| Phase | Status |
| --- | --- |
| 0 Sign-in probe | 1.0.1: `GetGoogleIdOption` crashed Samsung's Credential Manager on the Watch7. 1.0.2: `GetSignInWithGoogleOption` gave TYPE_NO_CREDENTIAL (task 0002 tester round 1). Task 0002 round 2: watch 1.0.3 (100004) signs in through the phone (approach B, Wearable Data Layer, `WatchSignInProtocol`); phone 2.18.0 confirms and sends a fresh Google ID token; DONE: verified on the Watch7 and S25 on 2026-12-02, the watch signs in through the phone and lists the paired computers. Round 3 (watch 1.0.4, phone 2.18.1, 2026-12-03): the watch resends the request every 3 s, so tapping the watch before opening the phone app works; cancel, 60 s no answer and phone not connected verified on the devices |
| 1 Shared code | done in task 0002 (phone 2.17.1, then 2.18.0): `:shared` with `PingProtocol` (phone texts moved to `PingTexts`), `ServerStatusRules`, `CommandSender.sendCommand(...)`, `WatchSignInProtocol`; unit tests green; DONE: phone Ping/Sleep verified on the S25 on 2026-12-02 |
| 2 Main screen | not started |
| 3 Network | not started |
| 4 Settings | not started |
| 5 Tile | not started |
| 6 Close | not started |
