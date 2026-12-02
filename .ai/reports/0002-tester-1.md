# 0002 tester round 1
Result: FAIL
Go to B: approach A (GetSignInWithGoogleOption) does not sign in on the Watch7.

Checks (step 1): PASS
- Branch wear-app at f3ba180, equals origin. `./gradlew testDebugUnitTest assembleDebug` BUILD SUCCESSFUL.
- `python3 tools/build_strings.py --check` exit 0. Rules not changed.
- Versions bumped: phone 2.17.1 (51), watch 1.0.2 (100003). `:shared` with PingProtocol, ServerStatus, CommandSender and tests present.

Device test: Watch7 SM-L305F (wear-debug.apk), S25 SM-S931B (app-debug.apk), both installed.
1. Watch sign-in: KALDI. CEO saw: "android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL: No credentials available".
   No crash (the old SecSignInWithProviderScreen ActivityNotFoundException did not appear), but sign-in never starts.
   Logcat (/tmp/comapp-0002-logcat.txt), twice:
   E/ComAppWear: Google sign-in could not start: android.credentials.GetCredentialException.TYPE_NO_CREDENTIAL: No credentials available
   Source: wear/src/main/java/com/ferhatsanli/comapp/wear/MainActivity.kt, SignInScreen.signIn() (GetSignInWithGoogleOption path).
2. Computers list: not tested (needs sign-in).
3. Phone Ping and Sleep: not tested (stopped after check 1 failed).

Fix for the developer: implement approach B from the task (phone hand-over via Wearable Data Layer,
capability comapp_phone, /comapp/signin/request|token|cancel, 60 s timeout, EN/TR/NL texts, unit tests for
message paths and timeout), and remove the Credential Manager sign-in from the watch.
After B, checks 2 and 3 must still be run.
