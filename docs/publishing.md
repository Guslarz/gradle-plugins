# Publishing

A suite release publishes module discovery, Git versioning, and the 12 convention plugins to the Gradle Plugin Portal and sends module discovery to Maven Central. All public IDs and implementation artifacts share the Maven group prefix `io.github.guslarz.gradleplugins` and the same release version. See the [plugin reference](plugins.md) for the public IDs.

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
4. Set up the Maven Central environment below before submitting a release. To submit, set `PORTAL_RELEASE_ENABLED` to `true` and rerun all jobs from the rehearsal. After environment approval, the tag job pushes the verified tag. Each Plugin Portal job uses the JARs from the Maven repository checked by the verification job and obtains Portal credentials from its environment. The Portal may review each new ID before making it available. [Plugin Portal approval process](https://plugins.gradle.org/docs/publish-plugin#approval)

## Set up Maven Central

1. Confirm publishing access in Central Portal for the `io.github.guslarz.gradleplugins` implementation group and the `io.github.guslarz.gradleplugins.module-discovery` marker group. The verified parent namespace `io.github.guslarz` covers both. Create a Central Portal publishing token. [Namespace registration](https://central.sonatype.org/register/namespace/) · [Publishing tokens](https://central.sonatype.org/publish/generate-portal-token/)
2. Generate an OpenPGP key for signing releases. Publish its public key to a keyserver supported by Sonatype and export its private key in ASCII-armored format. [Sonatype signing instructions](https://central.sonatype.org/publish/requirements/gpg/)
3. Create the `maven-central` GitHub Actions environment, and restrict deployments to `master`. You can enable required reviewers to approve access to the secrets before submission. Set the following environment secrets before enabling the release workflow.

| Secret | Value |
| --- | --- |
| `MAVEN_CENTRAL_USERNAME` | Central Portal token username |
| `MAVEN_CENTRAL_PASSWORD` | Central Portal token password |
| `MAVEN_CENTRAL_SIGNING_KEY` | Full ASCII-armored private key, including header and footer |
| `MAVEN_CENTRAL_SIGNING_PASSWORD` | Passphrase for the private key |

After the shared tag is pushed, approve the `maven-central` deployment in GitHub Actions if required reviewers are enabled. The Central job signs the module discovery files from the verified Maven repository and submits one bundle with the implementation and marker for that tag. In [Central Portal Deployments](https://central.sonatype.com/publishing/deployments), find the deployment ID printed by the job and wait for `VALIDATED`. Check the version and both coordinates, then click **Publish**.

## Verify the public release

When the Portal lists the suite, run the same consumer verification against the public Portal with JDK 25 and the checked-in wrapper:

```sh
bash ci/verify-publication.sh 0.0.2
```

The command checks each public listing and marker, then applies the versioned IDs in a separate Gradle build with a fresh cache. For [#12](https://github.com/Guslarz/gradle-plugins/issues/12), record the plugin pages and the consumer build result for `0.0.2`.

When Central Portal reports `PUBLISHED`, run the [Maven Central consumer example](using-plugins.md#use-module-discovery-from-maven-central) with the published version and check that it produces `libs/sample/api/build/libs/sample-api.jar`. A successful build resolves the marker and its implementation from Maven Central. Record the deployment and consumer result in [#11](https://github.com/Guslarz/gradle-plugins/issues/11) with the version-specific link from the [Central artifact page](https://central.sonatype.com/artifact/io.github.guslarz.gradleplugins/module-discovery).

## Recover a failed run

Use the original release workflow run to retry an affected job for the same verified tag and commit. Check the destination first because a submission may have reached a registry before the job failed.

- **Gradle Plugin Portal** — Check the submission or public status of each plugin ID in the affected build. If the submission was accepted or review is pending, wait for the review. If it failed before acceptance, rerun that job. For partial acceptance, check with Portal support before retrying the build.
- **Maven Central** — Check Central Portal Deployments for the version. If the bundle is validating, wait. If it is validated, publish the existing deployment. If it is publishing or published, check public availability. If there is no deployment, rerun only the `publish-central` job. If validation failed for a recoverable configuration or service issue, fix the problem, drop the failed deployment and rerun that job.

Use a new verified version for a fix that changes the release commit. Keep published and candidate tags on their original commits.
