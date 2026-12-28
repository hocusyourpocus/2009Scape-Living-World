from parse27 import *
z=zipfile.ZipFile('../zip26/Source/V10.7.jar')
for n in z.namelist():
 if not n.endswith('.class') or not n.startswith('content/'):continue
 b=z.read(n)
 if re.search(b'getCoins|(?i:coins)|getItems|getRequiredItems',b) and re.search(b'remove|inInventory|contains|getAmount',b) and (b'\x11\x03\xe3' not in b or 'construction/' in n):
  if 'construction/' in n or re.search(b'getCoins|\x00\x05COINS|\x00\x05coins',b):
   print(n)
   Path(n.split('/')[-1]).write_bytes(b)
