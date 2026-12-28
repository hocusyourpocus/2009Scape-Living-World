"""Narrow stale free-for-all and clay-match recovery to their own areas."""
def transform(s):
    def change(a,b,n=1):
        nonlocal s
        assert s.count(a)==n,(a,s.count(a))
        s=s.replace(a,b)
    # The saved prefix is used on write/read. Entity.removeAttribute takes the bare key.
    change("p.removeAttribute(saveKey)","p.removeAttribute('clanwars13')",2)
    change("if(here({base:base},p)||loc.getX()<2048&&loc.getY()<3000)p.getProperties().setTeleportLocation(back)",
           "if(!p.getProperties().getTeleportLocation()&&(here({base:base},p)||(field&&here({base:field},p))))p.getProperties().setTeleportLocation(back)")
    change("if(String(mark)==='Clay'&&l.getX()<2048&&l.getY()<3000)p.getProperties().setTeleportLocation(tile9(3134,3635))",
           "if(String(mark)==='Clay'&&field9&&l.getZ()===0&&l.getRegionId()===field9.center.getRegionId()&&!p.isTeleporting()&&!p.getProperties().getTeleportLocation())p.getProperties().setTeleportLocation(tile9(3134,3635))")
    change("if(String(mark)==='Fog'&&at6(p,[1661,5695,0],45))p.getProperties().setTeleportLocation(tile9(1717,5598))",
           "if(String(mark)==='Fog'&&at6(p,[1661,5695,0],45)&&!p.isTeleporting()&&!p.getProperties().getTeleportLocation())p.getProperties().setTeleportLocation(tile9(1717,5598))")
    # Older practice and escape callbacks still used tiles occupied by lobby scenery.
    change("back:[3270,3689,0]","back:[3271,3690,0]")
    change("new L(3270,3689,0)","new L(3271,3690,0)",2)
    change("new L(3272,3690,0)","new L(3271,3690,0)",3)
    change("new L(3270,3690,0)","new L(3271,3690,0)")
    return s

