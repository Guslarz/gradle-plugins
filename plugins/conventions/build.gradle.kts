plugins {
  `kotlin-dsl`
  id("io.github.guslarz.gradleplugins.git-versioning") apply false
  id("com.gradle.plugin-publish") version "2.2.1" apply false
}

java {
  toolchain {
    languageVersion = JavaLanguageVersion.of(25)
  }
}

dependencies {
  implementation(libs.gradle.node.plugin)
  implementation(libs.gradle.docker.plugin)
  implementation(libs.lombok.plugin)
  implementation(libs.spotbugs.gradle.plugin)
  implementation(libs.spring.boot.plugin)
  implementation(libs.spring.dependency.management.plugin)

  // Align Jackson 2 brought in by the Node plugin.
  implementation(platform(libs.jackson2.bom))
  constraints {
    implementation(libs.build.commons.lang3) {
      because("the Spring Boot plugin's buildpack dependencies select a vulnerable version")
    }
  }
}

testing {
  suites {
    named<JvmTestSuite>("test") {
      useJUnitJupiter()
      dependencies {
        implementation(platform(libs.spring.boot.dependencies))
        implementation(libs.assertj.core)
        implementation(libs.spring.boot)
        implementation(libs.spring.boot.configuration.processor)
      }
    }
  }
}

// Kotlin DSL registers precompiled scripts after evaluation, before this callback runs.
val publicGroup = "io.github.guslarz.gradleplugins"
val portalPublication = providers.gradleProperty("portalPublication").isPresent
if (portalPublication) {
  group = publicGroup
  description = "Configures JVM, Spring Boot, frontend, Docker and documentation builds."
  apply(plugin = "$publicGroup.git-versioning")
  apply(plugin = "com.gradle.plugin-publish")

  gradlePlugin {
    website = "https://github.com/Guslarz/gradle-plugins/blob/master/docs/plugins.md"
    vcsUrl = "https://github.com/Guslarz/gradle-plugins"
  }
  apply(from = "../../gradle/plugin-publication.gradle.kts")

  // The conventions use Kotlin, so the Java Javadoc task produces no pages.
  java.withJavadocJar()
  tasks.named<Jar>("javadocJar") {
    from("../../docs/plugins.md")
  }
  providers.gradleProperty("verificationRepository").orNull?.let { repositoryPath ->
    extensions.configure<PublishingExtension> {
      repositories.maven {
        name = "verification"
        url = uri(repositoryPath)
      }
    }
  }
  tasks.named("publishPlugins") {
    dependsOn("verifyReleaseVersion")
  }
}

val descriptions = mapOf(
  "docker.image-conventions" to "Builds a Docker image from a module and its application resources.",
  "docs.reference-conventions" to "Collects module facts for a generated documentation reference.",
  "frontend.app-conventions" to "Builds and tests an Angular application using a shared frontend workspace.",
  "frontend.workspace-conventions" to "Manages Node, pnpm and browser testing for an Angular workspace.",
  "jvm.code-analysis-conventions" to "Configures Checkstyle and SpotBugs for Java projects.",
  "jvm.common-conventions" to "Configures Java 25, Lombok, static analysis and JUnit Platform.",
  "jvm.h2-tools-conventions" to "Runs and initializes a local H2 database for Java projects.",
  "jvm.lib-conventions" to "Adds Java library conventions for API and implementation dependencies.",
  "jvm.test-fixtures-conventions" to "Configures reusable Java test fixtures.",
  "springboot.app-conventions" to "Builds a Spring Boot application and exposes its executable JAR.",
  "springboot.common-conventions" to "Configures Spring Boot dependencies and application metadata processing.",
  "springboot.lib-conventions" to "Builds a Spring Boot library with shared JVM conventions.",
)

afterEvaluate {
  gradlePlugin.plugins.toList().forEach { declaration ->
    val checkoutId = declaration.id.removePrefix("$publicGroup.")
    if (portalPublication) {
      declaration.displayName = checkoutId.replace(Regex("[.-]"), " ").replaceFirstChar(Char::uppercase)
      declaration.description = descriptions.getValue(checkoutId)
      declaration.tags.set(listOf(checkoutId.substringBefore('.'), "conventions"))
    } else {
      gradlePlugin.plugins.create("$checkoutId-checkout") {
        id = checkoutId
        implementationClass = declaration.implementationClass
      }
    }
  }

  if (portalPublication) {
    val pluginsByMarker = gradlePlugin.plugins.associateBy { "${it.id}.gradle.plugin" }
    extensions.configure<PublishingExtension> {
      publications.withType<MavenPublication>().configureEach {
        pluginsByMarker[artifactId]?.let { declaration ->
          pom.name.set(declaration.displayName)
          pom.description.set(declaration.description)
        }
      }
    }
  }
}
