#!/usr/bin/env python3
"""Write newtube.json, the manifest the in-app updater reads (Settings -> About -> Check for updates).

Format (SharedModules appupdatechecker2, UpdateManifest): a "package" object with the download
links, one list per ABI ("downloadUrlList_<Build.SUPPORTED_ABIS[0]>") plus "downloadUrlList" for any
other ABI, each with the size of its file in bytes ("downloadSize_<abi>", "downloadSize" - the update
screen shows it before anything is downloaded), and one object per version name with its
versionCode and changelog lines ("changelog", "changelog_<language>"). The app offers the highest
versionCode and shows the changelog of every listed version newer than the installed one. Every
top-level key but "package" is read as a version, so new fields must go inside "package".

The changelog lines are the bold lead of each bullet of CHANGELOG.md / CHANGELOG.es.md, from the
newest few versions. Usage (release.yml runs it on the built APKs):

    tools/update_manifest.py --tag v1.10.3 --dist dist --out dist/newtube.json

NEWTUBE(fork-updater): this fork's mod builds (versionName "1.17.2", versionCode above
upstream's formula) publish through --repo vinayb1012/newtube instead of release.yml. The tag
carries the build code (v1.17.2-11716); the changelog lookup uses the numeric prefix and
the manifest key / APK filenames use the full versionName from build.gradle. The .mod
side-by-side build gets its own manifest (--asset-suffix=-mod, files staged as
NewTube_<version>-mod_<abi>.apk) because its package id differs from the plain build's:

    tools/update_manifest.py --tag v1.17.2-11716 --dist dist --out dist/newtube.json
    tools/update_manifest.py --tag v1.17.2-11716 --asset-suffix=-mod --dist dist-mod --out dist-mod/newtube-mod.json

NEWTUBE(mod-notes): --mod-notes points at a bullet list (docs/mod-releases/<code>.md) whose
lines become the newest entry's changelog instead of upstream's CHANGELOG section, and
--display-version (e.g. 1.17.2-11721) labels that entry in the updater sheet, so mod builds
show their own version and notes rather than upstream's plain name and release notes. The
APK filenames and older entries still use the shipped versionName.
"""
import argparse
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
# NEWTUBE(fork-updater): default to this fork; upstream's release.yml passes --repo explicitly.
REPO = "vinayb1012/newtube"
# x86_64 and anything else get the universal APK (arm64-v8a + armeabi-v7a), the README's "not sure"
# file: x86_64 devices run it through ARM translation. One without translation had no release APK
# to install in the first place (the x86 one runs only where 32-bit x86 is also supported).
ABIS = ["arm64-v8a", "armeabi-v7a", "x86"]
SKIP_SECTIONS = re.compile(r"still limited|behind the scenes|todav[ií]a limitad|sigue limitad|entre bastidores",
                           re.IGNORECASE)
MAX_LINES_PER_VERSION = 6


def version_code(name):
    major, minor, patch = (int(p) for p in name.split("."))
    return major * 10000 + minor * 100 + patch


def plain(text):
    text = re.sub(r"\[([^\]]+)\]\([^)]+\)", r"\1", text)  # links -> their text
    return re.sub(r"\s+", " ", text.replace("`", "")).strip()


def lead(bullet):
    """The bullet's bold lead, else its first sentence."""
    m = re.match(r"\*\*(.+?)\*\*", bullet)
    if m:
        return plain(m.group(1)).rstrip(":")
    text = plain(bullet.replace("**", ""))
    m = re.match(r"(.+?[.!?])(\s|$)", text)
    return m.group(1) if m else text


def parse_changelog(path):
    """{version name: [lines]} in file order (newest first)."""
    versions, current, section, bullet = {}, None, "", None

    def flush():
        if bullet is not None and current is not None and not SKIP_SECTIONS.search(section):
            versions[current].append(lead(bullet))

    for raw in path.read_text(encoding="utf-8").splitlines():
        if raw.startswith("## "):
            flush()
            heading = re.match(r"## (\d+\.\d+\.\d+)\b", raw)
            bullet, section = None, ""
            current = heading.group(1) if heading else None  # "## Unreleased" belongs to no version
            if current:
                versions[current] = []
        elif raw.startswith("### "):
            flush()
            bullet, section = None, raw[4:]
        elif raw.startswith("- "):
            flush()
            bullet = raw[2:]
        elif bullet is not None and raw.startswith("  "):
            bullet += " " + raw.strip()
        else:
            flush()
            bullet = None
    flush()
    return versions


