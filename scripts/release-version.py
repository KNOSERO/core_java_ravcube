#!/usr/bin/env python3
"""Version tags for release branches and stable GitHub releases."""

import argparse
import json
import re
import subprocess
import sys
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


def is_latest(tag, pages):
    candidate = version(tag)
    if not candidate:
        raise ValueError(f"Invalid tag: {tag}")
    stable = (
        version(release["tag_name"])
        for page in pages
        for release in page
        if not release.get("draft") and not release.get("prerelease")
    )
    return not any(v and v > candidate for v in stable)


def main():
    parser = argparse.ArgumentParser()
    commands = parser.add_subparsers(dest="command", required=True)
    commands.add_parser("create").add_argument("branch")
    resolve = commands.add_parser("resolve")
    resolve.add_argument("branch")
    resolve.add_argument("commit")
    commands.add_parser("latest").add_argument("tag")
    args = parser.parse_args()
    if args.command == "create":
        print(create_tag(args.branch))
    elif args.command == "resolve":
        tag = tag_at_commit(args.branch, args.commit)
        if not tag:
            raise RuntimeError("No version tag for the merged release branch head")
        print(tag)
    else:
        print(str(is_latest(args.tag, json.load(sys.stdin))).lower())


if __name__ == "__main__":
    main()
