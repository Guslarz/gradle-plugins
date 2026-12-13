plugins {
  `java-gradle-plugin`
}

group = "com.guslarz.gradleplugins"

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

gradlePlugin {
  plugins {
    create("gitVersioning") {
      id = "com.guslarz.gradleplugins.git-versioning"
      implementationClass = "com.guslarz.gradleplugins.GitVersioningPlugin"
    }
  }
}
