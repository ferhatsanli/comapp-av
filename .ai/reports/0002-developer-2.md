# 0002 developer round 2
Result: PASS
Commit: local only on wear-app (not pushed, per PM: the CEO is asked before any push)
Did:
- Approach B: watch signs in through the phone over the Wearable Data Layer. Credential Manager
  and googleid removed from the watch; watch sign-out is Firebase only.
- `:shared` `WatchSignInProtocol`: capability `comapp_phone`, paths `/comapp/signin/request|token|cancel`,
  60 s timeout, request id so late or foreign answers are ignored; token hidden from every toString.
- Watch `PhoneSignIn` state rules (NoPhone, Waiting, 60 s NoAnswer, SigningIn, CancelledOnPhone, Failed)
  and the "Sign in with phone" screen with spinner and texts.
- Phone: `res/values/wear.xml` capability; `WatchSignInHandover` in SignedInScreen listens only while
  MainActivity is started and the user has a google.com provider; dialog "Sign in on your watch with
  <email>?" Cancel / Sign in; fresh token via `GetGoogleIdOption` (authorized accounts, auto-select),
  sent to the requesting node only; Cancel sends `/comapp/signin/cancel`.
- Decisions: if the phone cannot get a token, the dialog stays with an error (retry or Cancel);
  closing the phone's account chooser keeps the dialog without an error. play-services-wearable 19.0.0.
- New texts EN/TR/NL (tools/strings/watch.py, tools/strings/wear/main.py). Versions: phone 2.18.0 (52),
  watch 1.0.3 (100004). Plan Progress updated for Phase 0 and 1.
Checks:
./gradlew testDebugUnitTest assembleDebug --rerun-tasks -> BUILD SUCCESSFUL in 3m 43s
python3 tools/build_strings.py --check -> exit 0
Rules: not changed
Tests: WatchSignInProtocolTest (6), PhoneSignInTest (8), WatchSignInTest (4, Robolectric dialog) all PASSED
Next: tester installs app-debug.apk (2.18.0) on the S25 and wear-debug.apk (1.0.3) on the Watch7 (both
debug builds from this Mac, same signing key, or the Data Layer will not connect). Device test:
1. Phone: ComApp open and signed in. Watch: "Sign in with phone" -> watch shows "Open ComApp on your
   phone", phone shows the confirm dialog with the account email -> Sign in -> watch lists the computers.
2. Also check Cancel on the phone (watch says cancelled) and, with ComApp closed on the phone, the 60 s
   "No answer from the phone" message.
3. Phone: Ping and Sleep still work (PingProtocol move).
Logcat tags: ComAppWear (watch), AppLog "Watch" (phone). No token appears in any log.
