import hashlib
import importlib.util
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
import zipfile

SPEC = importlib.util.spec_from_file_location(
    "central_bundle", Path(__file__).resolve().parents[1] / "central-bundle.py"
)
central = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(central)


class CentralBundleTest(unittest.TestCase):
    def test_prepares_and_signs_only_publication_files(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            repo = root / "repo"
            bom = repo / "com/ravcube/jcube/bom/3.0.0/bom-3.0.0.pom"
            bom.parent.mkdir(parents=True)
            bom.write_text("bom")
            library = repo / "com/ravcube/jcube/lib/core/3.0.0/core-3.0.0"
            library.parent.mkdir(parents=True)
            for suffix in (".pom", ".jar", "-sources.jar", "-javadoc.jar", ".module"):
                Path(str(library) + suffix).write_text(suffix)
            (library.parent / "maven-metadata.xml").write_text("ignored")
            staged = root / "staged.zip"
            signed = root / "signed.zip"
            central.prepare(repo, "3.0.0", staged)

            def fake_gpg(args, **kwargs):
                Path(args[args.index("--output") + 1]).write_text("signature")

            with patch.object(central.subprocess, "run", side_effect=fake_gpg):
                central.sign(staged, "3.0.0", signed)
            with zipfile.ZipFile(signed) as bundle:
                self.assertFalse(any("maven-metadata" in name for name in bundle.namelist()))
                name = "com/ravcube/jcube/lib/core/3.0.0/core-3.0.0.jar"
                self.assertEqual(b".jar", bundle.read(name))
                self.assertEqual(b"signature", bundle.read(name + ".asc"))
                self.assertEqual(hashlib.sha1(b".jar").hexdigest().encode(), bundle.read(name + ".sha1"))

    def test_rejects_missing_sources(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            bom = root / "com/ravcube/jcube/bom/3.0.0/bom-3.0.0.pom"
            bom.parent.mkdir(parents=True)
            bom.touch()
            library = root / "com/ravcube/jcube/lib/core/3.0.0/core-3.0.0.pom"
            library.parent.mkdir(parents=True)
            library.touch()
            with self.assertRaises(ValueError):
                central.prepare(root, "3.0.0", root / "output.zip")

    def test_rejects_path_traversal(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            with zipfile.ZipFile(root / "input.zip", "w") as bundle:
                bundle.writestr("../outside/3.0.0/file.pom", "bad")
            with self.assertRaises(ValueError):
                central.sign(root / "input.zip", "3.0.0", root / "output.zip")
