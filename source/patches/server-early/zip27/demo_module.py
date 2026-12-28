"""Only used for the isolated synthetic payload test."""
import struct


def patch(entries):
    target='core/game/world/map/Point.class'
    before=entries[target]
    entries[target]=before.replace(b'Point.java',b'Probe.java')
    assert entries[target] != before
    def const(s):
        return b'\x01'+struct.pack('>H', len(s))+s
    # Minimal abstract class without methods.
    entries['installer/test/Example.class']=(
        b'\xca\xfe\xba\xbe\x00\x00\x00\x34\x00\x05'
        +const(b'installer/test/Example')+b'\x07\x00\x01'
        +const(b'java/lang/Object')+b'\x07\x00\x03'
        +struct.pack('>7H', 0x0421, 2, 4, 0, 0, 0, 0))

