plugins {
  id("io.github.guslarz.gradleplugins.git-versioning")
  id("com.gradle.plugin-publish") version "2.2.1"
}

group = "io.github.guslarz.gradleplugins"

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

val repositoryUrl = "https://github.com/Guslarz/gradle-plugins"
val pluginName = "Module Discovery"
val pluginDescription = "Discovers Gradle modules under apps, images and libs and includes the frontend workspace."

gradlePlugin {
  website = "$repositoryUrl/blob/master/docs/plugins.md"
  vcsUrl = repositoryUrl
  plugins {
    create("moduleDiscovery") {
      id = "io.github.guslarz.gradleplugins.module-discovery"
      implementationClass = "io.github.guslarz.gradleplugins.ModuleDiscoveryPlugin"
      displayName = pluginName
      description = pluginDescription
      tags = listOf("settings", "modules", "monorepo")
    }
  }
}

description = pluginDescription
apply(from = "../../gradle/plugin-publication.gradle.kts")

publishing.publications.withType<MavenPublication>().configureEach {
  pom.name.set(pluginName)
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
