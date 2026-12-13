# Plan

Use this protocol for changes that affect a plugin's contract or how it is built, tested, or published.

1. Apply Ponytail when considering the scope and design. Read the source issue or request, the relevant plugin documentation and tests, and the [ADR index](../adr/index.md). Check which consumers and plugin IDs are affected.
2. Work in a separate branch and worktree as described in [AGENTS.md](../../../AGENTS.md). Write one temporary `PLAN.md` in the worktree root with the goal, source issue, current and proposed behavior, compatibility and migration impact, design, documentation, and acceptance checks. Record unresolved decisions and identify any ADR to add or update.
3. For plugin behavior, choose a verification scenario in a consumer build. For publication, decide how to verify the marker and implementation artifacts with a versioned plugin ID. Record the Gradle and JDK versions to verify if compatibility is part of the change.
4. Present the plan and resolve open decisions with the owner. Wait for explicit plan approval before moving to [Implement](implement.md). Commit approval is a separate decision.
