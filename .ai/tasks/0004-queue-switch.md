# 0004: Queue switch (phone app and rules)
Status: WAITING_CEO
Branch: feat/queue-switch
Plan: plans/STATUS.md, Decisions: "Queue switch"
Goal: With a switch on, the CEO can send commands to a sleeping computer: buttons stay usable, every command is marked queued, and the agent runs them in order when it wakes.
Done when:
- Commands tab: a switch above the command cards, label "Queue until awake" (TR "Uyanınca çalıştır", NL "Uitvoeren bij ontwaken"), texts through `tools/strings/*.py` and `python3 tools/build_strings.py`. It stays on until turned off (kept across app restarts, in the same local settings store the app already uses for its other switches). While on, an orange warning line under it: "Commands wait until the computer wakes" (TR "Komutlar bilgisayar uyanana kadar bekler", NL "Opdrachten wachten tot de computer ontwaakt"); use the theme's existing warning or orange color.
- While the switch is on, the command buttons do not lock while a command is pending (today they lock unless the agent's sleep cycle is active), and every command written carries `queued: true`. While off, nothing changes from today and no `queued` field is written.
- Sleep, Shutdown and Restart while on: a confirm dialog first ("It runs as soon as the computer wakes." TR "Bilgisayar uyanır uyanmaz çalışır." NL "Dit wordt uitgevoerd zodra de computer ontwaakt."), buttons Cancel / Queue (TR İptal / Sıraya al, NL Annuleren / In wachtrij).
- Recent commands: a command with `queued: true` shows a small "Queued" mark (TR "Sırada", NL "In wachtrij") next to its status while it is PENDING.
- Rules (`tools/build_rules.py`, never the JSON by hand): optional `queued`, boolean, only `true` allowed, immutable like the other command fields (add it to `IMMUTABLE`). Rules tests: accepted with true, refused with false or a string, refused when changed after creation. `python3 tools/build_rules.py --check` and `npm run test:firebase-rules` green.
- Unit tests for the switch state, the `queued` field (on and off) and the power confirm decision. `./gradlew :app:testDebugUnitTest :app:assembleDebug` green.
- Phone version 2.21.0, versionCode 55 (`app/build.gradle.kts`). The watch app keeps its number.
- `plans/STATUS.md` updated (Now, Done recently) in the same branch.
Device test: Samsung S25, app installed with `./gradlew :app:installDebug`. Dialogs: 1) "Komutlar sekmesinde 'Uyanınca çalıştır' anahtarını aç. Turuncu uyarı görünüyor mu?" 2) "Bir Ping gönder. Butonlar kilitlenmeden kullanılabiliyor mu ve son komutlarda 'Sırada' yazıyor mu?" 3) "Sleep'e bas. Onay penceresi çıkıyor mu? İptal'e bas." 4) "Anahtarı kapat, uygulamayı kapatıp aç. Anahtar kapalı mı kaldı?"
Out of scope: the agent side (comapp-agent task 0001: skipping the 90 s max age for queued power commands), deploying the rules (`firebase deploy` is the CEO's step until task 0005 exists), the Wear app, the macOS widget.
Notes: The rules are not live until they are deployed; on the device the phone may write `queued` and the live rules can refuse it. If the device test fails only because the live rules refuse `queued`, report that in the tester report, set WAITING_CEO with "firebase deploy --only database gerekli" and do not change the code for it.
