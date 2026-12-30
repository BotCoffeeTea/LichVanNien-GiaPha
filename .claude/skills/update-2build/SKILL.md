---
name: update-2build
description: "Check the 2build skills installed in .claude/skills against upstream 2found/2build (its VERSION file and file list) and report the installed version as current when nothing changed. When upstream changed, list the skill files that are new, changed or removed and fetch the changed ones into .claude/skills, keeping each skill's references, workflows and scripts together and leaving local additions alone. Compare the installed files against the recorded upstream blob hashes to report locally edited files and missing files. Use when asked to update or check for updates of the 2build skills."
---
# update-2build

No shell is needed: every step is a web fetch, a browser hash, or a project
file write. `--check` only reports; without it the changed files are fetched.

## 1. Read the baseline

Read `.claude/skills/upstream.json`: `repo`, `version`, `tag`, `commit`,
`hashes` (every upstream-installed file, relative to `.claude/skills/`, mapped
to the git blob SHA-1 of the upstream content it was installed from),
`local_extras` (skill folders only local: `bbs-local`, `update-2build`) and
`local_edits` (installed upstream files whose local edit must survive an
update, each with its `path` and `marker`). If the file is missing, say so and
stop; change nothing.

## 2. Ask upstream what it has

- **Version:** `web_fetch https://raw.githubusercontent.com/2found/2build/main/VERSION`
  and trim whitespace.
- **Main commit:** `web_fetch https://api.github.com/repos/2found/2build/git/ref/heads/main`
  → `object.sha` (if `object.type` is `tag`, follow `object.url` once and take
  its `object.sha`).
- **Tag for that version,** for the state file only:
  `https://api.github.com/repos/2found/2build/git/ref/tags/v<version>`; a 404
  means there is no tag yet, so record `main` and the commit.

If GitHub cannot be reached, say so and change nothing.

## 3. Compare

### 3a. Installed copy against the recorded hashes

List `.claude/skills/**` in the project (folders end with `/`). Drop folders,
`upstream.json`, and anything under a folder named in `local_extras`. From that
list and the keys of `hashes`:

- key in `hashes` but not on disk → **missing**;
- on disk but not in `hashes` → **unexpected local files** (left alone, listed
  in the report);
- on disk and in `hashes`, content different from the recorded hash →
  **locally edited**; split those into *in `local_edits`* (protected) and *not
  in `local_edits`* (an update overwrites them — say so in the report).

How to compare against the hash without a shell. A git blob hash is the SHA-1
of the text `blob <byte length>\0` followed by the file's exact bytes. Read the
file with `read_file` and hash its text in this chat's browser in one
`browse eval` call per skill folder: pass an object of `{path: text}` (lines
joined with `\n`, one trailing newline, as read) and run

```js
const enc = new TextEncoder();
async function blobHash(text) {
  const body = enc.encode(text);
  const head = enc.encode('blob ' + body.length + '\0');
  const buf = new Uint8Array(head.length + body.length);
  buf.set(head, 0); buf.set(body, head.length);
  const d = await crypto.subtle.digest('SHA-1', buf);
  return Array.from(new Uint8Array(d)).map((b) => b.toString(16).padStart(2, '0')).join('');
}
```

Return only `{path: hash}` (or the paths whose hash differs from the recorded
value), never the file text, so the check stays small. Confirm every mismatch
before calling it a local edit: a trailing-newline or line-ending difference in
how the text was handed over also changes the hash. Fetch the upstream copy at
`https://raw.githubusercontent.com/2found/2build/<commit>/.claude/skills/<path>`
and compare it with the installed text; only a real content difference is
locally edited — if it matches, the file is unmodified. For a file whose bytes
are not plain UTF-8 text, compare it with that upstream copy the same way and
say which files were compared that way.

### 3b. Upstream changes

When upstream `version` equals `version` and the main commit equals `commit`,
nothing changed on upstream: report current with the 3a lists, update
`checked_at` in the state file when the time is known, and stop.

Otherwise read the changes between the two commits:

`web_fetch https://api.github.com/repos/2found/2build/compare/<commit>...<main sha>`

