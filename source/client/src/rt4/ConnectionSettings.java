package rt4;
/** Explicit local service endpoints. Legacy base+world remains the config default. */
public final class ConnectionSettings {
    private ConnectionSettings(){}
    public static void game(){
        GlobalJsonConfig c=GlobalJsonConfig.instance;if(c==null)return;
        client.hostname=c.ip_address;client.port=c.game_port;
    }
    public static void management(){
        GlobalJsonConfig c=GlobalJsonConfig.instance;if(c==null)return;
        client.worldListHostname=c.ip_management;client.worldListPort=c.wl_port;
    }
}
