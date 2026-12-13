# Lightweight

1. Use a separate branch and worktree as described in [AGENTS.md](../../../AGENTS.md). Read the relevant issue, documentation, and existing tests.
2. Apply Ponytail and make the smallest change that preserves the current contract. Add a regression test when existing coverage would miss the bug. Switch to [Plan](plan.md) if the fix requires a change to the contract.
3. Check documentation links and examples for documentation-only changes. Run `./gradlew build` on JDK 25 and the affected consumer check for code or build changes.
4. Run [Review](review.md). Summarize the diff and verification. Write the proposed message to `.gitmessage` and wait for approval of the specific commit. After approval, commit, push, and open the PR. Link any issue it resolves.
