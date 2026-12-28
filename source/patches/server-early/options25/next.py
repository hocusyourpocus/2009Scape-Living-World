"""Keep a live visit when an owner's House Options rebuild changes regions."""
from pathlib import Path
from runpy import run_path
from hashlib import sha256

tools = run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod, Z, P, H, u = (tools[k] for k in ['Mod','Z','P','H','u'])
SHA='c011711282944418ba2353cab41b2db85a900d07a1802b028f0f80e5bb09c8ca'

def patch(entries):
    path=Z+'.class'
    raw=entries[path]
    if sha256(raw).hexdigest()!=SHA:
        raise ValueError("Unsupported HouseZone (expected 10.5)")
    # A real Player.tick clears original-loc outside an instance every
    # tenth tick, which can land in the middle of the teleport animation.
    # Keep this house reservation, but publish its return point upon arrival.
    m=Mod(entries[H+'.class'])
    qa,_,queue=m.codes['queueHome24']
    if len(queue)!=61 or queue[37:50].hex()!='2b12322ab40003b60033b60031':
        raise ValueError('Unrecognized queueHome24')
    p=qa+14+37
    m.mods.append((p,p+13,b'\x00'*13))
    entries[H+'.class']=m.emit()
    c=Mod(raw)
    at,_,b=c.codes['leave']
    # Leave the normal old-region release, item cleanup and expulsion in place.
    # In a rebuild, preEnter has already bound the owner to the new instance.
    # endReturn24 already honors an intact visit. Preserve the logout listener too.
    sig='(L'+P+';Z)V'
    active=b[44:51]                    # this.house.getHouseRegion()
    get_id=b[51:54]
    get_dest=b'\x2b'+b[27:33]         # player.properties.teleportLocation
    prev=b[162:166]                    # this.previousRegion
    # Retain the regular between-floor shortcut only if the old zone and
    # destination are part of the same loaded instance. Otherwise the
    # old basement and the upper region both need their release pulse.
    c.method('sameInstance25','()Z',[
        b[12:19],(0xc6,'no'), active,(0xc6,'no'),
        prev,active,get_id,(0xa0,'no'),'04ac','no:','03ac'],local=1)
    p=at+14+12
    c.mods.append((p,p+8,b'\x2a\xb7'+u(c.call(Z,'sameInstance25','()Z'))+b'\x00\x00\x00\x99'))
    # A rebuild can remove the last basement room. Never leave a discarded
    # region id attached to the new zone (it may be reused by another house).
    ent,_,enter=c.codes['enter']
    hl='content/global/skill/construction/HouseLocation'
    loc='core/game/world/map/Location'
    who='(L'+P+';)V'
    c.method('trackOwner25',who,[
        '2b13',c.string('poh_entry'),'b6',c.call(P,'getAttribute','(Ljava/lang/String;)Ljava/lang/Object;'),b[12:16],(0xa6,'regions'),
        '2b13',c.string('/save:original-loc'),b[12:16],'b6',c.call(H,'getLocation','()L'+hl+';'),
        'b6',c.call(hl,'getExitLocation','()L'+loc+';'),'b6',c.call(P,'setAttribute','(Ljava/lang/String;Ljava/lang/Object;)V'),
        'regions:',
        enter[37:44],(0xc6,'clear'), enter[47:61],'b1',
        'clear:','2a02',enter[58:61],'b1'],local=2)
    p=ent+14+37
    c.mods.append((p,p+24,b'\x2a\x2c\xb7'+u(c.call(Z,'trackOwner25',who))+b'\x00'*19))
    c.method('endVisit25',sig,[
        '1c',(0x9a,'end'),             # logout
        '2b13',c.string('poh_entry'),'b6',c.call(P,'getAttribute','(Ljava/lang/String;)Ljava/lang/Object;'),b[12:16],(0xa6,'end'),
        active,(0xc6,'end'),
        prev,active,get_id,(0x9f,'end'),
        get_dest,(0xc6,'moved'),
        get_dest,b[39:42],active,get_id,(0xa0,'end'),'b1',
        'moved:','2b',b[36:42],active,get_id,(0xa0,'end'),'b1',
        'end:','2a2b',b[192:195],'b1'],local=3)
    p=at+14+190
    c.mods.append((p,p+6,b'\x2a\x2d\x1c\xb7'+u(c.call(Z,'endVisit25',sig))))
    entries[path]=c.emit()

if __name__=='__main__':
    from zipfile import ZipFile, ZIP_DEFLATED
    with ZipFile('Trial/game/server.jar') as f:
        data={key:f.read(key) for key in f.namelist()}
    patch(data)
    Path('testHouseZone.class').write_bytes(data[Z+'.class'])
    with ZipFile('Trial/game/patched.jar','w',ZIP_DEFLATED,compresslevel=1) as f:
        for key,value in data.items():
            f.writestr(key,value)

