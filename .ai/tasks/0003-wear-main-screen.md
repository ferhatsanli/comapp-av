# 0003: Watch main screen: status ring, Ping and Power
Status: NEW
Branch: wear-app
Plan: plans/pending/wear-app.md, Step 2.1 and Step 2.2
Goal: on the Watch7 the ring shows the default server's real state and Ping, Sleep, Restart,
Shutdown and Caffeinate reach the server from the watch.

Done when:
- Step 2.1 and Step 2.2 acceptance criteria hold.
- After sign-in the watch opens on this main screen, not on the computer list. Until Phase 4 adds
  the Settings choice, the default server is the first paired computer by name, and a "Computers"
  row at the bottom opens the existing list where tapping a computer makes it the default
  (stored on the watch).
- Ring: thin, glowing line at the edge of the round screen. ONLINE: green, slow heartbeat pulse
  (about one beat per 1.5 s). BUSY: same pulse in orange. OFFLINE: solid red, no pulse. Ambient
  mode: dim solid ring in the current color, no animation. State comes from
  `ServerStatusRules` in `:shared`; the mapping from state to color and animation is unit-tested.
- Ping shows the round trip in ms ("42 ms") under the server name; while it runs the ring is BUSY.
- Restart and Shutdown open a confirm screen first (Cancel / Restart, Cancel / Shut down); Sleep
  and Caffeinate do not. The Caffeinate switch shows `power/latest/caffeinate`.
- Buttons are disabled while a command is pending; a command the computer's capabilities do not
  list is hidden. Commands go through `CommandSender.sendCommand(...)` in `:shared`.
- Watch version bumped; texts in EN/TR/NL under `tools/strings/wear/`; build and tests green;
  plan Progress updated for Phase 2.

Device test: Galaxy Watch7 with the Mac's ComApp server running. CEO checks:
1. The ring is green and pulses slowly while the server runs.
2. Ping shows a time in ms.
3. Caffeinate on, then off: the switch follows and the Mac's server window shows it.
4. Quit the server app on the Mac: within about 3 minutes the ring turns solid red.
5. Restart asks for confirmation; Cancel sends nothing. (Do not actually restart or shut down
   the Mac. Sleep is checked only if the CEO says the Mac may sleep.)

Out of scope: Network screen, Settings screen, Tile (Phases 3 to 5). Agent or rules changes.
Notes: standard Wear OS Material 3 look; ComApp's own style only in the ring.
