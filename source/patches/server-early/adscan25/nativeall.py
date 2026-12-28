from pathlib import Path
import zipfile,re
p=zipfile.ZipFile(Path.home()/'2009scape/singleplayer/game/server.jar')
keys=set()
for k in p.namelist():
 if k.endswith('.class') and k.startswith(('core/','content/','com/rs/')):
  b=p.read(k)
  if not re.search(rb'sendChat|forceChat|ChatMessage|sendPublic|forceSpeak|chatBot|/Chat|adventurer|ScriptAPI|/AIPlayer|/Bot',b):continue
  for m in re.findall(rb'[ -~\x01]{3,}',b):
   t=m.decode('ascii')
   if (' ' in t or 'gp' in t.lower()) and re.search(r"\b(?:selling|buying|for sale|wts|wtb|offer\w* \d+|doubling|trade me|trimming|bank sale|gold for|will pay|trading|any(one|body) want|\d+\s*(?:ea|k|gp|m\b)|\d+[,\d]+\d\d\b|@\w*item|\b[SsBb]\s*[:>])",t,re.I) and t not in keys: keys.add(t);print(k.split('/')[-1],t[:140])
b=Path('DoublingMoney$states$14.class').read_bytes()
print([t for t in re.findall(rb'[ -~\x01]{3,}',b) if b'\x01' in t][-15:])
