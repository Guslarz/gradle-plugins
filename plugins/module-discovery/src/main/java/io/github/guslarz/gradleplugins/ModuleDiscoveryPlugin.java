package io.github.guslarz.gradleplugins;

import java.io.File;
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
    File rootDir = settings.getRootDir();
    for (String root : List.of("apps", "images", "libs")) {
      discover(settings, new File(rootDir, root), ":" + root + ":");
    }
    if (new File(rootDir, "frontend/build.gradle.kts").isFile()) {
      settings.include(":frontend");
    }
  }

  private void discover(Settings settings, File directory, String prefix) {
    if (!directory.exists()) {
      return;
    }
    var children = directory.listFiles(File::isDirectory);
    if (children == null) {
      throw new GradleException("Cannot list modules in " + directory);
    }
    for (File child : children) {
      String projectPath = prefix + child.getName();
      if (new File(child, "build.gradle.kts").exists()) {
        register(settings, projectPath, child);
      } else {
        discover(settings, child, projectPath + "-");
      }
    }
  }

  private void register(Settings settings, String projectPath, File directory) {
    var existing = settings.findProject(projectPath);
    if (existing != null) {
      String moduleDir = settings.getRootDir().toPath().relativize(directory.toPath())
          .toString().replace(File.separatorChar, '/');
      throw new GradleException("Module path " + projectPath + " of " + moduleDir
          + " already used by " + existing.getProjectDir());
    }
    settings.include(projectPath);
    settings.project(projectPath).setProjectDir(directory);
  }
}
