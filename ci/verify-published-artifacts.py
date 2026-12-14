"""Check release marker POMs and their implementation artifacts."""

import argparse
import hashlib
import io
import json
from pathlib import Path
import sys
from urllib.request import urlopen
import xml.etree.ElementTree as ET
from zipfile import ZipFile


GROUP = "io.github.guslarz.gradleplugins"
PORTAL = "https://plugins.gradle.org"
CENTRAL = "https://repo.maven.apache.org/maven2"
PLUGINS = {
    "module-discovery": ("module-discovery",),
    "git-versioning": ("git-versioning",),
    "conventions": (
        "docker.image-conventions",
        "docs.reference-conventions",
        "frontend.app-conventions",
        "frontend.workspace-conventions",
        "jvm.code-analysis-conventions",
        "jvm.common-conventions",
        "jvm.h2-tools-conventions",
        "jvm.lib-conventions",
        "jvm.test-fixtures-conventions",
        "springboot.app-conventions",
        "springboot.common-conventions",
        "springboot.lib-conventions",
    ),
}


def fetch(url):
    try:
        with urlopen(url, timeout=30) as response:
            return response.read()
    except OSError as error:
        raise OSError(f"Could not fetch {url}: {error}") from error


def check_portal_listings(version):
    errors = []
    for suffixes in PLUGINS.values():
        for suffix in suffixes:
            page = f"{PORTAL}/plugin/{GROUP}.{suffix}/{version}"
            try:
                fetch(page)
            except OSError as error:
                errors.append(str(error))
            else:
                print(page, flush=True)
    if errors:
        raise SystemExit("\n".join(errors))


def check_central_pom(pom, path):
    for field in ("name", "description", "url", "licenses/license/name", "licenses/license/url",
                  "developers/developer/name", "scm/url", "scm/connection"):
        element_path = "/".join(f"{{*}}{part}" for part in field.split("/"))
        assert (pom.findtext(element_path) or "").strip(), (path, field)


def check(version, repository, central):
    if repository is None and not central:
        check_portal_listings(version)

    def read(path):
        if repository is None:
            base = CENTRAL if central else f"{PORTAL}/m2"
            return fetch(f"{base}/{path}")
        return (repository / path).read_bytes()

    check_central_metadata = repository is not None or central
    files = []
    for artifact, suffixes in PLUGINS.items():
        implementation = f"{GROUP.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}"
        implementation_pom = f"{implementation}.pom"
        files.extend(f"{implementation}{suffix}" for suffix in
                     (".pom", ".module", ".jar", "-sources.jar", "-javadoc.jar"))
        if check_central_metadata:
            check_central_pom(ET.fromstring(read(implementation_pom)), implementation_pom)
            component = json.loads(read(f"{implementation}.module"))["component"]
            assert (component["group"], component["module"], component["version"]) == (GROUP, artifact, version)
            for classifier in ("sources", "javadoc"):
                archive = f"{implementation}-{classifier}.jar"
                with ZipFile(io.BytesIO(read(archive))) as jar:
                    assert any(not item.is_dir() and item.file_size and not item.filename.startswith("META-INF/")
                               for item in jar.infolist()), archive

        public_ids = [f"{GROUP}.{suffix}" for suffix in suffixes]
        for plugin_id in public_ids:
            marker_name = f"{plugin_id}.gradle.plugin"
            marker = f"{plugin_id.replace('.', '/')}/{marker_name}/{version}/{marker_name}-{version}.pom"
            files.append(marker)
            marker_pom = ET.fromstring(read(marker))
            if check_central_metadata:
                check_central_pom(marker_pom, marker)
                assert marker_pom.findtext("{*}packaging") == "pom", marker
            dependency, = marker_pom.findall("./{*}dependencies/{*}dependency")
            coordinates = tuple(dependency.findtext(f"{{*}}{key}") for key in ("groupId", "artifactId", "version"))
            assert coordinates == (GROUP, artifact, version), (marker, coordinates)

        with ZipFile(io.BytesIO(read(f"{implementation}.jar"))) as jar:
            jar_files = set(jar.namelist())
            descriptors = {entry for entry in jar_files
                           if entry.startswith("META-INF/gradle-plugins/") and entry.endswith(".properties")}
            assert descriptors == {f"META-INF/gradle-plugins/{plugin_id}.properties" for plugin_id in public_ids}, descriptors
            for descriptor in descriptors:
                line, = [line for line in jar.read(descriptor).decode().splitlines()
                         if line.startswith("implementation-class=")]
                class_name = line.split("=", 1)[1]
                assert f"{class_name.replace('.', '/')}.class" in jar_files, descriptor

    if repository is not None:
        expected_poms = {path for path in files if path.endswith(".pom")}
        actual_poms = {path.relative_to(repository).as_posix() for path in repository.rglob("*.pom")}
        assert actual_poms == expected_poms, actual_poms ^ expected_poms
        for path in files:
            data = read(path)
            for algorithm in ("md5", "sha1"):
                sidecar = f"{path}.{algorithm}"
                expected = hashlib.new(algorithm, data, usedforsecurity=False).hexdigest()
                assert read(sidecar).decode().strip() == expected, f"Invalid checksum in {sidecar}"

    return files


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("version")
    parser.add_argument("repository", type=Path, nargs="?")
    mode = parser.add_mutually_exclusive_group()
    mode.add_argument("--central", action="store_true", help="verify the suite in public Maven Central")
    mode.add_argument("--list-central-files", action="store_true", help="print verified paths for a Central bundle")
    args = parser.parse_args()
    if args.central and args.repository is not None:
        parser.error("--central cannot be combined with a local repository")
    if args.list_central_files and args.repository is None:
        parser.error("--list-central-files requires a local repository")

    try:
        files = check(args.version, args.repository, args.central)
        if args.list_central_files:
            print(*files, sep="\n")
    except OSError as error:
        sys.exit(str(error))
