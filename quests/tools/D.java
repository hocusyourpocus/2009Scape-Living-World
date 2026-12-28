import core.cache.*;import core.cache.def.impl.*;import java.io.*;import java.nio.*;import java.nio.file.*;import java.util.*;import java.util.regex.*;
public class D{
 static int sm(ByteBuffer b){int p=b.get(b.position())&255;return p<128?b.get()&255:(b.getShort()&0xffff)-32768;}
 static int big(ByteBuffer b){int v=0,c;while((c=sm(b))==32767)v+=32767;return v+c;}
 static byte[] xt(byte[] d,int[] k){ByteBuffer b=ByteBuffer.wrap(d.clone());int n=(d.length-5)/8;for(int i=0;i<n;i++){int p=5+i*8,v0=b.getInt(p),v1=b.getInt(p+4),s=0x9E3779B9*32;for(int r=0;r<32;r++){v1-=(((v0<<4)^(v0>>>5))+v0)^(s+k[(s>>>11)&3]);s-=0x9E3779B9;v0-=(((v1<<4)^(v1>>>5))+v1)^(s+k[s&3]);}b.putInt(p,v0);b.putInt(p+4,v1);}return b.array();}
 public static void main(String[] a)throws Throwable{
  Cache.init("/tmp/g/data/cache");
  CacheFileManager[] ix=Cache.getIndexes();
  Map<Integer,int[]> keys=new HashMap<>();
  Matcher m=Pattern.compile("\"regionId\":\\s*\"(\\d+)\",\\s*\"keys\":\\s*\"([^\"]+)\"").matcher(Files.readString(Path.of("/tmp/g/data/configs/xteas.json")));
  while(m.find())keys.put(Integer.parseInt(m.group(1)),Arrays.stream(m.group(2).split(",")).mapToInt(x->Integer.parseInt(x.trim())).toArray());
  PrintWriter o=new PrintWriter("npc.tsv");
  int n=Cache.getNPCDefinitionsSize();System.out.println("npcs "+n);
  for(int i=0;i<n;i++){try{NPCDefinition d=NPCDefinition.forId(i);if(d!=null)o.println(i+"\t"+d.getName()+"\t"+d.getConfigFileId()+"\t"+d.getConfigId()+"\t"+Arrays.toString(d.getChildNPCIds()));}catch(Throwable t){}}o.close();
  o=new PrintWriter("item.tsv");n=Cache.getItemDefinitionsSize();System.out.println("items "+n);
  Map<Integer,?> im=null;ItemDefinition.parse();for(var e:new TreeMap<>(ItemDefinition.getDefinitions()).entrySet())o.println(e.getKey()+"\t"+e.getValue().getName());o.close();
  o=new PrintWriter("obj.tsv");SceneryDefinition.parse();for(var e:new TreeMap<>(SceneryDefinition.getDefinitions()).entrySet()){var d=e.getValue();o.println(e.getKey()+"\t"+d.getName()+"\t"+d.getConfigId()+"\t"+Arrays.toString(d.getChildrenIds())+"\t"+Arrays.toString(d.getOptions()));}o.close();
  o=new PrintWriter("loc.tsv");PrintWriter r=new PrintWriter("reg.tsv");int ok=0,bad=0;
  for(int x=0;x<256;x++)for(int y=0;y<256;y++){int id=x<<8|y;int mi=ix[5].getArchiveId("m"+x+"_"+y),li=ix[5].getArchiveId("l"+x+"_"+y);if(mi<0&&li<0)continue;
   String st="nol";if(li>=0){int[] k=keys.get(id);boolean good=false;try{byte[] d=k==null?ix[5].getFileData(li,0):ix[5].getFileData(li,0,k);if(d!=null){ByteBuffer b=ByteBuffer.wrap(d);int oid=-1,c,cnt=0;StringBuilder sb=new StringBuilder();while((c=big(b))!=0){oid+=c;int l=0,z;while((z=sm(b))!=0){l+=z-1;int cf=b.get()&255;sb.append(oid+"\t"+((x<<6)+(l>>6&63))+"\t"+((y<<6)+(l&63))+"\t"+(l>>12)+"\t"+(cf>>2)+"\n");cnt++;}}if(b.remaining()<4){good=true;o.print(sb);st="ok"+cnt;}else st="junk";}else st="null";}catch(Throwable t){st="err";}
    if(!good&&k==null)st+="_nokey";if(good)ok++;else bad++;}
   r.println(id+"\t"+(x<<6)+"\t"+(y<<6)+"\t"+st);}
  o.close();r.close();System.out.println("maps ok "+ok+" bad "+bad);
  o=new PrintWriter("iface.tsv");
  for(int i=0;i<ix[3].getContainersSize();i++){try{int s=ix[3].getFilesSize(i);StringBuilder sb=new StringBuilder();for(int c=0;c<s;c++){byte[] d=ix[3].getFileData(i,c);if(d==null)continue;String q=new String(d,"ISO-8859-1");Matcher z=Pattern.compile("[\\x20-\\x7e]{4,}").matcher(q);while(z.find())sb.append(c+":"+z.group()+" | ");}o.println(i+"\t"+s+"\t"+(sb.length()>1500?sb.substring(0,1500):sb));}catch(Throwable t){}}o.close();
 }}
