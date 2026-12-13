# ADR 0003 Build Spring metadata from declared inputs

## Context

An application can gain or lose an implementation through its runtime classpath. Source metadata and packaged metadata also serve different consumers, such as IDEs and dependency builds.

## Decision

Treat additional metadata files and the application metadata classpath as build inputs. Derive hints from compiled implementation contributions without initializing application classes. Merge compatible contributions deterministically and fail on conflicting definitions. Recompute the aggregate from current inputs so removed implementations leave no stale hints.

Use the real annotation processor when testing changes to emitted metadata. Claims about IDE resolution require a separate IDE check. Document the migration path for any change to the property prefix or supported secret type.

## Consequences

Changes to these conventions need tests that exercise the generated output and, when relevant, the removal or conflict cases. The public [plugin reference](../../plugins.md) describes the scope of the existing behavior.
