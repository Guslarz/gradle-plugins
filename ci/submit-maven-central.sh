#!/usr/bin/env bash
set -euo pipefail

if (( $# != 2 )) || [[ ! $2 =~ ^v(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)$ ]]; then
  echo "Usage: $0 VERIFIED_REPOSITORY vMAJOR.MINOR.PATCH" >&2
  exit 2
fi
: "${MAVEN_CENTRAL_USERNAME:?Missing Central publishing token username}"
: "${MAVEN_CENTRAL_PASSWORD:?Missing Central publishing token password}"
: "${MAVEN_CENTRAL_SIGNING_KEY:?Missing Central signing key}"
: "${MAVEN_CENTRAL_SIGNING_PASSWORD:?Missing Central signing key passphrase}"

cd -- "$1"
version=${2#v}
group_path=io/github/guslarz/gradleplugins
artifact=module-discovery
marker=io.github.guslarz.gradleplugins.module-discovery.gradle.plugin
implementation="$group_path/$artifact/$version/$artifact-$version"
files=(
  "$implementation.pom" "$implementation.module"
  "$implementation.jar" "$implementation-sources.jar" "$implementation-javadoc.jar"
  "$group_path/$artifact/$marker/$version/$marker-$version.pom"
)

scratch=$(mktemp -d)
export GNUPGHOME="$scratch/gnupg"
mkdir -m 700 -- "$GNUPGHOME"
cleanup() {
  gpgconf --kill gpg-agent || true
  rm -r -- "$scratch"
}
trap cleanup EXIT
printf '%s\n' "$MAVEN_CENTRAL_SIGNING_KEY" | gpg --batch --import

entries=()
for file in "${files[@]}"; do
  for entry in "$file" "$file.md5" "$file.sha1"; do
    if [[ ! -s $entry ]]; then
      printf 'Missing verified release file %s\n' "$entry" >&2
      exit 1
    fi
    entries+=("$entry")
  done
  printf '%s\n' "$MAVEN_CENTRAL_SIGNING_PASSWORD" |
    gpg --batch --yes --pinentry-mode loopback --passphrase-fd 0 --armor --detach-sign "$file"
  entries+=("$file.asc")
done

bundle="$scratch/$artifact-$version.zip"
zip -q "$bundle" "${entries[@]}"
token=$(printf '%s:%s' "$MAVEN_CENTRAL_USERNAME" "$MAVEN_CENTRAL_PASSWORD" | base64 -w0)
printf 'Authorization: Bearer %s\n' "$token" |
  curl --fail-with-body --silent --show-error --max-time 120 --header @- \
    --form "bundle=@$bundle;type=application/octet-stream" \
    "https://central.sonatype.com/api/v1/publisher/upload?name=$artifact-$version&publishingType=USER_MANAGED"
printf '\n'
