import numpy as np, cv2
PW,PH=320,74; UP=53.0
def hexrgb(h): return np.array([int(h[i:i+2],16) for i in (1,3,5)],np.float32)/255
# sun height -> zenith, mid, horizon, glow  (painted by hand; Turner: gold, rose, violet, a luminous mist; her measured skies for the bones)
KEYS=[(-9,"#070B24","#121A45","#2A2552","#5A2E5C"),
      (-5,"#141C52","#3E3478","#C4607E","#FF7A5C"),
      (-1,"#22328A","#7F5FA6","#FF9A5E","#FFB05A"),
      (2,"#2A58B2","#8FA2D8","#FFC48A","#FFD48C"),
      (6,"#3570C6","#86B0E2","#F8D9A8","#FFE2A8"),
      (12,"#3C7CD6","#8CBCEE","#F0E4C8","#FFEFC4"),
      (22,"#3A82DC","#82BEF0","#E6EEF0","#FFF4D8")]
# overcast (pearl) version: lit from within, warm near the sun, never flat grey
OKEYS=[(-9,"#0C1022","#161B34","#2A2840","#4A3550"),
       (-5,"#232A48","#4A4466","#A8808C","#E0907C"),
       (-1,"#4A5878","#8E86A0","#E0B8A0","#FFC090"),
       (2,"#6A7E9C","#A8B2C4","#E8D2BC","#FFDCA8"),
       (6,"#9AA0AE","#C2C6CE","#D9D6D2","#FFE8BE"),
       (12,"#A4AAB6","#CCD0D6","#DADAD6","#FFF0CC"),
       (22,"#AEB4BE","#D4D8DC","#DCDCDA","#FFF4DC")]
RKEYS=[(-9,"#080C18","#10162A","#222432","#3A3A4C"),
       (-1,"#2A3448","#4A566C","#8A8C98","#B0A098"),
       (6,"#48586E","#6C7C92","#A6AEB8","#C8C4BC"),
       (22,"#566A82","#7E92A6","#B4BEC8","#D8D4CC")]
def ramp(keys,h):
    hs=[k[0] for k in keys]; h=min(max(h,hs[0]),hs[-1])
    i=max(j for j in range(len(hs)-1) if hs[j]<=h) if h<hs[-1] else len(hs)-2
    u=(h-hs[i])/(hs[i+1]-hs[i]); u=u*u*(3-2*u)
    return [hexrgb(keys[i][k])*(1-u)+hexrgb(keys[i+1][k])*u for k in (1,2,3,4)]
def smooth(x): x=np.clip(x,0,1); return x*x*(3-2*x)
def noise(seed,gw,gh,w=PW,h=PH):
    g=np.random.RandomState(seed).rand(gh+3,gw+3).astype(np.float32)
    return cv2.resize(g,(int((gw+3)/gw*w),int((gh+3)/gh*h)),interpolation=cv2.INTER_CUBIC)[:h,:w]
def fbm(seed,gw,gh,oct=3,gain=0.5,w=PW,h=PH):
    t=0;a=1;n=0
    for o in range(oct):
        t=t+a*noise(seed+o*7,gw*2**o,gh*2**o,w,h); n+=a; a*=gain
    return t/n
