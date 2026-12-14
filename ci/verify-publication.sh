#!/usr/bin/env bash
set -euo pipefail

if (( $# < 1 || $# > 2 )); then
  echo "Usage: $0 VERSION [LOCAL_REPOSITORY | --central]" >&2
  exit 2
fi

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
version=$1
repository=
repository_args=()
artifact_args=("$version")
if [[ ${2-} == --central ]]; then
  artifact_args+=(--central)
  repository_args+=(-PverifyMavenCentral)
elif (( $# == 2 )); then
  repository=$(cd -- "$2" && pwd)
  artifact_args+=("$repository")
  repository_args+=("-PverificationRepository=$repository")
fi
python3 "$repo/ci/verify-published-artifacts.py" "${artifact_args[@]}"

scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT
consumer="$scratch/consumer"
cp -R "$repo/ci/published-consumer" "$consumer"
cp -R "$repo/ci/consumer/libs/sample/api/src" "$consumer/libs/sample/api/"
cp -R "$repo/config" "$consumer/"
mkdir "$consumer/gradle"
cp "$repo/gradle/libs.versions.toml" "$consumer/gradle/"

# Give the consumer its own Git history and tag, independent of the release checkout.
git -C "$consumer" init --quiet --object-format="$(git -C "$repo" rev-parse --show-object-format)" --template=
git -C "$consumer" fetch --quiet --no-tags "$(git -C "$repo" rev-parse --show-toplevel)" HEAD
git -C "$consumer" update-ref --no-deref HEAD FETCH_HEAD
git -C "$consumer" -c tag.gpgSign=false tag v1.2.3

build_consumer() {
  # Resolve from scratch on each attempt and reuse only the wrapper distribution.
  local gradle_home
  gradle_home=$(mktemp -d "$scratch/gradle.XXXXXX")
  ln -s "${GRADLE_USER_HOME:-$HOME/.gradle}/wrapper" "$gradle_home/wrapper"
  GRADLE_USER_HOME="$gradle_home" "$repo/gradlew" --no-daemon -p "$consumer" \
    "-PpublishedPluginVersion=$version" "${repository_args[@]}" "$@"
}

build_consumer assertVersion :libs:sample-api:build :libs:spring-api:docsReference \
  :apps:service:docsReference :apps:web:docsReference :frontend:docsReference :images:sample:copySources
test -f "$consumer/libs/sample/api/build/libs/sample-api.jar"
test -f "$consumer/frontend/build/docs-reference/module.json"
test -f "$consumer/images/sample/build/resources/Dockerfile"

if [[ -n ${repository-} ]]; then
  cp -R "$repository" "$scratch/negative-repository"
  repository="$scratch/negative-repository"
  repository_args=("-PverificationRepository=$repository")

  expect_resolution_failure() {
    local artifact=$1 expected=$2 result=0
    mv -- "$artifact" "$scratch/removed-artifact"
    build_consumer help > "$scratch/consumer.log" 2>&1 || result=$?
    mv -- "$scratch/removed-artifact" "$artifact"
    if (( result == 0 )) || ! grep -Fq "$expected" "$scratch/consumer.log"; then
      cat "$scratch/consumer.log" >&2
      echo "Expected resolution to fail without $artifact" >&2
      exit 1
    fi
  }

  public_id=io.github.guslarz.gradleplugins.module-discovery
  marker_dir="$repository/${public_id//./\/}/$public_id.gradle.plugin/$version"
  implementation_dir="$repository/io/github/guslarz/gradleplugins/module-discovery/$version"
  expect_resolution_failure "$marker_dir" "$public_id.gradle.plugin"
  expect_resolution_failure "$implementation_dir" "io.github.guslarz.gradleplugins:module-discovery:$version"
fi

printf 'Verified published plugin suite version %s\n' "$version"
