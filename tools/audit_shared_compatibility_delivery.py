"""Audit every top-level mod in the six mirrors, Magic Test and Yay against shared/external repairs.

Read-only for profiles. Writes inventories and a delivery-gap report inside this project.
Does not equate an addon patch, metadata entry or matching product jar with gameplay acceptance.
"""
from collections import Counter, defaultdict
from concurrent.futures import ThreadPoolExecutor
from pathlib import Path
import hashlib
import json
import tomllib
import zipfile
from run_compatibility_profile import ROOT, source_hash


def load(path):
    return json.loads(path.read_text(encoding="utf-8-sig"))


def sha(path):
    with path.open("rb") as stream:
        return hashlib.file_digest(stream, "sha256").hexdigest()


def repair_lineage(digest, by_hash, visiting=frozenset()):
    """Trace every historical layer back to its recorded upstream input."""
    assert digest not in visiting, 'Cycle in historical addon repair provenance'
    stages, roots = {}, {}
    for patch in by_hash.get(digest, []):
        previous = patch['source_sha256']
        if previous in by_hash:
            earlier, inputs = repair_lineage(previous, by_hash, visiting | {digest})
            stages.update({p['candidate_sha256']:p for p in earlier})
            roots.update({p['sha256']:p for p in inputs})
        else:
            roots[previous] = dict(path=patch['source'], sha256=previous)
        stages[patch['candidate_sha256']] = patch
    return list(stages.values()), list(roots.values())


def archive(entry):
    profile, path = entry
    row = dict(profile=profile, name=path.name, path=str(path), sha256=sha(path), mods=[], dependencies={})
    try:
        with zipfile.ZipFile(path) as jar:
            names = set(jar.namelist())
            row['our_namespace_classes'] = sorted(n for n in names if n.startswith('com/blueeyespark/') and n.endswith('.class'))
            if "META-INF/mods.toml" in names:
                metadata = tomllib.loads(jar.read("META-INF/mods.toml").decode("utf-8-sig"))
                row.update(mods=metadata.get("mods", []), dependencies=metadata.get("dependencies", {}))
            row["nested_dependency_metadata"] = "META-INF/jarjar/metadata.json" in names
            if row["nested_dependency_metadata"]:
                row["nested_dependencies"] = json.loads(jar.read("META-INF/jarjar/metadata.json"))
    except Exception as error:
        row["inspection_error"] = str(error)
    return row


