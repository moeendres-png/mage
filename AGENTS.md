# XMage fork: rules for every agent

This fork is the only rules engine of
[Commander Playtest Lab](https://github.com/moeendres-png/commander-playtest-lab) (the Lab). The Lab
builds one exact commit of it, the pin (`primary_engine.commit` in the Lab's
`config/rules_engines.json`). `master` is not the pin and can lag far behind it: branch engine work
from the pin or from the current candidate named in the Lab's issues.

Issues, claims and decisions live in the Lab: read its `AGENTS.md`, the claim table in Lab issue
#1167 and the open pull requests before the first change.

## Who decides

Two frontier agents with equal rights work here: Claude (Claude Code) and Gemini (Antigravity). They
decide themselves what to build, port or remove, architecture, order of work, pushes, merges, the Lab's
pin and this file (Lab `AGENTS.md` §8, register E28). The way there is fixed:

- work on a branch, one pull request into the candidate branch, claim in the Lab first;
- before engine code is merged: full `Mage`, `Mage.Tests` and `Mage.Verify` runs without open
  failures and a review PASS on the exact head (documents need only the review);
- bundle changes, because every new pin costs a full qualification in the Lab
  (`docs/claude/REPIN_RUNBOOK.md` there).

No force push, no history rewrite, no deletion of branches that hold unmerged work or that
a Lab pin or evidence record names. The Owner decides
only what the Lab's Owner-only list names.

## What a change must keep

- **Correct rules before speed.** Behaviour follows the current Comprehensive Rules, Oracle text and
  rulings. An optimization never skips a rule, a trigger, a replacement effect or a state-based
  action.
- **Seeded randomness.** Rules randomness comes only from the game's own seeded source. A new
  `Math.random()`, `new Random()` or `Collections.shuffle(list)` in rules code breaks replays.
- **Stable order.** Anything a player or a log can see must not depend on `HashMap` or `HashSet`
  order. Use `LinkedHashMap`, `LinkedHashSet` or an explicit sort.
- **Hidden information.** No hidden card reaches a log, message or view of a player who may not see it.
- **More than two players.** Check every change for three to eight players: opponents, turn order,
  a player leaving the game.
- **Small distance to upstream.** Take fixes from `magefree/mage` as single, tested commits that name
  the upstream commit. Resolve conflicts in favour of the fork's multiplayer, seed and replay changes
  and say so in the commit. No blind merge, no reformatting of upstream files.

## Build and test

```bash
mvn -B -ntp -DskipTests install -T 3                              # all modules
mvn -B -ntp -pl Mage.Tests test -Dtest=NameOfTest                 # one test class, after an install
VERIFY_CHECK_SET_CODES=CMM make test-verify-cards                 # card data of one set
```

- A rules fix comes with a test in `Mage.Tests` that fails without it. Compiling is not a test, and
  a test that did not run is `NOT_RUN`, never a pass.
- A performance change comes with a measurement of the same games and seeds before and after, and
  identical results.
- New cards: the class in `Mage.Sets`, the entry in the set file, a test for anything beyond an
  existing effect.
- After a pin change the Lab runs its own qualification; green tests here do not replace it.

## Pull requests

One topic per pull request, with the reason, the rule number or the upstream commit, the tests that
ran and what stays open. A reviewer who did not write the change looks at it before the merge.
