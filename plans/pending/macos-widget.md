# macOS widget for the ComApp agent
Requested in chat on 2026-12-10. Code lives in comapp-agent; this plan lives here with the others.

Status: **questions asked, waiting for answers and approval.**

## Goal
A ComApp widget in the macOS widget gallery (Notification Center and desktop) that shows what
the agent on this Mac is doing. Built only from standard macOS widget parts: SwiftUI's default
widget background, system fonts, SF Symbols, Label, Gauge, ProgressView, system colors. No
ComApp glass look, no purple, no custom backgrounds or fonts.

## What exists today (research)
- The Mac agent is Python, started by launchd (`com.ferhatsanli.comapp.agent`), either headless
  (`agent.py`) or with the Flet window (`comapp_app.py`). Code in
  `~/Library/Application Support/ComApp/app`. There is no `.app` bundle and no Swift code.
- `agent_status.STATUS` already holds everything a widget needs, in memory: agent state
  (STARTING, UNPAIRED, ONLINE, OFFLINE, STOPPED), listening, the running command, the last
  command (label, status, result, error, time), the last 20 commands, a system update's phase
  and percent, downloads in progress, the phone (online, last seen). Caffeinate and Tailscale
  states come from `caffeinate.py` and `read_tailscale_state()`.
- A widget can't run Python and can't reach Firebase without signing in. It can only be a
  WidgetKit extension (Swift, SwiftUI) inside a signed `.app`, sandboxed, reading files from
  an App Group container that the agent (not sandboxed) can write to.
- WidgetKit decides when a widget redraws. The containing app can ask for a redraw
  (`WidgetCenter.reloadAllTimelines()`); the Python agent can't, so it asks the app to do it.

## Design
- **Data bridge:** the agent writes `widget.json` (a small subset of `STATUS`, plus Caffeinate
  and Tailscale) atomically into the App Group container, only when something shown changed,
  and asks for a redraw at most every 10 s. The file carries `writtenAt`; older than 3 minutes
  means "the agent isn't running" (the agent rewrites it every 60 s while running).
- **Containing app:** `ComApp.app` in `~/Applications`, no Dock icon, no window of its own.
  `ComApp.app --reload-widgets` asks WidgetKit for a redraw and quits. Opened by a click on the
  widget, it brings up the agent window (or starts the agent if it isn't running).
- **Build:** an XcodeGen `project.yml` (no hand-written Xcode project in the repo);
  `install-macos-widget.sh` runs `xcodegen` and `xcodebuild` on the Mac, signs with the Mac's own
  Apple ID team, installs the app. `comapp-server update` rebuilds it when the widget changed.
- **Texts:** English, Turkish, Dutch, following the Mac's language (`Localizable.xcstrings`).

## Phases

### Phase 0: an empty widget in the gallery (risk first)
Verified when: the CEO sees a "ComApp" widget in the Mac's widget gallery and adds it.
Files: `macos-widget/project.yml`, `macos-widget/App/*`, `macos-widget/Widget/*`,
`install-macos-widget.sh`.

#### Step 0.1: Skeleton app and widget (Size: M)
- Acceptance criteria: `install-macos-widget.sh` builds and installs `ComApp.app`; a widget with
  the text "ComApp" appears in the gallery; CI builds it unsigned on a macOS runner.
- Verification command: CI job `macos-widget` (`xcodebuild ... CODE_SIGNING_ALLOWED=NO`), then
  the CEO's screenshot of the gallery
- Test seams: build only
- Blocked by: none

### Phase 1: the data bridge (agent side)
Verified when: unit tests prove what `widget.json` holds, that it is written only on change and
atomically, and that redraws are throttled; CI green.
Files: `widget_bridge.py` (new), `agent.py`, `comapp_app.py`, `install-macos.sh`, tests.

#### Step 1.1: widget.json from STATUS (Size: S)
- Acceptance criteria: fields below only; no pairing code, no ids, no log lines; atomic write
  (temp file and rename); unchanged content is not rewritten except the 60 s heartbeat.
- Verification command: `python3 -m unittest discover -s tests -p test_widget_bridge.py`
- Test seams: `widget_bridge.build(snapshot, extras, now)` and `widget_bridge.Writer(clock, fs, reloader)`
- Blocked by: none

#### Step 1.2: redraw requests (Size: S)
- Acceptance criteria: at most one `ComApp.app --reload-widgets` per 10 s; nothing when the app
  isn't installed; never blocks the agent.
- Verification command: same test file
- Blocked by: 1.1

### Phase 2: the widget views
Verified when: SwiftUI previews and a snapshot unit test render small, medium and large from
fixture JSON (agent running, idle, command running, update running, agent not running), and the
CEO checks them on the desktop.
Files: `macos-widget/Widget/*.swift`, `macos-widget/Shared/WidgetData.swift`,
`Localizable.xcstrings`, `macos-widget/Tests/*`.

#### Step 2.1: decode widget.json (Size: S)
- Acceptance criteria: decodes every fixture; missing or old file gives "not running"; unknown
  fields are ignored.
- Verification command: CI `xcodebuild test` (WidgetDataTests)
- Blocked by: 0.1, 1.1

#### Step 2.2: small, medium, large (Size: M)
- Acceptance criteria: content per size as answered below; only standard components and system
  colors; every text in EN, TR, NL.
- Verification command: CI build; previews; CEO on the desktop
- Blocked by: 2.1

### Phase 3: install and update
Verified when: a fresh `install-macos.sh` offers the widget, `comapp-server update` rebuilds it
when it changed, cleanup removes `ComApp.app`.
Files: `install-macos.sh`, `self_update.py`, `comapp-macos-update.sh`, `README.md`.
- Blocked by: 2.2

## Proposed widget.json
```json
{
  "writtenAt": 1765370000,
  "agentVersion": "2.20.0",
  "agent": "ONLINE",
  "computerName": "Ferhat-MacBook",
  "phone": {"online": true, "lastSeen": 1765369990},
  "current": {"label": "Speak", "since": 1765369995},
  "lastCommand": {"label": "System info", "status": "SUCCESS", "at": 1765369980},
  "recent": [{"label": "Ping", "status": "SUCCESS", "at": 1765369900}],
  "update": {"phase": "Downloading", "percent": 42},
  "downloads": 1,
  "caffeinate": {"on": true, "until": 1765373600},
  "tailscale": "RUNNING"
}
```

## Decision log
| Decision | Chosen option | Why |
| --- | --- | --- |
| Look | Standard macOS widget parts only | Asked by the CEO |
| Data source | Local file from the agent, not Firebase | A widget can't sign in to Firebase; the agent already has the data |
| Project file | XcodeGen `project.yml` | A hand-written `project.pbxproj` breaks easily and can't be checked from Linux |

## Not yet specified
- The answers to the questions in chat (2026-12-10): content per size, interactive or not, what a
  click does, signing, XcodeGen, macOS version, which computers it shows.
- Phase 4 (only if buttons are chosen): how a widget button reaches the agent; fog until then.

## Always / Never
- Always: standard SwiftUI widget components, SF Symbols, system colors; EN/TR/NL; the agent
  keeps working without the widget.
- Never: ComApp's glass colors or custom backgrounds in the widget; the pairing code, ids or log
  lines in widget.json; Firebase credentials in the widget.

## Progress
| Phase | Status |
| --- | --- |
| 0 empty widget | not started |
| 1 data bridge | not started |
| 2 views | not started |
| 3 install | not started |
