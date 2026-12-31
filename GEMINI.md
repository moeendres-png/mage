# XMage fork: Antigravity entrypoint

Read `AGENTS.md` first; it is binding. You are one of the two equal frontier agents here: decide, build,
review and merge on your own within it.

## Build, test & quota-efficiency guardrails

- **Isolated Maven repo:** Always build feature branches with
  `-Dmaven.repo.local=<parent>/m2-mage` so CPL's pinned artifacts in `~/.m2` stay intact. Never
  switch the working branch to build a CPL pin — use a detached `../xmage-pin` worktree instead.
- **600 s remote-VM cap & UTF-8:** Run `Mage.Tests` with
  `LC_ALL=C.UTF-8 mvn -B -ntp -Dmaven.repo.local=<parent>/m2-mage -pl Mage.Tests test -DforkCount=2 -DreuseForks=true`
  on an idle machine (never parallel to CPL simulations or `pytest --shards=4`). Wait in one
  background command (`NotificationTimeoutSeconds`) without polling.
- **Target & turn-control pitfalls (learned from PR #95):**
  - Prefer `getSourcePermanentOrLKI(game)` before `getSourceObject(game)` when determining who
    controls a permanent-sourced ability (handles stolen permanents via LKI instead of owner).
  - Always guard turn-control entry (`takeControlUnderPlayerStart`) with null and `isInGame()` checks
    for multiplayer leave-the-game edge cases, and reset `commandedByPlayerId` when a spell resolves.
- **Quota efficiency:** Run targeted `-Dtest=<Class>` while iterating; run the full `Mage`,
  `Mage.Tests`, and `Mage.Verify` suites once on the exact candidate head before merging. Bundle
  engine changes before repinning CPL (`docs/claude/REPIN_RUNBOOK.md`).
