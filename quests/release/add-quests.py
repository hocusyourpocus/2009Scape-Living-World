#!/usr/bin/env python3
"""Adds the playable quests to a Living World server.jar.

usage: add-quests.py in.jar out.jar        (quest-classes.zip must sit beside this script)

Adds local/quests/** and replaces local/quest/AutoCompletedQuest.class. Every other entry is copied unchanged.
Stops without writing anything if the input is not what it expects.
"""
import hashlib, os, sys, zipfile
CLASSES = 'b3ae368b65d4384c598b1034c7d5c08526f3a05380ddb210dbe6a2308ed845c9'      # quest-classes.zip
MARKER = 'local/quest/AutoCompletedQuest.class'
MARKER_SHA = '66438ca3c381eba89af4ed9e06d81db9fe2b9cd2405b8a5526cd5751d1fcd9ab'   # the one shipped in V12.9
sha = lambda b: hashlib.sha256(b).hexdigest()
def stop(why): sys.exit('add-quests: ' + why + ' Nothing was written.')

if len(sys.argv) != 3: stop('usage: add-quests.py in.jar out.jar.')
src, out = sys.argv[1:]
if os.path.exists(out): stop('%s already exists.' % out)
pack = os.path.join(os.path.dirname(os.path.abspath(__file__)), 'quest-classes.zip')
if sha(open(pack, 'rb').read()) != CLASSES: stop('quest-classes.zip is not the tested one.')
with zipfile.ZipFile(pack) as z: new = {n: z.read(n) for n in z.namelist()}
if any(n != MARKER and not n.startswith('local/quests/') for n in new) or MARKER not in new: stop('Unexpected class in quest-classes.zip.')
with zipfile.ZipFile(src) as j:
    names = j.namelist()
    if len(names) != len(set(names)): stop('The input has duplicate entries.')
    if any(n.startswith('local/quests/') for n in names): stop('The input already has the quests.')
    if MARKER not in names or sha(j.read(MARKER)) != MARKER_SHA: stop('AutoCompletedQuest.class is not the V12.9 one.')
    tmp = out + '.part'
    with zipfile.ZipFile(tmp, 'w', zipfile.ZIP_DEFLATED) as z:
        for i in j.infolist():
            if i.filename != MARKER: z.writestr(i, j.read(i))
        for n in sorted(new): z.writestr(zipfile.ZipInfo(n, (2026, 1, 1, 0, 0, 0)), new[n], zipfile.ZIP_DEFLATED)
with zipfile.ZipFile(src) as a, zipfile.ZipFile(tmp) as b:
    A = {i.filename: i.CRC for i in a.infolist() if i.filename != MARKER}
    B = {i.filename: i.CRC for i in b.infolist() if i.filename not in new}
    if A != B or b.testzip(): os.remove(tmp); stop('The result does not match the input.')
os.rename(tmp, out)
print('%s\n%s  %s\n%d classes added' % (out, sha(open(out, 'rb').read()), os.path.basename(out), len(new)))
