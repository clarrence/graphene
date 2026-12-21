import sys; sys.path.insert(0,'.')
import numpy as np,glob,os
from exr_load import hdr,D
def grab(path,lo=-3,hi=75,ws=1920):
    f,w,h,offs,a=hdr(path); b=max(1,w//ws); ww=w//b
    r0=int((90-hi)/180*h); r1=int((90-lo)/180*h); out=[]
    for y in range(r0,r1-b,b):
        acc=0
        for k in range(0,b,2 if b>2 else 1):
            f.seek(int(offs[y+k])+8); L=np.frombuffer(f.read(12*w),'<f4').reshape(3,w)[::-1].T
            acc=acc+np.nan_to_num(L[:ww*b]).reshape(ww,b,3).mean(1)
        out.append(acc/len(range(0,b,2 if b>2 else 1)))
    return np.array(out,np.float32),a.get('compression')
for p in sorted(glob.glob(D+'*.exr')):
    n=os.path.basename(p)[:-4]; k=n[:8] if 'Top' not in n else n[10:].replace(' ','_')
    if k in('1e863749','bfccebc3','cd2c89ac','e35e422e','19-55_16-12'): continue
    try: o,c=grab(p)
    except Exception as e: print(k,'ERR',e); continue
    np.save(k+'.npy',o); H=o.shape[0]
    sky=o[:int(H*.8)]; m=np.percentile(sky.mean(2),60); x=o*(0.42/m); x=x/(1+x)*1.35; x=np.clip(x,0,1)**(1/2.2)
    im=(x*255).astype(np.uint8); open(k+'.ppm','wb').write(b'P6 %d %d 255\n'%(im.shape[1],H)+im.tobytes()); print(k,o.shape,c,float(m),flush=True)
