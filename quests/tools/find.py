import sys, re, json, os
R = os.environ["W"] + "/ref/"; rx = re.compile(sys.argv[1], re.I); only = sys.argv[2] if len(sys.argv) > 2 else ""
N = int(os.environ.get("N", 40)); clean = lambda s: s.replace("null, ", "").replace(", null", "")
def rows(f): return (l.rstrip("\n").split("\t") for l in open(R + f, errors="replace"))
if only in ("", "items"):
    print("ITEMS"); n = 0
    for r in rows("itemx.tsv"):
        if len(r) > 1 and rx.search(r[1]):
            print(*[clean(x) for x in r if x.strip()]); n += 1
            if n >= N: break
if only in ("", "npcs"):
    print("NPCS"); n = 0
    sp = {e["npc_id"]: e["loc_data"] for e in json.load(open(os.environ["W"] + "/game/data/configs/npc_spawns.json"))}
    for r in rows("npcx.tsv"):
        if len(r) > 1 and rx.search(r[1]):
            print(*[clean(x) for x in r], sp.get(r[0], "")[:60]); n += 1
            if n >= N: break
if only in ("", "objs"):
    print("OBJS"); hit = {}
    for r in rows("obj.tsv"):
        if len(r) > 1 and rx.search(r[1]): hit[r[0]] = [r[1], clean(r[3]) if r[3] != "null" else "", clean(r[4]) if len(r) > 4 else "", []]
    # include the wrapper objects that turn into a matching one
    for r in rows("vb.tsv"):
        if r[0] == "o":
            kids = re.findall(r"-?\d+", r[3])
            m = [k for k in kids if k in hit]
            if m and r[1] not in hit: hit[r[1]] = ["(wrapper " + r[2] + ")", r[3], "", []]
    for r in rows("loc.tsv"):
        if r[0] in hit and len(hit[r[0]][3]) < 4: hit[r[0]][3].append("%s,%s,%s t%s" % tuple(r[1:5]))
    for k, v in list(hit.items())[:N]: print(k, v[0], v[1], v[2], "@", "; ".join(v[3]))
