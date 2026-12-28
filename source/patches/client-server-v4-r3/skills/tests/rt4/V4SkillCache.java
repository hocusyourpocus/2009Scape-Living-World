package rt4;
import java.io.*;
import java.util.Arrays;
import java.util.zip.CRC32;
public final class V4SkillCache extends Js5ResourceProvider implements AutoCloseable {
    final File root;
    final RandomAccessFile data;
    final int index;
    final Js5 js;
    V4SkillCache(String path,int n) throws Exception {
        root = new File(path);
        data = new RandomAccessFile(new File(root,"main_file_cache.dat2"),"r");
        index = n;
        js = new Js5(this,false,false);
    }
    private static int u24(RandomAccessFile f)throws IOException{
        return (f.readUnsignedShort()<<8) | f.readUnsignedByte();
    }
    private byte[] load(int idx,int id) {
        try(RandomAccessFile f=new RandomAccessFile(new File(root,"main_file_cache.idx"+idx),"r")){
            f.seek(6L*id);
            int n=u24(f), sector=u24(f);
            if(n==0)return null;
            byte[] b=new byte[n];
            for(int p=0;p<n;p+=512){
                data.seek(sector*520L);
                if(data.readUnsignedShort()!=id||data.readUnsignedShort()!=p/512)throw new IOException("Invalid cache group");
                sector=u24(data);
                if(data.readUnsignedByte()!=idx)throw new IOException("Invalid cache index");
                data.readFully(b,p,Math.min(n-p,512));
            }
            return b;
        }catch(Exception e){throw new RuntimeException(e);}
    }
    public byte[] fetchGroup(int group){return load(index,group);}
    public Js5Index fetchIndex(){byte[] b=load(255,index);CRC32 c=new CRC32();c.update(b);return new Js5Index(b,(int)c.getValue());}
    public void prefetchGroup(int id){}
    public int getPercentageComplete(int id){return 100;}
    public void close()throws Exception{data.close();}
    public Component[] components(int group){
        int count=js.getGroupCapacity(group);
        Component[] a = new Component[count];
        for(int i=0;i<count;i++){
            byte[] b=js.fetchFile(group,i); if(b==null)continue;
            Component c = new Component();
            c.id=(group<<16)+i;
            if(b[0]==-1)c.decodeIf3(new Buffer(b));else c.decodeIf1(new Buffer(b));
            a[i]=c;
        }
        return a;
    }
    public static void main(String[] args)throws Exception {
        try(V4SkillCache c=new V4SkillCache(args[0],3)){
            for(int group:new int[]{499,320}){
                for(Component a:c.components(group))if(a!=null&&(group==499||(a.id&65535)>124)) {
                    for(java.lang.reflect.Field f:Component.class.getFields())if(f.getType()==Object[].class&&f.get(a)!=null)
                       System.out.printf("%d @%d %s %s\n",group,a.id&65535,f.getName(),Arrays.toString((Object[])f.get(a)));
                }
            }
        }
    }
}