def parse_bullet_notes(path):
    """One changelog line per "- " bullet in a mod release-notes file (docs/mod-releases/)."""
    lines = []
    for raw in pathlib.Path(path).read_text(encoding="utf-8").splitlines():
        if raw.startswith("- "):
            lines.append(lead(raw[2:]))
    return lines


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--tag", required=True, help="release tag, e.g. v1.10.3")
    ap.add_argument("--dist", required=True, help="folder with the release APKs")
    ap.add_argument("--out", required=True)
    ap.add_argument("--versions", type=int, default=4, help="how many versions' changelogs to list")
    ap.add_argument("--repo", default=REPO, help="owner/repo the release lives on")
    ap.add_argument("--asset-suffix", default="",
                    help="inserted into APK file names before _<abi> (e.g. -mod for the side-by-side build)")
    ap.add_argument("--display-version", default=None,
                    help="manifest key for the newest entry (e.g. 1.17.2-11721); default: the shipped versionName")
    ap.add_argument("--mod-notes", default=None,
                    help="bullet-list file whose lines become the newest entry's changelog (docs/mod-releases/<code>.md)")
    ap.add_argument("--mod-notes-es", default=None, help="Spanish counterpart of --mod-notes")
    ap.add_argument("--version-code", type=int, default=None,
                    help="override the versionCode read from build.gradle (retroactive manifest fixes)")
    args = ap.parse_args()

    tag_version = args.tag[1:] if args.tag.startswith("v") else args.tag
    match = re.match(r"(\d+\.\d+\.\d+)", tag_version)
    if not match:
        sys.exit(f"tag {args.tag} does not start with a version number")
    changelog_version = match.group(1)
    english = parse_changelog(ROOT / "CHANGELOG.md")
    spanish = parse_changelog(ROOT / "CHANGELOG.es.md")
    newest = next(iter(english), None)
    if newest != changelog_version:
        sys.exit(f"CHANGELOG.md starts at {newest}, not {changelog_version} (tag {args.tag})")

    gradle = (ROOT / "smarttubetv" / "build.gradle").read_text(encoding="utf-8")
    # The stmobile flavor's versionName for this changelog version (defaultConfig still carries
    # upstream's 2387 / "31.97"); the mod's is "1.17.2", like upstream's.
    full_name = next((n for n in re.findall(r'versionName\s+"([^"]+)"', gradle)
                      if n == changelog_version or n.startswith(changelog_version + "-")
                      or n.startswith(changelog_version + ".")), None)
    if not full_name:
        sys.exit(f"build.gradle has no versionName for {changelog_version}")
    # NEWTUBE(fork-updater): the mod's versionCode sits above upstream's formula (11716 for
    # 1.17.2, so it installs over both the official 11702 and earlier mod codes) - read the
    # pair the build actually ships instead of recomputing it.
    code = re.search(r'versionCode\s+(\d+)\s+versionName\s+"' + re.escape(full_name) + '"', gradle)
    if not code:
        sys.exit(f"build.gradle has no versionCode paired with versionName {full_name}")
    actual_code = args.version_code or int(code.group(1))

    dist = pathlib.Path(args.dist)
    base = f"https://github.com/{args.repo}/releases/download/{args.tag}"
    package = {}
    for abi in ABIS:
        apk = f"NewTube_{full_name}{args.asset_suffix}_{abi}.apk"
        if (dist / apk).is_file():
            package[f"downloadUrlList_{abi}"] = [f"{base}/{apk}"]
            package[f"downloadSize_{abi}"] = (dist / apk).stat().st_size
    universal = f"NewTube_{full_name}{args.asset_suffix}_universal.apk"
    if not (dist / universal).is_file():
        sys.exit(f"{universal} is missing from {dist}")
    package["downloadUrlList"] = [f"{base}/{universal}"]
    package["downloadSize"] = (dist / universal).stat().st_size

    # NEWTUBE(mod-notes): the newest entry can carry this mod's own notes under a display
    # version (1.17.2-11721) instead of upstream's changelog under the plain name - the sheet
    # then shows the mod's version and changes. Older entries keep upstream names/codes.
    mod_notes = parse_bullet_notes(args.mod_notes) if args.mod_notes else None
    mod_notes_es = parse_bullet_notes(args.mod_notes_es) if args.mod_notes_es else None
    if args.mod_notes and not mod_notes:
        sys.exit(f"{args.mod_notes} has no '- ' bullets")

    manifest = {"package": package}
    for version in list(english)[:args.versions]:
        is_newest = version == changelog_version
        if is_newest:
            lines = (mod_notes or english[version])[:MAX_LINES_PER_VERSION]
            es_lines = (mod_notes_es or spanish.get(version) or [])[:MAX_LINES_PER_VERSION]
            key, code = args.display_version or full_name, actual_code
        else:
            lines = english[version][:MAX_LINES_PER_VERSION]
            es_lines = (spanish.get(version) or [])[:MAX_LINES_PER_VERSION]
            key, code = version, version_code(version)
        entry = {"versionCode": code, "changelog": lines}
        if es_lines:
            entry["changelog_es"] = es_lines
        manifest[key] = entry

    pathlib.Path(args.out).write_text(json.dumps(manifest, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    main()
