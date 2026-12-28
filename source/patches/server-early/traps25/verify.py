from pathlib import Path
import sys,re
base=Path(__file__).resolve().parent
lines=(Path(sys.argv[1]) if len(sys.argv)>1 else base/'step4.log').read_text(errors='replace').splitlines()
def stage(prefix,n=5):
    row=[x for x in lines if x.startswith(prefix+' ')]
    assert len(row)==n,(prefix,len(row))
    return row
def hit(row):
    return [(locked=='true',int(hp)) for locked,hp in re.findall(r'/(true|false)/(\d+)\b',row)]
def positions(row):
    return re.findall(r'\[\d+, \d+, \d+\]',row)
assert any(x=='END_OK' for x in lines) and not any('Exception' in x or x.startswith('ERROR ') for x in lines)
assert all(x.endswith(' true') for x in stage('CHECK',25))
for label in ('CROSS','DCROSS'):
    assert all(positions(x)[0]==positions(x)[1] for x in stage(label))
assert [hit(x)[0][1] for x in stage('LEVER')]==[7,9,7,6,7]
assert [hit(x)[0][1] for x in stage('TRAP')]==[5,8,7,6,7]
assert [hit(x)[0] for x in stage('MOTION 1')]==[(False,1),(True,6),(True,4),(True,2),(False,4)]
assert positions(stage('TRAP')[4])[0]==positions(stage('PLOTS')[4])[0]==positions(stage('MOTION 1')[4])[0]
assert all(hit(x)[0]==(False,10) and hit(x)[1][1]==1 for x in stage('SAFE'))
assert all(hit(x)[0]==(False,10) and x.endswith(' null') for x in stage('OFF'))
print('PASS - normal crossings 10, challenge permissions and crossings 25, 5 traps with ordinary and running entries, 4 pit types, 1 HP floor, owner exemptions, disarm.')

