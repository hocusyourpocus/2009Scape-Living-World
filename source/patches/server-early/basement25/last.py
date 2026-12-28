from pathlib import Path
p=Path('navigation25.py')
s=p.read_text()
i=s.index('  elif cl==SB:')
s=s[:i]+"""   # Never treat the basement array's index (3) as a storey above 2.
   method='lambda$handle$0';ar=c.codes[method][0]
   assert c.utf8[u2(raw,ar-6)]==method.encode()
   c.mods.append((ar-6,ar-4,u(c.utf('remove25'))))
   sign=sig('V',P,'I','I','I',P,'I')
   c.method(method,sign,['150505',(0xa0,'ok'),'1d05',(0xa1,'ok'),
      '2a13',c.string('There is no room above this floor.'),'b6',call(P,'sendMessage','(Ljava/lang/String;)V'),'b1',
      'ok:','2a1b1c1d19041505b8',call(S,'remove25',sign),'b1'],4106,6)
"""+s[i:]
s=s.replace("  elif cl==RT:change(c,'getStairs',72,73,'08','07')", """  elif cl==RT:change(c,'getStairs',72,73,'08','07')
  elif cl==C+'RemovalDialogue':
   # Room support applies on both lower storeys. Preserve the existing
   # warning and the rest of the removal confirmation code.
   code=c.codes['handle'][2]
   assert code[12:19].hex()=='2ab400099a0036' and code[39:45].hex()=='b6001f99001c'
   change(c,'handle',12,45,b'\\x2a\\xb4\\x00\\x0a\\x2a\\xb4\\x00\\x09\\x2a\\xb4\\x00\\x06\\xb8'+u(call(HC,'support25',sig('Z',P,'I','[I')))+b'\\x00'*18+b'\\x99'+u(70-42))""")
s=s.replace("for cl in [H,HC,S,SB,BD,RT,BU]", "for cl in [H,HC,S,SB,BD,RT,BU,C+'RemovalDialogue']")
s=s.replace(" # Native room positions", """ helper(c,'support25',sig('Z',P,'I','[I'),3,[
    '1b05',(0xa2,'no'),'2ab6',call(P,'getHouseManager',sig(H)),'1b04602c032e2c042eb6',call(H,'hasRoomAt','(III)Z'),'ac',
    'no:','03ac'])
 # Native room positions""")
p.write_text(s)

