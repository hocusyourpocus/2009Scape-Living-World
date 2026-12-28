import re,csv
from patch import prices
from pathlib import Path
raw=Path('loop.log').read_text()
js=Path('summon.js').read_text()
materials=list(map(int,re.search(r'materials=\[(.+?)\]',js).group(1).split(',')))
charms=[12158,12159,12160,12163,12168,12164,12165,12166,12167,12161,12162]
orig=[12204,12207,12210,12213,12216,12219,12222,12183,12155]
with open('Summoning-stock.csv','w',newline='',encoding='utf-8-sig') as f:
 w=csv.writer(f)
 w.writerow(['Item ID','Name','Type','Full stock price (gp)','Stock','Ticks per restock','Pricing'])
 for i in orig+charms+materials:
  name,v=re.search(r'^COST '+str(i)+r' (.+?) (\d+) \d+ (?:true|false) (?:true|false) \d+',raw,re.M).groups()
  amt,ticks=( {12183:125000,12155:5000}.get(i,10),100) if i in orig else (5000,10) if i in charms[:4] else (1000,20) if i in charms else (250,30)
  w.writerow([i,name,'Original stock' if i in orig else 'Primary charm' if i in charms[:4] else 'Secondary charm' if i in charms else 'Ingredient',prices.get(i,v),amt,ticks,'Fixed' if i in charms+[12183,12155] else 'Stock-dependent'])
