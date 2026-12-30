# bbs-local state layout

Everything lives under `.babysit/` at the project root. Paths written or printed
are relative to the project root. All files are UTF-8 JSON or Markdown; JSON is
pretty-printed with two-space indentation.

```text
.babysit/
├── board.json                     summary of every ticket for index.html
├── sessions/
│   └── <session-id>.json          one per `skill enter`, closed by `skill exit`
├── analytics/
│   └── skill-usage.jsonl          append-only: one row per enter and exit
├── team/
│   └── projects/<parent>/         Team project: contract, bindings, tasks
└── tickets/
    └── <ticket>/
        ├── index.json             ticket metadata (the only status holder)
        ├── requirement.md         verbatim ask, write-once
        ├── design.md              optional, owner skill's spec
        ├── plan.md                optional, owner skill's plan
        ├── manifest.md            optional
        ├── handoffs/              append-only briefs, 001-<skill>.md …; LATEST names the newest
        ├── verdicts/<skill>.md    a skill's own status block
        ├── reviews/<skill>.md     a gate's report on someone else's work
        ├── evidence/<skill>/…     logs, screenshots, data
        ├── verification/
        │   ├── attempts/<attempt-id>.json
        │   └── receipts/<attempt-id>.json
        ├── checkpoint.json        workflow-step state, owned by `autopilot`
        ├── timeline.jsonl         append-only events, oldest first
        └── archive/               cleared checkpoints
```

Ids: `bs-` + 8 lowercase hex for a ticket, `se-` + 8 lowercase hex for a
session, `va-` + 8 lowercase hex for a verification attempt, `snap-` + 8
lowercase hex for a snapshot. Never reuse an id already present on disk.

Timestamps: ISO-8601 UTC (`2026-01-15T09:30:00Z`). When the session does not
tell you the current time, leave `ts` out of the row instead of inventing a
date; rows stay in the order written.

Rules: `timeline.jsonl` and `skill-usage.jsonl` only grow (append a line; never
rewrite). `requirement.md` is written once. Every other file has one owning
command, listed in commands.md. A gate's `verdicts/<gate>.md` is projected by
`verification record`, never written with `set-verdict`. `board.json` is only
written by `ticket board --refresh`, which rebuilds it from the ticket files —
never edit it by hand.

## index.json

All fields optional except `id`; do not drop fields you did not set.

```json
{
  "id": "bs-1a2b3c4d",
  "title": "One line title",
  "status": "triage",
  "phase": "",
  "origin": {"type": "standalone"},
  "pointers": {"requirement": "requirement.md"},
  "labels": [],
  "created_at": "2026-01-15T09:30:00Z",
  "updated_at": "2026-01-15T09:30:00Z"
}
```

- `status` enum, the only values accepted: `triage`, `backlog`, `planned`,
  `decomposed`, `in_progress`, `in_review`, `done`, `blocked`, `cancelled`,
  `duplicate`. `done_at` is stamped the first time status becomes `done`.
- `phase` names the skill that last set it (e.g. `plan-draft`, `implement`).
- `pointers` holds `requirement`, `plan`, `design`, `manifest`, `pr`, and
  small flags as strings (`"design_approved": "true"`).
- `origin.type`: `standalone` unless the ticket was created another way.

## checkpoint.json

Owned by `bbs autopilot checkpoint --refresh`; skills never hand-edit it.

```json
{
  "schema_version": 2,
  "ticket": "bs-1a2b3c4d",
  "mode": "build",
  "step": "plan",
  "next": "seed plan.md, then implement",
  "revision": 2,
  "updated_at": "2026-01-15T10:05:00Z",
  "base_branch": "main",
  "starting_head": "",
  "active_attempt_id": null,
  "gates": {"review-pr": "none", "qa": "none"},
  "notes": {},
  "cleanup": []
}
```

- `mode`: `build` when `requirement.md` exists and `plan.md` does not,
  `implement` when `plan.md` exists, `verify` when neither does.
- `step`: the workflow step in progress (short slug: `init`, `plan`,
  `design`, `implement`, `review`, `qa`, `handoff`).
- `next`: one line the next session can act on.
- `active_attempt_id`: the open gate attempt, or `null`.
- `gates`: per gate `none`, `open`, `passed`, `blocked` or `limited`, taken from
  the latest receipt and open attempt on disk.
- `notes`: free-form facts a resume needs (baseline, decisions, paths);
  `cleanup`: external processes or resources started and still owned.

