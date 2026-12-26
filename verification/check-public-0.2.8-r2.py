import hashlib, subprocess, json, pathlib, os, time
base="https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.8-r2-game-12.8/"
expected={"Living-World-Setup-0.2.8-r2-x64.exe":"4b23a1f06292521abbaa77bcddbf1617767671c7304f3a3b9f526fc1d001f50a","Living-World-0.2.8-r2-Sources.zip":"3945390ea5211585f42b1101097e2da2ac88313d1f6b59190e3b8c5491cd95d9","LivingWorldLauncher.jar":"89ed78c983271388480edaef000f4e7fb0f1be44f8b519ac15ce1fbef3609f55","launcher.json":"acbdce1e7d69b3c8479d667afdc3f6bd506c5e353e51fc9b422e8f2d803ad7c0","launcher.sig":"fb55c206ab407dddfc2bda7b0d4a2e43286b0d3e901574aa3502e197e2f5e7f4","game.zip":"a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777","base.json":"3b8e50a426210324ba02f3539a60fb46036f4cf263823e11e2d78e8eea4a59e4","base.sig":"456c16e44e88b625f2219e6de014c84b3901e3581d6230dad09bef55438fd896","SHA256SUMS.txt":"df9340aad3212a5725da3552710b7efbc08e4b96206d80a7c6f64d8adbab91b0"}
if any(pathlib.Path(name).exists() for name in expected):raise SystemExit("Use a fresh download directory")
for name,digest in expected.items():
    p=pathlib.Path(name)
    for attempt in range(6):
        r=subprocess.run(["curl","--disable","--silent","--show-error","--fail","--location","--max-time","180","--proto","=https","--proto-redir","=https","--output",str(p),base+name])
        if r.returncode==0:break
        time.sleep(8)
    if r.returncode or hashlib.sha256(p.read_bytes()).hexdigest()!=digest:
        raise RuntimeError("Public download failed verification: "+name)
    print("PASS anonymous download",name,digest,flush=True)
if len(expected)!=9:raise ValueError('Incomplete public release')
