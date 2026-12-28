"""Adds the quest classes to a server.jar. usage: mk.py base.jar classes out.jar [tick-ms fast.jar]"""
import sys, zipfile, struct, os
base, cls, out = sys.argv[1:4]
new = {}
for d, _, fs in os.walk(cls):
    for f in fs:
        if f.endswith('.class'):
            p = os.path.join(d, f); new[os.path.relpath(p, cls).replace(os.sep, '/')] = open(p, 'rb').read()
W = 'core/worker/MajorUpdateWorker.class'
def write(dst, ms):
    with zipfile.ZipFile(base) as j, zipfile.ZipFile(dst, 'w', zipfile.ZIP_DEFLATED, compresslevel=1 if ms else 6) as z:
        for i in j.infolist():
            if i.filename in new or i.filename.startswith('local/quests/'): continue
            b = j.read(i)
            if ms and i.filename == W:
                old = b'\x11' + struct.pack('>H', 600) + b'\x85\x21\x1f\x65\x65\x09'
                assert b.count(old) == 1; b = b.replace(old, b'\x11' + struct.pack('>H', ms) + old[3:])
            z.writestr(i, b)
        for n in sorted(new): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), new[n], zipfile.ZIP_DEFLATED)
write(out, 0)
if len(sys.argv) > 5: write(sys.argv[5], int(sys.argv[4]))
