plugins {
  id("io.github.guslarz.gradleplugins.frontend.app-conventions")
}

frontendApplication {
  angularProject.set("sample")
  outputPath.set("dist/sample/browser")
}
