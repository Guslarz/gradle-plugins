# ADR 0002 Release plugins from version tags

Status is accepted. [Publication issue](https://github.com/Guslarz/gradle-plugins/issues/3)

## Context

Consumers select published plugins by ID and version. Maintainers need to trace a marker and its implementation artifact to the source that produced them. Projects consuming the plugins should also be able to apply the same version rules to their own repositories.

## Decision

Use stable Git tags in `vMAJOR.MINOR.PATCH` format. A local Gradle plugin derives the version from native Git in the applying build's checkout. Native Git supports the repository's SHA-256 object IDs. The marker and implementation share the resulting version.

Start the module discovery release manually on a verified revision of `master`. Select the major, minor or patch increment, with minor as the default. Derive the candidate from existing Git tags and push the verified tag after approval. Verify resolution in a separate Gradle 9.9.3 and JDK 25 build from a temporary Maven repository before Portal submission. Require approval and supply Portal credentials through the GitHub Actions release environment.

## Consequences

Each release version points to a source tag. The first public settings plugin uses its own Portal ID. The checkout ID continues to use the same discovery implementation. The Git versioning plugin can be released independently for downstream projects.
