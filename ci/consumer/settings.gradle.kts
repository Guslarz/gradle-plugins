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
