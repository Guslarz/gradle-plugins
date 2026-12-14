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

repo=$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")/.." && pwd)
cd -- "$1"
version=${2#v}
manifest=$(python3 "$repo/ci/verify-published-artifacts.py" "$version" . --list-central-files)
mapfile -t files <<< "$manifest"

scratch=$(mktemp -d)
export GNUPGHOME="$scratch/gnupg"
mkdir -m 700 -- "$GNUPGHOME"
cleanup() {
  gpgconf --kill gpg-agent || true
  rm -r -- "$scratch"
}
trap cleanup EXIT
printf '%s\n' "$MAVEN_CENTRAL_SIGNING_KEY" | gpg --batch --import

stage="$scratch/repository"
mkdir -- "$stage"
entries=()
for file in "${files[@]}"; do
  cp --parents -- "$file" "$file.md5" "$file.sha1" "$stage"
  printf '%s\n' "$MAVEN_CENTRAL_SIGNING_PASSWORD" |
    gpg --batch --pinentry-mode loopback --passphrase-fd 0 --armor --detach-sign "$stage/$file"
  entries+=("$file" "$file.md5" "$file.sha1" "$file.asc")
done

deployment="gradle-plugins-$version"
bundle="$scratch/$deployment.zip"
(cd -- "$stage" && zip -q "$bundle" "${entries[@]}")
token=$(printf '%s:%s' "$MAVEN_CENTRAL_USERNAME" "$MAVEN_CENTRAL_PASSWORD" | base64 -w0)
printf 'Authorization: Bearer %s\n' "$token" |
  curl --fail-with-body --silent --show-error --max-time 120 --header @- \
    --form "bundle=@$bundle;type=application/octet-stream" \
    "https://central.sonatype.com/api/v1/publisher/upload?name=$deployment&publishingType=USER_MANAGED"
printf '\n'
