exec(open('sales.py').read().split('for c,a in cfg')[0])
for c,a in cfg.items():
 for s in strings(a):
  if pat.search(s) or money.search(s):continue
  if re.search(r"(?i)(?:\b(?:will|would|pm|bank|taking|anybody|anyone|any|everybody|bring|meet|join|open|extra|stock|spare|helping|lots|[bs]|merch|merching|market|got|santas?|h'weens?|masks?|orders?|phats?|party hats?|shop|swap|+|ge|show|offering|making|follow|interested|fresh|deliver|now|bulk|give|drop|service|trimm?ing|pennies|bucks|bargain|deal\w*|exchang\w*|avail\w*|accepting|first|barter\w*|pick|lend|borrow|loan|rent|new|double|swaps?|rares?|me|my)\b|\d+|[:>])".replace('|+|','|'),s):print(s)
