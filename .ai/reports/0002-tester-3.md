# 0002 tester round 3
Result: BLOCKED
Commit: 8bfea92 (code under test, local only on wear-app)
Did:
- Pulled wear-app (up to date at 8bfea92). Installed versions verified: phone 2.18.1, watch 1.0.4, same as the gradle files.
- Read the diff 98e556f..HEAD: resend every 3 s, phone shows each request id once, tests added, versions bumped.
- Started phone and watch logcat (/tmp/comapp-0002-phone-logcat.txt, /tmp/comapp-0002-watch-logcat.txt); no crash lines captured.
- Asked the CEO test a three times with tools/ask.sh (twice with Geçti/Kaldı, once a plain "are you there" dialog). Each time the dialog returned CANCELLED, never an answer.
Checks:
- ./gradlew testDebugUnitTest assembleDebug -> BUILD SUCCESSFUL
- python3 tools/build_strings.py --check -> exit 0
- Rules: not changed
- Device checks a to e: NOT RUN (no CEO answer)
Problems: ask.sh prints CANCELLED, so the CEO dismissed or could not see the dialogs (about 2 min each). No device result exists. Static checks are green.
Next: PM asks the CEO to be at the devices, then restart the device test a to e (watch is signed out; ComApp is open on both devices).
