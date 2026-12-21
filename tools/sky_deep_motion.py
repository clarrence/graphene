import csv, numpy as np, cv2, datetime as dt
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
T="/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch/specs/sky-captures-2026-12-18.tsv"
rows=[r for r in csv.DictReader(open(T),delimiter='\t') if r['exif_first'].startswith('2026-12-18') or r['exif_first'].startswith('2026-12-17')]
rows.sort(key=lambda r:r['exif_first'])
H,W=1024,2048; N=256; R=45.0   # patch radius degrees
yy,xx=np.mgrid[-1:1:N*1j,-1:1:N*1j]; rr=np.hypot(xx,yy)
a2=(np.degrees(np.arctan2(yy,xx))%360); e2=90-rr*R
xs=(a2/360*W-.5).astype(np.float32); ys=((90-e2)/180*H-.5).astype(np.float32)
def patch(n):
    im=cv2.imread(P+n+".hdr",cv2.IMREAD_ANYCOLOR|cv2.IMREAD_ANYDEPTH)
    L=0.0722*im[...,0]+0.7152*im[...,1]+0.2126*im[...,2]   # BGR
    p=cv2.remap(np.log(np.maximum(L,1e-6)),xs,ys,cv2.INTER_LINEAR)
    p=p-cv2.GaussianBlur(p,(0,0),30)
    return (p*np.hanning(N)[None,:]*np.hanning(N)[:,None]*(rr<1)).astype(np.float32)
def t(r): return dt.datetime.strptime(r['exif_first'],'%Y-%m-%d %H:%M:%S')
dpx=2*R/N
prev=None
for r in rows:
    try: p=patch(r['name'])
    except Exception as e: continue
    if prev:
        (dx,dy),resp=cv2.phaseCorrelate(prev[1],p)
        mins=(t(r)-prev[2]).total_seconds()/60
        if 0<mins<20:
            print(prev[0][-12:],'->',r['name'][-12:],"gap %.1f min"%mins,"shift px(%.1f,%.1f)=%.1f deg"%(dx,dy,np.hypot(dx,dy)*dpx),"= %.2f deg/min"%(np.hypot(dx,dy)*dpx/mins),"resp %.2f"%resp, r['exif_first'][11:],"cloud",r['cloud_frac'],"sun",r['sun_el'])
    prev=(r['name'],p,t(r))
