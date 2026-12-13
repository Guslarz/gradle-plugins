# Review

1. Identify the requested diff and its base. Include new files in worktree reviews. Read the issue or plan and the relevant [architecture decisions](../adr/index.md).
2. Read and apply Ponytail Review (`.agents/skills/ponytail-review/SKILL.md`) to the diff, affected callers, tests, and examples. If it is missing, [restore the locked skills](../../development.md#restore-agent-skills).
3. Check plugin IDs, supported Gradle and JDK versions, consumer behavior, build inputs and outputs, and publication coordinates where affected. Trace changed paths through the root build, consumer examples, and CI. Check the verification results against the issue or approved plan.
4. Report concrete findings in severity order with file references, consequences, and verification gaps. During implementation, fix in-scope findings and recheck before requesting commit approval.
