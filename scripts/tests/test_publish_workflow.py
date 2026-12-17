import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import textwrap
import unittest

ROOT = Path(__file__).resolve().parents[2]


class PublishWorkflowTest(unittest.TestCase):
    def run_publish(self, failure):
        bash = shutil.which("bash")
        if os.name == "nt":
            git_bash = Path(r"C:\Program Files\Git\bin\bash.exe")
            bash = str(git_bash) if git_bash.exists() else None
        if not bash:
            self.skipTest("Bash is required")

        workflow = (ROOT / ".github/workflows/release.yml").read_text(encoding="utf-8")
        step = workflow.split("      - name: Publish Maven packages", 1)[1]
        step = step.split("      - name: Package library artifacts", 1)[0]
        script = textwrap.dedent(step.split("        run: |\n", 1)[1])

        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            gradle = root / "gradlew"
            gradle.write_text(
                '#!/usr/bin/env bash\n'
                'echo "$*" >> calls\n'
                'if [[ $(wc -l < calls) -eq 1 ]]; then\n'
                '  echo "> Task :bom:publishBomPublicationToGitHubPackagesRepository"\n'
                '  echo "> Task :lib:api:publishLibraryPublicationToGitHubPackagesRepository FAILED"\n'
                '  echo "$FAILURE"\n'
                '  exit 1\n'
                'fi\n'
                'exit 0\n',
                encoding="utf-8", newline="\n"
            )
            gradle.chmod(0o755)
            result = subprocess.run(
                [bash, "-e", "-o", "pipefail", "-c", "sleep() { :; }\n" + script],
                cwd=root, env={**os.environ, "RELEASE_VERSION": "3.2.0", "FAILURE": failure},
                text=True, capture_output=True
            )
            return result.returncode, (root / "calls").read_text().splitlines()

    def test_retries_timeout_without_republishing_completed_tasks(self):
        status, calls = self.run_publish("Read timed out")
        self.assertEqual(0, status)
        self.assertEqual(2, len(calls))
        self.assertIn("-x :bom:publishBomPublicationToGitHubPackagesRepository", calls[1])
        self.assertNotIn("-x :lib:api:publishLibraryPublicationToGitHubPackagesRepository", calls[1])

    def test_does_not_retry_authentication_errors(self):
        status, calls = self.run_publish("Received status code 401 from server: Unauthorized")
        self.assertNotEqual(0, status)
        self.assertEqual(1, len(calls))


if __name__ == "__main__":
    unittest.main()
