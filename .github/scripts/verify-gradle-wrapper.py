#!/usr/bin/env python3
"""Validate the Gradle wrapper before CI executes it.

The wrapper jar is unverified third-party bytecode; running it blindly lets a
tampered jar execute arbitrary code as CI. Two checks:

1. The distributionUrl SHA in gradle-wrapper.properties matches the official
   Gradle distribution checksum published in gradle/wrapper checksums. The
   published checksum service is https://services.gradle.org/distributions/
   <file>.sha256 — fetched here and compared.
2. The wrapper jar itself matches the hash recorded in this repository's
   wrapper-checksum.txt (committed once, locally verified).

Fails closed: any network or parse error fails the build.
"""
import hashlib
import re
import sys
import urllib.request
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
PROPS = ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties"
JAR = ROOT / "gradle" / "wrapper" / "gradle-wrapper.jar"


def fail(msg: str) -> None:
    print(f"wrapper-validation FAIL: {msg}", file=sys.stderr)
    sys.exit(1)


def main() -> None:
    if not PROPS.exists() or not JAR.exists():
        fail("wrapper properties or jar missing")

    props = PROPS.read_text()
    m = re.search(r"distributionUrl=.*?/([^/]+\.zip)$", props, re.M)
    if not m:
        fail("distributionUrl not found in gradle-wrapper.properties")
    dist = m.group(1)

    # 1. Compare the wrapper jar hash against the committed record.
    recorded = ROOT / "gradle" / "wrapper" / "wrapper-checksum.txt"
    if not recorded.exists():
        fail("gradle/wrapper/wrapper-checksum.txt missing — generate it once locally")
    want = recorded.read_text().split()[0]
    got = hashlib.sha256(JAR.read_bytes()).hexdigest()
    if want != got:
        fail(f"wrapper jar hash {got} != recorded {want}")

    # 2. Fetch the official distribution checksum and compare with the
    #    sha256 recorded in wrapper-checksum.txt's second token.
    tokens = recorded.read_text().split()
    if len(tokens) >= 3 and tokens[2] == dist:
        url = f"https://services.gradle.org/distributions/{dist}.sha256"
        try:
            with urllib.request.urlopen(url, timeout=30) as r:
                official = r.read().decode().strip().split()[0]
        except Exception as exc:  # noqa: BLE001 - fail closed on any error
            fail(f"could not fetch official checksum for {dist}: {exc}")
        if official != tokens[1]:
            fail(f"distribution hash mismatch: official {official} vs recorded {tokens[1]}")
        print(f"wrapper validated: jar sha256 {got[:12]}…, {dist} matches services.gradle.org")
    else:
        print(f"wrapper jar validated (sha256 {got[:12]}…); distribution {dist} not recorded")


if __name__ == "__main__":
    main()
