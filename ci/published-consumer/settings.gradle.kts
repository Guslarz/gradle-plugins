pluginManagement {
  val repository = providers.gradleProperty("verificationRepository").orNull
  val central = providers.gradleProperty("verifyMavenCentral").isPresent
  val pluginGroup = "io\\.github\\.guslarz\\.gradleplugins(\\..*)?"
  repositories {
    if (repository != null || central) {
      exclusiveContent {
        forRepository { if (repository != null) maven { url = uri(repository) } else mavenCentral() }
        filter { includeGroupByRegex(pluginGroup) }
      }
    }
    gradlePluginPortal()
    mavenCentral { content { excludeGroupByRegex(pluginGroup) } }
  }
  resolutionStrategy.eachPlugin {
    if (requested.id.id.startsWith("io.github.guslarz.gradleplugins.")) {
      useVersion(providers.gradleProperty("publishedPluginVersion").get())
    }
  }
}

plugins {
  id("io.github.guslarz.gradleplugins.module-discovery")
}

rootProject.name = "published-consumer"

dependencyResolutionManagement {
  repositories {
    mavenCentral()
  }
}
