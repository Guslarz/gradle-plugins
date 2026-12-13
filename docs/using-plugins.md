# Use the Gradle plugins

Use Gradle 9.9.3 and JDK 25, the tested pair. Choose the Gradle Plugin Portal to install a released version of module discovery, or use a checkout to access module discovery and the convention plugins.

## Use a published release

Use the Portal ID and select a version listed on the Gradle Plugin Portal. The example uses the planned first release version. In the consumer's `settings.gradle.kts`:

```kotlin
plugins {
  id("io.github.guslarz.gradleplugins.module-discovery") version "0.1.0"
}

rootProject.name = "example"
```

Create `libs/sample/api/build.gradle.kts` with `plugins { java }` and run `./gradlew :libs:sample-api:build` with the consumer's wrapper. The [plugin reference](plugins.md) explains discovery and project paths.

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
