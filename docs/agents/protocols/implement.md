# Implement

1. Confirm the approved plan, branch, and worktree. If implementation reveals a material change to scope or compatibility, take the revised decision back to the owner.
2. Use Ponytail to implement the contract and its acceptance checks. Update the [plugin reference](../../plugins.md), usage examples, or publishing guide wherever the consumer's steps change. Record approved durable decisions in the [ADR index](../adr/index.md).
3. Run `./gradlew build` on JDK 25. For changes to plugin behavior, run the relevant consumer build. For publication changes, verify resolution of a versioned plugin via the repository used in the plan. Report failures and skipped checks.
4. Run [Review](review.md) against the approved plan. Remove the temporary plan before presenting the diff for commit approval. Summarize the diff, verification, and any approved deviations. Write the proposed message to `.gitmessage` and ask for approval of that specific commit.
5. After approval, commit and push the branch, then open a PR. Link the issue according to the [repository instructions](../../../AGENTS.md). If a PR depends on another open PR, say so and retarget it to `master` once the dependency is merged.
