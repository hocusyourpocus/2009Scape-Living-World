"""V10.3/V10.4 server map travel corrections. Builder imports patch(entries)."""
import hashlib,struct
TARGET='content/global/skill/runecrafting/MysteriousRuin.class'
BASE='6F7318FFAB7B144935A08BE66A6723E90839DAA8724B6F0BDD34BAD321EC92C9'

def _coord(x,y):
    return struct.pack('>BHBHBB',0x11,x,0x11,y,0x03,0xb8)

TUNNELS='content/region/wilderness/handlers/ChaosTunnelZone.class'
TUNNEL_SHA='09D111BB1FD448C24468859F20FD3F0603C25B633558DCA446C620B1FC5A181F'

def _tunnels(data):
    if hashlib.sha256(data).hexdigest().upper()!=TUNNEL_SHA:
        raise ValueError('Unsupported ChaosTunnelZone class')
    # configure() is straight-line code. Append a regular addLink call
    # before the final return. Keep all existing links and special cases.
    def link(x,y,a,b):
        return b'\x2a'+b''.join(b'\x11'+struct.pack('>H',v) for v in (x,y,a,b))+b'\xb6\x00\x1d'
    start=7392
    attribute,stack,locals_,length=struct.unpack_from('>IHHI',data,start-4)
    if attribute!=1390 or length!=1080 or stack<5: raise ValueError('Unexpected configure method')
    end=start+8+length-1
    if data[end-16:end+3]!=link(3222,5488,3218,5497)+b'\xb1\x00\x00':
        raise ValueError('Unexpected configure ending or handlers')
    row=link(3250,5448,3254,5451)
    patched=bytearray(data[:end]+row+data[end:])
    struct.pack_into('>I',patched,start-4,attribute+len(row))
    struct.pack_into('>I',patched,start+4,length+len(row))
    return bytes(patched)

def patch(entries):
    entries[TUNNELS]=_tunnels(entries[TUNNELS])
    b=entries[TARGET]
    if hashlib.sha256(b).hexdigest().upper()!=BASE:
        raise ValueError('Unsupported MysteriousRuin class')
    old=_coord(3059,3590)
    new=_coord(3059,3589)
    # CHAOS <clinit>: 450..457 pushes x, y, z and calls Location.create.
    # Base is used for the altar exit. The altar interior stays unchanged.
    if b.count(old)!=1 or b.count(new)!=0:
        raise ValueError('Unexpected Chaos ruin coordinates')
    entries[TARGET]=b.replace(old,new)
    if sum(x!=y for x,y in zip(b,entries[TARGET]))!=1:
        raise ValueError('Unexpected patch size')

if __name__=='__main__':
    from pathlib import Path
    import zipfile
    here=Path(__file__).resolve().parent
    assert here.name=='portals24'
    src=here/'Lab/game/server.jar'
    jar=src.with_name('portal-test.jar')
    with zipfile.ZipFile(src) as z:
        edits={TARGET:z.read(TARGET),TUNNELS:z.read(TUNNELS)}
        patch(edits)
        with zipfile.ZipFile(jar,'w') as out:
            for e in z.infolist():
                out.writestr(e,edits[e.filename] if e.filename in edits else z.read(e))
    with zipfile.ZipFile(jar) as z:
        assert z.testzip() is None
        print('PORTAL_PATCH_READY',hashlib.sha256(z.read(TARGET)).hexdigest())

