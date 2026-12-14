# ADR 0002 Release plugins from version tags

Status is accepted. [Publication issue](https://github.com/Guslarz/gradle-plugins/issues/3)

## Context

Consumers select published plugins by ID and version. Maintainers need to trace a marker and its implementation artifact to the source that produced them. Projects consuming the plugins should also be able to apply the same version rules to their own repositories.

## Decision

Use stable Git tags in `vMAJOR.MINOR.PATCH` format. A local Gradle plugin derives the version from native Git in the applying build's checkout. Native Git supports the repository's SHA-256 object IDs. The marker and implementation share the resulting version.

Start the shared release for module discovery, conventions and Git versioning manually on a verified revision of `master`. Select the major, minor or patch increment, with minor as the default. Derive the candidate from existing Git tags and push the verified tag after approval. Verify resolution in a separate Gradle 9.9.4 and JDK 25 build from a temporary Maven repository before Portal submission. Require approval and supply Portal credentials through the GitHub Actions release environment.

List the release builds in the Gradle release composite. Use the build paths and Maven publication coordinates it emits as the Plugin Portal job matrix. Share the verified Maven repository as an artifact of the release run. The Plugin Portal jobs publish the JARs from that artifact. Use a separate GitHub Actions job and protected environment to sign and submit all verified implementation and marker publications in one Central Portal deployment using the same tag and version. The owner releases that deployment after validation. Verify that a separate consumer resolves the entire suite from each public destination after publication. If one destination fails, retry its job from the original run.

## Consequences

Each release version points to a source tag. The suite publishes namespaced Portal IDs, while checkout consumers can use the established short IDs. Each build publishes one implementation artifact and one marker for each of its public IDs. The release builds load Git versioning from its bootstrap build in the checkout, and the Portal build packages the same versioning source for downstream consumers.
