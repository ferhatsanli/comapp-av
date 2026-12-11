# 0004 tester report, round 1

Result: WAITING_CEO

## Step 1 checks: PASS
- Branch feat/queue-switch, developer commit 128f28a present (local, not pushed, as instructed).
- `python3 tools/build_strings.py --check`: 348 strings, 12 plurals, OK.
- `python3 tools/build_rules.py --check`: OK.
- `npm run test:firebase-rules`: exited successfully (code 0).
- Diff review against "Done when":
  - Switch above the cards on the Commands tab (MainActivity.kt, `queueSwitch`, both layouts), shared `GlassSwitchRow`, orange warning line while on (`GlassColors.Orange`). Persisted in `settingsPrefs` (QueueSwitch.kt). OK.
  - Buttons stay usable while on (`QueueSwitch.canSend`); `queued: true` only added when on (`QueueSwitch.mark`). OK.
  - Sleep/Shutdown/Restart confirm text plus "Queue" button while on (EN/TR/NL). OK.
  - "Queued" mark only while PENDING (RecentCommands.showsQueuedMark). OK.
  - Rules via tools/build_rules.py (`IMMUTABLE`, `queued` leaf true-only); JSON regenerated, rules tests added. OK.
  - Strings via tools/strings/main.py, EN/TR/NL texts match the task. OK.
  - Version 2.21.0 / 55; watch files untouched in the diff. OK.
  - Unit tests in QueueSwitchTest.kt; plans/STATUS.md updated. OK.
- Gradle build/unit tests were not re-run by me (you reported them green).

## Step 2 device test: not run
- `adb devices -l` lists no device (empty list).
- The ask.sh dialog ("Samsung S25 teste hazır mı?") was blocked by the permission system in this session, so the CEO could not be asked. Per procedure this is "CEO not ready".
- The 4 task dialogs were not asked. Nothing installed.

## Next
- CEO: connect the S25 (USB, unlocked), then rerun the tester for the device test only.
- Reminder: if a write fails with permission denied on `queued`, run `firebase deploy --only database` (rules not live yet).
