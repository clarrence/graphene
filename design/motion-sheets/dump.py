import json,sys,subprocess,os,re
R='/Volumes/WorkDrive-2TB/Dropbox/WORK/WaterMelon_Laurie/26051_Carina_TTGI_Laurie/RENDERS'
name=sys.argv[1]; d=json.load(open(f'{R}/{name}.json'))
html=f"""<!doctype html><meta charset=utf8><script src="https://cdnjs.cloudflare.com/ajax/libs/bodymovin/5.12.2/lottie.min.js"></script><body><div id=v style="width:{d['w']}px;height:{d['h']}px"></div><pre id=o></pre><script>
const D={json.dumps(d)};
const a=lottie.loadAnimation({{container:v,renderer:'svg',loop:false,autoplay:false,animationData:D}});
const out={{names:D.layers.map(l=>l.nm),ty:D.layers.map(l=>l.ty),frames:[]}};
for(let f=0;f<D.op;f++){{a.goToAndStop(f,true);const row=[];
 a.renderer.elements.forEach((e,i)=>{{ if(!e||!e.layerElement){{row.push(null);return;}} const g=e.layerElement; let r;try{{r=g.getBoundingClientRect();}}catch(x){{row.push(null);return;}}
  const m=g.getCTM(); const op=e.finalTransform&&e.finalTransform.mProp&&e.finalTransform.mProp.o?e.finalTransform.mProp.o.v:1;
  row.push([+(r.x+r.width/2).toFixed(1),+(r.y+r.height/2).toFixed(1),+r.width.toFixed(1),+r.height.toFixed(1),m?+(Math.atan2(m.b,m.a)*57.2958).toFixed(1):0,m?+Math.hypot(m.a,m.b).toFixed(3):1,m?+Math.hypot(m.c,m.d).toFixed(3):1,+(+op).toFixed(2)]);}});
 out.frames.push(row);}}
document.getElementById('o').textContent='@@@'+JSON.stringify(out)+'@@@';
</script>"""
open(f'd_{name}.html','w').write(html)
r=subprocess.run(["/Applications/Google Chrome.app/Contents/MacOS/Google Chrome","--headless=new","--disable-gpu","--window-size=1600,1600","--virtual-time-budget=60000","--dump-dom",f"file://{os.getcwd()}/d_{name}.html"],capture_output=True,timeout=300,text=True)
m=re.search(r'<pre id="o">@@@(.*?)@@@</pre>',r.stdout,re.S)
if not m: print('FAIL',name,len(r.stdout),r.stderr[-300:]); sys.exit(1)
import html as H
open(f'{name}.frames.json','w').write(H.unescape(m.group(1)))
o=json.loads(H.unescape(m.group(1))); print(name,len(o['frames']),'frames',len(o['names']),'layers')
