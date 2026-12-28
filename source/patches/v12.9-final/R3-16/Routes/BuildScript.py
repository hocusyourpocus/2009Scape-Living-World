# Reproduce the changed script in the earlier 1.6 R3 laboratory build.
# No world needed. This is a developer comparison, not an installer.
import sys,hashlib
from pathlib import Path
from zipfile import ZipFile
w=Path(__file__).resolve().parent
with ZipFile(sys.argv[1]) as z:
 old=z.read('local/livingworld/Autonomy11.js')
if not __debug__ or hashlib.sha256(old).hexdigest()!='40101870d3dcc439affa2f9716813df4912e686591d94fab80b3d72c4f96c18f':
 raise RuntimeError('Requires the exact combined, uncorrected R3 plus 1.6 script')
script=old.decode('utf-8')
def change(a,b):
 global script
 assert script.count(a)==1,(a,script.count(a))
 script=script.replace(a,b)
change("function begin(){if(age%100","function begin(){prepareR3();if(age%100")
# The old Lumbridge restock tried to cross the Al Kharid toll gate. Follow the public
# northern road, in both directions, through the normal bank waypoint handler.
change("var hunterBankPaths126={",'var hunterBankPaths126={"LUMBRIDGE_ARENA":[[3228,3220,0],[3232,3226,0],[3233,3237,0],[3231,3247,0],[3231,3257,0],[3234,3262,0],[3241,3267,0],[3240,3278,0],[3239,3289,0],[3239,3301,0],[3239,3313,0],[3239,3325,0],[3248,3328,0],[3260,3328,0],[3270,3330,0],[3279,3327,0],[3281,3317,0],[3284,3308,0],[3285,3297,0],[3287,3287,0],[3287,3275,0],[3288,3264,0],[3288,3252,0],[3290,3242,0],[3295,3235,0],[3307,3235,0],[3316,3238,0],[3320,3246,0],[3324,3254,0],[3325,3265,0],[3336,3266,0],[3348,3266,0],[3360,3266,0],[3372,3266,0],[3382,3268,0],[3381,3268,0]],')
change("hunterBankPathIds126={FELDIP:","hunterBankPathIds126={LUMBRIDGE_ARENA:27663,FELDIP:")
change("qaReport(v,'no_route');studyMetrics16.denied++","qaReport(v,'no_route');noWalkR3(v,from);studyMetrics16.denied++")
change("v.studyTrip16={s:s,route:route","v.walkMissR3=null;v.studyTrip16={s:s,route:route")
change("var s=lw14ResolvedSkill(v,chooseSkill12(v));","if(localWorkR3(v))return false;\n var s=lw14ResolvedSkill(v,chooseSkill12(v));")
change("function studyWalk17(v,dest){", (w/'walk.js').read_text()+'\nfunction originalStudyWalk17(v,dest){')
change("state=v.studyNav17={key:key,best:distance,progress:age,from:'',cursor:0","state=v.studyNav17={key:key,best:distance,progress:age,seen:{},from:'',cursor:0")
change(" if(studyTrips16>=48){", """ if(groups&&!warmR3&&!routingFaultR3){v.next=age+4+Math.abs(hash(r.name)%6);return true}
 if(studyTrips16>=48){""")
change(" var goals=known;\n if(cognitiveEnabled13())try{",""" if(warmR3){
  var areaR3=routesR3.area(from.x,from.y);
  if(areaR3>0){
   maps.nodes.forEach(function(n){if(!routesR3.reaches(areaR3,n.x,n.y))blocked14['!>'+n.name]=true});
   known=known.filter(function(name){return !blocked14['!>'+name]});
   if(!known.length)return null
  }
 }
 var goals=known;
 if(cognitiveEnabled13())try{""")
change("if(age-t.legAt>450)return studyStop16(v,false);if(d>260)return studyStop16(v,false);",
"""if(age-t.legAt>450){qaReport(v,'study_deadline',node.name);return studyStop16(v,false)}
 if(d>260&&!(v.studyNav17&&v.studyNav17.plan))return studyStop16(v,false);""")
change("if(!warmR3)return originalStudyWalk17(v,dest);","if(!warmR3||routesR3.area(l.getX(),l.getY())===0)return originalStudyWalk17(v,dest);")

data=script.encode('utf8')
assert hashlib.sha256(data).hexdigest()=='79ffa380a48ea67c8ddc3d5afe553fae0a95ada2638e14b04e5591c8607fc9ba'
with Path(sys.argv[2]).open('xb') as f:f.write(data)
print('Reproduced',hashlib.sha256(data).hexdigest())
