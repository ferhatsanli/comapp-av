# 0002 tester round 3
Result: PASS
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

## Device test (second run, CEO present)
Logs: /tmp/comapp-0002-r3b-phone-logcat.txt, /tmp/comapp-0002-r3b-watch-logcat.txt. No AndroidRuntime or FATAL lines.
- a Cancel on the phone -> watch cancelled message: PASS (REPORTED by the CEO, not seen in logs; the earlier log was cleared).
- Watch was signed out before b (CEO confirmed).
- b ComApp force-stopped on the phone -> watch "No answer from the phone" after 60 s: PASS (CEO; log "No answer from the phone").
- c Phone Bluetooth off -> watch "Phone not connected": PASS (CEO; log "No phone with ComApp is connected").
- d Bluetooth on, watch tap first, then ComApp opened: dialog once, Sign in -> watch lists computers: PASS (CEO; phone log "[Watch] The watch asks to sign in", "Sent the sign-in to the watch"; watch log "Signed in with the phone's Google account").
- e Phone Ping and Sleep: PASS (CEO; phone log PING succeeded: PONG, SLEEP succeeded: SLEEPING).
