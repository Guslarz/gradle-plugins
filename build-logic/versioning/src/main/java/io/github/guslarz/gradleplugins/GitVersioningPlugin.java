package io.github.guslarz.gradleplugins;

import java.util.List;
import java.util.regex.Pattern;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.Project;

public final class GitVersioningPlugin implements Plugin<Project> {
  private static final String NUMBER = "(0|[1-9][0-9]*)";
  private static final Pattern VERSION_TAG =
      Pattern.compile("v" + NUMBER + "\\." + NUMBER + "\\." + NUMBER);

  @Override
  public void apply(Project project) {
    var releaseTag = project.getProviders().gradleProperty("releaseTag");
    project.setVersion(resolveVersion(project, releaseTag.getOrNull()));

    project.getTasks().register("verifyReleaseVersion", task -> {
      task.setGroup("verification");
      task.setDescription("Verifies that the configured version still matches the Git release tag.");
      task.notCompatibleWithConfigurationCache("Reads the current checkout before publishing");
      task.doLast(ignored -> {
        if (!releaseTag.isPresent()) {
          throw new GradleException("Release verification requires -PreleaseTag=vMAJOR.MINOR.PATCH");
        }
        if (!project.getVersion().toString().equals(resolveVersion(project, releaseTag.get()))) {
          throw new GradleException("Git release version changed during the build");
        }
      });
    });
  }

  private static String resolveVersion(Project project, String requestedTag) {
    String head = git(project, "rev-parse", "--verify", "HEAD");
    var tags = git(project, "tag", "--points-at", head).lines()
        .filter(tag -> VERSION_TAG.matcher(tag).matches()).toList();

    if (requestedTag != null) {
      if (!VERSION_TAG.matcher(requestedTag).matches()) {
        throw new GradleException("Expected a release tag in vMAJOR.MINOR.PATCH format");
      }
      String taggedCommit = git(project, "rev-parse", "--verify", "refs/tags/" + requestedTag + "^{commit}");
      if (!head.equals(taggedCommit)) {
        throw new GradleException("Release tag " + requestedTag + " does not point to HEAD");
      }
      if (!git(project, "status", "--porcelain", "--untracked-files=no").isEmpty()) {
        throw new GradleException("Release requires clean tracked sources");
      }
    }
    if (tags.size() > 1) {
      throw new GradleException("Multiple release tags on HEAD: " + tags);
    }
    if (requestedTag != null && !tags.equals(List.of(requestedTag))) {
      throw new GradleException("Expected " + requestedTag + " to be the only release tag on HEAD");
    }
    return tags.isEmpty() ? "0.0.0-dev." + head : tags.getFirst().substring(1);
  }

  private static String git(Project project, String... arguments) {
    var result = project.getProviders().exec(spec -> {
      spec.workingDir(project.getRootDir());
      spec.executable("git");
      spec.args(List.of(arguments));
      spec.setIgnoreExitValue(true);
    });
    String output = result.getStandardOutput().getAsText().get().strip();
    if (result.getResult().get().getExitValue() != 0) {
      throw new GradleException("git " + String.join(" ", arguments) + " failed: "
          + result.getStandardError().getAsText().get().strip());
    }
    return output;
  }
}
