"""Assemble the Lumbridge fix from the exact V10.3 JAR and World23.js."""
from pathlib import Path
import hashlib
import io
import json
import struct
import zipfile
import zlib


BASE = '3253D6934048BA5BEA1952F9F17918163B719CF1EBE3A8C7179801FF6FBB3147'
TARGET = 'core/game/system/command/sets/LocalEconomy.class'


def require(condition, message):
    if not condition:
        raise ValueError(message)


def digest(data):
    return hashlib.sha256(data).hexdigest().upper()


def update_class(original, script):
    # Reuse the constant-pool helpers only. The rest of patchB builds an old release.
    helpers, marker, _ = Path('../trade19/patchB.py').read_text().partition('with zipfile.ZipFile(')
    require(marker, 'Cannot find patchB helper boundary')
    api = {}
    exec(helpers, api)
    chunks = api['chunks']
    parts = chunks(original)
    prior = Path('../streets21/World21.js').read_bytes()
    require(b''.join(p[1] for p in parts) == prior, 'Embedded V10.3 script differs from World21.js')
    require(script != prior, 'World23.js has no changes')
    text = script.decode('utf-8')
    require('\0' not in text and max(map(ord, text)) <= 0xffff, 'Invalid modified UTF-8 input')
    # Keep every constant index intact. Never split a multibyte character.
    size = (len(text) + len(parts) - 1) // len(parts)
    pieces = [text[i*size:(i+1)*size].encode('utf-8') for i in range(len(parts))]
    require(all(200 < len(p) < 65535 for p in pieces), 'Script exceeds the existing pool layout')
    updated = api['repl'](original, parts, pieces)
    require(b''.join(p[1] for p in chunks(updated)) == script, 'Script round-trip failed')
    return updated


def assemble(raw, script):
    require(digest(raw) == BASE, 'Expected the unmodified V10.3 server.jar')
    with zipfile.ZipFile(io.BytesIO(raw)) as src:
        infos = src.infolist()
        cd = src.start_dir
        item = src.getinfo(TARGET)
        updated = update_class(src.read(item), script)
    require(item.compress_type == zipfile.ZIP_DEFLATED and item.flag_bits & 8,
            'Expected a DEFLATE entry with a data descriptor')
    local = item.header_offset
    start = local + 30 + sum(struct.unpack_from('<HH', raw, local + 26))
    stop = start + item.compress_size
    require(raw[local:local+4] == b'PK\x03\x04' and raw[local+14:local+26] == bytes(12),
            'Unexpected local header')
    require(raw[stop:stop+16] == struct.pack('<4sIII', b'PK\x07\x08', item.CRC,
                                            item.compress_size, item.file_size), 'Bad descriptor')
    enc = zlib.compressobj(level=9, wbits=-15)
    compressed = enc.compress(updated) + enc.flush()
    sizes = struct.pack('<III', zlib.crc32(updated), len(compressed), len(updated))
    delta = len(compressed) - item.compress_size
    # Only replace the target stream and its descriptor in the local-record area.
    result = bytearray(raw[:start])
    result.extend(compressed)
    result.extend(b'PK\x07\x08' + sizes)
    result.extend(raw[stop+16:])

    pos = cd + delta
    for entry in infos:
        require(result[pos:pos+4] == b'PK\x01\x02', 'Bad central header')
        name, extra, comment = struct.unpack_from('<HHH', result, pos+28)
        offset, = struct.unpack_from('<I', result, pos+42)
        require(offset == entry.header_offset, 'Central offset mismatch')
        if entry is item:
            result[pos+16:pos+28] = sizes
        elif offset > local:
            struct.pack_into('<I', result, pos+42, offset + delta)
        pos += 46 + name + extra + comment
    require(pos + 22 == len(result) and result[pos:pos+4] == b'PK\x05\x06'
            and struct.unpack_from('<I', result, pos+16)[0] == cd, 'Bad end of directory')
    struct.pack_into('<I', result, pos+16, cd + delta)
    require(result[:start] == raw[:start] and result[stop+16+delta:cd+delta] == raw[stop+16:cd],
            'Unexpected change to another local entry')
    with zipfile.ZipFile(io.BytesIO(result)) as dst:
        require(dst.namelist() == [info.filename for info in infos], 'Entry list changed')
        require(dst.read(TARGET) == updated, 'Class round-trip failed')
        require(dst.testzip() is None, 'JAR verification failed')
    return result


def main():
    raw = Path('Lab/game/server.jar').read_bytes()
    result = assemble(raw, Path('World23.js').read_bytes())
    source = Path('Source')
    source.mkdir(exist_ok=True)
    (source / 'V10.3.jar').write_bytes(raw)
    (source / 'V10.4.jar').write_bytes(result)
    config = dict(folder='Lumbridge-Farm-V10.4', current='V10.4', milestone='Lumbridge Farm Fix',
                  hash=digest(result), sources={'V10.3': BASE}, changes={'V10.3': 1})
    Path('build.json').write_text(json.dumps(config, indent=2) + '\n', encoding='ascii')
    print('Verified V10.4', config['hash'], len(result), 'bytes')


if __name__ == '__main__':
    main()
