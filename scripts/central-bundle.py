#!/usr/bin/env python3
"""Prepare and sign Maven Central bundles without rebuilding published libraries."""

import argparse
import hashlib
import os
from pathlib import Path, PurePosixPath
import re
import subprocess
import tempfile
import zipfile


def validate_version(version):
    if not re.fullmatch(r"(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)\.(?:0|[1-9][0-9]*)", version):
        raise ValueError(f"Invalid release version: {version}")


def prepare(repository, version, output):
    validate_version(version)
    repository = Path(repository)
    poms = sorted(repository.rglob(f"*-{version}.pom"))
    if not poms or not any(p.name == f"bom-{version}.pom" for p in poms):
        raise ValueError("Missing Maven publications or BOM")
    files = []
    for pom in poms:
        stem = pom.name.removesuffix(".pom")
        required = [pom]
        if pom.relative_to(repository).as_posix() != f"com/ravcube/jcube/bom/{version}/bom-{version}.pom":
            required += [pom.with_name(stem + suffix) for suffix in
                         (".jar", "-sources.jar", "-javadoc.jar")]
        module = pom.with_name(stem + ".module")
        if module.is_file():
            required.append(module)
        for path in required:
            if not path.is_file():
                raise ValueError(f"Missing publication file: {path}")
            files.append(path)
    with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED) as bundle:
        for path in files:
            bundle.write(path, path.relative_to(repository).as_posix())
    print(f"Prepared {len(poms)} publications")


def sign(input_file, version, output):
    validate_version(version)
    passphrase = os.environ.get("SIGNING_PASSWORD", "")
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory)
        paths = []
        with zipfile.ZipFile(input_file) as bundle:
            for entry in bundle.infolist():
                name = PurePosixPath(entry.filename)
                if (entry.is_dir() or name.is_absolute() or ".." in name.parts
                        or "\\" in entry.filename or len(name.parts) < 4
                        or name.parts[-2] != version
                        or not name.name.endswith((".pom", ".jar", ".module"))):
                    raise ValueError(f"Invalid bundle entry: {entry.filename}")
                path = root.joinpath(*name.parts)
                if path.exists():
                    raise ValueError(f"Duplicate bundle entry: {entry.filename}")
                path.parent.mkdir(parents=True, exist_ok=True)
                path.write_bytes(bundle.read(entry))
                paths.append(path)
        if not paths or not any(p.name == f"bom-{version}.pom" for p in paths):
            raise ValueError("Missing BOM")
        with zipfile.ZipFile(output, "w", zipfile.ZIP_DEFLATED) as bundle:
            for path in paths:
                signature = Path(str(path) + ".asc")
                subprocess.run(
                    ["gpg", "--batch", "--yes", "--pinentry-mode", "loopback",
                     "--passphrase-fd", "0", "--armor", "--detach-sign",
                     "--output", str(signature), str(path)],
                    input=passphrase + "\n", text=True, check=True
                )
                bundle.write(path, path.relative_to(root).as_posix())
                bundle.write(signature, signature.relative_to(root).as_posix())
                content = path.read_bytes()
                for algorithm in ("md5", "sha1"):
                    checksum = hashlib.new(algorithm, content).hexdigest()
                    bundle.writestr(path.relative_to(root).as_posix() + "." + algorithm, checksum)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("command", choices=("prepare", "sign"))
    parser.add_argument("input")
    parser.add_argument("version")
    parser.add_argument("output")
    args = parser.parse_args()
    (prepare if args.command == "prepare" else sign)(args.input, args.version, args.output)


if __name__ == "__main__":
    main()
