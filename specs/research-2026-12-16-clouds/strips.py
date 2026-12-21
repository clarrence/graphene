import numpy as np, glob, os
def elrow(n,h): return None
def save(a,name):
    a=(np.clip(a,0,1)*255).astype(np.uint8); open(name+'.ppm','wb').write(b'P6 %d %d 255\n'%(a.shape[1],a.shape[0])+a.tobytes())
for p in sorted(glob.glob('data/*.npy')):
    n=os.path.basename(p)[:-4]; a=np.load(p); H=a.shape[0]
    h=a.shape[1]; 
    # rows: el=90-(r0+2i+1)/h*180 ; r0=int(0) since el_hi=90 -> r0=0
    el=90-(2*np.arange(H)+1)/h*180
    m=(el>=0)&(el<=60); s=a[m]
    lum=s@[.229,.692,.079]; med=np.median(lum)
    t=s/(med*2.5); t=t/(1+t*0.35); t=np.clip(t,0,1)**(1/2.2)
    # downsample to 1800 wide
    W=a.shape[1]; k=max(1,W//1800)
    t=t[:t.shape[0]//k*k,:W//k*k].reshape(t.shape[0]//k,k,W//k,k,3).mean((1,3))
    save(t,'strips/'+n); print(n,t.shape,med)
