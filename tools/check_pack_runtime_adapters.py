"""Check our runtime adapters against original addon archives with Forge's sandbox.

Supply a Java 17 home, an existing Forge classpath text file (one path per line),
a Forge 5.0.1 coremods engine jar, and a read-only pack mods directory. This does
not launch Minecraft, alter addon jars, or certify gameplay.
"""
import argparse,hashlib,json,os,subprocess,zipfile
from pathlib import Path
ROOT=Path(__file__).resolve().parents[1]
NAMESPACE_TARGETS=['com/example/chaotic_world_content/mixin/armor_of_remnants/TravelopticsAquaAttributeMixin', 'net/hazen/elemental_synergies/Entities/Mobs/Mages/Deeplings/DeeplingArchmage/DeeplingArchmageEntity', 'net/hazen/elemental_synergies/Entities/Mobs/Mages/Deeplings/DeeplingSorcerest/DeeplingSorcerestEntity', 'net/hazen/elemental_synergies/Items/Extensions/ESArmorMaterial', 'com/rinko1231/gogspells/compat/traveloptics/entity/SummonedSiren', 'com/rinko1231/gogspells/compat/traveloptics/spell/SummonSirenSpell', 'com/flarelabsmc/sbfc/mixin/MediumFireballMixin']
CASTING_TARGETS=["com/cappleapple/temponottime/mixin/SpellBarOverlayMixin","dev/pathbound/codex/mixin/CompactSpellBar","com/rpgs/arcana/mixin/ReleaseNativeInputMixin","dev/pathbound/codex/mixin/IronStaffCastKeyGuard","dev/xzcnox/tensuramagic/mixin/CoreFocusRetentionMixin","com/igoa/issspellresearch/mixin/ScrollForgeResultSlotMixin","com/rpgs/arcana/mixin/MagicManagerManaMixin","com/example/chaotic_world_content/mixin/irons_spellbooks/MagicManagerThornRingMixin","com/example/chaotic_world_content/mixin/irons_spellbooks/TeamSpellTickMixin","jp/aquafactory/apprenticecodex/mixin/MagicManagerMixin","com/gabri/magicteam/mixin/AbstractSpellCallContextMixin","com/cappleapple/temponottime/mixin/AbstractSpellMixin","dev/modmind/ws_effect_lib/mixin/ManaCostCheckMixin","dev/modmind/ws_effect_lib/mixin/PlayerCritMixin","com/starguardian/mixin/DivineCastMixin","com/starguardian/mixin/PlayerAttackMixin","com/example/chaotic_world_content/mixin/irons_spellbooks/AbstractSpellThornRingMixin","com/example/chaotic_world_content/mixin/irons_spellbooks/TeamSpellCastMixin","dev/stormbreaker/mixin/LightningFormHandMixin"]
def main():
 p=argparse.ArgumentParser(description=__doc__);p.add_argument('--java-home',type=Path,required=True);p.add_argument('--classpath',type=Path,required=True);p.add_argument('--coremods',type=Path,required=True);p.add_argument('--mods',type=Path,required=True);p.add_argument('--out',type=Path,required=True);a=p.parse_args();a.out.mkdir(parents=True,exist_ok=True)
 paths=a.classpath.read_text().splitlines();paths=[x for x in paths if '/net/minecraftforge/coremods/' not in x.replace(chr(92),'/') and Path(x).is_file()];cp=os.pathsep.join([str(a.coremods.resolve()),*paths]);java=a.java_home/'bin'/('java.exe' if os.name=='nt' else 'java');javac=a.java_home/'bin'/('javac.exe' if os.name=='nt' else 'javac')
 names=['ForgeStackLimitScriptCheck','ForgePackApiScriptCheck','ForgeCastingScriptCheck','ForgeCoralScriptCheck','ForgeNamespaceScriptCheck','ForgeInkApiScriptCheck','ForgeManaOverlayScriptCheck','ForgeMonsterRaidScriptCheck','ForgeScrollFilterScriptCheck','ForgeSigilCatalogScriptCheck','ForgeColonyDiscoveryScriptCheck','ForgeLoginRuntimeScriptCheck','ForgeLyraStorageScriptCheck','ForgeJeiRuneScriptCheck','ForgeAutoConfigScriptCheck'];sources=[str(ROOT/'tools/compatibility'/(x+'.java')) for x in names]
 sources.append(str(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/SigilCatalogCompatibility.java'))
 sources.append(str(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/JeiRuneIndexing.java'))
 sources.append(str(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/JeiEnchantmentCensus.java'))
 sources.extend([str(ROOT/'src/main/java/com/blueeyespark/schoolequipment/compat/MinecoloniesDiscoverySet.java'),str(ROOT/'tools/compatibility/MinecoloniesDiscoverySetCheck.java')])
 result=subprocess.run([str(javac),'-cp',cp,'-d',str(a.out),*sources],capture_output=True,text=True);assert result.returncode==0,result.stdout+result.stderr
 needed=set(CASTING_TARGETS)|{'com/otectus/runicskills/mixin/MixPackMulePacketListener','com/freezen/unholyhexcraft/mixin/CreativeSlotStackLimitMixin','net/foxelocklear/atlas_additions/item/curios/DescriptiveCurio','com/eclipsearcana/mixin/LivingEntityRendererMixin','com/teampotato/safefall/mixin/MixinStarfallSpell','com/inolia_zaicek/barrier_spell/mixin/compat/AbstractSpellImbuedCompatMixin','com/example/chaotic_world_content/mixin/client/DoorsGweenMixin','com/rinko1231/gogspells/compat/traveloptics/entity/SummonedSiren','io/redspace/ironsspellbooks/item/InkItem','com/recolortablet/mixin/irons/ManaBarOverlayMixin','net/redreaper/monsterspellbooks/mixins/entity/AddCustomRaidMemberMixin','io/myf/fortune/mixin/client/BossScrollForgeScreenMixin','cn/blockforge/generated/moyanssuperiorsorcery/mixin/ScrollForgeScreenMixin','com/rpgs/arcana/mixin/GuardianForgeScreenMixin','com/igoa/issspellresearch/mixin/ScrollForgeScreenMixin','com/myday/sigilcast/spell/SpellCatalog','com/minecolonies/api/compatibility/CompatibilityManager'}
 needed.update(NAMESPACE_TARGETS)
 needed.add('me/shedaniel/autoconfig/AutoConfig')
 needed.update({'mezz/jei/library/plugins/vanilla/anvil/AnvilRecipeMaker$EnchantmentData','net/stones/enchantment/RuneEnchantment'})
 needed.add('first/lyra/compat/component/ItemComponentStorage')
 needed.update({'dev/ftb/mods/ftbquests/net/FTBQuestsNetHandler','dev/architectury/networking/NetworkManager','yesman/epicfight/client/events/engine/RenderEngine$Events'})
 jars={};inputs={}
 for archive in a.mods.glob('*.jar'):
  with zipfile.ZipFile(archive) as z:
   for target in needed:
    if target+'.class' in z.namelist():jars[target]=archive;inputs[archive.name]=hashlib.sha256(archive.read_bytes()).hexdigest()
 assert needed<=jars.keys(),sorted(needed-jars.keys())
 results=[]
 def run(name,script,archives,options=(),main_class=None,category="native_forge_script"):
  result=subprocess.run([str(java),*options,'-cp',str(a.out)+os.pathsep+cp,main_class or 'net.minecraftforge.coremod.'+name,str(ROOT/'src/main/resources/coremods'/script),*([str(a.out/'casting')] if name=='ForgeCastingScriptCheck' else []),*map(str,archives)],capture_output=True,text=True)
  results.append(dict(fixture=name,category=category,options=list(options),passed=result.returncode==0,script=script,script_sha256=hashlib.sha256((ROOT/"src/main/resources/coremods"/script).read_bytes()).hexdigest(),output=result.stdout+result.stderr));(a.out/'RESULTS.json').write_text(json.dumps(dict(original_archive_hashes=inputs,results=results),indent=2)+'\n');assert result.returncode==0,result.stdout+result.stderr
 run(names[0],'arcane_horizons_stack_limit_composition.js',[jars['com/otectus/runicskills/mixin/MixPackMulePacketListener'],jars['com/freezen/unholyhexcraft/mixin/CreativeSlotStackLimitMixin']])
 run(names[1],'arcane_horizons_pack_api_composition.js',[jars['net/foxelocklear/atlas_additions/item/curios/DescriptiveCurio'],jars['com/eclipsearcana/mixin/LivingEntityRendererMixin'],jars['com/teampotato/safefall/mixin/MixinStarfallSpell'],jars['com/inolia_zaicek/barrier_spell/mixin/compat/AbstractSpellImbuedCompatMixin'],jars['com/example/chaotic_world_content/mixin/client/DoorsGweenMixin']])
 text=(ROOT/'src/main/resources/coremods/arcane_horizons_casting_composition.js').read_text();start=text.index('var CAST_CONTRACTS = ')+len('var CAST_CONTRACTS = ');contracts=json.loads(text[start:text.index('\n};',start)+2])
 for target in CASTING_TARGETS:run(names[2],'arcane_horizons_casting_composition.js',[jars[target]],['-Dah.script.target='+target.replace('/','.'),'-Dah.script.handlers='+str(len(contracts[target]))])
 run(names[3],'arcane_horizons_gaia_coral_composition.js',[jars['com/rinko1231/gogspells/compat/traveloptics/entity/SummonedSiren'],ROOT/'src/main/resources/coremods/arcane_horizons_pack_api_names.js'])
 run(names[4],'arcane_horizons_pack_api_names.js',list(dict.fromkeys(jars[target] for target in NAMESPACE_TARGETS)))
 run(names[5],'arcane_horizons_ink_constructor.js',[jars['io/redspace/ironsspellbooks/item/InkItem']])
 run(names[6],'arcane_horizons_mana_overlay_composition.js',[jars['com/recolortablet/mixin/irons/ManaBarOverlayMixin']])
 run(names[7],'arcane_horizons_monster_raid_composition.js',[jars['net/redreaper/monsterspellbooks/mixins/entity/AddCustomRaidMemberMixin']])
 run(names[8],'arcane_horizons_scroll_forge_filters.js',[jars['com/igoa/issspellresearch/mixin/ScrollForgeScreenMixin'],jars['com/rpgs/arcana/mixin/GuardianForgeScreenMixin'],jars['io/myf/fortune/mixin/client/BossScrollForgeScreenMixin'],jars['cn/blockforge/generated/moyanssuperiorsorcery/mixin/ScrollForgeScreenMixin']])
 run(names[9],'arcane_horizons_sigil_catalog.js',[jars['com/myday/sigilcast/spell/SpellCatalog']])
 run(names[10],'arcane_horizons_colony_discovery.js',[jars['com/minecolonies/api/compatibility/CompatibilityManager']])
 run(names[11],'arcane_horizons_large_quest_sync.js',[ROOT/'src/main/resources/coremods/arcane_horizons_ysm_epic_render.js',jars['dev/ftb/mods/ftbquests/net/FTBQuestsNetHandler'],jars['dev/architectury/networking/NetworkManager'],jars['yesman/epicfight/client/events/engine/RenderEngine$Events']])
 run(names[12],'arcane_horizons_lyra_component_capacity.js',[jars['first/lyra/compat/component/ItemComponentStorage']],['--add-opens=java.base/java.util=ALL-UNNAMED'])
 run(names[13],'arcane_horizons_jei_dormant_runes.js',[jars['mezz/jei/library/plugins/vanilla/anvil/AnvilRecipeMaker$EnchantmentData'],jars['net/stones/enchantment/RuneEnchantment']])
 run(names[14],'arcane_horizons_autoconfig_registration.js',[jars['me/shedaniel/autoconfig/AutoConfig']])
 run('MinecoloniesDiscoverySetCheck','arcane_horizons_colony_discovery.js',[],main_class='com.blueeyespark.schoolequipment.compat.MinecoloniesDiscoverySetCheck',category='algorithm_fixture')
 print('PASS: '+str(len(results)-1)+' native Forge script runs and one discovery-index algorithm fixture; original-archive hashes recorded; gameplay remains a separate check.')
if __name__=='__main__':main()
