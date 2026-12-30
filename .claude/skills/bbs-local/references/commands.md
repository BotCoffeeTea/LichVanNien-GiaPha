# bbs-local commands

Each section gives the command as the 2build skills write it, what you do with
the file tools, and the exact output to print. `<ticket>` is the resolved
ticket id; a `BABYSIT_TICKET=<id>` prefix or a `--ticket <id>` flag selects the
ticket for that call (Team work holds several tickets at once); `TH` is
`.babysit/tickets/<ticket>`. Every change to a ticket
appends one row to `TH/timeline.jsonl` (layout.md § timeline.jsonl); those rows
are not repeated below. After any command that creates a ticket or changes its
state, rebuild `.babysit/board.json` with `bbs ticket board --refresh` (Board
below) before printing the command's own output. The `bbs team …` commands for
a phased project are in [team.md](team.md).

## Session

### `bbs skill enter --name <skill>`

1. New session id `se-` + 8 lowercase hex.
2. Write `.babysit/sessions/<id>.json` (layout.md) with `skill`, the resolved
   `ticket` or `""`, `invoker: "developer"`, `started_at`.
3. Append to `.babysit/analytics/skill-usage.jsonl`:
   `{"ts":"…","skill":"<skill>","event":"start","session":"<id>","ticket":"<ticket>"}`.
4. Print these lines, in this order and no others:

```text
SKILL: <skill>
SESSION_ID: se-…
SESSIONS_ACTIVE: <count of session files with no ended_at>
SLUG: local
TICKET: <ticket or <none>>
PROJECT_HOME: .babysit
INVOKER: developer
AGENT: freemilk
SKILL_REF: <skill>
PROACTIVE: true
TELEMETRY: local
SPAWNED: false
```

Never print `UPGRADE_AVAILABLE` or `JUST_UPGRADED` lines: there is no updater.

### `bbs skill exit --invocation <SESSION_ID> --outcome <outcome>`

Outcomes: `success`, `error`, `abort`, `blocked`, `needs_context`,
`done_with_concerns`, `unknown`. Set `outcome` and `ended_at` in the session
file (by `--invocation`, else the newest open session for `--name`), append the
matching `finish` row to `skill-usage.jsonl`, and print one line:

```text
session <SESSION_ID> closed: <outcome>
```

### `bbs hooks session-rules`

Print the working rules the hook would have supplied, as five lines:

```text
- Batch tool calls that do not depend on each other.
- Read files by range; do not re-read a whole file for one section.
- Keep tool output short; summarize what you read.
- Run only the checks the change touches until the full suite runs once.
- Never poll or sleep in a loop; wait on the thing itself.
```

The same rules apply even when the skill does not call this command.

## Ticket bootstrap and metadata

### `bbs ticket ensure --no-branch --from-input "<ask>" [--type <type>] [--reason <r>]`

Idempotent. If a ticket is already resolved (named in the request, printed this
session, or the only open ticket under `.babysit/tickets/`), reuse it and print
`CREATED=0`. Otherwise create one:

1. `id` = `bs-` + 8 lowercase hex, unique on disk.
2. Write `TH/index.json` from layout.md with `status: "triage"`,
   `origin.type: "standalone"`, `title` = the ask cut to one line and about 60
   characters, `pointers: {"requirement": "requirement.md"}`, and
   `created_at`/`updated_at`.
3. Write `TH/requirement.md`:

   ```markdown
   # <title>

   <the ask, verbatim>
   ```

4. Start `TH/timeline.jsonl` with the `created` row.
5. Print:

```text
CREATED=1
TICKET=bs-…
TICKET_HOME=.babysit/tickets/bs-…
```

`TICKET_HOME` is printed bare (no quotes): callers parse the line, never eval
it. `--type`, `--reason` and `--from-input` may be recorded in the created
row's details (`type`, `reason`) when present.

### `bbs ticket init`

Idempotent startup for the resolved ticket: create `TH/` and any of
`index.json`, `requirement.md`, `timeline.jsonl` that is missing (never
overwrite one that exists), then print `TICKET=<ticket>`.

### `bbs ticket set-status <status>`

Valid values only: `triage`, `backlog`, `planned`, `decomposed`, `in_progress`,
`in_review`, `done`, `blocked`, `cancelled`, `duplicate`. Any other value
prints `error: unknown status <status>`. Read `TH/index.json`, set `status`,
`updated_at`, and `done_at` when the new status is `done` and it has none;
append `status_set` with `from` and `to`; print:

```text
<ticket> status=<status>
```

