# Gradle plugins

These Gradle Kotlin DSL plugins discover modules and configure JVM, Spring Boot, Docker, frontend, and documentation builds.

## Build and test

Use JDK 25 and the checked-in Gradle 9.9.3 wrapper. The first run downloads Gradle and resolves dependencies from the Gradle Plugin Portal and Maven Central.

```sh
./gradlew build
```

On Windows use `gradlew.bat build`. The root build assembles and checks both included builds. Docker and Node.js are needed only when running the corresponding tasks in a consumer project.

If the Kotlin compiler runs out of memory on the first build, run `./gradlew build -Dorg.gradle.jvmargs=-Xmx2g -Pkotlin.compiler.execution.strategy=in-process`.

## CI verification

GitHub Actions runs verification for pull requests targeting `master` and for pushes to `master`. The workflow checks the SHA-256 checkout, builds both included builds and uploads their test reports even if a test fails. It builds a separate checkout consumer, then publishes module discovery to a temporary Maven repository and resolves it from a second consumer by ID and version.

Run the same checks from the repository root with Bash, Git, Python 3 and JDK 25.

```sh
./ci/verify.sh
./ci/verify-versioning.sh
```

Pass the path to another Git repository with at least two commits to test its object format with `verify-versioning.sh`. The script creates tags in a temporary repository.

## Use from a checkout

Check this repository out as a sibling of your Gradle project. Add the included builds at the start of the consumer's `settings.gradle.kts`:

```kotlin
pluginManagement {
  includeBuild("../gradle-plugins/settings")
  includeBuild("../gradle-plugins/conventions")
}

plugins {
  id("settings.module-discovery")
}

rootProject.name = "example"

dependencyResolutionManagement {
  repositories {
    mavenCentral()
  }
}
```

Use the settings plugin when the project follows the discovery layout. For an explicitly configured module tree, use `include(...)` and omit the settings plugin. A project that only uses convention plugins can also omit the `settings` included build.

To create a Java library, put this in `libs/example/build.gradle.kts`:

```kotlin
plugins {
  id("jvm.lib-conventions")
}
```

Copy [the supplied version catalog](gradle/libs.versions.toml) into the consumer's `gradle/` directory and [the Checkstyle and SpotBugs configuration](config/) into its `config/` directory. If the consumer already uses a `libs` catalog, merge the relevant aliases. Then run `./gradlew :libs:example:build` with the consumer's Gradle wrapper.

- [Plugin reference](docs/plugins.md) covers IDs, prerequisites, and tasks.
- [Publishing guide](docs/publishing.md) explains the release path and which conventions fit a public release.

The source is available under the [MIT License](LICENSE).
