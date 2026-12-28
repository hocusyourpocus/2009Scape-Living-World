var J=Java.type,Reader=J('jdk.internal.org.objectweb.asm.ClassReader'),Visitor=J('jdk.internal.org.objectweb.asm.util.TraceClassVisitor'),Writer=J('java.io.PrintWriter')
var z=new java.util.zip.ZipFile('Lab/game/server.jar'),e=z.entries()
while(e.hasMoreElements()){
 var ent=e.nextElement(),p=String(ent.getName())
 if(!/^(content\/|core\/game\/).*\.class$/.test(p))continue
 if(!/EnchantedJewellery|SkullSceptre|PharaohSceptre|TeleportCrystal|Ectophial|TeleportManager/.test(p))continue
 var stream=z.getInputStream(ent),r=new Reader(stream.readAllBytes()),file='asm/'+p.split('/').pop().slice(0,-6)+'.txt',out=new Writer(file)
 r.accept(new Visitor(out),Reader.SKIP_FRAMES|Reader.SKIP_DEBUG)
 out.close();stream.close()
}
z.close()

