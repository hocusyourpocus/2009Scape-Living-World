"""Money pouch support in the server's native GP shop. Anchor to V10.7."""
from pathlib import Path
import hashlib, runpy
Mod = runpy.run_path(str(Path(__file__).resolve().parents[1]/'tab24'/'patch.py'))['Mod']
SHOP='core/game/shops/Shop'
ITEM='core/game/node/item/Item'
P='Lcore/game/node/entity/player/Player;'
I='L'+ITEM+';'
C='Lcore/game/container/Container;'
M='core/game/system/MoneyPouch'
def patch(entries):
    raw=entries[SHOP+'.class']
    assert hashlib.sha256(raw).hexdigest()=='25d4c1bf21481c61a32a27b42b15bf7a37af4749e67fde1c915ee311868a5270'
    c=Mod(raw)
    def helper(name,sig,code,locals):
        c.method(name,sig,code,10,locals)
        return c.call(SHOP,name,sig)
    def edit(name,start,stop,*ops):
        a,z,b=c.codes[name]
        payload=c.code(ops)[14:-12] # Code attribute with zero labels
        assert len(payload)<=stop-start, (name,start,stop,len(payload))
        c.mods.append((a+14+start,a+14+stop,payload.ljust(stop-start,b'\x00')))
    amount='b60193';itemid='b601ce';inv='2ab601e9';gp='1103e3'
    avail=c.call(M,'available','('+P+')I')
    take=c.call(M,'take','('+P+'ILjava/lang/String;)Z')
    give=c.call(M,'give','('+P+'ILjava/lang/String;)Z')
    room=c.call(M,'room','('+P+')I')
    stack=c.call('core/cache/def/impl/ItemDefinition','isStackable','()Z')
    remove=c.call('core/game/container/Container','remove','('+I+')Z')
    # Item.setAmount clamps negatives to zero. Keep that sentinel sticky in
    # per-item repricing loops so an oversized total can never wrap to a bargain.
    for op,ins,spots in [('Add','61',[('buy',513),('sell',592)]),
                         ('Mul','69',[('buy',426),('buy',532),('sell',469),('sell',611)])]:
        calc=helper('safe'+op+'27','('+I+'II)V',[
          '1b',(0x9e,'bad'),'1c',(0x9e,'bad'),
          '1b851c85',ins,'1302398594',(0x9d,'bad'),
          '2a1b1c', '60' if ins=='61' else '68','b60196b1',
          'bad:','2a03b60196b1'],3)
        for name,pos in spots:
            assert c.codes[name][2][pos:pos+4].hex()==('60' if ins=='61' else '68')+'b60196'
            edit(name,pos,pos+4,'b8',calc)
    # Price one unit even when no bag slot is currently free. Only sell it if
    # the full last stack of currency will be spent, freeing a slot.
    clamp=helper('atLeastOne27','('+C+I+')I',['2a2bb6025904b8',c.call('java/lang/Math','max','(II)I'),'ac'],2)
    edit('buy',215,218,'b8',clamp)
    afford=helper('canPay27','('+P+'II)Z',[
      '1c',(0x9e,'no'),'1b',gp,(0xa0,'other'),
      '2ab8',avail,'1c',(0xa1,'no'),'04ac',
      'other:','2a1b1cb80273ac','no:','03ac'],3)
    charge=helper('charge27','('+P+I+I+')Z',[
      '2a2cb8027b',(0x9a,'pay'),
      '2c',amount,'04',(0xa0,'no'),
      '2bb60193130239',(0x9f,'no'), # a saturated balance need not be exact
      '2cb601bcb6',stack,(0x99,'slot'),inv,'2c',itemid,'b60206',(0x9a,'no'),
      'slot:',inv,'2b',itemid,'b60206',(0x9e,'no'),
      '2b',itemid,gp,(0xa0,'physical'),
      '2ab8',avail,'2b',amount,(0xa0,'no'),(0xa7,'pay'),
      'physical:',inv,'2b',itemid,'b602062b',amount,(0xa0,'no'),
      'pay:','2b',itemid,gp,(0xa0,'other'),
      '2a2b',amount,'13',c.string('Shop purchase'),'b8',take,'ac',
      'other:',inv,'2bb6',remove,'ac','no:','03ac'],3)
    # Do not debit and then refund into a different container on capacity denial.
    edit('buy',547,550,'b8',afford)
    edit('buy',553,565)
    edit('buy',579,607,'2b19081907b8',charge,'9a0029') # ifne ->628, else native space denial
    # The old branch on a failed withdrawal reported success to game events.
    # Validate stock room (including the unnoted id) and credit once before
    # changing shop stock. Restore the sold item if a payout was refused.
    settle=helper('settle27','('+P+I+I+C+'I)Z',[
      '2d',(0xc6,'no'),'2b',amount,(0x9e,'no'),'2c',amount,(0x9e,'no'),
      '2dbb015559150404b7015eb602592b',amount,(0xa1,'no'),
      '2c',itemid,gp,(0xa0,'remove'),
      '2ab8',room,'2c',amount,(0xa2,'remove'),
      # A sale can create a free GP slot if the sold item disappears.
      inv,gp,'b60206',(0x9a,'no'),
      '2bb601bcb6',stack,(0x99,'remove'),inv,'2b',itemid,'b602062b',amount,(0xa0,'no'),
      'remove:',inv,'2bb6',remove,(0x99,'no'),
      '2c',itemid,gp,(0xa0,'other'),
      '2a2c',amount,'13',c.string('Shop sale'),'b8',give,(0x9a,'yes'),(0xa7,'undo'),
      'other:','2a2cb8027b',(0x99,'undo'),inv,'2cb60161',(0x9a,'yes'),
      'undo:',inv,'2bb6016157','no:','03ac','yes:','04ac'],5)
    edit('sell',615,636,'2b190519091908150ab8',settle,'9a0031') # ifne ->676
    explain=helper('explainSale27','('+P+I+')V',[
      '2b',amount,(0x9d,'space'),
      '2a13',c.string('The shop cannot pay for that quantity. You keep your items.'),'b8025db1',
      'space:','2a13',c.string('Not enough room to complete this sale.'),'b8025db1'],2)
    edit('sell',636,662,'2b1909b8',explain)
    edit('sell',761,780)
    entries[SHOP+'.class']=c.emit()

