from factory import *
from clientchecks import checks
from hostchecks import hostchecks
import re
cache=OLD/'v4/lab/data/cache'
def actors(jar):
 with tempfile.TemporaryDirectory(dir=K)as tmp:
  target=Path(tmp);javac(K/'tests/ActorModel.java',cp=jar,out=target)
  return java("rt4.ActorModel",cp=f'{target};{jar}',cwd=target,log=False).replace('\r','')
def outputs(file):
 data=json.loads(file.read_text(encoding='utf8'))
 return [r for turn in data['dialogue'] for r in turn['output'] if r['text']]
def ui(label,jar,native,folder,short=False):
 old=source(label)/'client.jar'
 result={'version':label,'base':sha(old),'target':sha(jar)}
 results=[]
 def observe(msg):
  assert 'PASS' in msg,msg[-330:];results.extend(l.strip() for l in msg.splitlines() if 'PASS' in l)
 if not short:
  baseline=actors(old);current=actors(jar)
  assert baseline==current
  result['appearanceMovement']=current.splitlines();observe(current)
  result["private"]=checks(jar,label,folder)
 with tempfile.TemporaryDirectory(dir=K)as tmp:
  target=Path(tmp);(target/'build').mkdir()
  variant='V3' if label=='V3' else 'V4'
  sourceQA=V4 if label!='V4R1' else OLD/'v4/Living-World-Client-V4'
  q=sourceQA/'Source/skills/tests/rt4'
  files=[OLD/'v4'/('render-'+variant)/'ChatScreen.java',OLD/'v4'/('budget-'+variant)/'NativeBudget.java',q/'V4SkillCache.java']
  if label!='V3' and not short:
   for n in ('V4ChatTest','V4SkillsTest','V4BankTest','V4TabsTest'):
    f=q/(n+'.java')
    if f.is_file():files.append(f)
  if label=='V4R2' and not short:
   s=(V4J/'tests/PouchLayout.java').read_text()
   s=s.replace('int gp:new int[]{0,1,99999,100000,9999999,10000000,Integer.MAX_VALUE}','long gp:new long[]{0,1,99999,100000,9999999,10000000,Integer.MAX_VALUE,2147483648L,99999999999999L,100000000000000L}').replace("448 paired","640 paired").replace('s.equals("OK")||s.equals("LOCK")','s.equals("OK")')
   assert '100000000000000L' in s
   f=target/'PouchLayout.java';f.write_text(s);files.append(f)
  if label=='V4R2' and not short:
   plugin=K/'fixtures/XPDropPlugin'
   (target/'XPDropPlugin').mkdir()
   for p in plugin.glob('*.class'):shutil.copyfile(p,target/'XPDropPlugin'/p.name)
   result['pluginSHA256']=sha(plugin/'plugin.class')
  host=jar.with_name('server.jar')
  if not host.is_file():host=jar.with_name('check.jar')
  javac(*files,cp=f'{target};{jar}',out=target)
  def call(cls,*args):
   return java('rt4.'+cls,*args,cp=f'{target};{jar};{host}',cwd=target,log=False).replace('\r','')
  if not short:
   observe(call('NativeBudget',cache,OLD/'v4/budget.tsv'))
   for f in files[3:]:
    summary=call(f.stem,cache,'staged','formatter')
    print(f.stem,summary[-170:],flush=True);observe(summary)
  channels=[[2,'Oren','Fishing at Catherby?'],[3,'Ari','I meant the river near the village.'],[9,'Sam','Meet at the bank.'],[2,'Hali','Want to cook together?'],[2,'Oren','Sure, give me a moment.']]
  def render(tag,rows):
   inp=target/'rows.tsv';inp.write_text('\n'.join('\t'.join(str(field) for field in row) for row in rows),encoding='utf8')
   msg=call('ChatScreen',cache,inp,folder/(label+'-'+tag+'.png'))
   assert 'CLIP' not in msg
   observe(msg)
  render('channels',channels)
  result['nativeRows']=len(native)
  for i in range(0,len(native),4):
   render('native'+str(i//4+1),[[2,r['speaker'],r['text']] for r in native[i:i+4]])
 result['checks']=results
 print('PASS UI',label,len(results),flush=True)
 return result
def probe():
 folder=K/'ui-test';folder.mkdir(exist_ok=True)
 src=D/'native/dev2/C/log.json'
 for v in (sys.argv[1:] or VERSIONS):
  dump(folder/(v+'-test.json'),ui(v,OUT/v/'client.jar',outputs(src),folder))
if __name__=='__main__':probe()
