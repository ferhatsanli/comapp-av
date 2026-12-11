# Firebase PING command foundation

## Target

- Firebase project: `comapp-av`
- Realtime Database: `https://comapp-av-default-rtdb.europe-west1.firebasedatabase.app`
- Android app: `com.ferhatsanli.comapp`
- Firebase App ID: `1:719144763397:android:05f1f90b7dfd564c235c6c`
- Android test UID: `57HVnDSvZKNbJBabrDF4c2gnv462`
- Raspberry Pi agent UID: `N8V4nrLrELa83EXRLWJsiis85Bq1`

## Authentication state verified

Email/Password sign-in is enabled and requires a password. The two supplied UIDs exist and use the `password` provider. No anonymous provider or external OAuth/OIDC provider configuration was found. No Auth users, passwords, or provider settings were changed.

## Schema

Commands are stored at `/commands/{commandId}`. Android obtains a unique `commandId` using a Realtime Database push key, writes the four fields below, then observes that exact child path. It must not listen at `/commands`, because that would require permission to read every sender's commands.

| Field | Type | Allowed value |
| --- | --- | --- |
| `action` | string | `PING` |
| `senderUid` | string | `57HVnDSvZKNbJBabrDF4c2gnv462` |
| `targetUid` | string | `N8V4nrLrELa83EXRLWJsiis85Bq1` |
| `status` | string | `PENDING`, `PROCESSING`, `SUCCESS`, or `FAILED` |
| `processingAt` | number, while processing only | Server timestamp in milliseconds; refreshed when a stale claim is recovered |
| `result` | string, final state only | `PONG` when status is `SUCCESS` |
| `errorCode` | string, final state only | `AGENT_ERROR` when status is `FAILED` |

`PENDING` commands contain exactly the four core fields. `processingAt` exists only while processing, must be numeric, and cannot be more than 30 seconds old when claimed or recovered. No arbitrary message, shell command, error text, action arguments, or unknown fields are accepted.

Allowed transitions:

```text
Android creates:       (absent) -> PENDING
Pi agent claims:       PENDING -> PROCESSING + processingAt
Pi agent recovers:     stale PROCESSING -> PROCESSING + refreshed processingAt
Pi agent completes:    PROCESSING -> SUCCESS + result=PONG
Pi agent fails:        PROCESSING -> FAILED + errorCode=AGENT_ERROR
```

A processing claim older than two minutes can be recovered. The Pi agent uses an ETag conditional update when claiming or recovering, so concurrent agent instances cannot both acquire the same claim. PING has no external side effect, so repeating its connectivity check after a crash is safe.

The Android UID is fixed to the verified test identity for this milestone. The Pi UID is fixed to its verified identity. The Pi can query `/commands` only when ordering by `targetUid` and filtering with `equalTo` its own UID. The query is indexed by `targetUid`. Android reads only `/commands/{commandId}` after creating it; the per-command rule checks that its stored `senderUid` matches the caller. Realtime Database read/write grants cascade, so the constrained Pi query rule lives at `/commands`, while Android ownership is checked at the individual command.

Rules reject unknown actions, sender impersonation, Android status changes, Pi changes to `action`, `senderUid`, or `targetUid`, skipped status transitions, unknown fields, deletes, and all unauthenticated access.

## Files and deployment

- `database.rules.json` is the reviewed Realtime Database Rules source.
- `firebase.json` pins the named Realtime Database instance and the emulator port.
- `.firebaserc` selects `comapp-av` as this checkout's default Firebase project.
- `app/google-services.json` is the Firebase-provided Android config. It is intentionally not copied into documentation.

Deploy only the configured database rules with:

```sh
firebase deploy --only database --project comapp-av
```

The configured `comapp-av-default-rtdb` instance is the verified default database at `https://comapp-av-default-rtdb.europe-west1.firebasedatabase.app`.

## Automatic rules deploy (GitHub Actions)

`.github/workflows/rules-deploy.yml` deploys `database.rules.json` to `comapp-prod-38cb2` when a
push to `public-release` changes that file, after `tools/build_rules.py --check` and the rules
tests pass. Without the secret below the run stays green and shows the notice
"FIREBASE_SERVICE_ACCOUNT not set, rules not deployed".

One-time setup (CEO):

1. Open the Google Cloud console for project `comapp-prod-38cb2`, go to IAM & Admin > Service
   Accounts, and create a service account (for example `github-rules-deploy`).
2. Give it the role "Firebase Realtime Database Admin" and nothing else.
3. Open the service account, Keys > Add key > Create new key > JSON. A `.json` file downloads.
4. On GitHub: repository Settings > Secrets and variables > Actions > New repository secret.
   Name `FIREBASE_SERVICE_ACCOUNT`, value: the whole content of the JSON file. Then delete the
   downloaded file from the computer.

Run it by hand: GitHub > Actions > "Firebase Rules deploy" > Run workflow, choose branch
`public-release`, Run workflow. On any other branch the tests run but nothing is deployed.

## Run Rules tests

Install the Node test dependencies once with `npm install`. The tests use only the Realtime Database Emulator and mock UID claims. They never connect to production:

```sh
npm run test:firebase-rules
```

Expected test output is one passing summary covering denied unauthenticated reads/writes, Android ownership and PENDING-only creation, Pi filtering and transitions, immutable fields, unexpected fields, and deletion.


## SPEAK command

`SPEAK` asks the agent to read a text aloud on the machine it runs on (the laptop).

| Field | Rule |
| --- | --- |
| `action` | `SPEAK` |
| `text` | string, 1 to 300 characters; required for `SPEAK`, forbidden for `PING`; immutable once created |
| `result` | `SPOKEN` when the status is `SUCCESS` (`PONG` stays reserved for `PING`) |
| `errorCode` | `AGENT_ERROR` when the status is `FAILED`, for example when no audio device works |

The status transitions are the same as for `PING`. Speech has a side effect, so after an agent crash a stale `PROCESSING` claim can be read aloud a second time. The Rules still accept no other fields, so a command cannot carry a voice, a program name or shell text; the agent decides how to speak.

## SLEEP command

`SLEEP` asks the agent to suspend the machine it runs on. A scheduled wake-up (see the agent repository) brings it back at a fixed time, so a forgotten or accidental SLEEP never leaves the laptop off for good.

| Field | Rule |
| --- | --- |
| `action` | `SLEEP`; carries no `text` |
| `createdAt` | number, required for `SLEEP` and forbidden for other actions; written as the server timestamp and, at creation, not older than 60 seconds; immutable afterwards |
| `durationMinutes` | optional whole number, 1 to 1440, allowed on `SLEEP` only and immutable afterwards; without it the laptop sleeps until the daily morning wake-up, with it the agent sets a one-time wake alarm that many minutes ahead |
| `result` | `SLEEPING` when the status is `SUCCESS` |

The agent marks the command `SUCCESS` first and suspends a few seconds later, so the phone sees the answer before the laptop goes to sleep. Because the laptop cannot receive commands while asleep, a SLEEP that waits in the queue (laptop offline) must not fire hours later: the agent ignores any SLEEP older than 90 seconds, and a SLEEP whose claim was left over from an earlier attempt, and reports `FAILED` with `AGENT_ERROR`.

The agent sets the wake alarm before it answers, and answers `FAILED` (suspending nothing) if the alarm cannot be set, so a timed sleep never starts without a way back besides the daily wake-up.
