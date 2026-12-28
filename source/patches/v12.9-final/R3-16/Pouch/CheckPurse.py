"""Run focused Java 11 checks against the exact provided client.
Usage: python -B CheckPurse.py PATH_TO_CLIENT_JAR PATH_TO_SERVER_JAR PATH_TO_JDK_BIN
Optional argument 4 is the prior combined client for the negative control.
"""
from pathlib import Path
import hashlib, os, subprocess as sp, sys, tempfile
from zipfile import ZipFile

root=Path(__file__).resolve().parent
client, server, jdk=[Path(n).resolve(strict=True) for n in sys.argv[1:4]]
def sha(f):
    return hashlib.sha256(f.read_bytes()).hexdigest()
def catalog(p):
    result=hashlib.sha256()
    with ZipFile(p,'r') as archive:
        for e in archive.infolist():
            result.update(e.filename.encode()+b'\0'+hashlib.sha256(archive.read(e)).digest())
    return result.hexdigest()
print('Client SHA256',sha(client))
print('Ordered client catalog SHA256',catalog(client))
print('Paired server SHA256',sha(server))
with tempfile.TemporaryDirectory(dir=root,prefix='F6-') as tmp:
    lab=Path(tmp)
    env=os.environ.copy()
    for key in ['JAVA_TOOL_OPTIONS','_JAVA_OPTIONS','CLASSPATH','JDK_JAVA_OPTIONS']:
        env.pop(key,None)
    env.update(TMP=tmp,TEMP=tmp)
    def run(command,cwd=lab,control=False):
        test=sp.run(command,cwd=cwd,env=env,stdout=sp.PIPE,stderr=sp.STDOUT,text=True,timeout=50)
        if control:
            if test.returncode!=1 or 'AssertionError: still showing transfer status' not in test.stdout:
                raise RuntimeError('Expected failed caption check on the prior client.')
            print('Negative control reproduced loss of confirmation.')
            for line in test.stdout.splitlines():
                if line.startswith(('settlement=','after ')):print('  '+line)
        elif test.returncode:
            raise RuntimeError(test.stdout)
        else:
            for line in test.stdout.splitlines():
                if line.startswith('PASS '):print(line)
    cls=['ClientChecks','V4Display','ActorModel','PairCheck','Pouch16Grid','Settlement16','PurseLifecycleChecks']
    common=['-Djava.awt.headless=true','-Duser.home='+tmp,'-Djava.io.tmpdir='+tmp,'-XX:ActiveProcessorCount=1','-XX:-UsePerfData']
    run([jdk/'javac.exe',*['-J'+a for a in common],'-proc:none','-encoding','UTF-8','-cp',client,'-d',lab,*[root/(x+'.java') for x in cls]])
    def test(which,label='final',jar=client,cwd=lab,control=False):
        cp=str(jar)+os.pathsep+tmp
        run([jdk/'java.exe',*common,'-Xverify:all','-Xmx512m','-cp',cp,'rt4.'+which,label],cwd=cwd,control=control)
    if len(sys.argv)>4:
        prior=Path(sys.argv[4]).resolve(strict=True)
        print('Negative control SHA256',sha(prior))
        test('Settlement16',jar=prior,control=True)
    for x in cls:
        if x!='PairCheck':test(x)
    test('PairCheck','disabled')
    pair=lab/'pair';pair.mkdir()
    (pair/'server.jar').write_bytes(server.read_bytes())
    test('PairCheck','enabled',cwd=pair)
