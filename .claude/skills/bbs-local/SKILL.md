---
name: bbs-local
description: "Local stand-in for the bbs command when there is no terminal. Use at the start of any 2build skill in this project (autopilot, plan-draft, design-ui, implement, review-pr, qa, triage, ...) whenever a skill says to run `bbs ...`: carry the command out with your file tools, keep the ticket files, checkpoint.json, verification receipts and timeline under .babysit/ in the project, and print the output the skill expects."
---
# bbs-local

This agent has no shell, so the `bbs` binary is not on PATH. `bbs-local` is its
stand-in in this project: you carry out each `bbs` command with your file tools
against state under `.babysit/`, and print the output the calling skill reads.
Do not report `BBS_DEGRADED` here, and never say the `bbs` binary ran.

Before the first `bbs` call in a session read
[references/commands.md](references/commands.md) for the command at hand and
[references/layout.md](references/layout.md) for every file and field it
touches; before the first `bbs team` command read
[references/team.md](references/team.md), which covers the Team commands this
stand-in carries out and their state under `.babysit/team/`.

## How every call works

1. **Find the ticket.** The id named in the request, else the `TICKET=` printed
   earlier in this session, else the only folder under `.babysit/tickets/`
   whose `index.json` status is not `done` or `cancelled`. When there is none
   and the skill asks for a ticket, run
   `bbs ticket ensure --no-branch --from-input "<the ask, one line>"` as
   commands.md describes it. Print `TICKET=<id>` once so later steps carry it.
2. **Do the command** exactly as commands.md says: read or write the named
   files with the file tools. One writer per file. Append to `timeline.jsonl`
   only by adding lines at its end, never by rewriting it.
3. **Print the command's output** in the shape commands.md gives, with nothing
   else on those lines: a skill that parses `TICKET=`, `data.id`, `data.ready`
   or `schema_version` must read exactly those keys.
4. **Refuse out loud.** Where commands.md says a command refuses, print
   `error: <reason>` and stop the step the skill said to stop on failure. Never
   let a refused command look like it succeeded.
5. **Keep the board current.** After any command that creates a ticket or
   changes its status, step, gates or evidence, run
   `bbs ticket board --refresh`, so `.babysit/board.json` matches disk and the
   project's `index.html` shows the same state.

Every id, status, gate state, check and verdict you print comes from a file you
wrote or read this turn. If a command is not in commands.md, carry out its
visible effect by hand against layout.md and say in one line which command you
did that way; if it needs a shell (running tests, a build, a network check),
say plainly that it could not run and say what you observed instead. Never
invent evidence.

## A run, end to end

- **Entry:** `bbs skill enter --name <skill>` prints the session id and state
  echo; `bbs autopilot snapshot --json` prints the packet you resume from.
  Accept that packet only with `schema_version: 2` and `ok: true`; otherwise
  read the ticket files themselves.
- **Status moves:** `bbs ticket set-status in_progress` at entry,
  `in_review` with the handoff, `blocked` on a terminal `BLOCKED`. Nothing
  else changes status.
- **Milestones:** `bbs autopilot checkpoint --refresh` after planning, after
  implementation, after fixes and at each gate verdict, so the checkpoint on
  disk always names the current step.
- **Gates:** `bbs autopilot verification begin --gate review-pr|qa` before the
  gate runs, `bbs autopilot verification record --attempt <id> --file
  <results.json>` after it, then `bbs ticket readiness --action review --json`
  and require `data.ready: true`.
- **Exit:** `bbs skill exit --invocation <SESSION_ID> --outcome <outcome>`,
  then print the completion status block the preamble asks for:

```text
STATUS: DONE | DONE_WITH_CONCERNS | BLOCKED | NEEDS_CONTEXT
VERDICT: <the skill's verdict>
SUMMARY: <1-2 sentences>
CLEANUP: <owned processes stopped and verified; shared ones retained>
NEXT: <the exact remaining action>
```

`NEEDS_CONTEXT` and `BLOCKED` add `REASON:`, `ATTEMPTED:` and
`RECOMMENDATION:` lines. The block is printed, never written into state as a
substitute for the receipt a gate needs.

## Resume in a new chat

A cold session has only these files. Find the ticket (above), read
`checkpoint.json`, `requirement.md`, `plan.md` when present, the latest entry
of `handoffs/` and the tail of `timeline.jsonl`. `checkpoint.step` names the
step to continue from, `checkpoint.next` the next action,
`active_attempt_id` a gate that was begun and not yet recorded. Run
`bbs autopilot snapshot --json` and continue from `data.run`, never from
memory of an earlier chat. A checkpoint whose `ticket` does not match the
resolved ticket is not resumed: report both ids and reset it with
`bbs autopilot clear <ticket>`.

## Limits

- State lives in this project (`.babysit/`), not in `~/.babysit/`, and is plain
  JSON a person can read. Paths in output are project-relative. Never write
  secrets or credentials into it.
- Team commands: [team.md](references/team.md) carries `team task
  create|launch|built|done`, `team next`, `team snapshot`, `team readiness`
  and `team bind`, with project, bindings and task state under
  `.babysit/team/projects/<parent>/`. Phase gate evidence is recorded on the
  phase ticket with the existing verification commands. The rest of the Team
  commands — `contract`, `integrate`, `land`, `release`, `evidence`, `batch`,
  `watch`, `adopt`, `complete`, `recap`, `report`, `log`, `hold`, `progress`,
  `inbox`, `resource`, `model`, `route`, `task show|list|ask|answer|abandon` —
  are outside the stand-in; say so plainly.
- The 2build skills also call `bbs check` (which runs tests and builds) and
  approval, release, contract and secrets commands. commands.md covers the
  ticket and gate commands one ticket's run needs and says what to do for the
  rest: state that they need a terminal rather than inventing a run.
