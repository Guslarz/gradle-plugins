"""Prepare the local release tag for a workflow run."""

import re
import subprocess
import sys


STABLE_TAG = re.compile(r"v(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)")
COMPONENTS = ("major", "minor", "patch")


def git(*args):
    return subprocess.check_output(["git", *args], text=True).strip()


def stable_tags(*args):
    return [tag for tag in git("tag", "--list", *args).splitlines() if STABLE_TAG.fullmatch(tag)]


def next_tag(tags, bump):
    versions = [tuple(map(int, STABLE_TAG.fullmatch(tag).groups())) for tag in tags]
    version = list(max(versions, default=(0, 0, 0)))
    component = COMPONENTS.index(bump)
    version[component:] = [version[component] + 1] + [0] * (2 - component)
    return "v" + ".".join(map(str, version))


def prepare_tag(bump, run_id):
    message = f"Release workflow run {run_id}"
    existing = stable_tags("--points-at", "HEAD")
    if existing:
        if len(existing) == 1:
            ref = f"refs/tags/{existing[0]}"
            if git("for-each-ref", "--format=%(objecttype) %(contents:subject)", ref) == f"tag {message}":
                return existing[0]
        raise ValueError(f"HEAD already has a release tag: {', '.join(existing)}")

    tag = next_tag(stable_tags("--merged", "HEAD"), bump)
    if tag in stable_tags():
        raise ValueError(f"{tag} already exists outside the candidate's history")

    git("-c", "user.name=github-actions[bot]",
        "-c", "user.email=41898282+github-actions[bot]@users.noreply.github.com",
        "-c", "tag.gpgSign=false", "tag", "-a", tag, "-m", message)
    return tag


if __name__ == "__main__":
    args = sys.argv[1:]
    if len(args) != 2 or args[0] not in COMPONENTS or not args[1].isdigit():
        sys.exit("Usage: prepare-release-tag.py {major|minor|patch} RUN_ID")
    try:
        print(prepare_tag(*args))
    except (ValueError, subprocess.CalledProcessError) as error:
        sys.exit(str(error))
