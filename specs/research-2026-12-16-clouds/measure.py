import numpy as np, glob, os, json
from scipy import ndimage as ndi
names=['08-00_15-12','08-50_15-12','08-00_16-12','12-36_16-12','15-49_16-12']
W_=np.array([.229,.692,.079],np.float32)
def prep(n):
    a=np.load('data/%s.npy'%n); H,Wd,_=a.shape; h=Wd   # orig height == shape[1]
    el=90-(2*np.arange(H)+1)/h*180; az=-180+360*(np.arange(Wd)+.5)/Wd
    return a,el,az
def treemask(L,el):
    # sky mask: below treeline = False. L = luminance. Column-wise.
    sel=(el>=0)&(el<=60); Ls=L[sel]; e=el[sel]   # top (60) first
    m=np.ones_like(Ls,bool)
    ref=np.median(Ls[(e>18)&(e<22)],0)       # per column ref at ~20deg
    # scan from el 20 down: first row (going down) where lum < 0.62*ref => treeline
    rows=np.where((e<20))[0]
    dark=Ls[rows]<0.62*ref[None]
    # cumulative: once dark seen going downward, all below masked
    c=np.cumsum(dark,0)>0
    m[rows]=~c
    # also tall trees above 20: mask where dark relative to ref and connected - skip
    m=ndi.binary_erosion(m,iterations=3)  # margin
    # above 20deg: mask tall dark pixels (top of eucalyptus/pine) connected to treeline
    return m,sel
def acf_masked(d,m,axis,maxlag):
    # d,m 2D; cyclic for axis=1, not cyclic for axis=0 (zero-pad); returns lags,acf
    n=d.shape[axis]
    dd=np.where(m,d,0.); mm=m.astype(float)
    if axis==0: dd=dd.T; mm=mm.T
    N=dd.shape[1]; P=N if axis==1 else 2*N   # cyclic horizontally
    if axis==0: P=2*N
    F=np.fft.rfft(dd,P,axis=1); G=np.fft.rfft(mm,P,axis=1)
    num=np.fft.irfft(F*np.conj(F),P,axis=1).sum(0); den=np.fft.irfft(G*np.conj(G),P,axis=1).sum(0)
    ac=num[:maxlag]/np.maximum(den[:maxlag],1); return ac/ac[0]
def firstcross(ac,lvl):
    i=np.where(ac<lvl)[0]
    if len(i)==0: return np.nan
    i=i[0]; 
    if i==0: return 0
    return i-1+(ac[i-1]-lvl)/(ac[i-1]-ac[i])
