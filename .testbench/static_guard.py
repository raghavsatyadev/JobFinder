"""Read-only source guards for static.yaml. Usage: static_guard.py strings|play|theme|privacy"""

import re
import subprocess
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "composeApp/src/commonMain/composeResources"
ANDROID = "{http://schemas.android.com/apk/res/android}"
TOOLS = "{http://schemas.android.com/tools}"
ARG = re.compile(r"%\d+\$[sd]")
# A positional placeholder missing its index or type, such as %s, %d or %1$ followed by text.
BROKEN_ARG = re.compile(r"%(?:[sd]|\d+\$(?![sd])|\d+[sd])")


def check_strings() -> list[str]:
    errors: list[str] = []
    locales = sorted(p for p in RES.glob("values*") if p.is_dir())
    parsed: dict[str, dict[str, set[str]]] = {}
    for folder in locales:
        seen: dict[str, set[str]] = {}
        for path in sorted(folder.glob("*.xml")):
            for node in ET.parse(path).getroot():
                name = node.get("name")
                if not name:
                    continue
                if name in seen:
                    errors.append(f"{folder.name}/{path.name}: duplicate name '{name}'")
                texts = ["".join(n.itertext()) for n in node] or ["".join(node.itertext())]
                seen[name] = {arg for text in texts for arg in ARG.findall(text)}
                errors += [
                    f"{folder.name}/{path.name}: '{name}' has a broken placeholder"
                    for text in texts
                    if BROKEN_ARG.search(text)
                ]
        parsed[folder.name] = seen
    base = parsed.get("values", {})
    if not base:
        errors.append("no base strings found")
    for folder, entries in parsed.items():
        for name, args in entries.items():
            if folder != "values" and args != base.get(name):
                errors.append(f"{folder}: '{name}' is missing in base or its format args differ")
    return errors


def permissions(flavor: str) -> dict[str, str | None]:
    root = ET.parse(ROOT / f"androidCMP/src/{flavor}/AndroidManifest.xml").getroot()
    return {n.get(f"{ANDROID}name"): n.get(f"{TOOLS}node") for n in root.findall("uses-permission")}


def check_play() -> list[str]:
    errors = []
    main, prod = permissions("main"), permissions("Prod")
    for short in ("REQUEST_INSTALL_PACKAGES", "REQUEST_DELETE_PACKAGES"):
        name = f"android.permission.{short}"
        if name in main:
            errors.append(f"main manifest declares {short}")
        if prod.get(name) != "remove":
            errors.append(f"Prod manifest does not remove {short}")
    gradle = (ROOT / "androidCMP/build.gradle.kts").read_text(encoding="utf-8")
    wired = [line.strip() for line in gradle.splitlines() if "updater.android.installer" in line]
    if not wired:
        errors.append("self-update installer wiring not found; update this guard")
    for code in wired:
        if not code.startswith(('"DevImplementation"', '"GitImplementation"')):
            errors.append(f"self-update installer wired outside Dev/Git: {code}")
    return errors


def check_theme() -> list[str]:
    banned = re.compile(r"isSystemInDarkTheme|FOLLOW_SYSTEM|MODE_NIGHT_FOLLOW|Follow system", re.IGNORECASE)
    sources = [*ROOT.glob("composeApp/src/*Main/**/*.kt"), *ROOT.glob("androidCMP/src/main/**/*.kt")]
    sources += RES.glob("values*/*.xml")
    errors = [] if sources else ["no sources found"]
    for path in sources:
        for number, line in enumerate(path.read_text(encoding="utf-8").splitlines(), 1):
            if line.strip().startswith(("*", "/*", "//")):
                continue
            if banned.search(line):
                errors.append(f"{path.relative_to(ROOT)}:{number}: {line.strip()}")
    return errors


# The public publisher contact ships on purpose here (content report address, deb maintainer).
PUBLIC_CONTACT_FILES = {
    "composeApp/src/commonMain/kotlin/io/github/raghavsatyadev/jobfinder/ui/components/AiContentReport.kt",
    "desktopCMP/build.gradle.kts",
}


def git(*args: str) -> str:
    return subprocess.run(
        ["git", *args], cwd=ROOT, capture_output=True, text=True, encoding="utf-8", errors="replace"
    ).stdout


def check_privacy() -> list[str]:
    errors = []
    tracked = [p for p in git("ls-files", "-z").split("\0") if p]
    if not tracked:
        return ["git ls-files returned nothing"]
    resume = re.compile(r"(resume|curriculum|\bcv\b)[^/]*\.(pdf|docx?|odt)$", re.IGNORECASE)
    errors += [f"tracked resume document: {p}" for p in tracked if resume.search(p)]
    # Read at run time so the address never lives in this file; the match is not echoed.
    email = git("config", "user.email").strip().lower()
    if email and not email.endswith("noreply.github.com"):
        for name in tracked:
            if name in PUBLIC_CONTACT_FILES:
                continue
            path = ROOT / name
            if path.is_file() and path.stat().st_size < 1_000_000:
                if email in path.read_text(encoding="utf-8", errors="ignore").lower():
                    errors.append(f"personal email in {name}")
    return errors


if __name__ == "__main__":
    checks = {
        "strings": check_strings,
        "play": check_play,
        "theme": check_theme,
        "privacy": check_privacy,
    }
    problems = checks[sys.argv[1]]()
    print("\n".join(problems) if problems else "OK")
    sys.exit(1 if problems else 0)
