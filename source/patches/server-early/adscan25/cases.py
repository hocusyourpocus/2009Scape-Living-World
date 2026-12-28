exec(open('sales.py').read().split('for c,a in cfg')[0])
orig=list(strings(cfg))
ads=['Selling bronze arrows. Right-click Trade with me.','Anyone selling supplies?','Doubling money','Doubling Money!','Doubling moneyy','flash2:wave:Selling sharks','red:shake:WTS rune ore','WtB coal','Selling planks 50gp','Trading runes, Sample deals are the fairest','B sale at Varrock','Trade me now','For sale 20 lobsters', 'Anyone wanna buy my stuff?', 'Hey Sample, let\'s barter; your herbs for my potions?']
other=['Right-click Trade with me for willow stock.','Right-click Trade with me to see my prices.','Choose Trade with and I will show you what I need.',"I need to sell some stuff on the ge","Wonder how much oak goes for now.",'Panic sell!','Buying runes from Aubury is decent money','Might wait for a better price.','Checking the market for a bit.','Taking the long way back.','I need to go to the GE','I have so many logs to sell lol','Payed 1k','Enjoy']
exp=[bool(pat.search(s)) for s in orig]
print(len(orig),sum(exp))
code='var pat=Java.type("java.util.regex.Pattern").compile('+json.dumps(pat.pattern)+');var orig='+json.dumps(orig)+';var exp='+json.dumps(exp)+';var ads='+json.dumps(ads)+';var other='+json.dumps(other)+';'
code+='''
var hits=0,names=['Sample','Sample Player','Bot Tester'],count=0;
function check(t,e){var result=pat.matcher(t).find();if(result!==e)throw new Error('mismatch '+t);count++}
orig.forEach(function(s,i){check(s,exp[i]);if(exp[i])hits++;names.forEach(function(n){check(s.replace(/@name/g,n).replace(/@timer/g,'4').slice(0,78),exp[i])})})
ads.forEach(function(t){check(t,true)})
other.forEach(function(t){check(t,false)})
print("Java Pattern checks "+count+" matches "+hits+" raw "+orig.length+" positive "+ads.length+" negative "+other.length);
'''
Path('cases.js').write_text(code)
