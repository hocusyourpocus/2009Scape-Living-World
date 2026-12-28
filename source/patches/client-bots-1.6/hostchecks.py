from factory import *
import importlib.util
def gp():
 spec=importlib.util.spec_from_file_location("gp16",C/'gp/build.py')
 b=importlib.util.module_from_spec(spec);spec.loader.exec_module(b);return b
def source_checks(jar):
 s=(V4J/'server/tests/lw4/server/OfflineChecks.java').read_text(encoding='utf8')
 with ZipFile(jar)as z:
  actual=gp().controller(z.read(CONTROL)).decode('utf8')
 prefix='var purse27=J(';tail='purse27.handler=new Bridge()'
 assert actual.count(prefix)==actual.count(tail)==1
 active=actual[actual.index(prefix):actual.index(tail)+len(tail)]+'\n})();'
 assert 'manual16' in active and 'cap=100000000000000' in active
 # The old constant-pool reader returned an inactive legacy copy in R2. Preserve all checks and inject the live handler.
 s=s[:s.index('    // Read only the bundled V12.8')]+'    static String isolatedPouch(boolean menu){return '+json.dumps(active)+';}\n'+s[s.index('    static javax.script.ScriptEngine loadEconomy'):]
 def edit(old,new):
  nonlocal s
  assert s.count(old)==1,old
  s=s.replace(old,new)
 edit('coins[0]=Integer.MAX_VALUE;',r'''p.setAttribute("money-pouch27","{\"v\":1,\"gp\":2147483647,\"collect\":true,\"log\":[]}");
        coins[0]=Integer.MAX_VALUE;''')
 edit('blocked[0]=false; coins[0]=123;',r'''blocked[0]=false; coins[0]=123;
        p.setAttribute("money-pouch27","{\"v\":1,\"gp\":123,\"collect\":true,\"log\":[]}");''')
 edit('LWV4|P|2147483647|LOCK|1','LWV4|P|-1|LOCK|0')
 assert s.count('LWV4|P|530|LOCK|0')==2
 s=s.replace('LWV4|P|530|LOCK|0','LWV4|P|-1|LOCK|0')
 edit('check("over cap blocked",!MoneyPouch.deposit(p,1)&&MoneyPouch.balance(p)==Integer.MAX_VALUE);',r'''
        check("legacy stack threshold crosses exactly",MoneyPouch.deposit(p,1)&&MoneyPouch.balanceLong(p)==2147483648L);
        check("legacy access stays bounded",MoneyPouch.balance(p)==Integer.MAX_VALUE);
        check("owner display shows pouch only",ServerV4.balance(p).equals("LWV4|P|2147483648|OK|0"));
        check("private request reports the separate ownership total",MoneyPouch.process(p,new String[]{"gp16","80344517"}).equals("LW16|P|2147483648|2147484167|OK|80344517"));
        p.getInventory().clear();
        for(long amount:new long[]{2147483648L,99999999999999L,100000000000000L}){
          MoneyPouch.restore(p,"{\"v\":1,\"gp\":"+amount+",\"collect\":true,\"log\":[]}");
          check("exact private read "+amount,ServerV4.balance(p).equals("LWV4|P|"+amount+"|OK|1"));
          int before=p.messages.size();
          ServerV4.tick(p);ServerV4.tick(p);
          check("owner gets one refresh "+amount,p.messages.size()==before+1&&p.messages.get(before).equals("LWV4|P|"+amount+"|OK|1"));
          check("F6 private response "+amount,MoneyPouch.process(p,new String[]{"gp16","80344517"}).equals("LW16|P|"+amount+"|"+amount+"|OK|80344517"));
        }
        check("over cap blocked",!MoneyPouch.give(p,1,"income")&&MoneyPouch.balanceLong(p)==100000000000000L);
        p.getBankPinManager().setUnlocked(false);
        check("stationary PIN after refresh",MoneyPouch.process(p,new String[]{"gp16","80344518"}).equals("LW16|P|-1|-1|PIN|80344518"));
        p.getBankPinManager().setUnlocked(true);
        ServerV4.logout(p);int silent=p.messages.size();ServerV4.tick(p);check("no legacy message after logout",silent==p.messages.size());
        ServerV4.command(p,"lwv4hello");check("resubscribed owner receives current cap",p.messages.size()==silent+1&&p.messages.get(silent).equals("LWV4|P|100000000000000|OK|1"));
        ''')
 return s, digest(active.encode('utf8'))
def hostchecks(jar):
 with tempfile.TemporaryDirectory(dir=K)as d:
  folder=Path(d);test=folder/'OfflineChecks.java';source,marker=source_checks(jar)
  test.write_text(source,encoding='utf8')
  javac(test,cp=jar,out=folder)
  msg=java('lw4.server.OfflineChecks',cp=f'{folder};{jar}',cwd=folder)
  lines=[s for s in msg.splitlines() if s.startswith('OK ')]
  assert f'PASS {len(lines)} offline assertions' in msg
  return dict(checks=lines,handler=marker,archive=sha(jar))
if __name__=='__main__':
 for ver in ('V4R1','V4R2'):
  print(ver,flush=True);dump(K/(ver+'-offline.json'),hostchecks(OUT/ver/'check.jar'))
