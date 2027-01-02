// Run from repo root with Node + ImageMagick. Originals remain byte-for-byte
// intact. This is a deterministic minecraft resource generator, not a render.
import { writeFileSync } from 'node:fs';
import { execFileSync } from 'node:child_process';
import { deflateSync } from 'node:zlib';
const dir=process.argv[2]||'src/main/resources/assets/school_equipment_complements/textures/block';
const source=process.argv[3]||dir;
const filename=(n)=>source+'/lightning_runestone_'+n+'.png';
const pixels=(n)=>execFileSync('magick',[filename(n),'-depth','8','rgb:-']);
function crc32(buf){let c=0xffffffff;for(const b of buf){c^=b;for(let i=0;i<8;i++)c=(c>>>1)^((c&1)?0xedb88320:0);}return (c^0xffffffff)>>>0;}
function chunk(type,data){const t=Buffer.from(type); const head=Buffer.alloc(4);head.writeUInt32BE(data.length);const crc=Buffer.alloc(4);crc.writeUInt32BE(crc32(Buffer.concat([t,data])));return Buffer.concat([head,t,data,crc]);}
function write(name,raw){
  if(raw.length!==16*16*3)throw Error('expected 16x16 RGB');
  const hdr=Buffer.alloc(13);hdr.writeUInt32BE(16,0);hdr.writeUInt32BE(16,4);hdr[8]=8;hdr[9]=2;
  const rows=Buffer.concat(Array.from({length:16},(_,y)=>Buffer.concat([Buffer.from([0]),raw.subarray(y*48,(y+1)*48)])));
  writeFileSync(dir+'/'+name+'.png', Buffer.concat([Buffer.from([137,80,78,71,13,10,26,10]),chunk('IHDR',hdr),chunk('IDAT',deflateSync(rows)),chunk('IEND',Buffer.alloc(0))]));
}
const glyphColors=[[65,52,99],[151,136,240],[205,196,255]];
for(let n=0;n<3;n++){
  const raw=pixels(n);
  for(let i=0;i<raw.length;i+=3){
    const [r,g,b]=raw.subarray(i,i+3);
    if(r>b+12&&g>b+9){
      const glyph=r>= (n===0?89:n===1?204:255);
      const out=glyph?glyphColors[n]:[Math.round(r*.78),Math.round(g*.74),Math.round(r*1.05)];
      raw.set(out,i);
    }
  }
  write('lightning_convergence_'+n,raw);
}
for(const active of [false,true]){
  const raw=pixels(0);
  for(let y=0;y<16;y++)for(let x=0;x<16;x++){
    const i=(y*16+x)*3;
    const [r,g,b]=raw.subarray(i,i+3);
    if(r>b+12&&g>b+9){const v=39+((x*17+y*13)%10);raw.set([v,v+2,v+5],i);}
    // Blank socket has no school glyph, only a perimeter energy rail.
    if(active&&x>=2&&x<=13&&y>=2&&y<=13&&(x===2||x===13||y===2||y===13)){
      raw.set((x===2||x===13)&&(y===2||y===13)?[176,184,255]:[93,107,172],i);
    }
  }
  write('blank_convergence_'+(active?2:0),raw);
}
// Focus side: four stacked mana chambers. The lit count is the actual
// installment count; no decorative charge is implied when empty.
for(let charge=0;charge<=4;charge++){
  const raw=Buffer.alloc(16*16*3);
  for(let y=0;y<16;y++)for(let x=0;x<16;x++){
    const i=(y*16+x)*3;let rgb;
    if(x===0||y===0||x===15||y===15)rgb=[22,24,34];
    else if(x===1||y===1||x===14||y===14)rgb=[66,69,91];
    else if(x===2||x===13)rgb=[34,38,56];
    else if(y>=3&&y<=13&&[3,6,9,12].includes(y)){
      const stage=(12-y)/3+1;const lit=stage<=charge;
      rgb=x===3||x===12?(lit?[103,224,255]:[51,75,88]):lit?[71,172,222]:[30,42,54];
    }else if(y>=4&&y<=13&&[4,7,10,13].includes(y)){
      const stage=(13-y)/3+1;const lit=stage<=charge;
      rgb=x===3||x===12?(lit?[86,156,225]:[44,55,70]):lit?[143,221,255]:[39,54,67];
    }else{const v=34+(x*13+y*11)%7;rgb=[v,v+3,v+11];}
    raw.set(rgb,i);
  }
  write('convergence_focus_side_'+charge,raw);
}
// Original stone inlays using the same simple rune conventions shown by the
// installed offerings. No addon item texture or item background is bundled.
// '+' is the subdued inner color seen in the native glyph; '#' is its highlight.
const utilityDesigns={
  wind:{glyph:[".....+++..","....+##+..","...+#++#+.","...++++#+.","..+++++#+.","..######+.","..++++++..","..######..","..++++++..",".........."],dark:[88,85,126],mid:[154,146,202],bright:[235,232,255]},
  arcane:{glyph:["...####...","...####...","..##++##..","..##++##..","..##++##..","..##++....","..##+.....","..##+.....","####+.....","####......"],dark:[86,112,139],mid:[135,177,218],bright:[227,244,255]},
  cooldown:{glyph:["..##..##..","..##++##..",".###++###.",".###++###.",".++++++++.",".++++++++.",".###++###.",".###++###.","..##++##..","..##..##.."],dark:[112,91,97],mid:[184,157,164],bright:[255,238,239]},
  protection:{glyph:["..##..##..","..##++##..","..++++##..","..++++##..","..++####..","..++###+..","..##++++..","..##++++..","..##++##..","..##..##.."],dark:[119,117,75],mid:[193,190,113],bright:[255,250,194]}
};
for(const [id,d] of Object.entries(utilityDesigns)){
  for(let charge=0;charge<=2;charge++){
    const raw=execFileSync('magick',[dir+'/blank_convergence_0.png','-depth','8','rgb:-']);
    const cell=(x,y)=>x>=0&&x<10&&y>=0&&y<10?d.glyph[y][x]:'.';
    const has=(x,y)=>cell(x,y)!=='.';
    for(let y=1;y<15;y++)for(let x=1;x<15;x++){
      const i=(y*16+x)*3, sx=x-3, sy=y-3;
      if(cell(sx,sy)==='#')raw.set([d.dark,d.mid,d.bright][charge],i);
      else if(cell(sx,sy)==='+')raw.set([d.dark,d.mid,d.bright][charge].map(v=>Math.round(v*.67)),i);
      else if(charge>0&&(has(sx-1,sy)||has(sx+1,sy)||has(sx,sy-1)||has(sx,sy+1))){
        const [r,g,b]=raw.subarray(i,i+3), c=d.mid, t=charge===1?.12:.27;
        raw.set([r,g,b].map((v,k)=>Math.round(v*(1-t)+c[k]*t)),i);
      }
    }
    write(id+'_convergence_'+charge,raw);
  }
}

// Native Evocation uses a mint-green glyph. Preserve our signed stone
// silhouette and masonry; replace just the old amber pigment, not its shape.
for(let charge=0;charge<=2;charge++){
  const raw=execFileSync('magick',[source+'/evocation_runestone_'+charge+'.png','-depth','8','rgb:-']);
  for(let i=0;i<raw.length;i+=3){
    const [r,g,b]=raw.subarray(i,i+3);
    if(r>g&&g>b)raw.set([Math.round(r*.48),Math.min(255,Math.round(r*.96)),Math.round(r*.65)],i);
  }
  write('evocation_convergence_'+charge,raw);
}
