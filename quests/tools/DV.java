import core.cache.*;import core.cache.def.impl.*;import java.io.*;import java.util.*;
public class DV{public static void main(String[] a)throws Throwable{Cache.init("/tmp/g/data/cache");
 PrintWriter o=new PrintWriter("/tmp/w/vb.tsv");SceneryDefinition.parse();
 for(var e:new TreeMap<>(SceneryDefinition.getDefinitions()).entrySet()){var d=e.getValue();if(d.getChildrenIds()==null)continue;var c=d.getConfigFile();o.println("o\t"+e.getKey()+"\t"+(c==null?"varp "+d.getConfigId():"varbit "+c.getId()+" (varp "+c.getVarpId()+" bits "+c.getStartBit()+"-"+c.getEndBit()+")")+"\t"+Arrays.toString(d.getChildrenIds()));}
 int n=Cache.getNPCDefinitionsSize();for(int i=0;i<n;i++)try{var d=NPCDefinition.forId(i);if(d==null||d.childNPCIds==null)continue;var c=d.getConfigFileId()<0?null:VarbitDefinition.forNPCID(d.getConfigFileId());o.println("n\t"+i+"\t"+(c==null?"varp "+d.getConfigId()+"/vb "+d.getConfigFileId():"varbit "+c.getId()+" (varp "+c.getVarpId()+" bits "+c.getStartBit()+"-"+c.getEndBit()+")")+"\t"+Arrays.toString(d.childNPCIds));}catch(Throwable t){}
 o.close();System.exit(0);}}
