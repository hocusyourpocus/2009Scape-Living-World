#!/usr/bin/env python3
"""Install/verify/rollback a hash-pinned, minimal client-only patch. Python 3.8+."""
import argparse, hashlib, json, os, shutil, sys, tempfile, warnings, zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
MANIFEST=json.loads((HERE/'manifest.json').read_text(encoding='utf-8'))
BACKUP='.livingworld-client-v3-backup'
V2_BACKUP='.livingworld-client-v2-backup'
V1_BACKUP='.livingworld-client-v1-backup'
def sha(p):
    h=hashlib.sha256()
    with p.open('rb') as f:
        for b in iter(lambda:f.read(1024*1024),b''):h.update(b)
    return h.hexdigest()
def require(ok,msg):
    if not ok:raise RuntimeError(msg)
def locate(p):
    p=Path(p).expanduser().resolve()
    for q in (p,p/'game',p/'Game'/'game',p/'singleplayer'/'game'):
        if (q/'client.jar').is_file():return q
    raise RuntimeError('No client.jar found. Choose the folder containing client.jar (or its parent).')
def plugin_root(game):
    # Preserve the configured plugin folder; refuse absolute/outside-game custom paths.
    config=game/'config.json'
    try:
        if not config.exists(): return game/'plugins'
        cfg=json.loads(config.read_text(encoding='utf-8-sig'))
        name=cfg.get('pluginsFolder','plugins')
        require(isinstance(name,str) and name.strip(),'Invalid pluginsFolder in config.json.')
    except (ValueError,AttributeError) as e:raise RuntimeError('Repair config.json before running installer.') from e
    p=(game/name).resolve()
    require(p.is_relative_to(game) if hasattr(p,'is_relative_to') else os.path.commonpath([str(p),str(game)])==str(game),'Custom plugin folder is outside game; install refused.')
    require(p!=game,'Plugin folder must be a separate subdirectory.')
    return p
def safe_target(root,relative):
    p=root/relative
    require(not p.is_symlink() and p.resolve().parent==p.parent.resolve(),'Unexpected link: '+relative)
    require(os.path.commonpath([str(p.resolve()),str(root.resolve())])==str(root.resolve()),'Path escapes destination.')
    return p
def validate_payload():
    for n,digest in MANIFEST['core'].items():
        require(sha(HERE/'payload/core'/n)==digest,'Corrupt payload: '+n)
    for n,info in MANIFEST['plugins'].items():
        require(sha(HERE/'payload/plugins'/n)==info['patched'],'Corrupt plugin payload: '+n)
def verify_core(jar,patched):
    expected=MANIFEST['core'] if patched else MANIFEST['original_core']
    with zipfile.ZipFile(jar) as z:
        require(z.testzip() is None,'Client JAR CRC error.')
        counts={n:0 for n in expected}
        for zi in z.infolist():
            if zi.filename in counts:counts[zi.filename]+=1
        for n,digest in expected.items():
            require(counts[n]==1 and hashlib.sha256(z.read(n)).hexdigest()==digest,'Client class mismatch: '+n)
def atomic_copy(src,dst):
    fd,tmp=tempfile.mkstemp(prefix='.lwclient-',dir=dst.parent);os.close(fd)
    try:
        shutil.copy2(src,tmp);os.replace(tmp,dst)
    finally:
        if os.path.exists(tmp):os.unlink(tmp)
def verify_installed(game,plugins):
    verify_core(game/'client.jar',True)
    record_path=game/BACKUP/'record.json'
    required=set()
    if record_path.is_file():
        record=json.loads(record_path.read_text(encoding='utf-8'))
        required=set(record['plugins'])
        require(sha(game/'client.jar')==record['patched_jar_sha256'],'Installed JAR changed since installation.')
    for n,info in MANIFEST['plugins'].items():
        target=safe_target(plugins,n)
        if n in required:require(target.is_file(),'Installed plugin missing: '+n)
        if target.exists():require(sha(target)==info['patched'],'Plugin mismatch: '+n)
    print('Patched core and installed target plugins verified.')
def restore(game,backup,check_current=True):
    record=json.loads((backup/'record.json').read_text(encoding='utf-8'))
    require(record['base']==MANIFEST['base_client_sha256'],'Backup belongs to a different client.')
    require(sha(backup/'client.jar')==record['prior_jar_sha256'],'Backup client hash mismatch.')
    plugins=Path(record['plugin_root']).resolve()
    require(os.path.commonpath([str(game),str(plugins)])==str(game),'Backup plugin path outside game.')
    for n in record['plugins']:
        require(sha(backup/'plugins'/n)==record['prior_plugins'][n],'Backup plugin hash mismatch: '+n)
        if check_current:
            require(sha(safe_target(plugins,n))==MANIFEST['plugins'][n]['patched'],'Plugin changed since install; refusing rollback: '+n)
    if check_current:require(sha(game/'client.jar')==record['patched_jar_sha256'],'Client changed since install; refusing rollback.')
    for n in record['plugins']:atomic_copy(backup/'plugins'/n,safe_target(plugins,n))
    atomic_copy(backup/'client.jar',game/'client.jar')
    require(sha(game/'client.jar')==record['prior_jar_sha256'],'Restored JAR hash mismatch.')
    print('Previous client and previous modified plugin classes restored. Settings are not rolled back.')
