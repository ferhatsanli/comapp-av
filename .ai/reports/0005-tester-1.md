# 0005 tester round 1
Task: .ai/tasks/0005-rules-auto-deploy.md
Branch: ci/rules-deploy (commit 12bbe76, on origin)
Result: PASS

## Checks
- `python3 tools/build_rules.py --check`: pass (no output).
- `npm run test:firebase-rules`: "PASS: 39 Firebase Realtime Database Rules test groups".
- Diff is 4 files only: the developer report, `rules-deploy.yml`, `docs/firebase-ping-commands.md`, `plans/STATUS.md`. No app code, no version change. Untracked `wear/`, `shared/`, `tools/strings/wear/`, `__pycache__` untouched.
- Action SHAs match the tags (git ls-remote): checkout v4 = 11d5960a..., setup-node v4.4.0 = 49933ea5..., setup-java v4 = cf277c60.... Lightweight tags, no `^{}` entries.
- Workflow compared with `rules-tests.yml`: same steps (node 22 with `cache: npm`, java 21 temurin, build_rules --check, `npm ci`, global firebase-tools, `npm run test:firebase-rules`). `package-lock.json` exists.

## Done when
- Triggers (push to public-release with path `database.rules.json`, workflow_dispatch), steps and deploy command `firebase deploy --only database --project comapp-prod-38cb2 --non-interactive`: OK. Key goes to a temp file under `$RUNNER_TEMP` (umask 077), `GOOGLE_APPLICATION_CREDENTIALS` is set through `GITHUB_ENV`, and the always-run step `rm -f` removes it. firebase-tools pinned to 15.36.0: OK.
- Missing secret: step prints exactly `::notice::FIREBASE_SERVICE_ACCOUNT not set, rules not deployed`, writes `present=false`, and the job stays green: OK.
- `permissions: contents: read`, `concurrency` (cancel-in-progress false), actions pinned by SHA: OK.
- Doc section "Automatic rules deploy" has the service account, role "Firebase Realtime Database Admin", JSON key, the secret name and the manual run: OK.
- Deploy and key-write steps both have `github.ref == 'refs/heads/public-release'`: OK. The secret is only in the env of two steps and is never echoed.
- `plans/STATUS.md` updated: OK.

## Could not verify
- YAML parse: the sandbox refused the `python3 -c` yaml and ruby commands, so I did not run them. I read the file; indentation and structure look valid.
- `actionlint`: not run (`which` call was part of the blocked command).
- Whether firebase-tools 15.36.0 exists on npm: `npm view` was refused. The existing workflow uses `@13`, so 15.36.0 is a version change. It is not tested here, because local tests use the locally installed firebase-tools. The Planner should confirm the version before merge. If it does not exist, `npm install --global` fails and the job goes red before any deploy.

## Notes (not blocking)
- The "not set" notice also shows on non-public-release runs, and a second notice says deploy only runs from public-release. This is harmless.

## Next
Planner can open the PR into `public-release` after confirming the firebase-tools version.
