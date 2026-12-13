# Working on Gradle plugins

[README.md](README.md) explains how to consume and build the plugins. [Plugin reference](docs/plugins.md) describes their public behavior. [Architecture decisions](docs/agents/adr/index.md) record the rationale for choices that should survive individual changes.

## Choose a workflow

- Use [`$plan`](.agents/skills/plan/SKILL.md) ([protocol](docs/agents/protocols/plan.md)) for a new plugin or a change to an ID, compatibility, consumer-facing behavior, build contract, or public release process.
- Use [`$implement`](.agents/skills/implement/SKILL.md) ([protocol](docs/agents/protocols/implement.md)) after the owner approves the plan.
- Use [`$lightweight`](.agents/skills/lightweight/SKILL.md) ([protocol](docs/agents/protocols/lightweight.md)) for changes that preserve those contracts, such as a typo, an internal refactor, or a regression fix.

## Git and review

Work on a separate branch in a separate worktree. Start from the current `origin/master` unless the change depends on an open PR. For a dependent change, branch from that PR and explain the dependency at review.

Ask the owner for explicit approval of each specific commit before creating or amending it. Commit messages use a short imperative subject and omit AI attribution. Keep changes to `master` behind PRs unless the owner explicitly requests a direct change. Remove temporary `PLAN.md` before commit review and put the proposed commit message in the ignored `.gitmessage`.

## Backlog

Track future work in [GitHub Issues](https://github.com/Guslarz/gradle-plugins/issues). Use [`$add-issue`](.agents/skills/add-issue/SKILL.md) when asked to file work. Link resolved issues in the PR with `Closes #<number>` when the PR delivers the issue's scope.
