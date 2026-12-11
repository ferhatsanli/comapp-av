# 0005: Firebase rules deploy by GitHub Actions
Status: NEW
Branch: ci/rules-deploy
Plan: plans/STATUS.md, Decisions: "Firebase rules auto-deploy"
Goal: When `database.rules.json` changes on `public-release` and the rules tests pass, GitHub Actions deploys the rules to `comapp-prod-38cb2` by itself.
Done when:
- New workflow `.github/workflows/rules-deploy.yml`: on push to `public-release` with a change in `database.rules.json`, plus `workflow_dispatch`. Steps: checkout, `python3 tools/build_rules.py --check`, the rules tests as the existing rules workflow runs them, then `firebase deploy --only database --project comapp-prod-38cb2 --non-interactive` with the service account JSON from the secret `FIREBASE_SERVICE_ACCOUNT` (written to a temp file, `GOOGLE_APPLICATION_CREDENTIALS` pointing to it, the file removed in an always-run step). firebase-tools pinned to one exact version.
- When the secret is not set, the deploy step is skipped with a `::notice::` "FIREBASE_SERVICE_ACCOUNT not set, rules not deployed" and the job stays green.
- Least privilege: `permissions: contents: read`, `concurrency` so two deploys never overlap, actions pinned to a commit SHA.
- `README.md` (or the existing rules doc): a short section for the CEO, the one-time setup: create a service account in the Google Cloud console of comapp-prod-38cb2 with the role "Firebase Realtime Database Admin", create a JSON key, add it as the repository secret `FIREBASE_SERVICE_ACCOUNT`; how to run the workflow by hand.
- The workflow passes on its own branch in a dry form: run it with `workflow_dispatch` on `ci/rules-deploy` (deploy skipped there: deploy only when `github.ref == 'refs/heads/public-release'`), green.
- No app code and no version change. `plans/STATUS.md` updated on the branch.
Device test: none
Out of scope: creating the service account or the secret (the CEO does it), any change to the rules themselves, deploying anything else (hosting, functions).
Notes: Open a PR into `public-release` at the end and leave it open for the Planner; do not merge it.
