# bbs-local Team commands

The team skills drive a phased project with `bbs team …`. This is the part of
that command set the local stand-in carries out, with the same rules as
`references/commands.md`: read or write files under `.babysit/`, print the
fields the skills parse, refuse out loud (`error: <reason>`).

A parent ticket is the project; phases and their tickets are ordinary tickets
under `.babysit/tickets/`. Team state lives beside them in `.babysit/team/`
(tree and field shapes: [layout.md](layout.md#babysit-team)).

**Outside this stand-in** (say so plainly and do the visible part by hand):
`team contract`, `integrate`, `land`, `release`, `evidence`, `batch`, `watch`,
`adopt`, `complete`, `recap`, `report`, `log`, `hold`, `progress`, `inbox`,
`resource`, `model`, `route`, and `task show|list|ask|answer|abandon|built`.
Because `integrate`, `land` and `release` are outside, a phase counts as
**delivered** here once its seed tickets are finished and its phase ticket has
both gates passed; snapshot, readiness and next all use that local meaning and
say it in `notes`.

Phase gate evidence is not a separate store: it is recorded on the **phase
ticket** with the existing verification commands
(`BABYSIT_TICKET=<phase ticket> bbs autopilot verification begin --gate
review-pr|qa …` then `record`), exactly as `bbs ticket readiness` reads it.

## Resolving the project

`<parent>` is the parent ticket id. Its state is the folder
`.babysit/team/projects/<parent>/`. A task named by `--ticket` belongs to the
project whose `bindings.json` binds that ticket as a phase ticket or a seed
ticket; failing that, the project named by `BABYSIT_TICKET` when its folder
exists; failing that, the ticket is its own project key. When a command names
`<parent>` with no state folder: print
`error: unknown project <parent> (no .babysit/team/projects/<parent>)` and
change nothing, except `bind`, which creates the folder.

Ticket helpers used below are the ones in `commands.md`: `ticket readiness`
(computes gates from verification receipts), `autopilot verification begin` and
`record`, `autopilot checkpoint --refresh`, `ticket board --refresh`.

## `bbs team bind <parent> --phase <id> --child <ticket>` and `bbs team bind <parent> --seed <key> --child <ticket>`

Exactly one of `--phase` or `--seed`, with `--child`; else
`error: bind needs --phase <id> or --seed <key> with --child <ticket>`.

1. Load or create `.babysit/team/projects/<parent>/bindings.json`.
2. When `project.json` exists in that folder, `--phase` must name one of its
   `phases[].id` and `--seed` one of its `seeds`; else
   `error: unknown phase <id>` / `error: unknown seed <key>` and change nothing.
   Without `project.json`, record the binding anyway (bindings then carry only
   phase ids; snapshot lists the missing contract as a problem).
3. The child ticket folder must exist (`error: unknown ticket <ticket>`).
4. A ticket holds one binding: when it is already bound to a different phase
   or seed, print `error: <ticket> is already bound to <kind>:<id>`. Binding
   the same pair again is idempotent.
5. Write the binding and print:

```text
PARENT=<parent>
BOUND=<phase:<id>|seed:<key>>=<ticket>
```

`bind` does not write ticket metadata; a child's parentage is not stored on
its ticket (the stand-in's `ticket init` takes no `--parent`).

## `bbs team task create <foreman> --ticket <ticket> --kind <kind> --spec-file <path>`

`--kind` is required (`error: --kind is required`) and so is `--spec-file`
(`error: --spec-file is required`); the spec file must exist
(`error: spec file <path> not found`).

Refusals the team rules state:

- `--kind phase` on a phase whose bound seed tickets number more than one:
  `error: phase <id> has more than one ticket; --kind phase is refused`
  (a multi-ticket phase keeps an integration worker).

Create `task-` + 8 lowercase hex, unique under the project's `tasks/`, and
write its file from layout.md with `state: "created"` and the `spec_path`
given (project-relative). Append the new id to `.babysit/team/projects/<parent>/tasks.json`
(`{"tasks": ["task-…", …], "updated_at": "…"}`, creating the file when it is
missing) so the Team page can list the tasks without a directory listing.
Print only:

```text
TASK=task-…
```

## `bbs team task launch <task> --agent <agent> --worktree <path> --profile <profile> --complexity <simple|normal|hard> --phase-class <normal|critical|design> [--hard-reason <r>] [--skill autopilot] [--model M] [--effort E] [--terminal H]`

1. Find the task file anywhere under `.babysit/team/projects/*/tasks/`
   (`error: unknown task <task>`). Refuse while it has an open dispatch:
   `error: dispatch <id> is still open for task <task>`.
2. `--complexity hard` needs a reason: `error: --complexity hard needs --hard-reason`.
3. For a `repair` or `redirect` task, any route flag left out is taken from
   the ticket's recorded route (`worker_agent`, `worker_model`,
   `worker_effort` on its `index.json`, and the last launch of a task for the
   same ticket); a `ticket` or `phase` launch with the flags pins them on the
   ticket the first time. Without any route to follow print
   `error: no route recorded for ticket <ticket>`.
4. Append a dispatch: id `dsp-` + 8 lowercase hex, `state: "open"`, the route
   (`agent`, `worktree`, `profile`, `complexity`, `phase_class`, `hard_reason`,
   `skill`, `model`, `effort`, `terminal`), `launched_at`. Set the task
   `state: "launched"`. Append `task_launch` to the ticket's timeline.
5. There is no Orca terminal here: nothing is spawned. The worker's assignment
   is run by this chat or a new one (the spec file and the ticket carry it),
   and reports with `bbs team task done`. Print:

```text
TASK=task-…
DISPATCH=dsp-…
VERIFICATION=matched
ADMISSION=local
```

`VERIFICATION=matched` means the route was valid; `ADMISSION=local` means the
stand-in accepted the launch without a machine resource queue.

## `bbs team task built <task> --dispatch <id>`

Phase sessions report twice. Record `built` on the open dispatch (no state
change, print `TASK=<task>`, `DISPATCH=<id>`, `BUILT=recorded`); to pass it on
a `phase` task the ticket must already have passed the ticket readiness check,
else `GATE=not-ready` with `REASONS:`, exactly as `task done` below.

## `bbs team task done <task> --dispatch <id> --outcome succeeded|failed --summary "<text>" [--report-path <p>] [--files-modified <p>] [--no-gate "<why>"] [--artifacts <paths.json>]`

1. Find the task and its open dispatch (`error: unknown task <task>`,
   `error: unknown dispatch <id>`, `error: dispatch <id> is not open`).
   A repeated report identical in outcome and summary returns the same output
   without writing again; a contradicting report for the same dispatch prints
   `error: contradicting report for dispatch <id>`.
2. For `--outcome succeeded`, gate by kind:
   - `ticket`, `repair`, `redirect`: the assignment ticket must pass
     `bbs ticket readiness --action review` (both gates recorded with outcome
     `passed`, no open attempt). When it does not and no `--no-gate` was given,
     print `GATE=not-ready` and `REASONS: <blockers>` and record nothing.
   - `phase`: the phase ticket must pass the same readiness **and** every seed
     ticket bound to that phase must already have a succeeded report; else
     `GATE=not-ready` with the reasons.
   - any other kind (`design`, `phase-qa`, `product-review`, `release`,
     `handover-fix`, …): ungated.
   - With `--no-gate "<why>"`: skip the check and print `GATE=skipped: <why>`
     (the skills accept a gate that was deferred or skipped this way; record
     the same text on the report).
   - `--outcome failed` is always recorded as reported.
3. Record the report on the dispatch (`outcome`, `summary`, `report_path`,
   `files_modified`, `artifacts`, `gate`, `at`), set the dispatch
   `state: succeeded|failed` and the task `state: done|failed`; append
   `task_done` to the assignment ticket's timeline. A succeeded report also
   records the ticket's `checkpoint.next` as left by the worker (refresh the
   checkpoint first with the existing `autopilot checkpoint --refresh`).
4. Print:

```text
TASK=task-…
DISPATCH=dsp-…
OUTCOME=succeeded|failed
STATE=done|failed
```

## Phase and project state (shared by snapshot, readiness, next)

For one project folder:

- Phases come from `project.json` when it exists (its `phases` array, in
  order); otherwise from the ids in `bindings.json` (`phases` first, then
  `seeds`) with empty `seeds` and `release: "none"`, and `project.json`'s
  absence is a problem.
- A phase's **phase ticket** is `bindings.phases[phase.id]`; its seed tickets
  are `bindings.seeds[key]` for the phase's `seeds`.
- A seed ticket is **finished** when a task in this project whose `ticket` is
  that ticket has a succeeded report (task `state: "done"`). Its last task is
  the most recently updated task for the ticket; an open dispatch on it means
  the worker is still running.
- A ticket's **gates** are the newest receipt per gate (`review-pr`, `qa`) in
  that ticket's `verification/receipts/`, the same rule as `ticket readiness`;
  an open attempt makes that gate `open`. It is **verified** when both gates
  are `passed` and no attempt is open.
- A phase's **state**: `pending` (no phase ticket or no ticket folder),
  `building` (some seed ticket unfinished or unbound), `built` (every seed
  ticket finished, phase ticket not verified), `delivered` (every seed ticket
  finished and the phase ticket verified). `landed` and `released` are not
  distinguished locally: those commands are outside the stand-in.

Readiness inputs per action (the reasons name each unmet one):

| Action | Ready when |
|--------|------------|
| `dispatch` | the phase ticket is bound and exists, every seed of the phase is bound, and every earlier phase is `delivered` |
| `integrate` | every seed of the phase is finished and every earlier phase is `delivered` |
| `land` | same inputs as `integrate` |
| `release` | the phase is `delivered` and its contract `release` is not `none` |
| `finish` | every phase is `delivered` (no `--phase` needed) |

## `bbs team readiness <parent> --action dispatch|integrate|land|release|finish [--phase <id>] --json`

`--action` and `--json` are given. Unknown action or unknown phase:
`error: unknown action <action>` / `error: unknown phase <id>`. Without
`--phase` and with an action other than `finish`, print
`error: --phase <id> is required for <action>`. Compute the phase object and
the reasons above and print:

```json
{"ok": true, "data": {"project": "bs-…", "action": "dispatch", "ready": false, "reasons": ["phase p1: phase ticket is not bound"], "phase": {"id": "p1", "title": "…", "release": "none", "phase_ticket": null, "state": "pending", "seeds": [], "gates": {"review-pr": "none", "qa": "none"}, "verified": false, "ready": {"dispatch": false, "integrate": false, "land": false, "release": false}}}}
```

For `finish` the `phase` field is `null` and `reasons` lists each phase not
delivered. `ready` is true only when `reasons` is empty.

## `bbs team snapshot <parent> --json`

Print one JSON object built from the same facts:

```json
{
  "ok": true,
  "data": {
    "schema_version": 2,
    "project": "bs-…",
    "contract": {"present": true, "audience": "…", "outcome": "…", "non_goals": [], "artifacts_only": false, "deadline": null},
    "coverage": [{"criterion": "AC1", "owner": "tasks", "tickets": ["bs-…"], "done": false}],
    "finished_tickets": ["bs-…"],
    "evidence": [{"ticket": "bs-…", "gate": "qa", "outcome": "passed", "recorded_at": "…"}],
    "blockers": ["bs-…: task task-… failed: <summary>"],
    "delivery": {"mode": "local", "integrate": "outside stand-in", "land": "outside stand-in", "release": "outside stand-in"},
    "phases": [
      {"id": "p1", "title": "…", "release": "none", "phase_ticket": "bs-…", "state": "building",
       "seeds": [{"key": "tasks", "ticket": "bs-…", "status": "in_progress", "finished": false, "task": "task-…", "task_state": "launched"}],
       "gates": {"review-pr": "none", "qa": "none"}, "verified": false,
       "ready": {"dispatch": false, "integrate": false, "land": false, "release": false},
       "reasons": {"integrate": ["seed tasks: bs-… is not finished"]}}
    ],
    "releases": [],
    "problems": ["project.json missing — seeds, criteria and release modes unknown"],
    "notes": ["integrate, land, release, evidence, batch and complete are outside the local stand-in"],
    "observed_at": "2026-01-15T11:30:00Z"
  }
}
```

`coverage` is empty without a contract; with one, each criterion is `done` when
every ticket of its owner seed is finished and that seed's phase is delivered.
`blockers` lists each failed task on a seed ticket and any ticket whose status
is `blocked`. `problems` names structural gaps (no `project.json`, an unbound
phase or seed, a seed ticket whose phase ticket is missing). `observed_at` is
filled when the session tells the time; leave it out otherwise. Without
`--json`, print the same JSON.

## `bbs team next <parent>`

One read that names the first step the lead should take. Print the lines that
apply, in this order, and nothing after them:

1. A `phase` task with an open dispatch: `PHASE=<id>`, `NEXT=wait`,
   `TASK=<task>`, `REASON=phase session is open`.
2. For the first phase not `delivered`:
   - `pending`: `PHASE=<id>`, `NEXT=open`, `REASON=<phase ticket not bound |
     phase ticket folder missing | seed <key> is not bound>`.
   - `building`: for its seed tickets in contract order: an unbound seed →
     `NEXT=open` with `REASON=seed <key> is not bound`; a ticket with no task or
     a `created` task → `NEXT=dispatch`, `TICKET=<t>`, `TASK=<task or none>`;
     an open dispatch → `NEXT=wait`, `TICKET=<t>`, `TASK=<task>`, `REASON=worker
     is running`; three failed reports on the ticket → `NEXT=blocked`,
     `TICKET=<t>`, `REASON=three reported failures`; a failed report →
     `NEXT=repair`, `TICKET=<t>`, `TASK=<task>`, `REASON=<last summary>`.
     Always `PHASE=<id>` first.
   - `built`: `PHASE=<id>`, `NEXT=review-qa`, `TICKET=<phase ticket>`,
     `REASON=phase gates not recorded: <missing gates>` (the phase QA runs
     `review-pr` and `qa` and records them with the verification commands).
   - `delivered`: go on to the next phase.
3. Every phase delivered: `NEXT=finish`, `REASON=all phases delivered`;
   then the note `NOTE=integrate, land, release, evidence, batch and complete
   are outside this local stand-in`.

If any step above applies, print only the first one and stop (except the
`NOTE` line with step 3). A refusal prints `error: …`.

## What a later chat reads

Everything a resume needs is on disk: `.babysit/team/projects/<parent>/`
(`project.json`, `bindings.json`, `tasks.json`, `tasks/`) plus the tickets
under `.babysit/tickets/`. When `tasks.json` is missing, rebuild it from the
files in `tasks/` with the file tools before reading task state — the Team
page (`team.html?id=<parent>`) can read only what `tasks.json` lists. A new
chat starts with `bbs team next <parent>` and
`bbs team snapshot <parent> --json`, then picks up the named step; never
replay a dispatch whose report is recorded.
