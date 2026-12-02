# How the team works

```
CEO (user) <-> Planner (claude.ai chat)      decide, then the Planner pushes a task
CEO  -> Project Manager (claude here)         "yeni görev var"
PM   -> developer -> PM -> tester -> PM       loop until the task's goal is met
tester -> CEO                                 macOS dialog, only for checks on real devices
PM   -> CEO                                   short Turkish summary at the end
```

Subagents cannot talk to each other directly: every handoff goes through the Project Manager
(PM). The PM passes only what the next role needs (the report path, not the whole story).

## Folders

- `.ai/tasks/NNNN-slug.md`: one task each, written by the Planner. The PM updates its `Status:`
  line only.
- `.ai/reports/NNNN-<role>-<round>.md`: one report per run of a subagent, written by that subagent.
- `plans/pending/`: the long plans the tasks point to.

## Task file (written by the Planner)

```
# NNNN: <title>
Status: NEW | IN_PROGRESS | WAITING_CEO | DONE | BLOCKED
Branch: <branch>
Plan: <plan file and step ids>
Goal: <one sentence, measurable>
Done when:
- <checkable bullet>
Device test: none | <what the CEO must check on which device>
Out of scope: <what not to do>
Notes: <anything else the developer needs>
```

## Report file (written by developer or tester, keep it under ~40 lines)

```
# NNNN <role> round <n>
Result: PASS | FAIL | BLOCKED
Commit: <sha on the remote, or none>
Did: <3-6 bullets>
Checks: <command> -> <result>, one per line
Problems: <only if FAIL/BLOCKED: what, where, the exact error line>
Next: <what the other role or the PM must do>
```

## Asking the CEO (macOS dialogs)

`tools/ask.sh` shows a standard macOS dialog and prints the answer:

- `tools/ask.sh "Saat teste hazır mı?"` prints `Evet` or `Hayır` (Yes/No buttons)
- `tools/ask.sh --buttons "Geçti,Kaldı" "Giriş ekranı açıldı mı?"` prints the button pressed
- `tools/ask.sh --input "Ekranda ne yazıyor?"` prints the typed text
- `tools/ask.sh --info "Kurulum bitti, saati kontrol edebilirsiniz."` just informs

It waits up to 30 minutes, then prints `TIMEOUT`. Questions are in Turkish, one question per
dialog, short enough to read in five seconds.
