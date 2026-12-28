package plugin;

import plugin.annotations.PluginMeta;
import java.io.*;
import java.util.Objects;
import java.util.Properties;

/** Plugin metadata, keeping the original binary-compatible public interface. */
public class PluginInfo {
    public double version;
    public String author;
    public String description;
    public PluginInfo(String author,String description,double version) {
        this.author=author;this.description=description;this.version=version;
    }
    public static PluginInfo loadFromFile(File file) {
        Properties values=new Properties();
        try(Reader in=new FileReader(file)) {
            values.load(in);
            String a=values.getProperty("AUTHOR"),d=values.getProperty("DESCRIPTION"),v=values.getProperty("VERSION");
            if(a==null||d==null||v==null)return null;
            double parsed=Double.parseDouble(v);
            if(Double.isNaN(parsed)||Double.isInfinite(parsed))return null;
            return new PluginInfo(a,d,parsed);
        } catch(IOException|RuntimeException e) {return null;}
    }
    public static PluginInfo loadFromClass(Class<?> clazz) {
        PluginMeta meta=clazz.getAnnotation(PluginMeta.class);
        return meta==null?null:new PluginInfo(meta.author(),meta.description(),meta.version());
    }
    @Override public boolean equals(Object other) {
        if(this==other)return true;
        if(other==null||getClass()!=other.getClass())return false;
        PluginInfo p=(PluginInfo)other;
        return Double.compare(p.version,version)==0&&Objects.equals(author,p.author)&&Objects.equals(description,p.description);
    }
    @Override public int hashCode() {return Objects.hash(version,author,description);}
}
