# 0005 developer round 1
Task: .ai/tasks/0005-rules-auto-deploy.md
Branch: ci/rules-deploy
Result: PASS

## Done
- New `.github/workflows/rules-deploy.yml`: push to `public-release` with `paths: database.rules.json`,
  plus `workflow_dispatch`. `permissions: contents: read`, `concurrency` group
  `rules-deploy-comapp-prod-38cb2` (cancel-in-progress false), checkout with persist-credentials false.
- Steps: checkout, setup-node 22, setup-java 21 (same as rules-tests.yml), `build_rules.py --check`,
  `npm ci`, firebase-tools pinned to 15.36.0, `npm run test:firebase-rules`, then deploy.
- The secret goes only into the env of two steps (check step and key-write step), never job-level.
  The check step sets `present=true/false` and prints the `::notice::` "FIREBASE_SERVICE_ACCOUNT not
  set, rules not deployed" when it is empty, so the job stays green.
- Key written with umask 077 to `$RUNNER_TEMP/firebase-service-account.json`, never echoed;
  `GOOGLE_APPLICATION_CREDENTIALS` via `$GITHUB_ENV`; removed in an `if: always()` step.
- Write-key and deploy steps: `if: present == 'true' && github.ref == 'refs/heads/public-release'`.
  On another branch a notice says nothing is deployed.
- Actions pinned by SHA (from `git ls-remote`): checkout 11d5960 (v4), setup-node 49933ea (v4.4.0),
  setup-java cf277c6 (v4). The v4 tags are lightweight, no `^{}` needed.
- Setup section for the CEO in `docs/firebase-ping-commands.md` ("Automatic rules deploy").
- `plans/STATUS.md` updated. No app code, no version change.

## Checks
- VERIFIED: `python3 tools/build_rules.py --check` passes. `npm run test:firebase-rules` passes
  locally with firebase-tools 15.36.0 (39 groups).
- NOT RUN: YAML parse (python yaml/ruby needed approval I did not have) and actionlint (not
  installed). The file was checked by reading only.

## Notes
- firebase-tools 15.36.0 is the version on this Mac (`npm view` needed approval). rules-tests.yml
  still uses `firebase-tools@13`; I left it unchanged (out of scope).
- The existing doc still names the old project `comapp-av` in the manual deploy part; I did not
  change it (out of scope).
- Not pushed, as the Project Manager asked.

## Next
Tester/Planner: parse the YAML (or run actionlint), read the `if:` conditions and secret handling,
and after merge to `public-release` check the run shows the notice while no secret exists.
