import groovy.json.JsonOutput
import groovy.json.JsonSlurper

val checkoutRoot = rootDir.resolve("../..").canonicalFile
val releaseBuilds = gradle.includedBuilds

tasks.register("verifyPublications") {
  val manifest = layout.file(providers.gradleProperty("releaseManifest").map { file(it) })
  outputs.file(manifest)
  val publicationFiles = releaseBuilds.associate { build ->
    val buildPath = build.projectDir.relativeTo(checkoutRoot).invariantSeparatorsPath
    buildPath to build.projectDir.resolve("build/release-publication.json")
  }
  inputs.files(publicationFiles.values)
  inputs.property("buildPaths", publicationFiles.keys.toList())

  releaseBuilds.forEach { build ->
    dependsOn(build.task(":validatePlugins"), build.task(":publishAllPublicationsToVerificationRepository"))
    dependsOn(build.task(":writeReleasePublication"))
    if (providers.gradleProperty("releaseTag").isPresent) {
      dependsOn(build.task(":verifyReleaseVersion"))
    }
  }

  doLast {
    val entries = publicationFiles.map { (build, path) ->
      val publication = JsonSlurper().parse(path) as Map<*, *>
      mapOf("build" to build) + publication
    }
    check(entries.isNotEmpty() && entries.map { it["version"] }.distinct().size == 1) {
      "Expected all Gradle plugin publications to share one release version."
    }
    manifest.get().asFile.writeText(JsonOutput.toJson(mapOf("include" to entries)) + "\n")
  }
}
