# ADR 0001 Review changes through pull requests

## Context

A convention plugin can change how several builds behave even when the diff is small. A pull request gives consumers and maintainers a place to review the resulting behavior and verification.

## Decision

Use a separate branch and worktree and review changes in a PR targeting `master`. A direct change to `master` requires an explicit request from the owner. The [repository instructions](../../../AGENTS.md) define commit approval and the worktree rules.

## Consequences

The PR records the affected consumer contract and the checks that ran. A dependent PR can be reviewed against its prerequisite branch while that change is still open.