def install(game):
    validate_payload()
    jar=game/'client.jar';plugins=plugin_root(game);backup=game/BACKUP
    require(not jar.is_symlink(),'Client JAR symlink refused.')
    if backup.exists():
        require((backup/'record.json').is_file(),'Incomplete backup exists; inspect before continuing.')
        record=json.loads((backup/'record.json').read_text(encoding='utf-8'))
        if sha(jar)==record.get('patched_jar_sha256'):
            verify_installed(game,plugins);print('Already installed. No changes made.');return
        raise RuntimeError('A backup exists. Run rollback or move the previous backup to a safe location first.')
    prior_sha=sha(jar)
    base_jar=jar
    previous=None
    previous_record=None
    if prior_sha!=MANIFEST['base_client_sha256']:
        # Only a verified previous installer and its backup chain are accepted.
        def read_previous(directory,key,expected_sha):
            backup_path=game/directory
            require((backup_path/'record.json').is_file(),'Previous backup record missing: '+directory)
            record=json.loads((backup_path/'record.json').read_text(encoding='utf-8'))
            manifest=MANIFEST[key]
            require(record['base']==MANIFEST['base_client_sha256'] and record['patched_jar_sha256']==expected_sha,'Previous installation does not match backup record.')
            require(Path(record['plugin_root']).resolve()==plugins,'Previous plugin folder differs from current config.')
            require(set(record['plugins'])<=set(manifest['plugins']),'Unknown patched plugin in previous record.')
            for n in record['plugins']:
                expected=record.get('prior_plugins',{}).get(n,manifest['plugins'][n]['original'])
                require(sha(backup_path/'plugins'/n)==expected,'Previous plugin backup mismatch: '+n)
            return backup_path,record,manifest
        def verify_previous(candidate,base,manifest):
            with zipfile.ZipFile(candidate) as prior,zipfile.ZipFile(base) as original:
                require(prior.testzip() is None,'Previous JAR CRC failure.')
                for n,digest in manifest['core'].items():
                    require(prior.namelist().count(n)==1 and hashlib.sha256(prior.read(n)).hexdigest()==digest,'Previous payload mismatch: '+n)
                require([(x.filename,x.CRC,x.file_size) for x in original.infolist() if x.filename not in manifest['core']]==[(x.filename,x.CRC,x.file_size) for x in prior.infolist() if x.filename not in manifest['core']],'Unrelated previous JAR entry changed.')
        found=None
        for directory,key in ((V2_BACKUP,'previous_v2'),(V1_BACKUP,'previous_v1')):
            record_path=game/directory/'record.json'
            if record_path.is_file():
                candidate=json.loads(record_path.read_text(encoding='utf-8'))
                if candidate.get('patched_jar_sha256')==prior_sha:
                    found=(directory,key);break
        require(found is not None,'Unsupported client.jar SHA-256; original, verified V1, or verified V2 required.')
        prior_backup,previous_record,previous=read_previous(*found,prior_sha)
        base_jar=prior_backup/'client.jar'
        require(sha(base_jar)==previous_record.get('prior_jar_sha256',MANIFEST['base_client_sha256']),'Previous backed-up JAR mismatch.')
        if sha(base_jar)!=MANIFEST['base_client_sha256']:
            require(found[0]==V2_BACKUP,'Invalid previous backup chain.')
            v1_backup,v1_record,v1_manifest=read_previous(V1_BACKUP,'previous_v1',sha(base_jar))
            original_jar=v1_backup/'client.jar'
            require(sha(original_jar)==MANIFEST['base_client_sha256'],'V1 base backup hash mismatch.')
            verify_previous(base_jar,original_jar,v1_manifest)
            base_jar=original_jar
        require(sha(base_jar)==MANIFEST['base_client_sha256'],'Pinned original backup hash mismatch.')
        verify_previous(jar,base_jar,previous)
        print('Verified previous version; preparing V3 from pinned original backup.')
    verify_core(base_jar,False)
    selected=[]
    prior_plugins={}
    for n,info in MANIFEST['plugins'].items():
        target=safe_target(plugins,n)
        prior_target=previous['plugins'][n]['patched'] if previous_record and n in previous_record['plugins'] else info['original']
        if not target.exists():
            require(not (previous_record and n in previous_record['plugins']), 'Previous patched plugin missing: '+n)
            require(not target.parent.exists(), 'Plugin folder exists but class is missing: '+n)
            print('Optional plugin absent; skipping '+n);continue
        require(target.is_file() and sha(target)==prior_target,'Unsupported plugin version: '+n+'; no files changed.')
        selected.append(n)
        prior_plugins[n]=prior_target
    staging=Path(tempfile.mkdtemp(prefix='.lwclient-stage-',dir=game))
    try:
        staged=staging/'client.patched.jar'
        with zipfile.ZipFile(base_jar) as source,zipfile.ZipFile(staged,'w') as out:
            out.comment=source.comment
            with warnings.catch_warnings():
                warnings.filterwarnings('ignore',message='Duplicate name:')
                for zi in source.infolist():
                    n=zi.filename
                    b=(HERE/'payload/core'/n).read_bytes() if n in MANIFEST['core'] else source.read(zi)
                    out.writestr(zi,b)
                old=set(source.namelist())
                for n in MANIFEST['core']:
                    if n not in old:out.writestr(n,(HERE/'payload/core'/n).read_bytes(),compress_type=zipfile.ZIP_DEFLATED)
        verify_core(staged,True)
        with zipfile.ZipFile(base_jar) as original,zipfile.ZipFile(staged) as patched:
            old=[(x.filename,x.CRC,x.file_size) for x in original.infolist() if x.filename not in MANIFEST['core']]
            new=[(x.filename,x.CRC,x.file_size) for x in patched.infolist() if x.filename not in MANIFEST['core']]
            require(old==new,'An unrelated JAR entry changed.')
        # Verify all inputs again before the first write.
        require(sha(jar)==prior_sha and sha(base_jar)==MANIFEST['base_client_sha256'],'Client changed during staging.')
        for n in selected:require(sha(safe_target(plugins,n))==prior_plugins[n],'Plugin changed during staging.')
        record={'base':MANIFEST['base_client_sha256'],'prior_jar_sha256':prior_sha,'prior_plugins':prior_plugins,'patched_jar_sha256':sha(staged),'plugin_root':str(plugins),'plugins':selected}
        bstage=staging/'backup';bstage.mkdir();shutil.copy2(jar,bstage/'client.jar')
        for n in selected:
            dst=bstage/'plugins'/n;dst.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(safe_target(plugins,n),dst)
        (bstage/'record.json').write_text(json.dumps(record,indent=2)+'\n',encoding='utf-8')
        os.replace(bstage,backup)
        try:
            for n in selected:atomic_copy(HERE/'payload/plugins'/n,safe_target(plugins,n))
            atomic_copy(staged,jar)
            verify_installed(game,plugins)
        except Exception:
            print('Installation failed; attempting restore from verified backups.',file=sys.stderr)
            restore(game,backup,False)
            raise
        print('Client Cumulative V3 installed. Previous changed files backed up in '+str(backup))
        print('No server, cache, save, config, or plugin settings files were copied or modified by installer.')
    finally:shutil.rmtree(staging,ignore_errors=True)
