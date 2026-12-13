plugins {
  id("io.github.guslarz.gradleplugins.git-versioning")
  id("com.gradle.plugin-publish") version "2.2.1"
}

group = "io.github.guslarz.gradleplugins"

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

gradlePlugin {
  website = "https://github.com/Guslarz/gradle-plugins/blob/master/docs/plugins.md"
  vcsUrl = "https://github.com/Guslarz/gradle-plugins"
  plugins {
    create("moduleDiscovery") {
      id = "io.github.guslarz.gradleplugins.module-discovery"
      implementationClass = "io.github.guslarz.gradleplugins.ModuleDiscoveryPlugin"
      displayName = "Module Discovery"
      description = "Discovers Gradle modules under apps, images and libs and includes the frontend workspace."
      tags = listOf("settings", "modules", "monorepo")
    }
  }
}

providers.gradleProperty("verificationRepository").orNull?.let { repositoryPath ->
  publishing.repositories.maven {
    name = "verification"
    url = uri(repositoryPath)
  }
}

tasks.named("publishPlugins") {
  dependsOn("verifyReleaseVersion")
}
