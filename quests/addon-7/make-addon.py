#!/usr/bin/env python3
"""Packs the add-on's classes, or adds them to a Game 12.10 server.jar.

usage: make-addon.py pack 12.10-server.jar compiled-classes     writes addon-classes.zip (new and changed classes only)
       make-addon.py add  12.10-server.jar out.jar              needs addon-classes.zip beside this script

Every other entry is copied unchanged. Stops without writing anything if the input is not the published 12.10 server.
"""
import hashlib, os, sys, zipfile
BASE = 'bedd1d9a68e221811314a80c0cdf31a8e24aa270bf0573eb3040bbc12390a442'
CLASSES = '2291a6474e0148b0b168511b8793a609a112aa7e0537cfb8ad30f3cea77031f9'      # addon-classes.zip
PACK = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'addon-classes.zip')
sha = lambda p: hashlib.sha256(open(p, 'rb').read()).hexdigest()
def stop(why): sys.exit('make-addon: ' + why + ' Nothing was written.')
def put(z, n, b): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), b, zipfile.ZIP_DEFLATED)

if len(sys.argv) != 4 or sys.argv[1] not in ('pack', 'add'): stop('usage: make-addon.py pack|add 12.10-server.jar classes|out.jar.')
mode, src, arg = sys.argv[1:]
if sha(src) != BASE: stop('The input is not the published Game 12.10 server.jar.')
with zipfile.ZipFile(src) as j:
    if mode == 'pack':
        new = {}
        for d, _, fs in os.walk(arg):
            for f in fs:
                if f.endswith('.class'):
                    p = os.path.join(d, f); new[os.path.relpath(p, arg).replace(os.sep, '/')] = open(p, 'rb').read()
        old = {n: j.read(n) for n in j.namelist() if n.startswith('local/quests/')}
        if set(old) - set(new): stop('Classes from 12.10 are missing: %s.' % sorted(set(old) - set(new))[:3])
        with zipfile.ZipFile(PACK, 'w') as z:
            for n in sorted(new):
                if n not in j.namelist() or j.read(n) != new[n]: put(z, n, new[n])
        with zipfile.ZipFile(PACK) as z: print(sha(PACK), len(z.namelist()), 'classes, replacing', sorted(set(z.namelist()) & set(j.namelist())))
    else:
        if os.path.exists(arg): stop('%s already exists.' % arg)
        if sha(PACK) != CLASSES: stop('addon-classes.zip is not the tested one.')
        with zipfile.ZipFile(PACK) as z: new = {n: z.read(n) for n in z.namelist()}
        tmp = arg + '.part'
        with zipfile.ZipFile(tmp, 'w', zipfile.ZIP_DEFLATED) as z:
            for i in j.infolist():
                if i.filename not in new: z.writestr(i, j.read(i))
            for n in sorted(new): put(z, n, new[n])
        with zipfile.ZipFile(tmp) as b:
            A = {i.filename: i.CRC for i in j.infolist() if i.filename not in new}
            B = {i.filename: i.CRC for i in b.infolist() if i.filename not in new}
            if A != B or b.testzip(): os.remove(tmp); stop('The result does not match the input.')
        os.rename(tmp, arg)
        print(sha(arg), os.path.basename(arg), '%d classes added or replaced' % len(new))
