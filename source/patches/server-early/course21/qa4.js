var bob=new AI(start(24))
print('bob',bob.isActive(),bob.getAttribute('brim-tag'),bob.getLocation())
for each(var m in Java.from(bob.getLocks().getClass().getMethods()))if(String(m.getName()).match(/lock|walk|movement/i))print(m)
for each(var m in Java.from(bob.getWalkingQueue().getClass().getMethods()))if(String(m.getName()).match(/add|path|clear/i))print(m)
for(var i=0;i<5;i++){advance(1);print('bob',bob.isActive(),bob.getAttribute('brim-tag'),bob.getLocation())}
