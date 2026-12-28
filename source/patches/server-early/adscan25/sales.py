from pathlib import Path
import re,json,ast,collections
cfg=json.loads((Path.home()/'2009scape/singleplayer/game/data/botdata/bot_dialogue.json').read_text())
def strings(a):
 if isinstance(a,str):yield a
 elif isinstance(a,(list,dict)):
  for i in (a.values() if isinstance(a,dict) else a):yield from strings(i)
pat=re.compile(ast.literal_eval(next(i.value for i in ast.parse(Path('../house25/speech.py').read_text()).body if isinstance(i,ast.Assign) and i.targets[0].id=='pattern')))
money=re.compile(r"(?:\b(?:buy\w*|sell\w*|wts|wtb|offer\w*|doubl\w*|trad\w*|trim\w*|swapp?\w*|coins?|selling|drop part\w*|scam\w*|free|sales?|\d+[mkg]|gold|gp|pay\w*|pric\w*|want\w*|need\w*|spend\w*|looking|lf|lfg|s>|b>|lend\w*|loan\w*|rares?|money|cash|each|cheap)\b|\d+\s*(?:ea|k|gp|m\b)|\d+[,\d]+\d\d\b|@\w*item|\b[SsBb]\s*[:>])",re.I)
for c,a in cfg.items():
 l=list(strings(a));p=[s for s in l if pat.search(s)];m=[s for s in l if not pat.search(s) and money.search(s)];print(c,len(l),len(p),len(m))
 if p:print('hit',' / '.join(p))
 if m:print('other',' / '.join(m))
js=Path('../house25/World24.js').read_text()
for i,x in enumerate(js.splitlines(),1):
 if i>6200:break
 if re.search(r'\b(?:selling|buying|for sale|wts|wtb|trade me|doubling|trimming|bank sale|swap|price check|right-click trade|interested in|sell to)\b',x,re.I):print(i,x[:245])
