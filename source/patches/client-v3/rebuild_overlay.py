"""Rebuild the overlay into a NEW directory from the exact original client. JDK 21 required."""
from pathlib import Path
import hashlib,json,os,shutil,subprocess,sys,zipfile
HERE=Path(__file__).resolve().parent
manifest=json.loads((HERE.parent/'manifest.json').read_text())
if len(sys.argv)!=2:raise SystemExit("Usage: python rebuild_overlay.py <folder containing original client.jar and plugins>")
game=Path(sys.argv[1]).resolve();jar=game/'client.jar';plugins=game/'plugins'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
if sha(jar)!=manifest['base_client_sha256']:raise SystemExit("Original client SHA-256 mismatch")
for name,info in manifest['plugins'].items():
    if sha(plugins/name)!=info['original']:raise SystemExit("Original plugin SHA-256 mismatch: "+name)
out=HERE/'rebuild-output'
if out.exists():raise SystemExit("rebuild-output already exists; rename it before rebuilding")
for path in ('classes','patcher','core','plugins'):(out/path).mkdir(parents=True,exist_ok=True)
def run(args):subprocess.run([str(x) for x in args],check=True)
flags=['--add-exports','java.base/jdk.internal.org.objectweb.asm=ALL-UNNAMED','--add-exports','java.base/jdk.internal.org.objectweb.asm.tree=ALL-UNNAMED']
javac=['java','-m','jdk.compiler/com.sun.tools.javac.Main']
run(javac+['-source','8','-target','8','-cp',jar,'-d',out/'classes',*sorted((HERE/'src').rglob('*.java'))])
run(javac+flags+['-d',out/'patcher',HERE/'OverlayPatcher.java'])
cp=os.pathsep.join(str(p) for p in [out/'patcher',out/'classes',jar,plugins])
run(['java',*flags,'-cp',cp,'OverlayPatcher',jar,plugins,out/'core',out/'plugins'])
for name in ('plugin','rt4','livingworld'):
    shutil.copytree(out/'classes'/name,out/'core'/name,dirs_exist_ok=True)
shutil.copytree(out/'classes/RememberMyLogin',out/'plugins/RememberMyLogin',dirs_exist_ok=True)
with zipfile.ZipFile(jar) as z:
    original=z.read('META-INF/MANIFEST.MF')
    assert original.count(b'Main-Class: rt4.client')==1
    meta=out/'core'/'META-INF/MANIFEST.MF'
    meta.parent.mkdir(parents=True,exist_ok=True)
    meta.write_bytes(original.replace(b'Main-Class: rt4.client',b'Main-Class: livingworld.ClientLauncher'))
diff=[]
for n,h in manifest['core'].items():
    if sha(out/'core'/n)!=h:diff.append(n)
for n,info in manifest['plugins'].items():
    if sha(out/'plugins'/n)!=info['patched']:diff.append(n)
print("Rebuilt overlay without modifying game files; output:",out)
if diff:print("Compiler/build version may differ; hashes differ for:",', '.join(diff),"Do not substitute without revalidation.")
else:print("All rebuilt class hashes match the released payload.")
