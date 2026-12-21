import sys, os, csv, glob, numpy as np, cv2
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
tsv={r['name']:r for r in csv.DictReader(open("/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/001-GrapheneCouch/specs/sky-captures-2026-12-18.tsv"),delimiter='\t')}
def load(n):
    im=cv2.imread(P+n+".hdr",cv2.IMREAD_ANYCOLOR|cv2.IMREAD_ANYDEPTH)
    return im[:,:,::-1].astype(np.float32)   # RGB linear
def lum(im): return 0.2126*im[...,0]+0.7152*im[...,1]+0.0722*im[...,2]
def srgb(c):
    c=np.clip(c,0,1); a=np.where(c<=0.0031308,12.92*c,1.055*c**(1/2.4)-0.055); return a
def hexof(rgb,scale):
    v=(srgb(np.array(rgb)*scale)*255+.5).astype(int); return "#%02X%02X%02X"%tuple(np.clip(v,0,255))
H=1024; W=2048
el=90-180*(np.arange(H)+.5)/H
az=360*(np.arange(W)+.5)/W
out=[]
ELS=[80,60,45,30,20,12,6,3]
for n,r in tsv.items():
    f=P+n+".hdr"
    if not os.path.exists(f): continue
    im=load(n); L=lum(im)
    # sky mask: not green-dominant, bright relative to row
    g=(im[...,1]>im[...,2]*1.08)&(im[...,1]>im[...,0]*1.12)
    rowp=np.percentile(L,85,axis=1)[:,None]
    night = float(np.percentile(L[:H//2],90))<0.02
    mask=(L>=0.6*rowp)&(~g) if not night else (L>0)
    mask[el<-2]=False
    # normaliser: exposure scale so that mean sky luminance 0.4 for display of hue
    zen=im[el>70][mask[el>70]]
    row={'name':n,'sun_el':r['sun_el'],'class':r['class']}
    # gradient: median RGB per elevation band
    prof=[]
    for e in ELS:
        b=(abs(el-e)<=3); m=mask[b]; px=im[b][m]
        if len(px)<200: prof.append((np.nan,)*4); continue
        med=np.median(px,axis=0); prof.append((*med,float(np.median(lum(px[None])))))
    prof=np.array(prof)
    zl=prof[0,3] if not np.isnan(prof[0,3]) else np.nanmax(prof[:,3])
    row['Lz']=zl
    sc=0.5/np.nanmedian(prof[:,3]) if np.nanmedian(prof[:,3])>0 else 1
    row['prof_hex']=" ".join(hexof(p[:3],sc) if not np.isnan(p[0]) else "-" for p in prof)
    row['L_rel']=" ".join("%.2f"%(p[3]/zl) if zl>0 and not np.isnan(p[3]) else "-" for p in prof)
    # saturation(blue-red)/(b+r)
    row['bi']=" ".join("%.2f"%((p[2]-p[0])/(p[2]+p[0]+1e-9)) if not np.isnan(p[0]) else "-" for p in prof)
    # sun: brightest 0.2% in elevation>0, centroid
    Lm=L.copy(); Lm[el<0]=0
    Lb=cv2.GaussianBlur(Lm,(0,0),6)
    yi,xi=np.unravel_index(np.argmax(Lb),Lb.shape)
    pk=Lb[yi,xi]; med=np.median(Lm[el>10]) if (el>10).any() else 1
    row['peak_over_med']=pk/(med+1e-9)
    sun_az=az[xi]; sun_el_img=el[yi]
    row['img_sun_az']=sun_az; row['img_sun_el']=sun_el_img
    # glow falloff: angular distance
    E,A=np.meshgrid(np.radians(el),np.radians(az),indexing='ij')
    se,sa=np.radians(sun_el_img),np.radians(sun_az)
    cosd=np.sin(E)*np.sin(se)+np.cos(E)*np.cos(se)*np.cos(A-sa)
    d=np.degrees(np.arccos(np.clip(cosd,-1,1)))
    ring=[]
    for lo,hi in [(0,3),(3,6),(6,12),(12,24),(24,48),(48,80),(80,120)]:
        m=(d>=lo)&(d<hi)&mask&(el[:,None]>0)
        ring.append(np.median(L[m]) if m.sum()>300 else np.nan)
    ring=np.array(ring); ref=ring[-1] if not np.isnan(ring[-1]) else np.nanmin(ring)
    row['glow_rel']=" ".join("%.1f"%(x/ref) if not np.isnan(x) and ref>0 else "-" for x in ring)
    # clouds: zenith region el 40..85, remove row median
    z=(el>40)&(el<85)
    Lz_=L[z]; lg=np.log(np.maximum(Lz_,1e-6))
    lg=lg-np.median(lg,axis=1,keepdims=True)
    mk=mask[z]
    row['cloud_logsd']=float(np.std(lg[mk])) if mk.sum()>1000 else np.nan
    row['cloud_p90_p10']=float(np.exp(np.percentile(lg[mk],90)-np.percentile(lg[mk],10))) if mk.sum()>1000 else np.nan
    # edge softness: gradient magnitude relative to contrast, at 1024 res (deg/px = 0.176)
    if mk.sum()>1000:
        sm=cv2.GaussianBlur(np.log(np.maximum(L,1e-6)),(0,0),1.0)[z]
        gx=cv2.Sobel(sm,cv2.CV_32F,1,0,ksize=3)/8; gy=cv2.Sobel(sm,cv2.CV_32F,0,1,ksize=3)/8
        gm=np.hypot(gx,gy)[mk]
        row['edge_p95_per_deg']=float(np.percentile(gm,95)/0.176)
        # power spectrum slope in zenith patch (azimuthal equidistant)
        N=256; yy,xx=np.mgrid[-1:1:N*1j,-1:1:N*1j]; rr=np.hypot(xx,yy)
        e2=90-rr*50; a2=(np.degrees(np.arctan2(yy,xx))%360)
        pm=rr<1
        xs=(a2/360*W-.5).astype(np.float32); ys=((90-e2)/180*H-.5).astype(np.float32)
        patch=cv2.remap(np.log(np.maximum(L,1e-6)),xs,ys,cv2.INTER_LINEAR)
        patch=patch-cv2.GaussianBlur(patch,(0,0),40)
        patch*=pm*np.hanning(N)[None,:]*np.hanning(N)[:,None]
        F=np.abs(np.fft.fftshift(np.fft.fft2(patch)))**2
        ky,kx=np.mgrid[-N//2:N//2,-N//2:N//2]; kr=np.hypot(kx,ky).astype(int)
        rad=np.bincount(kr.ravel(),F.ravel())/np.maximum(np.bincount(kr.ravel()),1)
        k=np.arange(4,60); s=np.polyfit(np.log(k),np.log(rad[k]+1e-12),1)[0]
        row['spec_slope']=float(s)
        # dominant scale: k at which power*k^2 peaks (cycles over 100 deg)
        row['peak_k']=int(k[np.argmax(rad[k]*k**2)])
    else: row['edge_p95_per_deg']=row['spec_slope']=np.nan; row['peak_k']=0
    # horizon haze: lum at 3-8 deg / 25-35, hue shift
    row['haze_L']=float(prof[6,3]/prof[3,3]) if prof[3,3]>0 else np.nan
    out.append(row); print(n,row['class'],round(zl,3),flush=True)
import json
json.dump(out,open("deep.json","w"),default=float)
