import sys; sys.path.insert(0,'.')
import numpy as np
from scipy.ndimage import map_coordinates, gaussian_filter
W,H,HOR=1920,1080,400
def eq(a): r=a.ravel().argsort().argsort().astype(np.float32)/(a.size-1); return r.reshape(a.shape)
def loadtex(k):
    d=np.load('ptex/%s.npz'%k); cov=eq(gaussian_filter(d['cov'],(0.9,1.4),mode=('nearest','wrap'))); li=eq(gaussian_filter(d['light'],(0.9,1.3),mode=('nearest','wrap')))
    return dict(cov=cov.astype(np.float32),light=li.astype(np.float32))
TX={k:loadtex(k) for k in 'ACD'}
def hexc(h): return np.array([(h>>16)&255,(h>>8)&255,h&255],np.float32)/255
def mix(a,b,t): return a+(b-a)*t
def sm(a,b,x): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
NAVY=hexc(0x0A0D12)
def palette(kind):
    if kind=='day': return hexc(0x2456C8),hexc(0x6FA0E0),hexc(0xFFE9B8)
    u=0.4   # sun about 2 deg up: blend rows h=0 and h=5 of the launcher's table
    return mix(hexc(0x1B2A5C),hexc(0x2A4E9C),u),mix(hexc(0x8A4A7A),hexc(0xC88A8A),u),mix(hexc(0xFF7A3C),hexc(0xFFC27A),u)
GREY=(hexc(0x5E7A90),hexc(0x8FA3B0),hexc(0xB9C4C0))
def grad3(c0,c1,c2):
    y=np.arange(H,dtype=np.float32)
    t=y/HOR
    top=mix(c0[None],c1[None],sm(0,1,np.clip(t*2,0,1))[:,None]); lo=mix(c1[None],c2[None],sm(0,1,np.clip(t*2-1,0,1))[:,None])
    col=np.where((t<0.5)[:,None],top,lo)
    below=sm(HOR,H,y)[:,None]**0.8                       # darken toward navy at the bottom
    return mix(col,NAVY[None],below*0.92)
def clouds(L,tex,c,az0,drift,lightcol,shadecol,shade_amax=0.9,light_amax=0.8,light_th=0.5,yl=None,soft=None,ppd=11.0):
    y=np.arange(HOR,dtype=np.float32)[:,None]; x=np.arange(W,dtype=np.float32)[None,:]
    el=2+(HOR-y)/8.3
    v=np.clip((50-el)/48*95,0,95); u=((x-960)/ppd+az0+drift)/360*256
    V=np.broadcast_to(v,(HOR,W)); U=np.broadcast_to(u,(HOR,W))
    cov=map_coordinates(tex['cov'],[V,U],order=1,mode='grid-wrap'); li=map_coordinates(tex['light'],[V,U],order=1,mode='grid-wrap')
    soft=soft if soft else 0.22+0.30*c*c
    a=np.clip((cov-(1-c))/soft+0.5,0,1)*shade_amax
    haze=sm(HOR-140,HOR,y)  # clouds melt into the horizon haze
    a=a*(1-haze)
    R=L[:HOR]; R=mix(R,shadecol,a[...,None])
    al=np.clip((li-light_th)/(1-light_th),0,1)**1.3*light_amax*np.clip(c*1.6,0,1)
    if yl is not None: al=al*yl(y)
    R=mix(R,lightcol,al[...,None]); L=L.copy(); L[:HOR]=R
    return L
def veils(L,spec,col,y_top=140):
    # spec: list of (xc, width px, alpha, slant px per px)
    ys=np.arange(y_top,HOR,dtype=np.float32)[:,None]; x=np.arange(W,dtype=np.float32)[None,:]
    L=L.copy(); hv=ys.shape[0]
    t=(ys-y_top)/(HOR-y_top)
    prof_v=sm(0,0.35,t)*(1-sm(0.82,1.0,t))               # soft top, strongest mid-low, thinner into the haze
    for xc,w,al,sl in spec:
        dx=(x-(xc+sl*(ys-y_top)))/(w/2)
        a=np.exp(-dx*dx*1.2)*prof_v*al                            # broad gaussian veil, no edges
        L[y_top:y_top+hv]=mix(L[y_top:y_top+hv],col,a[...,None])
    return L
def streaks(L,n,seed,alpha,col):
    rng=np.random.default_rng(seed); L=L.copy()
    for i in range(n):
        x0=rng.uniform(0,W); y0=rng.uniform(190,HOR-30); ln=rng.uniform(22,55); sl=0.20
        for s in np.linspace(0,1,int(ln)*2):
            xx=x0+sl*ln*s; yy=y0+ln*s
            for dxx in (0,1):
                xi=int(xx)+dxx; yi=int(yy)
                if 0<=xi<W and 0<=yi<H:
                    w=alpha*(1-abs(xx-xi))*(0.5+0.5*np.sin(np.pi*s))
                    if w>0: L[yi,xi]=mix(L[yi,xi],col,min(w,alpha))
    return L
