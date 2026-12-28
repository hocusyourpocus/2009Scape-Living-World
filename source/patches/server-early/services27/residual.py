from pathlib import Path
p=Path('patch.py'); s=p.read_text()
s=s.replace("'Activity':'''CapnIzzyDialogue","'Activity':'''PartyRoomPlugin$2 CapnIzzyDialogue")
s=s.replace("'Quest':'''LalliDialogue","'Quest':'''TheDigSiteListeners$defineListeners$12 LalliDialogue")
s=s.replace("'Service':'''ThakkradYakDialogue","""'Service':'''Skillcape MasterCrafterDialogue MiningSkillCapeDwarfDialogue PikkupstixDialogue ThuroDialogue MartinThwaitDialogue
ThessaliaInterface ReinaldSmithingEmporiumInterface HairDresserInterface GravePurchaseInterface$defineInterfaceListeners$2
WiseOldManDialogue DraynorBankGuard LucyPartyRoomDialoguePlugin ThakkradYakDialogue""")
s=s.replace("'Reward':'''GiftOfPeaceDialogue","""'Reward':'''SkillerTasks StrongHoldOfPlayerSafetyListener$defineListeners$25 StarSpriteDialogue
CrystalChestPlugin CasketListener$defineListeners$1 GCCompletionDialogue MazeInterface$Companion GiftOfPeaceDialogue""")
s=s.replace('byname={a:k','''core={'core/game/global/Skillcape.class',
      'core/game/node/entity/combat/graves/GravePurchaseInterface$defineInterfaceListeners$2.class',
      'core/game/node/entity/player/link/skillertasks/SkillerTasks.class'}
strong='StrongHoldOfPlayerSafetyListener$defineListeners$25'
byname={a:k''')
s=s.replace(' def prepare(tag):',''' # For the safety gloves reward the last free slot must remain available for the gloves.
 # Native code only asks whether coins can already stack. A pouch can count instead
 # only when it can accept the *entire* 10,000 without requiring a new stack.
 max_before=c.add(b'\\x03'+struct.pack('>I',2147483647-10000))
 method('GloveRoom',sigs['HasDef'],['2a',*static(M,'auto','('+lp+')Z'),(0x99,'loose'),
  '2a',*static(M,'balance','('+lp+')I'),'13',max_before,(0xa4,'yes'),'loose:','2a',*inv,'1b',*virt(C,'getAmount','(I)I'),
  (0x9e,'no'),'2a',*inv,'1b',*virt(C,'getAmount','(I)I'),'13',max_before,(0xa3,'no'),'yes:','04ac','no:','03ac'],5)
 def prepare(tag):''')
s=s.replace("  if not n.startswith('content/') or not n.endswith('.class'):continue","  if (not n.startswith('content/') and n not in core) or not n.endswith('.class'):continue")
s=s.replace("if tag is None or n.endswith('/murdermystery/BobDialogue.class'):continue","if tag is None or n.endswith('/murdermystery/BobDialogue.class') or (base=='Skillcape' and n not in core):continue")
s=s.replace("'BarcrawlDialogue':('handle',)","""'ReinaldSmithingEmporiumInterface':('confirm',),'ThessaliaInterface':('pay',),'HairDresserInterface':('pay',),
            'StarSpriteDialogue':('rollForRingBonus',),'CrystalChestPlugin':('unlock',),'CasketListener$defineListeners$1':('invoke',),
            'GCCompletionDialogue':('handle',),'MazeInterface$Companion':('calculateLoot',),'BarcrawlDialogue':('handle',)""")
s=s.replace('    if lookup in callmap:name=callmap[lookup]',"""    if base==strong and lookup[1]=='inInventory$default':
     assert pos==55 and code[49:55].hex()=='1103e3030701'
     name='GloveRoom'
    elif (tag=='Reward' or base=='TheDigSiteListeners$defineListeners$12') and not lookup[1].startswith('add'):continue
    elif lookup in callmap:name=callmap[lookup]""")
s=s.replace("    if base==strong and lookup[1]=='inInventory$default':","    if len(lookup)!=3:continue\\n    if base==strong and lookup[1]=='inInventory$default':")
s=s.replace("continue\\n    if base==strong","continue\n    if base==strong")
p.write_text(s)
