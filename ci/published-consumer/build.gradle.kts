plugins {
  id("io.github.guslarz.gradleplugins.git-versioning")
  id("io.github.guslarz.gradleplugins.docker.image-conventions") apply false
  id("io.github.guslarz.gradleplugins.docs.reference-conventions") apply false
  id("io.github.guslarz.gradleplugins.frontend.app-conventions") apply false
  id("io.github.guslarz.gradleplugins.frontend.workspace-conventions") apply false
  id("io.github.guslarz.gradleplugins.jvm.code-analysis-conventions") apply false
  id("io.github.guslarz.gradleplugins.jvm.common-conventions") apply false
  id("io.github.guslarz.gradleplugins.jvm.h2-tools-conventions") apply false
  id("io.github.guslarz.gradleplugins.jvm.lib-conventions") apply false
  id("io.github.guslarz.gradleplugins.jvm.test-fixtures-conventions") apply false
  id("io.github.guslarz.gradleplugins.springboot.app-conventions") apply false
  id("io.github.guslarz.gradleplugins.springboot.common-conventions") apply false
  id("io.github.guslarz.gradleplugins.springboot.lib-conventions") apply false
}

tasks.register("assertVersion") {
  val resolvedVersion = version.toString()
  doLast { check(resolvedVersion == "1.2.3") { "Unexpected Git version: $resolvedVersion" } }
}