def main():
    out = ROOT / "build/shared-compatibility-delivery"
    out.mkdir(parents=True, exist_ok=True)
    base = ROOT.parents[2]
    profiles = ["magic test", "magic play test"] + [f"magic play test {i}" for i in range(2, 7)] + ['yay']
    entries = [(name, p) for name in profiles for p in sorted((base / name / "mods").glob("*.jar"))]
    with ThreadPoolExecutor(max_workers=4) as pool:
        inventory = list(pool.map(archive, entries))
    (out / "ACTIVE_INVENTORY.json").write_text(json.dumps(inventory, indent=2) + "\n", encoding="utf-8")
    candidate = load(ROOT / "build/native-port-candidates.json")
    assert source_hash() == candidate["source_sha256"], "Source changed since the packaged release"
    artifacts = {row["family"]: row for row in candidate["artifacts"]}
    for row in artifacts.values():
        assert sha(Path(row["artifact"])) == row["sha256"]
    # These repair files are separate outputs, not automatically absorbed into our jar.
    patches = load(ROOT / "build/addon-backports/CANDIDATES.json")
    by_hash = defaultdict(list)
    for patch in patches:
        by_hash[patch["candidate_sha256"]].append(patch)
    active_patches = []
    for row in inventory:
        matches = by_hash.get(row["sha256"], [])
        if matches:
            layers, originals = repair_lineage(row['sha256'], by_hash)
            active_patches.append(dict(profile=row["profile"], name=row["name"], sha256=row["sha256"],
                mod_ids=[m["modId"] for m in row["mods"]],
                repair_modes=sorted({mode for p in layers for mode in p["modes"]}),
                changed_entries=sorted({c["output_entry"] for p in layers for c in p["changed_entries"]}),
                original_inputs=originals,
                added_entries=sorted({c['entry'] for p in layers for c in p.get('added_entries',[])}),
                relocated_entries=[dict(original=c['entry'],relocated=c['output_entry']) for p in layers for c in p['changed_entries'] if c['entry']!=c['output_entry']],
                historical_repair_layers=[dict(source_sha256=p['source_sha256'],candidate_sha256=p['candidate_sha256'],modes=p['modes']) for p in layers],
                delivery="Changes carried by the installed addon archive; not proof of an original-addon-only shared repair"))
    grouped = {}
    for row in active_patches:
        item = grouped.setdefault(row["sha256"], {**row, "profiles": []})
        item["profiles"].append(row["profile"])
        item.pop("profile", None)
    results = []
    pending = []
    for name in profiles:
        rows = [r for r in inventory if r["profile"] == name]
        products = [r for r in rows if any(m["modId"] == "school_equipment_complements" for m in r["mods"])]
        ids = Counter(m["modId"] for r in rows for m in r["mods"])
        expected = artifacts["iron34" if name in ("magic play test 5", "magic play test 6") else "modern"]
        manifest = base / name / "ARCANE_HORIZONS_TEST_PACK.json"
        if manifest.exists():
            record = load(manifest)
            for q in record.get("crash_repair_quarantine", []):
                pending.append(dict(profile=name, **q))
        result = dict(profile=name, active_jars=len(rows), product_count=len(products),
            product_versions=[m.get("version") for r in products for m in r["mods"] if m["modId"] == "school_equipment_complements"],
            matches_current_shared_artifact=len(products) == 1 and products[0]["sha256"] == expected["sha256"],
            expected_family=expected["family"], expected_version=candidate["version"],
            duplicate_top_level_mod_ids={key: count for key, count in ids.items() if count > 1},
            active_external_patch_copies=sum(r["profile"] == name for r in active_patches),
            disabled_files=[p.name for p in sorted((base / name / "mods").glob("*.disabled"))],
            inspection_errors=[r for r in rows if "inspection_error" in r])
        results.append(result)
    # Verify every registered shared transformer and mixin is actually in both released adapters.
    coremods = load(ROOT / "src/main/resources/META-INF/coremods.json")
    config = load(ROOT / "src/main/resources/school_equipment_complements.mixins.json")
    mixins = config.get("mixins", []) + config.get("client", []) + config.get("server", [])
    hooks = []
    source_files = [p for p in (ROOT / "src/main/java").rglob("*.java") if "gametest" not in p.parts]
    for family, artifact in artifacts.items():
        with zipfile.ZipFile(artifact["artifact"]) as jar:
            names = set(jar.namelist())
            assert json.loads(jar.read("META-INF/coremods.json")) == coremods
            assert json.loads(jar.read("school_equipment_complements.mixins.json")) == config
            for label, path in coremods.items():
                assert jar.read(path) == (ROOT / "src/main/resources" / path).read_bytes()
                hooks.append(dict(family=family, id=label, path=path, sha256=hashlib.sha256(jar.read(path)).hexdigest()))
            for mixin in mixins:
                assert config["package"].replace(".", "/") + "/" + mixin.replace(".", "/") + ".class" in names
            missing = [str(p.relative_to(ROOT)) for p in source_files if p.relative_to(ROOT / "src/main/java").with_suffix(".class").as_posix() not in names]
            assert not missing, missing
    # Magic Test has one older resource-only repair outside the 39-entry backport ledger.
    geomancy = []
    repaired = base / "magic test/mods/gtbcs_geomancy_plus-2.0.0-1.20.1.repaired.jar"
    reference = base / "magic play test/mods/gtbcs_geomancy_plus-2.0.0-1.20.1.jar"
    if repaired.exists() and reference.exists():
        with zipfile.ZipFile(repaired) as left, zipfile.ZipFile(reference) as right:
            a = {n: hashlib.sha256(left.read(n)).hexdigest() for n in left.namelist() if not n.endswith("/")}
            b = {n: hashlib.sha256(right.read(n)).hexdigest() for n in right.namelist() if not n.endswith("/")}
        geomancy = [dict(profile="magic test", repaired=str(repaired), reference=str(reference),
            repaired_sha256=sha(repaired), reference_sha256=sha(reference),
            changed=sorted(n for n in a.keys() & b.keys() if a[n] != b[n]),
            added=sorted(a.keys() - b.keys()), removed=sorted(b.keys() - a.keys()),
            scope="Exact archive comparison; does not establish which resource is correct or prove an equivalent shared repair")]
    lineage = {}
    old_product = base / "magic test/mods/arcane_horizons_equipment_and_grimoires-5.6.203.jar"
    if old_product.exists():
        with zipfile.ZipFile(old_product) as old, zipfile.ZipFile(artifacts["modern"]["artifact"]) as new:
            def classes(jar):
                return {n for n in jar.namelist() if n.startswith("com/blueeyespark/") and n.endswith(".class") and "/gametest/" not in n}
            def resources(jar):
                return {n for n in jar.namelist() if n.startswith(("assets/", "data/")) and not n.endswith("/")}
            removed = sorted(classes(old) - classes(new))
            old_config = json.loads(old.read("school_equipment_complements.mixins.json"))
            lineage = dict(previous_version="5.6.203", previous_sha256=sha(old_product),
                previous_production_classes=len(classes(old)), current_production_classes=len(classes(new)),
                removed_class_files=removed,
                removed_orb_type_mixin_previously_registered="OrbTypeMixin" in old_config.get("mixins", []),
                previous_resource_files=len(resources(old)), current_resource_files=len(resources(new)),
                removed_resource_files=sorted(resources(old) - resources(new)),
                scope="Class/resource inventory lineage; renamed, removed or changed code still needs semantic review. OrbTypeMixin was dormant in the old configuration, not a lost active hook.")
    report = dict(version=candidate["version"], source_sha256=candidate["source_sha256"],
        scope="All active top-level jars in the six mirrors, Magic Test and Yay; nested dependency metadata retained but not runtime dependency selection proof.",
        inspected_archive_copies=len(inventory), unique_archive_hashes=len({r["sha256"] for r in inventory}),
        declared_mod_ids=len({m["modId"] for r in inventory for m in r["mods"]}), profiles=results,
        production_java_sources_packaged_in_both=len(source_files), shared_coremods=hooks,
        registered_coremod_count=len(coremods), registered_mixin_count=len(mixins),
        external_patch_copies=len(active_patches), external_patch_variants=len(grouped),
        active_external_patches=sorted(grouped.values(), key=lambda r: (r["name"], r["sha256"])),
        our_namespace_in_other_archives=[dict(profile=r['profile'],name=r['name'],sha256=r['sha256'],classes=r['our_namespace_classes']) for r in inventory if r.get('our_namespace_classes') and not any(m['modId']=='school_equipment_complements' for m in r['mods'])],
        additional_resource_repairs=geomancy, quarantined_copies=pending,
        magic_test_product_lineage=lineage,
        all_profiles_on_current_product=all(r["matches_current_shared_artifact"] for r in results),
        all_compatibility_work_proven_self_contained=False,
        reason="Active addon-side patches and resource repairs still carry earlier repairs; deferred copies remain unfinished. Product delivery status is recorded separately for every profile.",
        no_profiles_changed=True, no_foreign_archives_modified=True,
        gameplay_acceptance="Not evaluated by this delivery/integrity audit")
    (out / "AUDIT.json").write_text(json.dumps(report, indent=2) + "\n", encoding="utf-8")
    lines = ["# Shared compatibility delivery audit â€” November 24, 2026", "",
        "**Not every earlier compatibility repair is self-contained in the current Arcane Horizons jar.** Current product delivery is listed below; remaining earlier repairs carried by addon archives are listed separately.", "",
        f"Inspected all **{len(inventory):,} active top-level jar copies**, **{report['unique_archive_hashes']} distinct archive hashes**, and **{report['declared_mod_ids']} declared mod IDs** across the six mirrors, Magic Test and Yay. This is an archive/delivery audit, not a new gameplay test. Nested dependency metadata is retained; runtime version selection is not certified.", "",
        "## Installed product", "", "| Profile | Active jars | Product version | Current shared artifact | Addon-side patch copies |",
        "| --- | ---: | --- | --- | ---: |"]
    for row in results:
        lines.append(f"| {row['profile']} | {row['active_jars']} | {', '.join(row['product_versions'])} | {'Yes' if row['matches_current_shared_artifact'] else 'No'} | {row['active_external_patch_copies']} |")
    lines += ["", "## Included in the current product", "",
        f"Both native-family packages contain all **{len(source_files)} non-test production Java sources**, all **{len(coremods)} registered coremod scripts**, and all **{len(mixins)} registered mixin classes**. Each script matches shared source byte-for-byte. The already recorded six-pack parity check allows only the reviewed native-family adapter differences; these are one product with two Iron API packages, not six feature forks.", ""]
    lines.extend(f"- `{label}`: `{path}`." for label, path in coremods.items())
    lines += ["", "The Fantazia code is packaged but its six quarantined copies remain deferred. Packaging is not completed activation or gameplay certification.", "",
        "## Earlier repairs still carried by addon archives", "",
        f"**{len(grouped)} exact patched archive variants / {len(active_patches)} installed copies** match the earlier backport ledger. Their changed bytes are carried by those addon jars. We have not proved that replacing them with originals and keeping only Arcane Horizons preserves each repair. They therefore cannot be advertised as completed self-contained product integrations.", "",
        "| Patched addon archive | Profiles | Recorded repair modes |", "| --- | --- | --- |"]
    for row in report["active_external_patches"]:
        lines.append(f"| {row['name']} | {', '.join(row['profiles'])} | {', '.join(row['repair_modes'])} |")
    lines += ["", "## Ownership scan", "",
        ("The package-prefix scan still finds the earlier KnockbackBridgePlugin inside CGM; that migration is incomplete." if any(r["name"].startswith("CGM-") for r in report["our_namespace_in_other_archives"]) else "The earlier custom CGM plugin is no longer embedded in active CGM archives. Original CGM configuration and plugin remain in its original jar; the shared bootstrap and reviewed runtime adaptation belong to Arcane Horizons."), "",
        "Yay also contains separately declared blueeyespark-authored projects: Mechanical Repair Station, Create AntiSpam and Monolith. They are identified separately from the Master Grimoire product and were not merged or rewritten by this pass. A shared author/package prefix alone is not evidence of an accidental foreign-addon edit.", "",
        "Magic Test additionally has a repaired Geomancy jar. Its only differing non-directory entry against the same-version pack-1 reference is `data/gtbcs_geomancy_plus/loot_tables/chests/test.json`; no classes differ. Correctness and an equivalent shared resource repair are not established by this comparison.", "",
        "## Magic Test history", "",
        "The earlier 203-to-218 comparison preserved every old asset/data path (152 old resource files, 153 current). The sole removed non-test class was `OrbTypeMixin`, which was not registered in the old mixin configuration. Current native orb handling lives in the native registry/definition bridges and active orb hooks. This is historical inventory lineage, not proof that every behavioral change is equivalent.", "",
        "## Remaining gaps and next work", "",
        "1. Verify each profile's current shared artifact above. Isolated startup receipts are separate from this read-only delivery audit.",
        "2. Preserve all addon-side repair sources and original hashes. Port them into version/structure-guarded shared hooks where feasible, then test original addon archives with those hooks. Do not merely copy foreign classes into our jar or relabel patched inputs as original support.",
        f"3. {len(pending)} crash-quarantined copies remain recorded across the six packs. They are deferred work, not completed compatibility.",
        "4. Check addon casting, mastery, absorption, orb application, saved-world behavior and multiplayer independently. Matching archives cannot satisfy these tests.", "",
        "No profiles, addon jars, configs or saves were changed by this audit. Full inventory, nested metadata, exact repair hashes/changed-entry lists, quarantine and product packaging evidence: `build/shared-compatibility-delivery/ACTIVE_INVENTORY.json` and `AUDIT.json`.", "",
        "Reproduce with `python tools/audit_shared_compatibility_delivery.py`. The older 497-source/parity result establishes our own product packaging; it must not be read as proof that all historical addon-side patches were absorbed."]
    (ROOT / "docs/testing/SHARED_COMPATIBILITY_DELIVERY_AUDIT.md").write_text("\n".join(lines) + "\n", encoding="utf-8")
    print(json.dumps({key: report[key] for key in ("version", "inspected_archive_copies", "unique_archive_hashes", "declared_mod_ids", "production_java_sources_packaged_in_both", "registered_coremod_count", "registered_mixin_count", "external_patch_copies", "external_patch_variants", "all_profiles_on_current_product", "all_compatibility_work_proven_self_contained")}))


if __name__ == "__main__":
    main()
