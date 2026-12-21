# Procedural painted sky, Mac preview. Number for number what Skies.java will do (hash, value noise, fbm, domain warp).
import sys; sys.path.insert(0,'/private/tmp/claude-501/s/430778492874/scratchpad/p')
import numpy as np, cv2, paint
W,HH=1920,440; UP=440/8.3
U32=np.uint32
def hsh(ix,iy,s):
    n=(ix.astype(U32)*U32(374761393)+iy.astype(U32)*U32(668265263)+U32(s*1274126177 & 0xFFFFFFFF))
    n=(n^(n>>U32(13)))*U32(1274126177); n=n^(n>>U32(16))
    return (n&U32(0xFFFFFF)).astype(np.float32)/16777216.0
def vn(x,y,s):
    ix=np.floor(x); iy=np.floor(y); fx=x-ix; fy=y-iy
    fx=fx*fx*(3-2*fx); fy=fy*fy*(3-2*fy)
    ix=ix.astype(np.int64); iy=iy.astype(np.int64)
    a=hsh(ix,iy,s); b=hsh(ix+1,iy,s); c=hsh(ix,iy+1,s); d=hsh(ix+1,iy+1,s)
    return (a+(b-a)*fx)*(1-fy)+(c+(d-c)*fx)*fy
def fbm(x,y,oct,gain,s):
    t=0; a=1.0; n=0; f=1.0
    for o in range(oct):
        t=t+a*vn(x*f+o*17.3,y*f+o*9.1,s+o); n+=a; a*=gain; f*=2.03
    return t/n
def sm(x): x=np.clip(x,0,1); return x*x*(3-2*x)
def hsl(i,k):
    x=np.sin(i*127.1+k*311.7)*43758.5453; return x-np.floor(x)

