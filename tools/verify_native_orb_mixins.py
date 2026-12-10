"""Check packaged orb Mixin selectors and redirected native calls against production Iron jars.
Static linkage evidence only; client and multiplayer acceptance remain required.
"""
import argparse,json,re,zipfile
from pathlib import Path
from verify_production_mixins import parse_class

def verify(mod_path,native_paths):
    checked=[]
    with zipfile.ZipFile(mod_path) as mod:
        config=json.loads(mod.read('school_equipment_complements.mixins.json'))
        package=config['package'].replace('.','/')
        for native_path in native_paths:
            with zipfile.ZipFile(native_path) as native:
                for short,target in [('OrbAnvilMixin','gui/arcane_anvil/ArcaneAnvilMenu'),('OrbAttributesMixin','util/UpgradeUtils'),('OakskinLessonReductionMixin','effect/OakskinEffect')]:
                    assert short in config['mixins'],'Required native orb Mixin inactive: '+short
                    target='io/redspace/ironsspellbooks/'+target
                    _,methods,refs=parse_class(native.read(target+'.class'))
                    targets={(name,descriptor) for name,descriptor,_ in methods}
                    _,handlers,_=parse_class(mod.read(package+'/'+short+'.class'))
                    for handler,handler_descriptor,annotations in handlers:
                        for annotation,values in annotations:
                            if annotation not in ['Lorg/spongepowered/asm/mixin/injection/Inject;',
                                                  'Lorg/spongepowered/asm/mixin/injection/Redirect;',
                                                  'Lorg/spongepowered/asm/mixin/injection/ModifyVariable;']:continue
                            selectors=values.get('method',[])
                            if isinstance(selectors,str):selectors=[selectors]
                            matches=[]
                            for selector in selectors:
                                if '(' in selector:
                                    name,descriptor=selector.split('(',1)
                                    if (name,'('+descriptor) in targets:matches.append(selector)
                                elif any(name==selector for name,_ in targets):matches.append(selector)
                            assert matches,f'{native_path.name}: unresolved {short}.{handler} selectors {selectors}'
                            if short=='OakskinLessonReductionMixin':
                                native_args=[descriptor.split(')')[0]+')' for name,descriptor in targets if name in selectors]
                                handler_args=handler_descriptor.split('Lorg/spongepowered/asm/mixin/injection/callback/CallbackInfo;')[0]+')'
                                assert handler_args in native_args,f'{native_path.name}: incompatible Oakskin event handler {handler_descriptor}'
                            ats=values.get('at',[])
                            if isinstance(ats,tuple):ats=[ats]
                            for _,at in ats:
                                invocation=at.get('target')
                                if not invocation:continue
                                found=re.fullmatch(r'L([^;]+);([^\(]+)(\(.*)',invocation)
                                assert found and found.groups() in refs,f'{native_path.name}: missing native call {invocation}'
                            checked.append(dict(native=native_path.name,mixin=short,handler=handler,matched=matches))
    assert checked,'No native orb handlers checked'
    return dict(scope=__doc__,mod=str(mod_path),checks=checked)

if __name__=='__main__':
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('mod',type=Path);p.add_argument('native',type=Path,nargs='+');p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    result=verify(a.mod,a.native);a.out.write_text(json.dumps(result,indent=2)+'\n',encoding='utf-8')
    print('Passed '+str(len(result['checks']))+' packaged native handler/target checks.')
