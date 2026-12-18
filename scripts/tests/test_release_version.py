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

    def test_invalid_branch_is_rejected(self):
        with self.assertRaises(ValueError):
            release.next_tag("develop", [])

    def test_tag_is_pushed_once_on_release_branch(self):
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
                master = release.git("rev-parse", "HEAD").stdout.strip()
                release.git("checkout", "-b", "release/3.0.0")
                release.git("commit", "--allow-empty", "-m", "release")
                tag = release.create_tag("release/3.0.0")
                self.assertEqual("v3.2.0", tag)
                self.assertNotEqual(master, release.git("rev-parse", f"{tag}^{{commit}}").stdout.strip())
                self.assertEqual(release.git("rev-parse", "HEAD").stdout.strip(),
                                 release.git("rev-parse", f"{tag}^{{commit}}").stdout.strip())
                self.assertEqual(tag, release.create_tag("release/3.0.0"))
                self.assertEqual(tag, release.tag_at_commit("release/3.0.0", "HEAD"))
                self.assertIsNone(release.tag_at_commit("release/4.0.0", "HEAD"))
                self.assertIn(tag, release.git("ls-remote", "--tags", "origin").stdout)
            finally:
                os.chdir(previous)


if __name__ == "__main__":
    unittest.main()
