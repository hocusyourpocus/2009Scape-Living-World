from pathlib import Path
def transform(s):
    start=s.index('// Host-only, instance-scoped dungeon')
    end=s.index(' function chest(p,o,op,owner,hm)',start)
    src=s[start:end]
    def swap(before,after):
        nonlocal src
        if src.count(before)!=1:
            raise ValueError('Dungeon integration failed: '+before)
        src=src.replace(before,after)
    swap(' function pull(p,o){',Path(__file__).with_name('hazards.js').read_text(encoding='ascii')+' function pull(p,o){')
    ready="  msg(p,'Dungeon challenge started. Use Challenge-mode again to finish.')"
    swap(ready,ready+"\n  monitorDungeon(p)")
    swap('current=RM.getObject(l)','current=RM.getObject(l.getZ(),l.getX(),l.getY(),o.getId())')
    swap('if(!current||current.getId()', 'if(!o.isActive()||!current||current.getId()')
    swap('   inside.push(guest)',"""    if(ix===2){
     var destination=h.getDungeonRegion().getBaseLocation().transform(a.getLocalX(),a.getLocalY(),0)
     if(!RM.isTeleportPermitted(destination)||(RM.getClippingFlag(destination)&0x12c0100)!==0){
      msg(p,'There is no safe landing under that tile.')
      continue
     }
    }
    inside.push(guest)""")
    swap('if(!region)return null','if(!region||region.getId()!==p.getLocation().getRegionId())return null')
    swap('if(!owner)return true','if(!owner||a.getRegionId()!==t.getRegionId())return true')
    swap('if(matchMode(owner)){','if(owner!==p&&matchMode(owner)){')
    return s[:start]+src+s[end:]

