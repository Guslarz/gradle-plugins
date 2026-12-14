# Plugin reference

Apply settings plugins in `settings.gradle.kts` and convention plugins in a module's `build.gradle.kts`.

For a versioned release on Gradle Plugin Portal or Maven Central, use `io.github.guslarz.gradleplugins.` followed by the convention ID shown in each table. For example, `jvm.lib-conventions` is published as `io.github.guslarz.gradleplugins.jvm.lib-conventions`. The checkout-based builds also accept the short IDs.

## Settings

| Plugin ID | Behavior |
| --- | --- |
| `settings.module-discovery` | Finds modules with a `build.gradle.kts` under `apps/`, `images/`, and `libs/`. Maps `libs/billing/storage/api` to `:libs:billing-storage-api`. Missing top-level directories are optional. A detected module stops recursion at its build file. Two paths resolving to the same Gradle project path fail configuration. A build at `frontend/build.gradle.kts` is exposed as `:frontend`; its packages are handled by the frontend workspace. |

Apply `io.github.guslarz.gradleplugins.module-discovery` with a published version in the consumer's `settings.gradle.kts`. It is available from the Gradle Plugin Portal and [Maven Central](using-plugins.md#use-a-release-from-maven-central). Both use the same discovery rules.

## JVM

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `jvm.code-analysis-conventions` | Applies Checkstyle and SpotBugs and adds `analyze` to run both without tests. Checkstyle fails on any warning. Uses catalog version `checkstyle`, libraries `guava` and `plexus-utils`, and the consumer's `config/checkstyle/checkstyle.xml` and `config/spotbugs/exclude.xml`. |
| `jvm.common-conventions` | Applies Java 25, Lombok, analysis, and documentation conventions. Configures JUnit Platform for Test tasks and adds SpotBugs annotations at compile time. Add the test engine and launcher to the consumer where needed. |
| `jvm.lib-conventions` | Adds the Java Library plugin to the JVM common conventions, including `api` and `implementation` configurations. |
| `jvm.test-fixtures-conventions` | Adds `java-test-fixtures` to the JVM library conventions. Uses catalog aliases `spring-boot-dependencies`, `spring-boot-starter-test`, and `junit-platform-launcher`. |
| `jvm.h2-tools-conventions` | Adds `localH2Server` (TCP port 9093, under `build/local-h2`) and `localH2Initialize`. The consuming project's runtime classpath must supply H2. The [initializer task](../plugins/conventions/src/main/kotlin/jvm/h2-tools-conventions.gradle.kts) uses a fixed JDBC URL and requires the configured main class on the runtime classpath. |

## Spring Boot

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `springboot.common-conventions` | Extends JVM common conventions with Spring dependency management. Imports the Spring Cloud GCP and Spring Boot BOMs in that order, so Boot takes precedence where both manage a dependency. Uses the catalog for the GCP BOM, dependency constraints, metadata processor, test starter, and launcher. Disables incremental Java compilation so configuration metadata stays complete. |
| `springboot.lib-conventions` | Combines Java library and Spring Boot common conventions. Produces a regular library JAR. |
| `springboot.app-conventions` | Applies Spring Boot and adds the `spring-boot-starter` catalog dependency. Produces `bootJar` and exposes it through `dockerImageResource`. Requires a Spring Boot application entry point. |

The Spring conventions merge configuration hints from the runtime classpath. The [property prefix](../plugins/conventions/src/main/kotlin/springboot/ImplementationMetadata.kt) and [secret type](../plugins/conventions/src/main/kotlin/springboot/SecretMetadata.kt) are fixed in the plugin. Check both before relying on these metadata transformations.

## Docker and documentation

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `docker.image-conventions` | Copies the module's `src/` into the Docker build context and resolves optional `dockerImageResource` dependencies. Copies a supplied application JAR as `app.jar`. `dockerBuildImage` runs through `assemble`. `publish` pushes the image when a registry is configured. Running image tasks requires a Docker daemon. |
| `docs.reference-conventions` | Writes `build/docs-reference/module.json` with the module path, directory, description, and project dependencies. Run `docsReference` to collect the facts. In Java projects it also builds the classes. |

Docker image tags default to the project version, and image names default to the module name without a trailing `-docker`. To form a Gradle property key, append the suffix below, including its leading dot, to `propertyPrefix` in the [Docker plugin](../plugins/conventions/src/main/kotlin/docker/image-conventions.gradle.kts).

| Property suffix | Purpose |
| --- | --- |
| `.registry` | Registry host and switch that enables pushing through `publish`. |
| `.namespace` | Repository namespace within the registry. |
| `.tag` | Overrides the project version in the image tag. |
| `.username`, `.password` | Registry credentials. Keep them outside version control. |

In a Docker module, consume an application artifact with:

```kotlin
plugins {
  id("docker.image-conventions")
}

dependencies {
  add("dockerImageResource", project(":apps:example"))
}
```

## Frontend

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `frontend.workspace-conventions` | Apply to `:frontend`. Manages Node from `.node-version` and pnpm from an exact `packageManager` version in `package.json`. Expects the pnpm workspace and lockfile, Angular projects `ui` and `catalogue`, an exact Playwright version, and `scripts/check-tokens.mjs`. Tasks include `frontendInstall`, `frontendUiBuild`, `frontendCatalogueBuild`, `frontendCatalogueServe`, `frontendFormat`, `frontendFormatCheck`, and `frontendBrowserImage`. |
| `frontend.app-conventions` | Apply to an application module. Consumes the managed tools from `:frontend` and registers `frontendBuild`, `frontendServe`, `frontendBrowserCheck`, and `frontendUpdateSnapshots`. The browser tasks use Docker. Publishes the frontend output directory as a static `dockerImageResource`. |

Configure the Angular project and its output directory relative to `frontend/`:

```kotlin
plugins {
  id("frontend.app-conventions")
}

frontendApplication {
  angularProject.set("example")
  outputPath.set("dist/example/browser")
}
```

The optional `playwrightConfig` defaults to `playwright.config.ts`. Adjust `frontendServe` with `-PfrontendPort=4200` or `-PfrontendProxyConfig=proxy.json`. When dependency repositories are centralized, add the Node distribution Ivy repository to the consumer's `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
  repositories {
    mavenCentral()
    exclusiveContent {
      forRepository {
        ivy {
          url = uri("https://nodejs.org/dist/")
          patternLayout {
            artifact("v[revision]/[artifact](-v[revision]-[classifier]).[ext]")
          }
          metadataSources { artifact() }
        }
      }
      filter { includeModule("org.nodejs", "node") }
    }
  }
}
```

## Git versioning

Apply `io.github.guslarz.gradleplugins.git-versioning` in `build.gradle.kts` to derive the project version from stable tags in the consumer's checkout. For example, tag `v0.0.2` sets project version `0.0.2`. The build requires native Git. See the [version rules](publishing.md#version-rules) for untagged commits and release verification.
