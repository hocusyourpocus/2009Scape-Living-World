import pathlib,zipfile,json,re
g=pathlib.Path("Lab/game")
cfg=g/'data'/'configs'
z=zipfile.ZipFile(g/'server.jar')
for n in z.namelist():
 if n.endswith('.class') and ('core/game/shops/' in n or 'Thessalia' in n or any(n.endswith('/'+word+'.class') for word in ['ShopNPC','ShopLoader','ItemDefinition','Item','ShopManager','NpcDefinition','NPCDefinition','ShopsLoader','ItemConfigLoader','EquipOptionPlugin','Container','Equipment','GrandExchange','GEOffer','GrandExchangeOffer'])):
  pathlib.Path(n.split('/')[-1]).write_bytes(z.read(n))
for x in json.loads((cfg/'shops.json').read_text(encoding='utf-8')):
 if 'thessalia' in str(x).lower() or 'clothing' in str(x).lower():print(x)
items=json.loads((cfg/'item_configs.json').read_text(encoding='utf-8'))
for i in items:
 if str(i['id']) in ['1048','1038','1050','1961','4566','4565','5607','1037','1419','1053']:print(i)
print('shops',len(json.loads((cfg/'shops.json').read_text(encoding='utf-8'))));print('items',len(items))