If the response is cut off, read on with `offset`. Each entry in `files` has a
`filename`, `status` (`added`, `modified`, `removed`, `renamed`) and the blob
`sha` of the new content; a rename also carries `previous_filename`. Keep only
names starting with `.claude/skills/`, drop that prefix, treat a rename as its
old path removed and new path added, and ignore anything under `local_extras`.
If the response says `identical`, or nothing under `.claude/skills/` is listed,
no skill changed on upstream either: report current and stop (recording the new
version and commit as in step 5).

Sort the result into three lists: **new** (`added`), **changed** (`modified`),
**removed** (`removed`).

## 4. Apply (skip when `--check`)

Work one skill folder at a time, so its references, workflows and scripts land
together: group the lists by the first path segment (the skill folder, or
`references` for the shared references) and finish every file of one group
before starting the next.

With `RAW = https://raw.githubusercontent.com/2found/2build/<main sha>/.claude/skills/`:

- **new** → `download_file` from `RAW<path>` to `.claude/skills/<path>`.
- **changed** → `delete_file` `.claude/skills/<path>`, then `download_file` from
  `RAW<path>` to the same path (a raw download keeps the bytes exact; never
  retype code through the context). An update **overwrites** a locally edited
  file this way unless its path is listed in `local_edits`: list every changed
  file that 3a found locally edited but not in `local_edits` under
  `overwritten without a local_edits entry` in the report, so the person can
  add it to `local_edits` (or back up the edit) and nothing is lost.
- **removed** → `delete_file` `.claude/skills/<path>`.
- **missing** (from 3a) → `download_file` from
  `https://raw.githubusercontent.com/2found/2build/<commit>/.claude/skills/<path>`.

Never write outside `.claude/skills/` and never touch `local_extras`. A failed
download stops the run: name the file, leave the state file at the old version,
and say the install is half applied and that running again completes it.

Re-apply the `local_edits` after the files are in. For
`references/preamble.md` the marker is `bbs-local`: check the file for it; when
it is missing, put this paragraph right after the one that starts
``If `bbs` is missing from PATH,``, keeping one blank line between them:

```markdown
In a project that has `.claude/skills/bbs-local` and no shell to run `bbs` in,
that skill is the stand-in: load it and carry out each `bbs` command with your
file tools against `.babysit/` in the project, printing the output it gives,
instead of reporting `BBS_DEGRADED`.
```

## 5. Record and report

Only after every file of step 4 succeeded, rewrite `.claude/skills/upstream.json`:
`version` = upstream version, `commit` = main sha, `ref` = `main` (and `tag` =
`v<version>` when that tag exists), `hashes` = the old map with `removed` paths
taken out, `new` paths added with their `sha` from the compare response, and
each `changed` path set to its new `sha`; `checked_at` = ISO time when the
session tells it; `local_extras` and `local_edits` stay as they are.

Report, in the user's language, one of:

- nothing changed:

  ```text
  2build skills are current: <version> (2found/2build main at <short sha>)
  locally edited (<n>): <paths, each marked in local_edits or NOT in local_edits; or none>
  missing (<n>): <paths or none>
  unexpected local files: <paths or none>
  ```

- updated:

  ```text
  2build skills updated: <old version> -> <new version> (2found/2build main at <short sha>)
  new (<n>):     <paths>
  changed (<n>): <paths>
  removed (<n>): <paths>
  missing refetched (<n>): <paths>
  locally edited (<n>): <paths, each marked in local_edits or NOT in local_edits; or none>
  overwritten without a local_edits entry: <paths or none>
  local edits protected: <local_edits paths>
  unexpected local files: <paths or none>
  local extras kept: bbs-local, update-2build
  ```

- `--check` with changes: the same lists under `update available:
  <old> -> <new>`, saying nothing was fetched.

Always list the `local_edits` paths and state that an update overwrites a
locally edited upstream file unless its path is listed there (the listed edits
are re-applied, as with the `bbs-local` paragraph in `references/preamble.md`).
For a locally edited file that is not in `local_edits`, tell the person to add
its path there if they want it kept. Mention that a new chat (or restart)
loads the updated skills.
