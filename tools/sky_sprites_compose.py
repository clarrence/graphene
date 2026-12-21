import sys; sys.path.insert(0,'/private/tmp/claude-501/s/430778492874/scratchpad/p')
import numpy as np, cv2, paint
SP=[np.load("/private/tmp/claude-501/s/430778492874/scratchpad/sp/spr%d.npy"%i) for i in range(8)]
W,Hh=1920,440
def hsh(i,k): 
    x=np.sin(i*127.1+k*311.7)*43758.5453; return x-np.floor(x)
def vis_cover(c,j): return float(smooth((c*1.1-0.1-0.08*j)/0.25))
def smooth(x): x=np.clip(x,0,1); return x*x*(3-2*x)
def place(canvas,spr,cx,cy,scale,alpha,colfn,sy=1.0):
    g=spr[...,0]; a=spr[...,3]
    h0,w0=g.shape
    nw,nh=max(2,int(w0*scale*(1.6 if sy!=1.0 else 1.0))),max(2,int(h0*scale*sy))
    gi=cv2.resize(g,(nw,nh),interpolation=cv2.INTER_AREA if scale<1 else cv2.INTER_CUBIC)
    ai=cv2.resize(a,(nw,nh),interpolation=cv2.INTER_AREA if scale<1 else cv2.INTER_CUBIC)
    x0=int(cx-nw/2); y0=int(cy-nh/2)
    xs=np.arange(nw)+x0
    for wrap in (0,):
        sx0=max(0,x0); sx1=min(W,x0+nw); sy0=max(0,y0); sy1=min(Hh,y0+nh)
        if sx1<=sx0 or sy1<=sy0: return
        g_=gi[sy0-y0:sy1-y0,sx0-x0:sx1-x0]; a_=ai[sy0-y0:sy1-y0,sx0-x0:sx1-x0]*alpha
        col=colfn(g_,sx0,sy0)
        reg=canvas[sy0:sy1,sx0:sx1]
        canvas[sy0:sy1,sx0:sx1]=reg*(1-a_[...,None])+col*a_[...,None]
VEIL=[cv2.GaussianBlur(np.dstack([x[...,0],x[...,0],x[...,0],x[...,3]]),(0,0),9)[...,[0,3]] for x in SP]
def soft(seed,w,h,sig=0):
    r=np.random.RandomState(seed).rand(h,w).astype(np.float32)
    return cv2.resize(r,(W,Hh),interpolation=cv2.INTER_CUBIC)
