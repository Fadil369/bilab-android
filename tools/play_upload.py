#!/usr/bin/env python3
"""Upload the B.I.Lab App Bundle to a Google Play Console release track.

Uses only the Python standard library plus the local `gcloud` CLI for the
OAuth access token. A Play Console service account must be granted release
access to the app first (see docs/PLAY_RELEASE.md).

Usage:
  gcloud auth activate-service-account --key-file ~/keys/play-service-account.json
  python3 tools/play_upload.py --track internal --commit
  python3 tools/play_upload.py --track internal --commit --service-account play-release@PROJECT.iam.gserviceaccount.com
  python3 tools/play_upload.py --tracks            # read current tracks

Without --commit the edit is created and validated, then discarded.
"""
import argparse
import json
import pathlib
import subprocess
import sys
import urllib.error
import urllib.request

PACKAGE = "com.brainsait.bilab"
API = "https://androidpublisher.googleapis.com/androidpublisher/v3/applications"
SCOPE = "https://www.googleapis.com/auth/androidpublisher"
ROOT = pathlib.Path(__file__).resolve().parent.parent
DEFAULT_AAB = ROOT / "app/build/outputs/bundle/release/app-release.aab"


def token(service_account: str | None) -> str:
    cmd = ["gcloud", "auth", "print-access-token"]
    if service_account:
        cmd.append(f"--account={service_account}")
    cmd.append(f"--scopes={SCOPE}")
    out = subprocess.run(cmd, capture_output=True, text=True)
    if out.returncode != 0 or not out.stdout.strip():
        sys.exit("gcloud token error: " + (out.stderr or "empty token").strip())
    return out.stdout.strip()


def call(method: str, url: str, tok: str, body=None, raw: bytes | None = None, ctype="application/json"):
    data = raw if raw is not None else (json.dumps(body).encode() if body is not None else None)
    req = urllib.request.Request(url, data=data, method=method,
                                 headers={"Authorization": "Bearer " + tok, "Content-Type": ctype})
    try:
        with urllib.request.urlopen(req, timeout=300) as r:
            payload = r.read()
            return json.loads(payload) if payload else {}
    except urllib.error.HTTPError as e:
        detail = e.read().decode("utf-8", "ignore")
        sys.exit(f"Play API {method} {url} -> {e.code}\n{detail}")


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--track", default="internal",
                    help="internal | alpha | beta | production")
    ap.add_argument("--aab", default=str(DEFAULT_AAB))
    ap.add_argument("--service-account", default=None,
                    help="service account email registered in Play Console")
    ap.add_argument("--version-name", default="2.1.0")
    ap.add_argument("--release-notes", default=None)
    ap.add_argument("--commit", action="store_true", help="commit the edit; otherwise discard")
    ap.add_argument("--tracks", action="store_true", help="list current tracks and exit")
    args = ap.parse_args()

    tok = token(args.service_account)

    if args.tracks:
        edit = call("POST", f"{API}/{PACKAGE}/edits", tok, {})
        tracks = call("GET", f"{API}/{PACKAGE}/edits/{edit['id']}/tracks", tok)
        for t in tracks.get("tracks", []):
            print(t["track"], json.dumps(t.get("releases", []), ensure_ascii=False))
        call("DELETE", f"{API}/{PACKAGE}/edits/{edit['id']}", tok)
        return

    aab = pathlib.Path(args.aab)
    if not aab.exists():
        sys.exit(f"AAB not found: {aab}")

    edit = call("POST", f"{API}/{PACKAGE}/edits", tok, {})
    eid = edit["id"]
    print("edit", eid)
    try:
        bundle = call("POST", f"{API}/{PACKAGE}/edits/{eid}/bundles?uploadType=media", tok,
                      raw=aab.read_bytes(), ctype="application/octet-stream")
        version_code = str(bundle["versionCode"])
        print("uploaded bundle versionCode", version_code)
        notes = args.release_notes or (
            "Coach is now Dr.El fadil (د. الفاضل). Fresh Arabic and English polish.")
        rel = {
            "name": f"{args.version_name} ({version_code})",
            "versionCodes": [version_code],
            "status": "completed",
            "releaseNotes": [
                {"language": "en-US", "text": notes},
                {"language": "ar", "text": "المدرب الآن Dr.El fadil (د. الفاضل). تحسينات عربية وإنجليزية."},
            ],
        }
        track = call("PUT", f"{API}/{PACKAGE}/edits/{eid}/tracks/{args.track}", tok,
                     {"track": args.track, "releases": [rel]})
        print("track set:", json.dumps(track, ensure_ascii=False))
        if args.commit:
            committed = call("POST", f"{API}/{PACKAGE}/edits/{eid}:commit", tok, {})
            print("committed:", committed.get("id", eid))
        else:
            call("DELETE", f"{API}/{PACKAGE}/edits/{eid}", tok)
            print("dry run: edit discarded (pass --commit to publish to the track)")
    except SystemExit:
        raise


if __name__ == "__main__":
    main()
