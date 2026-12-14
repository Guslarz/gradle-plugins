plugins {
  id("io.github.guslarz.gradleplugins.git-versioning")
  id("com.gradle.plugin-publish") version "2.2.1"
}

group = "io.github.guslarz.gradleplugins"
description = "Derives a Gradle project's version from stable Git tags in its checkout."

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

// The included build supplies versioning before any release has been published.
sourceSets.main {
  java.srcDir("../src/main/java")
}

gradlePlugin {
  website = "https://github.com/Guslarz/gradle-plugins/blob/master/docs/publishing.md"
  vcsUrl = "https://github.com/Guslarz/gradle-plugins"
  plugins {
    create("gitVersioning") {
      id = "io.github.guslarz.gradleplugins.git-versioning"
      implementationClass = "io.github.guslarz.gradleplugins.GitVersioningPlugin"
      displayName = "Git Versioning"
      description = project.description
      tags = listOf("git", "versioning")
    }
  }
}

apply(from = "../../../gradle/plugin-publication.gradle.kts")

providers.gradleProperty("verificationRepository").orNull?.let { repositoryPath ->
  publishing.repositories.maven {
    name = "verification"
    url = uri(repositoryPath)
  }
}

tasks.named("publishPlugins") {
  dependsOn("verifyReleaseVersion")
}
