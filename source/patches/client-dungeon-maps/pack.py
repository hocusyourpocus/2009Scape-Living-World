"""Copy a client JAR in order, replacing the map classes and adding the new files.
Arguments: BASE_JAR CLASS_FOLDER CHART_FILE_OR_EMPTY OUTPUT_JAR"""
import sys, zipfile
from pathlib import Path
base, classes, chart, out = sys.argv[1:5]
new = {"rt4/" + p.name: p.read_bytes() for p in sorted(Path(classes, "rt4").glob("*.class"))}
if chart:
    new["rt4/v4-dungeons.bin"] = Path(chart).read_bytes()
with zipfile.ZipFile(base) as src, zipfile.ZipFile(out, "x", zipfile.ZIP_DEFLATED, compresslevel=9) as dst:
    old = set(src.namelist())
    changed = []
    for e in src.infolist():
        data = src.read(e)
        if e.filename in new and new[e.filename] != data:
            data = new[e.filename]
            changed.append(e.filename)
        dst.writestr(e, data, compress_type=e.compress_type, compresslevel=9)
    for name in new:
        if name not in old:
            info = zipfile.ZipInfo(name, (2026, 12, 28, 0, 0, 0))
            info.external_attr = 0o600 << 16
            dst.writestr(info, new[name], compress_type=zipfile.ZIP_DEFLATED, compresslevel=9)
print("Changed:", ", ".join(changed), "| Added:", ", ".join(n for n in new if n not in old))
