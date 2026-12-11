# 0004 developer, round 1

Result: PASS
Branch: feat/queue-switch (committed locally, not pushed: the Project Manager asked for no push)

## Done
- Rules (`tools/build_rules.py`): optional `queued`, `newData.isBoolean() && newData.val() === true`,
  added to `IMMUTABLE`; `database.rules.json` regenerated. New rules test group "Queue switch":
  true accepted on PING and SLEEP, false / "true" / 1 refused, adding, removing or changing it
  refused for the phone and the agent (claim, finish, cancel). Docs: `docs/firebase-ping-commands.md`.
- `QueueSwitch.kt` (pure): load/save in the `settings` SharedPreferences (same store as Developer
  Mode, key `queueUntilAwake`), `mark()` adds `queued: true` only while on, `confirmsPower()` for
  SLEEP/SHUTDOWN/RESTART while on, `canSend()` (moved out of MainActivity).
- Commands tab: `GlassSwitchRow` "Queue until awake" above the cards (portrait and landscape
  folder), orange (`GlassColors.Orange`) warning line while on.
- Sleep, Shutdown, Restart: their existing confirm dialogs get "It runs as soon as the computer
  wakes." and the confirm button becomes "Queue" while the switch is on (one dialog, not two).
- Recent commands: "Queued" mark (orange) in the row while `queued` and PENDING.
- Strings in `tools/strings/main.py` (EN/TR/NL), version 2.21.0 (55), watch unchanged,
  `plans/STATUS.md` updated.

## Decisions (no questions asked)
- While on, the buttons also stay usable while a command is PROCESSING (not only PENDING); they
  still lock without a connection and during the write itself.
- Power dialogs keep their own warning text and add the queue sentence below it.
- Task Status set to TESTING (could not read TEAM.md: no permission for ~/.claude/agent-team).

## Checks
- `python3 tools/build_strings.py --check`: OK. `python3 tools/build_rules.py --check`: OK.
- `npm run test:firebase-rules`: 40 groups PASS.
- `./gradlew :app:testDebugUnitTest :app:assembleDebug`: BUILD SUCCESSFUL (QueueSwitchTest 5/5).

## Next (tester)
- Recent commands is in the Console: turn on Developer Mode to see the "Sırada" mark.
- Live rules do not know `queued` until `firebase deploy --only database`; a write refused with
  permission denied while the switch is on is that, not a code bug (see task Notes).
- Check the switch survives an app restart, and that with the switch off nothing changed
  (buttons lock while PENDING, Sleep dialog shows "Sleep", no `queued` in the database).
