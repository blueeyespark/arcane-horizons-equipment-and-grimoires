"""Collect every themed Iron reference input into a review-only original catalog.

This is not an installer. Original provenance, metadata/API gates and the
owner's medieval/no-advanced-tech policy are recorded separately for each input.
"""
import argparse, hashlib, json, sys, urllib.request
from pathlib import Path
from assemble_foundation import Builder, CLIENT_ONLY
sys.path.insert(0,str(Path(__file__).resolve().parents[2]/'tools'))
from audit_six_pack_addon_linkage import native_types, inspect_addon
from check_pack_versions import maven_probe

TECH={'arcane_mag','barrelspell','create_wizardry','irons_epic_spell_slingers','irons_spellbooks_emc','idealpackcore'}
SUPPORT={'familiarslib','chilib','ws_effect_lib','berezka_api_for_irons_spellbooks','efs_iss'}
PARTNER={'ars_extensions','goety','goetytwilight','modulargolems','bloodsmeltery','wizard_terra_cuiros'}
POLICY=set('arcaneascension custom_magic_schools beyond_legendary dynamic_difficulty_k innategrimoire iron_att ironautospell irons_recipe_additions isa goldcrownissb levelup no_concentration nomorespellbooks number_correction irons_spellbooks_tweaks skillbound_origins specs_irons_spellbooks spellranks spell_combo_system temponottime wyse spiritual_revival irons_restrictions inkchantery irons_easyscroll_forge spellbooks_craft craftlevel'.split())
OPTIONAL=set('efis_firstperson emf_compat_iron_spells shoulder_surfing_irons_spells_integration voicecastaddon voicecmd voicespells warspire_punchy_irons_compat recolor_tablet irons_spells_js portable_inscription_table'.split())
KNOWN={'iss_csw':'Original 0.3.7 failed production recipes/tags without undeclared Goety/Iron Restrictions providers; provider composition or fixed original release must pass.',
 'antimagic':'Model-isolation original-input work remains deferred.',
 'gtbcs_geomancy_plus':'Original resource-edit acceptance remains deferred.',
 'farmers_spell':'Missing-item recipe and native API issues remain held.',
 'legendary_spellbooks':'Recorded missing Legendary Monsters dependency and IceSpike mixin failure; complete provider combination must pass.',
 'allthewizardgear':'Absent Allthemodium/Vibranium/Unobtainium materials/templates; acquisition must be integrated.'}

