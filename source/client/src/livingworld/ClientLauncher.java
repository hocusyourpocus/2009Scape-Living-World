package livingworld;

/** The JAR entry point is deliberately free of AWT references until settings are applied. */
public final class ClientLauncher {
    public static void main(String[] args) throws Exception {
        for(String a:args)if("--help".equals(a)){
            System.out.println("2009Scape single-player client\nUsage: java -jar client.jar [--config <path>] [worldid live english game0]\n"+
                "Use --check-graphics to test desktop Java and display access.\nOptional config ui_scale: auto/1 = native; numeric >1 through 3 = requested JDK 9+ UI scale. Existing -Dsun.java2d.uiScale takes precedence.");
            return;
        }
        LaunchSettings.apply(LaunchSettings.configPath(args));
        boolean preflight=false;
        for(String a:args)if("--check-graphics".equals(a))preflight=true;
        if(!GraphicsCheck.check(preflight)){System.exit(1);return;}
        if(preflight)return;
        // Reflection ensures the Applet superclass is not initialized until after configuration.
        try{Class.forName("rt4.client").getMethod("main",String[].class).invoke(null,(Object)args);}
        catch(java.lang.reflect.InvocationTargetException e){
            Throwable cause=e.getCause();
            System.err.println("[Client startup] "+cause.getClass().getSimpleName());
            ClientDiagnostics.recordError("startup",cause);
            // Report failure status rather than claiming the window started.
            if(cause instanceof Error)throw (Error)cause;
            if(cause instanceof Exception)throw (Exception)cause;
            throw e;
        }
    }
}
