from factory import *
def inspect(baseline,replacement):
 with ZipFile(baseline)as before, ZipFile(replacement)as after:
  assert before.namelist()==after.namelist()
  diff=[n for n in after.namelist() if before.read(n)!=after.read(n)]
  assert diff==[SCRIPT],diff
  def sections(z):
   data=z.read(SCRIPT)
   start=data.index(b'function findPortal14(')
   end=data.index(b'function approachPortal14(',start)
   return data[:start],data[start:end],data[end:]
  pre,old,post=sections(before)
  head,new,tail=sections(after)
  assert pre==head and post==tail and old!=new
  print(replacement.name,len(old),len(new),digest(new),flush=True)
  print(new.decode('utf8'),flush=True)
  return digest(new)
def verify(a,b):
 assert sha(C/'candidate.jar')==a.upper() and sha(C/'nogp.jar')==b.upper()
 assert sha(D/'candidate.jar')=='BA9628D83A643D9C4F434AE26CEE9299F73BAD503FD701E14C136DC5592E608B'
 assert sha(D/'nogp.jar')=='AC2CC19E3B8BAD3B788498222F180B3A2E78A0FF1BF70140E3A0AD5BAF7D04B5'
 assert inspect(D/'candidate.jar',C/'candidate.jar')==inspect(D/'nogp.jar',C/'nogp.jar')
 for v in VERSIONS:
  assert sha(OUT/v/'client.jar')==sha(workspace/'revision/dest'/v/'client.jar')
 print('Validated the updated C3 candidate and unchanged V3, V4R1 and V4R2 clients.',flush=True)
if __name__=='__main__':verify(*sys.argv[1:])