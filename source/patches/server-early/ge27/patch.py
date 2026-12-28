"""Native Grand Exchange integration for the V10.7 local server.
Preserve normal settlement, offer records, GE collection box and client responses.
"""
from pathlib import Path
import runpy,hashlib,struct
tools=runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))
Mod,u,u2,u4,i4=(tools[n] for n in ['Mod','u','u2','u4','i4'])
K='content/global/handlers/iface/ge/StockMarket'
C=K+'$Companion'
P='core/game/node/entity/player/Player'
D='core/game/node/entity/player/info/PlayerDetails'
I='core/game/node/item/Item'
V='core/game/container/Container'
G='core/game/ge/GrandExchange'
GC=G+'$Companion'
E='core/game/ge/OfferState'
O=G+'Offer'
R=G+'Records'
W='core/game/system/MoneyPouch'
A='core/api/ContentAPIKt'
L=lambda x:'L'+x+';'
S=L('java/lang/String')
PO=L(P)+L(O)
change='('+L(P)+'I'+S+')Z'
def rename(c,name):
    p=c.mc+2
    for j in range(u2(c.r,c.mc)):
        if c.utf8[u2(c.r,p+2)]==name.encode():
            newname=name+'Body27'
            sig=c.utf8[u2(c.r,p+4)].decode()
            assert u2(c.r,p)==17
            c.mods.append((p,p+4,u(18)+u(c.utf(newname))))
            return newname,sig
        size=u2(c.r,p+6)
        p+=8
        for _ in range(size): p+=6+u4(c.r,p+2)
    raise ValueError(name)

def edit(c,name,start,stop,code):
    a,_,raw=c.codes[name]
    out=b''.join(x if isinstance(x,bytes) else u(x) if isinstance(x,int) else bytes.fromhex(x) for x in code)
    assert len(out)==stop-start, (name,len(out),stop-start)
    c.mods.append((a+14+start,a+14+stop,out))

def klass(c,k):return c.add(b'\7'+u(c.utf(k)))
def field(c,cls,name,typ):
    return c.add(b'\11'+u(klass(c,cls))+u(c.add(b'\14'+u(c.utf(name))+u(c.utf(typ)))))

def fresh(c):
    call=c.call
    # Both the GE and the bank collection box use the same server handlers.
    # Validate BOTH withdrawal cells, preventing an older snapshot from
    # restoring an already collected balance in the opposite cell.
    uid=call(O,'getUid','()J')
    owner=call(O,'getPlayerUID','()I')
    state=call(O,'getOfferState','()'+L(E))
    enc=call(O,'access$encodeWithdraw','('+L(O)+')'+S)
    c.method('sameOffer27','('+L(O)*2+')Z',[
        '2b',(0xc6,'no'),'2ab6',uid,'2bb6',uid,'94',(0x9a,'no'),
        '2ab6',owner,'2bb6',owner,(0xa0,'no'),
        '2ab6',state,'2bb6',state,(0xa6,'no'),
        '2ab8',enc,'2bb8',enc,'b6',call('java/lang/String','equals','(Ljava/lang/Object;)Z'),'ac',
        'no:','03ac'],10,2)
    c.method('currentOffer27','('+PO+')Z',[
        '2b',(0xc6,'no'),'2ab6',call(P,'getDetails','()'+L(D)),'b6',call(D,'getUid','()I'),
        '2bb6',owner,(0xa0,'no'),'2bb6',uid,'0994',(0x9e,'no'),
        '2bb2',field(c,G,'Companion',L(GC)),'2bb6',uid,'b8',
        call(GC,'access$getOfferByUid','('+L(GC)+'J)'+L(O)),'b8',
        call(K,'sameOffer27','('+L(O)*2+')Z'),'ac','no:','03ac'],9,2)

def safe_dispatch(c):
    # If database insertion throws before a player order exists, return
    # false to the escrow owner so the purchase can be rolled back.
    # An assigned UID is already durable, even if visualization fails.
    call=c.call
    b=b'\xb2'+u(field(c,G,'Companion',L(GC)))+b'\x2a\x2b\xb6'+u(call(GC,'dispatch','('+PO+')Z'))+b'\xac'
    catch=klass(c,'java/lang/Exception')
    handler=b'\xb6'+u(call('java/lang/Throwable','printStackTrace','()V'))+b'\x03\xac'
    table=u(1)+u(0)+u(len(b)-1)+u(len(b))+u(catch)
    frames=u(1)+bytes([64+len(b),7])+u(catch)
    body=u(3)+u(2)+i4(len(b+handler))+b+handler+table+u(1)+u(c.utf('StackMapTable'))+i4(len(frames))+frames
    c.added.append(u(10)+u(c.utf('sendBuy27'))+u(c.utf('('+PO+')Z'))+u(1)+u(c.utf('Code'))+i4(len(body))+body)