LAST={}
def render(h,cover,wet,lx=960.0,shift=0.0,seed=3,clouds=True):
    # mix palettes: clear -> pearl -> slate. cover pushes toward pearl, wet toward slate
    Zc,Mc,Hc,Gc=ramp(KEYS,h); Zo,Mo,Ho,Go=ramp(OKEYS,h); Zr,Mr,Hr,Gr=ramp(RKEYS,h)
    k=smooth((cover-0.35)/0.65)*0.85
    Z=Zc*(1-k)+Zo*k; M=Mc*(1-k)+Mo*k; H=Hc*(1-k)+Ho*k; G=Gc*(1-k)+Go*k
    Z=Z*(1-wet)+Zr*wet; M=M*(1-wet)+Mr*wet; H=H*(1-wet)+Hr*wet; G=G*(1-wet)+Gr*wet
    yy,xx=np.mgrid[0:PH,0:PW].astype(np.float32)
    e=(PH-yy-0.5)/PH*UP; az=(xx*6-lx)/11.0           # degrees across from the sun
    # sky: a luminous column, horizon to zenith, curved so the haze is deep
    t=np.clip(e/UP,0,1)**0.62
    t3=t[...,None]
    low=np.clip(1-t*2.2,0,1)[...,None]**1.5
    sky=(Z*t3+M*(1-t3))*(1-low)+H*low
    # painted drift: slow broad warm/cool patches across the sky
    drift=(fbm(5,3,2,2,0.5)-0.5)[...,None]*0.16
    sky=sky*(1+drift)+ (G-sky)*0.0
    # sun glow: wide warm bloom and a tight one, the sun's own colour; stronger when clear and low
    dy=e-h; d=np.sqrt(az**2+dy**2)
    clear=1-0.55*cover
    low_sun=1-0.5*smooth(h/22)
    glow=(0.55*np.exp(-d/34)+0.5*np.exp(-d/9)+0.35*np.exp(-d/2.8))*clear*low_sun*(1-0.6*wet)
    glow=glow[...,None]
    sky=sky+(G-sky*0.5)*np.clip(glow,0,0.92)
    sky=sky*(1-0.18*warm)+G*0.18*warm*np.clip(1-e/UP*1.3,0,1)[...,None] if False else sky
    # cloud forms: big soft masses, painted not counted. Domain-warped, stretched along the sky.
    wx=(fbm(21,2,2,2,0.5)-0.5)*0.35; wy=(fbm(23,2,2,2,0.5)-0.5)*0.25
    u=(xx/PW+wx+shift/3960.0*6/PW*PW/6*0)  # shift handled by caller via np.roll
    n=fbm(seed,4,3,3,0.5)            # a few big lumps
    n2=fbm(seed+40,9,5,2,0.5)         # a little structure, never fine
    d_=n*0.78+n2*0.22
    # perspective: lumps flatten toward the horizon
    flat=np.clip(1.0-np.clip(e/UP,0,1)**0.7*0.0,0,1)
    cov=np.clip(cover+wet*0.5,0,1)
    thr=float(np.percentile(d_,100*(1-cov*0.96)))   # the density above which is cloud: always the share asked for
    wide=float(np.std(d_))*(1.05-0.5*cov)           # soft shoulder: grows slowly with cover, so it never pops
    alpha=smooth((d_-thr)/wide+0.5)
    alpha=alpha*(0.3+0.7*smooth(cov/0.35))                # a few clouds arrive thin and gather
    alpha=np.maximum(alpha,smooth((cover-0.82)/0.16))   # a grey day is one sheet, no holes
    alpha*=np.clip(0.6+e/9,0,1)        # thinner into the horizon haze
    if not clouds: alpha=alpha*0
    # light on the clouds: toward the sun lit and warm, away from it cool and violet; edges glow (silver lining)
    sx=int(np.sign(lx/6-xx.mean())) if False else 1
    blur=cv2.GaussianBlur(d_,(0,0),3.0)
    # direction to the sun in cell units
    sxc=lx/6; syc=(UP-h)/UP*PH
    gx=cv2.Sobel(blur,cv2.CV_32F,1,0,ksize=3)/8; gy=cv2.Sobel(blur,cv2.CV_32F,0,1,ksize=3)/8
    vx=sxc-xx; vy=syc-yy; vl=np.sqrt(vx*vx+vy*vy)+1e-3; vx/=vl; vy/=vl
    toward=-(gx*vx+gy*vy)*14          # density falls toward the sun = lit face
    lit=np.clip(0.5+toward,0,1)
    prox=np.exp(-d/26)[...,None]
    shadow=(Z*0.5+M*0.5)*0.62+np.array([0.10,0.06,0.17],np.float32)           # cool violet underside
    shadow=shadow*(1-wet)+np.array([0.2,0.24,0.32],np.float32)*wet
    bright=np.array([1.0,0.97,0.9],np.float32)*(1-cov*0.12)
    litc=bright*(1-prox*0.6)+G*prox*0.8
    litc=litc*(1-wet)+np.array([0.46,0.52,0.6],np.float32)*wet
    # a sun below the line lights only the undersides low down, higher the nearer it is to rising or setting
    reach=np.clip(1-(e-(10+4.5*(h+6)))/16,0,1) if h<3 else np.ones_like(e)
    reach=np.clip(reach,0,1)
    litc=shadow+(litc-shadow)*reach[...,None]
    # glow through the cloud
    thick=smooth((d_-thr)/(wide*2.2))[...,None]
    shadow=shadow+(litc-shadow)*(0.55*cov)                                       # under one grey sheet the sides differ little
    body=shadow+(litc-shadow)*lit[...,None]
    body=body*(1-0.5*cov*cov)+sky*(0.5*cov*cov)                              # a grey day keeps the light's gradient: dim high, luminous low
    var=((d_-d_.mean())/(d_.std()+1e-6))[...,None]
    body=body*(1+0.05*var*cov)
    body=body+G*np.exp(-d/16)[...,None]*0.45*clear*thick
    # horizon haze lies over the clouds too
    mist=(np.clip(1-e/9,0,1)**1.4)[...,None]
    body=body*(1-mist*0.55)+H*mist*0.55
    a=(alpha*(0.97-0.15*wet))[...,None]
    img=sky*(1-a)+body*a
    # soft high wisps, only when clear-ish: streaks
    wsp=fbm(seed+90,3,7,2,0.5)
    wa=smooth((wsp-0.62)/0.2)*0.22*(1-cov)*np.clip(e/UP*1.5,0,1)
    if not clouds: wa=wa*0
    LAST.update(Z=Z,M=M,H=H,G=G,cov=cov,clear=clear,wet=wet,shadow=shadow,bright=bright)
    img=img*(1-wa[...,None])+ (bright*0.9+G*0.1)*wa[...,None]
    # grade: richer and a touch contrasty, warm shadows (S-curve around mid)
    img=np.clip(img,0,1)
    g=img.mean(axis=2,keepdims=True)
    img=g+(img-g)*(1.18+0.12*(1-cov))
    img=np.clip(img,0,1)
    img=img*img*(3-2*img)*0.35+img*0.65
    return np.clip(img,0,1)
