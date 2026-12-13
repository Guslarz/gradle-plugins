# ADR 0002 Release plugins from version tags

Status is proposed. [The publication issue](https://github.com/Guslarz/gradle-plugins/issues/3) will settle the version convention and verify the release path.

## Context

Consumers select published plugins by ID and version. Maintainers need to trace a marker and its implementation artifact to the source that produced them.

## Proposal

Publish releases from an explicit version tag on a verified revision of `master`. Use the same version for a marker and its implementation artifact. Record which Gradle and JDK versions the release supports. Store portal credentials in the CI secret store or in the publisher's local environment.

## Consequences

Release tags become the source reference for published versions. The release work must define the tag format and prove resolution from a separate consumer build before enabling publication.
