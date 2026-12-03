# 0002 developer round 1
Result: PASS
Commit: see `git log origin/wear-app -1` (this report is in the same commit)
Did:
- Watch sign-in, approach A: `GetSignInWithGoogleOption` (same server client id) replaces `GetGoogleIdOption`; nothing else changed. Watch 1.0.2 (100003).
- New `:shared` Android library (`com.ferhatsanli.comapp.shared`): `PingProtocol` moved there (now public); its three Resources helpers (`describeError`, `tailscaleLabel`, `formatDuration`) stay in the phone as `PingTexts`, since they use phone strings.
- `ServerStatusRules.status(link, reportedAt, serverNow, commandStatus)` -> ONLINE / BUSY / OFFLINE, plus `serverNow(local, offset)`. Decision: DISCONNECTED wins over a PENDING command (a queued write never reaches the agent), CONNECTING is BUSY.
- `CommandSender.sendCommand(store, dataPath, payload, upload, onResult)` with `FirebaseCommandStore`; the phone's `sendCommand` now goes through it (upload first, same id, as before). Phone 2.17.1 (51). Only nuance: on the never-seen "no push id" case the old status line is now cleared too.
- Tests: shared `PingProtocolTest` (7), `ServerStatusTest` (6: fresh, stale, disconnected, connecting, pending), `CommandSenderTest` (5); phone `PingTextsTest` (4, Robolectric). Plan Progress updated for Phase 0 and 1.
Checks:
./gradlew testDebugUnitTest assembleDebug -> BUILD SUCCESSFUL in 5m 25s
python3 tools/build_strings.py --check -> wear/src/main/res: 10 strings, 0 plurals (exit 0)
python3 tools/build_rules.py --check -> exit 0 (rules not changed)
Next: tester installs `wear/build/outputs/apk/debug/wear-debug.apk` on the Watch7 (SM-L305F) and
`app/build/outputs/apk/debug/app-debug.apk` on the S25. CEO checks: 1) watch sign-in completes
(pick the account), 2) watch lists the paired computers' names, 3) phone Ping and Sleep still work.
If 1 crashes or fails: FAIL with "go to B" and the crash line (logcat `SecSignInWithProviderScreen` / `ComAppWear`).
