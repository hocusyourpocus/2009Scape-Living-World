// POH exit cleanup on the installed V7 HouseZone.
// The guest's scheduled teleport can fall a tick after the owner's when
// the guest ticks first. Let it finish before disposing of the region.
const fs=require('fs'),assert=require('assert/strict'),sha=require('crypto')
const b=fs.readFileSync('house15Zone.bin')
assert.equal(sha.createHash('sha256').update(b).digest('hex').toUpperCase(),'5D0A5AFD04D8D03CF43EC5D0A5F08F7A8F8FA0C7489650D388DC6AA5574A4BD9')
const u=n=>[n>>8,n&255],d=n=>[0,0,...u(n)],utf=t=>[1,...u(t.length),...Buffer.from(t)]
const cp=4403,mc=4437,end=5943,leave=5158+8
assert.equal(b.readUInt16BE(8),261)
assert.equal(b.readUInt16BE(mc),8)
assert.equal(b.subarray(leave+174,leave+189).toString('hex'),'bb0020592a0415041505b70021b800')
b[leave+179]=5 // iconst_2
// Keep the native logout listener cleanup. Also discard the former host
// when leaving the house, after the interior floor change checks.
const more=[...utf('clearVisit15'),12,...u(261),...u(222),10,...u(52),...u(262),...utf('poh_owner'),8,...u(264)]
assert.equal(b.subarray(leave+193,leave+196).toString('hex'),'b80023')
b.writeUInt16BE(263,leave+194)
const fn=[42,43,184,...u(35),42,19,...u(265),184,...u(42),177]
const code=[...u(2),...u(2),...d(fn.length),...fn,0,0,0,0]
const method=[...u(10),...u(261),...u(222),...u(1),...u(62),...d(code.length),...code]
fs.writeFileSync('HouseZone.class',Buffer.concat([b.subarray(0,8),Buffer.from(u(266)),b.subarray(10,cp),Buffer.from(more),b.subarray(cp,mc),Buffer.from(u(9)),b.subarray(mc+2,end),Buffer.from(method),b.subarray(end)]))