def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--reference',type=Path,action='append',required=True);p.add_argument('--scan',type=Path,required=True);p.add_argument('--lock',type=Path,required=True);p.add_argument('--out',type=Path,required=True);p.add_argument('--native',type=Path,required=True);a=p.parse_args()
    scan=json.loads(a.scan.read_text(encoding='utf8'));lock=json.loads(a.lock.read_text(encoding='utf8'));installed={m['modId']:m['version'] for r in lock['mods'] for m in r['mods']};installed.update(forge=lock['forge'],minecraft=lock['minecraft'])
    entries={};locations={r.name:r for r in a.reference}
    for ref in a.reference:
        data=json.loads((ref/'minecraftinstance.json').read_text(encoding='utf-8-sig')) if (ref/'minecraftinstance.json').exists() else {}
        for entry in data.get('installedAddons',[]):entries[(ref.name,entry.get('fileNameOnDisk',''))]=entry
    CLIENT_ONLY.update(['enchdesc','travelerstitles']);b=Builder(a.reference,a.out);types=native_types(a.native);rows=[];seen=set()
    for variant in scan['variants']:
        mids={m['id'] for m in variant['mods']};key=tuple(sorted(mids))
        if not mids or key in seen:continue
        seen.add(key);name=variant['filename'];row=dict(reference_archive=name,mod_ids=sorted(mids),profiles=variant['profiles'])
        if mids & {'irons_spellbooks','school_equipment_complements'}:row.update(status='Core/anchor retained',reason='Do not import another core/product build.');rows.append(row);continue
        if mids & TECH:row.update(status='Excluded: advanced tech/guns/industrial economy',reason='Owner explicitly excludes guns and advanced technology; no mixed Monolith carrier import.');rows.append(row);continue
        if mids & SUPPORT:row.update(status='Support library/framework, not content',reason='Retain as a possible dependency; not counted as another themed content addon.');rows.append(row);continue
        if mids & PARTNER:row.update(status='Partner integration review',reason='Optional bridge or partner system, not yet selected as independent Iron content.');rows.append(row);continue
        if not (variant['explicit_iron_dependency'] or variant['iron_class_references'] or variant['iron_data_references']):row.update(status='Unconfirmed/embedded relationship',reason='Inspect embedded/source claim before calling this an Iron content addon.');rows.append(row);continue
        try:
            options=[(profile,entries.get((profile,name),{})) for profile in variant['profiles']]
            match=next(((profile,e) for profile,e in options if e.get('installedFile',{}).get('downloadUrl') and any(h.get('type')==1 for h in e['installedFile'].get('hashes',[]))),None)
            if not match:raise ValueError('No published original download/hash in reference metadata')
            profile,entry=match;f=entry['installedFile'];expected=next(h['value'].zfill(40) for h in f['hashes'] if h['type']==1);raw=(locations[profile]/'mods'/name).read_bytes()
            if hashlib.sha1(raw).hexdigest()!=expected:raw=b.request(f['downloadUrl'])
            if hashlib.sha1(raw).hexdigest()!=expected:raise ValueError('Published original SHA-1 mismatch')
            official_name=f.get('fileName') or f.get('fileNameOnDisk') or name
            record=b.add(raw,official_name,'iron-addon',dict(source='curseforge',project_id=entry['addonID'],file_id=f['id'],project_url=entry.get('webSiteURL'),downloads=[f['downloadUrl']],official_hash_verified=True))
            record=record or next((r for r in b.records if any(m['modId'] in mids for m in r['mods'])),None)
            if record is None:raise ValueError('Original does not expose requested mod identity')
            # Actual original identity may differ from a modified reference; never
            # relabel an unrelated original as the requested content.
            actual={m['modId'] for m in record['mods']}
            if not actual & mids:raise ValueError('Reference and published original mod IDs differ')
            import zipfile,tomllib
            with zipfile.ZipFile(a.out/'mods'/record['filename']) as z:meta=tomllib.loads(z.read('META-INF/mods.toml').decode('utf-8-sig'))
            deps=[d for ds in meta.get('dependencies',{}).values() for d in ds];audit=inspect_addon(a.out/'mods'/record['filename'],types)
            row.update(original_filename=record['filename'],sha256=record['sha256'],actual_mod_ids=sorted(actual),native_findings=audit['review_findings'],parse_errors=audit['parse_errors'],dependencies=deps,missing_required=sorted({d['modId'] for d in deps if d.get('mandatory') and d['modId'] not in installed and d['modId'] not in actual}))
            if actual & installed.keys():row.update(status='Already installed',reason='Retain installed lock; do not replace it from this catalog.')
            elif actual & POLICY:row.update(status='Collected: progression policy review',reason='Themed Iron integration; reconcile acquisition/learning/power changes with our existing progression.')
            elif actual & OPTIONAL:row.update(status='Collected: optional client/tooling review',reason='Support integration rather than new spell/school/book content.')
            elif any(mid in KNOWN for mid in actual):row.update(status='Collected: known composition gate',reason='; '.join(KNOWN[mid] for mid in actual if mid in KNOWN))
            elif audit['review_findings'] or audit['parse_errors']:row.update(status='Collected: native API gate',reason='Original references unavailable current native symbols or needs parse review.')
            elif row['missing_required']:row.update(status='Collected: missing partners/libraries',reason='Review complete dependency bundle before installation.')
            else:row.update(status='Collected: candidate for runtime test',reason='Original/native screening passes; declared versions and production data/gameplay acceptance remain separate.')
        except Exception as e:row.update(status='Held: original provenance/download',reason=str(e))
        rows.append(row);print(json.dumps({'mod_ids':row['mod_ids'],'status':row['status']}),flush=True)
    checks=[];pairs=[]
    for row in rows:
        for d in row.get('dependencies',[]):
            if d['modId'] in installed:
                checks.append((row,d));pairs.append((d.get('versionRange','[0,)'),installed[d['modId']]))
    for (row,d),answer in zip(checks,maven_probe(pairs)):
        if answer!='true':row.setdefault('version_gates',[]).append(dict(dependency=d['modId'],range=d.get('versionRange'),installed=installed[d['modId']],result=answer))
    for row in rows:
        if row.get('version_gates') and row['status']=='Collected: candidate for runtime test':row.update(status='Collected: declared runtime gate',reason='Original metadata rejects current core/dependency version(s); test a separate newer runtime lane.')
    from collections import Counter
    result=dict(pack_version=lock['version'],iron=lock['iron'],original_archives_collected=len(b.records),counts=dict(Counter(r['status'] for r in rows)),rows=rows,scope='Review-only original catalog. Not an installable pack: missing/conflicting dependencies, native gaps, optional roles and progression gates are intentionally retained. No foreign jar patched or reference pack changed.')
    (a.out/'THEMED_ORIGINAL_CATALOG.json').write_text(json.dumps(result,indent=2)+'\n',encoding='utf8')
    (a.out/'DO_NOT_INSTALL.md').write_text('Review-only original catalog. This is not a working pack. Use the accepted player pack lock for installation.\n',encoding='utf8')
    print(json.dumps({'original_archives_collected':len(b.records),'counts':result['counts']}),flush=True)

if __name__=='__main__':main()
