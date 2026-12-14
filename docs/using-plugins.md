# Use the Gradle plugins

Use Gradle 9.9.4 and JDK 25, the tested pair. Use the Gradle Plugin Portal or Maven Central for versioned releases of module discovery, the convention plugins and Git versioning. Check availability for the version you select. The checkout option loads the plugins directly from source.

## Use a published release

Use the public ID and select a version listed on the Gradle Plugin Portal. In the consumer's `settings.gradle.kts`:

```kotlin
plugins {
  id("io.github.guslarz.gradleplugins.module-discovery") version "0.0.2"
}

rootProject.name = "example"
```

For a Java library, put the following in `libs/sample/api/build.gradle.kts`:

```kotlin
plugins {
  id("io.github.guslarz.gradleplugins.jvm.lib-conventions") version "0.0.2"
}
```

Copy the [version catalog](../gradle/libs.versions.toml) and the [analysis configuration](../config/) into `gradle/` and `config/` in the consumer. Add Maven Central to the consumer's dependency repositories and run `./gradlew :libs:sample-api:build`. The [plugin reference](plugins.md) lists the available IDs and prerequisites. Git versioning is available as `io.github.guslarz.gradleplugins.git-versioning`, with its version declared in the consumer's `build.gradle.kts`.

## Use a release from Maven Central

Choose a suite version available for all three implementation artifacts. [Module discovery](https://central.sonatype.com/artifact/io.github.guslarz.gradleplugins/module-discovery), [conventions](https://central.sonatype.com/artifact/io.github.guslarz.gradleplugins/conventions), [Git versioning](https://central.sonatype.com/artifact/io.github.guslarz.gradleplugins/git-versioning)

Use the plugin IDs in the published release example and replace `0.0.2` with the suite version you selected. Add the following at the start of the consumer's `settings.gradle.kts`, before its `plugins` block:

```kotlin
pluginManagement {
  repositories {
    mavenCentral()
    gradlePluginPortal {
      content { excludeGroupByRegex("io\\.github\\.guslarz\\.gradleplugins(\\..*)?") }
    }
  }
}
```

This configuration resolves the suite's markers and implementations from Maven Central. Gradle Plugin Portal supplies third-party dependencies such as the Node and Docker Gradle plugins. Set up the sample Java library as above and run `./gradlew :libs:sample-api:build`.

## Use a checkout

Check this repository out as a sibling of your Gradle project under the name `gradle-plugins`. Add the included builds at the start of the consumer's `settings.gradle.kts`:

```kotlin
pluginManagement {
  includeBuild("../gradle-plugins/plugins/settings")
  includeBuild("../gradle-plugins/plugins/conventions")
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

The settings plugin discovers modules by directory layout. For an explicit module tree, use `include(...)` and omit the settings plugin and its included build. If you already use this checkout, update the paths to `plugins/settings` and `plugins/conventions`.

Put the following in `libs/sample/api/build.gradle.kts`:

```kotlin
plugins {
  id("jvm.lib-conventions")
}
```

Copy the [version catalog](../gradle/libs.versions.toml) to the consumer's `gradle/` directory and the [Checkstyle and SpotBugs configuration](../config/) to its `config/` directory. If the consumer already uses a `libs` catalog, merge the relevant aliases. Run `./gradlew :libs:sample-api:build` with the consumer's wrapper.

The [plugin reference](plugins.md) lists plugin IDs, prerequisites, and tasks.
