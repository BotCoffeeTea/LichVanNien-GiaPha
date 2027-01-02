# BotAI Guardrails

## Budget policy

Read `policies/budget-policy.json` before every provider-related or execution-budget change. Current limits are:
- Budget mode: `free_only`; paid services, billing activation and larger paid runners are disabled.
- `max_parallel_tasks: 4` (policy ceiling, not the default Orchestrator worker count).
- `max_task_runtime_minutes: 30`.
- `max_repair_attempts: 3`.
- `max_evolution_cycles: 5`.
- `max_calls_per_run: 20`.
- `max_retries: 0`.
- `paid_fallback: false`.
- Stop when free quota is exhausted or free access cannot be verified.

The JSON policy file is authoritative. If its values differ from this reference, follow the current file and update this reference in the same change.

Never:
- Enable paid fallback.
- Add automatic billing or paid-provider switching.
- Retry provider calls automatically while `max_retries` is zero.
- Exceed concurrency, runtime, repair or evolution bounds.
- Hide quota exhaustion from the caller.
- Claim that local call caps guarantee provider-side free quota.

## Permissions

Read `policies/permissions-policy.json` before changing access or automation. Require explicit owner/operator approval for:
- Secrets or credentials changes.
- Billing/account plan changes.
- Repository permissions, branch protection or GitHub App access.
- Production resource mutation or destructive operations.
- Publishing a release or deploying.
- Merging a PR into `Main`.

Feature-branch edits/pushes and opening PRs do not grant merge, release or deployment authority. The default GitHub Actions token remains read-only; repository write actions must use an explicitly authorized mechanism.

## Secrets and data

- Never commit API keys, tokens, cookies, private keys or credentials.
- Never print secrets in logs, test snapshots or reports.
- Use environment variables or approved secret storage.
- Treat task prompts, results, workspace files and persistent memory as potentially sensitive.
- PersistentMemory is not encrypted by default. Do not store secrets or sensitive personal data in it.
- WorkspaceManager is not an execution sandbox. Do not run untrusted code merely because it is in a workspace.

## Provider behavior

Groq integration is optional and opt-in. A provider factory's `free_access_confirmed=True` argument represents operator confirmation; it is not an independent verification of account tier or remaining quota. Do not enable a provider or make a live network call during tests unless explicitly required and safely bounded.

## Safety defaults

- Fail closed on missing or invalid policy.
- Bound concurrency and resource use.
- Use finite timeouts for external I/O.
- Keep retries disabled unless a reviewed policy change explicitly allows bounded retries.
- Preserve auditability.
- Do not silently weaken validation or quality gates to make CI green.
- Never mark a task successful when a required operation failed or was skipped.
