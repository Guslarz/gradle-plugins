package com.guslarz.gradleplugins;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import org.gradle.api.GradleException;
import org.gradle.api.Plugin;
import org.gradle.api.initialization.Settings;

/** Includes modules from the repository layout during settings evaluation. */
public final class ModuleDiscoveryPlugin implements Plugin<Settings> {
  /** Creates the settings plugin. */
  public ModuleDiscoveryPlugin() {
  }

  @Override
  public void apply(Settings settings) {
    for (String root : List.of("apps", "images", "libs")) {
      discover(settings, List.of(root));
    }
    if (new File(settings.getRootDir(), "frontend/build.gradle.kts").isFile()) {
      settings.include(":frontend");
    }
  }

  private void discover(Settings settings, List<String> path) {
    var directory = new File(settings.getRootProject().getProjectDir(), String.join("/", path));
    if (!directory.exists()) {
      return;
    }
    var children = directory.listFiles(File::isDirectory);
    if (children == null) {
      throw new GradleException("Cannot list modules in " + directory);
    }
    for (File child : children) {
      var childPath = new ArrayList<>(path);
      childPath.add(child.getName());
      if (new File(child, "build.gradle.kts").exists()) {
        register(settings, childPath);
      } else {
        discover(settings, childPath);
      }
    }
  }

  private void register(Settings settings, List<String> path) {
    String projectPath = ":" + path.getFirst() + ":"
        + String.join("-", path.subList(1, path.size()));
    String moduleDir = String.join("/", path);
    var existing = settings.findProject(projectPath);
    if (existing != null) {
      throw new GradleException("Module path " + projectPath + " of " + moduleDir
          + " already used by " + existing.getProjectDir());
    }
    settings.include(projectPath);
    settings.project(projectPath).setProjectDir(new File(settings.getRootDir(), moduleDir));
  }
}
