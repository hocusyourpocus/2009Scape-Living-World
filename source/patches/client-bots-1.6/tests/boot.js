load('../hero.js');
// The V4 R2 admission policy deliberately denies any AIPlayer at zero.
// Verify the denial, then enable a small roster in this synthetic JVM only.
var r2=J('java.lang.Thread').currentThread().getContextClassLoader().getResource('lw4/server/Population.class')!=null;
if(r2){
 var Policy=J('lw4.server.Population'),settings=GW.getSettings();
 assert(Policy.limit()===0&&!Policy.room(1),'disabled population must refuse arrivals');
 settings.setMax_adv_bots(64);settings.setEnable_bots(true);
 assert(Policy.limit()===64&&Policy.room(1),'expected a synthetic bot allowance');
 print('TEST_R2_ADMISSION_PASS');
}
var bob=hero();
advance(31);
assert(mapper.get('botcognition'),'cognition registration missing');
assert(mapper.get('gp16'),'GP registration missing');
assert(!mapper.get('labcheck'),'unexpected lab hook');
flag.setBoolean(bob,true);status('botcognition');flag.setBoolean(bob,false);
assert(P.handler,'pouch handler missing');
var snapshot=state();
assert(snapshot&&snapshot.ai11&&snapshot.ai11.profiles,'world data missing');
print('BOOT_PASS',J('java.lang.System').getProperty('livingworld.individuality','default'),Object.keys(snapshot.ai11.profiles).length,r2?'zero-then-64':'classic');