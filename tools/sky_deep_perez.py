import json, numpy as np, cv2
from scipy.optimize import least_squares
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
d={r['name']:r for r in json.load(open("deep.json"))}
H,W=1024,2048
el=90-180*(np.arange(H)+.5)/H; az=360*(np.arange(W)+.5)/W
E_,A_=np.meshgrid(np.radians(el),np.radians(az),indexing='ij')
def F(p,th,g):
    A,B,C,D,Ee=p
    return (1+A*np.exp(B/np.maximum(np.cos(th),0.05)))*(1+C*np.exp(D*g)+Ee*np.cos(g)**2)
names=[n for n in d if float(d[n]['sun_el'])>-3]
res=[]
for n in names:
    r=d[n]; im=cv2.imread(P+n+".hdr",cv2.IMREAD_ANYCOLOR|cv2.IMREAD_ANYDEPTH)
    L=0.0722*im[...,0]+0.7152*im[...,1]+0.2126*im[...,2]
    g_=(im[...,1]>im[...,0]*1.12)&(im[...,1]>im[...,2]*1.08)
    rowp=np.percentile(L,85,axis=1)[:,None]
    m=(L>=0.6*rowp)&(~g_)&(el[:,None]>4)
    # sun dir: use true sun el, az from brightest image if peak ok else 180
    se=np.radians(float(r['sun_el'])); 
    sa=np.radians(r['img_sun_az']) if r['peak_over_med']>=10 else np.radians(180.0)
    cosg=np.sin(E_)*np.sin(se)+np.cos(E_)*np.cos(se)*np.cos(A_-sa)
    g=np.arccos(np.clip(cosg,-1,1)); th=np.pi/2-E_
    idx=np.flatnonzero(m.ravel()); idx=idx[::max(1,len(idx)//20000)]
    Lv=np.log(L.ravel()[idx]); thv=th.ravel()[idx]; gv=g.ravel()[idx]
    def resid(p):
        return Lv-np.log(F(p,thv,gv)+1e-9)-np.mean(Lv-np.log(F(p,thv,gv)+1e-9))
    best=None
    for p0 in ([-1,-0.3,1,-2,0.3],[0.5,-0.5,5,-8,0.3],[-0.9,-0.1,0,-1,0]):
        try:
            s=least_squares(resid,p0,bounds=([-5,-5,-20,-30,-5],[5,5,40,0,5]),max_nfev=200)
            if best is None or s.cost<best.cost: best=s
        except Exception as e: pass
    rms=np.sqrt(2*best.cost/len(Lv)); base=np.std(Lv)
    # overcast CIE: L ~ (1+2 sin el)/3
    ov=np.log((1+2*np.sin(np.radians(el))[:,None]*np.ones((1,W))).ravel()[idx]/3+1e-9)
    ro=Lv-ov; ro_rms=np.std(ro)
    res.append((n[-18:],r['sun_el'],r['class'],round(base,2),round(rms,2),round(ro_rms,2),np.round(best.x,2).tolist()))
    print(res[-1],flush=True)
