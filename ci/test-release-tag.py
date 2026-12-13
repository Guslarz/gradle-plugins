"""Check Git tag selection without publishing or touching repository refs."""

import os
from pathlib import Path
import runpy
import subprocess
import tempfile
import unittest


prepare_tag = runpy.run_path(Path(__file__).with_name("prepare-release-tag.py"))["prepare_tag"]


class ReleaseTagTest(unittest.TestCase):
    def setUp(self):
        repo = Path(__file__).resolve().parent.parent
        self.original_directory = Path.cwd()
        self.scratch = tempfile.TemporaryDirectory()
        self.addCleanup(self.scratch.cleanup)
        os.chdir(self.scratch.name)
        self.addCleanup(os.chdir, self.original_directory)
        object_format = subprocess.check_output(
            ["git", "-C", repo, "rev-parse", "--show-object-format"], text=True
        ).strip()
        self.git("init", "--quiet", f"--object-format={object_format}")
        self.git("fetch", "--quiet", "--no-tags", str(repo), "HEAD")
        self.git("checkout", "--quiet", "--detach", "FETCH_HEAD")

    def git(self, *args):
        return subprocess.check_output(
            ["git", "-c", "tag.gpgSign=false", *args], text=True
        ).strip()

    def test_first_minor_release_and_retry(self):
        self.assertEqual(prepare_tag("minor", "123"), "v0.1.0")
        self.assertEqual(prepare_tag("minor", "123"), "v0.1.0")
        self.assertEqual(self.git("rev-parse", "v0.1.0^{commit}"), self.git("rev-parse", "HEAD"))
        with self.assertRaisesRegex(ValueError, "already has a release tag"):
            prepare_tag("minor", "124")

    def test_numeric_bumps_from_highest_stable_tag(self):
        for tag in ("v1.9.9", "v1.10.2", "v1.10.1", "v9.0.0-rc.1"):
            self.git("tag", tag, "HEAD^")
        for bump, expected in (("major", "v2.0.0"), ("minor", "v1.11.0"), ("patch", "v1.10.3")):
            with self.subTest(bump=bump):
                self.assertEqual(prepare_tag(bump, "123"), expected)
                self.git("tag", "--delete", expected)

    def test_rejects_tag_elsewhere(self):
        self.git("tag", "v0.1.0", "HEAD")
        self.git("checkout", "--quiet", "--detach", "HEAD^")
        with self.assertRaisesRegex(ValueError, "outside the candidate"):
            prepare_tag("minor", "123")


if __name__ == "__main__":
    unittest.main()
