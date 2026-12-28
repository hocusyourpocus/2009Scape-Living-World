import sys
from pathlib import Path
d=Path(__file__).resolve().parent/'econ'
s=(d/'regression.js').read_text()
a,b=s.index('["paths"'),s.index('.forEach')
import json
(d/(sys.argv[1]+'.js')).write_text(s[:a]+json.dumps(sys.argv[2:])+s[b:])
