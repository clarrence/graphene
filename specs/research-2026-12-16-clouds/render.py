import sys; sys.path.insert(0,'.')
from cloudtech import *
T=dict(np.load('tex/textures.npz'))
P={
 'day':   dict(top=(0.255,0.316,0.436),hor=(0.43,0.47,0.53),lit=(0.58,0.61,0.66),shade=(0.30,0.33,0.38),E=1.85,Ecloud=2.4),
 'over':  dict(top=(1.094,1.172,1.262),hor=(0.51,0.56,0.60),lit=(1.071,1.148,1.234),shade=(0.616,0.668,0.725),E=0.62),
 'rain':  dict(top=(0.55,0.63,0.76),hor=(0.254,0.292,0.361),lit=(0.568,0.647,0.781),shade=(0.299,0.345,0.429),E=0.80),
 'dusk':  dict(top=(0.30,0.27,0.37),hor=(0.366,0.302,0.325),lit=(0.48,0.46,0.58),shade=(0.195,0.165,0.207),glow=(1.0,0.42,0.28),E=0.95,Ecloud=1.35),
}
def hazefade(Hh,px=110): return smooth(Hh-px,Hh,np.arange(Hh,dtype=np.float32))
def veil(Hh,hv,sx,sy_tile,tex,tilt,amax,gamma=1.0,gain=1.0,yramp=None,scroll=0):
    y=np.arange(hv,dtype=np.float32)[:,None]; X=np.arange(W,dtype=np.float32)[None,:]
    U=(X-960)/sx+tex.shape[1]/2+tilt*y/sx
    Vv=np.broadcast_to(y/sy_tile+scroll,U.shape)
    r=map_coordinates(tex,[Vv,U],order=1,mode='grid-wrap')
    a=np.clip(r*gain,0,1)**gamma*amax
    if yramp is not None: a=a*yramp(y)
    return a
def render(name,c,pal,rain=0,horizon=540,sun=None,drift=(0,0,0),dark=0.0,save=True,G=None):
    p=P[pal]; Hh=horizon
    top,hor=[disp(p[k],p['E']) for k in ('top','hor')]; lit,shade=[disp(p[k],p.get('Ecloud',p['E'])) for k in ('lit','shade')]
    img=np.zeros((H,W,3),np.float32)
    L=grad(Hh,top,hor,power=0.9)[:,None,:].repeat(W,1).copy()
    q=np.arange(Hh,dtype=np.float32)/Hh
    sunny=pal in('day','dusk')
    if sun is not None and not sunny==False and 'glow' not in p:
        xs,ys=sun; Y,X=np.mgrid[0:Hh,0:W].astype(np.float32)
        r=np.sqrt(((X-xs)/900.)**2+((Y-ys)/700.)**2); a=np.clip(1-r,0,1)**2*0.30*(1-c)**2
        L=1-(1-L)*(1-np.array([1,.97,.9],np.float32)[None,None,:]*a[...,None])
    fD=smooth(0.25,0.85,c)
    fF=0.32*np.sin(np.pi*np.clip((c-0.05)/0.65,0,1))
    soft=0.22+0.40*c**2.0           # edge softness grows with cover (measured: overcast edges ~2x softer)
    d0,d1,d2=drift
    vw=np.ones(Hh,np.float32) if sunny else ((0.55+0.45*smooth(0.1,0.8,q)) if rain==2 else (0.28+0.72*smooth(0.15,0.85,q)))   # structure strongest low (measured)
    # strata: long dark streaks (aspect ~9), visible in overcast, rain
    if not sunny and c>0.5:
        L=over(L,shade,layer(T['D'],Hh,26,3.4,1.5,0.30,d0,40,0.45+0.5*fD,0.75,0.50,yfade=vw))
    # high veil (lit), light cirrus when clear
    if c<=0.5 or sunny:
        L=over(L,lit,layer(T['D'],Hh,22,4.5,1.3,0.30,d0,10,0.30+0.7*fD,0.55,0.30+0.35*fD,yfade=vw))
    # main cloud: shade copy displaced away from sun, then lit copy
    if c>0.02:
        shd=layer(T['M'],Hh,15,3.3,1.8,0.45,d1,20,min(1,c+0.05),soft,0.80 if sunny else 0.65,dx=-16 if sunny else 0,dy=10 if sunny else 5,yfade=vw)
        L=over(L,shade,shd)
        L=over(L,lit,layer(T['M'],Hh,15,3.3,1.8,0.45,d1,20,c*(0.92 if sunny else 0.78),soft*(1.0 if sunny else 1.15),0.92 if sunny else 0.60,yfade=vw))
    if fF>0.01:
        L=over(L,lit,layer(T['F'],Hh,7.0,2.4,1.6,0.45,d2,5,fF+0.12,0.5,0.55,yfade=vw))
    hf=hazefade(Hh)[:,None,None]*0.55; L=L*(1-hf)+hor[None,None,:]*hf
    if rain>0:
        y0=int(Hh*(0.30 if rain==1 else 0.18)); hv=Hh-y0+int(Hh*0.06)
        ramp=lambda y: smooth(0,0.25*hv,y)*(1-smooth(0.75*hv,hv,y))
        vcol=shade*0.85
        if rain==1:
            a1=veil(Hh,hv,10,hv/128.,T['R1'],0.04,0.30,gamma=0.5)
            a2=veil(Hh,hv,3.0,2.8,T['R2'],0.05,0.12,gamma=1.3,yramp=ramp)
        else:
            a1=veil(Hh,hv,7,hv/128.,T['R1'],0.22,0.60,gamma=0.85,gain=1.2)
            a2=veil(Hh,hv,3.4,4.2,T['R2'],0.24,0.24,gamma=1.1,gain=1.15,yramp=ramp)
        reg=L[y0:y0+hv]; n=reg.shape[0]
        for a in (a1,a2):
            a=a[:n]; reg=reg*(1-a[...,None])+vcol[None,None,:]*a[...,None]
        L[y0:y0+hv]=reg
        dk=(0.08 if rain==1 else 0.18)*smooth(0,0.8,q)[:,None,None]; L=L*(1-dk)
    if 'glow' in p and sun is not None:
        xs,ys=sun; g=np.asarray(p['glow'],np.float32); Y,X=np.mgrid[0:Hh,0:W].astype(np.float32)
        r=np.sqrt(((X-xs)/1700.)**2+((Y-ys)/560.)**2); a=np.clip(1-r,0,1)**1.25*1.0
        L=1-(1-L)*(1-g[None,None,:]*a[...,None])
        far=np.clip(1-np.abs(X-xs)/1900,0,1)*0.0+smooth(0,1900,np.abs(X-xs))  # darker away from sun (measured ~2 stops at horizon)
        L=L*(1-0.38*far[...,None]*(0.5+0.5*q[:,None,None]))
    if dark: L=L*(1-dark)
    img[:Hh]=L
    img[Hh:]=(hor*0.5)[None,None,:]
    img[Hh-1:Hh+1]=hor*0.75
    if save: save_png(img,'stills/'+name)
    return img
if __name__=='__main__':
    render('1_clear',0.05,'day',sun=(1450,210))
    render('2_broken40',0.40,'day',sun=(1450,210))
    render('3_overcast90',0.92,'over')
    render('4_drizzle',0.92,'over',rain=1,dark=0.05)
    render('5_rain',0.97,'rain',rain=2)
    render('6_sunset_broken',0.45,'dusk',sun=(1380,505))
