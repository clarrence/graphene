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
