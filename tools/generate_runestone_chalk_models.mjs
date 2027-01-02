// Reuse the silhouette of our own runestone artwork, never a third-party
// texture. Draw only paper-thin, tinted, white-outlined floor geometry.
import {execFileSync} from 'node:child_process';
import {writeFileSync,mkdirSync} from 'node:fs';
const root=process.argv[2]||'src/main/resources/assets/school_equipment_complements';
const input=process.argv[3]||root+'/textures/block';
const output=process.argv[4]||root+'/models/block';mkdirSync(output,{recursive:true});
for(const school of ['fire','ice','lightning','holy','blood','evocation','ender','nature','eldritch']){
  const raw=execFileSync('magick',[input+'/'+school+'_runestone_0.png','-depth','8','rgb:-']);
  if(raw.length!==768)throw Error('Expected our 16x16 source artwork: '+school);
  const mask=(x,y)=>{const v=raw.subarray((y*16+x)*3,(y*16+x)*3+3);return Math.max(...v)-Math.min(...v)>15;};
  const spans=[];
  for(let y=0;y<16;y++)for(let x=0;x<16;){
    if(!mask(x,y)){x++;continue;}
    let end=x+1;while(end<16&&mask(end,y))end++;
    spans.push([x,y,end,y+1]);x=end;
  }
  if(spans.length<3)throw Error('Missing rune silhouette: '+school);
  // Pixel glyph strokes deliberately align to the block's center. Keep
  // outline and tint layers separated slightly to prevent z-fighting.
  const f=v=>Math.round((8+(v-8)*.9)*1000)/1000;
  const part=(r,outline)=>{const [x,z,ex,ez]=r.map(f),p=outline?.20:0;
    return {from:[Math.max(0,x-p),outline?.023:.052,Math.max(0,z-p)],
      to:[Math.min(16,ex+p),outline?.042:.077,Math.min(16,ez+p)],shade:false,
      faces:{up:outline?{texture:'#outline'}:{texture:'#mark',tintindex:0}}};
  };
  const file={parent:'minecraft:block/block',ambientocclusion:false,render_type:'cutout',
    textures:{particle:'minecraft:block/white_concrete',mark:'minecraft:block/white_concrete',outline:'minecraft:block/white_concrete'},
    elements:[...spans.map(r=>part(r,true)),...spans.map(r=>part(r,false))]};
  writeFileSync(output+'/chalk_glyph_'+school+'.json',JSON.stringify(file,null,2)+'\n');
  process.stdout.write(school+': '+spans.length+' original glyph strokes\n');
}
