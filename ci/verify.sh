#!/usr/bin/env bash
set -euo pipefail

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
cd "$repo"
gradle=(./gradlew --no-daemon --build-cache)
release_args=()
release_tasks=()
if (( $# > 2 )); then
  echo "Usage: $0 [release-tag [verified-repository-output]]" >&2
  exit 2
fi
if (( $# >= 1 )); then
  release_args+=("-PreleaseTag=$1")
  release_tasks+=(verifyReleaseVersion)
fi

"${gradle[@]}" build --continue

# Give the fixture the sibling checkout layout used in docs/using-plugins.md.
ln -s "$repo" "$scratch/gradle-plugins"
composite="$scratch/consumer"
cp -R ci/consumer "$composite"
cp -R config "$composite/"
mkdir "$composite/gradle"
cp gradle/libs.versions.toml "$composite/gradle/"
"${gradle[@]}" -p "$composite" :libs:sample-api:build
test -f "$composite/libs/sample/api/build/libs/sample-api.jar"

repository="$scratch/maven"
for build in plugins/module-discovery plugins/conventions build-logic/versioning/portal; do
  "${gradle[@]}" -p "$build" "${release_args[@]}" -PportalPublication "-PverificationRepository=$repository" \
    "${release_tasks[@]}" validatePlugins publishAllPublicationsToVerificationRepository
done

marker_dir="$repository/io/github/guslarz/gradleplugins/module-discovery/io.github.guslarz.gradleplugins.module-discovery.gradle.plugin"
versions=("$marker_dir"/*/)
if (( ${#versions[@]} != 1 )) || [[ ! -d ${versions[0]} ]]; then
  echo "Expected one module discovery marker version in $marker_dir" >&2
  exit 1
fi
version=$(basename -- "${versions[0]}")
if (( $# >= 1 )); then
  test "$version" = "${1#v}"
fi
bash ci/verify-publication.sh "$version" "$repository"

if (( $# == 2 )); then
  mkdir -p -- "$2"
  cp -R -- "$repository/." "$2/"
fi

if (( $# == 0 )); then
  ./ci/verify-versioning.sh
  python3 ci/test-release-tag.py
fi