def finish(L,name):
    a=(np.clip(L,0,1)*255+0.5).astype(np.uint8); open('stills2/'+name+'.ppm','wb').write(b'P6 %d %d 255\n'%(W,H)+a.tobytes())
def sky(kind,cloud=0.0,wet=0.0):
    z,m,h=palette(kind); gz,gm,gh=GREY
    g=cloud*cloud*0.66
    if kind=='day':
        z,m,h=mix(z,gz,g),mix(m,gm,g),mix(h,gh,g)
    else:
        dz=hexc(0x2A2540); z,m,h=mix(z,dz,g*0.8),mix(m,mix(m,gm*0.6,0.5),g*0.8),mix(h,h*0.8,g*0.5)
    z,m,h=[mix(c,NAVY,wet) for c in (z,m,h)]
    return grad3(z,m,h)[:,None,:].repeat(W,1)
def scene(n):
    if n==1:
        L=sky('day',0.05); L=clouds(L,TX['A'],0.10,40,0,hexc(0xFFFFFF),hexc(0xDDE8F4),0.55,0.7,0.15); finish(L,'1_clear')
    if n==2:
        L=sky('day',0.4); L=clouds(L,TX['A'],0.40,40,0,hexc(0xFFF8E8),hexc(0x8FA3B8),0.85,1.0,0.15); finish(L,'2_broken40')
    if n==3:
        L=sky('day',0.92); L=clouds(L,TX['D'],0.92,250,0,hexc(0xEDF1F3),hexc(0x566878),0.62,0.40,0.35,soft=0.55); finish(L,'3_overcast90')
    if n==4:
        L=sky('day',0.92); L=clouds(L,TX['D'],0.92,250,0,hexc(0xEDF1F3),hexc(0x566878),0.55,0.32,0.35,soft=0.55)
        y=np.arange(H,dtype=np.float32)[:,None,None]; hz=hexc(0xC4CDCC)
        a=sm(40,HOR,y)*0.40*(1-sm(HOR,HOR+260,y)); L=mix(L,hz[None,None,:],a)           # pale even veil, lifts the horizon haze
        mean=L[:HOR].mean((0,1)); k=0.18*sm(0,HOR,y)*(1-sm(HOR,HOR+200,y)); L=mix(L,mean[None,None,:],k); finish(L,'4_drizzle')   # lowers contrast
    if n==5:
        L=sky('day',0.97,wet=0.20); L=clouds(L,TX['C'],0.97,160,0,hexc(0x8A9AA8),hexc(0x3A4856),0.60,0.30,0.45,soft=0.55)
        y=np.arange(H,dtype=np.float32)[:,None,None]
        base=sm(0,150,y)*(1-sm(190,330,y)); L=mix(L,hexc(0x10151C)[None,None,:],base*0.38)     # darker cloud base
        spec=[(200,190,0.55,0.14),(520,95,0.45,0.12),(820,250,0.50,0.15),(1130,130,0.46,0.13),(1450,210,0.55,0.14),(1760,100,0.40,0.12)]
        hzc=hexc(0xB4BFC4); a=sm(230,HOR,y)*0.45*(1-sm(HOR-10,HOR,y)); L=mix(L,hzc[None,None,:],a)
        L=veils(L,spec,hexc(0x93A3B1),170)
        L=streaks(L,40,5,0.075,hexc(0xDCE6F0)); finish(L,'5_rain')
    if n==6:
        L=sky('dusk',0.45)
        yl=lambda y: 0.55+0.45*sm(HOR-250,HOR-20,y)
        L=clouds(L,TX['A'],0.45,200,0,hexc(0xFFA070),hexc(0x7A4C66),0.62,1.0,0.12,yl=yl,soft=0.45)
        y=np.arange(H,dtype=np.float32)[:,None]; x=np.arange(W,dtype=np.float32)[None,:]
        xs,ys=1380,HOR-8; r=np.sqrt(((x-xs)/1300.)**2+((y-ys)/260.)**2); a=np.clip(1-r,0,1)**1.4*0.75
        L=1-(1-L)*(1-hexc(0xFF8A55)[None,None,:]*a[...,None])
        far=sm(0,1900,np.abs(x-xs))*0.35*sm(0,HOR,y); L=L*(1-far[...,None]); finish(L,'6_sunset_broken')
if __name__=='__main__':
    for n in map(int,sys.argv[1:] or range(1,7)): scene(n)
