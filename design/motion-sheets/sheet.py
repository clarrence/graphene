import json,sys,subprocess,os
R='/Volumes/WorkDrive-2TB/Dropbox/WORK/WaterMelon_Laurie/26051_Carina_TTGI_Laurie/RENDERS'
name,start,end,step,cols=sys.argv[1],int(sys.argv[2]),int(sys.argv[3]),int(sys.argv[4]),int(sys.argv[5])
tag=sys.argv[6] if len(sys.argv)>6 else name
d=json.load(open(f'{R}/{name}.json'))
w,h=d['w'],d['h']; cw=1560//cols; ch=int(cw*h/w)
frames=list(range(start,end,step)); rows=-(-len(frames)//cols)
html=f"""<!doctype html><meta charset=utf8><style>body{{margin:0;background:#fff;font:11px monospace}}
.c{{float:left;width:{cw}px;height:{ch+14}px;position:relative;outline:1px solid #ddd}} .c div{{width:{cw}px;height:{ch}px}} .c b{{position:absolute;left:2px;bottom:0;color:#c00}}</style>
<script src="https://cdnjs.cloudflare.com/ajax/libs/bodymovin/5.12.2/lottie.min.js"></script><body><script>
const D={json.dumps(d)};const F={frames};
F.forEach(f=>{{const c=document.createElement('div');c.className='c';const v=document.createElement('div');c.appendChild(v);
const b=document.createElement('b');b.textContent=f+' ('+(f/24).toFixed(1)+'s)';c.appendChild(b);document.body.appendChild(c);
const a=lottie.loadAnimation({{container:v,renderer:'svg',loop:false,autoplay:false,animationData:JSON.parse(JSON.stringify(D))}});a.goToAndStop(f,true);}});
</script>"""
open(f'{tag}.html','w').write(html)
H=rows*(ch+14)
subprocess.run(["/Applications/Google Chrome.app/Contents/MacOS/Google Chrome","--headless=new","--disable-gpu","--hide-scrollbars",f"--window-size=1560,{H}","--virtual-time-budget=8000",f"--screenshot={os.getcwd()}/{tag}.png",f"file://{os.getcwd()}/{tag}.html"],capture_output=True,timeout=120)
print(tag,len(frames),'frames',rows,'rows',os.path.exists(f'{tag}.png') and os.path.getsize(f'{tag}.png'))
