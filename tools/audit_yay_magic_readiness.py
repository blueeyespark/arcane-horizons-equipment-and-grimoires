"""Reconcile shared release, Yay content and six-pack addon research without installing mods."""
from collections import Counter
from pathlib import Path
import hashlib
import json
import re
import tomllib
import zipfile
from run_compatibility_profile import ROOT, source_hash


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def main():
    out = ROOT / "build/yay-target"
    accepted = read(out / "ACCEPTANCE.json")
    candidate = read(ROOT / "build/native-port-candidates.json")
    parity = read(ROOT / "build/disabled-compatibility-status/ONE_PRODUCT_PARITY.json")
    assert accepted["installed"] and candidate["version"] == accepted["version"]
    assert source_hash() == accepted["source_sha256"] == candidate["source_sha256"]
    assert not parity["unexpected_differences"]
    installed = ROOT.parents[2] / "yay/mods" / Path(accepted["artifact"]["artifact"]).name
    assert sha(installed) == accepted["artifact"]["sha256"]
    for row in parity["installed"]:
        assert sha(Path(row["archive"])) == row["sha256"]
        assert row["identity"][0][1] == candidate["version"]
    expected = dict(accepted["original_inventory"])
    expected[installed.name] = sha(installed)
    assert {p.name: sha(p) for p in installed.parent.glob("*.jar")} == expected, "Yay inventory changed since acceptance"
    census = read(ROOT / accepted["probe"] / "AH_RUNTIME_REGISTRY_CENSUS.json")
    counts = {key: len(census[key]) for key in ("spells", "schools", "native_spellbook_items", "grimoire_catalog_eligible_spells")}
    assert set(census["spells"]) == set(census["grimoire_catalog_eligible_spells"]), "Review excluded Yay spells"
    with zipfile.ZipFile(installed) as jar:
        names = set(jar.namelist())
        sources = [p for p in (ROOT / "src/main/java").rglob("*.java") if "gametest" not in p.parts]
        missing = [str(p.relative_to(ROOT)) for p in sources if p.relative_to(ROOT / "src/main/java").with_suffix(".class").as_posix() not in names]
        assert not missing, missing
        metadata = tomllib.loads(jar.read("META-INF/mods.toml").decode("utf-8"))
    dependencies = metadata["dependencies"]["school_equipment_complements"]
    required = [d["modId"] for d in dependencies if d["mandatory"]]
    optional = [d["modId"] for d in dependencies if not d["mandatory"]]
    # Exact datapack paths only. Recipes or names containing 'orb' do not establish native orb types.
    orb_pattern = re.compile(r"^data/([^/]+)/irons_spellbooks/upgrade_orb_type/(.+)\.json$")
    profiles = ["yay", "magic play test"] + [f"magic play test {i}" for i in range(2, 7)]
    orb_rows = []
    for profile in profiles:
        for path in sorted((ROOT.parents[2] / profile / "mods").glob("*.jar")):
            with zipfile.ZipFile(path) as jar:
                entries = []
                for name in jar.namelist():
                    match = orb_pattern.fullmatch(name)
                    if match:
                        try:
                            definition = json.loads(jar.read(name))
                            entries.append(dict(id=match[1] + ":" + match[2], path=name, definition=definition))
                        except (ValueError, UnicodeError) as error:
                            entries.append(dict(path=name, error=str(error)))
                if entries:
                    orb_rows.append(dict(profile=profile, archive=path.name, sha256=sha(path), declarations=entries))
    discovery = ROOT / "build/addon-discovery-2026-11-20"
    projects = read(discovery / "VERSION_CENSUS.json")
    previous = {r["slug"]: r for r in read(ROOT / "build/addon-discovery-2026-11-16/VERSION_CENSUS.json")}
    changes = [dict(slug=r["slug"], previous=previous.get(r["slug"], {}).get("latest_version"), current=r.get("latest_version"), url=r.get("url"))
               for r in projects if "error" not in r and r.get("latest_version") != previous.get(r["slug"], {}).get("latest_version")]
    priorities = read(out / "MAGIC_CONTENT_PRIORITIES.json")
    providers = [{**r, "present_in_yay_runtime": r["mod_id"] in census["selected_mod_versions"],
                  "yay_runtime_version": census["selected_mod_versions"].get(r["mod_id"]),
                  "reference_version_matches_yay": r["version"] == census["selected_mod_versions"].get(r["mod_id"])}
                 for r in priorities["providers"]]
    report = dict(version=candidate["version"], source_sha256=candidate["source_sha256"], main_target="yay",
        shared_production_sources_packaged=len(sources), missing_production_classes=missing,
        six_pack_parity=dict(shared_files=parity["installed_identical_non_test_files"], shared_resources=parity["installed_identical_resource_files"], unexpected_differences=[]),
        required_dependencies=required, explicitly_optional_dependencies=optional,
        yay_runtime_counts=counts, yay_catalog_exclusion_reasons=census["catalog_exclusion_reasons"],
        yay_spell_namespaces=dict(Counter(x.split(":")[0] for x in census["spells"])),
        native_orb_resource_declarations=orb_rows,
        orb_scope="Archive declarations only; not live registry, resource precedence, application, or legacy Java registration proof.",
        public_discovery=dict(projects_reviewed=len(projects), forge_1201_projects=sum(bool(r.get("forge_1201_versions")) for r in projects),
            errors=[r for r in projects if "error" in r], changed_release_candidates=changes,
            exhaustive=False, scope="Filtered public Modrinth queries plus separately recorded author CurseForge review; no exhaustive or compatibility claim."),
        reference_content_providers=providers,
        readiness="Ready to continue shared feature work on the accepted Yay baseline; not every addon installed or certified.",
        outstanding=["13 deferred quarantined copies", "27 declaration-screen candidates still need isolated Yay trials", "Live native orb registry/application in Yay", "Gameplay, saves, visuals and multiplayer acceptance"])
    (out / "MAGIC_READINESS_AUDIT.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    print(json.dumps(dict(version=report["version"], packaged_sources=len(sources), yay=counts,
        public_projects=len(projects), forge_1201_projects=report["public_discovery"]["forge_1201_projects"],
        changed_releases=changes, orb_declaration_archives=len(orb_rows), unexpected_differences=0)))


if __name__ == "__main__":
    main()
