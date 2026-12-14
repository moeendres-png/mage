# Integration PR triage (advisory only)

For moeendres-png/mage, targeting claude/xmage-mp-candidate-20260929.
Prepared against master 16dc17ea753a78bb694148b9af307e4d37dd2fad. The public
snapshot (14 Dec 2026) is a test fixture, never current status. Python 3.10+,
standard library only. Run from this directory:

* python3 -B check.py: offline replay of six reduced GitHub API snapshots and
  17 negative controls. No checkout, build, account, or write access needed.
* python3 -B mage_ci.py: optional one-shot read-only public GitHub REST scan.
  No credential needed. Use after events, not in a polling loop. Anonymous
  quotas, network failures or missing fields can make the report incomplete.
  Exit code is not a PR decision. Never add this to required checks.

The output labels the initial time, PR, hold/review, head and base, GitHub
metadata state, and matching run IDs/attempts. A matching positive job is
rechecked against the PR. NO_MAVEN_RUN does not diagnose the cause. Check
base filters and trigger type before retrying. Do not retry deterministic
failures unchanged, infer that another PR covers these changes, or mark
unknown, cancelled, skipped or missing checks green. Prioritize base failures.

MAVEN_JOB_REPORTED_SUCCESS means only GitHub reported success for the expected
workflow path, event, association, job and step names. It cannot verify
commands, test coverage, trusted qualification, permissions, repository
protections or review. Check actual workflow contents, checkout SHA and final
reactor summary manually. A preliminary BOM validation can say BUILD SUCCESS
even when the full reactor fails. Recheck all gates on the latest head/base
before action. Draft restrictions and separate owner approvals still apply.
No workflow, dispatch, repository update or merge is performed by this tool.
