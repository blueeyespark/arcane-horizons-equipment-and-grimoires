"""Validate project resources and portable build metadata without external packages."""
from __future__ import annotations

import json
import re
import sys
from pathlib import Path


ROOT = Path(__file__).resolve().parents[1]
PROFILE_PATH = re.compile(r"(?i)(?:[A-Z]:[\\/]+Users[\\/]+[^\\/\s]+|(?:\.\.[\\/]+){2,})")


def main() -> int:
    manifest_path = ROOT / "gradle" / "dependencies.json"
    manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
    if manifest["minecraft"] != "1.20.1" or manifest["forge"] != "47.4.10":
        raise ValueError("Dependency manifest does not match the supported Minecraft/Forge baseline.")

    for dependency in manifest.get("compileApis", []):
        if not dependency.get("name") or not dependency.get("version") or not dependency.get("coordinate") or not dependency.get("source"):
            raise ValueError(f"Incomplete compile API entry: {dependency!r}")

    for profile_name, profile in manifest["profiles"].items():
        required = profile.get("required", [])
        if not required:
            raise ValueError(f"Build profile '{profile_name}' has no declared dependencies.")
        for dependency in required:
            if not dependency.get("name") or not dependency.get("version") or not dependency.get("source"):
                raise ValueError(f"Incomplete dependency entry in profile '{profile_name}': {dependency!r}")

    full_profile = manifest["profiles"].get("full", {})
    local_catalog = full_profile.get("required", [])
    entries_by_artifact: dict[str, list[dict[str, str]]] = {}
    for dependency in local_catalog:
        artifact = dependency.get("localArtifact")
        if artifact:
            entries_by_artifact.setdefault(artifact, []).append(dependency)

    build_gradle = ROOT / "build.gradle"
    build_contents = build_gradle.read_text(encoding="utf-8")
    local_declarations = re.findall(r"""local:([A-Za-z0-9._-]+):([^'"]+)""", build_contents)
    if not local_declarations:
        raise ValueError("No local dependency declarations found in build.gradle.")
    for artifact, version in local_declarations:
        catalog_entries = entries_by_artifact.get(artifact, [])
        if not catalog_entries:
            raise ValueError(f"Local Gradle dependency '{artifact}' is missing from the full-profile catalog.")
        if not version.startswith("${") and not any(
            dependency.get("version", "").split(" by default", 1)[0] == version
            for dependency in catalog_entries
        ):
            raise ValueError(
                f"Local Gradle dependency '{artifact}:{version}' has no exact version in the manifest."
            )

    build_files = [
        build_gradle,
        ROOT / "settings.gradle",
        ROOT / "gradle.properties",
        ROOT / "gradle" / "wrapper" / "gradle-wrapper.properties",
    ]
    for path in build_files:
        contents = path.read_text(encoding="utf-8")
        if PROFILE_PATH.search(contents):
            raise ValueError(f"Machine-specific or parent-relative path in build file: {path.relative_to(ROOT)}")

    resources = ROOT / "src" / "main" / "resources"
    json_files = sorted(resources.rglob("*.json"))
    for path in json_files:
        try:
            json.loads(path.read_text(encoding="utf-8-sig"))
        except (json.JSONDecodeError, UnicodeDecodeError) as error:
            raise ValueError(f"Invalid JSON resource {path.relative_to(ROOT)}: {error}") from error

    print(
        f"Validated {len(json_files)} JSON resources, "
        f"{len(manifest['profiles'])} dependency profiles, and portable build paths."
    )
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (OSError, ValueError, KeyError) as error:
        print(f"Project input validation failed: {error}", file=sys.stderr)
        raise SystemExit(1) from error
