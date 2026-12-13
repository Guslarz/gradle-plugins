# Gradle plugins

Kotlin DSL convention plugins extracted from [InvoiceWatcher](https://github.com/Guslarz/invoice-watcher/tree/1a67b640cd0769333aef1043ad16248b6e22fa2d/gradle/build-logic). The repository contains a settings plugin for module discovery and project plugins for JVM, Spring Boot, Docker, frontend, and documentation builds.

## Build and test

Use JDK 25 and the checked-in Gradle 9.9.3 wrapper. The first run downloads Gradle and resolves dependencies from the Gradle Plugin Portal and Maven Central.

```sh
./gradlew build
```

On Windows use `gradlew.bat build`. The root build assembles and checks both included builds. Docker and Node.js are needed only when running the corresponding tasks in a consumer project.

If the Kotlin compiler runs out of memory on the first build, run `./gradlew build -Dorg.gradle.jvmargs=-Xmx2g -Pkotlin.compiler.execution.strategy=in-process`.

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
