# 0002: Watch sign-in that works on the Watch7, and Phase 1 (shared module)
Status: WAITING_CEO
Branch: wear-app
Plan: plans/pending/wear-app.md, Step 0.1 and Step 1.1 (replaces task 0001)
Goal: the CEO signs in on the Watch7 and sees his paired computers, and phone and watch share the
`:shared` module.

Done when:
- On the Watch7 the CEO signs in and the paired computers' names are listed.
- Step 1.1 acceptance criteria hold (`:shared` with PingProtocol, phone behavior unchanged,
  `ServerStatus` ONLINE / BUSY / OFFLINE with unit tests for fresh, stale, disconnected, pending,
  one `sendCommand(...)` entry point).
- `./gradlew testDebugUnitTest assembleDebug` green for every module; strings check green.
- Phone and watch versions bumped; plan Progress table updated for Phase 0 and Phase 1.

## Sign-in: approach A first, B if A fails on the watch

Known: with `GetGoogleIdOption`, tapping "Continue" crashes Samsung's system Credential Manager
(`SecSignInWithProviderScreen.kt:75`, ActivityNotFoundException, null PendingIntent).

A (round 1): switch the watch to `GetSignInWithGoogleOption` (same server client id), nothing else.

B (only if the tester reports A still fails on the watch): sign-in handed over from the phone,
through the Wearable Data Layer. Remove the Credential Manager sign-in from the watch.
- Both apps add `com.google.android.gms:play-services-wearable`. They share the package and signing
  key, so the Data Layer connects them.
- Phone declares capability `comapp_phone` (`res/values/wear.xml`).
- Watch: button "Sign in with phone" sends message `/comapp/signin/request` to the nodes with
  `comapp_phone`; shows "Open ComApp on your phone" and a spinner; after 60 s without an answer,
  shows "No answer from the phone. Open ComApp on the phone and try again." No phone node:
  "Phone not connected".
- Phone: while `MainActivity` is open and signed in with Google, it listens for that message and
  shows a confirm dialog ("Sign in on your watch with <account email>?", Cancel / Sign in). On
  Sign in it gets a fresh Google ID token with Credential Manager (`GetGoogleIdOption`,
  `setFilterByAuthorizedAccounts(true)`, `setAutoSelectEnabled(true)`) and sends it back with
  `/comapp/signin/token` to the requesting node only. Cancel sends `/comapp/signin/cancel`.
- Watch: `signInWithCredential(GoogleAuthProvider.getCredential(token, null))`; from then on
  Firebase keeps the session on the watch, the phone is no longer needed.
- Never log or store the token anywhere. Unit-test the message paths and the timeout logic.
- New texts in EN/TR/NL (phone in `tools/strings/`, watch in `tools/strings/wear/`).

## Device test

Galaxy Watch7 (SM-L305F) and Samsung S25. CEO checks:
1. Watch: sign-in completes (A: pick the account; B: confirm on the phone).
2. Watch: the paired computers' names are listed.
3. Phone: Ping and Sleep still work after the PingProtocol move.
If check 1 crashes or fails with A, the tester reports FAIL with "go to B" and the crash line; the
Project Manager starts the next round with B. No question to the CEO or Planner for this switch.

Out of scope: Phase 2 and later (ring, Power UI, Network, Settings, Tile). Rules and agent changes.
Sign-in without the phone nearby when approach B is used.
