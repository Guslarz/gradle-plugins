#!/usr/bin/env bash
set -euo pipefail

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
cd "$repo"
gradle=(./gradlew --no-daemon)
release_args=()
release_tasks=()
if (( $# > 1 )); then
  echo "Usage: $0 [release-tag]" >&2
  exit 2
fi
if (( $# == 1 )); then
  release_args+=("-PreleaseTag=$1")
  release_tasks+=(verifyReleaseVersion)
fi

"${gradle[@]}" build --continue

composite="$scratch/composite"
cp -R ci/consumer "$composite"
cp -R config "$composite/"
mkdir "$composite/gradle"
cp gradle/libs.versions.toml "$composite/gradle/"
export PLUGIN_CHECKOUT="$repo"
cat > "$composite/settings.gradle.kts" <<'GRADLE'
pluginManagement {
  val checkout = file(System.getenv("PLUGIN_CHECKOUT"))
  includeBuild(checkout.resolve("settings").absolutePath)
  includeBuild(checkout.resolve("conventions").absolutePath)
}
plugins {
  id("settings.module-discovery")
}
rootProject.name = "checkout-consumer"
dependencyResolutionManagement {
  repositories { mavenCentral() }
}
GRADLE
printf 'plugins { id("jvm.lib-conventions") }\n' > "$composite/libs/sample/api/build.gradle.kts"
"${gradle[@]}" -p "$composite" :libs:sample-api:build
test -f "$composite/libs/sample/api/build/libs/sample-api.jar"

repository="$scratch/maven"
"${gradle[@]}" -p module-discovery "${release_args[@]}" "-PverificationRepository=$repository" \
  "${release_tasks[@]}" validatePlugins publishAllPublicationsToVerificationRepository
version=$("${gradle[@]}" -q -p module-discovery "${release_args[@]}" printVersion)
public_id=com.guslarz.gradleplugins.module-discovery
python3 - "$repository" "$version" "$public_id" <<'PY'
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from zipfile import ZipFile

repo, version, plugin_id = sys.argv[1:]
repo = Path(repo)
marker_id = f"{plugin_id}.gradle.plugin"
marker = repo / plugin_id.replace(".", "/") / marker_id / version / f"{marker_id}-{version}.pom"
implementation = repo / "com/guslarz/gradleplugins/module-discovery" / version
jar = implementation / f"module-discovery-{version}.jar"
dependency = ET.parse(marker).find("./{*}dependencies/{*}dependency")
assert dependency is not None, marker
assert [dependency.findtext(f"{{*}}{key}") for key in ("groupId", "artifactId", "version")] == [
    "com.guslarz.gradleplugins", "module-discovery", version
], marker
assert set(repo.rglob("*.pom")) == {marker, implementation / f"module-discovery-{version}.pom"}
with ZipFile(jar) as artifact:
    descriptors = [entry for entry in artifact.namelist()
                   if entry.startswith("META-INF/gradle-plugins/") and entry.endswith(".properties")]
    assert descriptors == [f"META-INF/gradle-plugins/{plugin_id}.properties"], descriptors
PY

published="$scratch/published"
cp -R ci/consumer "$published"
export PLUGIN_VERIFICATION_REPOSITORY="$repository"
cat > "$published/settings.gradle.kts" <<GRADLE
pluginManagement {
  repositories {
    maven { url = uri(System.getenv("PLUGIN_VERIFICATION_REPOSITORY")) }
  }
}
plugins {
  id("$public_id") version "$version"
}
rootProject.name = "published-consumer"
GRADLE
printf 'plugins { java }\n' > "$published/libs/sample/api/build.gradle.kts"

build_published_consumer() {
  # Use a fresh cache for artifact resolution while reusing the wrapper distribution.
  local gradle_home
  gradle_home=$(mktemp -d "$scratch/gradle.XXXXXX")
  ln -s "${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper" "$gradle_home/wrapper"
  GRADLE_USER_HOME="$gradle_home" "${gradle[@]}" -p "$published" :libs:sample-api:build
}

build_published_consumer
test -f "$published/libs/sample/api/build/libs/sample-api.jar"

expect_resolution_failure() {
  local artifact=$1 expected=$2
  mv -- "$artifact" "$scratch/removed-artifact"
  if build_published_consumer > "$scratch/consumer.log" 2>&1 ||
    ! grep -Fq "$expected" "$scratch/consumer.log"; then
    cat "$scratch/consumer.log" >&2
    echo "Expected resolution to fail without $artifact" >&2
    exit 1
  fi
  mv -- "$scratch/removed-artifact" "$artifact"
}

marker_dir="$repository/${public_id//./\/}/$public_id.gradle.plugin/$version"
implementation_dir="$repository/com/guslarz/gradleplugins/module-discovery/$version"
expect_resolution_failure "$marker_dir" "$public_id.gradle.plugin"
expect_resolution_failure "$implementation_dir" "com.guslarz.gradleplugins:module-discovery:$version"
printf 'Verified %s version %s\n' "$public_id" "$version"
