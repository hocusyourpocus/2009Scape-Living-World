"""Build an ordered replacement from the currently qualified V4 and 1.6 client.
Compile V4Map.java against that JAR with Java 11 to compiled/ first.
Inputs: original client JAR, output client JAR. This writes no cache material.
"""
from pathlib import Path
from hashlib import sha256
import json,sys,zipfile
root=Path(__file__).resolve().parent
base=Path(sys.argv[1]).resolve(strict=True)
output=Path(sys.argv[2]).resolve()
assert output!=base
def hash_file(path):
    return sha256(path.read_bytes()).hexdigest()
def inventory(j):
    return [(i.filename,sha256(j.read(i)).hexdigest()) for i in j.infolist()]
def catalog(rows):
    h=sha256()
    for name,digest in rows:
        h.update(name.encode()+b"\0"+bytes.fromhex(digest))
    return h.hexdigest()
with zipfile.ZipFile(base) as src:
    before=inventory(src)
    assert len(set(src.namelist()))==len(before)
    target="rt4/V4Map.class"
    assert target in src.namelist()
    for part in (root/"compiled/rt4").glob("V4Map$*.class"):
        assert part.read_bytes()==src.read("rt4/"+part.name)
    new=(root/"compiled"/target).read_bytes()
    assert new[:8]==bytes.fromhex("cafebabe00000037")
    with zipfile.ZipFile(output,"x",compression=zipfile.ZIP_DEFLATED,compresslevel=9) as dst:
        dst.comment=src.comment
        for e in src.infolist():
            data=src.read(e) if e.filename!=target else new
            dst.writestr(e,data,compress_type=e.compress_type,compresslevel=9)
with zipfile.ZipFile(output) as result:
    after=inventory(result)
    assert [n for n,_ in after]==[n for n,_ in before]
    changes=[r[0] for r,s in zip(before,after) if r!=s]
    assert changes==[target]
    assert result.testzip() is None
stats=dict(baseClient=hash_file(base),client=hash_file(output),orderedBaseCatalog=catalog(before),orderedClientCatalog=catalog(after),
           changedEntries=changes,unchangedEntries=len(after)-1,totalEntries=len(after),unchangedOrder=True,
           classSHA256=sha256(new).hexdigest(),sourceSHA256=hash_file(root/"V4Map.java"))
print(json.dumps(stats,indent=2))
(output.parent/"MapBuild.json").write_text(json.dumps(stats,indent=2)+"\n",encoding="utf-8")
