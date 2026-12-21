import json, numpy as np, cv2, csv
from scipy.optimize import curve_fit
d=json.load(open("deep.json")); d.sort(key=lambda r:float(r['sun_el']))
ELS=np.array([80,60,45,30,20,12,6,3.])
def hx(h): return np.array([int(h[i:i+2],16) for i in (1,3,5)],float)
errs=[];rows=[]
for r in d:
    ph=r['prof_hex'].split()
    ok=[i for i,h in enumerate(ph) if h!='-']
    C=np.array([hx(ph[i]) for i in ok]); e=ELS[ok]
    # 3-stop ramp: zenith(80), 30, 6  linear interp in elevation, compare all 8
    stops=[i for i in (0,3,6) if i in ok]
    if len(stops)<3: continue
    S=np.array([hx(ph[i]) for i in stops]); se=ELS[stops]
    pred=np.stack([np.interp(e,se[::-1],S[::-1,k]) for k in range(3)],1)
    err=np.abs(pred-C).mean()
    # 2-stop (zenith, 6)
    S2=np.array([hx(ph[0]),hx(ph[6])]); pred2=np.stack([np.interp(e,[6,80],[S2[1,k],S2[0,k]]) for k in range(3)],1)
    err2=np.abs(pred2-C).mean()
    errs.append((err,err2)); rows.append((r['name'][-20:],float(r['sun_el']),round(err,1),round(err2,1)))
print("3-stop mean abs err (0-255): median %.1f p90 %.1f ; 2-stop median %.1f p90 %.1f"%(np.median([e[0] for e in errs]),np.percentile([e[0] for e in errs],90),np.median([e[1] for e in errs]),np.percentile([e[1] for e in errs],90)))
# glow fit: ratio(d)=1+A exp(-d/s)  at ring centres
cent=np.array([1.5,4.5,9,18,36,64,100.])
def f(x,A,s): return 1+A*np.exp(-x/s)
print("glow fits (captures with visible sun, pk/med>=10 and sun_el>0 (day)):")
for r in d:
    if r['peak_over_med']>=10 and float(r['sun_el'])>0:
        g=np.array([np.nan if x=='-' else float(x) for x in r['glow_rel'].split()])
        m=~np.isnan(g)
        try:
            p,_=curve_fit(f,cent[m],g[m],p0=[10,10],bounds=([0,0.5],[200,80]))
            res=np.sqrt(np.mean((f(cent[m],*p)-g[m])**2))
            print(r['name'][-18:],r['sun_el'],"A=%.1f s=%.1f deg rms=%.2f"%(p[0],p[1],res), r['glow_rel'])
        except Exception as ex: print(r['name'][-18:],'fit fail')
print(rows[:0])
# contact sheet 1: gradient strips ordered by sun elev
n=len(d); sw=34; sh=240; pad=2
sheet=np.full((sh+60,n*(sw+pad),3),30,np.uint8)
# build smooth gradient from 8 samples across elevation 90..0 (zenith top)
fine=np.linspace(90,0,sh)
for i,r in enumerate(d):
    ph=r['prof_hex'].split(); ok=[j for j,h in enumerate(ph) if h!='-']
    C=np.array([hx(ph[j]) for j in ok]); e=ELS[ok]; o=np.argsort(e)
    col=np.stack([np.interp(fine,e[o],C[o,k]) for k in range(3)],1)
    sheet[:sh,i*(sw+pad):i*(sw+pad)+sw]=col[:,None,:]
    cv2.putText(sheet,"%+.0f"%float(r['sun_el']),(i*(sw+pad),sh+14+ (i%2)*14),cv2.FONT_HERSHEY_SIMPLEX,0.32,(220,220,220),1)
cv2.imwrite("/Volumes/OWC-SSD/claude dumping/sky-zips/contact-gradients-2026-12-19.png",sheet[:,:,::-1])
# sheet 2: panoramas thumbs by class (not uploaded anywhere)
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
pick=[]
for r in d: pick.append(r)
tw,th=256,128
cols=6; rowsn=(len(pick)+cols-1)//cols
S=np.full((rowsn*(th+14),cols*tw,3),20,np.uint8)
for i,r in enumerate(pick):
    im=cv2.imread(P+r['name']+".jpg")
    if im is None: continue
    im=cv2.resize(im,(tw,th),interpolation=cv2.INTER_AREA)
    y=(i//cols)*(th+14); x=(i%cols)*tw
    S[y+14:y+14+th,x:x+tw]=im
    cv2.putText(S,"%d %+.0f %s"%(i,float(r['sun_el']),r['class'][:22]),(x+2,y+10),cv2.FONT_HERSHEY_SIMPLEX,0.32,(230,230,230),1)
cv2.imwrite("/Volumes/OWC-SSD/claude dumping/sky-zips/contact-panos-by-sun-2026-12-19.jpg",S,[cv2.IMWRITE_JPEG_QUALITY,80])
