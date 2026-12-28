"""Render verified installer and native client observations. Pass counts remain local to their suites."""
from pathlib import Path
import re,json
def render(k,folder):
 def read(path):return json.loads(path.read_text(encoding='utf8'))
 meta=read(k/'catalogs.json')
 matrix=read(k/'matrix.json')
 text=['# Paired software test results','',
       'The tables below are generated from the accompanying machine-readable assertions. All clocks are host elapsed seconds during shared development use. They are unsuitable for gameplay capacity estimates.','',
       '## Six upgrade and rollback routes','',
       '| Starting pair | Check | Install | Repeat | Full restore | Entries checked | Restored tree |',
       '| --- | ---: | ---: | ---: | ---: | ---: | --- |']
 for row in meta:
  key=row['ver'];record=matrix[key]
  assert record['start']==record['restored']
  ds=record['timings']
  times=' | '.join(format(ds[n],'.2f') for n in ('check','install','repeat','restore'))
  count=sum(record[n]['entries'] for n in ('server.jar','client.jar'))
  text.append(f'| {row["label"]} | {times} | {count:,} | Exact |')
 text+=['',f"Independent save restoration took {matrix['V3']['timings']['world reset']:.2f} s. A deliberately corrupted backup was refused before replacement. The safety fixture also verified {len(matrix['safety'])} rejection and recovery actions. See matrix.json for individual timings and tree hashes.",'',
        '## Java 11 checks against installed JARs','',
        '| Family | Private F6 | Pairing and command buffer | Overlay | V4 host | Movement and appearance | Native chat rows | Native replay lines |',
        '| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |']
 earlier=[];later=[];versions=['V3','V4R1','V4R2']
 for key in versions:
  ui=read(folder/(key+'-client.json'));server=read(folder/(key+'-server.json'));runtime=read(folder/(key+'-boot.json'))
  def value(lines,rx,default=None):
   found=[int(m.group(1)) for line in lines if (m:=re.search(rx,line))]
   if found:return max(found)
   if default is None:raise AssertionError((key,rx))
   return default
  rows=ui['checks'];mine=ui['private']
  gp=value(mine,r'(\d+) private client checks')
  overlay=value(mine,r'(\d+) overlay checks','-')
  pairs=sum(int(s.split()[1])for s in runtime['pair'])
  host=len(server.get('checks',[])) or '-'
  actor=value(rows,r'(\d+) actor state checks')
  budget=value(rows,r'(\d+) ordered public arrivals')
  actual=ui['nativeRows']
  assert actual and budget==2048
  text.append(f'| {key} | {gp} | {pairs} | {overlay} | {host} | {actor} | {budget:,} | {actual} |')
  a,b=runtime['boots'];assert a['integrity']==b['integrity']=='ok'
  earlier.append(f"| {key} | {a['seconds']:.2f} | {b['seconds']:.2f} | Passed twice |")
  if key=='V3':continue
  chat=value(rows,r'(\d+) offline chat assertions')
  skills=value(rows,r'(\d+) offline assertions$')
  bank=value(rows,r'(\d+) offline bank assertions')
  tabs=value(rows,r'(\d+) offline tab assertions','-')
  layout=value(rows,r'(\d+) assertions\.$','-')
  later.append(f'| {key} | {chat:,} | {skills} | {bank} | {tabs} | {layout if isinstance(layout,str) else format(layout,',')} |')
 text+=['','The private F6 tests include 10,000 near-cap values per family. Each V4 legacy decoder also passes four additional tests. All three legacy clients lack the F6 request path. Dashes indicate branch-specific suites.','',
        '| Additional suites | Chat | Skills | Bank | Tabs | Expanded pouch layout |',
        '| --- | ---: | ---: | ---: | ---: | ---: |',*later,'',
        'The larger R2 chat number includes the formatter extension. Layout assertions span 640 R2 frames. Counts are workload or assertion counts inside broader register items.','',
        '## Native server initialization and restart','',
        '| Pair | Default startup | Same save with new behavior disabled | SQLite |',
        '| --- | ---: | ---: | --- |',*earlier,'',
        'Each process performs world initialization and 39 native pulses. No network connection or live player is involved. For the remaining manual acceptance tasks, see Compatibility.md and the release assessment.','']
 return '\n'.join(text).encode('utf8')