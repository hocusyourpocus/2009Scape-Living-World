package A_BadInit;
import plugin.Plugin;
import plugin.api.API;
import plugin.annotations.PluginMeta;
import java.awt.event.KeyAdapter;
@PluginMeta(author="Test",description="Bad init",version=1.0)
public class plugin extends Plugin {
 public void Init(){API.AddKeyboardListener(new KeyAdapter(){});throw new IllegalStateException("fixture");}
}
