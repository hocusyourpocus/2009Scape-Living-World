import hashlib, json, pathlib, subprocess, time
api = 'https://api.github.com/repos/hocusyourpocus/2009Scape-Living-World/releases/tags/lw-0.2.7-game-12.8'
expected = {"Living-World-0.2.7-Sources.zip":{"size":120965974,"sha256":"f53d15e23e94b2daa29e3f1917077dd1e54694c1e1786eade5066bfe8508bfa7"},"Living-World-Setup-0.2.7-x64.exe":{"size":46154752,"sha256":"64e452ca523148f739199de0079b1d715be2f86280411902702c11fdf789949c"},"SHA256SUMS.txt":{"size":422,"sha256":"a7a0413ab7a57357305cd61c26e013680abfe4634ce0696dbdc2c89c627c39d2"},"base.json":{"size":266,"sha256":"3b8e50a426210324ba02f3539a60fb46036f4cf263823e11e2d78e8eea4a59e4"},"base.sig":{"size":384,"sha256":"456c16e44e88b625f2219e6de014c84b3901e3581d6230dad09bef55438fd896"},"game.zip":{"size":121395144,"sha256":"a3052b28c8e89906ae13c9153f39c3f00c71af1e24d6671f741180876a68b777"}}
def download(url, filename):
    subprocess.run(['curl', '-fsSL', '--proto', '=https', '--proto-redir', '=https', '--retry', '3',
                    '--connect-timeout', '15', '--max-time','180', '--output',filename,url], check=True)
for i in range(8):
    try:
        download(api,'release.json')
        break
    except subprocess.CalledProcessError:
        if i==7: raise
        time.sleep(5)
data=json.loads(pathlib.Path('release.json').read_text(encoding='utf-8'))
if data['draft'] or data['prerelease'] or data['tag_name']!='lw-0.2.7-game-12.8' or len(data['assets'])!=6:
    raise RuntimeError('Incorrect public release')
for asset in data['assets']:
    name=asset['name']
    pin=expected.pop(name)
    url='https://github.com/hocusyourpocus/2009Scape-Living-World/releases/download/lw-0.2.7-game-12.8/'+name
    if asset['browser_download_url'].lower()!=url.lower(): raise RuntimeError('Unexpected asset URL')
    download(url,'public.bin')
    with open('public.bin','rb') as src:
        if hashlib.file_digest(src, 'sha256').hexdigest()!=pin['sha256']: raise RuntimeError(name)
    if pathlib.Path('public.bin').stat().st_size!=pin['size']: raise RuntimeError(name)
    print('Public SHA-256 verified',name,flush=True)
if expected: raise RuntimeError('Missing downloads')
