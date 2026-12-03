# 0001: Watch app, close Phase 0 and build Phase 1
Status: DONE
Superseded by 0002 (Planner decision 2026-12-02).
Was blocked: Step 0.1 sign-in already failed on the Watch7 (watch 1.0.1, 2026-12-02): tapping "Continue"
  in the account picker crashes the system com.android.credentialmanager (Samsung
  SecSignInWithProviderScreen.kt:75, ActivityNotFoundException: No Activity found to handle null),
  the app task is killed, black screen. Planner decides: try GetSignInWithGoogleOption, build the
  Data Layer fallback, or start Step 1.1 while sign-in stays open.
Branch: wear-app
Plan: plans/pending/wear-app.md, Step 0.1 (verify only) and Step 1.1
Goal: the CEO signs in on the Watch7 and sees his computers, and the phone and watch share one
`:shared` module with the command builders and the tested `ServerStatus` rules.
Done when:
- Step 0.1 verified on the watch: Google sign-in works and the paired computers' names are listed.
- Step 1.1 acceptance criteria hold (PingProtocol in `:shared`, phone behavior unchanged,
  `ServerStatus` ONLINE / BUSY / OFFLINE with unit tests for fresh, stale, disconnected, pending,
  one `sendCommand(...)` entry point).
- `./gradlew testDebugUnitTest assembleDebug` green for every module; strings check green.
- Phone and watch versions bumped; plan Progress table updated for Phase 0 and Phase 1.
Device test: Galaxy Watch7 (SM-L305F). The CEO checks: 1) "Sign in with Google" lets him pick his
account and signs in, 2) his paired computers' names appear. Phone app: one quick check that Ping
and Sleep still work after the PingProtocol move (Samsung S25).
Out of scope: Phase 2 and later (ring, Power UI, Network, Settings, Tile). Any agent or rules
change.
Notes: if sign-in fails on the watch, do not build the Data Layer fallback; report BLOCKED with the
error text shown on the watch. Step 0.1 needs no code: the developer builds Step 1.1, the
tester's device test covers both steps.
