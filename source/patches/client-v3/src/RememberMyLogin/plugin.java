package RememberMyLogin;

import plugin.Plugin;
import plugin.annotations.PluginMeta;
import plugin.api.API;
import rt4.Component;
import rt4.GlobalJsonConfig;
import rt4.Player;

/** Username-only persistence; passwords are never read, stored, or injected. */
@PluginMeta(author="Ceikry / Living World",description="Remember the last username for this local profile only",version=2.0)
public final class plugin extends Plugin {
    private boolean applied;
    private String username="";
    private String key;
    @Override public void Init() {
        key="login-username:"+GlobalJsonConfig.loginProfile();
        Object value=API.GetData(key);
        // Legacy username migration applies only to the localhost single-player profile.
        if(value==null && "localhost:43594:1".equals(GlobalJsonConfig.loginProfile())) value=API.GetData("login-user");
        if(value instanceof String) username=(String)value;
    }
    @Override public void ComponentDraw(int id, Component component, int x, int y) {
        if(applied || API.IsLoggedIn() || component==null || component.text==null) return;
        if("Please Log In".equals(component.text.toString())) {
            if(!username.isEmpty()) API.SetVarcStr(32,username);
            applied=true;
        }
    }
    @Override public void OnLogin() {
        if(Player.usernameInput==null) return;
        String value=Player.usernameInput.toString().trim();
        if(!value.isEmpty()) {
            username=value;
            API.StoreData(key,username);
        }
    }
    @Override public void OnLogout() { applied=false; }
}