def orders(c):
    call=c.call
    fresh(c)
    safe_dispatch(c)
    abort,sig=rename(c,'abortOffer')
    c.method('abortOffer',sig,['2b2cb8',call(K,'currentOffer27','('+PO+')Z'),(0x99,'no'),
              '2a2b2cb7',call(K,abort,sig),'no:','b1'],17,3)
    confirm,sig=rename(c,'confirmOffer')
    raw=c.codes['confirmOffer'][2]
    assert len(raw)==470 and raw[363:372].hex()=='2b1103e31504b80122'
    # Keep native price and overflow checks before payment. Reject stale
    # confirmations before deducting either offered items or coins.
    c.method('confirmOffer',sig,[
        '2c',(0xc6,'invalid'),'1d',(0x9b,'invalid'),'1d1006',(0xa2,'invalid'),
        '2cb6',call(O,'getUid','()J'),'0994',(0x9a,'invalid'),
        '2cb6',call(O,'getOfferState','()'+L(E)),'b2',field(c,E,'PENDING',L(E)),(0xa6,'invalid'),
        '2cb6',call(O,'getAmount','()I'),(0x9e,'invalid'),
        '2cb6',call(O,'getItemID','()I'),(0x9e,'invalid'),
        '2cb6',call(O,'getItemID','()I'),'1103e3',(0x9f,'invalid'),
        '2bb8',call(R,'getInstance','('+L(P)+')'+L(R)),'b6',call(R,'getOfferRecords','()['+L(R+'$OfferRecord')),
        '1d32',(0xc7,'invalid'),'2a2b2c1db7',call(K,confirm,sig),'b0','invalid:',raw[341:352]],17,4)
    # Pay before publishing the buy. Use the exact pre-order split if a
    # rejected dispatch needs to return escrow, including with auto off.
    coins=call(A,'amountInInventory','('+L(P)+'I)I')
    c.method('returnEscrow27','('+L(P)+'I)V',[
        '1b',(0x9e,'end'),'2ab6',call(P,'getInventory','()'+L(V)),
        'bb',klass(c,I),'591103e31bb7',call(I,'<init>','(II)V'),
        'b6',call(V,'add','('+L(I)+')Z'),(0x9a,'end'),
        'bb',klass(c,'java/lang/IllegalStateException'),'5913',c.string('GE reversal did not fit'),
        'b7',call('java/lang/IllegalStateException','<init>','('+S+')V'),'bf',
        'end:','b1'],10,2)
    reserve='('+PO+'I'+S+'I)Z'
    c.method('reserve27',reserve,[
        '2a1c13',c.string('GE purchase'),'b8',call(W,'take',change),(0x99,'no'),
        '2a2bb8',call(K,'sendBuy27','('+PO+')Z'),(0x99,'verify'),
        '2ab6',call(P,'isArtificial','()Z'),(0x9a,'done'),
        'verify:','2bb6',call(O,'getUid','()J'),'0994',(0x9d,'done'),
        '2a2db8',call(W,'restore','('+L(P)+S+')V'),
        '2a15042a1103e3b8',coins,'64b8',call(K,'returnEscrow27','('+L(P)+'I)V'),
        'no:','03ac',
        'done:','2a13',c.string('ge-temp'),'b6',call(P,'removeAttribute','('+S+')V'),'04ac'],10,5)
    # if (amount <= available) goto 400
    edit(c,'confirmOffer',363,375,['15042bb8',call(W,'available','('+L(P)+')I'),'000000a4001c'])
    # A success jumps to the original native success response at 440.
    edit(c,'confirmOffer',400,440,['2b2c15042bb8',call(W,'snapshot','('+L(P)+')'+S),
          '2b1103e3b8',coins,'b8',call(K,'reserve27',reserve),'9a0016',bytes(8),raw[341:352]])

def collect(c):
    call=c.call
    old,sig=rename(c,'withdraw')
    raw=c.codes['withdraw'][2]
    assert len(raw)==323 and raw[153:162].hex()=='2b1905b800c0990019'
    # The native lookup switch silently clears the collection cell on
    # unrecognized actions. Ignore such clicks as well as stale claim windows.
    c.method('withdraw',sig,[
        '1d',(0x9b,'end'),'1d04',(0xa3,'end'),
        '150411009b',(0x9f,'op'),'15041100c4',(0xa0,'end'),
        'op:','2b2cb8',call(K,'currentOffer27','('+PO+')Z'),(0x99,'end'),
        '2a2b2c1d1504b7',call(C,old,sig),'end:','b1'],49,5)
    pay='('+L(P)+L(I)+L(O)+')Z'
    amt=call(I,'getAmount','()I')
    give=call(W,'give',change)
    c.method('claim27',pay,[
        '2bb6',amt,(0x9e,'reject'),'2bb6',call(I,'getId','()I'),'1103e3',(0xa0,'items'),
        '2cb6',call(O,'getSell','()Z'),(0x99,'refund'),
        '2a2bb6',amt,'13',c.string('GE sale'),'b8',give,'ac',
        'refund:','2a2bb6',amt,'13',c.string('GE refund'),'b8',give,'ac',
        'items:','2a2bb8',call(A,'hasSpaceFor','('+L(P)+L(I)+')Z'),(0x99,'reject'),
        '2ab6',call(P,'getInventory','()'+L(V)),'2bb6',call(V,'add','('+L(I)+')Z'),'ac',
        'reject:','03ac'],10,3)
    edit(c,'withdraw',153,184,['2b19052cb8',call(C,'claim27',pay),'990018',bytes(18),'a70018'])
    # Notes also need to succeed before clearing the underlying claim.
    edit(c,'withdraw',128,132,['009a004c'])

def patch(entries):
    for name,sha,fn in [
        (K,'2E2A58A12295D690636C06F1A7AB212FF6E43A256363B0D539241AD95BE76309',orders),
        (C,'A35F95551D985B18F3D9C610053EA31E98C4385E8346D1A7F62F6C8EFACA3682',collect)]:
        key=name+'.class'
        assert hashlib.sha256(entries[key]).hexdigest().upper()==sha
        c=Mod(entries[key]);fn(c)
        entries[key]=c.emit()

if __name__=='__main__':
    import zipfile
    root=Path(__file__).resolve().parent
    base=root.parent/'zip26/Source/V10.7.jar'
    with zipfile.ZipFile(base) as z:
        data={k+'.class':z.read(k+'.class') for k in [K,C]}
    patch(data)
    for k,v in data.items():
        (root/('New'+Path(k).name)).write_bytes(v)

