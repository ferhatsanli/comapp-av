# 0002 developer round 3
Result: PASS
Commit: local only on wear-app (not pushed, per PM)
Cause (VERIFIED on devices):
- The watch sent `/comapp/signin/request` once. A Data Layer message only reaches a listener that is
  registered at that moment, so a request sent while ComApp was not open on the phone was lost, and
  opening the phone app afterwards (as the watch's own "Open ComApp on your phone" text says) showed
  nothing; the watch then hit the 60 s timeout. Reproduced on S25 + Watch7 with adb: tap on the watch
  first, open the phone app 3 s later -> no dialog. Bluetooth off/on itself was not the cause: with
  the phone app open before the watch tap, d passed every time (phone BT and watch BT toggled).
- The tester's phone app log matches: app started 23:28:25 (check d reopen), no "The watch asks to
  sign in" until it went to the background at 23:29:56. The tester's logcat was already overwritten.
- The rule "phone answers only while MainActivity is open and signed in" is kept; the one-shot
  request was the cause, not the rule.
Did:
- Watch resends the same request id every 3 s (`WatchSignInProtocol.RESEND_INTERVAL_MILLIS`) to the
  reachable phone nodes while waiting; the 60 s timeout still counts from the first send. Nodes found
  by a resend are added, so they may answer (`PhoneSignIn.resent`, `PhoneSignIn.nextWakeDelay`).
- Phone shows each request id once: resends of the request on screen or already answered/cancelled
  are ignored and do not reset a busy dialog (`WatchSignIn.isNew`, handled ids kept in the composable).
- No text changes. Versions: phone 2.18.1 (53), watch 1.0.4 (100005).
Checks:
./gradlew testDebugUnitTest assembleDebug --rerun-tasks -> BUILD SUCCESSFUL in 1m 1s
python3 tools/build_strings.py --check -> exit 0 (wear/src/main/res: 13 strings, 0 plurals)
Rules: not changed
Tests: PhoneSignInTest 11 (3 new: resend timing, resend nodes, late resend), WatchSignInTest 5 (1 new:
resent request shown once), all PASSED.
Developer device run (adb taps, builds from this commit installed on both): a Cancel -> watch
"cancelled", no second dialog; b app removed from recents -> 60 s "No answer"; c phone BT off ->
"Phone not connected"; d BT on, watch tap, then phone app opened -> confirm dialog shown once.
Next: tester repeats the round 3 device test a-d with the CEO, in this order for d: tap "Sign in with
phone" on the watch first, then open ComApp on the phone (the dialog must appear within a few
seconds), then Sign in -> watch lists the computers. Also Ping and Sleep on the phone. Both apps are
already installed (2.18.1 / 1.0.4); reinstall only if the build changes.
