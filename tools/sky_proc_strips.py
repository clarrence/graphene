import sys; sys.path.insert(0,'/private/tmp/claude-501/s/430778492874/scratchpad/pr')
import numpy as np, cv2, proc
O="/Volumes/OWC-SSD/claude dumping/sky-zips/"
def lab(im,t):
    im=im.copy(); cv2.putText(im,t,(10,26),cv2.FONT_HERSHEY_SIMPLEX,0.8,(255,255,255),2,cv2.LINE_AA); return im
# hour to hour: 15:00 sun 6 deg -> 16:00 sun 1 deg, cover .5 -> .6, lx moves; cloud layer crossfades, gradient glides
hA,hB=6.0,1.0; cA,cB=0.5,0.62; lA,lB=900.0,1050.0; sA,sB=0.0,60.0
preA=proc.up(proc.clouds(hA,cA,0,lA,sA,0.0)[0])
frames=[]
for u in (0,0.2,0.4,0.6,0.8,1.0):
    e=u*u*(3-2*u)
    h=hA+(hB-hA)*e; lx=lA+(lB-lA)*e; c=cA+(cB-cA)*e
    im=(proc.scene(hB,cB,0,lB,sB,0.0,pre=preA,mix=e,hb=h)*255+.5).astype(np.uint8)[:,:,::-1]
    frames.append(lab(cv2.resize(im,(960,220)),"hour change u=%.1f  sun %.1f deg"%(u,h)))
rows=[np.hstack(frames[i:i+2]) for i in range(0,6,2)]
cv2.imwrite(O+"procedural-hour-to-hour-strip-2026-12-19.jpg",np.vstack(rows),[cv2.IMWRITE_JPEG_QUALITY,90])
# evolving while open: same hour, tau steps (what the crossfade between renders shows)
fr=[]
for i,t in enumerate((0,0.15,0.3,0.45,0.6,0.75)):
    im=(proc.scene(4,0.55,0,960,0,t)*255+.5).astype(np.uint8)[:,:,::-1]
    fr.append(lab(cv2.resize(im,(960,220)),"evolving  step %d"%i))
rows=[np.hstack(fr[i:i+2]) for i in range(0,6,2)]
cv2.imwrite(O+"procedural-evolving-strip-2026-12-19.jpg",np.vstack(rows),[cv2.IMWRITE_JPEG_QUALITY,90])
