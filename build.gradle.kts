plugins {
  base
}

tasks.named("assemble") {
  dependsOn(gradle.includedBuild("settings").task(":assemble"))
  dependsOn(gradle.includedBuild("conventions").task(":assemble"))
}

tasks.named("check") {
  dependsOn(gradle.includedBuild("settings").task(":check"))
  dependsOn(gradle.includedBuild("conventions").task(":check"))
}
