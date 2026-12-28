
C='content/global/skill/construction/'
HC=C+'HouseRoomChecks'; S=C+'decoration/StaircasePlugin'; SB=S+'$BuildDialogue'
BD=C+'BuildRoomDialogue'; BU=C+'BuildingUtils'; O='core/game/node/scenery/Scenery'
L=R+'Location'; RM=R+'RegionManager'; E='core/game/node/entity/impl/Properties'
HS=C+'Hotspot'; BH=C+'BuildHotspot'; RT=C+'Room'; RP=C+'RoomProperties'; BHT=C+'BuildHotspotType'
def ob(cl):return 'L'+cl+';'
def sig(k,*args):return '('+''.join(s if len(s)==1 or s[0]=='[' else ob(s) for s in args)+')'+(k if len(k)==1 or k[0]=='[' else ob(k))
NOW=sig(H,P)
VALID=sig('Z',P,'I',H,O)
LAND=sig('V',P,L,HS)
SAME=sig('Z',RT,RT,'I','I')
INSIDE=sig('Z',P,'I','I')
PIN={S:'AB5771E475B388587FB41CB34DA037F75593B61E72AE816810ACE7E450898838',
 HC:'BF0431EA46DF8713F7C11F2B8D0E3192F149125B374A774DFDB10824DC1ED26F',
 BD:'99EAC600AF917F570F4E841739C946796D52325E8E1777D9523DE2C79D7F0460',
 BU:'EB569E27B0FF7D940B12C5DE0463BF08F7317436B34C56AA0334BD1DF23EB4AE'}
def change(c,method,off,end,data,was=None):
 a,z,b=c.codes[method]
 if isinstance(data,str):data=bytes.fromhex(data)
 if was:assert b[off:end].hex()==was,(method,off,b[off:end].hex())
 assert 0<=off<end<=len(b) and len(data)<=end-off
 c.mods.append((a+14+off,a+14+end,data.ljust(end-off,b'\x00')))
def field(c,cl,n,kind):
 ref=c.add(b'\x07'+u(c.utf(cl)));desc=c.add(b'\x0c'+u(c.utf(n))+u(c.utf(kind)))
 return c.add(b'\x09'+u(ref)+u(desc))
def helper(c,name,desc,local,items):
 # HouseRoomChecks is an existing v49 native helper, inferred verifier frames.
 assert u2(c.r,6)==49
 b=bytearray();fix=[];labels={}
 for a in items:
  if isinstance(a,bytes):b+=a
  elif isinstance(a,str):
   if a.endswith(':'):labels[a[:-1]]=len(b)
   else:b+=bytes.fromhex(a)
  elif isinstance(a,int):b+=u(a)
  else:fix.append((len(b),a[1]));b+=bytes([a[0],0,0])
 for pos,n in fix:struct.pack_into('>h',b,pos+1,labels[n]-pos)
 code=u(10)+u(local)+i4(len(b))+b+u(0)+u(0)
 c.added.append(u(9)+u(c.utf(name))+u(c.utf(desc))+u(1)+u(c.utf('Code'))+i4(len(code))+code)