def scene(h,cover,wet,N=22,shift=0.0,lx=960.0):
    sky=paint.render(h,cover,wet,clouds=False); L=paint.LAST
    big=cv2.resize(sky,(W,Hh),interpolation=cv2.INTER_CUBIC)
    big=big+(np.random.RandomState(1).rand(Hh,W,1).astype(np.float32)-0.5)/255*1.5
    canvas=big.astype(np.float32).copy()
    cov=L['cov']; sunx=lx; suny=Hh-(h*8.3)
    bright=L['bright']; G=L['G']; Mc=L['M']; Zc=L['Z']; wetf0=L['wet']
    yy,xx=np.mgrid[0:Hh,0:W].astype(np.float32)
    dd=np.hypot((xx-sunx)/11.0,(yy-suny)/8.3)                 # degrees from the sun
    # a luminous ceiling: one pearl sheet, scumbled, warm toward the sun, when the sky is closed
    ceil=smooth((cover-0.78)/0.22)
    if ceil>0.01:
        n=soft(4,10,3)*0.6+soft(5,26,7)*0.4
        top=Zc*0.55+Mc*0.45; low=Mc*0.30+bright*0.55+G*0.15
        t=np.clip((yy/Hh)**1.2,0,1)[...,None]
        sheet=top+(low-top)*t
        sheet=sheet*(0.86+0.28*n[...,None])
        sheet=sheet+G*np.exp(-(dd/(30+10*(1-wetf0)))**1.2)[...,None]*(0.16*(1-0.6*wetf0))
        sheet=sheet*(1-0.28*wetf0)
        canvas=canvas*(1-ceil*0.92)+sheet*(ceil*0.92)
    # scumbled veils: the same cloud forms, huge and blurred, laid thin behind the sharp ones
    dim=1-0.55*float(np.clip(-h/3,0,1))
    nv=int(round(7*np.clip(cover*1.3,0,1)))
    for j in range(nv):
        vx=(j*3960.0/7+hsh(j,9)*400-shift)%3960.0
        if vx>1920+500: vx-=3960
        ve=6+30*hsh(j,10); vy=Hh-ve*8.3
        vd=np.hypot((vx-sunx)/11.0,(vy-suny)/8.3); vp=np.exp(-vd/30)
        vc=(bright*(1-vp)+G*vp)*(1-wetf0)+np.array([0.36,0.41,0.5],np.float32)*wetf0
        vc=vc*0.9+Mc*0.1
        if h<0: vc=vc*(1-0.5*float(np.clip(-h/3,0,1)))+(Zc*0.5+Mc*0.5)*0.5*float(np.clip(-h/3,0,1))
        sp2=np.dstack([VEIL[j%8][...,0],VEIL[j%8][...,0],VEIL[j%8][...,0],VEIL[j%8][...,1]])
        place(canvas,sp2,vx,vy,(2.2+1.3*hsh(j,11)),0.34*dim*vis_cover(cover,j),lambda g_,a,b,vc=vc:vc+0*g_[...,None],sy=0.55)
    items=[]
    for i in range(N):
        wx=(i+0.5*hsh(i,1))*3960.0/N-shift
        x=wx%3960.0; 
        e=3+43*hsh(i,2)**1.3
        t=hsh(i,3)
        items.append((e,i,x,t))
    items.sort()
    for e,i,x,t in items:
        if x>1920+300 and x-3960>-300: x-=3960
        vis=smooth((min(1,cover*1.12+wet*0.3)-t)/0.28)
        if vis<=0.01: continue
        k=i%8; spr=SP[k]
        if hsh(i,5)>0.5: spr=spr[:,::-1]
        sc=(0.5+0.5*np.clip((e-3)/36,0,1))*(0.85+0.3*hsh(i,6))
        cy=Hh-e*8.3-0.0
        d=np.hypot((x-sunx)/11.0,(cy-suny)/8.3)
        prox=np.exp(-d/28)
        reach=1.0 if h>=3 else float(np.clip(1-(e-(10+4.5*(h+6)))/16,0,1))
        contrast=1-0.62*cov
        bright=L['bright']; G=L['G']; shadow=(L['Z']*0.5+L['M']*0.5)*0.62+np.array([0.10,0.06,0.17],np.float32); wetf=L['wet']
        litc=bright*(1-prox*0.55)+G*prox*0.75
        if h<3:                                            # a sun just below the line gilds the low cloud
            gold=float(np.clip(1-e/38,0,1))*float(np.clip((3-h)/5,0,1))
            litc=litc*(1-0.65*gold)+G*0.65*gold
        litc=litc*(1-wetf)+np.array([0.46,0.52,0.6],np.float32)*wetf
        sh=shadow*(1-wetf)+np.array([0.2,0.24,0.32],np.float32)*wetf
        sh=sh+(litc-sh)*(0.5*cov)
        litc=sh+(litc-sh)*reach
        def colfn(g,sx,sy,litc=litc,sh=sh,contrast=contrast,prox=prox,G=G):
            gg=0.5+(g-0.5)*contrast
            gg=np.clip(gg,0,1)[...,None]**0.9
            col=sh+(litc-sh)*gg
            col=col+G*prox*0.35*(gg**2.5)               # light coming through the thin edges
            return col
        # soften low and far clouds into the haze
        ahaze=np.clip(0.55+e/10,0,1)
        place(canvas,spr,x,cy,sc,vis*ahaze*(0.97-0.1*wet),colfn)
        # wrap
        if x<300: place(canvas,spr,x+3960,cy,sc,vis*ahaze*(0.97-0.1*wet),colfn)
    # light dissolving the air round the sun (screen blend, so cloud edges melt into it)
    Rg=24+14*np.clip((6-h)/10,0,1)
    gl=np.exp(-(dd/Rg)**1.25)*(0.40+0.30*np.clip((8-h)/12,0,1))*(1-0.45*wetf0)*(1-0.4*ceil)
    core=np.exp(-(dd/4.0)**1.6)*(0.55*(1-wetf0*0.6))
    ga=np.clip(gl+core,0,0.92)[...,None]
    canvas=1-(1-canvas)*(1-G*ga*0.9)
    # storm drama: a slit of amber under the lid, at low sun
    if wetf0>0.3 and h<9:
        slit=np.exp(-((yy-(Hh-14))/16.0)**2)*np.exp(-((xx-sunx)/(520.0))**2)*wetf0*float(np.clip((9-h)/6,0,1))
        canvas=canvas+np.array([1.0,0.62,0.28],np.float32)*slit[...,None]*0.55
        canvas=canvas*(1-0.18*wetf0*(1-yy/Hh)[...,None])
    # grade a touch richer
    c=np.clip(canvas,0,1); g=c.mean(axis=2,keepdims=True); c=np.clip(g+(c-g)*1.12,0,1)
    return c
def tile(lab,h,cover,wet,**kw):
    im=(scene(h,cover,wet,**kw)*255+.5).astype(np.uint8)[:,:,::-1].copy()
    cv2.putText(im,lab,(14,28),cv2.FONT_HERSHEY_SIMPLEX,0.8,(255,255,255),2,cv2.LINE_AA); return im
if __name__=="__main__":
    O="/Volumes/OWC-SSD/claude dumping/sky-zips/"
    T=[tile("noon  sun 12 deg  broken 45%",12,0.45,0),tile("low sun  4 deg  broken 55%",4,0.55,0),tile("dusk  -2 deg  broken 50%",-2,0.5,0),
       tile("overcast  8 deg  100%",8,1.0,0),tile("rain  4 deg  100%",4,1.0,1.0)]
    cv2.imwrite("/private/tmp/claude-501/s/430778492874/scratchpad/sp/sheet_full.png",np.vstack(T))
    cv2.imwrite(O+"painterly-sprites-sheet-2026-12-19.jpg",np.vstack(T),[cv2.IMWRITE_JPEG_QUALITY,92])
