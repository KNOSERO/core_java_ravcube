import importlib.util
import os
from pathlib import Path
import subprocess
import tempfile
import unittest

SPEC = importlib.util.spec_from_file_location(
    "release_version", Path(__file__).resolve().parents[1] / "release-version.py"
)
release = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(release)


class ReleaseVersionTest(unittest.TestCase):
    def test_increments_only_selected_major(self):
        tags = ["v3.9.4", "v3.10.0", "v4.2.0", "v3.11.0-rc1"]
        self.assertEqual("v3.11.0", release.next_tag("release/3.0.0", tags))
        self.assertEqual("v5.0.0", release.next_tag("release/5.0.0", tags))

    def test_older_release_does_not_replace_latest(self):
        pages = [[{"tag_name": "v4.0.0", "draft": False, "prerelease": False}],
                 [{"tag_name": "v5.0.0", "draft": False, "prerelease": True}]]
        self.assertFalse(release.is_latest("v3.12.0", pages))
        self.assertTrue(release.is_latest("v4.1.0", pages))

    def test_invalid_branch_is_rejected(self):
        with self.assertRaises(ValueError):
            release.next_tag("develop", [])

    def test_tag_is_pushed_once_and_resolved_for_merged_head(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            remote = root / "remote.git"
            work = root / "work"
            subprocess.run(["git", "init", "--bare", str(remote)], check=True, capture_output=True)
            subprocess.run(["git", "init", str(work)], check=True, capture_output=True)
            previous = os.getcwd()
            try:
                os.chdir(work)
                release.git("config", "user.name", "Test")
                release.git("config", "user.email", "test@example.com")
                release.git("remote", "add", "origin", str(remote))
                release.git("commit", "--allow-empty", "-m", "first")
                release.git("tag", "-a", "v3.1.0", "-m", "previous")
                release.git("push", "origin", "refs/tags/v3.1.0")
                tag = release.create_tag("release/3.0.0")
                self.assertEqual("v3.2.0", tag)
                self.assertEqual(tag, release.create_tag("release/3.0.0"))
                self.assertEqual(tag, release.tag_at_commit("release/3.0.0", "HEAD"))
                self.assertIsNone(release.tag_at_commit("release/4.0.0", "HEAD"))
                self.assertIn(tag, release.git("ls-remote", "--tags", "origin").stdout)
            finally:
                os.chdir(previous)


if __name__ == "__main__":
    unittest.main()
