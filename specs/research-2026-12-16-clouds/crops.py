import sys; sys.path.insert(0,'.')
import numpy as np
from mlib import *
def save(a,name):
    a=(np.clip(a,0,1)*255).astype(np.uint8); open(name+'.ppm','wb').write(b'P6 %d %d 255\n'%(a.shape[1],a.shape[0])+a.tobytes())
for n,az0,boost in [('12-36_16-12',-60,3.0),('15-49_16-12',-90,3.0),('08-50_15-12',-140,1.0),('08-00_15-12',-180,1.0)]:
    a,el,az=prep(n); deg=360/a.shape[1]
    r=(el>=2)&(el<=58); x0=int((az0+180)/deg); w=int(100/deg)
    idx=np.arange(x0,x0+w)%a.shape[1]; c=a[r][:,idx]; lum=c@W_; med=np.median(lum)
    t=c/(med*2.2); 
    if boost>1: # local contrast stretch in log domain
        t=np.exp2((np.log2(np.maximum(t,1e-4))-np.log2(np.maximum(med/(med*2.2),1e-4)))*boost)*med/(med*2.2)
    t=t/(1+0.35*t); t=np.clip(t,0,1)**(1/2.2); save(t,'crops/%s'%n)
