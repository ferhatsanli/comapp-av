# 0006: Pull to refresh also refreshes System Info
Status: IN_PROGRESS
Short: Swipe down refreshes System Info
Branch: fix/pull-refresh-system-info
Plan: none
Goal: Every swipe down (pull to refresh) in the phone app, after the Realtime Database reconnects, also sends the same SYSTEM_INFO command as a tap on the System Info card, so the Tailscale switch and the other reported states match the computer.
Done when:
- `refreshConnection()` in `MainActivity.kt` still drops and reopens the connection as today. Once `connected` is true again it sends `PingProtocol.SYSTEM_INFO_ACTION` with `PingProtocol.systemInfoCommand()` through the existing `sendCommand`, exactly like the card tap. One shared function for both, no second way of building or sending it.
- It works on every tab and in portrait and landscape (there is one `PullToRefreshBox`), also when the System Info card is not on screen.
- One swipe sends at most one SYSTEM_INFO; a swipe while `refreshing` is true still does nothing.
- If another command is still being sent, PENDING or PROCESSING after the reconnect, wait for it for at most 8 s inside the same refresh (the pull spinner stays), then send. If it is still not finished, skip. Never replace the tracking of a running command (`commandId`, `commandAction`, `commandStatus`).
- Nothing is sent, and no error or toast is shown, when: the reconnect did not succeed in its 8 s; `serverAsleep` is true; or the last report (`powerSnapshot.reportedAt`) is missing or older than 3 minutes. The agent reports every 60 s, so an older report means it is not running, and a command left PENDING would lock the other buttons. Each skip logs one English line with the reason through `AppLog` (tag "System info"). The pull-to-refresh itself still finishes normally.
- The decision (send, wait or skip with a reason) is a small pure function in its own file, with JVM unit tests: ready sends; not connected, asleep, no report and a report older than 3 minutes skip; exactly 3 minutes old still sends; sending, PENDING and PROCESSING wait; SUCCESS, FAILED, CANCELLED and no earlier command send. A `reportedAt` in the future (clock difference) counts as fresh.
- The card tap behaves as before: its spinner, "refreshing" text and the "can't refresh" toast included. The card's own spinner also shows while the swipe's SYSTEM_INFO runs (it already follows `commandAction`).
- `versionName` 2.20.1, `versionCode` 55 in `app/build.gradle.kts`.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug` and `python3 tools/build_strings.py --check` pass.
- `plans/STATUS.md` updated on this branch (Now, Done recently, Waiting on Ferhat: the phone check in Notes).
Device test: none (no phone is connected to the Mac; the CEO checks after the merge, see Notes)
Out of scope: the agent (comapp-agent) and its 60 s report interval; automatic refreshing without a swipe; Firebase rules (SYSTEM_INFO is already allowed); new user texts; the watch app; tasks 0003, 0004 and 0005; opening a PR or merging; installing on a device.
Notes:
- Symptom from the CEO: after changing Tailscale on the Mac itself, ComApp keeps showing the old state until System Info is refreshed. The Tailscale switch reads `powerSnapshot?.tailscale` from `/power/latest`, which the agent writes every 60 s, after a TAILSCALE command and on SYSTEM_INFO. Pull to refresh today only calls `goOffline()` and `goOnline()`, so it rereads the same old report.
- Watch out for stale values: `canSend` and `serverAsleep` are plain `val`s computed during composition, so a coroutine that suspends in `refreshConnection()` keeps the values from before the reconnect. After each wait, read the state itself (`connected`, `sending`, `commandStatus`, `sleepCycle`, `powerSnapshot`), for example inside `snapshotFlow`.
- `refreshConnection()` is declared above `sendCommand()`; local functions must be declared before use, so move one of them.
- Base: `public-release` (2.20.0). Task 0004 (`feat/queue-switch`, 2.21.0, versionCode 55, not merged) changes the same file, including `canSend` and `sendCommand`. Do not merge or copy it; the Planner settles the version and the conflict when merging 0004. Keep the change in `MainActivity.kt` small for that reason.
- The working tree has untracked `shared/`, `wear/`, `tools/strings/wear/` and a `.pyc` from the watch app work. Leave them alone: never add, delete, move, stash or clean them. Stage files by name, never `git add -A` or `git add .`. If `wear/` or `shared/` disturbs the build, build only `:app:`.
- Local branches `feat/queue-switch`, `ci/rules-deploy` and `wear-app` have commits that are not pushed. Do not touch those branches.
- For the Project Manager, in case `~/.claude/agent-team/playbook/MANAGER.md` cannot be read in this run: set IN_PROGRESS and push; run the `developer` subagent (task path, round number, last tester report path if any), then the `tester` subagent (task path, developer report path, round number); on FAIL start the next round, at most 3; reports go to `.ai/reports/0006-<role>-<round>.md`. Before starting the tester, check with `git log` and `git status` that the developer's work is really committed.
- Pushing to this task's branch is approved: push every commit when it is made with `git push origin fix/pull-refresh-system-info` and check it with `git ls-remote origin fix/pull-refresh-system-info`. Do not wait for a push approval.
- `gh` is not allowed in watcher runs and CI only runs on a PR. Do not wait for either: after a tester PASS set `Status: DONE`, commit and push. If something blocks the work, set `Status: BLOCKED` with one `Blocked:` line and push. Never leave the status at NEW.
- CEO check after the merge and installing the app: turn Tailscale off in the Mac's own app, swipe down in ComApp on any tab; the Tailscale switch must turn off within a few seconds. The same for turning it on. Then swipe down while the computer is off or asleep: the other buttons must not lock.
