package livingworld;
import plugin.api.MiniMenuEntry;
import plugin.api.MiniMenuType;
import rt4.NpcList;
import rt4.Npc;
public final class MenuSafety {
    private MenuSafety() {}
    public static boolean shouldProcess(MiniMenuEntry e) {
        if(e==null) return false;
        try {
        if(e.getType()==null) return false;
        if(e.getType()==MiniMenuType.NPC) {
            long i=e.getSubjectIndex();
            if(i<0 || i>=NpcList.npcs.length) return false;
            Npc npc=NpcList.npcs[(int)i];
            return npc!=null && npc.type!=null;
        }
        // The original item recolour assumes an existing 12-character colour tag.
        if(e.getType()==MiniMenuType.OBJ) {
            String s=e.getSubject();
            return s!=null && s.length()>=12 && s.startsWith("<col=") && s.charAt(11)=='>';
        }
        return true;
        } catch(RuntimeException invalidEntry) {
            return false;
        }
    }
}