if __name__!="__main__": raise SystemExit
res={}
bands=[(0,7.5),(7.5,15),(15,22.5),(22.5,30),(30,37.5),(37.5,45),(45,52.5),(52.5,60)]
for n in names:
    a,el,az=prep(n); H,Wd,_=a.shape; L=a@W_; deg=360/Wd
    m,sel=treemask(L,el); 
    A=a[sel]; Ls=L[sel]; e=el[sel]
    LL=np.log2(np.maximum(Ls,1e-5)); 
    out={'file':n,'tree_free_fraction_0_60':float(m.mean())}
    # sun/brightest location (blurred 5deg), sky only
    Lb=ndi.gaussian_filter(np.where(m,Ls,0),[5/deg,5/deg],mode=('nearest','wrap'))/np.maximum(ndi.gaussian_filter(m.astype(float),[5/deg,5/deg],mode=('nearest','wrap')),1e-3)
    Lb=np.where(ndi.gaussian_filter(m.astype(float),[5/deg]*2,mode=('nearest','wrap'))>0.5,Lb,0)
    iy,ix=np.unravel_index(np.argmax(Lb),Lb.shape); out['bright_peak']={'el':round(float(e[iy]),1),'az':round(float(az[ix]),1),'lum':round(float(Lb[iy,ix]),3)}
    # band stats
    bs=[]
    for lo,hi in bands:
        r=(e>=lo)&(e<hi); mm=m[r]
        px=A[r][mm]
        if len(px)<2000: bs.append(None); continue
        lum=px@W_; meanrgb=px.mean(0)
        # per band log lum p10,p50,p90 in stops relative to median
        p=np.percentile(np.log2(lum),[5,50,95])
        # chromaticity r,g,b share
        ch=meanrgb/meanrgb.sum()
        bs.append(dict(el=f'{lo}-{hi}',frac=round(float(mm.mean()),2),lum_mean=round(float(lum.mean()),3),lum_med=round(float(np.median(lum)),3),
          rgb=[round(float(v),3) for v in meanrgb],chroma=[round(float(v),3) for v in ch],b_over_r=round(float(meanrgb[2]/meanrgb[0]),2),
          spread_stops_p5_p95=round(float(p[2]-p[0]),2)))
    out['bands']=bs
    # detrended log lum: remove 12deg gaussian blur (mask-normalised)
    s=12/deg
    def mblur(x,sig): 
        num=ndi.gaussian_filter(np.where(m,x,0),[sig,sig],mode=('nearest','wrap')); den=ndi.gaussian_filter(m.astype(float),[sig,sig],mode=('nearest','wrap')); return num/np.maximum(den,1e-3)
    base=mblur(LL,s); d=np.where(m,LL-base,0)
    # per-band: contrast (std of d, stops), ACF horizontally in true deg and vertically
    hc=[];
    for lo,hi in bands:
        r=(e>=lo)&(e<hi); mm=m[r]
        if mm.mean()<0.3: hc.append(None); continue
        dd=d[r]; sd=float(dd[mm].std())
        acH=acf_masked(dd,mm,1,int(60/deg)); 
        # true angular: lag px * deg * cos(el_mid)
        cosm=np.cos(np.radians((lo+hi)/2))
        lagH=firstcross(acH,0.5)*deg*cosm; lagH_e=firstcross(acH,np.exp(-1))*deg*cosm
        # vertical: use band widened +-4deg
        r2=(e>=lo-4)&(e<hi+4); dd2=d[r2]; mm2=m[r2]
        acV=acf_masked(dd2,mm2,0,int(20/deg)); lagV=firstcross(acV,0.5)*deg; lagV_e=firstcross(acV,np.exp(-1))*deg
        hc.append(dict(el=f'{lo}-{hi}',contrast_std_stops=round(sd,3),acf_half_across_deg=round(float(lagH),2),acf_1e_across_deg=round(float(lagH_e),2),
                       acf_half_up_deg=round(float(lagV),2),acf_1e_up_deg=round(float(lagV_e),2),stretch_across_over_up=round(float(lagH/lagV),2) if lagV and lagV>0 else None))
    out['structure']=hc
    # edge sharpness: gradient of log2 lum (stops per degree) at 3 scales
    eg={}
    for sg in (0.25,0.5,1.0,2.0):
        sm=ndi.gaussian_filter(np.where(m,LL,np.nan_to_num(base)),[sg/deg]*2,mode=('nearest','wrap'))
        gy,gx=np.gradient(sm,deg); gx=gx/np.cos(np.radians(e))[:,None]  # per true degree
        gm=np.hypot(gx,gy); mk=ndi.binary_erosion(m,iterations=int(3*sg/deg)+3)
        eg[str(sg)]=dict(p50=round(float(np.percentile(gm[mk&(e[:,None]>10)],50)),3),p90=round(float(np.percentile(gm[mk&(e[:,None]>10)],90)),3),p99=round(float(np.percentile(gm[mk&(e[:,None]>10)],99)),3))
    out['edge_grad_stops_per_deg_el>10']=eg
    # spectral slope horizontal: power spectrum of detrended log-lum along azimuth, rows el 15-45
    r=(e>15)&(e<45); dd=d[r]; mm=m[r]; ok=mm.all(1)
    if ok.sum()>20:
        P=(np.abs(np.fft.rfft(dd[ok]-dd[ok].mean(1,keepdims=True),axis=1))**2).mean(0); k=np.arange(len(P))/360.   # cycles/deg
        sel2=(k>1/20)&(k<1/0.6); sl=np.polyfit(np.log(k[sel2]),np.log(P[sel2]),1)[0]; out['spectrum_slope_el15_45']=round(float(sl),2)
    # sun-side lighting: sign of azimuthal gradient vs sun direction (sun az = bright_peak az)
    saz=az[ix]; sm=ndi.gaussian_filter(np.where(m,LL,np.nan_to_num(base)),[1.0/deg]*2,mode=('nearest','wrap'))
    gy,gx=np.gradient(sm,deg); mk=ndi.binary_erosion(m,iterations=12)&(e[:,None]>8)
    dsun=((saz-az+180)%360-180)   # >0: sun to the +az side
    sgn=np.sign(dsun)[None,:]*np.ones_like(gx)
    gm=np.hypot(gx,gy); strong=mk&(gm>np.percentile(gm[mk],80))
    toward=(gx*sgn)[strong]; out['brighter_toward_sun_az_side']=dict(mean_signed_over_mean_abs=round(float(toward.mean()/np.abs(gx[strong]).mean()),3))
    # elevation: bright edge on lower side or upper? signed vertical gradient (gy>0 -> brighter toward larger row index = down)
    out['brighter_downward_fraction_strong_edges']=round(float((gy[strong]>0).mean()),3)
    # radial brightness profile from sun peak
    ang=np.degrees(np.arccos(np.clip(np.sin(np.radians(e))[:,None]*np.sin(np.radians(e[iy]))+np.cos(np.radians(e))[:,None]*np.cos(np.radians(e[iy]))*np.cos(np.radians(az-saz))[None,:],-1,1)))
    prof=[]
    for lo in range(0,90,15):
        k=(ang>=lo)&(ang<lo+15)&m
        prof.append(round(float(np.log2(np.mean(Ls[k]))),2) if k.sum()>3000 else None)
    out['log2_lum_vs_angle_from_brightest_by_15deg']=prof
    res[n]=out; print(n,'done',flush=True)
json.dump(res,open('measure.json','w'),indent=1)