CS=3                       # screen pixels to a cell
MARG=240                   # the cloud bitmap is wider than the screen by this each side, for drift
CW=(W+2*MARG)//CS; CH=(HH+CS-1)//CS
def clouds(h,cover,wet,lx=960.0,shift=0.0,tau=0.0,seed=7):
    """returns (CH,CW,4) float: rgb colour, alpha. window starts MARG px left of the screen."""
    Zc,Mc,Hc,Gc=paint.ramp(paint.KEYS,h); Zo,Mo,Ho,Go=paint.ramp(paint.OKEYS,h); Zr,Mr,Hr,Gr=paint.ramp(paint.RKEYS,h)
    k=sm((cover-0.35)/0.65)*0.85
    Z=Zc*(1-k)+Zo*k; M=Mc*(1-k)+Mo*k; H=Hc*(1-k)+Ho*k; G=Gc*(1-k)+Go*k
    Z=Z*(1-wet)+Zr*wet; M=M*(1-wet)+Mr*wet; H=H*(1-wet)+Hr*wet; G=G*(1-wet)+Gr*wet
    cov=float(np.clip(cover+wet*0.5,0,1))
    yy,xx=np.mgrid[0:CH,0:CW].astype(np.float32)
    px=xx*CS+CS/2-MARG+shift; az=px/11.0
    el=(HH-(yy*CS+CS/2))/8.3
    v=np.log((np.maximum(el,0)+7)/7)/np.log((UP+7)/7)
    # one pattern space: across in degrees, up in a perspective-squeezed scale
    P0=az/24.0+seed; P1=v*2.4
    ev=tau
    q0=fbm(P0*0.8+0.0+ev*0.9,P1*0.8+0.0,3,0.5,11); q1=fbm(P0*0.8+5.2,P1*0.8+1.3-ev*0.7,3,0.5,12)
    r0=fbm(P0+3.0*q0+1.7+ev*0.5,P1+3.0*q1+9.2,3,0.5,13); r1=fbm(P0+3.0*q0+8.3,P1+3.0*q1+2.8-ev*0.4,3,0.5,14)
    W_=1.35
    f=fbm(P0+W_*r0*2.0,P1+W_*r1*2.0,5,0.5,15)*0.75+fbm(P0*1.0+0.5*q0,P1*1.0+0.5*q1,4,0.5,16)*0.25
    f=cv2.GaussianBlur(f.astype(np.float32),(0,0),1.1)
    f=f+0.16*(fbm(P0*6.0+3.1,P1*6.0+7.7,2,0.5,17)-0.5)
    f=(f-f.mean())/(f.std()+1e-6)
    ce=min(1.0,cov*1.0)
    thr=float(np.percentile(f,100*(1-ce*0.97)))
    wide=0.75+0.6*ce
    a=sm((f-thr)/wide+0.5)
    a=a*(0.35+0.65*sm(ce/0.3))
    a=np.maximum(a,sm((cover-0.84)/0.14)*(0.86+0.14*sm((f+1.5)/3)))
    a=a*np.clip(0.5+el/9,0,1)
    # light: density falling toward the sun is the lit face
    sxp=(lx+MARG)/CS; syp=(HH-h*8.3)/CS
    vx=sxp-xx; vy=syp-yy; vl=np.sqrt(vx*vx+vy*vy)+1e-3; vx/=vl; vy/=vl
    fb=cv2.GaussianBlur(f.astype(np.float32),(0,0),1.2)
    mapx=(xx-vx*3.0).astype(np.float32); mapy=(yy-vy*3.0).astype(np.float32)
    fs=cv2.remap(fb,mapx,mapy,cv2.INTER_LINEAR,borderMode=cv2.BORDER_REPLICATE)
    lit=np.clip(0.62+(fb-fs)*0.75,0,1)
    dist=np.sqrt(((xx-sxp)*CS/11.0)**2+((yy-syp)*CS/8.3)**2)
    prox=np.exp(-dist/26)[...,None]
    shadow=(Z*0.5+M*0.5)*0.62+np.array([0.10,0.06,0.17],np.float32)
    shadow=shadow*(1-wet)+np.array([0.2,0.24,0.32],np.float32)*wet
    bright=np.array([1.0,0.97,0.9],np.float32)*(1-cov*0.12)
    litc=bright*(1-prox*0.6)+G*prox*0.85
    litc=litc*(1-wet)+np.array([0.46,0.52,0.6],np.float32)*wet
    reach=np.clip(1-(el-(10+4.5*(h+6)))/16,0,1)[...,None] if h<3 else np.ones((CH,CW,1),np.float32)
    # a low sun below the line lights the undersides of the low cloud with gold
    if h<3:
        gold=(np.clip(1-el/38,0,1)*float(np.clip((3-h)/5,0,1)))[...,None]
        litc=litc*(1-0.65*gold)+G*0.65*gold
    sh=shadow+(litc-shadow)*(0.5*cov)
    litc=sh+(litc-sh)*reach
    thick=sm((f-thr)/(wide*2.2)+0.0)[...,None]
    body=sh+(litc-sh)*lit[...,None]
    body=body+G*np.exp(-dist/16)[...,None]*0.4*(1-0.55*cover)*(1-thick)*(1-wet)   # light through the thin edges
    mist=(np.clip(1-el/16,0,1)**1.3)[...,None]
    body=body*(1-mist*0.62)+H*mist*0.62
    body=body*(1-0.34*cov*cov*sm((f+0.3)/2.2)[...,None]*(1-0.5*prox))
    out=np.dstack([body,(a*(0.97-0.1*wet))[...,None]])
    return out.astype(np.float32),dict(Z=Z,M=M,H=H,G=G,cov=cov,bright=bright,wet=wet)

