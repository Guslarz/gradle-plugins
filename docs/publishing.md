# Publishing

The first Gradle Plugin Portal release covers module discovery. The Portal ID is `com.guslarz.gradleplugins.module-discovery`. Projects that use checkout-based builds can keep applying `settings.module-discovery` through `includeBuild`.

## Use a published release

Use the tested pair of Gradle 9.9.3 and JDK 25. Once the Portal lists a version, put that version in the consumer's `settings.gradle.kts`. This example uses the planned first release version.

```kotlin
plugins {
  id("com.guslarz.gradleplugins.module-discovery") version "0.1.0"
}

rootProject.name = "example"
```

Gradle resolves the marker `com.guslarz.gradleplugins.module-discovery:com.guslarz.gradleplugins.module-discovery.gradle.plugin:0.1.0`, which refers to `com.guslarz.gradleplugins:module-discovery:0.1.0`. Place a build script under `libs/sample/api/` and run `./gradlew :libs:sample-api:build` in the consumer. See the [plugin reference](plugins.md) for the discovery rules.

## Version rules

The build applies the local Git versioning plugin from `build-logic/versioning`. A stable tag such as `v0.1.0` on `HEAD` maps to Maven version `0.1.0`. An untagged commit yields `0.0.0-dev.<full commit ID>` for verification. Multiple stable version tags on the same commit fail the build.

Rehearsal and publication require an explicit tag and clean tracked sources. Both lightweight and annotated stable tags are supported. The versioning plugin operates on the applying build's checkout. It is available through `includeBuild` and can be published separately when downstream projects need it by ID and version.

## Rehearse and submit

1. Confirm control of the Portal namespace `com.guslarz.gradleplugins`. Create the GitHub Actions environment `gradle-plugin-portal`, set required reviewers and restrict deployment to `master`. Allow the workflow token to create version tags and protect existing release tags from modification and deletion. Add the environment secrets `GRADLE_PUBLISH_KEY` and `GRADLE_PUBLISH_SECRET`. [Plugin Portal requirements](https://plugins.gradle.org/docs/publish-plugin)
2. Wait for **Verify** on `master` to succeed. In **Release module discovery**, select `master` and choose **major**, **minor** or **patch**. The default is **minor**. The workflow increments the highest stable tag reachable from the selected commit and resets the lower components to zero. With no stable tag, it starts from `0.0.0`, so the default first release is `v0.1.0`.
3. For the first rehearsal, leave `PORTAL_RELEASE_ENABLED` unset. The workflow creates a local candidate tag and verifies the marker and implementation in a temporary Maven repository. Record the successful hosted rehearsal URL and artifact coordinates in [#3](https://github.com/Guslarz/gradle-plugins/issues/3).
4. When ready to submit, set `PORTAL_RELEASE_ENABLED` to `true` and rerun all jobs from that run. After environment approval, the workflow pushes the verified tag and runs `publishPlugins`. Record the submission or release URL in #3.
5. The first Portal submission goes through manual review. Once approved, repeat the versioned consumer build using the default Plugin Portal repository. [Portal approval process](https://plugins.gradle.org/docs/publish-plugin#approval)

## Recover a failed run

Check the Portal before retrying. If the version is absent, rerun the original workflow. If it already pushed a tag, it reuses that tag for the same commit and workflow run. If review is pending, wait for the review. Use a new version tag for fixes to a published release. Keep published and candidate tags on their original commits.

## Project-specific conventions

Projects can share the remaining convention plugins via `includeBuild`. For versioned private artifacts, GitHub Packages is another option. The GitHub Maven registry requires authentication. [GitHub Packages pricing](https://docs.github.com/en/billing/concepts/product-billing/github-packages) · [Gradle registry authentication](https://docs.github.com/en/packages/working-with-a-github-packages-registry/working-with-the-gradle-registry)
