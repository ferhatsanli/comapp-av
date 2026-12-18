# 0006 tester round 1

Result: PASS

## Checks (VERIFIED)
- Commits c62f728 and b65d90d are on fix/pull-refresh-system-info.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug`: BUILD SUCCESSFUL (tasks up to date from the developer run, no failures).
- `python3 tools/build_strings.py --check`: OK (343 strings, 12 plurals).

## Done when
- Shared function: `requestSystemInfo(trigger)` calls `sendCommand(SYSTEM_INFO_ACTION, systemInfoCommand())`; used by the card tap and the swipe. OK.
- `refreshConnection()` moved below `sendCommand()`, still does goOffline/goOnline, delay, wait for connected (8 s). OK.
- No stale vals: decision reads `connected`, `sleepCycle`, `powerSnapshot`, `sending`, `commandStatus` (all `mutableStateOf`) live inside `snapshotFlow`, not `canSend`/`serverAsleep`. OK.
- Wait: `withTimeoutOrNull(8_000)` for first non-Wait decision, timeout becomes Skip; command tracking is untouched (only `sendCommand` changes it). OK.
- Skips (not connected, asleep, no report, report older than 3 min, wait timeout) log one English line via `AppLog.info("System info", ...)`; no toast or error. `refreshing = false` always reached. OK.
- At most one SYSTEM_INFO per swipe (single send in the `when`); `refreshing` guard kept. One `PullToRefreshBox`, so all tabs and orientations. OK.
- Pure decision in `SystemInfoRefresh.kt`; 10 JVM tests cover ready, not connected, asleep, no report, older than 3 min, exactly 3 min sends, future reportedAt, sending/PENDING/PROCESSING wait, SUCCESS/FAILED/CANCELLED/null send. OK.
- Card tap: same branches (`refreshingInfo`, `canSend`, toast). Only the log text gained "(card tap)". OK.
- Version 2.20.1 / 55. OK. `plans/STATUS.md` updated (Now, Done recently, Waiting on Ferhat). OK.
- House rules: no new user texts (no strings change needed), no rules change, diff in MainActivity.kt small, `.idea/` untouched. OK.

## Device test
None (no phone connected, as the task says). CEO check after merge is in STATUS.md.

## Notes
- Five tracked `.pyc` files show modified from the strings check; not part of the change.
- 0004 also uses versionCode 55; the Planner settles that at merge.

## Next
Set the task to DONE and push (Project Manager).
