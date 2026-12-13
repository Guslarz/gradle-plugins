plugins {
  `java-gradle-plugin`
}

group = "io.github.guslarz.gradleplugins"

java {
  toolchain.languageVersion = JavaLanguageVersion.of(25)
}

gradlePlugin {
  plugins {
    create("gitVersioning") {
      id = "io.github.guslarz.gradleplugins.git-versioning"
      implementationClass = "io.github.guslarz.gradleplugins.GitVersioningPlugin"
    }
  }
}