### `bbs ticket set-phase <phase>`, `bbs ticket set-title <title>`, `bbs ticket set-pointer <name> <value>`

Each sets the one field in `TH/index.json` (`phase`; `title`;
`pointers.<name>`), updates `updated_at`, appends a row (`phase_set`,
`title_set`, `pointer_set`), and prints `<ticket> <field>=<value>` (for a
pointer: `<ticket> pointers.<name>=<value>`). Print nothing else. A value that
is already stored is a no-op with the same printed line, no timeline row.

### `bbs ticket append-history --event <event> [--extra-json '<object>']`

Append one row with `event` and the object's fields (the core fields `ts`,
`ticket`, `event`, `actor` stay protected: ignore attempts to set them
through `--extra-json`), then print `appended <event>`.

### `bbs ticket get <field>`

Read a dotted field from `TH/index.json` (`status`, `origin.type`,
`assignee.role`, `pointers.ticket_size`, …) and print its value alone on one
line; print an empty line when the field is absent. Never print JSON here.

### `bbs ticket path <kind> [--skill <s>] [--name <n>] [--seq <N>|--latest] --read|--write`

Resolve the path from this table (all relative to the project root):

| kind | path |
|------|------|
| `home` | `TH` |
| `index` | `TH/index.json` |
| `requirement` | `TH/requirement.md` |
| `design` | `TH/design.md` |
| `plan` | `TH/plan.md` |
| `manifest` | `TH/manifest.md` |
| `history` | `TH/timeline.jsonl` |
| `checkpoint` | `TH/checkpoint.json` |
| `handoff` | `TH/handoffs/<NNN>-<skill>.md` (`--latest` = highest NNN, or `--seq N`) |
| `verdict` | `TH/verdicts/<skill>.md` |
| `review` | `TH/reviews/<skill>.md` |
| `evidence` | `TH/evidence/<skill>/<name>` |
| `sub-ticket` | `TH/sub-tickets/<seq>-<slug>.md` |

