import json, pathlib, re
items=json.loads(pathlib.Path('Lab/game/data/configs/item_configs.json').read_text(encoding='utf-8'))
pat=r"hall?ow|h'ween|bunny|rabbit|party ?hat|santa|christmas|pumpkin|easter|snowman|zombie|jack [o']|grim reaper|grim hood|skeleton|holiday|reindeer|yoyo|yo-yo|rubber|scythe|turkey|squirrel|cornucopia|eek|witch|warlock|bobble|woolly|jester|clown|tri.jester|chicken|snowball|snow globe|antler|merry|snow |snowy|chocolate|hat and scarf|scarf|candy|carrot|wintumber|cape of legends|headless|marionette|pet rock|skull mask|bobble|diango|guthix chick|wintumber|hood of death|grim reaper|skull head|zamorak robe|skelet|jack-o|zamorak pipe|thanksgiving|grain|crab claw|dark claw|disco|afro|rainbow|masket|haunted|ghostly"
for i in items:
 n=i.get('name','')
 if (re.search(pat,n,re.I) or "diango" in str(i).lower()) and (i.get('equipment_slot') is not None or int(i['id']) in [4079,7927,5607]):print(i['id'],n,(i.get('bonuses') or '').rstrip(',0'),i.get('equipment_slot'),i.get('shop_price',''),str(i.get('tradeable',''))[:1])
print('more')
for i in items:
 if i.get('equipment_slot') and ('diango' in str(i).lower() or i.get('fun_weapon')=='true') and not re.search(pat,i.get('name',''),re.I):print(i['id'],i['name'])
