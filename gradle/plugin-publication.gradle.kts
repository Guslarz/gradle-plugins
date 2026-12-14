import groovy.json.JsonOutput
import org.gradle.plugin.devel.GradlePluginDevelopmentExtension

val repositoryUrl = "https://github.com/Guslarz/gradle-plugins"
val pluginWebsite = extensions.getByType<GradlePluginDevelopmentExtension>().website

extensions.configure<PublishingExtension> {
  publications.withType<MavenPublication>().configureEach {
    pom {
      name.convention(project.name)
      description.convention(project.description)
      url.set(pluginWebsite)
      licenses {
        license {
          name.set("MIT License")
          url.set("$repositoryUrl/blob/master/LICENSE")
        }
      }
      developers {
        developer {
          id.set("Guslarz")
          name.set("Stanisław Kaczmarek")
        }
      }
      scm {
        url.set(repositoryUrl)
        connection.set("scm:git:$repositoryUrl.git")
      }
    }
  }
}

if (providers.gradleProperty("verificationRepository").isPresent) {
  val publishing = extensions.getByType<PublishingExtension>()
  val coordinates = providers.provider {
    val publication = publishing.publications.getByName("pluginMaven") as MavenPublication
    mapOf("group" to publication.groupId, "artifact" to publication.artifactId, "version" to publication.version)
  }
  tasks.register("writeReleasePublication") {
    val output = layout.buildDirectory.file("release-publication.json")
    inputs.property("coordinates", coordinates)
    outputs.file(output)
    doLast {
      output.get().asFile.writeText(JsonOutput.toJson(coordinates.get()) + "\n")
    }
  }
}
