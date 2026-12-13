#!/usr/bin/env bash
set -euo pipefail

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
source_repo=$(cd -- "${1:-$repo}" && pwd)
format=$(git -C "$source_repo" rev-parse --show-object-format)
scratch=$(mktemp -d)
trap 'rm -rf -- "$scratch"' EXIT

# Reuse two existing commits in a separate repository. Create fixture tags only here.
git -C "$scratch" init --quiet --object-format="$format" --template=
git -C "$scratch" fetch --quiet --no-tags "$source_repo" HEAD
head=$(git -C "$scratch" rev-parse FETCH_HEAD)
parent=$(git -C "$scratch" rev-parse FETCH_HEAD^1)
git -C "$scratch" update-ref --no-deref HEAD "$head"
git -C "$scratch" read-tree HEAD
# The fixture build needs only Git objects, plus matching tracked files for the clean check.
git -C "$scratch" checkout-index --all --prefix="$scratch/"

fixture="$scratch/versioning-fixture"
mkdir "$fixture"
export VERSIONING_BUILD="$repo/build-logic/versioning"
cat > "$fixture/settings.gradle.kts" <<'GRADLE'
pluginManagement {
  includeBuild(System.getenv("VERSIONING_BUILD"))
}
rootProject.name = "versioning-fixture"
GRADLE
cat > "$fixture/build.gradle.kts" <<'GRADLE'
plugins {
  id("io.github.guslarz.gradleplugins.git-versioning")
  java
}

tasks.register("assertVersion") {
  val actual = version.toString()
  val expected = providers.gradleProperty("expectedVersion")
  doLast { check(actual == expected.get()) { "Expected ${expected.get()}, got $actual" } }
}
GRADLE

gradle=("$repo/gradlew" -p "$fixture" --console=plain --build-cache -q)
expect_failure() {
  local error=$1
  shift
  if "${gradle[@]}" "$@" > "$scratch/gradle.log" 2>&1 ||
    ! grep -Fq "$error" "$scratch/gradle.log"; then
    cat "$scratch/gradle.log" >&2
    echo "Expected failure containing $error" >&2
    exit 1
  fi
}

"${gradle[@]}" assertVersion "-PexpectedVersion=0.0.0-dev.$head"
git -C "$scratch" -c tag.gpgSign=false tag v1.2.3 "$head"
"${gradle[@]}" assertVersion verifyReleaseVersion -PexpectedVersion=1.2.3 -PreleaseTag=v1.2.3
git -C "$scratch" -c tag.gpgSign=false tag -d v1.2.3 >/dev/null
git -C "$scratch" -c tag.gpgSign=false -c user.name=Fixture -c user.email=fixture@example.invalid \
  tag -a v2.3.4 "$head" -m 'Annotated test tag'
"${gradle[@]}" assertVersion verifyReleaseVersion -PexpectedVersion=2.3.4 -PreleaseTag=v2.3.4
expect_failure 'Expected a release tag in vMAJOR.MINOR.PATCH format' help -PreleaseTag=v02.3.4
git -C "$scratch" -c tag.gpgSign=false tag v3.4.5 "$parent"
expect_failure 'Release tag v3.4.5 does not point to HEAD' help -PreleaseTag=v3.4.5
git -C "$scratch" -c tag.gpgSign=false tag v4.5.6 "$head"
expect_failure 'Multiple release tags on HEAD' help
git -C "$scratch" tag -d v4.5.6 >/dev/null
git -C "$scratch" add -f -- versioning-fixture/build.gradle.kts
expect_failure 'Release requires clean tracked sources' help -PreleaseTag=v2.3.4
printf 'Verified Git version rules in a %s consumer checkout\n' "$format"
