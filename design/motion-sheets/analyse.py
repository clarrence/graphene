import json,sys,statistics as st,collections
R='/Volumes/WorkDrive-2TB/Dropbox/WORK/WaterMelon_Laurie/26051_Carina_TTGI_Laurie/RENDERS'
def load(n):
    o=json.load(open(n+'.frames.json')); return o['names'],o['frames']
def series(names,frames,nm,k):
    i=names.index(nm); return [ (f[i][k] if f[i] else None) for f in frames]
def med(x): x=[v for v in x if v is not None]; return st.median(x) if x else 0
def jumps(names,frames,body,unit,label):
    cy=series(names,frames,body,1); cx=series(names,frames,body,0); rot=series(names,frames,body,4); sx=series(names,frames,body,5); sy=series(names,frames,body,6)
    N=len(cy); out=[]
    # ground = local: a jump is a run where upward speed sustained; detect via peaks: local minima of cy (screen y up is smaller)
    t=1
    while t<N-2:
        # takeoff: cy starts decreasing by > unit*0.02/frame for 2 frames
        if cy[t+1]<cy[t]-unit*0.02 and cy[t+2]<cy[t+1]-unit*0.01:
            t0=t; p=t
            while p<N-1 and cy[p+1]<=cy[p]+0.01: p+=1
            peak=p; q=p
            while q<N-1 and cy[q+1]>=cy[q]-0.01 and (cy[q+1]-cy[q]>unit*0.004 or q-p<2): q+=1
            land=q; H=(cy[t0]-cy[peak])/unit
            if H>0.25:
                rise=peak-t0; fall=land-peak
                half_r=(cy[t0]-cy[t0+rise//2])/(cy[t0]-cy[peak]) if rise>1 else 0
                half_f=(cy[peak+fall//2]-cy[peak])/max(1e-6,(cy[land]-cy[peak])) if fall>1 else 0
                hang=sum(1 for u in range(t0,land+1) if cy[u]-cy[peak]<0.1*(cy[t0]-cy[peak]))
                # anticipation: within 14 frames before t0, min sy / median and max cy drop
                pre=range(max(0,t0-14),t0+1); ant_sy=min(sy[u] for u in pre)/max(1e-6,med(sy)); ant_dip=(max(cy[u] for u in pre)-cy[max(0,t0-14)])/unit
                post=range(land,min(N,land+12)); sq=min(sy[u] for u in post)/max(1e-6,med(sy)); st_x=max(sx[u] for u in post)/max(1e-6,med(sx))
                drop=(cy[land]-cy[t0])/unit
                out.append(f"  {label} f{t0}({t0/24:.1f}s): up {H:.2f} bodies, rise {rise}f ({rise/24*1000:.0f}ms) half@{half_r:.2f}, hang {hang}f, fall {fall}f ({fall/24*1000:.0f}ms) half@{half_f:.2f}, across {abs(cx[land]-cx[t0])/unit:.2f}, net drop {drop:+.2f}, turn {rot[land]-rot[t0]:+.0f}deg, pre-squash sy x{ant_sy:.2f} dip {ant_dip:.2f}, land sy x{sq:.2f} sx x{st_x:.2f}")
                t=land+1; continue
        t+=1
    return out
def blinks(names,frames,eye,label):
    h=series(names,frames,eye,3); w=series(names,frames,eye,2); r=med(h); ev=[]; t=0; N=len(h)
    while t<N:
        if h[t] is not None and h[t]<0.45*r:
            s=t
            while t<N and h[t] is not None and h[t]<0.45*r: t+=1
            ev.append((s,t-s))
        t+=1
    short=[d for s,d in ev if d<=8]; long=[(s,d) for s,d in ev if d>8]
    gaps=[ev[i+1][0]-ev[i][0] for i in range(len(ev)-1)]
    return f"  {label}: {len(ev)} closes; blink length median {med(short):.0f}f ({med(short)/24*1000:.0f}ms); gaps between {min(gaps) if gaps else 0}-{max(gaps) if gaps else 0}f (median {med(gaps)/24:.1f}s); long squints {[(s,d) for s,d in long][:8]}"
def sway(names,frames,body,a,b,label):
    rot=series(names,frames,body,4)[a:b]; cy=series(names,frames,body,1)[a:b]
    # zero crossings of detrended rot
    m=sum(rot)/len(rot); z=sum(1 for i in range(1,len(rot)) if (rot[i-1]-m)*(rot[i]-m)<0)
    return f"  {label} rest f{a}-{b}: turn range {max(rot)-min(rot):.1f}deg, about {z/2:.0f} swings in {(b-a)/24:.0f}s, bob {max(cy)-min(cy):.1f}px"
for n,bodies,unitname,rest in [
 ('Kids_01_Steps_v4',{'Triangle':'L-Eye'},'Step3',(520,940)),
 ('Kids_Masthead_v4',{'Triangle':'L-Eye','QC':'QC-L-Eye','Circle':'Circle-L-Eye','Square':'Square-L-Eye'},'Square-Slot',(500,1280)),
 ('Parents_Masthead_v5',{'Circle':'Circle-L-Eye','Square':'Square-L-Eye'},'Square_Slot',(480,1140)),
 ('Teachers_Masthead_v5',{'Triangle':'L-Eye','Circle':'Circle-L-Eye','Square ':'Square_L_Eye','QuarterCircle':'QC-L-Eye'},'Square_Shadow',(400,1080)),
 ('Logo_Horizontal_v3',{'Circle':'Circle-L-Eye'},'Circle',(0,1080))]:
    names,frames=load(n); print('==',n)
    for b,e in bodies.items():
        unit=med(series(names,frames,b,3)); 
        for l in jumps(names,frames,b,unit,b.strip()): print(l)
    for b,e in bodies.items(): print(blinks(names,frames,e,b.strip()+' eyes'))
    for b,e in bodies.items(): print(sway(names,frames,b,rest[0],rest[1],b.strip()))
