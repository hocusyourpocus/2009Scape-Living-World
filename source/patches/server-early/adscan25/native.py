from pathlib import Path
import zipfile,re
p=zipfile.ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
keys=set()
for k in p.namelist():
 if k.endswith('.class') and re.search('bot|adventur|/ai/|doubling|merchant|/simulat|playerbot|artificial|impl/fake',k,re.I):
  b=p.read(k)
  if not re.search(rb'sendChat|forceChat|ChatMessage|sendMessage|sendPublic|forceSpeak|chatBot|/Chat|sell|Sell',b):continue
  for m in re.findall(rb'[ -~]{3,}',b):
   t=m.decode('ascii')
   if (' ' in t or 'gp' in t.lower()) and re.search(r"\b(?:buy\w*|sell\w*|wts|wtb|offer\w*|doubl\w*|trad\w*|trim\w*|swapp?\w*|coins?|selling|drop part\w*|scam\w*|free|sales?|\d+[mkg]|gold|gp|pay\w*|pric\w*|spend\w*|s>|b>|lend\w*|loan\w*|rares?|money|cash|each|cheap)\b|\d+\s*(?:ea|k|gp|m\b)|\d+[,\d]+\d\d\b|@\w*item|\b[SsBb]\s*[:>]",t,re.I) and t not in keys: keys.add(t);print(k.split('/')[-1],t[:140])
