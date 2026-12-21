import sys; sys.path.insert(0,'.')
import numpy as np, json
from scipy import ndimage as ndi
from mlib import prep,treemask,W_,names
out={}
for n in names:
    a,el,az=prep(n); L=a@W_; m,sel=treemask(L,el); A=a[sel]; e=el[sel]; Ls=L[sel]; deg=360/a.shape[1]
    o={}
    # profile vs elevation (median lum rel. to median at 45-52)
    prof={}
    for lo in (5,10,20,30,40,50): 
        r=(e>=lo)&(e<lo+5)&m.all(1)[:,None].repeat(m.shape[1],1) if False else (e>=lo)&(e<lo+5)
        px=A[r][m[r]]; 
        if len(px)>3000: prof[lo]=[round(float(v),3) for v in px.mean(0)]
    o['mean_rgb_by_5deg_el']=prof
    # spectral slope: rows 30-55 deg fully sky
    rows=np.where((e>30)&(e<55))[0]; LL=np.log2(np.maximum(Ls[rows],1e-5)); ok=m[rows].all(1)
    LL=LL[ok]; LL=LL-ndi.gaussian_filter1d(LL,8.0/deg,axis=1,mode='wrap')+0 if False else LL-LL.mean(1,keepdims=True)
    P=(np.abs(np.fft.rfft(LL,axis=1))**2).mean(0); k=np.arange(len(P))/360.
    s=(k>1/30)&(k<1/1.0); o['spectrum_slope_30_55el_horizontal(1/30..1/1 deg)']=round(float(np.polyfit(np.log(k[s]),np.log(P[s]),1)[0]),2); o['n_rows_spec']=int(ok.sum())
    # dark vs light cloud split on detrended log lum (el 15-60)
    LLf=np.log2(np.maximum(Ls,1e-5)); mk=m&(e[:,None]>15)
    base=ndi.gaussian_filter(np.where(m,LLf,np.nanmean(LLf[m])),[10/deg]*2,mode=('nearest','wrap'))
    d=(LLf-base)[mk]; q1,q3=np.percentile(d,[25,75]); lo=(LLf-base<=q1)&mk; hi=(LLf-base>=q3)&mk
    rl=A[lo].mean(0); rh=A[hi].mean(0)
    o['quartile_dark_vs_light']=dict(stops=round(float(np.log2((rh@W_)/(rl@W_))),2),dark_rgb=[round(float(v),3) for v in rl],light_rgb=[round(float(v),3) for v in rh],dark_b_over_r=round(float(rl[2]/rl[0]),2),light_b_over_r=round(float(rh[2]/rh[0]),2))
    # gap vs cloud by blueness (b/r), Otsu
    br=(A[...,2]/np.maximum(A[...,0],1e-4)); br_s=ndi.gaussian_filter(br,1.0/deg*0.5) 
    v=br_s[mk]; hist,edges=np.histogram(np.clip(v,0.3,3),200); c=(edges[:-1]+edges[1:])/2
    w0=np.cumsum(hist); w1=w0[-1]-w0; m0=np.cumsum(hist*c)/np.maximum(w0,1); m1=((hist*c).sum()-np.cumsum(hist*c))/np.maximum(w1,1); var=w0*w1*(m0-m1)**2; t=c[np.argmax(var)]
    blue=(br_s>t)&mk; grey=(br_s<=t)&mk
    o['otsu_b_over_r_threshold']=round(float(t),2); o['blue_fraction']=round(float(blue.sum()/mk.sum()),2)
    rb=A[blue].mean(0); rg=A[grey].mean(0)
    o['blue_vs_cloud']=dict(lum_ratio_blue_over_cloud=round(float((rb@W_)/(rg@W_)),2),blue_rgb=[round(float(x),3) for x in rb],cloud_rgb=[round(float(x),3) for x in rg],separation_strength=round(float(var.max()/ (w0[-1]**2) /v.var()),2))
    out[n]=o; print(n,json.dumps(o)[:1500])
json.dump(out,open('measure2.json','w'),indent=1)