def show(img,scale=3): 
    im=(img*255+.5).astype(np.uint8)[:,:,::-1]
    return cv2.resize(im,(PW*scale,PH*scale),interpolation=cv2.INTER_CUBIC)
def sheet(items,cols,out,scale=3):
    tiles=[]
    for (lab,h,c,w) in items:
        im=show(render(h,c,w),scale).copy()
        cv2.putText(im,lab,(8,18),cv2.FONT_HERSHEY_SIMPLEX,0.55,(255,255,255),1,cv2.LINE_AA); tiles.append(im)
    while len(tiles)%cols: tiles.append(np.zeros_like(tiles[0]))
    rows=[np.hstack(tiles[i:i+cols]) for i in range(0,len(tiles),cols)]
    cv2.imwrite(out,np.vstack(rows))
if __name__=="__main__":
    sheet([("noon 12 deg  clear",12,0.1,0),("noon 12 deg  broken 50%",12,0.5,0),
           ("low sun 4 deg  clear",4,0.1,0),("low sun 4 deg  broken 50%",4,0.5,0),
           ("dusk -1 deg  broken",-1,0.4,0),("dusk -4 deg  50%",-4,0.5,0),
           ("overcast 12 deg",12,1.0,0),("overcast 3 deg",3,1.0,0),
           ("rain 8 deg",8,0.9,1.0),("rain 2 deg",2,0.9,1.0)],2,"p1.png")
