#!/usr/bin/env python3
"""Version tags for release branches and stable GitHub releases."""

import argparse
import re
import subprocess
import time

NUMBER = r"(?:0|[1-9][0-9]*)"
VERSION = rf"({NUMBER})\.({NUMBER})\.({NUMBER})"
BRANCH = re.compile(rf"release/{VERSION}")
TAG = re.compile(rf"v{VERSION}")


def git(*args, check=True):
    result = subprocess.run(["git", *args], text=True, capture_output=True)
    if check and result.returncode:
        raise RuntimeError(f"git {' '.join(args)}: {result.stderr.strip()}")
    return result


def branch_major(branch):
    match = BRANCH.fullmatch(branch)
    if not match:
        raise ValueError(f"Invalid release branch: {branch}")
    return int(match[1])


def version(tag):
    match = TAG.fullmatch(tag)
    return tuple(map(int, match.groups())) if match else None


def next_tag(branch, tags):
    major = branch_major(branch)
    versions = [v for tag in tags if (v := version(tag)) and v[0] == major]
    minor = max(v[1] for v in versions) + 1 if versions else 0
    return f"v{major}.{minor}.0"


def tag_at_commit(branch, commit):
    branch_major(branch)
    tags = git("tag", "--points-at", commit, "--list", "v*").stdout.splitlines()
    matching = []
    for tag in tags:
        subject = git("for-each-ref", "--format=%(contents:subject)", f"refs/tags/{tag}").stdout.strip()
        if version(tag) and subject == f"Release {tag} ({branch})":
            matching.append(tag)
    return max(matching, key=version) if matching else None


def create_tag(branch):
    branch_major(branch)
    for attempt in range(5):
        git("fetch", "--tags", "origin")
        existing = tag_at_commit(branch, "HEAD")
        if existing:
            return existing
        tags = git("tag", "--list", "v*").stdout.splitlines()
        tag = next_tag(branch, tags)
        git("tag", "-a", tag, "-m", f"Release {tag} ({branch})")
        pushed = git("push", "origin", f"refs/tags/{tag}", check=False)
        if pushed.returncode == 0:
            return tag
        git("tag", "-d", tag)
        if attempt < 4:
            time.sleep(2)
    raise RuntimeError(f"Could not push tag: {pushed.stderr.strip()}")


def main():
    parser = argparse.ArgumentParser()
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("create").add_argument("branch")
    args = parser.parse_args()
    print(create_tag(args.branch))


if __name__ == "__main__":
    main()
