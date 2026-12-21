import numpy as np
from scipy.ndimage import map_coordinates, gaussian_filter
W,H=1920,1080
# ---------------------------------------------------------------- bake (once): octave value noise, wraps both ways
def lattice(gx,gy,rng): return rng.random((gy,gx)).astype(np.float32)
def vnoise(U,V,gx,gy,lat):
    # U,V in texel units of a 256x128 texture -> lattice coords; smoothstep interp, wrap
    x=U*gx/256.0; y=V*gy/128.0
    x0=np.floor(x).astype(int); y0=np.floor(y).astype(int); fx=x-x0; fy=y-y0
    fx=fx*fx*(3-2*fx); fy=fy*fy*(3-2*fy)
    x0%=gx; y0%=gy; x1=(x0+1)%gx; y1=(y0+1)%gy
    return (lat[y0,x0]*(1-fx)+lat[y0,x1]*fx)*(1-fy)+(lat[y1,x0]*(1-fx)+lat[y1,x1]*fx)*fy
def equalise(a):
    r=a.ravel().argsort().argsort().astype(np.float32)/(a.size-1); return r.reshape(a.shape)
def tex(octs,seed,warp=None,wamp=0.0,w=256,h=128,blur=0.0):
    rng=np.random.default_rng(seed)
    V,U=np.mgrid[0:h,0:w].astype(np.float32)
    if warp is not None:
        U=U+wamp*(warp-0.5)*2; V=V+wamp*0.5*(np.roll(warp,37,1)-0.5)*2
    s=np.zeros((h,w),np.float32); tot=0
    for gx,gy,a in octs:
        s+=a*vnoise(U,V,gx,gy,lattice(gx,gy,rng)); tot+=a
    if blur>0: s=gaussian_filter(s,blur,mode='wrap')      # kills bilinear facets when the texture is scaled up ~15x
    return equalise(s/tot)
def vn2(w,h,gx,gy,seed):
    V,U=np.mgrid[0:h,0:w].astype(np.float32); lat=lattice(gx,gy,np.random.default_rng(seed)); x=U*gx/w; y=V*gy/h
    x0=np.floor(x).astype(int);y0=np.floor(y).astype(int);fx=x-x0;fy=y-y0;fx=fx*fx*(3-2*fx);fy=fy*fy*(3-2*fy)
    x0%=gx;y0%=gy;x1=(x0+1)%gx;y1=(y0+1)%gy
    return (lat[y0,x0]*(1-fx)+lat[y0,x1]*fx)*(1-fy)+(lat[y1,x0]*(1-fx)+lat[y1,x1]*fx)*fy
def bake():
    D=tex([(4,2,1),(8,4,.5),(16,8,.2)],11)
    M=tex([(4,2,1),(8,4,.5),(16,8,.25),(32,16,.12)],23,blur=1.0)
    F=tex([(12,6,1),(24,12,.6),(48,24,.3)],37,blur=0.8)
    # R1: wide soft rain shafts (virga), 256 x 128, top row = cloud base (ragged per column), fades baked, wraps in x
    w,h=256,128
    sh=equalise(0.5*vn2(w,h,9,1,1)+0.3*vn2(w,h,23,2,2)+0.2*vn2(w,h,5,1,7))
    sh=np.clip((sh-0.22)/0.62,0,1); sh=sh*sh*(3-2*sh)
    rag=0.30*vn2(w,h,13,1,9)[0:1,:]                      # ragged cloud base, per column
    t=np.arange(h,dtype=np.float32)[:,None]/(h-1)-rag
    fade=np.clip(t/0.28,0,1)**1.4*np.clip(1-t,0,1)**1.0; fade=fade/fade.max()
    R1=(sh*fade); R1=R1/R1.max()
    # R2: fine streak tile 64 x 128, tiles both ways, vertical streaks
    R2=equalise(0.55*vn2(64,128,28,3,3)+0.45*vn2(64,128,14,2,4))
    return dict(D=D,M=M,F=F,R1=R1,R2=R2)
# ---------------------------------------------------------------- draw (what the Canvas would do per frame)
def smooth(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
def rows_map(Hh,sx,sy,stretch,vcomp,v0,fov=62.0):
    y=np.arange(Hh,dtype=np.float32); q=y/Hh   # 0 top, 1 horizon
    sxp=sx*(1+stretch*q**1.5); syp=sy*(1-vcomp*q)
    v=v0+np.cumsum(1.0/syp)
    return sxp,v
def layer(texm,Hh,sx,sy,stretch,vcomp,drift,v0,cover,soft,amax,dx=0,dy=0,yfade=None,aspect_tilt=0.0):
    sxp,v=rows_map(Hh,sx,sy,stretch,vcomp,v0)
    X=np.arange(W,dtype=np.float32)[None,:]-dx
    U=(X-960)/sxp[:,None]+128+drift/sx
    # tilt: shear horizontal by row (rain slant / band tilt)
    U=U+aspect_tilt*(np.arange(Hh,dtype=np.float32)[:,None])
    Vv=np.broadcast_to((v-dy/ sy)[:,None],U.shape)
    t=map_coordinates(texm,[Vv,U],order=1,mode='grid-wrap')
    th=1-cover
    a=np.clip((t-th)/soft+0.5,0,1)*amax
    if yfade is not None: a=a*yfade[:,None]
    return a.astype(np.float32)
def over(img,col,a): return img*(1-a[...,None])+np.asarray(col,np.float32)[None,None,:]*a[...,None]
def grad(Hh,top,hor,power=1.0,fov=62.0):
    q=(np.arange(Hh,dtype=np.float32)/Hh)**power
    return np.asarray(top,np.float32)[None,:]*(1-q[:,None])+np.asarray(hor,np.float32)[None,:]*q[:,None]
def disp(lin,E,sh=0.25):
    x=np.asarray(lin,np.float32)*E; return np.clip((x/(1+sh*x))**(1/2.2),0,1)
def save_png(img,name):
    a=(np.clip(img,0,1)*255+0.5).astype(np.uint8); open(name+'.ppm','wb').write(b'P6 %d %d 255\n'%(a.shape[1],a.shape[0])+a.tobytes())
