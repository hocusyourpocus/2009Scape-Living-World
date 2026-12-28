advance(4);command('castlewars 12');advance(5);command('inspect');var m=bob.getAttribute('testmatch')
print('START',bob.getLocation(),bob.getInterfaceManager().getOverlay(),m)
for(var j=0;j<28;j++){advance(20);command('status');if(!G.rule)break}
command('stop');advance(4);clean();home()
