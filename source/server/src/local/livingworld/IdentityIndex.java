package local.livingworld;

import core.game.node.entity.player.Player;
import core.game.world.repository.Repository;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Locale;

/** Exact, case-insensitive identity checks over the existing server player list.
 * No player or profile is mutated here. Java performs the hot iteration so the
 * Nashorn bridge need only handle actual collision pairs.
 */
public final class IdentityIndex {
    private IdentityIndex() {}
    private static String key(String name) {
        return name.toLowerCase(Locale.ROOT);
    }
    public static boolean occupied(String name, Player except) {
        String target=key(name);
        for (Player p: Repository.getPlayers()) {
            if (p!=null && p!=except && p.isActive()
                    && p.getUsername()!=null && key(p.getUsername()).equals(target)) return true;
        }
        return false;
    }
    public static Player[][] conflicts() {
        HashMap<String,Player> names=new HashMap<>();
        ArrayList<Player[]> pairs=new ArrayList<>();
        for (Player p: Repository.getPlayers()) {
            if (p==null || !p.isActive() || p.getUsername()==null) continue;
            String name=key(p.getUsername());
            Player previous=names.putIfAbsent(name,p);
            if (previous!=null && (p.isArtificial() || previous.isArtificial())
                    && previous.getUsername()!=null && key(previous.getUsername()).equals(name)) {
                pairs.add(new Player[]{previous,p});
            }
        }
        return pairs.toArray(new Player[0][]);
    }
}
