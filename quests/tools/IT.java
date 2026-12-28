import core.cache.*;import core.cache.def.impl.*;import java.io.*;import java.util.*;
public class IT{public static void main(String[] a)throws Throwable{Cache.init("/tmp/g/data/cache");
 PrintWriter o=new PrintWriter("/tmp/w/itemx.tsv");ItemDefinition.parse();for(var e:new TreeMap<>(ItemDefinition.getDefinitions()).entrySet()){var d=e.getValue();o.println(e.getKey()+"\t"+d.getName()+"\t"+(d.isStackable()?"stack ":"")+(d.isUnnoted()?"":"noted ")+"\t"+Arrays.toString(d.getOptions()));}o.close();
 o=new PrintWriter("/tmp/w/npcx.tsv");int n=Cache.getNPCDefinitionsSize();for(int i=0;i<n;i++)try{var d=NPCDefinition.forId(i);if(d!=null)o.println(i+"\t"+d.getName()+"\tlvl"+d.getCombatLevel()+"\tsize"+d.size+"\t"+Arrays.toString(d.getOptions()));}catch(Throwable t){}
 o.close();System.exit(0);}}