def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('mode',choices=['install','verify','rollback'],nargs='?',default='install')
    parser.add_argument('path',nargs='?')
    a=parser.parse_args()
    if a.path: game=locate(a.path)
    else:
        candidates=[]
        for p in (Path.cwd(),HERE,HERE.parent,HERE.parent.parent):
            try:
                q=locate(p)
                if q not in candidates:candidates.append(q)
            except RuntimeError:pass
        if len(candidates)==1:
            response=input('Use '+str(candidates[0])+'? [y/N] ').strip().lower()
            game=candidates[0] if response=='y' else locate(input('Game folder: ').strip().strip('"'))
        else:game=locate(input('Enter installed game folder containing client.jar: ').strip().strip('"'))
    if a.mode=='install':install(game)
    elif a.mode=='verify':verify_installed(game,plugin_root(game))
    else:
        backup=game/BACKUP
        require(backup.is_dir(),'No rollback backup found.')
        restore(game,backup)
        # Preserve the backup but move it out of the active installer location.
        archived=game/(BACKUP+'-restored')
        i=1
        while archived.exists():archived=game/(BACKUP+'-restored-'+str(i));i+=1
        os.replace(backup,archived);print('Backup retained at '+str(archived))
if __name__=='__main__':
    try:main()
    except (RuntimeError,OSError,ValueError,KeyError,zipfile.BadZipFile) as e:
        print('ERROR: '+str(e),file=sys.stderr);sys.exit(1)
