# Applied to the v10.2 World20.js script by the V10.3 build.
# change(old, new), s and json come from the calling script.
def _routes_fix21():
    # The bow stringer was standing behind the West Varrock bank counter.
    change('[[3180,3434,0],[3180,3433,0]]', '[[3182,3436,0],[3182,3433,0]]')

    # Move the complete connected loops as a unit, retaining road indices and links.
    key = 'var roads='
    start = s.index(key) + len(key)
    roads, end = json.JSONDecoder().raw_decode(s, start)
    assert len(roads) == 588
    for indices, town, dx, dy in [
        ([258, 259], 'Falador', 2, 0),
        ([297], 'Port Sarim', 3, 0),
        (range(346, 352), 'Seers Village', 1, 6)
    ]:
        for i in indices:
            name, x, y, u, v = roads[i]
            assert name == town
            roads[i] = [name, x+dx, y+dy, u+dx, v+dy]
    change(s[start:end], json.dumps(roads, separators=(',', ':')))

    # Move Mira's Rimmington route out of the Crafting Guild. Set the route at
    # initialization, before the same table is used by signs and events.
    anchor = 'stream6.close();blob6=null'
    newline = '\r\n' if '\r\n' in s else '\n'
    change(anchor, anchor + newline +
           'book6.routes.rimmington=[[2954,3209,0],[2955,3214,0],[2952,3210,0],[2954,3216,0],[2957,3214,0]]')

    # Use the same unobstructed tiles for initial placement and activity returns.
    change('duels:[3364+i%5,3275+floor(i/5)],trawl:[2670+i%5,3172+floor(i/5)]',
           'duels:[3364+i%7,3275+floor(i/7)],trawl:[2670+i%3,3172+floor(i/3)]')
    for prefix in ('v.b', ';b'):
        old = prefix + '.teleport(new L(3364+v.i%5,3275+floor(v.i/5),0))'
        change(old, old.replace('%5', '%7').replace('/5', '/7'))
    change('2670+v.i%5,3172+floor(v.i/5)', '2670+v.i%3,3172+floor(v.i/3)')

    # The All Fired Up beacons occupy two tiles on each axis. Start immediately
    # south of the live object origins, outside their footprints.
    change("['Temple',2947,3836,6,85]", "['Temple',2946,3835,6,85]")
    change("['Plateau',2965,3931,6,93]", "['Plateau',2964,3930,6,93]")
_routes_fix21()
del _routes_fix21

