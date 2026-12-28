"""Check that any unmodified JAR entries retain the original local records."""
from pathlib import Path
import io, zipfile, sys, hashlib, json
root = Path(__file__).resolve().parent / ('Demo' if '--dummy' in sys.argv else '.')
cfg = json.loads((root/'build.json').read_text())
def records(ver, expected):
    binary=(root/'Source'/(ver+'.jar')).read_bytes()
    assert hashlib.sha256(binary).hexdigest().upper()==expected
    with zipfile.ZipFile(io.BytesIO(binary)) as reader:
        items = sorted(reader.infolist(), key=lambda e:e.header_offset)
        offsets = [i.header_offset for i in items]+[reader.start_dir]
        rows = {}
        for ix, member in enumerate(items):
            raw = memoryview(binary)[offsets[ix]:offsets[ix+1]]
            rows[member.filename]=(hashlib.sha256(reader.read(member)).digest(), hashlib.sha256(raw).digest())
        return rows
base=records('V10.7',cfg['sources']['V10.7'])
target=records('V10.8',cfg['hash'])
assert target.keys()>=base.keys()
same=0
for k,(content,original) in base.items():
    if content==target[k][0]:
        assert original==target[k][1], k
        same+=1
assert same+cfg['changes']['V10.7']==len(target)
print('Verified',same,'unmodified local JAR records byte-for-byte,',len(target)-len(base),'new and',len(base)-same,'changed.')

