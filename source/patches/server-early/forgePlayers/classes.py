import zipfile,sys,re,pathlib
f=zipfile.ZipFile(sys.argv[1])
for s in f.namelist():
 if re.search(r'(?:^|/)(.*?(Anvil|Smithing|Smelting)|NodeUsageEvent|Bar|UsageEvent|NodeUsageEvent.*|UseWithHandler|UseWithInterface|SceneryHandler|SceneryPlugin|InteractionManager|Packet\$UseWithScenery|Packet\$SceneryAction|PacketProcessor|Player|MovementPulse|SkillPulse|.*?Furnace)[^/]*[.]class$',s):
  p=s.split('/')[-1]
  pathlib.Path('api',p).write_bytes(f.read(s))
  if re.search('Furnace',p): print(s)
