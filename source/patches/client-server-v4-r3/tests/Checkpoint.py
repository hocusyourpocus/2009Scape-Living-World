"""Inspect a closed time window. Preserve the session script's raw status separately."""
import json,sys,statistics as st,collections,math
from pathlib import Path
from Results3 import stat,between,write,dest,sha,p95,median
site=sys.argv[1] if len(sys.argv)>1 else 'longtest'
assert site in ('longtest','clear14','repeat14')
target=0 if site=='clear14' else 500
host=Path('lab')/site
entry=max(host.glob('study-*.jsonl'))
events=[json.loads(x) for x in entry.read_text().splitlines() if x.endswith('}')]
if (host/'resume.jsonl').is_file():events.extend([json.loads(r) for r in (host/'resume.jsonl').read_text().splitlines()])
a=events[0]['ms'];need=1800000
b=a+need
checkpoints=[r for r in events if r['stage']=='checkpoint' and r['elapsed']>=need]
if not checkpoints:sys.exit('30-minute review not yet due')
c=between(stat(site,'counts'),a,b);t=between(stat(site,'ticks'),a,b)
ev=between([[x['ms'],x] for x in events],a,b)
notes=[]
problems=[]
def test(k,passed,v):
 notes.append(('PASS ' if passed else 'REVIEW ')+k+' '+str(v))
 if not passed:problems.append(k)
def memory(samples,index,owner):
 z=[median([r[index] for r in between(samples,a+i*300000,a+(i+1)*300000)]) for i in range(6)]
 notes.append(owner+' five-minute post-collection medians in MiB '+str(z))
 test(owner+' no uninterrupted increase in the final four five-minute windows',not all(r>l for l,r in zip(z[2:-1],z[3:])),z[-4:])
print('Raw study end',events[-1]['stage'])
if site!='longtest':
 notes.append('Final paired timing check. Three consecutive ten-minute intervals. This is the short comparison, independent of the earlier endurance checkpoint.')
 test('Study finished',events[-1]['stage']=='complete',events[-1]['stage'])
else:
 notes.append('The original timer targets 7200 seconds. The owner requested a 30-minute review before moving on. This file evaluates only that window and does not turn the original attempt into a two-hour pass.')
 notes.append('V3 menu timeout during cycle eight. The test driver resumed on a visible World Map choice in the same unbroken world session. V3 response summaries exclude the timeout. Consult resume.jsonl and the original study file together.')
notes.append('Window in epoch milliseconds '+str(a)+' to '+str(b)+' inclusive of the start, exclusive of the end.')
notes.append('Client V4 '+sha(Path('lab',site+'-p','game/client.jar'))+' on 1.4 '+sha(host/'game/server.jar'))
test('elapsed checkpoint',checkpoints[0]['elapsed']>=need,checkpoints[0]['elapsed']/1000)
test('simultaneous active and distinct IDs',all(x[2:4]==[target,target] for x in c),[len(c),min(x[2] for x in c),min(x[3] for x in c)])
test('test clients',all(x[4]==2 for x in c),min(x[4] for x in c))
test('completed cycles',sum(r['stage']=='cycle' for ts,r in ev)==10,sum(r['stage']=='cycle' for ts,r in ev))
gaps=[(d[0]-p[0])/1000 for p,d in zip(c,c[1:])]
test('census gaps below driver timeout',max(gaps)<35,max(gaps))
notes.append('Tick estimates ms, mean / p95 / maximum '+str((round(sum(x[3] for x in t)/sum(x[2] for x in t),1),p95([x[3]/x[2] for x in t]),round(max(x[3]/x[2] for x in t),2))))
memory(c,6,'Server')
for k,label in [('p','V4'),('o','V3')]:
 s=between(stat(site+'-'+k),a,b)
 r=[step for ts,step in ev if step.get('client')==k and step['stage']!='map-choice']
 steps=collections.Counter(step['stage'] for step in r)
 test(label+' route',len(steps)==9 and all(x==10 for x in steps.values()),dict(steps))
 test(label+' final inventory digests',len({step['ledger'] for step in r if step['stage']=='game'})==1,sorted({step['ledger'] for step in r if step['stage']=='game'}))
 if k=='p':test('balance returned after each cycle',sum(step['pouch'] for step in r if step['stage']=='game')==10,'125 GP')
 else:test('observer saw map gesture',any(x[4]==857 for x in s),sum(x[4]==857 for x in s))
 test(label+' states limited to in-game or scene loading',all(x[1] in (25,30) for x in s),sorted(set(int(x[1]) for x in s)))
 test(label+' commands acknowledged within driver timeout',max(x['latency'] for x in r)<26000,'max ms '+str(max(x['latency'] for x in r)))
 memory(s,6,label)
notes.append('The regular loops verify unchanged inventory and balances. Separate transfer checks cover actual spending, deposits and withdrawals. Growth during warm-up must be reviewed separately from continuing growth. No conclusion about a two-hour memory trend is possible from this window alone.')
(dest/('30-minute-review.txt' if site=='longtest' else site+'/review.txt')).write_text('\n'.join(notes)+'\n')
print(*notes,sep='\n')
print('Review items',problems)
