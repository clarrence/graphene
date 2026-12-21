import cv2,numpy as np,glob,os
def sm(x,a,b): t=np.clip((x-a)/(b-a),0,1); return t*t*(3-2*t)
SC=1/3.0
def load(set_,d):
    pre=sorted(glob.glob(set_+"/*-0000-2.jpg"))[0].rsplit("-0000",1)[0]
    im=cv2.imread("%s-%04d-2.jpg"%(pre,d)).astype(np.float32)/255
    im=im[:int(im.shape[0]*0.72)]
    im=cv2.resize(im,None,fx=SC,fy=SC,interpolation=cv2.INTER_AREA)
    return im
def cut(set_,d,box):                       # box = x0,y0,x1,y1 as fractions of the (trimmed) frame
    im=load(set_,d); H,W=im.shape[:2]
    B,G,R=im[...,0],im[...,1],im[...,2]
    r=R/(B+1e-3)
    lo,hi=np.percentile(r,10)+0.03,np.percentile(r,90)-0.03
    a=sm(r,lo,max(hi,lo+0.15)); a=sm(a,0.38,0.92); a=cv2.GaussianBlur(a,(0,0),0.8)
    L=cv2.GaussianBlur(0.2126*R+0.7152*G+0.0722*B,(0,0),1.2)
    x0,y0,x1,y1=[int(v) for v in (box[0]*W,box[1]*H,box[2]*W,box[3]*H)]
    a=a[y0:y1,x0:x1]; L=L[y0:y1,x0:x1]
    m=a>0.5
    mn=np.percentile(L[m],5); mx=np.percentile(L[m],97)
    sh=np.clip((L-mn)/(mx-mn+1e-3),0,1)
    # feather the crop edges, rounded, so nothing ends in a straight cut
    h,w=a.shape
    fy=np.minimum(np.arange(h),np.arange(h)[::-1]).astype(np.float32)[:,None]/(0.26*h)
    fx=np.minimum(np.arange(w),np.arange(w)[::-1]).astype(np.float32)[None,:]/(0.26*w)
    a=a*sm(fy,0,1)*sm(fx,0,1)
    # trim empty margins
    ys,xs=np.where(a>0.02)
    if len(ys)==0: return None
    a=a[ys.min():ys.max()+1,xs.min():xs.max()+1]; sh=sh[ys.min():ys.max()+1,xs.min():xs.max()+1]
    return a,sh
SPR=[("1797606152_1308",8,(0.12,0.12,0.98,0.98)),   # big cumulus mass
     ("1797606152_1308",10,(0.0,0.0,1.0,0.5)),       # high cumulus tufts
     ("1797606152_1308",10,(0.5,0.0,1.0,0.7)),       # a lone puff
     ("1797606152_1308",11,(0.35,0.0,1.0,0.7)),      # wisps of cumulus
     ("1797600018_1141_18-12",10,(0.0,0.5,1.0,1.0)),  # cirrus band
     ("1797600018_1141_18-12",11,(0.3,0.0,1.0,1.0)), # cirrus streak
     ("1797606440_1505",8,(0.35,0.0,1.0,0.55)),      # lit cumulus top
     ("1797606440_1505",10,(0.0,0.0,1.0,0.8))]       # stratocumulus band
if __name__=="__main__":
    out=[]
    for i,(s,d,b) in enumerate(SPR):
        r=cut(s,d,b)
        if r is None: continue
        a,sh=r; print(i,a.shape)
        rgba=np.dstack([sh,sh,sh,a]); np.save("/private/tmp/claude-501/s/430778492874/scratchpad/sp/spr%d.npy"%i,rgba)
        bg=np.zeros((a.shape[0],a.shape[1],3),np.float32); bg[...]=(0.55,0.35,0.15)
        comp=bg*(1-a[...,None])+sh[...,None]*a[...,None]
        out.append(cv2.resize((comp*255).astype(np.uint8),(300,int(300*a.shape[0]/a.shape[1]))))
    H=max(o.shape[0] for o in out); out=[cv2.copyMakeBorder(o,0,H-o.shape[0],0,0,cv2.BORDER_CONSTANT) for o in out]
    cv2.imwrite("/private/tmp/claude-501/s/430778492874/scratchpad/sp/sprites.png",np.vstack([np.hstack(out[:4]),np.hstack(out[4:])]))