`--read`: print the path alone on one line when it exists; when it does not,
print nothing and note the absence in your own words (there are no exit codes:
the skill's `[ -n "$VAR" ]` test is what decides). `--write`: print the
canonical path (the calling skill writes the file next).
`handoff`, `verdict` and `review` are append-only or owned by their command:
`--write` on them prints `error: <kind> is written by add-handoff|set-verdict|set-review`.

### `bbs ticket add-handoff --skill <skill> --status <status> --body-file <path>`

Read the body file (project path, with or without a leading `/`). `NNN` is one
more than the highest number in `TH/handoffs/`, padded to three digits. Write
`TH/handoffs/<NNN>-<skill>.md` as

```markdown
<!-- handoff <NNN> skill=<skill> status=<status> -->

<body, verbatim>
```

then write `TH/handoffs/LATEST` holding just that file name, append
`handoff_added` (`skill`, `status`, `file`), and print the handoff path.

### `bbs ticket set-verdict --skill <skill> --body-file <path>`

For `review-pr` and `qa` print
`error: verdicts for gate <skill> are written by verification record`.
Otherwise write the body verbatim to `TH/verdicts/<skill>.md`, append
`verdict_set`, and print that path.

### `bbs ticket set-review --skill <skill> --body-file <path>`

Write the body verbatim to `TH/reviews/<skill>.md`, append `review_set`, and
print that path.

## Autopilot state

### `bbs autopilot snapshot --json`

Build the packet from disk only: `TH/index.json`, `TH/checkpoint.json`, which of
`requirement.md`, `plan.md`, `design.md` exist, the attempt and receipt files,
and the last few timeline rows. Print one JSON object:

```json
{
  "schema_version": 2,
  "ok": true,
  "data": {
    "snapshot_id": "snap-…",
    "state_revision": 2,
    "ticket": {"id": "bs-…", "title": "…", "status": "in_progress", "phase": "implement", "mode": "implement", "origin": {"type": "standalone"}, "pointers": {}},
    "run": {"step": "implement", "next": "…", "active_attempt_id": null, "session_id": "se-…"},
    "git": {"branch": "<branch from the project's git state or main>", "base_branch": "main", "starting_head": "", "dirty": true},
    "policy": {"gates": ["review-pr", "qa"], "status_enum": ["triage", "backlog", "planned", "decomposed", "in_progress", "in_review", "done", "blocked", "cancelled", "duplicate"]},
    "gates": {"review-pr": {"state": "none", "attempt_id": null, "outcome": null, "receipt": null}, "qa": {"state": "none", "attempt_id": null, "outcome": null, "receipt": null}},
    "obligations": ["qa gate not recorded"]
  }
}
```

- `state_revision` is `checkpoint.revision`, or 0 without a checkpoint.
- `obligations` lists what still stands between this ticket and a finished
  handoff, in plain lines: `checkpoint.json missing — run autopilot checkpoint
  --refresh`, `plan.md missing`, `<gate> gate not recorded`, `active attempt
  <id> is open`, `<gate> gate outcome <outcome> (not passed)`, `review-pr
  report missing (reviews/review-pr.md)`, `qa report missing`. Empty array when
  nothing does.
- `gates.<gate>` comes from the open attempt (state `open`) and the newest
  receipt (`passed`, `blocked`, `limited`).
- Without `--json` print the same JSON: it is the packet either way.
- No ticket: print
  `{"schema_version": 2, "ok": false, "error": "no ticket"}`.

### `bbs autopilot recover --json`

The snapshot object above, with one extra key `data.excerpts`:
`{"requirement": "<first 40 lines>", "plan": "<first 40 lines or ''>",
"latest_handoff": "<first 40 lines or ''>"}`. Without `--json`, print the same
JSON.

### `bbs autopilot checkpoint --refresh [--ticket <id>]`

Rebuild `TH/checkpoint.json` from disk, keeping the workflow's own fields:

1. Existing checkpoint: keep `mode`, `step`, `next`, `starting_head`,
   `notes`, `cleanup`.
2. Missing checkpoint: start at `schema_version: 2`, `step: "init"`, `next:
   ""`, `base_branch: "main"`, `starting_head: ""`, and `mode` per layout.md.
3. Recompute and overwrite: `ticket`, `updated_at`, `revision` (previous + 1,
   or 1), `active_attempt_id` (the open attempt's id or `null`), and `gates`
   (`open` when an attempt is open, else the newest receipt's outcome, else
   `none`).
4. Append `checkpoint_refreshed` (`revision`, `step`) and print:

```text
checkpoint refreshed: <ticket> rev=<revision> step=<step> mode=<mode>
```

### `bbs autopilot clear <ticket>`

Move `TH/checkpoint.json` to `TH/archive/checkpoint-<n>.json` (first unused
`n`), append `checkpoint_cleared`, print `<ticket> checkpoint cleared`.

### `bbs autopilot base-branch`

Print the branch the ticket works on: `main` unless `checkpoint.base_branch`
names another, one line.

## Verification (the gate producer)

### `bbs autopilot verification begin --gate <review-pr|qa> --owner <id> --handle <id> --transport <t> --harness <h>`

- `--gate` must be exactly `review-pr` or `qa`; else print
  `error: gate must be review-pr or qa`.
- One open attempt per ticket. When one is open print exactly
  `error: active attempt <id> already owns this ticket` and change nothing.
- New attempt id `va-` + 8 lowercase hex. Write
  `TH/verification/attempts/<id>.json` from layout.md: `state: "open"`,
  `revision: 1`, `opened_at`, the `--owner`, `--handle`, `--transport`,
  `--harness` values verbatim, the current session id when known, and `subject`
  holding the pointers that exist plus `starting_head`.
- Update `TH/checkpoint.json`: `active_attempt_id`, `gates[gate] = "open"`,
  `revision: previous + 1`, `updated_at` (run the refresh rules for everything
  else). Append `verification_begin` (`gate`, `attempt`).
- Print:

```json
{"ok": true, "data": {"id": "va-…", "gate": "review-pr", "state": "open", "revision": 1}}
```

### `bbs autopilot verification record --attempt <id> --file <results.json>`

1. Read the attempt. Unknown id → `error: unknown attempt <id>`. Already
   `recorded` → print its stored result JSON again and stop (a retry after a
   crash reuses the same attempt). `failed` or a different gate →
   `error: attempt <id> is <state>`.
2. Read the results file and validate it: exactly the keys `checks`,
   `unresolved_findings`, `limitations` (any other key →
   `error: unexpected key <k> in results`); at least one check
   (`error: results need at least one check`); each check has a non-empty
   `argv` list of strings, an integer `exit_code`, a `cwd` that is `.` or an
   existing project path, and a `log_path` that is a non-empty existing file
   (else `error: check <n>: <what is wrong>`).
3. Outcome, first match: any check with `exit_code` ≠ 0, or any entry in
   `unresolved_findings` → `blocked`; else any entry in `limitations` →
   `limited`; else `passed`.
4. Write the immutable receipt
   `TH/verification/receipts/<id>.json` (layout.md) with the three arrays
   verbatim and the outcome. Set the attempt to `state: "recorded"` with
   `closed_at`.
5. Project the verdict to `TH/verdicts/<gate>.md`: when
   `TH/reviews/<gate>.md` exists, copy its leading `STATUS:`, `VERDICT:` and
   `SUMMARY:` lines into the verdict file; otherwise write

   ```text
   STATUS: <DONE if passed, DONE_WITH_CONCERNS if limited, BLOCKED if blocked>
   VERDICT: NOT_REPORTED
   SUMMARY: <gate> recorded <outcome> on attempt <id>: <n> checks, <n> unresolved findings, <n> limitations
   ```

6. Update `TH/checkpoint.json`: `active_attempt_id: null`,
   `gates[gate] = <outcome>`, `revision + 1`, `updated_at`. Append
   `verification_record` (`gate`, `attempt`, `outcome`).
7. Print:

```json
{"ok": true, "data": {"id": "va-…", "gate": "review-pr", "outcome": "passed", "state": "recorded"}}
```

A successful record means persisted, not passed: the caller re-reads readiness.

### `bbs autopilot attempt show --id <id>` and `bbs autopilot attempt update --id <id> --expect-revision <n> --json '<patch>'`

`show` prints the attempt JSON. `update` applies the patch (`state`, `failure`,
notes) only when the attempt's `revision` equals `<n>` and bumps it; on a
mismatch print `error: attempt <id> is at revision <r>, not <n>`. Print the
updated attempt JSON.

## Readiness

### `bbs ticket readiness --action review --json`

Compute from the newest receipt of each gate and any open attempt. `ready` is
true only when `review-pr` and `qa` each have a receipt with outcome `passed`
and no attempt is open. `blockers` names each unmet one (`review-pr gate not
recorded`, `qa gate outcome blocked (not passed)`, `active attempt <id> is
open`). Print:

```json
{"ok": true, "data": {"ticket": "bs-…", "action": "review", "ready": false, "gates": {"review-pr": {"state": "none", "attempt_id": null, "outcome": null, "receipt": null}, "qa": {"state": "none", "attempt_id": null, "outcome": null, "receipt": null}}, "blockers": ["review-pr gate not recorded", "qa gate not recorded"]}}
```

Without `--json` print one line: `ready=<true|false> blockers: <list or none>`.

## Board

### `bbs ticket board --refresh` / `bbs ticket board --json`

Rebuild `.babysit/board.json` (layout.md § board.json) from disk: every folder
under `.babysit/tickets/`, its `index.json`, `checkpoint.json`, newest receipt
per gate, any open attempt, `handoffs/LATEST` and `verdicts/`. `--refresh`
writes the file and prints one line per ticket (`<id> <status> <step>`) or
`no tickets`; `--json` (with or without `--refresh`) prints the whole board
JSON, which is what `--refresh` just wrote.

This is also `bbs ticket board` with no flags: the same table. Run
`--refresh` after any command that creates a ticket or changes its status,
step, gates, attempt or evidence, so `index.html` at the project root never
shows stale state. It reads files only; it never changes a ticket.

## Small ones

- `bbs config get <key>`: print `main` for `base_branch`, `true` for
  `proactive`, `local` for `telemetry`, an empty line otherwise.
- `bbs agent detect`: print `freemilk`.
- `bbs ticket env`: print

  ```text
  SLUG='local'
  TICKET='<ticket>'
  BABYSIT_PROJECT_HOME='.babysit'
  ```

## Not covered here

These need a terminal or a server this project does not have. Say "not
available without a terminal" and, when the effect is just a file or a
question, do that part by hand and say so:

- `bbs check …`, `bbs update`, `bbs dashboard`: they execute commands or check
  the binary. If the project has another way to run its checks (a preview, CI),
  use that and point the check's `log_path` at what it produced; otherwise
  record the check under `limitations`.
- `bbs ticket approval publish|await`: ask the person in this chat and record
  their answer in `TH/index.json` (`pointers.design_approved`) and the
  timeline instead of waiting on a dashboard.
- `bbs semantic-decision`: make the judgment yourself; write the request and
  the answers to `TH/evidence/decisions/<kind>.json`.
- `bbs team contract|integrate|land|release|evidence|batch|watch|adopt|complete|recap|report|log|hold|progress|inbox|resource|model|route` and `bbs team task
  show|list|ask|answer|abandon`: outside the local stand-in
  ([team.md](team.md) carries the Team commands it does implement).
- `bbs contract …`, `bbs secrets …`, `bbs release …`, `bbs changelog …`,
  `bbs config workspace …`: outside one ticket's run.