def navigation(c):
 call=c.call
 x=call(L,'getChunkOffsetX','()I');y=call(L,'getChunkOffsetY','()I')
 offset=call(L,'transform',sig(L,'I','I','I'))
 loc=call(P,'getLocation',sig(L))
 getRooms=call(H,'getRooms','()[[['+ob(RT))
 stairs=call(RT,'getStairs',sig(HS))
 isDown=call(H,'isInDungeon',sig('Z',P))
 hType=[ 'b6',call(HS,'getHotspot',sig(BH)),'b6',call(BH,'getType',sig(BHT)) ]
 stair=field(c,BHT,'STAIRCASE',ob(BHT))
 # Logical floors run basement (stored as 3), ground (0), 1, 2.
 # A stale dialogue may refer to an old house instance or removed stair.
 helper(c,'canTravel25',VALID,6,[
  '2c2ab6',call(H,'isInHouse',sig('Z',P)),(0x99,'no'),
  '2ab8',call(HC,'currentHouse',NOW),'2c',(0xa6,'no'),
  '2db6',call(O,'isActive','()Z'),(0x99,'no'),
  '2db6',call(O,'getLocation',sig(L)),'3a042ab6',loc,'3a05',
  '1904b6',call(L,'getRegionId','()I'),'1905b6',call(L,'getRegionId','()I'),(0xa0,'no'),
  '1904b6',call(L,'getZ','()I'),'1905b6',call(L,'getZ','()I'),(0xa0,'no'),
  '2c1904b6',call(H,'getRoom',sig(RT,L)),(0xc6,'no'),
  '2ab8',isDown,(0x99,'house'),'1b04',(0xa0,'no'),'04ac',
  'house:','1904b6',call(L,'getZ','()I'),'1b6005',(0xa3,'no'),
  '04ac','no:','03ac'])
 # Forbid accidental linkage of a hallway stair to a trapdoor, garden
 # centrepiece or ladder, and prevent modulo wrapping basement <-> roof.
 helper(c,'sameFlight25',SAME,4,[
  '2b',(0xc6,'no'),'2a2b',(0xa5,'yes'),
  '1c1d6008',(0x9f,'no'), # planes 2 + 3
  '2ab6',call(RT,'getRotation',sig(R+'Direction')),'2bb6',call(RT,'getRotation',sig(R+'Direction')),(0xa6,'no'),
  '2ab6',stairs,(0xc6,'no'),'2bb6',stairs,(0xc6,'no'),
  '2ab6',stairs,*hType,'b2',stair,(0xa6,'no'),
  '2bb6',stairs,*hType,'b2',stair,(0xa6,'no'),
  'yes:','04ac','no:','03ac'])
 # Check the collision map at the transformed destination, including a
 # cardinal step away. Reject outside tiles and isolated walkable cells.
 blocked=c.add(b'\x03'+i4(0x12c0100))
 helper(c,'floor25',sig('Z',L),1,[
   '2ab6',x,'03',(0xa4,'no'),'2ab6',x,'1007',(0xa2,'no'),
   '2ab6',y,'03',(0xa4,'no'),'2ab6',y,'1007',(0xa2,'no'),
   '2ab8',call(RM,'isLandscape',sig('Z',L)),(0x99,'no'),
   '2ab8',call(RM,'getClippingFlag',sig('I',L)),'13',blocked,'7e',(0x9a,'no'),
   '04ac','no:','03ac'])
 step=[]
 for idx,(dx,dy,outward,inward) in enumerate([(1,0,8,128),(-1,0,128,8),(0,1,2,32),(0,-1,32,2)]):
  skip='next'+str(idx)
  step+=['2ab8',call(RM,'getClippingFlag',sig('I',L)),'11',outward,'7e',(0x9a,skip),
         '2a',bytes([3+dx,3+dy]),'03b6',offset,'4c2bb8',call(HC,'floor25',sig('Z',L)),(0x99,skip),
         '2bb8',call(RM,'getClippingFlag',sig('I',L)),'11',inward,'7e',(0x9a,skip),'04ac',skip+':']
 helper(c,'walkout25',sig('Z',L),2,step+['03ac'])
 # search all perimeter tiles of the destination's rotated hotspot. Terrain,
 # decorations, door frames, ladders and stairs all contribute to clipping.
 # Prefer the same approach side as the departure when possible.
 dist=call('java/lang/Math','abs','(I)I')
 ref=call(HC,'floor25',sig('Z',L)); walk=call(HC,'walkout25',sig('Z',L))
 helper(c,'land25',LAND,12,[
  '2b2cb6',call(HS,'getCurrentX','()I'),'2bb6',x,'642cb6',call(HS,'getCurrentY','()I'),'2bb6',y,'6403b6',offset,'4e',
  '0436042c',*hType,'b2',stair,(0xa6,'single'),'053604',
  'single:','013a0510633606033607',
  'next:','15071504',(0xa2,'end'),
  *sum(([*ops,'03b6',offset,'3a081908b8',ref,(0x99,'skip'+str(i)),
        '1908b8',walk,(0x99,'skip'+str(i)),
        '1908b6',x,'2ab6',loc,'b6',x,'64b8',dist,
        '1908b6',y,'2ab6',loc,'b6',y,'64b8',dist,'60360915091506',(0xa2,'skip'+str(i)),
        '19083a0515093606','skip'+str(i)+':'] for i,ops in enumerate([['2d150702'],['2d15071504'],['2d021507'],['2d15041507']])),[]),
  '840701',(0xa7,'next'),'end:','1905',(0xc6,'fail'),
  '2ab6',call(P,'getProperties',sig(E)),'1905b6',call(E,'setTeleportLocation',sig('V',L)),'b1',
  'fail:','2a13',c.string('There is no safe place to stand by the other end of these stairs.'),'b6',call(P,'sendMessage','(Ljava/lang/String;)V'),'b1'])
 # Native room positions can legitimately point one tile beyond an 8x8
 # grid. Always reject these before dereferencing the house arrays.
 helper(c,'validGrid25','(III)Z',3,[
   '1a',(0x9b,'bad'),'1a07',(0xa2,'bad'),'1b',(0x9b,'bad'),'1b1008',(0xa2,'bad'),
   '1c',(0x9b,'bad'),'1c1008',(0xa2,'bad'),'04ac','bad:','03ac'])
 # Bound additions against the whole house footprint, not only ground floor.
 # Allow filling holes inside a legacy oversize layout but never expanding it.
 getMin=call('java/lang/Math','min','(II)I');getMax=call('java/lang/Math','max','(II)I')
 helper(c,'bounds25',INSIDE,13,[
  '031b1cb8',call(HC,'validGrid25','(III)Z'),(0x99,'no'),
  '2ab6',call(P,'getHouseManager',sig(H)),'4e2d2ab6',call(H,'getMaximumDimension',sig('I',P)),'3604',
  '1008360502360610083607023608033609',
  'loop:','1509110100',(0xa2,'done'),
  '150910067c360a1509067c10077e360b150910077e360c',
  '2d150a150b150cb6',call(H,'hasRoomAt','(III)Z'),(0x99,'inc'),
  '1505150bb8',getMin,'36051506150bb8',getMax,'36061507150cb8',getMin,'36071508150cb8',getMax,'3608',
  'inc:','840901',(0xa7,'loop'),
  'done:','1b1505',(0xa1,'wide'),'1b1506',(0xa4,'height'),
  'wide:','15061bb8',getMax,'15051bb8',getMin,'641504',(0xa2,'no'),
  'height:','1c1507',(0xa1,'high'),'1c1508',(0xa4,'yes'),
  'high:','15081cb8',getMax,'15071cb8',getMin,'641504',(0xa2,'no'),
  'yes:','04ac','no:','03ac'])
 helper(c,'hasFloor25',sig('Z',H),2,[
  '033c','loop:','1b1040',(0xa2,'none'),
  '2ab6',getRooms,'06321b067c321b10077e32',(0xc7,'some'),
  '840101',(0xa7,'loop'),'none:','03ac','some:','04ac'])

 # Ordinary garden's dungeon entrance is decoration 5, outside 0..4 for
 # staircases. Both garden styles should attach a standard return staircase.
 helper(c,'linkIndex25',sig('I',HS),1,[
   '2a',*hType,'b2',stair,(0xa5,'same'),'04ac',
   'same:','2ab6',call(HS,'getDecorationIndex','()I'),'ac'])
