# Plugin reference

Apply settings plugins in `settings.gradle.kts` and convention plugins in a module's `build.gradle.kts`. The current IDs match InvoiceWatcher so it can migrate by changing its `includeBuild` paths.

## Settings

| Plugin ID | Behavior |
| --- | --- |
| `settings.module-discovery` | Finds modules with a `build.gradle.kts` under `apps/`, `images/`, and `libs/`. Maps `libs/billing/storage/api` to `:libs:billing-storage-api`. Missing top-level directories are optional. A detected module stops recursion at its build file. Two paths resolving to the same Gradle project path fail configuration. A build at `frontend/build.gradle.kts` is exposed as `:frontend`; its packages are handled by the frontend workspace. |

## JVM

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `jvm.code-analysis-conventions` | Applies Checkstyle and SpotBugs and adds `analyze` to run both without tests. Checkstyle fails on any warning. Uses catalog version `checkstyle`, libraries `guava` and `plexus-utils`, and the consumer's `config/checkstyle/checkstyle.xml` and `config/spotbugs/exclude.xml`. |
| `jvm.common-conventions` | Applies Java 25, Lombok, analysis, and documentation conventions. Configures JUnit Platform for Test tasks and adds SpotBugs annotations at compile time. Add the test engine and launcher to the consumer where needed. |
| `jvm.lib-conventions` | Adds the Java Library plugin to the JVM common conventions, including `api` and `implementation` configurations. |
| `jvm.test-fixtures-conventions` | Adds `java-test-fixtures` to the JVM library conventions. Uses catalog aliases `spring-boot-dependencies`, `spring-boot-starter-test`, and `junit-platform-launcher`. |
| `jvm.h2-tools-conventions` | Adds `localH2Server` (TCP port 9093, under `build/local-h2`) and `localH2Initialize`. The consuming project's runtime classpath must supply H2. The initializer task specifically expects InvoiceWatcher's `LocalH2SchemaInitializer` and database URL. |

## Spring Boot

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `springboot.common-conventions` | Extends JVM common conventions with Spring dependency management. Imports the Spring Cloud GCP and Spring Boot BOMs in that order, so Boot takes precedence where both manage a dependency. Uses the catalog for the GCP BOM, dependency constraints, metadata processor, test starter, and launcher. Disables incremental Java compilation so configuration metadata stays complete. |
| `springboot.lib-conventions` | Combines Java library and Spring Boot common conventions. Produces a regular library JAR. |
| `springboot.app-conventions` | Applies Spring Boot and adds the `spring-boot-starter` catalog dependency. Produces `bootJar` and exposes it through `dockerImageResource`. Requires a Spring Boot application entry point. |

The metadata processing carried over from InvoiceWatcher recognizes its `invoice-watcher.` property prefix and its `com.guslarz.invoicewatcher.secret.api.Secret` type. That behavior is relevant to applications using those contracts.

## Docker and documentation

| Plugin ID | Behavior and prerequisites |
| --- | --- |
| `docker.image-conventions` | Copies the module's `src/` into the Docker build context and resolves optional `dockerImageResource` dependencies. Copies a supplied application JAR as `app.jar`. `dockerBuildImage` runs through `assemble`. `publish` pushes the image when a registry is configured. Running image tasks requires a Docker daemon. |
| `docs.reference-conventions` | Writes `build/docs-reference/module.json` with the module path, directory, description, and project dependencies. Run `docsReference` to collect the facts. In Java projects it also builds the classes. The fact file is the input consumed by InvoiceWatcher's separate documentation generator. |

Docker image tags default to the project version, and image names default to the module name without a trailing `-docker`. The plugin reads these Gradle properties:

| Property | Purpose |
| --- | --- |
| `com.guslarz.invoicewatcher.docker.registry` | Registry host and switch that enables pushing through `publish`. |
| `com.guslarz.invoicewatcher.docker.namespace` | Repository namespace within the registry. |
| `com.guslarz.invoicewatcher.docker.tag` | Overrides the project version in the image tag. |
| `com.guslarz.invoicewatcher.docker.username`, `com.guslarz.invoicewatcher.docker.password` | Registry credentials. Keep them outside version control. |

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
