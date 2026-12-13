"""Check release marker POMs and their implementation artifacts."""

import io
from pathlib import Path
import sys
from urllib.request import urlopen
import xml.etree.ElementTree as ET
from zipfile import ZipFile


GROUP = "io.github.guslarz.gradleplugins"
PORTAL = "https://plugins.gradle.org"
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


def check(version, repository):
    if repository is None:
        check_portal_listings(version)

    def read(path):
        if repository is None:
            return fetch(f"{PORTAL}/m2/{path}")
        return (repository / path).read_bytes()

    expected_poms = set()
    for artifact, suffixes in PLUGINS.items():
        implementation = f"{GROUP.replace('.', '/')}/{artifact}/{version}/{artifact}-{version}"
        implementation_pom = f"{implementation}.pom"
        expected_poms.add(implementation_pom)
        check_central_metadata = repository is not None and artifact == "module-discovery"
        if check_central_metadata:
            check_central_pom(ET.fromstring(read(implementation_pom)), implementation_pom)
            for classifier in ("sources", "javadoc"):
                with ZipFile(io.BytesIO(read(f"{implementation}-{classifier}.jar"))) as jar:
                    assert len(jar.namelist()) > 1, (implementation, classifier)

        public_ids = [f"{GROUP}.{suffix}" for suffix in suffixes]
        for plugin_id in public_ids:
            marker_name = f"{plugin_id}.gradle.plugin"
            marker = f"{plugin_id.replace('.', '/')}/{marker_name}/{version}/{marker_name}-{version}.pom"
            expected_poms.add(marker)
            marker_pom = ET.fromstring(read(marker))
            if check_central_metadata:
                check_central_pom(marker_pom, marker)
            dependency, = marker_pom.findall("./{*}dependencies/{*}dependency")
            coordinates = tuple(dependency.findtext(f"{{*}}{key}") for key in ("groupId", "artifactId", "version"))
            assert coordinates == (GROUP, artifact, version), (marker, coordinates)

        with ZipFile(io.BytesIO(read(f"{implementation}.jar"))) as jar:
            files = set(jar.namelist())
            descriptors = {entry for entry in files
                           if entry.startswith("META-INF/gradle-plugins/") and entry.endswith(".properties")}
            assert descriptors == {f"META-INF/gradle-plugins/{plugin_id}.properties" for plugin_id in public_ids}, descriptors
            for descriptor in descriptors:
                line, = [line for line in jar.read(descriptor).decode().splitlines()
                         if line.startswith("implementation-class=")]
                class_name = line.split("=", 1)[1]
                assert f"{class_name.replace('.', '/')}.class" in files, descriptor

    if repository is not None:
        actual_poms = {path.relative_to(repository).as_posix() for path in repository.rglob("*.pom")}
        assert actual_poms == expected_poms, actual_poms ^ expected_poms


if __name__ == "__main__":
    if len(sys.argv) not in (2, 3):
        sys.exit(f"Usage: {sys.argv[0]} VERSION [LOCAL_REPOSITORY]")
    try:
        check(sys.argv[1], Path(sys.argv[2]) if len(sys.argv) == 3 else None)
    except OSError as error:
        sys.exit(str(error))
