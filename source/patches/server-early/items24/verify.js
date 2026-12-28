var cl=new java.net.URLClassLoader(Java.to([new java.io.File('test-code').toURI().toURL(),new java.io.File('Lab/game/server.jar').toURI().toURL()],'java.net.URL[]'))
var root=new java.io.File('test-code')
function dive(d){for each(var f in d.listFiles()){if(f.isDirectory())dive(f);else{
 var n=String(root.toPath().relativize(f.toPath())).replace(/\\/g,'.').slice(0,-6)
 try{print(n,java.lang.Class.forName(n,false,cl).getDeclaredMethods().length)}
 catch(e){print(n,String(e));if(e.printStackTrace)e.printStackTrace()}
}}}
dive(root)
