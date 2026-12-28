# Local test-only marker, entirely outside actual patch
from patch import *
import zipfile
p=run_path('../house25/speech.py')
h,i=p['h'],p['i']
q=p['Pool']()
cl=q.cls(M)
base=q.cls('java/lang/Object')
data=b'\x2a\x13'+q.string('clicked')+b'\x13'+q.string('yes')+b'\xb6'+q.call(P,'setAttribute','(Ljava/lang/String;Ljava/lang/Object;)V')+b'\xb1'
code=h(3)+h(1)+i(len(data))+data+h(0)+h(0)
method=h(9)+q.utf('open')+q.utf(V)+h(1)+q.utf('Code')+i(len(code))+code
stub=b'\xca\xfe\xba\xbe'+h(0)+h(49)+q.serialize()+h(33)+cl+base+h(0)+h(0)+h(1)+method+h(0)
with zipfile.ZipFile('../zip27/Source/V10.8.jar') as a,zipfile.ZipFile('Lab/game/server.jar','w',compression=zipfile.ZIP_DEFLATED,compresslevel=1) as z:
 d={k+'.class':Path(k.rsplit('/',1)[-1]+'.class').read_bytes() for k in sha}
 patch(d)
 for k in a.namelist(): z.writestr(k,d[k] if k in d else a.read(k))
 pass
print('ok')