def gradient(h,cover,wet,lx,tau,L):
    """the base sky with the sun glow and a Turner smog: warm luminous bands low down, moving slowly."""
    img=paint.render(h,cover,wet,lx=lx,clouds=False); paint.LAST
    g=cv2.resize(img,(W,HH),interpolation=cv2.INTER_CUBIC)
    yy,xx=np.mgrid[0:HH//4,0:W//4].astype(np.float32)
    el=(HH-(yy*4+2))/8.3; az=(xx*4)/11.0
    s=fbm(az/22.0+tau*0.6,(el/UP)*1.6+tau*0.2,3,0.5,31)
    s2=fbm(az/9.0-tau*0.4,(el/UP)*6.0,2,0.5,32)
    sg=np.clip((s-0.35)*2.2,0,1)*0.7+np.clip((s2-0.4)*2,0,1)*0.3
    band=np.clip(1-el/40,0,1)**1.2
    near=np.exp(-np.abs(az-(lx-0)/11.0)/30)
    warm=L['H']*0.45+L['G']*0.55
    a=(sg*band*(0.6+0.5*near)*(1-0.55*L['wet'])).astype(np.float32)[...,None]
    a=cv2.resize(a,(W,HH),interpolation=cv2.INTER_CUBIC)[...,None] if a.ndim==3 and a.shape[2]==1 and False else cv2.resize(a[...,0],(W,HH),interpolation=cv2.INTER_CUBIC)[...,None]
    g=g*(1-a)+warm*a
    return np.clip(g,0,1)

def up(cl): return np.clip(cv2.resize(cl,(CW*CS,CH*CS),interpolation=cv2.INTER_CUBIC)[:HH,MARG:MARG+W],0,1)
def scene(h,cover,wet,lx=960.0,shift=0.0,tau=0.0,pre=None,mix=None,hb=None):
    cl,L=clouds(h,cover,wet,lx,shift,tau)
    if hb is None: hb=h
    base=gradient(hb,cover,wet,lx,tau,L)
    big=up(cl)
    if pre is not None:
        o=pre; big=np.dstack([o[...,:3]*o[...,3:4]*(1-mix)+big[...,:3]*big[...,3:4]*mix, o[...,3:4]*(1-mix)+big[...,3:4]*mix]); big[...,:3]=big[...,:3]/np.maximum(big[...,3:4],1e-4)
    a=big[...,3:4]; rgb=big[...,:3]
    out=base*(1-a)+rgb*a
    yy,xx=np.mgrid[0:HH,0:W].astype(np.float32)
    sy=HH-hb*8.3; dd=np.hypot((xx-lx)/11.0,(yy-sy)/8.3)
    G=L['G']; wetf=wet
    Rg=24+14*float(np.clip((6-hb)/10,0,1))
    gl=np.exp(-(dd/Rg)**1.25)*(0.40+0.30*float(np.clip((8-hb)/12,0,1)))*(1-0.45*wetf)*(1-0.3*float(np.clip((cover-0.8)/0.2,0,1)))
    core=np.exp(-(dd/4.0)**1.6)*(0.55*(1-wetf*0.6))
    ga=np.clip(gl+core,0,0.92)[...,None]
    out=1-(1-out)*(1-G*ga*0.9)
    if wetf>0.3 and hb<9:
        slit=np.exp(-((yy-(HH-14))/16.0)**2)*np.exp(-((xx-lx)/520.0)**2)*wetf*float(np.clip((9-hb)/6,0,1))
        out=out+np.array([1.0,0.62,0.28],np.float32)*slit[...,None]*0.55
    if wet>0: out=out*(1-0.22*wet*(1-yy/HH)[...,None])
    # grain: soft dither so it reads as paint
    out=out+(np.random.RandomState(2).rand(HH,W,1).astype(np.float32)-0.5)/255*2.0
    c=np.clip(out,0,1); g=c.mean(axis=2,keepdims=True); c=np.clip(g+(c-g)*1.1,0,1)
    return c
def tile(lab,*a,**k):
    im=(scene(*a,**k)*255+.5).astype(np.uint8)[:,:,::-1].copy()
    cv2.putText(im,lab,(14,28),cv2.FONT_HERSHEY_SIMPLEX,0.8,(255,255,255),2,cv2.LINE_AA); return im
if __name__=="__main__":
    import time; t0=time.time()
    O="/Volumes/OWC-SSD/claude dumping/sky-zips/"
    T=[tile("noon  sun 12 deg  broken 45%",12,0.45,0),tile("low sun  4 deg  broken 55%",4,0.55,0),tile("dusk  -2 deg  broken 50%",-2,0.5,0),
       tile("overcast  8 deg  90%",8,0.9,0),tile("rain  4 deg  100%",4,1.0,1.0)]
    cv2.imwrite(O+"procedural-sky-sheet-2026-12-19.jpg",np.vstack(T),[cv2.IMWRITE_JPEG_QUALITY,92]); print("secs",time.time()-t0)
