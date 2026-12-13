# Publishing

A suite release publishes module discovery, Git versioning, and the 12 convention plugins to the Gradle Plugin Portal. All public IDs and implementation artifacts share the Maven group prefix `io.github.guslarz.gradleplugins` and the same release version. See the [plugin reference](plugins.md) for the public IDs.

| Build | Implementation artifact |
| --- | --- |
| `plugins/module-discovery` | `io.github.guslarz.gradleplugins:module-discovery` |
| `plugins/conventions` | `io.github.guslarz.gradleplugins:conventions` |
| `build-logic/versioning/portal` | `io.github.guslarz.gradleplugins:git-versioning` |

Each public ID has a marker at `PLUGIN_ID:PLUGIN_ID.gradle.plugin:VERSION`. For example, the `io.github.guslarz.gradleplugins.jvm.lib-conventions` marker at `0.0.2` points to `io.github.guslarz.gradleplugins:conventions:0.0.2`.

## Version rules

The release builds apply the Git versioning plugin from `build-logic/versioning`. A stable tag such as `v0.0.2` on `HEAD` maps to Maven version `0.0.2`. An untagged commit yields `0.0.0-dev.<full commit ID>` for verification. Multiple stable version tags on the same commit fail the build.

A release rehearsal and publication require an explicit tag and clean tracked sources. Both lightweight and annotated stable tags are supported. The Git versioning plugin operates on the applying build's checkout. The release build in `build-logic/versioning/portal` uses the bootstrap build as an included build and packages the same Java source for consumers.

## Rehearse and submit

1. Confirm control of the Portal namespace `io.github.guslarz.gradleplugins`. Configure the `gradle-plugin-portal` environment with required reviewers, a deployment restriction to `master`, and the `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET` secrets. Allow the workflow token to create version tags and protect existing release tags from modification and deletion. [Plugin Portal requirements](https://plugins.gradle.org/docs/publish-plugin)
2. Wait for **Verify** on `master` to succeed. In **Release Gradle plugins**, select `master` and choose **major**, **minor** or **patch**. Choose **patch** from `v0.0.1` for the first shared release, `v0.0.2`. The workflow increments the highest stable tag reachable from the selected commit.
3. For a rehearsal, leave `PORTAL_RELEASE_ENABLED` unset. The workflow prepares a local candidate tag, publishes to a temporary Maven repository, checks the markers and JARs, and builds a separate consumer. Record the successful hosted rehearsal URL and artifact coordinates in [#3](https://github.com/Guslarz/gradle-plugins/issues/3).
4. To submit, set `PORTAL_RELEASE_ENABLED` to `true` and rerun all jobs from the rehearsal. After environment approval, the tag job pushes the verified tag. The publication jobs use that tag and obtain Portal credentials from the environment. The Portal may review each new ID before making it available. [Plugin Portal approval process](https://plugins.gradle.org/docs/publish-plugin#approval)

## Verify the public release

When the Portal lists the suite, run the same consumer verification against the public Portal with JDK 25 and the checked-in wrapper:

```sh
bash ci/verify-publication.sh 0.0.2
```

The command checks each public listing and marker, then applies the versioned IDs in a separate Gradle build with a fresh cache. For [#12](https://github.com/Guslarz/gradle-plugins/issues/12), record the plugin pages and the consumer build result for `0.0.2`.

## Recover a failed run

Check the submission or public status of each plugin ID in the affected build. If the Portal has accepted the submission or review is pending, wait for the review. If a submission failed before acceptance, rerun the failed jobs from the original workflow run. The job for each build uses the same verified tag, and successful jobs can be left in place. If a build was partially accepted by the Portal, check the submission status with Portal support before retrying that build. Use a new version tag for fixes to a published release. Keep published and candidate tags on their original commits.
