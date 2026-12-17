import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest

ROOT = Path(__file__).resolve().parents[2]


class ReleaseResolutionTest(unittest.TestCase):
    def test_manual_tag_must_be_merged_into_master(self):
        bash = shutil.which("bash")
        if os.name == "nt":
            git_bash = Path(r"C:\Program Files\Git\bin\bash.exe")
            bash = str(git_bash) if git_bash.exists() else None
        if not bash:
            self.skipTest("Bash is required")

        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)

            def git(*args):
                return subprocess.run(["git", *args], cwd=root, check=True,
                                      capture_output=True, text=True).stdout.strip()

            git("init")
            git("config", "user.name", "Test")
            git("config", "user.email", "test@example.com")
            git("commit", "--allow-empty", "-m", "merged")
            commit = git("rev-parse", "HEAD")
            git("tag", "-a", "v3.0.0", "-m", "Release")
            git("commit", "--allow-empty", "-m", "not merged")
            git("tag", "v3.1.0")
            git("checkout", "--detach", commit)
            output = root / "output"

            def resolve(tag):
                return subprocess.run(
                    [bash, (ROOT / "scripts/prepare-release-tag.sh").as_posix()],
                    cwd=root, env={**os.environ, "REQUESTED_TAG": tag, "GITHUB_OUTPUT": str(output)},
                    capture_output=True, text=True
                )

            self.assertEqual(0, resolve("v3.0.0").returncode)
            self.assertIn("tag=v3.0.0", output.read_text())
            self.assertNotEqual(0, resolve("v3.1.0").returncode)
            self.assertNotEqual(0, resolve("invalid").returncode)


if __name__ == "__main__":
    unittest.main()
