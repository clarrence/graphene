import sys; sys.path.insert(0,'.')
import numpy as np
from scipy import ndimage as ndi
from mlib import prep,W_
def eq(a): r=a.ravel().argsort().argsort().astype(np.float32)/(a.size-1); return r.reshape(a.shape)
def wblur(x,m,sig_px_y,sig_px_x):
    num=ndi.gaussian_filter(np.where(m,x,0),[sig_px_y,sig_px_x],mode=('nearest','wrap'))
    den=ndi.gaussian_filter(m.astype(np.float32),[sig_px_y,sig_px_x],mode=('nearest','wrap'))
    return num/np.maximum(den,1e-4),den
def extract(n,kind):
    a,el,az=prep(n); deg=360/a.shape[1]; L=a@W_
    # rows el -5..90 ; work on 5..50 (+margin)
    r=(el>=3)&(el<=52); A=a[r]; Y=L[r]; e=el[r]
    sky_blur,_=wblur(Y,np.ones_like(Y,bool),6/deg,6/deg)
    dark=Y<0.55*sky_blur
    # tree = dark components touching the bottom
    lab,nl=ndi.label(dark,structure=np.ones((3,3)),output=None)
    bottom=np.unique(lab[-6:]); bottom=bottom[bottom>0]
    tree=np.isin(lab,bottom)
    # also anything very dark & low (<12deg) relative to column
    tree=ndi.binary_dilation(tree,iterations=int(2.0/deg)+2)
    m=~tree
    Bk,den=wblur(Y,m,9/deg,24/deg); ratio=np.where(m,Y/np.maximum(Bk,1e-5),1.0)
    light=np.log2(np.maximum(ratio,1e-3)); light=np.where(m,light,0)
    # colour cue
    br=np.log(np.maximum(A[...,2],1e-4)/np.maximum(A[...,0],1e-4)); bb,_=wblur(br,m,9/deg,24/deg); cue=np.where(m,br-bb,0)
    # fill tree holes with blurred neighbours (normalised conv) then smooth
    def fill(x):
        f,d=wblur(x,m,3/deg,3/deg); f2,d2=wblur(x,m,10/deg,10/deg); return np.where(m,x,np.where(d>0.02,f,f2))
    light=fill(light); cue=fill(cue)
    keep=(e>=14)&(e<=50); light=light[keep]; cue=cue[keep]; m=m[keep]
    # to 256 x 96 by area average
    def small(x):
        H,W=x.shape; hh=H//96*96; ww=W//256*256
        x=x[:hh,:ww]; return x.reshape(96,hh//96,256,ww//256).mean((1,3))
    light=small(light); cue=small(cue)
    light=ndi.gaussian_filter(light,0.6,mode=('nearest','wrap')); cue=ndi.gaussian_filter(cue,0.6,mode=('nearest','wrap'))
    if kind=='bluegap': cov=-cue            # grey/pink = cloud, blue = gap
    elif kind=='dark': cov=-light           # darker than surroundings = thick cloud belly
    cov=eq(cov); lt=eq(light)
    # light only where it is cloud (for gap skies); keep as is for 'dark'
    if kind=='bluegap': lt=lt*np.clip((cov-0.35)/0.3,0,1)
    return cov,lt,m
if __name__=='__main__':
    for n,k,tag in [('08-50_15-12','bluegap','A'),('08-00_15-12','bluegap','B'),('15-49_16-12','dark','C'),('12-36_16-12','dark','D')]:
        c,l,m=extract(n,k); np.savez('ptex/%s.npz'%tag,cov=c,light=l)
        for nm,x in (('cov',c),('light',l)):
            u=(x*255+.5).astype(np.uint8); open('ptex/%s_%s.pgm'%(tag,nm),'wb').write(b'P5 256 96 255\n'+u.tobytes())
        print(tag,n,'tree frac',1-m.mean())