def patch(entries):
 for cl in [H,HC,S,SB,BD,RT,BU]:
  key=cl+'.class';raw=entries[key]
  if cl in PIN:assert hashlib.sha256(raw).hexdigest().upper()==PIN[cl],key
  c=Mod(raw);call=c.call
  if cl==HC:navigation(c)
  elif cl==S:
   # Determine room data from the clicked object. Do not use a bystander's
   # chunk when standing on the other side of a room boundary.
   change(c,'climb',0,4,'2db6003e','2ab60027')
   ar=c.codes['climb'][0]
   assert c.utf8[u2(raw,ar-6)]==b'climb'
   c.mods.append((ar-6,ar-4,u(c.utf('move25'))))
   sign=sig('V',P,'I',H,O)
   c.method('climb',sign,['2a1b2c2db8',call(HC,'canTravel25',VALID),(0x99,'stop'),
     '2a1b2c2db8',call(S,'move25',sign),'b1','stop:','2a13',c.string('These stairs do not lead that way.'),'b6',call(P,'sendMessage','(Ljava/lang/String;)V'),'b1'],10,4)
   change(c,'climb',303,312,b'\x2a\x19\x0a\x19\x0c\xb8'+u(call(HC,'land25',LAND)))
   for pos in [339,348,357]:change(c,'handle',pos,pos+4,'2cb6'+u(call('core/game/node/Node','getLocation',sig(L))).hex(),'2bb60027')
  elif cl==SB:
   change(c,'handle',539,542,b'\xb8'+u(call(HC,'linkIndex25',sig('I',HS))),'b60026')
  elif cl==RT:change(c,'getStairs',72,73,'08','07')
  elif cl==H:
   change(c,'isInDungeon',8,11,b'\xb8'+u(call(HC,'currentHouse',NOW)),'b60054')
   for method,n in [('hasRoomAt',4),('hasExit',5)]:
    # Keep the native exit index convention (north == index 3).
    tail=['2a1b1c1db6',call(H,'room25',sig(RT,'I','I','I')),(0xc6,'no'),'2a1b1c1db6',call(H,'room25',sig(RT,'I','I','I'))]
    if method=='hasRoomAt':tail+=['b6',call(RT,'getProperties',sig(RP)),'b6',call(RP,'isRoof','()Z'),(0x9a,'no'),'04ac']
    else:tail+=['b6',call(RT,'getExits','()[Z'),'1904b6',call(R+'Direction','toInteger','()I'),'0660077033ac']
    c.replace(method,tail+['no:','03ac'],n)
   c.method('room25',sig(RT,'I','I','I'),['1b1c1db8',call(HC,'validGrid25','(III)Z'),(0x99,'bad'),'2ab6',call(H,'getRooms','()[[['+ob(RT)),'1b321c321d32b0','bad:','01b0'],1,4)
   # A physical dungeon region may be left over when deleting the final
   # basement room. Regenerate the flag from saved slots on each rebuild.
   c.method('needsDungeon25','()Z',[
     '2ab8',call(HC,'hasFloor25',sig('Z',H)),(0x99,'none'),
     '2a04b5',field(c,H,'hasDungeon','Z'),'04ac',
     'none:','2a03b5',field(c,H,'hasDungeon','Z'),'2a01b5',field(c,H,'dungeonRegion',ob(D)),'03ac'],2,1)
   change(c,'construct',40,43,b'\xb7'+u(call(H,'needsDungeon25','()Z')),'b60086')
  elif cl==BD:
   c.replace('inBounds',['2ab400082ab4001e2ab4001fb8',call(HC,'bounds25',INSIDE),'ac'],1)
  elif cl==BU:
   # Replace the two rotation-only comparisons with style-safe, nonwrapping
   # comparisons. Existing null checks, updates and rendering remain intact.
   for method,pos,end,last,locs in [('setDecoration',154,166,432,[12,9,11]),('removeDecoration_2',134,146,336,[10,7,9])]:
    obj,src,dst=locs
    guarded=bytes([0x2c,0x19,obj,0x15,src,0x15,dst,0xb8])+u(call(HC,'sameFlight25',SAME))+b'\x99'+u(last-(pos+5))
    change(c,method,pos-5,end,guarded)
  entries[key]=c.emit()

if __name__=='__main__':
 import zipfile,pathlib
 with zipfile.ZipFile('Lab/game/server.jar') as f:entries={n:f.read(n) for n in f.namelist()}
 patch(entries)
 with zipfile.ZipFile('Lab/game/patched.jar','w',zipfile.ZIP_DEFLATED,compresslevel=1) as f:
  for n,v in entries.items():f.writestr(n,v)

