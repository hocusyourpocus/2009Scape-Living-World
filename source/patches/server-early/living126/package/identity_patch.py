"""Identity allocation guard for the supported installed local server."""
import struct
PAIRS=[
# Native persistent registry: real Java map rather than JS dynamic keys.
(b'array=map.values().toArray(),all={},old=active',b'array=map.values().toArray(),all=new java.util.HashMap(),old=active'),
(b'if(a&&a.isActive())all[nick(a)]=a',b'if(a&&a.isActive())all.put(v11.identityKey(a.getUsername()),a)'),
(b'(all[name]||map.containsKey(name)||map.get(orig)!==r.pulse)',b'(all.containsKey(v11.identityKey(name))||map.containsKey(name)||map.get(orig)!==r.pulse)'),
(b'delete all[orig];all[name]=b',b'all.remove(v11.identityKey(orig));all.put(v11.identityKey(name),b)'),
# Resident profiles: one saved-name set, no duplicate active profile allocation.
(b'var town=S.town||(S.town=[]),seen={}',b'var town=S.town||(S.town=[]),seen=null'),
(b'town.concat(S.workers).forEach(function(w){seen[w.name.toLowerCase()]=1})',b'seen=v11.savedNames(S)'),
(b'if(seen[name.toLowerCase()])continue\n seen[name.toLowerCase()]=1',b'if(seen.contains(v11.identityKey(name))||v11.nameOccupied(name))continue\n seen.add(v11.identityKey(name))'),
(b'while(residents[i]||reserved[i]||volunteers[i]>age)i++',b'while(i<list.length&&(residents[i]||reserved[i]||volunteers[i]>age||v11.nameOccupied(list[i].name)))i++'),
# Native game crew matching: never assign a town record to an already managed actor,
# nor allocate the same profile to a second actor within a batch.
(b'var candidates=[],present={},it=Repo.getPlayers().iterator(),slots=[[],[],[]],names={}',b'var candidates=[],present=new java.util.HashSet(),it=Repo.getPlayers().iterator(),slots=[[],[],[]],names=new java.util.HashSet()'),
(b'reserved[v.i]=true;present[v.b.getUid()]=true;headcounts',b'reserved[v.i]=true;present.add(java.lang.Integer.valueOf(v.b.getUid()));headcounts'),
(b'names[nick(b)]=true\n if(!(b instanceof AI)||present[b.getUid()])continue',b'names.add(v11.identityKey(b.getUsername()))\n if(!(b instanceof AI)||present.contains(java.lang.Integer.valueOf(b.getUid())))continue'),
(b'if(b instanceof PC1)slots[1].push(b)\n else if(b instanceof PC2)slots[2].push(b)',b'if(b instanceof PC1){if(!v11.managedName(b))slots[1].push(b)}\n else if(b instanceof PC2){if(!v11.managedName(b))slots[2].push(b)}'),
(b'if(cape&&(cape.getId()===4041||cape.getId()===4042))slots[0].push(b)',b'if(cape&&(cape.getId()===4041||cape.getId()===4042)&&!v11.managedName(b))slots[0].push(b)'),
(b'!names[w.name.toLowerCase()]&&slots[w.game].length',b'!names.contains(v11.identityKey(w.name))&&slots[w.game].length'),
(b'var w=last.town[i],b=slots[w.game].pop()\n if(!b)return\n nameField.set(b,new java.lang.String(w.name));b.getAppearance().sync()',b'var w=last.town[i],b=slots[w.game].pop()\n if(!b||v11.managedName(b)||names.contains(v11.identityKey(w.name))||v11.nameOccupied(w.name,b))return\n names.add(v11.identityKey(w.name));nameField.set(b,new java.lang.String(w.name));b.getAppearance().sync()'),
# Fixed saved crew names should be temporarily unavailable rather than overwritten.
(b'if(pathBudget<1||newLimit<1)return\n newLimit--\n pathBudget--\n var start=spot(path[0]),b=new AI(start)',b'if(pathBudget<1||newLimit<1||v11.nameOccupied(w.name))return\n newLimit--\n pathBudget--\n var start=spot(path[0]),b=new AI(start)'),
(b'var b=new AI(new L(xy[0],xy[1],0))\n if(!w){var name=String(b.getUsername()).slice(0,12);',b'if(w&&v11.nameOccupied(w.name))return\n var b=new AI(new L(xy[0],xy[1],0))\n if(!w){var name=v11.freshName(b);'),
(b"var id=k+'_'+i,w=last.lw5.bots[id],a=points5[k],b=new AI",b"var id=k+'_'+i,w=last.lw5.bots[id],a=points5[k];if(w&&v11.nameOccupied(w.name))return;var b=new AI"),
(b'if(!w){var n=String(b.getUsername()).slice(0,12);w=last.lw5.bots[id]',b'if(!w){var n=v11.freshName(b);w=last.lw5.bots[id]'),
]
def apply(data):
    n=struct.unpack_from('>H',data,8)[0];p=10;i=1;out=[data[:10]];hits=[0]*len(PAIRS)
    while i<n:
        a=p;t=data[p];p+=1
        if t==1:
            l=struct.unpack_from('>H',data,p)[0];p+=2;v=data[p:p+l];p+=l
            for j,(old,new) in enumerate(PAIRS):
                h=v.count(old)
                if h:hits[j]+=h;v=v.replace(old,new)
            if len(v)>65535:raise ValueError('Oversize modified constant')
            out.extend((b'\x01'+struct.pack('>H',len(v)),v))
        else:
            p+={3:4,4:4,5:8,6:8,7:2,8:2,9:4,10:4,11:4,12:4,15:3,16:2,17:4,18:4,19:2,20:2}[t]
            out.append(data[a:p])
            if t in (5,6):i+=1
        i+=1
    if hits!=[1]*len(PAIRS):raise ValueError('Identity patch anchor mismatch '+str(hits))
    return b''.join(out)+data[p:]
