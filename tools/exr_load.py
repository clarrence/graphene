import struct, numpy as np, sys, glob, os
D='/Volumes/WorkDrive-2TB/Dropbox/WORK/2026-GrapheneCouch/exr-skies/'
def hdr(path):
    f=open(path,'rb'); f.read(8); attrs={}
    while True:
        n=b''
        while (c:=f.read(1))!=b'\0': n+=c
        if not n: break
        t=b''
        while (c:=f.read(1))!=b'\0': t+=c
        s=struct.unpack('<i',f.read(4))[0]; attrs[n.decode()]=f.read(s)
    x0,y0,x1,y1=struct.unpack('<4i',attrs['dataWindow']); w,h=x1-x0+1,y1-y0+1
    offs=np.frombuffer(f.read(8*h),'<u8'); return f,w,h,offs,attrs
def band(path,el_lo=-5,el_hi=90,b=2):
    f,w,h,offs,a=hdr(path)
    r0=int((90-el_hi)/180*h); r1=int((90-el_lo)/180*h); r0-=r0%b; r1-=r1%b
    ws=w//b; out=np.zeros(((r1-r0)//b,ws,3),np.float32)
    for i,y in enumerate(range(r0,r1,b)):
        acc=0
        for k in range(b):
            f.seek(int(offs[y+k])+8); line=np.frombuffer(f.read(12*w),'<f4').reshape(3,w)[::-1].T
            acc=acc+line[:ws*b].reshape(ws,b,3).mean(1)
        out[i]=acc/b
    return out,w,h,r0
if __name__=='__main__':
    for p in sorted(glob.glob(D+'Top Field*.exr')):
        n=os.path.basename(p)[10:-4].replace(' ','_')
        o,w,h,r0=band(p); np.save('data/%s.npy'%n,o); print(n,w,h,o.shape,flush=True)
