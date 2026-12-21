import sys; sys.path.insert(0,'.')
from cloudtech import *
T=bake(); np.savez('tex/textures.npz',**T)
for k,v in T.items():
    a=(v*255+.5).astype(np.uint8); open('tex/%s.pgm'%k,'wb').write(b'P5 %d %d 255\n'%(a.shape[1],a.shape[0])+a.tobytes())
print({k:v.shape for k,v in T.items()})
