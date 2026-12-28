"""Check that successive patches receive the most recent class bytes."""
def patch(entries):
    target = 'core/game/world/map/Point.class'
    before = entries[target]
    assert b'Probe.java' in before
    entries[target] = before.replace(b'Probe.java', b'Proof.java')
    assert b'Proof.java' in entries[target] and b'Probe.java' not in entries[target]

