# ADB wireless connect (Developer Mode)

A card in Commands, shown only in Developer Mode, that makes the server computer connect to
this phone over wireless debugging: `adb pair <phone-ip>:<pair-port> <code>` (when pairing
fields are filled), then `adb connect <phone-ip>:<connect-port>`. The phone's IP is filled in
by the app. Requested in chat on 2026-12-02.

Status: **shipped 2026-12-02.** Versions: app 2.15.0, agent 2.12.0.

## What exists today (research)

- Commands category cards: SPEAK, MEDIA, APPS, SYSTEM_UPDATE (`CardId`, capability-gated
  through `device.supports(...)`, reorderable). Developer Mode (`developerMode`) already hides
  the Console tab and two cards; this card follows the same gate.
- Commands go phone -> Firebase -> agent with a fixed shape per action enforced by
  `tools/build_rules.py` (rules tests in `tests/firebase-rules.test.mjs`); results and error
  codes are enum-checked. Agents report capabilities in `platform_support.capabilities()`.
- The agent never runs a shell: every command is an argv list (`subprocess.run`).
- On Linux the agent runs as the `comapp-agent` account (install-linux.sh); it can't read your
  home folder, so it can't use an SDK under `~/Android/Sdk`.

## Phases

### Phase 1: agent (Python)
Verified when: unit tests prove the adb lookup, the argv built for pair and connect, input
checks, and how adb's output maps to results and errors; CI green on Linux and macOS.
Files: `adb.py` (new), `agent.py`, `platform_support.py`, `window_texts.py`, tests.

#### Step 1.1: Find adb (Size: S)
- Acceptance criteria: order `$ANDROID_HOME/platform-tools/adb`, `$ANDROID_SDK_ROOT/...`,
  `~/Library/Android/sdk/platform-tools/adb` (macOS) or `~/Android/Sdk/platform-tools/adb`
  (Linux), then `adb` on PATH (plus `/opt/homebrew/bin`, `/usr/local/bin` on macOS, since
  launchd's PATH is short); capability `adb` is true only when one is found and executable.
- Verification command: `python3 -m unittest discover -s tests -p test_adb.py`
- Test seams: `adb.find(environ, home, system, which, isfile)`
- Blocked by: none

#### Step 1.2: ADB_CONNECT command (Size: S)
- Acceptance criteria: argv `[adb, "pair", "ip:port", code]` then `[adb, "connect", "ip:port"]`,
  pair skipped when no pair fields; each with a 30 s timeout and no shell; success only when
  adb's output says so ("Successfully paired", "connected to" / "already connected to"),
  since adb exits 0 on some failures.
- Result `ADB_CONNECTED`; errors `ADB_PAIR_FAILED`, `ADB_CONNECT_FAILED`, `NOT_SUPPORTED`
  (no adb), `BAD_INPUT`; field `detail` = adb's last output line (max 200 characters).
- Verification command: `python3 -m unittest discover -s tests` (process_one with a fake
  runner)
- Blocked by: 1.1

### Phase 2: rules
Verified when: the rules tests accept exactly the command shape and its outcomes.
Files: `tools/build_rules.py`, `tests/firebase-rules.test.mjs`, the agent's emulator copy.

#### Step 2.1: ADB_CONNECT shape (Size: S)
- Acceptance criteria: `host` an IPv4 address; `connectPort` an integer 1..65535; `pairPort`
  (1..65535) and `pairCode` (exactly 6 digits) both present or both absent; nothing else;
  the agent may add `detail` (string, max 200) only on ADB_CONNECT's completion.
- Verification command: CI "Firebase Rules tests"
- Blocked by: none

### Phase 3: the card (Android)
Verified when: Robolectric UI tests prove the card's states and the command it sends, in
English, Turkish and Dutch; CI green.
Files: `MainActivity.kt` (new `CardId.ADB`), `AdbCard.kt` (new), `PingProtocol.kt`,
`tools/strings/main.py`, tests.

#### Step 3.1: Phone IP and command builder (Size: S)
- Acceptance criteria: the phone's Wi-Fi IPv4 address from ConnectivityManager (active
  network with TRANSPORT_WIFI); none when not on Wi-Fi; `PingProtocol.adbConnectCommand`
  builds exactly the rules' shape.
