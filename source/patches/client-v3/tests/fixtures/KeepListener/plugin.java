package KeepListener;
import plugin.Plugin;
import plugin.api.API;
import plugin.annotations.PluginMeta;
import java.awt.event.MouseAdapter;
@PluginMeta(author="Test",description="Retained listener",version=1.0)
public class plugin extends Plugin {
 public void Init(){API.AddMouseListener(new MouseAdapter(){});}
 public boolean OnPluginsReloaded(){return true;}
}
