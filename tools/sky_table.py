"""Prints the keyframe table for Skies.java from Laurie's stitched panoramas (pano2/). Run: python3 -I tools/sky_table.py [skip-name]
Per capture: sun height, cloud cover, five colours (45,30,20,12,6 deg up), cloud lit / grey, glow strength. Colours are brought to a
display brightness by T(zenith luminance) so the table is in the launcher's own light, not the HDR's."""
import sys, os, csv, json, numpy as np, cv2
P="/Volumes/OWC-SSD/claude dumping/sky-zips/pano2/"
T=os.path.join(os.path.dirname(os.path.abspath(__file__)),"..","specs","sky-captures-2026-12-18.tsv")
tsv={r['name']:r for r in csv.DictReader(open(T),delimiter='\t')}
H,W=1024,2048
el=90-180*(np.arange(H)+.5)/H
STOPS=[45,30,20,12,6]
def lum(c): return 0.2126*c[...,0]+0.7152*c[...,1]+0.0722*c[...,2]
def enc(c): c=np.clip(c,0,1); return np.where(c<=0.0031308,12.92*c,1.055*c**(1/2.4)-0.055)
# display target luma (sRGB 0..1) from log10 of zenith luminance
LOGZ=[-3,-1.7,0,1,2,3.3]; TGT=[0.10,0.21,0.32,0.48,0.60,0.74]
def keyframes():
    out=[]
    for n,r in tsv.items():
        f=P+n+".hdr"
        if not os.path.exists(f): continue
        sun=float(r['sun_el'])
        if sun<-9 or sun>16: continue
        im=cv2.imread(f,cv2.IMREAD_ANYCOLOR|cv2.IMREAD_ANYDEPTH)[:,:,::-1].astype(np.float32); L=lum(im)
        g=(im[...,1]>im[...,2]*1.08)&(im[...,1]>im[...,0]*1.12)
        rowp=np.percentile(L,85,axis=1)[:,None]
        mask=(L>=0.6*rowp)&(~g); mask[el<4]=False
        cols=[]
        for e in STOPS:
            b=abs(el-e)<=3; m=mask[b]; px=im[b][m]
            if len(px)>300 and float(r['cloud_frac'] or 1)<0.9:       # broken sky: the gaps' blue, the clouds are drawn on top
                bi=(px[:,2]-px[:,0])/(px[:,2]+px[:,0]+1e-9); px=px[bi>=np.percentile(bi,70)]
            cols.append(np.median(px,axis=0) if len(px)>300 or len(px)>60 else None)
        if cols[0] is None: continue
        for i in range(1,5):
            if cols[i] is None: cols[i]=cols[i-1]
        z=np.median(im[(el>60)][mask[el>60]],axis=0) if mask[el>60].sum()>300 else cols[0]
        lz=float(lum(z)); tgt=float(np.interp(np.log10(max(lz,1e-4)),LOGZ,TGT))
        C=np.array(cols); s0=0.2/float(np.mean(lum(C))); C=C*s0; luma=float(np.mean(enc(lum(C))))
        k=tgt/max(luma,1e-4)                       # scale in encoded space, then clip
        disp=np.clip(enc(C)*k,0,1)
        # cloud colours from the zenith cap
        cap=(el>25)&(el<60); mk=mask[cap]; pc=im[cap][mk]; lc=L[cap][mk]
        if len(pc)>2000:
            o=np.argsort(lc); lit=np.median(pc[o[int(.88*len(o)):]],axis=0)
            bi=(pc[:,2]-pc[:,0])/(pc[:,2]+pc[:,0]+1e-9); grey=pc[(bi<np.median(bi))&(lc<np.median(lc))]
            base=np.median(grey,axis=0) if len(grey)>200 else np.median(pc[o[:len(o)//2]],axis=0)
        else: lit=base=z
        cl=np.clip(enc(np.array([lit,base])*s0)*k,0,1)
        cf=float(r['cloud_frac']) if r['cloud_frac'] not in ('','nan') else 0.5
        out.append(dict(name=n,sun=sun,cloud=cf,cols=disp,cl=cl,lz=lz,k=k))
    return out
def hexs(c): return "0x%02X%02X%02X"%tuple(int(round(v*255)) for v in c)
if __name__=="__main__":
    kf=keyframes(); kf.sort(key=lambda d:d['sun'])
    for d in kf:
        print("        {%.1ff, %.2ff, %s},  // %s"%(d['sun'],d['cloud'],", ".join(hexs(c) for c in list(d['cols'])+list(d['cl'])),d['name'][-26:]))
    print(len(kf),"keyframes",file=sys.stderr)
