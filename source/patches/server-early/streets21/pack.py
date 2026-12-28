from pathlib import Path
import hashlib,json,subprocess,sys
subprocess.run([sys.executable,'make.py'],check=True)
root=Path('WorkshopV10_3')
js=(root/'Files/Apply.js')
js.write_bytes(Path('apply.template').read_text().replace('__MANIFEST__',Path('manifest.json').read_text()).encode('ascii'))
wanted=hashlib.sha256(js.read_bytes()).hexdigest().upper()
for mode in ['Install','Verify','Uninstall']:
 t=Path('../trade19/TradeV10_1',mode+'.cmd').read_text()
 t=t.replace('2009Scape V10.1','2009Scape Workshop V10.3').replace('Setup.jar','Apply.js').replace('438B6DFF50C8962AD871A68B0F971519F9ABAE4133EE75094AB943639B2506A9',wanted).replace('java.exe','jjs.exe')
 t=t[:t.index('; & $java')]+("; $env:SHOP21_ROOT=$root; $env:SHOP21_MODE='"+mode+"'; & $java '-J-Xmx768m' '-J-Xss8m' '-J-XX:TieredStopAtLevel=1' $setup")+t[t.index('; exit $LASTEXITCODE'):]
 assert wanted in t and 'Apply.js' in t and 'jjs.exe' in t
 (root/(mode+'.cmd')).write_bytes(t.replace('\n','\r\n').encode('ascii'))
print('Installer script',wanted)
