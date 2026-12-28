package rt4;
/** Read-only existing world-map coverage checks. Never changes the minimap, map assets, or server tiles. */
public final class MapCoverage {
    private MapCoverage(){}
    public static Map containing(int x,int z){
        if(x<0||z<0||x>=16384||z>=16384)return null;
        return MapList.getContainingSource(x,z);
    }
    public static String status(){
        if(PlayerList.self==null)return "World map coverage unavailable: no local player.";
        int x=Camera.originX+(PlayerList.self.xFine>>7);
        int z=Camera.originZ+(PlayerList.self.zFine>>7);
        if(MapList.archive==null)return "World map coverage unavailable: map index not loaded.";
        Map map=containing(x,z);
        if(map==null)return "World map data does not cover the current tile; minimap uses separate scene data.";
        return "Current tile has world map coverage"+(WorldMap.currentMap==null?".":WorldMap.currentMap==map?"; selected map matches.":"; selected map differs.");
    }
}