## verification/attempts/<attempt-id>.json

```json
{
  "id": "va-5e6f7a8b",
  "gate": "review-pr",
  "ticket": "bs-1a2b3c4d",
  "state": "open",
  "revision": 1,
  "opened_at": "2026-01-15T11:00:00Z",
  "closed_at": null,
  "session_id": "se-…",
  "owner": "the-worker-id-that-ran-the-gate",
  "handle": "the-session-or-dispatch-id",
  "transport": "freemilk",
  "harness": "freemilk",
  "subject": {"requirement": "requirement.md", "plan": "plan.md"}
}
```

`state`: `open` → `recorded`, or `failed` through `attempt update`. `subject`
records what the gate was run against (the pointers and `starting_head` that
existed when it began), for the audit trail only.

## verification/receipts/<attempt-id>.json

Written once by `verification record`; immutable afterwards.

```json
{
  "id": "va-5e6f7a8b",
  "gate": "review-pr",
  "ticket": "bs-1a2b3c4d",
  "recorded_at": "2026-01-15T11:20:00Z",
  "outcome": "passed",
  "checks": [{"argv": ["actual", "check"], "cwd": ".", "exit_code": 0, "log_path": "evidence/review-pr/check.log"}],
  "unresolved_findings": [],
  "limitations": []
}
```

`outcome`: `passed` (every check exit 0, no unresolved finding, no
limitation), `blocked` (a check failed or an unresolved finding remains),
`limited` (no failure, but a required check could not run).

## results.json (input to `verification record`)

Exactly three keys, no others:

```json
{
  "checks": [{"argv": ["string"], "cwd": ".", "exit_code": 0, "log_path": "evidence/qa/run-1.log"}],
  "unresolved_findings": [],
  "limitations": []
}
```

`checks` needs at least one entry; `argv` is a non-empty list of strings,
`exit_code` an integer, `log_path` a non-empty file that exists. `cwd` is `.`
or a project path that exists. A finding or limitation is a non-empty string
or an object describing it.

## sessions/<session-id>.json

```json
{
  "version": 1,
  "session_id": "se-…",
  "skill": "autopilot",
  "ticket": "bs-1a2b3c4d",
  "invoker": "developer",
  "started_at": "2026-01-15T09:30:00Z",
  "last_seen_at": "2026-01-15T09:30:00Z",
  "ended_at": null,
  "outcome": null
}
```

## analytics/skill-usage.jsonl

One JSON object per line, appended:

```json
{"ts":"2026-01-15T09:30:00Z","skill":"autopilot","event":"start","session":"se-…","ticket":"bs-…"}
{"ts":"2026-01-15T09:32:00Z","skill":"autopilot","event":"finish","session":"se-…","outcome":"success"}
```

## timeline.jsonl

