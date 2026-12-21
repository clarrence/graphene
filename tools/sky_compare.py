"""Grades the made sky against her panoramas, with the capture itself left out of the table (so it must be inferred from the others).
Needs the Mac harness that calls Skies.fill (Prev.java, see specs/062-procedural-sky.md). Left: her panorama, 175 x 53 degrees round the sun.
Right: the made sky at that capture's sun height and cloud cover.
Run: python3 -I tools/sky_compare.py <harness run.sh> <table.txt from sky_table.py> <out.png> [name-part ...]"""
import sys, csv, re, subprocess, numpy as np, cv2, os
run,table,out=sys.argv[1:4]; want=sys.argv[4:]
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
T=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","specs","sky-captures-2026-12-18.tsv")
tsv={r['name']:r for r in csv.DictReader(open(T),delimiter='\t')}
kf=[(float(m.group(1)),float(m.group(2))) for l in open(table) for m in [re.match(r'\s*\{(-?[\d.]+)f, ([\d.]+)f',l)] if m]
picks=[]
for n,r in tsv.items():
    if not os.path.exists(P+n+".jpg"): continue
    if want and not any(w in n for w in want): continue
    try: sun=float(r['sun_el']); cf=float(r['cloud_frac'] or 1)
    except: continue
    idx=[i for i,(h,c) in enumerate(kf) if abs(h-sun)<0.06 and abs(c-cf)<0.006]
    if idx: picks.append((n,sun,cf,idx[0]))
picks.sort(key=lambda t:t[1])
args=[]
for n,sun,cf,i in picks: args+=[str(sun),str(cf),"0",str(i)]
tmp=out+".strips.png"
subprocess.run([run,tmp,"1"]+args,check=True)      # "1": one column
strips=cv2.imread(tmp); os.remove(tmp)
rows=[]
for k,(n,sun,cf,i) in enumerate(picks):
    pano=cv2.imread(P+n+".jpg"); H,W=pano.shape[:2]
    az=180.0; w=int(175/360*W); x0=int(az/360*W)-w//2
    idx=(np.arange(x0,x0+w))%W; crop=pano[int(H*(90-53)/180):H//2][:,idx]
    crop=cv2.resize(crop,(480,111),interpolation=cv2.INTER_AREA)
    s=strips[k*111:(k+1)*111]
    row=np.hstack([crop,s]); cv2.putText(row,"%+.1f deg  cloud %.0f%%  %s"%(sun,cf*100,n[-22:]),(4,12),cv2.FONT_HERSHEY_SIMPLEX,0.4,(255,255,255),1)
    rows.append(row)
cols=2; rs=(len(rows)+cols-1)//cols
sheet=np.zeros((rs*111,cols*960,3),np.uint8)
for i,r in enumerate(rows): sheet[(i//cols)*111:(i//cols)*111+111,(i%cols)*960:(i%cols)*960+960]=r
cv2.imwrite(out,sheet)
