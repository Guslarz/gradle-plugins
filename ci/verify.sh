#!/usr/bin/env bash
set -euo pipefail

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
cd "$repo"
gradle=(./gradlew --no-daemon --build-cache)
release_args=()
if (( $# > 3 )); then
  echo "Usage: $0 [release-tag [verified-repository-output [release-matrix-output]]]" >&2
  exit 2
fi
if (( $# >= 1 )); then
  release_args+=("-PreleaseTag=$1")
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
matrix="$scratch/release-matrix.json"
"${gradle[@]}" -p gradle/release "${release_args[@]}" -PportalPublication \
  "-PverificationRepository=$repository" "-PreleaseManifest=$matrix" verifyPublications

version=$(python3 -c 'import json, sys; print(json.load(sys.stdin)["include"][0]["version"])' < "$matrix")
if (( $# >= 1 )); then
  test "$version" = "${1#v}"
fi
bash ci/verify-publication.sh "$version" "$repository"

if (( $# >= 2 )); then
  mkdir -p -- "$2"
  cp -R -- "$repository/." "$2/"
fi
if (( $# == 3 )); then
  cp -- "$matrix" "$3"
fi

if (( $# == 0 )); then
  ./ci/verify-versioning.sh
  python3 ci/test-release-tag.py
fi