One JSON object per line, oldest first, appended by every command that changes
the ticket. Core fields: `ts` (optional, see above), `ticket`, `event`,
`actor` (`bbs-local`, or the skill name when a skill's own action is logged),
plus event details:

```json
{"event":"created","actor":"bbs-local","input":"<one-line ask>"}
{"event":"status_set","actor":"bbs-local","from":"triage","to":"in_progress"}
{"event":"checkpoint_refreshed","actor":"bbs-local","revision":2,"step":"implement"}
{"event":"verification_begin","actor":"bbs-local","gate":"review-pr","attempt":"va-5e6f7a8b"}
{"event":"verification_record","actor":"bbs-local","gate":"review-pr","attempt":"va-5e6f7a8b","outcome":"passed"}
```

Read a bounded slice (the last 20 lines) unless the whole file is short.


## board.json

A flat summary of every ticket under `.babysit/tickets/`, rebuilt from those
files by `bbs ticket board --refresh`. `index.html` at the project root fetches
this file and draws it as a board, so it must stay readable without a server.

```json
{
  "version": 1,
  "updated_at": "2026-01-15T11:25:00Z",
  "tickets": [
    {
      "id": "bs-1a2b3c4d",
      "title": "One line title",
      "status": "in_progress",
      "phase": "implement",
      "mode": "implement",
      "step": "implement",
      "next": "run the qa gate",
      "updated_at": "2026-01-15T11:20:00Z",
      "active_attempt": {"id": "va-5e6f7a8b", "gate": "qa"},
      "gates": {
        "review-pr": {
          "state": "passed",
          "outcome": "passed",
          "attempt_id": "va-1a2b3c4d",
          "recorded_at": "2026-01-15T10:40:00Z",
          "checks": 3,
          "unresolved_findings": 0,
          "limitations": 0,
          "receipt": "verification/receipts/va-1a2b3c4d.json"
        },
        "qa": {"state": "open", "outcome": null, "attempt_id": "va-5e6f7a8b", "recorded_at": null, "checks": 0, "unresolved_findings": 0, "limitations": 0, "receipt": null}
      },
      "last_evidence": {
        "kind": "verification",
        "gate": "review-pr",
        "outcome": "passed",
        "at": "2026-01-15T10:40:00Z",
        "checks": 3,
        "unresolved_findings": 0,
        "limitations": 0,
        "path": "verification/receipts/va-1a2b3c4d.json"
      }
    }
  ]
}
```

- `tickets` is sorted by `updated_at`, newest first. `phase`, `mode`, `step`
  and `next` come from `index.json` and `checkpoint.json` (`""` when absent).
- `gates.<gate>` is the newest receipt's outcome as `state`, or `open` for the
  open attempt, or `state: "none"` with nulls. `checks`, `unresolved_findings`
  and `limitations` are the receipt's counts; `0` when there is no receipt.
- `active_attempt` is the open attempt (`{"id", "gate"}`), else `null`.
- `last_evidence`: the newest receipt by `recorded_at` when any exists
  (`kind: "verification"`, with its counts and `path`); else the latest handoff
  named by `handoffs/LATEST` (`kind: "handoff"`, `skill`, `status`, `path`, and
  `at` when the timeline gives it); else the verdict named by the last
  `verdict_set` row in `timeline.jsonl` (`kind: "verdict"`, `skill`, `path`);
  else `null`.


<a id="babysit-team"></a>
## .babysit/team/

Team state for a phased project, one folder per parent ticket:

```text
.babysit/team/
└── projects/
    └── <parent>/
        ├── project.json           accepted project contract (phases, seeds, criteria)
        ├── bindings.json          phase and seed bindings to tickets
        ├── tasks.json             list of task ids
        └── tasks/
            └── <task-id>.json     one worker Task: route, dispatches, reports
```

### project.json

The accepted contract as the team skills define it (`version`, `audience`,
`outcome`, `non_goals`, `seeds`, `criteria`, `first_journey`,
`product_review`, `artifacts_only`, `deadline`, `phases`). `bbs team contract`
is outside the local stand-in, so this file is written from the approved
contract by hand; when it is absent the stand-in works from `bindings.json`
alone and lists the missing contract as a `problem`.

### bindings.json

```json
{
  "parent": "bs-…",
  "phases": {"p1": "bs-phase1", "p2": "bs-phase2"},
  "seeds": {"tasks": "bs-child1", "assignments": "bs-child2"},
  "updated_at": "2026-01-15T11:30:00Z"
}
```

A phase ticket is the ticket bound under a phase id; a seed ticket is the
ticket bound under a seed key. A ticket holds one binding.

### tasks.json

```json
{
  "tasks": ["task-1a2b3c4d", "task-5e6f7a8b"],
  "updated_at": "2026-01-15T11:35:00Z"
}
```

`team task create` appends each new task id here. The Team page
(`team.html?id=<parent>`) reads this list to know which
`tasks/<task-id>.json` files to fetch; other task commands leave it alone.

### tasks/<task-id>.json

```json
{
  "id": "task-1a2b3c4d",
  "project": "bs-parent",
  "ticket": "bs-child1",
  "kind": "ticket",
  "foreman": "lead-1",
  "state": "created",
  "spec_path": ".babysit/tickets/bs-child1/handoffs/001-spec.md",
  "dispatches": [
    {
      "id": "dsp-9f8e7d6c",
      "state": "open",
      "launched_at": "2026-01-15T11:35:00Z",
      "route": {"agent": "freemilk", "worktree": ".", "profile": "standard", "complexity": "normal", "phase_class": "critical", "hard_reason": "", "skill": "autopilot", "model": "", "effort": "", "terminal": ""},
      "report": null
    }
  ],
  "created_at": "2026-01-15T11:30:00Z",
  "updated_at": "2026-01-15T11:35:00Z"
}
```

`state` is `created`, `launched`, `done` or `failed`. Each dispatch is `open`,
`succeeded`, `failed` or `abandoned`, and a finished dispatch carries a
`report` (`outcome`, `summary`, `report_path`, `files_modified`, `artifacts`,
`gate`, `at`, and `built: true` for a phase session's first report). A task
has at most one open dispatch.
