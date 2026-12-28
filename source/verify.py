#!/usr/bin/env python3
"""Compile the Living World source and compare it with the published V12.9 JARs.

Usage: python3 verify.py <payload.zip or folder with client.jar and server.jar> <JDK 11 home>

payload.zip is an asset of release lw-0.2.9-game-12.9. Nothing is installed or changed.
"""
import hashlib
import re
import subprocess
import sys
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
HASHES = {
    'client.jar': 'a5cd7ebcee69014d45a0ce272560da76a6015c856bef09cad04c033402bcba62',
    'server.jar': '81281c4ee3d149d6d5dbb30e9e0594f91c882a556af7aa49668ee1b137e8ef4a',
}
# These classes are edited again after compilation by the scripts in patches/.
PATCHED = {'plugin/PluginRepository.class', 'rt4/V4.class', 'rt4/V4Layer.class', 'lw4/server/ServerV4.class'}


def compile_java(jdk, files, jar, out, *flags):
    out.mkdir()
    subprocess.run([str(jdk / 'bin' / 'javac'), '-nowarn', '-proc:none', '-encoding', 'UTF-8', *flags,
                    '-cp', str(jar), '-d', str(out), *map(str, files)], check=True)


def instructions(jdk, path):
    """Disassembled code without constant-pool indexes or the byte offsets that depend on them."""
    text = subprocess.run([str(jdk / 'bin' / 'javap'), '-p', '-c', '-constants', str(path)],
                          check=True, capture_output=True, text=True).stdout
    lines = []
    for line in text.splitlines():
        line = re.sub(r'^\s*\d+: ', '', line)
        line = re.sub(r'#\d+(,\s*\d+)?', '', line).replace('ldc_w', 'ldc').replace('goto_w', 'goto').strip()
        line = re.sub(r'^((?:if|goto|jsr)\w*)\s+\d+', r'\1', line)
        line = re.sub(r'^(-?\d+|default): \d+$', r'\1', line)
        line = re.sub(r'^\d+\s+\d+\s+\d+\s+(Class|any)', r'\1', line)
        lines.append(re.sub(r'\s+', ' ', line))
    return lines


def compare(jdk, out, jar, work):
    counts = {'identical': 0, 'same code': 0, 'patched later': 0}
    bad = []
    with zipfile.ZipFile(jar) as archive:
        names = set(archive.namelist())
        for path in sorted(out.rglob('*.class')):
            name = path.relative_to(out).as_posix()
            if name not in names:
                bad.append(name + ' (not in the release)')
                continue
            data = archive.read(name)
            if data == path.read_bytes():
                counts['identical'] += 1
                continue
            shipped = work / 'shipped.class'
            shipped.write_bytes(data)
            if instructions(jdk, path) == instructions(jdk, shipped):
                counts['same code'] += 1
            elif name in PATCHED:
                counts['patched later'] += 1
            else:
                bad.append(name)
    return counts, bad


def main():
    if len(sys.argv) != 3:
        raise SystemExit(__doc__)
    source, jdk = Path(sys.argv[1]), Path(sys.argv[2])
    failed = False
    with tempfile.TemporaryDirectory() as temp:
        work = Path(temp)
        jars = {}
        for name, digest in HASHES.items():
            if source.is_dir():
                data = (source / name).read_bytes()
            else:
                with zipfile.ZipFile(source) as archive:
                    data = archive.read(name)
            if hashlib.sha256(data).hexdigest() != digest:
                raise SystemExit(name + ' is not the V12.9 release file')
            jars[name] = work / name
            jars[name].write_bytes(data)

        client = sorted((HERE / 'client/src').rglob('*.java'))
        v4 = [p for p in client if p.name.startswith(('V4', 'Purse16'))]
        v3 = [p for p in client if p not in v4]
        server = sorted((HERE / 'server/src').rglob('*.java'))
        compile_java(jdk, v3, jars['client.jar'], work / 'v3', '-source', '8', '-target', '8')
        compile_java(jdk, v4, jars['client.jar'], work / 'v4')
        compile_java(jdk, server, jars['server.jar'], work / 'server')
        for label, folder, jar in (('Client V3 layer', 'v3', 'client.jar'), ('Client V4 layer', 'v4', 'client.jar'),
                                   ('Server', 'server', 'server.jar')):
            counts, bad = compare(jdk, work / folder, jars[jar], work)
            print(label + ':', ', '.join(f'{v} {k}' for k, v in counts.items()))
            for name in bad:
                print('  DIFFERENT', name)
            failed |= bool(bad)

        with zipfile.ZipFile(jars['server.jar']) as archive:
            same = archive.read('local/livingworld/Autonomy11.js') == (HERE / 'server/scripts/Autonomy11.js').read_bytes()
        print('Autonomy11.js:', 'identical' if same else 'DIFFERENT')
        failed |= not same
    raise SystemExit(1 if failed else 0)


if __name__ == '__main__':
    main()