- Test seams: pure function from LinkProperties-like input; builder unit test
- Blocked by: 2.1

#### Step 3.2: AdbCard (Size: M)
- Acceptance criteria: fields pair port, pair code, connect port (numeric keyboards) and a
  Connect button; the phone IP shown read-only; Connect disabled until connect port is
  valid and pair fields are both empty or both valid; card disabled with a reason when the
  server has no adb or the phone is not on Wi-Fi; the outcome and adb's `detail` shown.
- Only visible in Developer Mode; placed in Commands.
- Test seams: `AdbCard(model)` composable (Robolectric), tr and nl qualifiers
- Blocked by: 3.1, 1.2

## Decision log
| Decision | Chosen option | Why |
| --- | --- | --- |
| Pair fields empty | Connect only | Pairing is needed once per phone and server; later only the connect port changes |
| Which adb | Android SDK's first, then PATH | Two adb versions kill each other's server; Android Studio uses the SDK's |
| adb's output | Shown on the card (`detail`, 200 chars) | Developer Mode only; the reason of a failure is right there |
| Disconnect button | Not now | Turning off Wireless debugging on the phone ends it |
| Phone address | Wi-Fi IPv4, read by the app; a "Custom IP" switch lets you type one (Tailscale) | Asked 2026-12-02: Tailscale must work too |
| Linux | Root-owned helper `comapp-adb` runs adb as the admin (INSTALLED_BY), arguments checked | Public release: the comapp-agent account can't read the admin's SDK or use their keys; the phone must show up in the admin's own `adb devices` |
| Setup hash | Covers install-linux.sh and the root helpers | A changed helper now also makes Update server app say "run comapp-server update" |
| Card texts | English only | Developer Mode only; the standing rule keeps developer items in English |
| Older server app | Card says "update the server app" when no `adb` capability is reported | An old agent ignores ADB_CONNECT, which would leave the command pending |

## Not yet specified
- Nothing open.

## Always / Never
- Always: argv lists, input checked on the phone, in the rules and in the agent; texts in
  EN/TR/NL; logs and adb's output in English.
- Never: a shell command built from user input; the pairing code in a log line; adb
  disconnect, install or shell commands from the phone in this plan.

## Known limits
- adb's server runs under the agent's service on both systems; restarting the agent may end it,
  and the phone then needs Connect again.
- On Linux the helper looks only in `~/Android/Sdk` and `/usr/bin`, `/usr/local/bin`; an SDK
  elsewhere isn't found.

## Progress
| Phase | Status |
| --- | --- |
| 1 agent | done (comapp-agent f68f7f3) |
| 2 rules | done |
| 3 card | done |

## Execution record
- comapp-agent f68f7f3 + 8a8d066: `adb.py`, `comapp-adb.sh` (Linux root helper), ADB_CONNECT in
  `agent.py`, capability `adb`, installer and cleanup entries, setup hash over the root helpers.
  CI run 46922716501 green: unit tests (3.10, 3.13), real Mac, emulator end to end, Linux install
  round trip (helper check, pair and connect as the admin with a stand-in adb, 13 bad inputs refused).
- comapp-av c1f2e4b + b891bb4: Rules and their emulator tests, `AdbConnect.kt`, `AdbCard.kt`,
  `CardOrder.moveShown`, Developer Mode filtering in both orientations. CI: Rules tests green
  (46920688056), Android build and unit tests green (46921573881).
- Deviations: Custom IP switch added (asked at approval); card texts English only (Developer
  Mode rule); Linux helper instead of the plain PATH adb (asked at approval).
- First CI round caught: a trailing newline accepted by `$` in the agent's regexes (fixed with
  `\Z`), the card taller than the test screen (taps missed), shellcheck SC2066.
- Not tested on a real phone yet: the Wi-Fi address callback and a real adb pairing.
