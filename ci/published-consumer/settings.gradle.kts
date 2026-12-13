pluginManagement {
  val repository = providers.gradleProperty("verificationRepository").orNull
  val pluginGroup = "io\\.github\\.guslarz\\.gradleplugins(\\..*)?"
  repositories {
    if (repository != null) {
      exclusiveContent {
        forRepository { maven { url = uri(repository) } }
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
